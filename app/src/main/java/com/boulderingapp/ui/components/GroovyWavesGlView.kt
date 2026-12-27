package com.boulderingapp.ui.components

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.util.Log
import android.view.TextureView
import com.boulderingapp.R
import com.boulderingapp.ui.theme.WaveColors
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

internal object GroovyWaveDefaults {
    const val WAVE_SCALE = 1.5f
    const val WAVINESS = 1.0f
    const val ANGLE = 180.0f
    const val DIRECTION = 2

    fun frameIntervalNanos(fps: Int): Long {
        val safeFps = fps.coerceAtLeast(1)
        return 1_000_000_000L / safeFps
    }

    fun minFrameStepNanos(fps: Int): Long =
        (frameIntervalNanos(fps) * 9L) / 10L
}

private data class GlDrawConfig(
    val colors: WaveColors,
    val width: Int,
    val height: Int,
    val drawTime: Float,
    val drawNow: Boolean
)

/**
 * Fallback OpenGL ES 2.0 oparty na [TextureView] dla Androida 8.0–12 (API 26–32),
 * renderujący ten sam shader fal co wersja AGSL (`RuntimeShader`) na Androidzie 13+.
 */
internal class GroovyWavesGlView(
    context: Context,
    initialColors: WaveColors
) : TextureView(context), TextureView.SurfaceTextureListener {

    private val lock = ReentrantLock()
    private val wakeUp = lock.newCondition()

    private var renderThread: Thread? = null
    private var running = false
    private var dirty = true
    private var waveColors: WaveColors = initialColors
    private var shouldAnimate = false
    private var targetFps: Int? = null
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    private var elapsedTimeSeconds = 0f

    init {
        isOpaque = true
        surfaceTextureListener = this
    }

    fun updateConfig(
        colors: WaveColors,
        animate: Boolean,
        fps: Int?
    ) {
        lock.withLock {
            if (waveColors != colors) {
                waveColors = colors
                dirty = true
            }
            if (shouldAnimate != animate || targetFps != fps) {
                shouldAnimate = animate
                targetFps = fps
                dirty = true
            }
            wakeUp.signalAll()
        }
    }

    fun release() {
        stopRenderThread()
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        stopRenderThread()
        lock.withLock {
            surfaceWidth = width
            surfaceHeight = height
            dirty = true
            running = true
            renderThread = Thread(
                { renderLoop(surface) },
                "GroovyWavesGL"
            ).apply {
                isDaemon = true
                start()
            }
        }
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        lock.withLock {
            surfaceWidth = width
            surfaceHeight = height
            dirty = true
            wakeUp.signalAll()
        }
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        stopRenderThread()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    override fun onDetachedFromWindow() {
        stopRenderThread()
        super.onDetachedFromWindow()
    }

    private fun stopRenderThread() {
        val threadToJoin = lock.withLock {
            running = false
            val current = renderThread
            renderThread = null
            wakeUp.signalAll()
            current
        }
        if (threadToJoin != null && threadToJoin !== Thread.currentThread()) {
            try {
                threadToJoin.join(THREAD_JOIN_TIMEOUT_MS)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
    }

    private fun renderLoop(surfaceTexture: SurfaceTexture) {
        val fragmentSource = loadFragmentShader() ?: return

        var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        var program = 0
        var vertexShader = 0
        var fragmentShader = 0

        try {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay == EGL14.EGL_NO_DISPLAY) {
                Log.w(TAG, "Unable to obtain EGL display")
                return
            }

            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) {
                Log.w(TAG, "Unable to initialize EGL14")
                return
            }

            val configAttribs = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0) ||
                numConfigs[0] <= 0 ||
                configs[0] == null
            ) {
                Log.w(TAG, "Unable to choose RGBA8888 EGLConfig")
                return
            }
            val eglConfig = configs[0]!!

            val contextAttribs = intArrayOf(
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
                EGL14.EGL_NONE
            )
            eglContext = EGL14.eglCreateContext(eglDisplay, eglConfig, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
            if (eglContext == EGL14.EGL_NO_CONTEXT) {
                Log.w(TAG, "Unable to create EGL context")
                return
            }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, eglConfig, surfaceTexture, surfaceAttribs, 0)
            if (eglSurface == EGL14.EGL_NO_SURFACE) {
                Log.w(TAG, "Unable to create EGL window surface")
                return
            }

            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                Log.w(TAG, "Unable to make EGL context current")
                return
            }
            EGL14.eglSwapInterval(eglDisplay, 1)

            vertexShader = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER_SOURCE)
            if (vertexShader == 0) return

            fragmentShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
            if (fragmentShader == 0) return

            program = linkProgram(vertexShader, fragmentShader)
            if (program == 0) return

            GLES20.glUseProgram(program)

            val locPosition = GLES20.glGetAttribLocation(program, "aPosition")
            val locResolution = GLES20.glGetUniformLocation(program, "iResolution")
            val locTime = GLES20.glGetUniformLocation(program, "iTime")
            val locDarkColor = GLES20.glGetUniformLocation(program, "darkColor")
            val locMedColor = GLES20.glGetUniformLocation(program, "medColor")
            val locLightColor = GLES20.glGetUniformLocation(program, "lightColor")
            val locBgColor = GLES20.glGetUniformLocation(program, "bgColor")
            val locWaveScale = GLES20.glGetUniformLocation(program, "waveScale")
            val locWaviness = GLES20.glGetUniformLocation(program, "waviness")
            val locAngle = GLES20.glGetUniformLocation(program, "angle")
            val locDirection = GLES20.glGetUniformLocation(program, "direction")

            val vertexBuffer = createFullScreenQuadBuffer()
            GLES20.glEnableVertexAttribArray(locPosition)
            GLES20.glVertexAttribPointer(locPosition, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer)

            if (locWaveScale >= 0) GLES20.glUniform1f(locWaveScale, GroovyWaveDefaults.WAVE_SCALE)
            if (locWaviness >= 0) GLES20.glUniform1f(locWaviness, GroovyWaveDefaults.WAVINESS)
            if (locAngle >= 0) GLES20.glUniform1f(locAngle, GroovyWaveDefaults.ANGLE)
            if (locDirection >= 0) GLES20.glUniform1i(locDirection, GroovyWaveDefaults.DIRECTION)

            var animating = false
            var baseTime = 0f
            var startNanos = 0L
            var lastRenderNanos = 0L

            while (true) {
                val frameConfig = lock.withLock {
                    while (running && !dirty &&
                        (!shouldAnimate || targetFps == null || surfaceWidth <= 0 || surfaceHeight <= 0)
                    ) {
                        animating = false
                        wakeUp.await()
                    }
                    if (!running) {
                        return@withLock null
                    }
                    if (surfaceWidth <= 0 || surfaceHeight <= 0) {
                        dirty = false
                        return@withLock GlDrawConfig(waveColors, 0, 0, elapsedTimeSeconds, drawNow = false)
                    }

                    val fps = targetFps
                    val forceDraw = dirty

                    if (shouldAnimate && fps != null) {
                        val now = System.nanoTime()
                        if (!animating) {
                            animating = true
                            baseTime = elapsedTimeSeconds
                            startNanos = now
                            lastRenderNanos = now
                            dirty = false
                            GlDrawConfig(waveColors, surfaceWidth, surfaceHeight, elapsedTimeSeconds, drawNow = true)
                        } else {
                            val interval = GroovyWaveDefaults.frameIntervalNanos(fps)
                            val minStep = GroovyWaveDefaults.minFrameStepNanos(fps)
                            val sinceLast = now - lastRenderNanos
                            if (forceDraw || sinceLast >= minStep) {
                                lastRenderNanos = now
                                elapsedTimeSeconds = baseTime + (now - startNanos) / 1_000_000_000f
                                dirty = false
                                GlDrawConfig(waveColors, surfaceWidth, surfaceHeight, elapsedTimeSeconds, drawNow = true)
                            } else {
                                val waitNanos = (interval - sinceLast).coerceAtLeast(MIN_WAIT_NANOS)
                                wakeUp.awaitNanos(waitNanos)
                                GlDrawConfig(waveColors, surfaceWidth, surfaceHeight, elapsedTimeSeconds, drawNow = false)
                            }
                        }
                    } else {
                        animating = false
                        dirty = false
                        GlDrawConfig(waveColors, surfaceWidth, surfaceHeight, elapsedTimeSeconds, drawNow = forceDraw)
                    }
                } ?: break

                if (!frameConfig.drawNow) continue

                GLES20.glViewport(0, 0, frameConfig.width, frameConfig.height)
                if (locResolution >= 0) {
                    GLES20.glUniform2f(locResolution, frameConfig.width.toFloat(), frameConfig.height.toFloat())
                }
                if (locTime >= 0) {
                    GLES20.glUniform1f(locTime, frameConfig.drawTime)
                }

                val colors = frameConfig.colors
                if (locDarkColor >= 0) {
                    GLES20.glUniform4f(
                        locDarkColor,
                        colors.dark.red, colors.dark.green, colors.dark.blue, colors.dark.alpha
                    )
                }
                if (locMedColor >= 0) {
                    GLES20.glUniform4f(
                        locMedColor,
                        colors.med.red, colors.med.green, colors.med.blue, colors.med.alpha
                    )
                }
                if (locLightColor >= 0) {
                    GLES20.glUniform4f(
                        locLightColor,
                        colors.light.red, colors.light.green, colors.light.blue, colors.light.alpha
                    )
                }
                if (locBgColor >= 0) {
                    GLES20.glUniform4f(
                        locBgColor,
                        colors.background.red, colors.background.green, colors.background.blue, colors.background.alpha
                    )
                }

                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

                if (!EGL14.eglSwapBuffers(eglDisplay, eglSurface)) {
                    val error = EGL14.eglGetError()
                    if (error == EGL14.EGL_BAD_SURFACE || error == EGL14.EGL_CONTEXT_LOST) {
                        Log.w(TAG, "EGL surface lost (error=$error), stopping GL thread")
                        break
                    }
                }
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (t: Throwable) {
            Log.w(TAG, "OpenGL wave background failed", t)
        } finally {
            if (program != 0) GLES20.glDeleteProgram(program)
            if (vertexShader != 0) GLES20.glDeleteShader(vertexShader)
            if (fragmentShader != 0) GLES20.glDeleteShader(fragmentShader)

            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(
                    eglDisplay,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT
                )
                if (eglSurface != EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroySurface(eglDisplay, eglSurface)
                }
                if (eglContext != EGL14.EGL_NO_CONTEXT) {
                    EGL14.eglDestroyContext(eglDisplay, eglContext)
                }
                EGL14.eglTerminate(eglDisplay)
            }
        }
    }

    private fun loadFragmentShader(): String? {
        cachedFragmentShader?.let { return it }
        return try {
            val loaded = context.resources.openRawResource(R.raw.groovy_waves_gl)
                .bufferedReader().use { it.readText() }
            cachedFragmentShader = loaded
            loaded
        } catch (e: Exception) {
            Log.w(TAG, "Unable to read groovy_waves_gl shader", e)
            null
        }
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader == 0) return 0
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.w(TAG, "Shader compilation failed: ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    private fun linkProgram(vertexShader: Int, fragmentShader: Int): Int {
        val program = GLES20.glCreateProgram()
        if (program == 0) return 0
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)
        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.w(TAG, "Program link failed: ${GLES20.glGetProgramInfoLog(program)}")
            GLES20.glDeleteProgram(program)
            return 0
        }
        return program
    }

    private fun createFullScreenQuadBuffer(): FloatBuffer =
        ByteBuffer.allocateDirect(FULLSCREEN_QUAD.size * Float.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(FULLSCREEN_QUAD)
                position(0)
            }

    private companion object {
        const val TAG = "GroovyWavesGlView"
        const val THREAD_JOIN_TIMEOUT_MS = 1000L
        const val MIN_WAIT_NANOS = 1_000_000L

        @Volatile
        var cachedFragmentShader: String? = null

        val FULLSCREEN_QUAD = floatArrayOf(
            -1f, -1f,
            1f, -1f,
            -1f, 1f,
            1f, 1f
        )

        const val VERTEX_SHADER_SOURCE = """
            attribute vec2 aPosition;
            void main() {
                gl_Position = vec4(aPosition, 0.0, 1.0);
            }
        """
    }
}

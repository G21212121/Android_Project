package com.boulderingapp.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.boulderingapp.R
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.ui.theme.LocalScreenAnimationsEnabled
import com.boulderingapp.ui.theme.WaveColors
import kotlinx.coroutines.isActive

@Composable
fun AppBackground(
    waveColors: WaveColors = BoulderingTheme.colors.wave,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val animationFps = BoulderingTheme.animationFps
    val screenAnimationsEnabled = LocalScreenAnimationsEnabled.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val targetFps = animationFps.fps
    val shouldAnimate = animated && screenAnimationsEnabled && targetFps != null

    Box(modifier = Modifier.fillMaxSize()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val context = LocalContext.current
            val rawShader = remember {
                try {
                    context.resources.openRawResource(R.raw.groovy_waves)
                        .bufferedReader().use { it.readText() }
                } catch (e: Exception) {
                    null
                }
            }

            if (rawShader != null) {
                val shader = remember(rawShader) { RuntimeShader(rawShader) }
                var time by remember { mutableFloatStateOf(0f) }

                LaunchedEffect(shouldAnimate, targetFps, lifecycleOwner) {
                    val fps = targetFps ?: return@LaunchedEffect
                    if (!shouldAnimate) return@LaunchedEffect

                    val minStepNanos = GroovyWaveDefaults.minFrameStepNanos(fps)

                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        val baseTime = time
                        var startNanos = 0L
                        var lastRenderNanos = 0L

                        while (isActive) {
                            withFrameNanos { frameNanos ->
                                if (startNanos == 0L) {
                                    startNanos = frameNanos
                                    lastRenderNanos = frameNanos
                                } else if (frameNanos - lastRenderNanos >= minStepNanos) {
                                    lastRenderNanos = frameNanos
                                    time = baseTime + (frameNanos - startNanos) / 1_000_000_000f
                                }
                            }
                        }
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    shader.setFloatUniform("iResolution", size.width, size.height)
                    shader.setFloatUniform("iTime", time)
                    shader.setFloatUniform(
                        "darkColor",
                        waveColors.dark.red,
                        waveColors.dark.green,
                        waveColors.dark.blue,
                        waveColors.dark.alpha
                    )
                    shader.setFloatUniform(
                        "medColor",
                        waveColors.med.red,
                        waveColors.med.green,
                        waveColors.med.blue,
                        waveColors.med.alpha
                    )
                    shader.setFloatUniform(
                        "lightColor",
                        waveColors.light.red,
                        waveColors.light.green,
                        waveColors.light.blue,
                        waveColors.light.alpha
                    )
                    shader.setFloatUniform(
                        "bgColor",
                        waveColors.background.red,
                        waveColors.background.green,
                        waveColors.background.blue,
                        waveColors.background.alpha
                    )
                    shader.setFloatUniform("waveScale", GroovyWaveDefaults.WAVE_SCALE)
                    shader.setFloatUniform("waviness", GroovyWaveDefaults.WAVINESS)
                    shader.setFloatUniform("angle", GroovyWaveDefaults.ANGLE)
                    shader.setIntUniform("direction", GroovyWaveDefaults.DIRECTION)

                    drawRect(brush = ShaderBrush(shader))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(waveColors.background)
                )
            }
        } else {
            // Tło bazowe zabezpiecza przed mignięciem przed pierwszą klatką OpenGL oraz w podglądzie Preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(waveColors.background)
            )
            if (!LocalInspectionMode.current) {
                GroovyWavesGlBackground(
                    waveColors = waveColors,
                    shouldAnimate = shouldAnimate,
                    targetFps = targetFps,
                    lifecycleOwner = lifecycleOwner
                )
            }
        }

        content()
    }
}

@Composable
private fun GroovyWavesGlBackground(
    waveColors: WaveColors,
    shouldAnimate: Boolean,
    targetFps: Int?,
    lifecycleOwner: LifecycleOwner
) {
    var isResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { source, _ ->
            isResumed = source.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val effectiveAnimate = shouldAnimate && isResumed

    AndroidView(
        factory = { context ->
            GroovyWavesGlView(
                context = context,
                initialColors = waveColors
            ).apply {
                updateConfig(
                    colors = waveColors,
                    animate = effectiveAnimate,
                    fps = targetFps
                )
            }
        },
        update = { view ->
            view.updateConfig(
                colors = waveColors,
                animate = effectiveAnimate,
                fps = targetFps
            )
        },
        onRelease = { view ->
            view.release()
        },
        modifier = Modifier.fillMaxSize()
    )
}

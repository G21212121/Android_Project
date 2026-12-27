package com.boulderingapp.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GroovyWaveShaderParityTest {

    @Test
    fun `frame pacing helpers compute expected intervals and guard non-positive fps`() {
        assertEquals(33_333_333L, GroovyWaveDefaults.frameIntervalNanos(30))
        assertEquals(16_666_666L, GroovyWaveDefaults.frameIntervalNanos(60))
        assertEquals(8_333_333L, GroovyWaveDefaults.frameIntervalNanos(120))
        assertEquals(1_000_000_000L, GroovyWaveDefaults.frameIntervalNanos(0))

        assertEquals(29_999_999L, GroovyWaveDefaults.minFrameStepNanos(30))
        assertEquals(14_999_999L, GroovyWaveDefaults.minFrameStepNanos(60))
    }

    @Test
    fun `glsl fragment shader matches agsl uniforms and math formulas`() {
        val rawDir = listOf(
            File("src/main/res/raw"),
            File("app/src/main/res/raw")
        ).firstOrNull { it.isDirectory }
            ?: error("Could not locate res/raw directory")

        val agsl = File(rawDir, "groovy_waves.agsl").readText()
        val glsl = File(rawDir, "groovy_waves_gl.frag").readText()

        val sharedUniformNames = listOf(
            "iResolution",
            "iTime",
            "darkColor",
            "medColor",
            "lightColor",
            "bgColor",
            "waveScale",
            "waviness",
            "angle",
            "direction"
        )
        sharedUniformNames.forEach { uniformName ->
            assertTrue("AGSL missing uniform $uniformName", agsl.contains("uniform ") && agsl.contains(uniformName))
            assertTrue("GLSL missing uniform $uniformName", glsl.contains("uniform ") && glsl.contains(uniformName))
        }

        val sharedFormulaSnippets = listOf(
            "vec3 p3 = fract(p.xyx * 0.1031);",
            "p3 += dot(p3, p3.yzx + 33.33);",
            "for (int i = 0; i < 5; i++)",
            "pos = pos * 2.0 + vec2(1.7, 9.2);",
            "float rad = angle * 3.14159265 / 180.0;",
            "vec2 rotP = vec2(cp.x * ca + cp.y * sa, -cp.x * sa + cp.y * ca);",
            "float time = iTime * 0.2;",
            "float numBands = 10.0;",
            "float displaced = bandY + disp * numBands * 0.3;"
        )
        sharedFormulaSnippets.forEach { snippet ->
            assertTrue("AGSL missing formula: $snippet", agsl.contains(snippet))
            assertTrue("GLSL missing formula: $snippet", glsl.contains(snippet))
        }

        assertTrue(
            "GLSL must flip Y coordinate to match AGSL top-left origin",
            glsl.contains("vec2(gl_FragCoord.x, dims.y - gl_FragCoord.y)")
        )
    }
}

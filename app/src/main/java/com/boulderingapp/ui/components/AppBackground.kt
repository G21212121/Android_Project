package com.boulderingapp.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalContext
import com.boulderingapp.R
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.ui.theme.WaveColors

@Composable
fun AppBackground(
    waveColors: WaveColors = BoulderingTheme.colors.wave,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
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

                if (animated) {
                    LaunchedEffect(Unit) {
                        val startTime = System.currentTimeMillis()
                        while (true) {
                            time = (System.currentTimeMillis() - startTime) / 1000f
                            withFrameNanos { }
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
                    shader.setFloatUniform("waveScale", 1.5f)
                    shader.setFloatUniform("waviness", 1.0f)
                    shader.setFloatUniform("angle", 180.0f)
                    shader.setIntUniform("direction", 2)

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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(waveColors.background)
            )
        }

        content()
    }
}

package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.ui.theme.BackgroundAnimationFps
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SettingsDialog(
    isDarkTheme: Boolean,
    animationFps: BackgroundAnimationFps,
    onDismiss: () -> Unit,
    onToggleTheme: () -> Unit,
    onAnimationFpsSelected: (BackgroundAnimationFps) -> Unit,
    onChangePasswordClick: () -> Unit,
    onLogOutClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header: "Settings" + red "X" button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.dangerContainer)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close settings",
                            tint = colors.dangerContent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 1. Theme Button
                Button(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = BoulderingButtonDefaults.themeToggleColors(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    ThemeIcon(
                        isDarkTheme = isDarkTheme,
                        tint = colors.themeToggleContent,
                        cutoutColor = colors.themeToggleContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Theme",
                        color = colors.themeToggleContent,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 2. Background Animation FPS Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Background animation",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = animationFps.label,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BackgroundAnimationFps.entries.forEach { option ->
                        val isSelected = option == animationFps
                        Surface(
                            onClick = { onAnimationFpsSelected(option) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 34.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    color = if (isSelected) colors.primaryButtonContent else colors.textSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. CHANGE PASSWORD Button
                Button(
                    onClick = onChangePasswordClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = BoulderingButtonDefaults.primaryActionColors()
                ) {
                    Text(
                        text = "CHANGE PASSWORD",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. LOG OUT Button
                Button(
                    onClick = onLogOutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = BoulderingButtonDefaults.dangerActionColors()
                ) {
                    Text(
                        text = "LOG OUT",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeIcon(
    isDarkTheme: Boolean,
    tint: Color,
    cutoutColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (isDarkTheme) {
            // Sun icon
            val coreRadius = size.minDimension * 0.22f
            drawCircle(color = tint, radius = coreRadius, center = center)
            val innerRay = size.minDimension * 0.33f
            val outerRay = size.minDimension * 0.46f
            for (i in 0 until 8) {
                val angle = (i * 45.0) * (PI / 180.0)
                val start = Offset(
                    x = center.x + (innerRay * cos(angle)).toFloat(),
                    y = center.y + (innerRay * sin(angle)).toFloat()
                )
                val end = Offset(
                    x = center.x + (outerRay * cos(angle)).toFloat(),
                    y = center.y + (outerRay * sin(angle)).toFloat()
                )
                drawLine(
                    color = tint,
                    start = start,
                    end = end,
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            // Crescent moon icon
            val moonRadius = size.minDimension * 0.4f
            drawCircle(color = tint, radius = moonRadius, center = center)
            drawCircle(
                color = cutoutColor,
                radius = moonRadius * 0.85f,
                center = Offset(center.x + moonRadius * 0.45f, center.y - moonRadius * 0.25f)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun SettingsDialogDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        SettingsDialog(
            isDarkTheme = true,
            animationFps = BackgroundAnimationFps.FPS_60,
            onDismiss = {},
            onToggleTheme = {},
            onAnimationFpsSelected = {},
            onChangePasswordClick = {},
            onLogOutClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun SettingsDialogLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        SettingsDialog(
            isDarkTheme = false,
            animationFps = BackgroundAnimationFps.FPS_30,
            onDismiss = {},
            onToggleTheme = {},
            onAnimationFpsSelected = {},
            onChangePasswordClick = {},
            onLogOutClick = {}
        )
    }
}

package com.boulderingapp.ui.screens.training.shared.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Dostępne presety w oknie ADD SECTION (kolejność zgodna z wyborem użytkownika)
enum class SectionPreset(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    BOULDERING(
        title = "BOULDERING",
        subtitle = "Routes, grades, attempts & media",
        icon = Icons.Outlined.Terrain
    ),
    WEIGHTLIFTING(
        title = "WEIGHTLIFTING",
        subtitle = "Sets, reps or time & weight",
        icon = Icons.Outlined.FitnessCenter
    ),
    HANGBOARD(
        title = "HANGBOARD",
        subtitle = "Grip, fingers, edge width & slope",
        icon = Icons.Outlined.PanTool
    ),
    STRETCHING(
        title = "STRETCHING",
        subtitle = "Timed holds & mobility",
        icon = Icons.Outlined.SelfImprovement
    ),
    WARM_UP(
        title = "WARM UP",
        subtitle = "General warm-up exercises",
        icon = Icons.Outlined.Whatshot
    )
}

@Composable
fun AddSectionDialog(
    onDismiss: () -> Unit,
    onSelectPreset: (SectionPreset) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AddSectionDialogContent(
            onDismiss = onDismiss,
            onSelectPreset = onSelectPreset,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun AddSectionDialogContent(
    onDismiss: () -> Unit,
    onSelectPreset: (SectionPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Add Section",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close add section",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SectionPreset.entries.forEach { preset ->
                    Surface(
                        onClick = { onSelectPreset(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.innerSurface,
                        border = BorderStroke(1.dp, colors.dialogBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryButtonContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = preset.icon,
                                        contentDescription = null,
                                        tint = colors.primaryButtonContent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, name = "AddSection - Dark")
@Composable
private fun AddSectionDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            AddSectionDialogContent(
                onDismiss = {},
                onSelectPreset = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "AddSection - Light")
@Composable
private fun AddSectionLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            AddSectionDialogContent(
                onDismiss = {},
                onSelectPreset = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

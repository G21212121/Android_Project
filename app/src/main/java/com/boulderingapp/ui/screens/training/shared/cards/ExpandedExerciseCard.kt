package com.boulderingapp.ui.screens.training.shared.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.ui.screens.training.shared.components.ExerciseSeriesTable
import com.boulderingapp.ui.screens.training.shared.components.buttons.NotePinButton
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta ćwiczenia w trybie rozwiniętym (edycja nazwy, Reps/Time, notatki z pinezką, usuwanie serii i ćwiczenia)
@Composable
fun ExpandedExerciseCard(
    exercise: Exercise,
    onNameChange: (String) -> Unit,
    onMetricTypeChange: (ExerciseMetricType) -> Unit,
    onUsesBodyWeightChange: (Boolean) -> Unit = {},
    onNoteChange: (String) -> Unit,
    onClearNote: () -> Unit,
    onPinNoteClick: () -> Unit,
    onAddSeriesClick: () -> Unit,
    onSeriesChange: (ExerciseSeries) -> Unit,
    onDeleteSeriesClick: (seriesId: String) -> Unit,
    onDeleteExerciseClick: () -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    BasicTextField(
                        value = exercise.name,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (exercise.name.isEmpty()) {
                                    Text(
                                        text = "Exercise name...",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                Surface(
                    onClick = onDeleteExerciseClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete exercise",
                            tint = colors.dangerContent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Mode:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                ExerciseMetricType.entries.forEach { metric ->
                    val isSelected = exercise.metricType == metric
                    Surface(
                        onClick = { onMetricTypeChange(metric) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = metric.columnLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Load:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                listOf(
                    false to "Weight (kg)",
                    true to "BW (±kg)"
                ).forEach { (useBw, label) ->
                    val isSelected = exercise.usesBodyWeight == useBw
                    Surface(
                        onClick = { onUsesBodyWeightChange(useBw) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.innerSurface,
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Text(
                        text = "Note:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )

                    BasicTextField(
                        value = exercise.note.orEmpty(),
                        onValueChange = onNoteChange,
                        singleLine = false,
                        maxLines = 3,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (exercise.note.isNullOrEmpty()) {
                                    Text(
                                        text = "Add note...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    NotePinButton(
                        isPinned = exercise.isNotePinned,
                        enabled = !exercise.note.isNullOrBlank(),
                        onClick = onPinNoteClick
                    )

                    Surface(
                        onClick = onClearNote,
                        shape = RoundedCornerShape(6.dp),
                        color = colors.dangerContainer,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Clear note",
                                tint = colors.dangerContent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            ExerciseSeriesTable(
                seriesList = exercise.series,
                metricType = exercise.metricType,
                usesBodyWeight = exercise.usesBodyWeight,
                showDeleteRowButton = true,
                onSeriesChange = onSeriesChange,
                onDeleteSeriesClick = onDeleteSeriesClick
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallAddPillBtn(
                    text = "+ Add series",
                    onClick = onAddSeriesClick
                )

                Surface(
                    onClick = onCollapseClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.sendTopBadge,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done editing exercise",
                            tint = colors.sendBadgeContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Preview ---

@Composable
private fun ExpandedExercisePreviewContent() {
    val editingTimeExercise = Exercise(
        id = "preview-expanded-ex-1",
        name = "Plank",
        metricType = ExerciseMetricType.TIME,
        note = "Rest 60s between sets",
        isNotePinned = true,
        series = listOf(
            ExerciseSeries(seriesCount = 3, durationSeconds = 45, weightKg = null),
            ExerciseSeries(seriesCount = 1, durationSeconds = 60, weightKg = 5f)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ExpandedExerciseCard(
                exercise = editingTimeExercise,
                onNameChange = {},
                onMetricTypeChange = {},
                onNoteChange = {},
                onClearNote = {},
                onPinNoteClick = {},
                onAddSeriesClick = {},
                onSeriesChange = {},
                onDeleteSeriesClick = {},
                onDeleteExerciseClick = {},
                onCollapseClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ExpandedExercise - Dark")
@Composable
private fun ExpandedExerciseDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ExpandedExercisePreviewContent()
    }
}

@Preview(showBackground = true, name = "ExpandedExercise - Light")
@Composable
private fun ExpandedExerciseLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ExpandedExercisePreviewContent()
    }
}

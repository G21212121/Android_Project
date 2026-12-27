package com.boulderingapp.ui.screens.training.shared.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.ui.screens.training.shared.components.ExerciseSeriesTable
import com.boulderingapp.ui.screens.training.shared.components.buttons.EditCircleBtn
import com.boulderingapp.ui.screens.training.shared.components.buttons.NotePinButton
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta ćwiczenia w trybie zwiniętym (podgląd + szybkie wpisywanie serii na żywo lub tryb readOnly w historii)
@Composable
fun CollapsedExerciseCard(
    exercise: Exercise,
    onEditClick: () -> Unit = {},
    onAddSeriesClick: () -> Unit = {},
    onSeriesChange: (ExerciseSeries) -> Unit = {},
    onPinNoteClick: () -> Unit = {},
    readOnly: Boolean = false,
    showCompletionToggle: Boolean = false,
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
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                if (exercise.usesBodyWeight) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.tagChipContainer,
                        border = BorderStroke(1.dp, colors.dialogBorder)
                    ) {
                        Text(
                            text = "BW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                if (!readOnly) {
                    EditCircleBtn(
                        onClick = onEditClick,
                        contentDescription = "Edit ${exercise.name}"
                    )
                }
            }

            exercise.note?.takeIf { it.isNotBlank() }?.let { note ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 10.dp,
                                end = if (readOnly) 10.dp else 4.dp,
                                top = if (readOnly) 6.dp else 4.dp,
                                bottom = if (readOnly) 6.dp else 4.dp
                            )
                    ) {
                        Text(
                            text = "Note: $note",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )

                        if (!readOnly) {
                            NotePinButton(
                                isPinned = exercise.isNotePinned,
                                onClick = onPinNoteClick
                            )
                        }
                    }
                }
            }

            ExerciseSeriesTable(
                seriesList = exercise.series,
                metricType = exercise.metricType,
                usesBodyWeight = exercise.usesBodyWeight,
                showCompletionToggle = showCompletionToggle,
                readOnly = readOnly,
                onSeriesChange = onSeriesChange
            )

            if (!readOnly) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallAddPillBtn(
                        text = "+ Add series",
                        onClick = onAddSeriesClick
                    )
                }
            }
        }
    }
}

// --- Preview ---

@Composable
private fun CollapsedExercisePreviewContent() {
    val repsExercise = Exercise(
        id = "preview-collapsed-ex-1",
        name = "Exercise nr. 1",
        metricType = ExerciseMetricType.REPS,
        note = "Keep shoulders engaged",
        isNotePinned = true,
        series = listOf(
            ExerciseSeries(seriesCount = 1, reps = 15, weightKg = 15f),
            ExerciseSeries(seriesCount = 1, reps = 15, weightKg = 20f)
        )
    )
    val timeExercise = Exercise(
        id = "preview-collapsed-ex-2",
        name = "Plank",
        metricType = ExerciseMetricType.TIME,
        note = null,
        series = listOf(
            ExerciseSeries(seriesCount = 3, durationSeconds = 45, weightKg = null)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            CollapsedExerciseCard(
                exercise = repsExercise,
                onEditClick = {},
                onAddSeriesClick = {}
            )

            CollapsedExerciseCard(
                exercise = timeExercise,
                readOnly = true
            )
        }
    }
}

@Preview(showBackground = true, name = "CollapsedExercise - Dark")
@Composable
private fun CollapsedExerciseDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CollapsedExercisePreviewContent()
    }
}

@Preview(showBackground = true, name = "CollapsedExercise - Light")
@Composable
private fun CollapsedExerciseLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CollapsedExercisePreviewContent()
    }
}

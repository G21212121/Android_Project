package com.boulderingapp.ui.screens.training.cards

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
import com.boulderingapp.ui.screens.training.components.EditCircleBtn
import com.boulderingapp.ui.screens.training.components.ExerciseSeriesTable
import com.boulderingapp.ui.screens.training.components.NotePinButton
import com.boulderingapp.ui.screens.training.components.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta ćwiczenia w trybie zwiniętym (podgląd + szybkie wpisywanie serii na żywo)
@Composable
fun CollapsedExerciseCard(
    exercise: Exercise,
    onEditClick: () -> Unit,
    onAddSeriesClick: () -> Unit,
    onSeriesChange: (ExerciseSeries) -> Unit = {},
    onPinNoteClick: () -> Unit = {},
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
            // 1. Nagłówek karty: nazwa ćwiczenia + przycisk wejścia w edycję
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                EditCircleBtn(
                    onClick = onEditClick,
                    contentDescription = "Edit ${exercise.name}"
                )
            }

            // 2. Opcjonalna notatka z przyciskiem przypięcia do planu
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
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "Note: $note",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )

                        NotePinButton(
                            isPinned = exercise.isNotePinned,
                            onClick = onPinNoteClick
                        )
                    }
                }
            }

            // 3. Tabelka serii (Series | Reps lub Time (s) | Weight)
            ExerciseSeriesTable(
                seriesList = exercise.series,
                metricType = exercise.metricType,
                onSeriesChange = onSeriesChange
            )

            // 4. Dolny wyśrodkowany przycisk "+ Add series"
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
                onEditClick = {},
                onAddSeriesClick = {}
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

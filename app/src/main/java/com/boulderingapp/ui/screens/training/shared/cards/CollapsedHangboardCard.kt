package com.boulderingapp.ui.screens.training.shared.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.formatFingersSummary
import com.boulderingapp.ui.screens.training.shared.components.ExerciseSeriesTable
import com.boulderingapp.ui.screens.training.shared.components.buttons.EditCircleBtn
import com.boulderingapp.ui.screens.training.shared.components.buttons.NotePinButton
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta ćwiczenia w sekcji HANGBOARD w trybie zwiniętym (podgląd parametrów chwytu + serie lub tryb readOnly w historii)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollapsedHangboardCard(
    exercise: HangboardExercise,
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                if (!readOnly) {
                    EditCircleBtn(
                        onClick = onEditClick,
                        contentDescription = "Edit ${exercise.name}"
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HangboardSpecPill(text = exercise.hand.badgeLabel)
                HangboardSpecPill(text = exercise.gripType.label)
                HangboardSpecPill(text = exercise.fingers.formatFingersSummary())
                exercise.edgeWidthMm?.let { widthMm ->
                    HangboardSpecPill(text = "$widthMm mm")
                }
                if (exercise.slopeAngleDeg > 0) {
                    HangboardSpecPill(text = "${exercise.slopeAngleDeg}° slope")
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
                usesBodyWeight = true,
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

@Composable
private fun HangboardSpecPill(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.tagChipContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// --- Preview ---

@Composable
private fun CollapsedHangboardPreviewContent() {
    val maxHang = HangboardExercise(
        id = "preview-hb-1",
        name = "Max Hangs",
        gripType = HangboardGripType.HALF_CRIMP,
        fingers = HangboardFinger.DEFAULT_FOUR,
        edgeWidthMm = 20,
        slopeAngleDeg = 0,
        metricType = ExerciseMetricType.TIME,
        note = "3 min rest between sets",
        isNotePinned = true,
        series = listOf(
            ExerciseSeries(seriesCount = 3, durationSeconds = 10, weightKg = 10f),
            ExerciseSeries(seriesCount = 2, durationSeconds = 10, weightKg = 15f)
        )
    )
    val sloperPullups = HangboardExercise(
        id = "preview-hb-2",
        name = "Sloper Pull-ups",
        hand = HangboardHand.LEFT,
        gripType = HangboardGripType.SLOPER,
        fingers = setOf(HangboardFinger.INDEX, HangboardFinger.MIDDLE, HangboardFinger.RING),
        edgeWidthMm = null,
        slopeAngleDeg = 30,
        metricType = ExerciseMetricType.REPS,
        series = listOf(
            ExerciseSeries(seriesCount = 3, reps = 6, weightKg = null)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            CollapsedHangboardCard(
                exercise = maxHang,
                onEditClick = {},
                onAddSeriesClick = {}
            )

            CollapsedHangboardCard(
                exercise = sloperPullups,
                readOnly = true
            )
        }
    }
}

@Preview(showBackground = true, name = "CollapsedHangboard - Dark")
@Composable
private fun CollapsedHangboardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CollapsedHangboardPreviewContent()
    }
}

@Preview(showBackground = true, name = "CollapsedHangboard - Light")
@Composable
private fun CollapsedHangboardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CollapsedHangboardPreviewContent()
    }
}

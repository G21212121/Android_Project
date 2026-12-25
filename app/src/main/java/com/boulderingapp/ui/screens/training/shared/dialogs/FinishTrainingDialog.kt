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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.TrainingSummary
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun FinishTrainingDialog(
    summary: TrainingSummary,
    onContinue: () -> Unit,
    onRequestDiscard: () -> Unit,
    onSaveAndUpdatePlan: () -> Unit,
    onSaveAndCreateNewPlan: (planName: String) -> Unit,
    onSaveWithoutChangingPlan: () -> Unit
) {
    Dialog(
        onDismissRequest = onContinue,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FinishTrainingDialogContent(
            summary = summary,
            onContinue = onContinue,
            onRequestDiscard = onRequestDiscard,
            onSaveAndUpdatePlan = onSaveAndUpdatePlan,
            onSaveAndCreateNewPlan = onSaveAndCreateNewPlan,
            onSaveWithoutChangingPlan = onSaveWithoutChangingPlan,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun FinishTrainingDialogContent(
    summary: TrainingSummary,
    onContinue: () -> Unit,
    onRequestDiscard: () -> Unit,
    onSaveAndUpdatePlan: () -> Unit,
    onSaveAndCreateNewPlan: (planName: String) -> Unit,
    onSaveWithoutChangingPlan: () -> Unit,
    initialStep: FinishDialogStep = FinishDialogStep.SUMMARY,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    var step by remember(summary) { mutableStateOf(initialStep) }
    var newPlanName by remember(summary.title) {
        val base = summary.title.ifBlank { "Training Plan" }
        mutableStateOf("$base (new)")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // 1. Nagłówek: nazwa treningu + zatrzymany timer + przycisk X
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 36.dp)
                ) {
                    Text(
                        text = summary.title.ifBlank { "Training Summary" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Training duration",
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = summary.formattedDuration,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onContinue)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Continue training",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colors.divider)

            // 2. Statystyki podsumowania (bouldering lub volume siłowe + hangboard)
            if (summary.hasBouldering) {
                BoulderingSummaryGrid(summary = summary)
            } else {
                NonBoulderingVolumeSummary(summary = summary)
            }

            HorizontalDivider(thickness = 1.dp, color = colors.divider)

            // 3. Przyciski akcji (wydzielone do FinishTrainingButtons.kt)
            FinishTrainingButtons(
                step = step,
                hasSourcePlan = summary.hasSourcePlan,
                newPlanName = newPlanName,
                onNewPlanNameChange = { newPlanName = it },
                onGoToSaveOptions = { step = FinishDialogStep.SAVE_OPTIONS },
                onGoToNewPlanName = { step = FinishDialogStep.NEW_PLAN_NAME },
                onContinue = onContinue,
                onRequestDiscard = onRequestDiscard,
                onSaveAndUpdatePlan = onSaveAndUpdatePlan,
                onSaveAndCreateNewPlan = onSaveAndCreateNewPlan,
                onSaveWithoutChangingPlan = onSaveWithoutChangingPlan
            )
        }
    }
}

@Composable
private fun BoulderingSummaryGrid(summary: TrainingSummary) {
    val flashLabel = if (summary.flashCount == 1) "1 flash" else "${summary.flashCount} flashes"
    val avgTitle = when {
        summary.topAverageCount >= 8 -> "Top 8 avg"
        summary.topAverageCount in 1..7 -> "Avg (top ${summary.topAverageCount})"
        else -> "Top 8 avg"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SummaryStatCard(
                label = "Sends",
                value = summary.totalSends.toString(),
                subtitle = flashLabel,
                modifier = Modifier.weight(1f)
            )
            SummaryStatCard(
                label = "Attempts",
                value = summary.totalAttempts.toString(),
                subtitle = "total tries",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SummaryStatCard(
                label = "Best grade",
                value = summary.bestGrade?.label ?: "—",
                subtitle = "hardest send",
                modifier = Modifier.weight(1f)
            )
            SummaryStatCard(
                label = avgTitle,
                value = summary.topAverageGrade?.label ?: "—",
                subtitle = "hardest sends",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NonBoulderingVolumeSummary(summary: TrainingSummary) {
    val colors = BoulderingTheme.colors

    if (!summary.hasExercises && !summary.hasHangboard) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.innerSurface,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "No routes or exercises logged yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
        return
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (summary.hasExercises) {
            val primaryValue = when {
                summary.exerciseTotalVolumeKg > 0f -> "${formatVolumeKg(summary.exerciseTotalVolumeKg)} kg"
                summary.exerciseTotalReps > 0 -> "${summary.exerciseTotalReps} reps"
                else -> formatDurationShort(summary.exerciseTotalTimeSeconds)
            }
            val baseSub = "${summary.exerciseCount} ex. · ${summary.exerciseTotalSets} sets"
            val subtitle = if (summary.exerciseTotalVolumeKg > 0f && summary.exerciseTotalTimeSeconds > 0) {
                "$baseSub · ${formatDurationShort(summary.exerciseTotalTimeSeconds)}"
            } else {
                baseSub
            }

            SummaryStatCard(
                label = "Exercises volume",
                value = primaryValue,
                subtitle = subtitle,
                modifier = Modifier.weight(1f)
            )
        }

        if (summary.hasHangboard) {
            val primaryValue = when {
                summary.hangboardTotalTimeSeconds > 0 -> formatDurationShort(summary.hangboardTotalTimeSeconds)
                else -> "${summary.hangboardTotalReps} reps"
            }
            val hangWord = if (summary.hangboardCount == 1) "hang" else "hangs"
            val baseSub = "${summary.hangboardCount} $hangWord · ${summary.hangboardTotalSets} sets"
            val subtitle = if (summary.hangboardTotalTimeSeconds > 0 && summary.hangboardTotalReps > 0) {
                "$baseSub · ${summary.hangboardTotalReps} reps"
            } else {
                baseSub
            }

            SummaryStatCard(
                label = "Hangboard volume",
                value = primaryValue,
                subtitle = subtitle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.innerSurface,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatVolumeKg(volumeKg: Float): String {
    val rounded = (volumeKg * 10f).roundToInt() / 10f
    return if (abs(rounded - rounded.toInt()) < 0.05f) {
        rounded.toInt().toString()
    } else {
        "%.1f".format(rounded)
    }
}

private fun formatDurationShort(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return if (minutes > 0) {
        "${minutes}m %02ds".format(seconds)
    } else {
        "${seconds}s"
    }
}

// --- Preview ---

private fun sampleBoulderingSummary() = TrainingSummary(
    title = "Plan A",
    durationSeconds = 4139L,
    hasSourcePlan = true,
    hasBouldering = true,
    totalSends = 6,
    flashCount = 2,
    totalAttempts = 15,
    bestGrade = ClimbGrade.G6C,
    topAverageGrade = ClimbGrade.G6A_PLUS,
    topAverageCount = 6,
    hasExercises = true,
    exerciseCount = 2,
    exerciseTotalSets = 3,
    exerciseTotalVolumeKg = 525f,
    exerciseTotalReps = 42,
    exerciseTotalTimeSeconds = 0,
    hasHangboard = false,
    hangboardCount = 0,
    hangboardTotalSets = 0,
    hangboardTotalTimeSeconds = 0,
    hangboardTotalReps = 0
)

private fun sampleVolumeSummary() = TrainingSummary(
    title = "Strength & Hangboard",
    durationSeconds = 3120L,
    hasSourcePlan = true,
    hasBouldering = false,
    totalSends = 0,
    flashCount = 0,
    totalAttempts = 0,
    bestGrade = null,
    topAverageGrade = null,
    topAverageCount = 0,
    hasExercises = true,
    exerciseCount = 3,
    exerciseTotalSets = 9,
    exerciseTotalVolumeKg = 1840f,
    exerciseTotalReps = 90,
    exerciseTotalTimeSeconds = 0,
    hasHangboard = true,
    hangboardCount = 2,
    hangboardTotalSets = 10,
    hangboardTotalTimeSeconds = 110,
    hangboardTotalReps = 0
)

@Preview(showBackground = true, name = "FinishDialog - Bouldering Dark")
@Composable
private fun FinishDialogBoulderingDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            FinishTrainingDialogContent(
                summary = sampleBoulderingSummary(),
                onContinue = {},
                onRequestDiscard = {},
                onSaveAndUpdatePlan = {},
                onSaveAndCreateNewPlan = {},
                onSaveWithoutChangingPlan = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "FinishDialog - Save Options Light")
@Composable
private fun FinishDialogSaveOptionsLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            FinishTrainingDialogContent(
                summary = sampleBoulderingSummary(),
                initialStep = FinishDialogStep.SAVE_OPTIONS,
                onContinue = {},
                onRequestDiscard = {},
                onSaveAndUpdatePlan = {},
                onSaveAndCreateNewPlan = {},
                onSaveWithoutChangingPlan = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "FinishDialog - Volume Dark")
@Composable
private fun FinishDialogVolumeDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            FinishTrainingDialogContent(
                summary = sampleVolumeSummary(),
                onContinue = {},
                onRequestDiscard = {},
                onSaveAndUpdatePlan = {},
                onSaveAndCreateNewPlan = {},
                onSaveWithoutChangingPlan = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

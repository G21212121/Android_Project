package com.boulderingapp.ui.screens.training.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingSummary
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

private val SESSION_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun formatSessionDate(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(SESSION_DATE_FORMATTER)

// Pojedyncza karta zakończonego treningu na liście historii
@Composable
fun HistoryTrainingCard(
    item: HistorySessionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val summary = item.summary
    val dateLabel = remember(item.startedAtMillis) { formatSessionDate(item.startedAtMillis) }
    val sectionsSubtitle = remember(item.sectionTitles) {
        item.sectionTitles.joinToString(" · ")
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // 1. Nagłówek: nazwa treningu, data, czas trwania i strzałka szczegółów
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = summary.title.ifBlank { "Training" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$dateLabel ·",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Duration",
                            tint = colors.textMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = summary.formattedDuration,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }

                    if (sectionsSubtitle.isNotEmpty()) {
                        Text(
                            text = sectionsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Open training details",
                    tint = colors.textMuted,
                    modifier = Modifier.size(24.dp)
                )
            }

            // 2. Kompaktowy pasek podsumowania statystyk
            HistoryCardSummaryStrip(summary = summary)
        }
    }
}

@Composable
private fun HistoryCardSummaryStrip(summary: TrainingSummary) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.innerSurface,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (summary.hasBouldering) {
            val avgLabel = when {
                summary.topAverageCount >= 8 -> "Top 8 avg"
                summary.topAverageCount in 1..7 -> "Avg (top ${summary.topAverageCount})"
                else -> "Top 8 avg"
            }
            val flashNote = if (summary.flashCount == 1) "1 flash" else "${summary.flashCount} flashes"

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                HistoryMetricColumn(
                    label = "Sends",
                    value = summary.totalSends.toString(),
                    subValue = flashNote,
                    modifier = Modifier.weight(1f)
                )
                HistoryMetricColumn(
                    label = "Best grade",
                    value = summary.bestGrade?.label ?: "—",
                    subValue = "${summary.totalAttempts} att.",
                    modifier = Modifier.weight(1f)
                )
                HistoryMetricColumn(
                    label = avgLabel,
                    value = summary.topAverageGrade?.label ?: "—",
                    subValue = "hardest",
                    modifier = Modifier.weight(1f)
                )
            }
        } else if (summary.hasExercises || summary.hasHangboard) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (summary.hasExercises) {
                    val primary = when {
                        summary.exerciseTotalVolumeKg > 0f -> "${formatKg(summary.exerciseTotalVolumeKg)} kg"
                        summary.exerciseTotalReps > 0 -> "${summary.exerciseTotalReps} reps"
                        else -> formatShortSeconds(summary.exerciseTotalTimeSeconds)
                    }
                    HistoryMetricColumn(
                        label = "Exercises volume",
                        value = primary,
                        subValue = "${summary.exerciseCount} ex. · ${summary.exerciseTotalSets} sets",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (summary.hasHangboard) {
                    val primary = when {
                        summary.hangboardTotalTimeSeconds > 0 -> formatShortSeconds(summary.hangboardTotalTimeSeconds)
                        summary.hangboardTotalVolumeKg > 0f -> "${formatKg(summary.hangboardTotalVolumeKg)} kg"
                        else -> "${summary.hangboardTotalReps} reps"
                    }
                    val loadPart = summary.hangboardAvgLoadKg?.let { "${formatKg(it)} kg avg · " }.orEmpty()
                    HistoryMetricColumn(
                        label = "Hangboard volume",
                        value = primary,
                        subValue = "$loadPart${summary.hangboardTotalSets} sets",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Text(
                text = "No logged routes or sets",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun HistoryMetricColumn(
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
        modifier = modifier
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
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Normal,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatKg(volumeKg: Float): String {
    val rounded = (volumeKg * 10f).roundToInt() / 10f
    return if (abs(rounded - rounded.toInt()) < 0.05f) {
        rounded.toInt().toString()
    } else {
        "%.1f".format(rounded)
    }
}

private fun formatShortSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return if (minutes > 0) "${minutes}m %02ds".format(seconds) else "${seconds}s"
}

// --- Preview ---

@Preview(showBackground = true, name = "HistoryCard - Dark")
@Composable
private fun HistoryCardDarkPreview() {
    val sessions = FakeTrainingRepository.createSampleFinishedSessions()
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                sessions.forEach { session ->
                    HistoryTrainingCard(
                        item = HistorySessionItem(
                            sessionId = session.id,
                            startedAtMillis = session.startedAtMillis,
                            summary = session.toSummary(session.durationSeconds),
                            sectionTitles = session.sections.map { it.title }
                        ),
                        onClick = {}
                    )
                }
            }
        }
    }
}

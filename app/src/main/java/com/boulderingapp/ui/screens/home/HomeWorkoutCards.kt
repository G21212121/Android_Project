package com.boulderingapp.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CalendarToday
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.TrainingSummary
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val HOME_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun formatHomeDate(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(HOME_DATE_FORMATTER)

private fun buildLastWorkoutMetrics(summary: TrainingSummary): String = when {
    summary.hasBouldering -> {
        val sends = if (summary.totalSends == 1) "1 send" else "${summary.totalSends} sends"
        val best = summary.bestGrade?.let { " · Best ${it.label}" }.orEmpty()
        "$sends$best"
    }

    summary.hasExercises || summary.hasHangboard -> {
        val exCount = summary.exerciseCount + summary.hangboardCount
        val setsCount = summary.exerciseTotalSets + summary.hangboardTotalSets
        "$exCount ex. · $setsCount sets"
    }

    else -> "No logged items"
}

// Karta ostatniego zakończonego treningu na HomeScreen
@Composable
fun LastWorkoutHomeCard(
    lastWorkout: LastWorkoutPreview?,
    onClick: (sessionId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    if (lastWorkout == null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "No completed workouts yet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
                Text(
                    text = "Your most recent finished workout will appear here",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )
            }
        }
        return
    }

    val dateLabel = remember(lastWorkout.startedAtMillis) {
        formatHomeDate(lastWorkout.startedAtMillis)
    }
    val metricsLabel = remember(lastWorkout.summary) {
        buildLastWorkoutMetrics(lastWorkout.summary)
    }

    Surface(
        onClick = { onClick(lastWorkout.sessionId) },
        shape = RoundedCornerShape(16.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastWorkout.summary.title.ifBlank { "Training" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${lastWorkout.summary.formattedDuration}  ·  $metricsLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Open last workout details",
                tint = colors.textMuted,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// Karta zaplanowanego planu treningowego (wyświetlana pod "Start your workout:")
@Composable
fun ScheduledPlanHomeCard(
    scheduled: ScheduledPlanPreview,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val dayName = remember(scheduled.scheduledDay) {
        scheduled.scheduledDay.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    }
    val dayLabel = if (scheduled.isToday) "Today · $dayName" else "Next · $dayName"
    val sectionsCount = scheduled.plan.sections.size
    val sectionsLabel = when (sectionsCount) {
        0 -> null
        1 -> "1 section"
        else -> "$sectionsCount sections"
    }

    Surface(
        onClick = onStartClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = scheduled.plan.name.ifBlank { "Training Plan" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = if (scheduled.isToday) colors.sendTopBadge else colors.primaryButtonContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (sectionsLabel != null) "$dayLabel · $sectionsLabel" else dayLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (scheduled.isToday) colors.sendTopBadge else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = onStartClick,
                shape = CircleShape,
                color = colors.sendTopBadge,
                shadowElevation = 3.dp,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start ${scheduled.plan.name}",
                        tint = colors.sendBadgeContent,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

// Karta zastępcza, gdy użytkownik nie ma jeszcze zaplanowanego planu na żaden dzień tygodnia
@Composable
fun NoScheduledPlanHomeCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "No scheduled workout",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Tap to start an empty workout or schedule a plan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Open workout plans",
                tint = colors.textMuted,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// Karta aktywnego treningu (wyświetlana pod "Continue your workout:")
@Composable
fun ActiveWorkoutHomeCard(
    activeWorkout: ActiveWorkoutPreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            // 1. Nazwa aktywnego treningu + wskaźnik aktywności + timer na żywo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(colors.sendTopBadge)
                )

                Text(
                    text = activeWorkout.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Elapsed time",
                            tint = colors.sendTopBadge,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = activeWorkout.formattedTime,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // 2. Statystyki postępu:
            // - sam bouldering -> Routes + Attempts
            // - bouldering + ćwiczenia siłowe/hangboard -> oba wiersze
            // - brak boulderingu -> Exercises X/Y + Sets A/B
            val showBoulderingStats = activeWorkout.hasBouldering
            val showExerciseStats = activeWorkout.totalExercises > 0 ||
                (!activeWorkout.hasBouldering && activeWorkout.hasSections)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showBoulderingStats || showExerciseStats) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (showBoulderingStats) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HomeStatPill(
                                    label = "Routes",
                                    value = activeWorkout.routesDone.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                HomeStatPill(
                                    label = "Attempts",
                                    value = activeWorkout.totalAttempts.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (showExerciseStats) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HomeStatPill(
                                    label = "Exercises",
                                    value = "${activeWorkout.completedExercises} / ${activeWorkout.totalExercises}",
                                    modifier = Modifier.weight(1f)
                                )
                                HomeStatPill(
                                    label = "Sets",
                                    value = "${activeWorkout.completedSets} / ${activeWorkout.totalSets}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Empty workout · Tap to add sections",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Continue workout",
                    tint = colors.textMuted,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.innerSurface,
        border = BorderStroke(1.dp, colors.divider),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = "$label: ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                color = colors.textMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

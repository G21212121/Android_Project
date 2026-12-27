package com.boulderingapp.ui.screens.training.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSummary
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedBoulderingCard
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedExerciseCard
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedHangboardCard
import com.boulderingapp.ui.screens.training.shared.components.buttons.EditCircleBtn
import com.boulderingapp.ui.screens.training.shared.components.headers.SectionHeader
import com.boulderingapp.ui.screens.training.shared.dialogs.MediaViewerDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.TrainingConfirmDialog
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DETAILS_BOTTOM_TAIL_KEY = "details_bottom_background_tail"
private val DETAILS_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun formatDetailsDate(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DETAILS_DATE_FORMATTER)

@Composable
fun TrainingDetailsScreen(
    uiState: TrainingDetailsUiState,
    onBackClick: () -> Unit,
    onOpenMediaViewer: (List<TrainingMedia>) -> Unit = {},
    onDismissMediaViewer: () -> Unit = {},
    onRequestEdit: () -> Unit = {},
    onDismissEdit: () -> Unit = {},
    onConfirmEdit: (sessionId: String) -> Unit = {},
    onRequestDelete: () -> Unit = {},
    onDismissDelete: () -> Unit = {},
    onConfirmDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val session = uiState.session
    val summary = uiState.summary

    AppBackground(animated = false) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            val topInset = innerPadding.calculateTopPadding() + 8.dp
            val bottomTailHeight = innerPadding.calculateBottomPadding() + 8.dp

            when {
                uiState.isLoading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        CircularProgressIndicator(color = colors.textPrimary)
                    }
                }

                session == null || summary == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topInset)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .background(colors.cardContainer)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            TrainingDetailsHeader(
                                title = "Training Details",
                                dateLabel = "",
                                formattedDuration = "",
                                showActions = false,
                                onBackClick = onBackClick,
                                onEditClick = {},
                                onDeleteClick = {}
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 8.dp, bottom = bottomTailHeight)
                                .background(colors.cardContainer)
                        ) {
                            Text(
                                text = "Training not found",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textMuted
                            )
                        }
                    }
                }

                else -> {
                    val dateLabel = remember(session.startedAtMillis) {
                        formatDetailsDate(session.startedAtMillis)
                    }
                    val listState = rememberLazyListState()
                    val density = LocalDensity.current
                    val sideInsetPx = with(density) { 8.dp.toPx() }
                    val bottomTailHeightPx = with(density) { bottomTailHeight.toPx() }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topInset)
                    ) {
                        // 1. Przypięty nagłówek szczegółów sesji
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .background(colors.cardContainer)
                                .padding(horizontal = 16.dp)
                        ) {
                            TrainingDetailsHeader(
                                title = session.title.ifBlank { "Training" },
                                dateLabel = dateLabel,
                                formattedDuration = summary.formattedDuration,
                                showActions = true,
                                onBackClick = onBackClick,
                                onEditClick = onRequestEdit,
                                onDeleteClick = onRequestDelete,
                                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                            )
                            HorizontalDivider(thickness = 1.dp, color = colors.divider)
                        }

                        // 2. Przewijalne podsumowanie i wszystkie sekcje (readOnly)
                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .drawBehind {
                                    val layoutInfo = listState.layoutInfo
                                    val tailItem = layoutInfo.visibleItemsInfo
                                        .lastOrNull { it.key == DETAILS_BOTTOM_TAIL_KEY }
                                    val cardBottomPx = if (tailItem == null) {
                                        size.height
                                    } else {
                                        val tailTopPx = (tailItem.offset - layoutInfo.viewportStartOffset).toFloat()
                                        tailTopPx
                                            .coerceAtLeast(size.height - bottomTailHeightPx)
                                            .coerceAtMost(size.height)
                                    }
                                    drawRect(
                                        color = colors.cardContainer,
                                        topLeft = Offset(sideInsetPx, 0f),
                                        size = Size(
                                            width = (size.width - sideInsetPx * 2f).coerceAtLeast(0f),
                                            height = cardBottomPx.coerceAtLeast(0f)
                                        )
                                    )
                                }
                        ) {
                            item(key = "details_summary") {
                                DetailsSummaryBlock(summary = summary)
                            }

                            session.sections.forEachIndexed { index, section ->
                                item(key = "details_header_${section.id}") {
                                    SectionHeader(
                                        title = section.title,
                                        note = section.note,
                                        readOnly = true
                                    )
                                }

                                when (section) {
                                    is TrainingSection.ExerciseSection -> {
                                        items(
                                            items = section.exercises,
                                            key = { "details_ex_${it.id}" }
                                        ) { exercise ->
                                            CollapsedExerciseCard(
                                                exercise = exercise,
                                                readOnly = true
                                            )
                                        }
                                    }

                                    is TrainingSection.BoulderingSection -> {
                                        items(
                                            items = section.routes,
                                            key = { "details_route_${it.id}" }
                                        ) { route ->
                                            CollapsedBoulderingCard(
                                                route = route,
                                                readOnly = true,
                                                onImagesClick = {
                                                    onOpenMediaViewer(
                                                        route.media.filter { it.type == MediaType.IMAGE }
                                                    )
                                                },
                                                onVideosClick = {
                                                    onOpenMediaViewer(
                                                        route.media.filter { it.type == MediaType.VIDEO }
                                                    )
                                                }
                                            )
                                        }
                                    }

                                    is TrainingSection.HangboardSection -> {
                                        items(
                                            items = section.exercises,
                                            key = { "details_hb_${it.id}" }
                                        ) { hang ->
                                            CollapsedHangboardCard(
                                                exercise = hang,
                                                readOnly = true
                                            )
                                        }
                                    }
                                }

                                if (index < session.sections.lastIndex) {
                                    item(key = "details_divider_${section.id}") {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = colors.divider,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                }
                            }

                            item(key = "details_bottom_spacer") {
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            item(key = DETAILS_BOTTOM_TAIL_KEY) {
                                Spacer(modifier = Modifier.height(bottomTailHeight))
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.mediaViewerTarget?.let { target ->
        MediaViewerDialog(
            mediaItems = target.items,
            initialIndex = target.initialIndex,
            onDismiss = onDismissMediaViewer
        )
    }

    if (uiState.isEditConfirmOpen && session != null) {
        TrainingConfirmDialog(
            title = "Edit past training",
            message = "Are you sure you want to edit \"${session.title.ifBlank { "this training" }}\"? Saved changes will overwrite this historical training record.",
            confirmText = "Edit",
            dismissText = "Cancel",
            onDismiss = onDismissEdit,
            onConfirm = {
                onDismissEdit()
                onConfirmEdit(session.id)
            }
        )
    }

    if (uiState.isDeleteConfirmOpen && session != null) {
        TrainingConfirmDialog(
            title = "Delete training",
            message = "Are you sure you want to permanently delete \"${session.title.ifBlank { "this training" }}\" from history?",
            confirmText = "Delete",
            dismissText = "Cancel",
            isDestructive = true,
            onDismiss = onDismissDelete,
            onConfirm = onConfirmDelete
        )
    }
}

@Composable
private fun TrainingDetailsHeader(
    title: String,
    dateLabel: String,
    formattedDuration: String,
    showActions: Boolean,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            onClick = onBackClick,
            shape = CircleShape,
            color = colors.innerSurface,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to history",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (dateLabel.isNotEmpty() || formattedDuration.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (dateLabel.isNotEmpty()) {
                        Text(
                            text = "$dateLabel ·",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }
                    if (formattedDuration.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Duration",
                            tint = colors.textMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formattedDuration,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (showActions) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditCircleBtn(
                    onClick = onEditClick,
                    contentDescription = "Edit past training"
                )

                Surface(
                    onClick = onDeleteClick,
                    shape = CircleShape,
                    color = colors.dangerContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete training",
                            tint = colors.dangerContent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.size(38.dp))
        }
    }
}

@Composable
private fun DetailsSummaryBlock(summary: TrainingSummary) {
    if (summary.hasBouldering) {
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
                DetailsStatTile(
                    label = "Sends",
                    value = summary.totalSends.toString(),
                    subtitle = flashLabel,
                    modifier = Modifier.weight(1f)
                )
                DetailsStatTile(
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
                DetailsStatTile(
                    label = "Best grade",
                    value = summary.bestGrade?.label ?: "—",
                    subtitle = "hardest send",
                    modifier = Modifier.weight(1f)
                )
                DetailsStatTile(
                    label = avgTitle,
                    value = summary.topAverageGrade?.label ?: "—",
                    subtitle = "hardest sends",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else if (summary.hasExercises || summary.hasHangboard) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (summary.hasExercises) {
                val primary = when {
                    summary.exerciseTotalVolumeKg > 0f -> "${formatDetailsVolumeKg(summary.exerciseTotalVolumeKg)} kg"
                    summary.exerciseTotalReps > 0 -> "${summary.exerciseTotalReps} reps"
                    else -> formatDetailsShortSeconds(summary.exerciseTotalTimeSeconds)
                }
                DetailsStatTile(
                    label = "Exercises volume",
                    value = primary,
                    subtitle = "${summary.exerciseCount} ex. · ${summary.exerciseTotalSets} sets",
                    modifier = Modifier.weight(1f)
                )
            }

            if (summary.hasHangboard) {
                val primary = when {
                    summary.hangboardTotalTimeSeconds > 0 -> formatDetailsShortSeconds(summary.hangboardTotalTimeSeconds)
                    summary.hangboardTotalVolumeKg > 0f -> "${formatDetailsVolumeKg(summary.hangboardTotalVolumeKg)} kg"
                    else -> "${summary.hangboardTotalReps} reps"
                }
                val loadPart = summary.hangboardAvgLoadKg?.let { "${formatDetailsVolumeKg(it)} kg avg · " }.orEmpty()
                DetailsStatTile(
                    label = "Hangboard volume",
                    value = primary,
                    subtitle = "$loadPart${summary.hangboardTotalSets} sets",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DetailsStatTile(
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
                .padding(horizontal = 10.dp, vertical = 10.dp)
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
                style = MaterialTheme.typography.headlineSmall,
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

private fun formatDetailsVolumeKg(volumeKg: Float): String {
    val rounded = (volumeKg * 10f).roundToInt() / 10f
    return if (abs(rounded - rounded.toInt()) < 0.05f) {
        rounded.toInt().toString()
    } else {
        "%.1f".format(rounded)
    }
}

private fun formatDetailsShortSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return if (minutes > 0) "${minutes}m %02ds".format(seconds) else "${seconds}s"
}

// --- Preview ---

@Preview(showBackground = true, showSystemUi = true, name = "TrainingDetails - Bouldering Dark")
@Composable
private fun TrainingDetailsBoulderingDarkPreview() {
    val session = FakeTrainingRepository.createSampleFinishedSessions().first()
    BoulderingAppTheme(darkTheme = true) {
        TrainingDetailsScreen(
            uiState = TrainingDetailsUiState(
                session = session,
                summary = session.toSummary(session.durationSeconds),
                isLoading = false
            ),
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "TrainingDetails - Volume Light")
@Composable
private fun TrainingDetailsVolumeLightPreview() {
    val session = FakeTrainingRepository.createSampleFinishedSessions().last()
    BoulderingAppTheme(darkTheme = false) {
        TrainingDetailsScreen(
            uiState = TrainingDetailsUiState(
                session = session,
                summary = session.toSummary(session.durationSeconds),
                isLoading = false
            ),
            onBackClick = {}
        )
    }
}

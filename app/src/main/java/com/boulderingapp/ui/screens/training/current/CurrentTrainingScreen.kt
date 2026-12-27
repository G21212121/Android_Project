package com.boulderingapp.ui.screens.training.current

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedBoulderingCard
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedExerciseCard
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedHangboardCard
import com.boulderingapp.ui.screens.training.shared.cards.ExpandedBoulderingCard
import com.boulderingapp.ui.screens.training.shared.cards.ExpandedExerciseCard
import com.boulderingapp.ui.screens.training.shared.cards.ExpandedHangboardCard
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.screens.training.shared.components.headers.SectionHeader
import com.boulderingapp.ui.screens.training.shared.components.headers.TrainingHeader
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

private const val BOTTOM_TAIL_KEY = "bottom_background_tail"

@Composable
fun CurrentTrainingScreen(
    uiState: CurrentTrainingUiState,
    actions: CurrentTrainingActions = CurrentTrainingActions(),
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val session = uiState.session

    AppBackground(animated = false) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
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

                session == null -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Text(
                            text = "No active training",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textMuted
                        )
                    }
                }

                else -> {
                    val topInset = innerPadding.calculateTopPadding() + 8.dp
                    val bottomTailHeight = innerPadding.calculateBottomPadding() + 8.dp
                    val listState = rememberLazyListState()
                    val density = LocalDensity.current
                    val sideInsetPx = with(density) { 8.dp.toPx() }
                    val bottomTailHeightPx = with(density) { bottomTailHeight.toPx() }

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
                                .padding(horizontal = 16.dp)
                        ) {
                            TrainingHeader(
                                title = session.title,
                                formattedTime = uiState.formattedTime,
                                onCloseClick = actions.onCloseClick
                            )
                        }

                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .drawBehind {
                                    // Kafelek sięga do samego dołu ekranu podczas przewijania,
                                    // a po dojechaniu na sam koniec odsłania końcówkę tła
                                    val layoutInfo = listState.layoutInfo
                                    val tailItem = layoutInfo.visibleItemsInfo
                                        .lastOrNull { it.key == BOTTOM_TAIL_KEY }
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
                                session.sections.forEach { section ->
                                    item(key = "header_${section.id}") {
                                        SectionHeader(
                                            title = section.title,
                                            note = section.note,
                                            isNotePinned = section.isNotePinned,
                                            isEditing = uiState.editingSectionId == section.id,
                                            onEditClick = { actions.sections.onToggleEditing(section.id) },
                                            onTitleChange = { title ->
                                                actions.sections.onTitleChange(section.id, title)
                                            },
                                            onNoteChange = { note ->
                                                actions.sections.onNoteChange(section.id, note)
                                            },
                                            onClearNote = { actions.sections.onClearNote(section.id) },
                                            onPinNoteClick = { actions.sections.onRequestPinNote(section.id) },
                                            onDeleteSectionClick = { actions.sections.onRequestDelete(section.id) },
                                            onDoneEditingClick = { actions.sections.onToggleEditing(section.id) }
                                        )
                                    }

                                    when (section) {
                                        is TrainingSection.ExerciseSection -> {
                                            items(
                                                items = section.exercises,
                                                key = { it.id }
                                            ) { exercise ->
                                                if (uiState.editingExerciseId == exercise.id) {
                                                    ExpandedExerciseCard(
                                                        exercise = exercise,
                                                        onNameChange = { name ->
                                                            actions.exercises.onNameChange(section.id, exercise.id, name)
                                                        },
                                                        onMetricTypeChange = { metricType ->
                                                            actions.exercises.onMetricTypeChange(section.id, exercise.id, metricType)
                                                        },
                                                        onUsesBodyWeightChange = { usesBw ->
                                                            actions.exercises.onUsesBodyWeightChange(section.id, exercise.id, usesBw)
                                                        },
                                                        onNoteChange = { note ->
                                                            actions.exercises.onNoteChange(section.id, exercise.id, note)
                                                        },
                                                        onClearNote = {
                                                            actions.exercises.onClearNote(section.id, exercise.id)
                                                        },
                                                        onPinNoteClick = {
                                                            actions.exercises.onRequestPinNote(section.id, exercise.id)
                                                        },
                                                        onAddSeriesClick = {
                                                            actions.exercises.onAddSeries(section.id, exercise.id)
                                                        },
                                                        onSeriesChange = { updatedSeries ->
                                                            actions.exercises.onSeriesChange(section.id, exercise.id, updatedSeries)
                                                        },
                                                        onDeleteSeriesClick = { seriesId ->
                                                            actions.exercises.onDeleteSeries(section.id, exercise.id, seriesId)
                                                        },
                                                        onDeleteExerciseClick = {
                                                            actions.exercises.onDeleteExercise(section.id, exercise.id)
                                                        },
                                                        onCollapseClick = {
                                                            actions.exercises.onToggleEditing(exercise.id)
                                                        }
                                                    )
                                                } else {
                                                    CollapsedExerciseCard(
                                                        exercise = exercise,
                                                        showCompletionToggle = !uiState.isHistoryEditMode,
                                                        onEditClick = {
                                                            actions.exercises.onToggleEditing(exercise.id)
                                                        },
                                                        onAddSeriesClick = {
                                                            actions.exercises.onAddSeries(section.id, exercise.id)
                                                        },
                                                        onSeriesChange = { updatedSeries ->
                                                            actions.exercises.onSeriesChange(section.id, exercise.id, updatedSeries)
                                                        },
                                                        onPinNoteClick = {
                                                            actions.exercises.onRequestPinNote(section.id, exercise.id)
                                                        }
                                                    )
                                                }
                                            }

                                            item(key = "add_exercise_${section.id}") {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    SmallAddPillBtn(
                                                        text = "+ Add exercise",
                                                        onClick = { actions.exercises.onAddExercise(section.id) }
                                                    )
                                                }
                                            }
                                        }

                                        is TrainingSection.BoulderingSection -> {
                                            items(
                                                items = section.routes,
                                                key = { it.id }
                                            ) { route ->
                                                if (uiState.expandedRouteId == route.id) {
                                                    ExpandedBoulderingCard(
                                                        route = route,
                                                        onGradeClick = {
                                                            actions.routes.onGradeClick(section.id, route.id)
                                                        },
                                                        onSendTypeChange = { sendType ->
                                                            actions.routes.onSendTypeChange(section.id, route.id, sendType)
                                                        },
                                                        onAttemptsChange = { delta ->
                                                            actions.routes.onAttemptsChange(section.id, route.id, delta)
                                                        },
                                                        onRemoveTag = { tag ->
                                                            actions.routes.onRemoveTag(section.id, route.id, tag)
                                                        },
                                                        onAddTagClick = {
                                                            actions.routes.onAddTagClick(section.id, route.id)
                                                        },
                                                        onNoteChange = { note ->
                                                            actions.routes.onNoteChange(section.id, route.id, note)
                                                        },
                                                        onClearNote = {
                                                            actions.routes.onClearNote(section.id, route.id)
                                                        },
                                                        onAddMediaClick = {
                                                            actions.routes.onAddMediaClick(section.id, route.id)
                                                        },
                                                        onRemoveMedia = { mediaId ->
                                                            actions.routes.onRemoveMedia(section.id, route.id, mediaId)
                                                        },
                                                        onCollapseClick = {
                                                            actions.routes.onToggleExpanded(route.id)
                                                        },
                                                        onDeleteClick = {
                                                            actions.routes.onDeleteRoute(section.id, route.id)
                                                        }
                                                    )
                                                } else {
                                                    CollapsedBoulderingCard(
                                                        route = route,
                                                        onEditClick = {
                                                            actions.routes.onToggleExpanded(route.id)
                                                        },
                                                        onImagesClick = {
                                                            actions.routes.onOpenMediaViewer(
                                                                route.media.filter { it.type == MediaType.IMAGE }
                                                            )
                                                        },
                                                        onVideosClick = {
                                                            actions.routes.onOpenMediaViewer(
                                                                route.media.filter { it.type == MediaType.VIDEO }
                                                            )
                                                        }
                                                    )
                                                }
                                            }

                                            item(key = "add_route_${section.id}") {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    SmallAddPillBtn(
                                                        text = "+ Add route",
                                                        onClick = { actions.routes.onAddRoute(section.id) }
                                                    )
                                                }
                                            }
                                        }

                                        is TrainingSection.HangboardSection -> {
                                            items(
                                                items = section.exercises,
                                                key = { it.id }
                                            ) { hang ->
                                                if (uiState.editingHangboardId == hang.id) {
                                                    ExpandedHangboardCard(
                                                        exercise = hang,
                                                        onNameChange = { name ->
                                                            actions.hangboard.onNameChange(section.id, hang.id, name)
                                                        },
                                                        onHandChange = { hand ->
                                                            actions.hangboard.onHandChange(section.id, hang.id, hand)
                                                        },
                                                        onGripTypeChange = { grip ->
                                                            actions.hangboard.onGripTypeChange(section.id, hang.id, grip)
                                                        },
                                                        onToggleFinger = { finger ->
                                                            actions.hangboard.onToggleFinger(section.id, hang.id, finger)
                                                        },
                                                        onEdgeWidthChange = { widthMm ->
                                                            actions.hangboard.onEdgeWidthChange(section.id, hang.id, widthMm)
                                                        },
                                                        onSlopeAngleChange = { angleDeg ->
                                                            actions.hangboard.onSlopeAngleChange(section.id, hang.id, angleDeg)
                                                        },
                                                        onMetricTypeChange = { metricType ->
                                                            actions.hangboard.onMetricTypeChange(section.id, hang.id, metricType)
                                                        },
                                                        onNoteChange = { note ->
                                                            actions.hangboard.onNoteChange(section.id, hang.id, note)
                                                        },
                                                        onClearNote = {
                                                            actions.hangboard.onClearNote(section.id, hang.id)
                                                        },
                                                        onPinNoteClick = {
                                                            actions.hangboard.onRequestPinNote(section.id, hang.id)
                                                        },
                                                        onAddSeriesClick = {
                                                            actions.hangboard.onAddSeries(section.id, hang.id)
                                                        },
                                                        onSeriesChange = { updatedSeries ->
                                                            actions.hangboard.onSeriesChange(section.id, hang.id, updatedSeries)
                                                        },
                                                        onDeleteSeriesClick = { seriesId ->
                                                            actions.hangboard.onDeleteSeries(section.id, hang.id, seriesId)
                                                        },
                                                        onDeleteExerciseClick = {
                                                            actions.hangboard.onDeleteExercise(section.id, hang.id)
                                                        },
                                                        onCollapseClick = {
                                                            actions.hangboard.onToggleEditing(hang.id)
                                                        }
                                                    )
                                                } else {
                                                    CollapsedHangboardCard(
                                                        exercise = hang,
                                                        showCompletionToggle = !uiState.isHistoryEditMode,
                                                        onEditClick = {
                                                            actions.hangboard.onToggleEditing(hang.id)
                                                        },
                                                        onAddSeriesClick = {
                                                            actions.hangboard.onAddSeries(section.id, hang.id)
                                                        },
                                                        onSeriesChange = { updatedSeries ->
                                                            actions.hangboard.onSeriesChange(section.id, hang.id, updatedSeries)
                                                        },
                                                        onPinNoteClick = {
                                                            actions.hangboard.onRequestPinNote(section.id, hang.id)
                                                        }
                                                    )
                                                }
                                            }

                                            item(key = "add_hang_${section.id}") {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    SmallAddPillBtn(
                                                        text = "+ Add hang",
                                                        onClick = { actions.hangboard.onAddExercise(section.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    item(key = "divider_${section.id}") {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = colors.divider,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                }

                                item(key = "footer_actions") {
                                    TrainingFooterActions(
                                        isHistoryEditMode = uiState.isHistoryEditMode,
                                        onAddSectionClick = actions.onAddSectionClick,
                                        onFinishClick = actions.onFinishClick,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }

                                item(key = BOTTOM_TAIL_KEY) {
                                    Spacer(modifier = Modifier.height(bottomTailHeight))
                                }
                            }
                        }
                    }
                }
            }
        }

    TrainingDialogsHost(
        uiState = uiState,
        actions = actions
    )
}

@Composable
private fun TrainingFooterActions(
    isHistoryEditMode: Boolean,
    onAddSectionClick: () -> Unit,
    onFinishClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Button(
            onClick = onAddSectionClick,
            colors = BoulderingButtonDefaults.secondaryActionColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(46.dp)
        ) {
            Text(
                text = "ADD SECTION",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Button(
            onClick = onFinishClick,
            colors = if (isHistoryEditMode) {
                BoulderingButtonDefaults.primaryActionColors()
            } else {
                BoulderingButtonDefaults.dangerActionColors()
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(52.dp)
        ) {
            Text(
                text = if (isHistoryEditMode) "SAVE CHANGES" else "FINISH",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

// --- Preview ---

private fun sampleTrainingUiState() = CurrentTrainingUiState(
    session = FakeTrainingRepository.createInitialActiveSession(),
    elapsedSeconds = 4139L, // 1 : 08 : 59
    expandedRouteId = "route-4",
    isLoading = false
)

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun CurrentTrainingScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CurrentTrainingScreen(uiState = sampleTrainingUiState())
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun CurrentTrainingScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CurrentTrainingScreen(uiState = sampleTrainingUiState())
    }
}

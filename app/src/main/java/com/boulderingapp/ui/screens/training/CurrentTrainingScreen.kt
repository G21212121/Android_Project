package com.boulderingapp.ui.screens.training

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.training.cards.CollapsedBoulderingCard
import com.boulderingapp.ui.screens.training.cards.ExerciseCard
import com.boulderingapp.ui.screens.training.cards.ExpandedBoulderingCard
import com.boulderingapp.ui.screens.training.components.SectionHeader
import com.boulderingapp.ui.screens.training.components.SmallAddPillBtn
import com.boulderingapp.ui.screens.training.dialogs.GradePickerDialog
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

data class CurrentTrainingActions(
    val onCloseClick: () -> Unit = {},
    val onEditSectionClick: (sectionId: String) -> Unit = {},
    val onEditExerciseClick: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onAddSeriesClick: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onSeriesChange: (sectionId: String, exerciseId: String, series: ExerciseSeries) -> Unit = { _, _, _ -> },
    val onAddExerciseClick: (sectionId: String) -> Unit = {},
    val onToggleRouteExpanded: (routeId: String) -> Unit = {},
    val onGradeClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onGradeSelected: (grade: ClimbGrade) -> Unit = {},
    val onDismissGradePicker: () -> Unit = {},
    val onSendTypeChange: (sectionId: String, routeId: String, sendType: SendType) -> Unit = { _, _, _ -> },
    val onAttemptsChange: (sectionId: String, routeId: String, delta: Int) -> Unit = { _, _, _ -> },
    val onRemoveTag: (sectionId: String, routeId: String, tag: String) -> Unit = { _, _, _ -> },
    val onAddTagClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onRouteNoteChange: (sectionId: String, routeId: String, note: String) -> Unit = { _, _, _ -> },
    val onClearRouteNote: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddMediaClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onRemoveMedia: (sectionId: String, routeId: String, mediaId: String) -> Unit = { _, _, _ -> },
    val onDeleteRouteClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddRouteClick: (sectionId: String) -> Unit = {},
    val onAddSectionClick: () -> Unit = {},
    val onFinishClick: () -> Unit = {}
)


// Nagłówek treningu: nazwa planu, przycisk X, stoper i linia podziału
@Composable
private fun TrainingHeader(
    title: String,
    formattedTime: String,
    onCloseClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    onClick = onCloseClick,
                    shape = CircleShape,
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.dialogBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Minimize training",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .border(1.dp, colors.divider, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}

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
            Surface(
                color = colors.cardContainer,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    TrainingHeader(
                        title = session?.title.orEmpty(),
                        formattedTime = uiState.formattedTime,
                        onCloseClick = actions.onCloseClick
                    )

                    when {
                        uiState.isLoading -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                CircularProgressIndicator(color = colors.textPrimary)
                            }
                        }

                        session == null -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    text = "No active training",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textMuted
                                )
                            }
                        }

                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                session.sections.forEach { section ->
                                    item(key = "header_${section.id}") {
                                        SectionHeader(
                                            title = section.title,
                                            onEditClick = { actions.onEditSectionClick(section.id) }
                                        )
                                    }

                                    when (section) {
                                        is TrainingSection.ExerciseSection -> {
                                            items(
                                                items = section.exercises,
                                                key = { it.id }
                                            ) { exercise ->
                                                ExerciseCard(
                                                    exercise = exercise,
                                                    onEditClick = {
                                                        actions.onEditExerciseClick(section.id, exercise.id)
                                                    },
                                                    onAddSeriesClick = {
                                                        actions.onAddSeriesClick(section.id, exercise.id)
                                                    },
                                                    onSeriesChange = { updatedSeries ->
                                                        actions.onSeriesChange(
                                                            section.id,
                                                            exercise.id,
                                                            updatedSeries
                                                        )
                                                    }
                                                )
                                            }

                                            item(key = "add_exercise_${section.id}") {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    SmallAddPillBtn(
                                                        text = "+ Add exercise",
                                                        onClick = { actions.onAddExerciseClick(section.id) }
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
                                                            actions.onGradeClick(section.id, route.id)
                                                        },
                                                        onSendTypeChange = { sendType ->
                                                            actions.onSendTypeChange(
                                                                section.id,
                                                                route.id,
                                                                sendType
                                                            )
                                                        },
                                                        onAttemptsChange = { delta ->
                                                            actions.onAttemptsChange(
                                                                section.id,
                                                                route.id,
                                                                delta
                                                            )
                                                        },
                                                        onRemoveTag = { tag ->
                                                            actions.onRemoveTag(section.id, route.id, tag)
                                                        },
                                                        onAddTagClick = {
                                                            actions.onAddTagClick(section.id, route.id)
                                                        },
                                                        onNoteChange = { note ->
                                                            actions.onRouteNoteChange(
                                                                section.id,
                                                                route.id,
                                                                note
                                                            )
                                                        },
                                                        onClearNote = {
                                                            actions.onClearRouteNote(section.id, route.id)
                                                        },
                                                        onAddMediaClick = {
                                                            actions.onAddMediaClick(section.id, route.id)
                                                        },
                                                        onRemoveMedia = { mediaId ->
                                                            actions.onRemoveMedia(
                                                                section.id,
                                                                route.id,
                                                                mediaId
                                                            )
                                                        },
                                                        onCollapseClick = {
                                                            actions.onToggleRouteExpanded(route.id)
                                                        },
                                                        onDeleteClick = {
                                                            actions.onDeleteRouteClick(section.id, route.id)
                                                        }
                                                    )
                                                } else {
                                                    CollapsedBoulderingCard(
                                                        route = route,
                                                        onEditClick = {
                                                            actions.onToggleRouteExpanded(route.id)
                                                        }
                                                    )
                                                }
                                            }

                                            item(key = "add_route_${section.id}") {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    SmallAddPillBtn(
                                                        text = "+ Add route",
                                                        onClick = { actions.onAddRouteClick(section.id) }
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

                                // Dolna sekcja akcji: ADD SECTION + FINISH
                                item(key = "footer_actions") {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Button(
                                            onClick = actions.onAddSectionClick,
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
                                            onClick = actions.onFinishClick,
                                            colors = BoulderingButtonDefaults.dangerActionColors(),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth(0.82f)
                                                .height(52.dp)
                                        ) {
                                            Text(
                                                text = "FINISH",
                                                style = MaterialTheme.typography.headlineMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.gradePickerTarget?.let { target ->
        GradePickerDialog(
            initialGrade = target.currentGrade,
            sendType = target.sendType,
            onDismiss = actions.onDismissGradePicker,
            onConfirm = actions.onGradeSelected
        )
    }
}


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
        CurrentTrainingScreen(
            uiState = sampleTrainingUiState()
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun CurrentTrainingScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CurrentTrainingScreen(
            uiState = sampleTrainingUiState()
        )
    }
}

package com.boulderingapp.ui.screens.training.plans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedExerciseCard
import com.boulderingapp.ui.screens.training.shared.cards.CollapsedHangboardCard
import com.boulderingapp.ui.screens.training.shared.cards.ExpandedExerciseCard
import com.boulderingapp.ui.screens.training.shared.cards.ExpandedHangboardCard
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.screens.training.shared.components.headers.SectionHeader
import com.boulderingapp.ui.screens.training.shared.dialogs.AddSectionDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.TrainingConfirmDialog
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private const val PLAN_EDITOR_BOTTOM_TAIL_KEY = "plan_editor_bottom_background_tail"

@Composable
fun PlanEditorScreen(
    uiState: PlanEditorUiState,
    actions: PlanEditorActions = PlanEditorActions(),
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    AppBackground(animated = false) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            val topInset = innerPadding.calculateTopPadding() + 8.dp
            val bottomTailHeight = innerPadding.calculateBottomPadding() + 8.dp

            if (uiState.isLoading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    CircularProgressIndicator(color = colors.textPrimary)
                }
            } else {
                val listState = rememberLazyListState()
                val density = LocalDensity.current
                val sideInsetPx = with(density) { 8.dp.toPx() }
                val bottomTailHeightPx = with(density) { bottomTailHeight.toPx() }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topInset)
                ) {
                    // 1. Przypięty nagłówek edytora planu (bez timera)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .background(colors.cardContainer)
                            .padding(horizontal = 16.dp)
                    ) {
                        PlanEditorHeader(
                            title = if (uiState.isExistingPlan) "Edit Plan" else "Create Plan",
                            showDeleteButton = uiState.isExistingPlan,
                            onBackClick = actions.onBackClick,
                            onDeleteClick = actions.onRequestDeletePlan,
                            modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                        )
                        HorizontalDivider(thickness = 1.dp, color = colors.divider)
                    }

                    // 2. Przewijalna zawartość planu: nazwa, dni tygodnia, sekcje, ADD SECTION i SAVE PLAN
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
                                    .lastOrNull { it.key == PLAN_EDITOR_BOTTOM_TAIL_KEY }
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
                        // Nazwa planu
                        item(key = "plan_name_field") {
                            PlanNameInputBlock(
                                name = uiState.name,
                                onNameChange = actions.onNameChange
                            )
                        }

                        // Wybór zaplanowanych dni tygodnia
                        item(key = "plan_scheduled_days") {
                            ScheduledDaysSelector(
                                selectedDays = uiState.scheduledDays,
                                onToggleDay = actions.onToggleDay
                            )
                        }

                        item(key = "plan_meta_divider") {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.divider,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // Sekcje planu
                        if (uiState.sections.isEmpty()) {
                            item(key = "plan_sections_empty") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.innerSurface,
                                    border = BorderStroke(1.dp, colors.divider),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No sections yet. Tap ADD SECTION below to build your plan.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 20.dp)
                                    )
                                }
                            }
                        } else {
                            uiState.sections.forEach { section ->
                                item(key = "plan_header_${section.id}") {
                                    SectionHeader(
                                        title = section.title,
                                        note = section.note,
                                        isNotePinned = !section.note.isNullOrBlank(),
                                        isEditing = uiState.editingSectionId == section.id,
                                        onEditClick = { actions.sections.onToggleEditing(section.id) },
                                        onTitleChange = { title ->
                                            actions.sections.onTitleChange(section.id, title)
                                        },
                                        onNoteChange = { note ->
                                            actions.sections.onNoteChange(section.id, note)
                                        },
                                        onClearNote = { actions.sections.onClearNote(section.id) },
                                        onPinNoteClick = {},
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
                                                    onPinNoteClick = {},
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
                                                    onEditClick = {
                                                        actions.exercises.onToggleEditing(exercise.id)
                                                    },
                                                    onAddSeriesClick = {
                                                        actions.exercises.onAddSeries(section.id, exercise.id)
                                                    },
                                                    onSeriesChange = { updatedSeries ->
                                                        actions.exercises.onSeriesChange(section.id, exercise.id, updatedSeries)
                                                    },
                                                    onPinNoteClick = {}
                                                )
                                            }
                                        }

                                        item(key = "plan_add_ex_${section.id}") {
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                SmallAddPillBtn(
                                                    text = "+ Add exercise",
                                                    onClick = { actions.exercises.onAddExercise(section.id) }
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
                                                    onPinNoteClick = {},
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
                                                    onEditClick = {
                                                        actions.hangboard.onToggleEditing(hang.id)
                                                    },
                                                    onAddSeriesClick = {
                                                        actions.hangboard.onAddSeries(section.id, hang.id)
                                                    },
                                                    onSeriesChange = { updatedSeries ->
                                                        actions.hangboard.onSeriesChange(section.id, hang.id, updatedSeries)
                                                    },
                                                    onPinNoteClick = {}
                                                )
                                            }
                                        }

                                        item(key = "plan_add_hb_${section.id}") {
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                SmallAddPillBtn(
                                                    text = "+ Add hang",
                                                    onClick = { actions.hangboard.onAddExercise(section.id) }
                                                )
                                            }
                                        }
                                    }

                                    is TrainingSection.BoulderingSection -> {
                                        // W edytorze planu nie dodajemy tras boulderingowych — tylko informacja
                                        item(key = "plan_bouldering_info_${section.id}") {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.innerSurface,
                                                border = BorderStroke(1.dp, colors.divider),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Bouldering routes will be logged during the workout.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.textMuted,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 14.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "plan_divider_${section.id}") {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.divider,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                        }

                        // Stopka: ADD SECTION + SAVE PLAN
                        item(key = "plan_footer_actions") {
                            PlanEditorFooterActions(
                                canSave = uiState.canSave,
                                onAddSectionClick = actions.onAddSectionClick,
                                onSavePlanClick = actions.onSavePlanClick,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        item(key = PLAN_EDITOR_BOTTOM_TAIL_KEY) {
                            Spacer(modifier = Modifier.height(bottomTailHeight))
                        }
                    }
                }
            }
        }
    }

    // Dialogi edytora planu
    if (uiState.isAddSectionDialogOpen) {
        AddSectionDialog(
            onDismiss = actions.onDismissAddSectionDialog,
            onSelectPreset = actions.onSelectSectionPreset
        )
    }

    uiState.deleteSectionTarget?.let { target ->
        TrainingConfirmDialog(
            title = "Delete section",
            message = "Are you sure you want to delete section \"${target.sectionTitle}\" and all its contents?",
            confirmText = "Delete",
            dismissText = "Cancel",
            isDestructive = true,
            onDismiss = actions.sections.onDismissDelete,
            onConfirm = actions.sections.onConfirmDelete
        )
    }

    if (uiState.isDeletePlanConfirmOpen) {
        TrainingConfirmDialog(
            title = "Delete plan",
            message = "Are you sure you want to delete plan \"${uiState.name.ifBlank { "this plan" }}\"?",
            confirmText = "Delete",
            dismissText = "Cancel",
            isDestructive = true,
            onDismiss = actions.onDismissDeletePlan,
            onConfirm = actions.onConfirmDeletePlan
        )
    }
}

@Composable
private fun PlanEditorHeader(
    title: String,
    showDeleteButton: Boolean,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        if (showDeleteButton) {
            Surface(
                onClick = onDeleteClick,
                shape = CircleShape,
                color = colors.dangerContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete plan",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.size(38.dp))
        }
    }
}

@Composable
private fun PlanNameInputBlock(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Plan name",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.innerSurface,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.textPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (name.isEmpty()) {
                            Text(
                                text = "Enter plan name (e.g. Plan A)...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textMuted
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
private fun ScheduledDaysSelector(
    selectedDays: Set<DayOfWeek>,
    onToggleDay: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Scheduled days (optional)",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DayOfWeek.entries.forEach { day ->
                val isSelected = day in selectedDays
                val shortLabel = day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2)

                Surface(
                    onClick = { onToggleDay(day) },
                    shape = CircleShape,
                    color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                    border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanEditorFooterActions(
    canSave: Boolean,
    onAddSectionClick: () -> Unit,
    onSavePlanClick: () -> Unit,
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
            onClick = onSavePlanClick,
            enabled = canSave,
            colors = BoulderingButtonDefaults.primaryActionColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(52.dp)
        ) {
            Text(
                text = "SAVE PLAN",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, showSystemUi = true, name = "PlanEditor - Edit Dark")
@Composable
private fun PlanEditorDarkPreview() {
    val samplePlan = FakeTrainingRepository.createSamplePlans().first()
    BoulderingAppTheme(darkTheme = true) {
        PlanEditorScreen(
            uiState = PlanEditorUiState(
                planId = samplePlan.id,
                name = samplePlan.name,
                scheduledDays = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
                sections = samplePlan.sections,
                isLoading = false
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "PlanEditor - New Light")
@Composable
private fun PlanEditorNewLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        PlanEditorScreen(
            uiState = PlanEditorUiState(
                planId = null,
                name = "",
                scheduledDays = setOf(DayOfWeek.WEDNESDAY),
                sections = emptyList(),
                isLoading = false
            )
        )
    }
}

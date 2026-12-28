package com.boulderingapp.ui.screens.training.plans

import com.boulderingapp.ui.screens.training.current.ExerciseActions
import com.boulderingapp.ui.screens.training.current.HangboardActions
import com.boulderingapp.ui.screens.training.current.SectionActions
import com.boulderingapp.ui.screens.training.shared.dialogs.SectionPreset
import java.time.DayOfWeek

data class PlanEditorActions(
    val onBackClick: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onToggleDay: (DayOfWeek) -> Unit = {},
    val onAddSectionClick: () -> Unit = {},
    val onSelectSectionPreset: (SectionPreset) -> Unit = {},
    val onDismissAddSectionDialog: () -> Unit = {},
    val onSavePlanClick: () -> Unit = {},
    val onRequestDeletePlan: () -> Unit = {},
    val onDismissDeletePlan: () -> Unit = {},
    val onConfirmDeletePlan: () -> Unit = {},
    val sections: SectionActions = SectionActions(),
    val exercises: ExerciseActions = ExerciseActions(),
    val hangboard: HangboardActions = HangboardActions()
)

fun PlanEditorViewModel.toActions(
    onBackClick: () -> Unit
): PlanEditorActions = PlanEditorActions(
    onBackClick = onBackClick,
    onNameChange = ::onNameChange,
    onToggleDay = ::onToggleDay,
    onAddSectionClick = ::onOpenAddSectionDialog,
    onSelectSectionPreset = ::onAddSectionPreset,
    onDismissAddSectionDialog = ::onDismissAddSectionDialog,
    onSavePlanClick = ::onSavePlan,
    onRequestDeletePlan = ::onRequestDeletePlan,
    onDismissDeletePlan = ::onDismissDeletePlan,
    onConfirmDeletePlan = ::onConfirmDeletePlan,
    sections = SectionActions(
        onToggleEditing = ::onToggleSectionEditing,
        onTitleChange = ::onSectionTitleChange,
        onNoteChange = ::onSectionNoteChange,
        onClearNote = ::onClearSectionNote,
        onRequestDelete = ::onRequestDeleteSection,
        onConfirmDelete = ::onConfirmDeleteSection,
        onDismissDelete = ::onDismissDeleteSection
    ),
    exercises = ExerciseActions(
        onToggleEditing = ::onToggleExerciseEditing,
        onNameChange = ::onExerciseNameChange,
        onMetricTypeChange = ::onExerciseMetricTypeChange,
        onUsesBodyWeightChange = ::onExerciseUsesBodyWeightChange,
        onNoteChange = ::onExerciseNoteChange,
        onClearNote = ::onClearExerciseNote,
        onAddSeries = ::onAddSeries,
        onSeriesChange = ::onSeriesChange,
        onDeleteSeries = ::onDeleteSeries,
        onDeleteExercise = ::onDeleteExercise,
        onAddExercise = ::onAddExercise
    ),
    hangboard = HangboardActions(
        onToggleEditing = ::onToggleHangboardEditing,
        onNameChange = ::onHangboardNameChange,
        onHandChange = ::onHangboardHandChange,
        onGripTypeChange = ::onHangboardGripTypeChange,
        onToggleFinger = ::onHangboardToggleFinger,
        onEdgeWidthChange = ::onHangboardEdgeWidthChange,
        onSlopeAngleChange = ::onHangboardSlopeAngleChange,
        onMetricTypeChange = ::onHangboardMetricTypeChange,
        onNoteChange = ::onHangboardNoteChange,
        onClearNote = ::onClearHangboardNote,
        onAddSeries = ::onAddHangboardSeries,
        onSeriesChange = ::onHangboardSeriesChange,
        onDeleteSeries = ::onDeleteHangboardSeries,
        onDeleteExercise = ::onDeleteHangboardExercise,
        onAddExercise = ::onAddHangboardExercise
    )
)
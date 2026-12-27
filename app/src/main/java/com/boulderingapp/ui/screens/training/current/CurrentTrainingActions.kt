package com.boulderingapp.ui.screens.training.current

import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.screens.training.shared.dialogs.SectionPreset

// Pogrupowane akcje UI dla CurrentTrainingScreen — czytelny podział na sekcje, ćwiczenia, hangboard i trasy

data class SectionActions(
    val onToggleEditing: (sectionId: String) -> Unit = {},
    val onTitleChange: (sectionId: String, title: String) -> Unit = { _, _ -> },
    val onNoteChange: (sectionId: String, note: String) -> Unit = { _, _ -> },
    val onClearNote: (sectionId: String) -> Unit = {},
    val onRequestPinNote: (sectionId: String) -> Unit = {},
    val onRequestDelete: (sectionId: String) -> Unit = {},
    val onConfirmDelete: () -> Unit = {},
    val onDismissDelete: () -> Unit = {}
)

data class ExerciseActions(
    val onToggleEditing: (exerciseId: String) -> Unit = {},
    val onNameChange: (sectionId: String, exerciseId: String, name: String) -> Unit = { _, _, _ -> },
    val onMetricTypeChange: (sectionId: String, exerciseId: String, metricType: ExerciseMetricType) -> Unit = { _, _, _ -> },
    val onUsesBodyWeightChange: (sectionId: String, exerciseId: String, usesBodyWeight: Boolean) -> Unit = { _, _, _ -> },
    val onNoteChange: (sectionId: String, exerciseId: String, note: String) -> Unit = { _, _, _ -> },
    val onClearNote: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onRequestPinNote: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onAddSeries: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onSeriesChange: (sectionId: String, exerciseId: String, series: ExerciseSeries) -> Unit = { _, _, _ -> },
    val onDeleteSeries: (sectionId: String, exerciseId: String, seriesId: String) -> Unit = { _, _, _ -> },
    val onDeleteExercise: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onAddExercise: (sectionId: String) -> Unit = {}
)

data class HangboardActions(
    val onToggleEditing: (exerciseId: String) -> Unit = {},
    val onNameChange: (sectionId: String, exerciseId: String, name: String) -> Unit = { _, _, _ -> },
    val onHandChange: (sectionId: String, exerciseId: String, hand: HangboardHand) -> Unit = { _, _, _ -> },
    val onGripTypeChange: (sectionId: String, exerciseId: String, gripType: HangboardGripType) -> Unit = { _, _, _ -> },
    val onToggleFinger: (sectionId: String, exerciseId: String, finger: HangboardFinger) -> Unit = { _, _, _ -> },
    val onEdgeWidthChange: (sectionId: String, exerciseId: String, widthMm: Int?) -> Unit = { _, _, _ -> },
    val onSlopeAngleChange: (sectionId: String, exerciseId: String, angleDeg: Int) -> Unit = { _, _, _ -> },
    val onMetricTypeChange: (sectionId: String, exerciseId: String, metricType: ExerciseMetricType) -> Unit = { _, _, _ -> },
    val onNoteChange: (sectionId: String, exerciseId: String, note: String) -> Unit = { _, _, _ -> },
    val onClearNote: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onRequestPinNote: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onAddSeries: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onSeriesChange: (sectionId: String, exerciseId: String, series: ExerciseSeries) -> Unit = { _, _, _ -> },
    val onDeleteSeries: (sectionId: String, exerciseId: String, seriesId: String) -> Unit = { _, _, _ -> },
    val onDeleteExercise: (sectionId: String, exerciseId: String) -> Unit = { _, _ -> },
    val onAddExercise: (sectionId: String) -> Unit = {}
)

data class RouteActions(
    val onToggleExpanded: (routeId: String) -> Unit = {},
    val onGradeClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onGradeSelected: (grade: ClimbGrade) -> Unit = {},
    val onDismissGradePicker: () -> Unit = {},
    val onSendTypeChange: (sectionId: String, routeId: String, sendType: SendType) -> Unit = { _, _, _ -> },
    val onAttemptsChange: (sectionId: String, routeId: String, delta: Int) -> Unit = { _, _, _ -> },
    val onRemoveTag: (sectionId: String, routeId: String, tag: BoulderTag) -> Unit = { _, _, _ -> },
    val onAddTagClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onTagsSelected: (tags: List<BoulderTag>) -> Unit = {},
    val onDismissTagPicker: () -> Unit = {},
    val onNoteChange: (sectionId: String, routeId: String, note: String) -> Unit = { _, _, _ -> },
    val onClearNote: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddMediaClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onMediaAdded: (media: List<TrainingMedia>) -> Unit = {},
    val onDismissAddMediaDialog: () -> Unit = {},
    val onOpenMediaViewer: (items: List<TrainingMedia>) -> Unit = {},
    val onDismissMediaViewer: () -> Unit = {},
    val onRemoveMedia: (sectionId: String, routeId: String, mediaId: String) -> Unit = { _, _, _ -> },
    val onDeleteRoute: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddRoute: (sectionId: String) -> Unit = {}
)

data class FinishActions(
    val onContinue: () -> Unit = {},
    val onRequestDiscard: () -> Unit = {},
    val onConfirmDiscard: () -> Unit = {},
    val onDismissDiscard: () -> Unit = {},
    val onSaveAndUpdatePlan: () -> Unit = {},
    val onSaveAndCreateNewPlan: (planName: String) -> Unit = {},
    val onSaveWithoutChangingPlan: () -> Unit = {}
)

data class CurrentTrainingActions(
    val onCloseClick: () -> Unit = {},
    val onAddSectionClick: () -> Unit = {},
    val onSelectSectionPreset: (SectionPreset) -> Unit = {},
    val onDismissAddSectionDialog: () -> Unit = {},
    val onFinishClick: () -> Unit = {},
    val onConfirmPinNote: () -> Unit = {},
    val onDismissPinNoteDialog: () -> Unit = {},
    val sections: SectionActions = SectionActions(),
    val exercises: ExerciseActions = ExerciseActions(),
    val hangboard: HangboardActions = HangboardActions(),
    val routes: RouteActions = RouteActions(),
    val finish: FinishActions = FinishActions()
)

fun CurrentTrainingViewModel.toActions(
    onCloseClick: () -> Unit,
    onFinishClick: () -> Unit,
    onTrainingSaved: () -> Unit = {}
): CurrentTrainingActions = CurrentTrainingActions(
    onCloseClick = onCloseClick,
    onAddSectionClick = ::onOpenAddSectionDialog,
    onSelectSectionPreset = ::onAddSectionPreset,
    onDismissAddSectionDialog = ::onDismissAddSectionDialog,
    onFinishClick = onFinishClick,
    onConfirmPinNote = ::onConfirmPinNote,
    onDismissPinNoteDialog = ::onDismissPinNoteDialog,
    sections = SectionActions(
        onToggleEditing = ::onToggleSectionEditing,
        onTitleChange = ::onSectionTitleChange,
        onNoteChange = ::onSectionNoteChange,
        onClearNote = ::onClearSectionNote,
        onRequestPinNote = ::onRequestPinSectionNote,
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
        onRequestPinNote = ::onRequestPinExerciseNote,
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
        onRequestPinNote = ::onRequestPinHangboardNote,
        onAddSeries = ::onAddHangboardSeries,
        onSeriesChange = ::onHangboardSeriesChange,
        onDeleteSeries = ::onDeleteHangboardSeries,
        onDeleteExercise = ::onDeleteHangboardExercise,
        onAddExercise = ::onAddHangboardExercise
    ),
    routes = RouteActions(
        onToggleExpanded = ::onToggleRouteExpanded,
        onGradeClick = ::onOpenGradePicker,
        onGradeSelected = ::onConfirmGrade,
        onDismissGradePicker = ::onDismissGradePicker,
        onSendTypeChange = ::onChangeSendType,
        onAttemptsChange = ::onChangeAttempts,
        onRemoveTag = ::onRemoveTag,
        onAddTagClick = ::onOpenTagPicker,
        onTagsSelected = ::onConfirmTags,
        onDismissTagPicker = ::onDismissTagPicker,
        onNoteChange = ::onRouteNoteChange,
        onClearNote = ::onClearRouteNote,
        onAddMediaClick = ::onOpenAddMediaDialog,
        onMediaAdded = ::onConfirmAddMedia,
        onDismissAddMediaDialog = ::onDismissAddMediaDialog,
        onOpenMediaViewer = ::onOpenMediaViewer,
        onDismissMediaViewer = ::onDismissMediaViewer,
        onRemoveMedia = ::onRemoveMedia,
        onDeleteRoute = ::onDeleteRoute,
        onAddRoute = ::onAddRoute
    ),
    finish = FinishActions(
        onContinue = ::onContinueTraining,
        onRequestDiscard = ::onRequestDiscardTraining,
        onConfirmDiscard = ::onConfirmDiscardTraining,
        onDismissDiscard = ::onDismissDiscardTraining,
        onSaveAndUpdatePlan = { onSaveTrainingAndUpdatePlan(onTrainingSaved) },
        onSaveAndCreateNewPlan = { planName ->
            onSaveTrainingAndCreateNewPlan(planName, onTrainingSaved)
        },
        onSaveWithoutChangingPlan = {
            onSaveTrainingWithoutChangingPlan(onTrainingSaved)
        }
    )
)

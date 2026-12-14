package com.boulderingapp.ui.screens.training

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.SendType

// Pogrupowane akcje UI dla CurrentTrainingScreen — czytelny podział na sekcje, ćwiczenia i trasy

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
    val onRemoveTag: (sectionId: String, routeId: String, tag: String) -> Unit = { _, _, _ -> },
    val onAddTagClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onNoteChange: (sectionId: String, routeId: String, note: String) -> Unit = { _, _, _ -> },
    val onClearNote: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddMediaClick: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onRemoveMedia: (sectionId: String, routeId: String, mediaId: String) -> Unit = { _, _, _ -> },
    val onDeleteRoute: (sectionId: String, routeId: String) -> Unit = { _, _ -> },
    val onAddRoute: (sectionId: String) -> Unit = {}
)

data class CurrentTrainingActions(
    val onCloseClick: () -> Unit = {},
    val onAddSectionClick: () -> Unit = {},
    val onFinishClick: () -> Unit = {},
    val onConfirmPinNote: () -> Unit = {},
    val onDismissPinNoteDialog: () -> Unit = {},
    val sections: SectionActions = SectionActions(),
    val exercises: ExerciseActions = ExerciseActions(),
    val routes: RouteActions = RouteActions()
)

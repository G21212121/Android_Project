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
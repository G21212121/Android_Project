package com.boulderingapp.ui.screens.training.plans

import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.ui.screens.training.current.DeleteSectionTarget
import java.time.DayOfWeek

data class PlanEditorUiState(
    val planId: String? = null,     // null = tworzenie nowego planu, non-null = edycja istniejącego
    val name: String = "",
    val scheduledDays: Set<DayOfWeek> = emptySet(),
    val sections: List<TrainingSection> = emptyList(),
    val editingSectionId: String? = null,
    val editingExerciseId: String? = null,
    val editingHangboardId: String? = null,
    val isAddSectionDialogOpen: Boolean = false,
    val deleteSectionTarget: DeleteSectionTarget? = null,
    val isDeletePlanConfirmOpen: Boolean = false,
    val isLoading: Boolean = true,
    val isFinished: Boolean = false       // true po zapisaniu lub usunięciu planu -> popBackStack()
) {
    val isExistingPlan: Boolean get() = planId != null
    val canSave: Boolean get() = name.trim().isNotEmpty()
}

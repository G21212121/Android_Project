package com.boulderingapp.ui.screens.training.plans

import com.boulderingapp.domain.model.TrainingPlan

data class TrainingPlansUiState(
    val plans: List<TrainingPlan> = emptyList(),
    val editingPlan: TrainingPlan? = null,
    val deletePlanTarget: TrainingPlan? = null
)

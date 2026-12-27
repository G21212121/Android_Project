package com.boulderingapp.ui.screens.training.history

import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.TrainingSummary
import com.boulderingapp.ui.screens.training.current.MediaViewerTarget

data class TrainingDetailsUiState(
    val session: TrainingSession? = null,
    val summary: TrainingSummary? = null,
    val mediaViewerTarget: MediaViewerTarget? = null,
    val isLoading: Boolean = true,
    val isEditConfirmOpen: Boolean = false,
    val isDeleteConfirmOpen: Boolean = false,
    val isDeleted: Boolean = false
)

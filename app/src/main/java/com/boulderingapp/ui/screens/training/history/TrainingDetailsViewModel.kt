package com.boulderingapp.ui.screens.training.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.screens.training.current.MediaViewerTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrainingDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val sessionId: String? = savedStateHandle[Screen.TrainingDetails.ARG_SESSION_ID]

    private val _uiState = MutableStateFlow(TrainingDetailsUiState())
    val uiState: StateFlow<TrainingDetailsUiState> = _uiState.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        val id = sessionId
        if (id.isNullOrBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        viewModelScope.launch {
            trainingRepository.getFinishedSessions().collect { finishedSessions ->
                val session = finishedSessions.firstOrNull { it.id == id }
                    ?: trainingRepository.getSessionById(id)
                _uiState.update {
                    it.copy(
                        session = session,
                        summary = session?.toSummary(session.durationSeconds),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onOpenMediaViewer(items: List<TrainingMedia>) {
        if (items.isEmpty()) return
        _uiState.update { it.copy(mediaViewerTarget = MediaViewerTarget(items = items)) }
    }

    fun onDismissMediaViewer() {
        _uiState.update { it.copy(mediaViewerTarget = null) }
    }

    fun onRequestEdit() {
        _uiState.update { it.copy(isEditConfirmOpen = true) }
    }

    fun onDismissEdit() {
        _uiState.update { it.copy(isEditConfirmOpen = false) }
    }

    fun onRequestDelete() {
        _uiState.update { it.copy(isDeleteConfirmOpen = true) }
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(isDeleteConfirmOpen = false) }
    }

    fun onConfirmDelete() {
        val id = _uiState.value.session?.id ?: return
        viewModelScope.launch {
            trainingRepository.deleteSession(id)
            _uiState.update {
                it.copy(
                    isDeleteConfirmOpen = false,
                    isDeleted = true
                )
            }
        }
    }
}

package com.boulderingapp.ui.screens.training.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrainingPlansViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainingPlansUiState())
    val uiState: StateFlow<TrainingPlansUiState> = _uiState.asStateFlow()

    init {
        observePlans()
    }

    private fun observePlans() {
        viewModelScope.launch {
            trainingRepository.getPlans().collect { plans ->
                _uiState.update { it.copy(plans = plans) }
            }
        }
    }

    fun onStartEmptyWorkout() {
        val emptySession = TrainingSession(
            planId = null,
            title = "Empty Workout",
            startedAtMillis = System.currentTimeMillis(),
            sections = emptyList()
        )
        viewModelScope.launch {
            trainingRepository.startSession(emptySession)
        }
    }

    fun onStartFromPlan(plan: TrainingPlan) {
        viewModelScope.launch {
            trainingRepository.startSession(plan.toNewSession())
        }
    }

    fun onEditPlanClick(plan: TrainingPlan) {
        _uiState.update { it.copy(editingPlan = plan) }
    }

    fun onDismissEditPlan() {
        _uiState.update { it.copy(editingPlan = null) }
    }

    fun onSaveEditedPlan(updatedPlan: TrainingPlan) {
        val cleanedName = updatedPlan.name.trim()
        if (cleanedName.isEmpty()) return
        val normalized = updatedPlan.copy(
            name = cleanedName,
            updatedAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            trainingRepository.savePlan(normalized)
            _uiState.update { it.copy(editingPlan = null) }
        }
    }

    fun onRequestDeletePlan(plan: TrainingPlan) {
        _uiState.update { it.copy(deletePlanTarget = plan) }
    }

    fun onDismissDeletePlan() {
        _uiState.update { it.copy(deletePlanTarget = null) }
    }

    fun onConfirmDeletePlan() {
        val target = _uiState.value.deletePlanTarget ?: return
        viewModelScope.launch {
            trainingRepository.deletePlan(target.id)
            _uiState.update { state ->
                state.copy(
                    deletePlanTarget = null,
                    editingPlan = if (state.editingPlan?.id == target.id) null else state.editingPlan
                )
            }
        }
    }
}

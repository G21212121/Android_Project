package com.boulderingapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.repository.HomeRepository
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeCalendarData()
        observeActiveTraining()
    }

    fun onMonthChanged(month: YearMonth) {
        _uiState.update { it.copy(displayedMonth = month) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    private fun observeCalendarData() {
        viewModelScope.launch {
            homeRepository.getCalendarData().collect { data ->
                _uiState.update {
                    it.copy(
                        weeksStreak = data.weeksStreak,
                        workoutGradesByDate = data.workoutGradesByDate
                    )
                }
            }
        }
    }

    private fun observeActiveTraining() {
        viewModelScope.launch {
            trainingRepository.getActiveSession().collect { session ->
                _uiState.update {
                    it.copy(hasActiveTraining = session != null && !session.isFinished)
                }
            }
        }
    }
}

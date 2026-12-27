package com.boulderingapp.ui.screens.training.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

private val MONTH_HEADER_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

@HiltViewModel
class HistoryTrainingsViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(HistoryTrainingFilter.ALL)
    private val _uiState = MutableStateFlow(HistoryTrainingsUiState())
    val uiState: StateFlow<HistoryTrainingsUiState> = _uiState.asStateFlow()

    init {
        observeFinishedSessions()
    }

    private fun observeFinishedSessions() {
        viewModelScope.launch {
            combine(
                trainingRepository.getFinishedSessions(),
                _selectedFilter
            ) { sessions, filter ->
                buildHistoryUiState(sessions = sessions, filter = filter)
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun onFilterSelected(filter: HistoryTrainingFilter) {
        _selectedFilter.value = filter
    }
}

internal fun buildHistoryUiState(
    sessions: List<TrainingSession>,
    filter: HistoryTrainingFilter
): HistoryTrainingsUiState {
    val sorted = sessions.sortedByDescending { it.startedAtMillis }

    val allItems = sorted.map { session ->
        HistorySessionItem(
            sessionId = session.id,
            startedAtMillis = session.startedAtMillis,
            summary = session.toSummary(session.durationSeconds),
            sectionTitles = session.sections.map { it.title }
        )
    }

    val filtered = when (filter) {
        HistoryTrainingFilter.ALL -> allItems
        HistoryTrainingFilter.BOULDERING -> allItems.filter { it.summary.hasBouldering }
        HistoryTrainingFilter.STRENGTH_HANGBOARD -> allItems.filter {
            it.summary.hasExercises || it.summary.hasHangboard
        }
    }

    val zoneId = ZoneId.systemDefault()
    val grouped = filtered
        .groupBy { item ->
            YearMonth.from(Instant.ofEpochMilli(item.startedAtMillis).atZone(zoneId))
        }
        .entries
        .sortedByDescending { it.key }
        .map { (yearMonth, items) ->
            HistoryMonthGroup(
                monthKey = yearMonth.toString(),
                monthLabel = yearMonth.format(MONTH_HEADER_FORMATTER),
                items = items
            )
        }

    return HistoryTrainingsUiState(
        selectedFilter = filter,
        monthGroups = grouped,
        totalSessionsCount = allItems.size,
        isLoading = false
    )
}

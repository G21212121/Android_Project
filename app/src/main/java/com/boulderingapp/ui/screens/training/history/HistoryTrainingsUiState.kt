package com.boulderingapp.ui.screens.training.history

import com.boulderingapp.domain.model.TrainingSummary

enum class HistoryTrainingFilter(val label: String) {
    ALL("All"),
    BOULDERING("Bouldering"),
    STRENGTH_HANGBOARD("Strength & Hangboard")
}

data class HistorySessionItem(
    val sessionId: String,
    val startedAtMillis: Long,
    val summary: TrainingSummary,
    val sectionTitles: List<String>
)

data class HistoryMonthGroup(
    val monthKey: String,
    val monthLabel: String,
    val items: List<HistorySessionItem>
)

data class HistoryTrainingsUiState(
    val selectedFilter: HistoryTrainingFilter = HistoryTrainingFilter.ALL,
    val monthGroups: List<HistoryMonthGroup> = emptyList(),
    val totalSessionsCount: Int = 0,
    val isLoading: Boolean = true
)

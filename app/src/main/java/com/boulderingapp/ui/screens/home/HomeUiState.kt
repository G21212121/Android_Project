package com.boulderingapp.ui.screens.home

import com.boulderingapp.domain.model.ClimbGrade
import java.time.LocalDate
import java.time.YearMonth

data class HomeUiState(
    val hasActiveTraining: Boolean = false,
    val weeksStreak: Int = 0,
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = LocalDate.now(),
    val workoutGradesByDate: Map<LocalDate, ClimbGrade> = emptyMap(),
    val isLoading: Boolean = false
)

package com.boulderingapp.ui.screens.profile

import com.boulderingapp.domain.model.BodyWeightChartRange
import com.boulderingapp.domain.model.BodyWeightEntry
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.TimePeriod
import java.time.LocalDate
import java.time.YearMonth

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val bodyWeightKg: Float? = null,
    val bodyWeightHistory: List<BodyWeightEntry> = emptyList(),
    val selectedBwRange: BodyWeightChartRange = BodyWeightChartRange.ONE_MONTH,
    val highestGrade: ClimbGrade? = null,
    val selectedPeriod: TimePeriod = TimePeriod.TOTAL,
    val topCount: Int = 0,
    val flashCount: Int = 0,
    val gradePyramid: List<GradePyramidItem> = emptyList(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = LocalDate.now(),
    val workoutGradesByDate: Map<LocalDate, ClimbGrade> = emptyMap(),
    val isLoading: Boolean = false
)

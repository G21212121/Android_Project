package com.boulderingapp.domain.model

import java.time.LocalDate

// Okres czasu używany do filtrowania statystyk profilu (np. w ProfileScreen i ProfileRepository)
enum class TimePeriod(val label: String) {
    TOTAL("Total"),
    LAST_WEEK("Last week"),
    LAST_MONTH("Last month"),
    LAST_YEAR("Last year")
}

// Zakres widocznego okna wykresu masy ciała (BW) na ProfileScreen
enum class BodyWeightChartRange(
    val label: String,
    val visibleDays: Int?
) {
    ONE_MONTH("1M", 30),
    THREE_MONTHS("3M", 90),
    ONE_YEAR("1Y", 365),
    ALL("ALL", null)
}

// Pojedynczy pomiar masy ciała (maksymalnie 1 wpis na dzień)
data class BodyWeightEntry(
    val date: LocalDate,
    val weightKg: Float
)

// Pojedynczy słupek piramidy trudności dla danego stopnia
data class GradePyramidItem(
    val grade: ClimbGrade,
    val count: Int
)

// Podstawowe dane profilu użytkownika
data class UserProfile(
    val username: String,
    val email: String = "",
    val avatarUrl: String? = null,
    val bodyWeightKg: Float? = null,
    val isDarkTheme: Boolean = true,
    val animationFps: Int? = 60
)

// Statystyki wspinaczkowe użytkownika dla wybranego okresu czasu
data class ProfileStats(
    val period: TimePeriod,
    val highestGrade: ClimbGrade? = null,
    val topCount: Int = 0,
    val flashCount: Int = 0,
    val gradePyramid: List<GradePyramidItem> = emptyList()
)

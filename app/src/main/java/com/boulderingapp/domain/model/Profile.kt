package com.boulderingapp.domain.model

// Okres czasu używany do filtrowania statystyk profilu (np. w ProfileScreen i ProfileRepository)
enum class TimePeriod(val label: String) {
    TOTAL("Total"),
    LAST_WEEK("Last week"),
    LAST_MONTH("Last month"),
    LAST_YEAR("Last year")
}

// Pojedynczy słupek piramidy trudności dla danego stopnia
data class GradePyramidItem(
    val grade: ClimbGrade,
    val count: Int
)

// Podstawowe dane profilu użytkownika
data class UserProfile(
    val username: String,
    val avatarUrl: String? = null,
    val bodyWeightKg: Float? = null
)

// Statystyki wspinaczkowe użytkownika dla wybranego okresu czasu
data class ProfileStats(
    val period: TimePeriod,
    val highestGrade: ClimbGrade? = null,
    val topCount: Int = 0,
    val flashCount: Int = 0,
    val gradePyramid: List<GradePyramidItem> = emptyList()
)

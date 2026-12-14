package com.boulderingapp.domain.model

import java.time.LocalDate

// Dane sekcji głównej: seria tygodni treningowych oraz najwyższy zdobyty stopień w konkretnych dniach
data class HomeCalendarData(
    val weeksStreak: Int = 0,
    val workoutGradesByDate: Map<LocalDate, ClimbGrade> = emptyMap()
)

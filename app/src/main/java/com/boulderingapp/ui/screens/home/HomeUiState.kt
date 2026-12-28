package com.boulderingapp.ui.screens.home

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSummary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class LastWorkoutPreview(
    val sessionId: String,
    val startedAtMillis: Long,
    val summary: TrainingSummary
)

data class ScheduledPlanPreview(
    val plan: TrainingPlan,
    val scheduledDay: DayOfWeek,
    val isToday: Boolean
)

data class ActiveWorkoutPreview(
    val title: String,
    val elapsedSeconds: Long,
    val hasBouldering: Boolean,
    val hasSections: Boolean,
    val routesDone: Int,
    val totalAttempts: Int,
    val completedExercises: Int,
    val totalExercises: Int,
    val completedSets: Int,
    val totalSets: Int
) {
    val formattedTime: String
        get() {
            val safeSeconds = elapsedSeconds.coerceAtLeast(0L)
            val hours = safeSeconds / 3600
            val minutes = (safeSeconds % 3600) / 60
            val seconds = safeSeconds % 60
            return "%d : %02d : %02d".format(hours, minutes, seconds)
        }
}

data class HomeUiState(
    val lastWorkout: LastWorkoutPreview? = null,
    val scheduledPlans: List<ScheduledPlanPreview> = emptyList(),
    val activeWorkout: ActiveWorkoutPreview? = null,
    val weeksStreak: Int = 0,
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = LocalDate.now(),
    val workoutGradesByDate: Map<LocalDate, ClimbGrade> = emptyMap(),
    val isLoading: Boolean = false
) {
    val hasActiveTraining: Boolean
        get() = activeWorkout != null
}

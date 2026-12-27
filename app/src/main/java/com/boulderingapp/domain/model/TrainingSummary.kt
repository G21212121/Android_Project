package com.boulderingapp.domain.model

import kotlin.math.roundToInt

// Podsumowanie sesji treningowej wyświetlane w oknie FINISH
data class TrainingSummary(
    val title: String,
    val durationSeconds: Long,
    val hasSourcePlan: Boolean,
    val hasBouldering: Boolean,
    val totalSends: Int,
    val flashCount: Int,
    val totalAttempts: Int,
    val bestGrade: ClimbGrade?,
    val topAverageGrade: ClimbGrade?,
    val topAverageCount: Int,
    val hasExercises: Boolean,
    val exerciseCount: Int,
    val exerciseTotalSets: Int,
    val exerciseTotalVolumeKg: Float,
    val exerciseTotalReps: Int,
    val exerciseTotalTimeSeconds: Int,
    val hasHangboard: Boolean,
    val hangboardCount: Int,
    val hangboardTotalSets: Int,
    val hangboardTotalTimeSeconds: Int,
    val hangboardTotalReps: Int
) {
    val formattedDuration: String
        get() {
            val safeSeconds = durationSeconds.coerceAtLeast(0L)
            val hours = safeSeconds / 3600
            val minutes = (safeSeconds % 3600) / 60
            val seconds = safeSeconds % 60
            return "%d : %02d : %02d".format(hours, minutes, seconds)
        }
}

fun TrainingSession.toSummary(durationSeconds: Long): TrainingSummary {
    val trainingSections = sections.filterNot { it.isWarmUp }

    val allRoutes = trainingSections
        .filterIsInstance<TrainingSection.BoulderingSection>()
        .flatMap { it.routes }

    val completedRoutes = allRoutes.filter {
        it.sendType == SendType.TOP || it.sendType == SendType.FLASH
    }
    val flashCount = allRoutes.count { it.sendType == SendType.FLASH }
    val totalAttempts = allRoutes.sumOf { it.attempts }

    val gradedCompleted = completedRoutes
        .filter { it.grade != ClimbGrade.UNKNOWN }
        .sortedByDescending { it.grade.ordinal }

    val bestGrade = gradedCompleted.firstOrNull()?.grade
    val topUpToEight = gradedCompleted.take(8)
    val topAverageGrade = if (topUpToEight.isNotEmpty()) {
        val avgOrdinal = topUpToEight
            .map { it.grade.ordinal }
            .average()
            .roundToInt()
            .coerceIn(1, ClimbGrade.entries.lastIndex)
        ClimbGrade.entries[avgOrdinal]
    } else {
        null
    }

    val allExercises = trainingSections
        .filterIsInstance<TrainingSection.ExerciseSection>()
        .flatMap { it.exercises }

    var exerciseTotalSets = 0
    var exerciseTotalVolumeKg = 0f
    var exerciseTotalReps = 0
    var exerciseTotalTimeSeconds = 0

    allExercises.forEach { exercise ->
        exercise.series.forEach { series ->
            val sets = series.seriesCount.coerceAtLeast(0)
            exerciseTotalSets += sets
            when (exercise.metricType) {
                ExerciseMetricType.REPS -> {
                    val reps = series.reps.coerceAtLeast(0)
                    exerciseTotalReps += sets * reps
                    val weight = series.weightKg
                    if (weight != null && weight > 0f) {
                        exerciseTotalVolumeKg += sets * reps * weight
                    }
                }

                ExerciseMetricType.TIME -> {
                    exerciseTotalTimeSeconds += sets * series.durationSeconds.coerceAtLeast(0)
                }
            }
        }
    }

    val allHangboards = trainingSections
        .filterIsInstance<TrainingSection.HangboardSection>()
        .flatMap { it.exercises }

    var hangboardTotalSets = 0
    var hangboardTotalTimeSeconds = 0
    var hangboardTotalReps = 0

    allHangboards.forEach { hang ->
        hang.series.forEach { series ->
            val sets = series.seriesCount.coerceAtLeast(0)
            hangboardTotalSets += sets
            when (hang.metricType) {
                ExerciseMetricType.TIME -> {
                    hangboardTotalTimeSeconds += sets * series.durationSeconds.coerceAtLeast(0)
                }

                ExerciseMetricType.REPS -> {
                    hangboardTotalReps += sets * series.reps.coerceAtLeast(0)
                }
            }
        }
    }

    return TrainingSummary(
        title = title,
        durationSeconds = durationSeconds,
        hasSourcePlan = !planId.isNullOrBlank(),
        hasBouldering = allRoutes.isNotEmpty(),
        totalSends = completedRoutes.size,
        flashCount = flashCount,
        totalAttempts = totalAttempts,
        bestGrade = bestGrade,
        topAverageGrade = topAverageGrade,
        topAverageCount = topUpToEight.size,
        hasExercises = allExercises.isNotEmpty(),
        exerciseCount = allExercises.size,
        exerciseTotalSets = exerciseTotalSets,
        exerciseTotalVolumeKg = exerciseTotalVolumeKg,
        exerciseTotalReps = exerciseTotalReps,
        exerciseTotalTimeSeconds = exerciseTotalTimeSeconds,
        hasHangboard = allHangboards.isNotEmpty(),
        hangboardCount = allHangboards.size,
        hangboardTotalSets = hangboardTotalSets,
        hangboardTotalTimeSeconds = hangboardTotalTimeSeconds,
        hangboardTotalReps = hangboardTotalReps
    )
}

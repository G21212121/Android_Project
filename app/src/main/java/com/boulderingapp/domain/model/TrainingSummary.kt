package com.boulderingapp.domain.model

import kotlin.math.roundToInt

// Podsumowanie sesji treningowej wyświetlane w oknie FINISH, historii i szczegółach treningu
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
    val hangboardTotalReps: Int,
    val hangboardTotalVolumeKg: Float = 0f,
    val hangboardAvgLoadKg: Float? = null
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

// Wylicza podsumowanie sesji; bodyWeightOverrideKg służy wyłącznie do aktywnej sesji przed jej zakończeniem
fun TrainingSession.toSummary(
    durationSeconds: Long,
    bodyWeightOverrideKg: Float? = null
): TrainingSummary {
    val effectiveBodyWeightKg = if (isFinished) {
        userBodyWeightKg
    } else {
        bodyWeightOverrideKg ?: userBodyWeightKg
    }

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
                    val loadKg = if (exercise.usesBodyWeight) {
                        ((effectiveBodyWeightKg ?: 0f) + (series.weightKg ?: 0f)).coerceAtLeast(0f)
                    } else {
                        (series.weightKg ?: 0f).coerceAtLeast(0f)
                    }
                    exerciseTotalVolumeKg += sets * reps * loadKg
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
    var hangboardTotalVolumeKg = 0f
    var hangboardWeightedLoadSeconds = 0f

    allHangboards.forEach { hang ->
        hang.series.forEach { series ->
            val sets = series.seriesCount.coerceAtLeast(0)
            hangboardTotalSets += sets
            // Na hangboardzie zawsze działa BW + weightKg lub BW - weightKg
            val loadKg = ((effectiveBodyWeightKg ?: 0f) + (series.weightKg ?: 0f)).coerceAtLeast(0f)

            when (hang.metricType) {
                ExerciseMetricType.TIME -> {
                    val seconds = sets * series.durationSeconds.coerceAtLeast(0)
                    hangboardTotalTimeSeconds += seconds
                    hangboardWeightedLoadSeconds += seconds * loadKg
                }

                ExerciseMetricType.REPS -> {
                    val reps = sets * series.reps.coerceAtLeast(0)
                    hangboardTotalReps += reps
                    hangboardTotalVolumeKg += reps * loadKg
                }
            }
        }
    }

    val hangboardAvgLoadKg = if (hangboardTotalTimeSeconds > 0 && hangboardWeightedLoadSeconds > 0f) {
        hangboardWeightedLoadSeconds / hangboardTotalTimeSeconds
    } else {
        null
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
        hangboardTotalReps = hangboardTotalReps,
        hangboardTotalVolumeKg = hangboardTotalVolumeKg,
        hangboardAvgLoadKg = hangboardAvgLoadKg
    )
}

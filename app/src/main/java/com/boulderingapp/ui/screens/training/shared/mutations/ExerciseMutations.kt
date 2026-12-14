package com.boulderingapp.ui.screens.training.shared.mutations

import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession

// Czyste, niemutowalne operacje na ćwiczeniach i seriach w ramach TrainingSession

internal fun TrainingSession.findExercise(
    sectionId: String,
    exerciseId: String
): Exercise? = sections
    .filterIsInstance<TrainingSection.ExerciseSection>()
    .firstOrNull { it.id == sectionId }
    ?.exercises
    ?.firstOrNull { it.id == exerciseId }

internal fun TrainingSession.updateExercise(
    sectionId: String,
    exerciseId: String,
    transform: (Exercise) -> Exercise
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.ExerciseSection && section.id == sectionId) {
            section.copy(
                exercises = section.exercises.map { exercise ->
                    if (exercise.id == exerciseId) transform(exercise) else exercise
                }
            )
        } else {
            section
        }
    }
)

internal fun TrainingSession.addExercise(
    sectionId: String,
    exercise: Exercise
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.ExerciseSection && section.id == sectionId) {
            section.copy(exercises = section.exercises + exercise)
        } else {
            section
        }
    }
)

internal fun TrainingSession.deleteExercise(
    sectionId: String,
    exerciseId: String
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.ExerciseSection && section.id == sectionId) {
            section.copy(exercises = section.exercises.filterNot { it.id == exerciseId })
        } else {
            section
        }
    }
)

internal fun TrainingSession.addExerciseSeries(
    sectionId: String,
    exerciseId: String
): TrainingSession = updateExercise(sectionId, exerciseId) { exercise ->
    val template = exercise.series.lastOrNull()
    val newSeries = if (template != null) {
        ExerciseSeries(
            seriesCount = template.seriesCount,
            reps = template.reps,
            durationSeconds = template.durationSeconds,
            weightKg = template.weightKg
        )
    } else {
        ExerciseSeries()
    }
    exercise.copy(series = exercise.series + newSeries)
}

internal fun TrainingSession.deleteExerciseSeries(
    sectionId: String,
    exerciseId: String,
    seriesId: String
): TrainingSession = updateExercise(sectionId, exerciseId) { exercise ->
    exercise.copy(series = exercise.series.filterNot { it.id == seriesId })
}

internal fun TrainingSession.updateExerciseSeries(
    sectionId: String,
    exerciseId: String,
    updatedSeries: ExerciseSeries
): TrainingSession = updateExercise(sectionId, exerciseId) { exercise ->
    exercise.copy(
        series = exercise.series.map { series ->
            if (series.id == updatedSeries.id) updatedSeries else series
        }
    )
}

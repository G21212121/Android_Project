package com.boulderingapp.ui.screens.training.shared.mutations

import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession

// Czyste, niemutowalne operacje na ćwiczeniach i seriach w sekcji HANGBOARD

internal fun TrainingSession.findHangboardExercise(
    sectionId: String,
    exerciseId: String
): HangboardExercise? = sections
    .filterIsInstance<TrainingSection.HangboardSection>()
    .firstOrNull { it.id == sectionId }
    ?.exercises
    ?.firstOrNull { it.id == exerciseId }

internal fun TrainingSession.updateHangboardExercise(
    sectionId: String,
    exerciseId: String,
    transform: (HangboardExercise) -> HangboardExercise
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.HangboardSection && section.id == sectionId) {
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

internal fun TrainingSession.addHangboardExercise(
    sectionId: String,
    exercise: HangboardExercise
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.HangboardSection && section.id == sectionId) {
            section.copy(exercises = section.exercises + exercise)
        } else {
            section
        }
    }
)

internal fun TrainingSession.deleteHangboardExercise(
    sectionId: String,
    exerciseId: String
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.HangboardSection && section.id == sectionId) {
            section.copy(exercises = section.exercises.filterNot { it.id == exerciseId })
        } else {
            section
        }
    }
)

internal fun TrainingSession.addHangboardSeries(
    sectionId: String,
    exerciseId: String
): TrainingSession = updateHangboardExercise(sectionId, exerciseId) { exercise ->
    val template = exercise.series.lastOrNull()
    val newSeries = if (template != null) {
        ExerciseSeries(
            seriesCount = template.seriesCount,
            reps = template.reps,
            durationSeconds = template.durationSeconds,
            weightKg = template.weightKg
        )
    } else {
        ExerciseSeries(seriesCount = 1, reps = 5, durationSeconds = 10, weightKg = null)
    }
    exercise.copy(series = exercise.series + newSeries)
}

internal fun TrainingSession.deleteHangboardSeries(
    sectionId: String,
    exerciseId: String,
    seriesId: String
): TrainingSession = updateHangboardExercise(sectionId, exerciseId) { exercise ->
    exercise.copy(series = exercise.series.filterNot { it.id == seriesId })
}

internal fun TrainingSession.updateHangboardSeries(
    sectionId: String,
    exerciseId: String,
    updatedSeries: ExerciseSeries
): TrainingSession = updateHangboardExercise(sectionId, exerciseId) { exercise ->
    exercise.copy(
        series = exercise.series.map { series ->
            if (series.id == updatedSeries.id) updatedSeries else series
        }
    )
}

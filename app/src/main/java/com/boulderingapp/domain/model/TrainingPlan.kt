package com.boulderingapp.domain.model

import java.util.UUID

// Szablon planu treningowego (np. Plan A) używany w Previous Trainings
// do uruchomienia nowej sesji z wcześniej zaplanowaną strukturą sekcji
data class TrainingPlan(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val sections: List<TrainingSection> = emptyList()
) {
    fun toNewSession(): TrainingSession {
        val copiedSections = sections.map { section ->
            when (section) {
                is TrainingSection.ExerciseSection -> section.copy(
                    id = UUID.randomUUID().toString(),
                    exercises = section.exercises.map { exercise ->
                        exercise.copy(
                            id = UUID.randomUUID().toString(),
                            series = exercise.series.map {
                                it.copy(id = UUID.randomUUID().toString())
                            }
                        )
                    }
                )

                is TrainingSection.BoulderingSection -> section.copy(
                    id = UUID.randomUUID().toString(),
                    routes = emptyList()            // Nowy trening zaczyna się od pustej listy dróg
                )
            }
        }

        return TrainingSession(
            planId = id,
            title = name,
            startedAtMillis = System.currentTimeMillis(),
            sections = copiedSections
        )
    }
}
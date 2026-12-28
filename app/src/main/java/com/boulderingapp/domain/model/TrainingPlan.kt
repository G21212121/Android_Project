package com.boulderingapp.domain.model

import java.time.DayOfWeek
import java.util.UUID

// Szablon planu treningowego (np. Plan A) używany w Previous Trainings
// do uruchomienia nowej sesji z wcześniej zaplanowaną strukturą sekcji
data class TrainingPlan(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val sections: List<TrainingSection> = emptyList(),
    val scheduledDays: Set<DayOfWeek> = emptySet(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = createdAtMillis
) {
    fun toNewSession(): TrainingSession {
        val copiedSections = sections.map { section ->
            val keptSectionNote = section.note.takeIf { section.isNotePinned }
            when (section) {
                is TrainingSection.ExerciseSection -> section.copy(
                    id = UUID.randomUUID().toString(),
                    note = keptSectionNote,
                    isNotePinned = keptSectionNote != null,
                    exercises = section.exercises.map { exercise ->
                        val keptExerciseNote = exercise.note.takeIf { exercise.isNotePinned }
                        exercise.copy(
                            id = UUID.randomUUID().toString(),
                            note = keptExerciseNote,
                            isNotePinned = keptExerciseNote != null,
                            series = exercise.series.map {
                                it.copy(
                                    id = UUID.randomUUID().toString(),
                                    isCompleted = false
                                )
                            }
                        )
                    }
                )

                is TrainingSection.BoulderingSection -> section.copy(
                    id = UUID.randomUUID().toString(),
                    note = keptSectionNote,
                    isNotePinned = keptSectionNote != null,
                    routes = emptyList()            // Nowy trening zaczyna się od pustej listy dróg
                )

                is TrainingSection.HangboardSection -> section.copy(
                    id = UUID.randomUUID().toString(),
                    note = keptSectionNote,
                    isNotePinned = keptSectionNote != null,
                    exercises = section.exercises.map { hang ->
                        val keptHangNote = hang.note.takeIf { hang.isNotePinned }
                        hang.copy(
                            id = UUID.randomUUID().toString(),
                            note = keptHangNote,
                            isNotePinned = keptHangNote != null,
                            series = hang.series.map {
                                it.copy(
                                    id = UUID.randomUUID().toString(),
                                    isCompleted = false
                                )
                            }
                        )
                    }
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

    companion object {
        // Tworzy szablon planu z bieżącej sesji (zachowuje tylko przypięte notatki, zeruje listę tras i generuje nowe ID)
        fun fromSession(
            session: TrainingSession,
            id: String = UUID.randomUUID().toString(),
            name: String = session.title,
            scheduledDays: Set<DayOfWeek> = emptySet(),
            createdAtMillis: Long = System.currentTimeMillis(),
            updatedAtMillis: Long = createdAtMillis
        ): TrainingPlan {
            val templateSections = session.sections.map { section ->
                val keptSectionNote = section.note.takeIf { section.isNotePinned }
                when (section) {
                    is TrainingSection.ExerciseSection -> section.copy(
                        id = UUID.randomUUID().toString(),
                        note = keptSectionNote,
                        isNotePinned = keptSectionNote != null,
                        exercises = section.exercises.map { exercise ->
                            val keptExerciseNote = exercise.note.takeIf { exercise.isNotePinned }
                            exercise.copy(
                                id = UUID.randomUUID().toString(),
                                note = keptExerciseNote,
                                isNotePinned = keptExerciseNote != null,
                                series = exercise.series.map {
                                    it.copy(
                                        id = UUID.randomUUID().toString(),
                                        isCompleted = false
                                    )
                                }
                            )
                        }
                    )

                    is TrainingSection.BoulderingSection -> section.copy(
                        id = UUID.randomUUID().toString(),
                        note = keptSectionNote,
                        isNotePinned = keptSectionNote != null,
                        routes = emptyList()
                    )

                    is TrainingSection.HangboardSection -> section.copy(
                        id = UUID.randomUUID().toString(),
                        note = keptSectionNote,
                        isNotePinned = keptSectionNote != null,
                        exercises = section.exercises.map { hang ->
                            val keptHangNote = hang.note.takeIf { hang.isNotePinned }
                            hang.copy(
                                id = UUID.randomUUID().toString(),
                                note = keptHangNote,
                                isNotePinned = keptHangNote != null,
                                series = hang.series.map {
                                    it.copy(
                                        id = UUID.randomUUID().toString(),
                                        isCompleted = false
                                    )
                                }
                            )
                        }
                    )
                }
            }

            return TrainingPlan(
                id = id,
                name = name.ifBlank { session.title },
                sections = templateSections,
                scheduledDays = scheduledDays,
                createdAtMillis = createdAtMillis,
                updatedAtMillis = updatedAtMillis
            )
        }
    }
}
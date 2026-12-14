package com.boulderingapp.domain.model

import java.util.UUID

// Wspólny typ 'section' w planie i sesji treningowej
sealed interface TrainingSection {
    val id: String
    val title: String
    val note: String?
    val isNotePinned: Boolean

    data class ExerciseSection(
        override val id: String = UUID.randomUUID().toString(),
        override val title: String = "WARM UP",
        override val note: String? = null,
        override val isNotePinned: Boolean = false,
        val exercises: List<Exercise> = emptyList()
    ) : TrainingSection

    data class BoulderingSection(
        override val id: String = UUID.randomUUID().toString(),
        override val title: String = "BOULDERING SECTION",
        override val note: String? = null,
        override val isNotePinned: Boolean = false,
        val routes: List<BoulderRoute> = emptyList()
    ) : TrainingSection

    data class HangboardSection(
        override val id: String = UUID.randomUUID().toString(),
        override val title: String = "HANGBOARD",
        override val note: String? = null,
        override val isNotePinned: Boolean = false,
        val exercises: List<HangboardExercise> = emptyList()
    ) : TrainingSection
}

// Aktywna lub zakończona sesja treningowa
data class TrainingSession(
    val id: String = UUID.randomUUID().toString(),
    val planId: String? = null,                // ID planu źródłowego (null jeśli trening bez planu)
    val title: String = "Training",
    val startedAtMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val isFinished: Boolean = false,
    val sections: List<TrainingSection> = emptyList()
)
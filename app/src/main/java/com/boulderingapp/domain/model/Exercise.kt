package com.boulderingapp.domain.model

import java.util.UUID

// Tryb metryki ćwiczenia: powtórzenia (Reps) albo czas w sekundach (Time)
enum class ExerciseMetricType(
    val columnLabel: String,
    val toggleLabel: String
) {
    REPS("Reps", "Reps"),
    TIME("Time (s)", "Time")
}

// Pojedynczy wiersz w tabelce serii ćwiczenia (Series | Reps / Time (s) | Weight)
// weightKg == null oznacza BW (Body Weight)
data class ExerciseSeries(
    val id: String = UUID.randomUUID().toString(),
    val seriesCount: Int = 1,
    val reps: Int = 10,
    val durationSeconds: Int = 30,
    val weightKg: Float? = null,
    val isCompleted: Boolean = false
)

// Pojedyncze ćwiczenie w sekcji (np.: DB Bench Press, Weighted Pull-ups, Plank):
// usesBodyWeight == false -> czysty ciężar zewnętrzny (kg)
// usesBodyWeight == true -> BW, BW + weightKg lub BW - weightKg
data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New Exercise",
    val metricType: ExerciseMetricType = ExerciseMetricType.REPS,
    val usesBodyWeight: Boolean = false,
    val note: String? = null,
    val isNotePinned: Boolean = false,
    val series: List<ExerciseSeries> = listOf(ExerciseSeries())
)
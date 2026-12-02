package com.boulderingapp.domain.model

import java.util.UUID

// Pojedynczy wiersz w tabelce serii ćwiczenia (Series | Reps | Weight)
// weightKg == null oznacza BW (Body Weight)
data class ExerciseSeries(
    val id: String = UUID.randomUUID().toString(),
    val seriesCount: Int = 1,
    val reps: Int = 10,
    val weightKg: Float? = null
)

// Pojedyncze ćwiczenie w sekcji (np.: DB Bench Press):
data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New Exercise",
    val note: String? = null,
    val series: List<ExerciseSeries> = listOf(ExerciseSeries())
)
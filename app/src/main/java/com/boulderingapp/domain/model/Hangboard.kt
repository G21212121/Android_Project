package com.boulderingapp.domain.model

import java.util.UUID

// Typy chwytów na chwytotablicy / ściance
enum class HangboardGripType(val label: String) {
    HALF_CRIMP("Half Crimp"),
    OPEN_HAND("Open Hand"),
    DRAG("Drag"),
    FULL_CRIMP("Full Crimp"),
    SLOPER("Sloper"),
    PINCH("Pinch"),
    POCKET("Pocket"),
    JUG("Jug")
}

// Palce używane podczas zwisu (bazowo 4 palce: Index, Middle, Ring, Pinky; opcjonalnie Thumb np. dla Pinch)
enum class HangboardFinger(val shortLabel: String, val fullName: String) {
    THUMB("T", "Thumb"),
    INDEX("I", "Index"),
    MIDDLE("M", "Middle"),
    RING("R", "Ring"),
    PINKY("P", "Pinky");

    companion object {
        val DEFAULT_FOUR: Set<HangboardFinger> = setOf(INDEX, MIDDLE, RING, PINKY)
    }
}

// Ćwiczenie w sekcji HANGBOARD (bazowo: 4 palce, 20 mm, 0° płasko, tryb Time w sekundach, waga BW)
data class HangboardExercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Hang nr. 1",
    val gripType: HangboardGripType = HangboardGripType.HALF_CRIMP,
    val fingers: Set<HangboardFinger> = HangboardFinger.DEFAULT_FOUR,
    val edgeWidthMm: Int? = 20,
    val slopeAngleDeg: Int = 0,
    val metricType: ExerciseMetricType = ExerciseMetricType.TIME,
    val note: String? = null,
    val isNotePinned: Boolean = false,
    val series: List<ExerciseSeries> = listOf(
        ExerciseSeries(seriesCount = 1, reps = 5, durationSeconds = 10, weightKg = null)
    )
)

fun Set<HangboardFinger>.formatFingersSummary(): String = when {
    isEmpty() -> "No fingers"
    this == HangboardFinger.DEFAULT_FOUR -> "4 fingers"
    size == HangboardFinger.entries.size -> "All 5"
    else -> {
        val ordered = HangboardFinger.entries.filter { it in this }
        "${ordered.size}f (${ordered.joinToString("·") { it.shortLabel }})"
    }
}

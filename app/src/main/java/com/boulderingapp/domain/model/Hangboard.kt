package com.boulderingapp.domain.model

import java.util.UUID

// Typy chwytów na chwytotablicy / ściance
enum class HangboardGripType(val label: String) {
    OPEN_HAND("Open Hand"),
    HALF_CRIMP("Half Crimp"),
    FULL_CRIMP("Full Crimp"),
    DRAG("Drag"),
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

// Wybór ręki / obu rąk podczas zwisu
enum class HangboardHand(val label: String, val badgeLabel: String) {
    BOTH("Both", "Both hands"),
    LEFT("Left", "Left hand"),
    RIGHT("Right", "Right hand")
}

// Ćwiczenie w sekcji HANGBOARD (bazowo: obie ręce, 4 palce, 20 mm, 0° płasko, tryb Time w sekundach, waga BW)
data class HangboardExercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Hang nr. 1",
    val hand: HangboardHand = HangboardHand.BOTH,
    val gripType: HangboardGripType = HangboardGripType.OPEN_HAND,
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

package com.boulderingapp.domain.model

import java.util.UUID

// Status przejścia — odpowiedni kolor kółka trasy:
// FLASH (żółty), TOP (zielony), ATTEMPT (jasnoniebieski)
enum class SendType(val label: String){
    FLASH("Flash"),
    TOP("Top"),
    ATTEMPT("Attempt");

    companion object {
        fun fromLabel(label: String): SendType? =
            entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) }
    }
}


// Typ załączonego media - IMAGE / VIDEO:
enum class MediaType {
    IMAGE,
    VIDEO
}

// Klasa opisująca media:
data class TrainingMedia(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val type: MediaType
)


// Główna klasa; Opisuje trase wspinaczkową (bouldering'ową) w systemie:
data class BoulderRoute(
    val id: String = UUID.randomUUID().toString(),
    val grade: ClimbGrade = ClimbGrade.G5C,
    val sendType: SendType = SendType.ATTEMPT,
    val attempts: Int = 1,
    val tags: List<BoulderTag> = emptyList(),
    val note: String? = null,
    val media: List<TrainingMedia> = emptyList(),
    val loggedAtSeconds: Long = 0L
) {
    companion object {
        const val MAX_IMAGES = 12
        const val MAX_VIDEOS = 4
    }
}
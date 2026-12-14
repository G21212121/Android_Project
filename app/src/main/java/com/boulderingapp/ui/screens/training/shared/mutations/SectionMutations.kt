package com.boulderingapp.ui.screens.training.shared.mutations

import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession

// Czyste, niemutowalne operacje na sekcjach w ramach TrainingSession

internal fun TrainingSession.updateSection(
    sectionId: String,
    transform: (TrainingSection) -> TrainingSection
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section.id == sectionId) transform(section) else section
    }
)

internal fun TrainingSession.updateSectionTitle(
    sectionId: String,
    title: String
): TrainingSession = updateSection(sectionId) { section ->
    when (section) {
        is TrainingSection.ExerciseSection -> section.copy(title = title)
        is TrainingSection.BoulderingSection -> section.copy(title = title)
        is TrainingSection.HangboardSection -> section.copy(title = title)
    }
}

internal fun TrainingSession.updateSectionNote(
    sectionId: String,
    note: String
): TrainingSession = updateSection(sectionId) { section ->
    val cleaned = note.ifEmpty { null }
    val pinned = if (cleaned.isNullOrBlank()) false else section.isNotePinned
    when (section) {
        is TrainingSection.ExerciseSection -> section.copy(note = cleaned, isNotePinned = pinned)
        is TrainingSection.BoulderingSection -> section.copy(note = cleaned, isNotePinned = pinned)
        is TrainingSection.HangboardSection -> section.copy(note = cleaned, isNotePinned = pinned)
    }
}

internal fun TrainingSession.clearSectionNote(
    sectionId: String
): TrainingSession = updateSection(sectionId) { section ->
    when (section) {
        is TrainingSection.ExerciseSection -> section.copy(note = null, isNotePinned = false)
        is TrainingSection.BoulderingSection -> section.copy(note = null, isNotePinned = false)
        is TrainingSection.HangboardSection -> section.copy(note = null, isNotePinned = false)
    }
}

internal fun TrainingSession.setSectionNotePinned(
    sectionId: String,
    pinned: Boolean
): TrainingSession = updateSection(sectionId) { section ->
    when (section) {
        is TrainingSection.ExerciseSection -> section.copy(isNotePinned = pinned)
        is TrainingSection.BoulderingSection -> section.copy(isNotePinned = pinned)
        is TrainingSection.HangboardSection -> section.copy(isNotePinned = pinned)
    }
}

internal fun TrainingSession.addSection(
    section: TrainingSection
): TrainingSession = copy(sections = sections + section)

internal fun TrainingSession.deleteSection(
    sectionId: String
): TrainingSession = copy(sections = sections.filterNot { it.id == sectionId })

package com.boulderingapp.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.ui.screens.training.mutations.addExercise
import com.boulderingapp.ui.screens.training.mutations.addExerciseSeries
import com.boulderingapp.ui.screens.training.mutations.addRoute
import com.boulderingapp.ui.screens.training.mutations.addRouteMedia
import com.boulderingapp.ui.screens.training.mutations.addSection
import com.boulderingapp.ui.screens.training.mutations.clearSectionNote
import com.boulderingapp.ui.screens.training.mutations.deleteExercise
import com.boulderingapp.ui.screens.training.mutations.deleteExerciseSeries
import com.boulderingapp.ui.screens.training.mutations.deleteRoute
import com.boulderingapp.ui.screens.training.mutations.deleteSection
import com.boulderingapp.ui.screens.training.mutations.findExercise
import com.boulderingapp.ui.screens.training.mutations.findRoute
import com.boulderingapp.ui.screens.training.mutations.refreshRouteCommitTimeIfNewest
import com.boulderingapp.ui.screens.training.mutations.removeRouteMedia
import com.boulderingapp.ui.screens.training.mutations.setSectionNotePinned
import com.boulderingapp.ui.screens.training.mutations.updateExercise
import com.boulderingapp.ui.screens.training.mutations.updateExerciseSeries
import com.boulderingapp.ui.screens.training.mutations.updateRoute
import com.boulderingapp.ui.screens.training.mutations.updateSectionNote
import com.boulderingapp.ui.screens.training.mutations.updateSectionTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrentTrainingViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrentTrainingUiState())
    val uiState: StateFlow<CurrentTrainingUiState> = _uiState.asStateFlow()

    // Zapamiętuje ostatnio wybrany tryb ćwiczenia (Reps / Time) przy dodawaniu kolejnych ćwiczeń
    private var lastChosenMetricType: ExerciseMetricType? = null

    init {
        observeActiveSession()
        startTimer()
    }

    private fun observeActiveSession() {
        viewModelScope.launch {
            trainingRepository.getActiveSession().collect { session ->
                _uiState.update { state ->
                    state.copy(
                        session = session,
                        isLoading = false,
                        elapsedSeconds = session?.let(::calculateElapsedSeconds) ?: 0L
                    )
                }
            }
        }
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val currentSession = _uiState.value.session
                if (currentSession != null && !currentSession.isFinished) {
                    _uiState.update {
                        it.copy(elapsedSeconds = calculateElapsedSeconds(currentSession))
                    }
                }
            }
        }
    }

    private fun calculateElapsedSeconds(session: TrainingSession): Long =
        ((System.currentTimeMillis() - session.startedAtMillis) / 1000L).coerceAtLeast(0L)

    private fun updateSession(transform: (TrainingSession) -> TrainingSession) {
        val current = _uiState.value.session ?: return
        val updated = transform(current)
        viewModelScope.launch {
            trainingRepository.updateActiveSession(updated)
        }
    }

    private fun updateRouteWithTimestamp(
        sectionId: String,
        routeId: String,
        transform: (BoulderRoute) -> BoulderRoute
    ) {
        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { it.updateRoute(sectionId, routeId, nowElapsed, transform) }
    }


    // --- Akcje dla tras boulderowych ---
    fun onToggleRouteExpanded(routeId: String) {
        val previousExpandedId = _uiState.value.expandedRouteId
        val isClosingCurrent = previousExpandedId == routeId
        val nowElapsed = _uiState.value.elapsedSeconds

        _uiState.update { state ->
            state.copy(expandedRouteId = if (isClosingCurrent) null else routeId)
        }

        // Czas commitu aktualizujemy wyłącznie dla najnowszej trasy w treningu
        updateSession { session ->
            if (isClosingCurrent) {
                session.refreshRouteCommitTimeIfNewest(routeId, nowElapsed)
            } else {
                val afterPrevious = previousExpandedId?.let {
                    session.refreshRouteCommitTimeIfNewest(it, nowElapsed)
                } ?: session
                afterPrevious.refreshRouteCommitTimeIfNewest(routeId, nowElapsed)
            }
        }
    }

    fun onOpenGradePicker(sectionId: String, routeId: String) {
        val route = _uiState.value.session?.findRoute(sectionId, routeId) ?: return
        _uiState.update {
            it.copy(
                gradePickerTarget = GradePickerTarget(
                    sectionId = sectionId,
                    routeId = routeId,
                    currentGrade = route.grade,
                    sendType = route.sendType
                )
            )
        }
    }

    fun onDismissGradePicker() {
        _uiState.update { it.copy(gradePickerTarget = null) }
    }

    fun onConfirmGrade(grade: ClimbGrade) {
        val target = _uiState.value.gradePickerTarget ?: return
        onChangeGrade(target.sectionId, target.routeId, grade)
        _uiState.update { it.copy(gradePickerTarget = null) }
    }

    fun onChangeGrade(sectionId: String, routeId: String, grade: ClimbGrade) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(grade = grade) }
    }

    fun onChangeSendType(sectionId: String, routeId: String, sendType: SendType) {
        updateRouteWithTimestamp(sectionId, routeId) { route ->
            route.copy(
                sendType = sendType,
                attempts = if (sendType == SendType.FLASH) 1 else route.attempts
            )
        }
    }

    fun onChangeAttempts(sectionId: String, routeId: String, delta: Int) {
        updateRouteWithTimestamp(sectionId, routeId) { route ->
            if (route.sendType == SendType.FLASH) {
                route.copy(attempts = 1)
            } else {
                route.copy(attempts = (route.attempts + delta).coerceIn(1, 99))
            }
        }
    }

    fun onRemoveTag(sectionId: String, routeId: String, tag: String) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(tags = it.tags - tag) }
    }

    fun onAddTag(sectionId: String, routeId: String, tag: String) {
        val cleaned = tag.trim()
        if (cleaned.isEmpty()) return
        updateRouteWithTimestamp(sectionId, routeId) { route ->
            if (route.tags.any { it.equals(cleaned, ignoreCase = true) }) route
            else route.copy(tags = route.tags + cleaned)
        }
    }

    fun onRouteNoteChange(sectionId: String, routeId: String, note: String) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(note = note.ifEmpty { null }) }
    }

    fun onClearRouteNote(sectionId: String, routeId: String) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(note = null) }
    }

    fun onAddMedia(sectionId: String, routeId: String, media: TrainingMedia) {
        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { it.addRouteMedia(sectionId, routeId, media, nowElapsed) }
    }

    fun onRemoveMedia(sectionId: String, routeId: String, mediaId: String) {
        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { it.removeRouteMedia(sectionId, routeId, mediaId, nowElapsed) }
    }

    fun onDeleteRoute(sectionId: String, routeId: String) {
        updateSession { it.deleteRoute(sectionId, routeId) }
        _uiState.update { state ->
            if (state.expandedRouteId == routeId) state.copy(expandedRouteId = null) else state
        }
    }

    fun onAddRoute(sectionId: String) {
        val lastGrade = _uiState.value.session
            ?.sections
            ?.filterIsInstance<TrainingSection.BoulderingSection>()
            ?.firstOrNull { it.id == sectionId }
            ?.routes
            ?.lastOrNull()
            ?.grade
            ?: ClimbGrade.G5C

        val newRoute = BoulderRoute(
            grade = lastGrade,
            sendType = SendType.TOP,
            attempts = 1,
            loggedAtSeconds = _uiState.value.elapsedSeconds
        )
        updateSession { it.addRoute(sectionId, newRoute) }
        _uiState.update { it.copy(expandedRouteId = newRoute.id) }
    }


    // --- Akcje dla ćwiczeń i serii ---
    fun onToggleExerciseEditing(exerciseId: String) {
        _uiState.update { state ->
            state.copy(editingExerciseId = if (state.editingExerciseId == exerciseId) null else exerciseId)
        }
    }

    fun onAddExercise(sectionId: String) {
        val targetSection = _uiState.value.session
            ?.sections
            ?.filterIsInstance<TrainingSection.ExerciseSection>()
            ?.firstOrNull { it.id == sectionId }
            ?: return

        val inheritedMetricType = lastChosenMetricType
            ?: targetSection.exercises.lastOrNull()?.metricType
            ?: ExerciseMetricType.REPS

        val newExercise = Exercise(
            name = "Exercise nr. ${targetSection.exercises.size + 1}",
            metricType = inheritedMetricType
        )
        updateSession { it.addExercise(sectionId, newExercise) }
        _uiState.update { it.copy(editingExerciseId = newExercise.id) }
    }

    fun onExerciseNameChange(sectionId: String, exerciseId: String, name: String) {
        updateSession { it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(name = name) } }
    }

    fun onExerciseMetricTypeChange(
        sectionId: String,
        exerciseId: String,
        metricType: ExerciseMetricType
    ) {
        lastChosenMetricType = metricType
        updateSession {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(metricType = metricType) }
        }
    }

    fun onExerciseNoteChange(sectionId: String, exerciseId: String, note: String) {
        updateSession {
            it.updateExercise(sectionId, exerciseId) { ex ->
                val cleaned = note.ifEmpty { null }
                ex.copy(
                    note = cleaned,
                    isNotePinned = if (cleaned.isNullOrBlank()) false else ex.isNotePinned
                )
            }
        }
    }

    fun onClearExerciseNote(sectionId: String, exerciseId: String) {
        updateSession {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(note = null, isNotePinned = false) }
        }
    }

    fun onRequestPinExerciseNote(sectionId: String, exerciseId: String) {
        val exercise = _uiState.value.session?.findExercise(sectionId, exerciseId) ?: return
        if (exercise.note.isNullOrBlank()) return

        _uiState.update {
            it.copy(
                pinNoteTarget = PinNoteTarget.ExerciseNote(
                    sectionId = sectionId,
                    exerciseId = exerciseId,
                    exerciseName = exercise.name.ifBlank { "this exercise" },
                    isCurrentlyPinned = exercise.isNotePinned
                )
            )
        }
    }

    fun onDeleteExercise(sectionId: String, exerciseId: String) {
        updateSession { it.deleteExercise(sectionId, exerciseId) }
        _uiState.update { state ->
            if (state.editingExerciseId == exerciseId) state.copy(editingExerciseId = null) else state
        }
    }

    fun onAddSeries(sectionId: String, exerciseId: String) {
        updateSession { it.addExerciseSeries(sectionId, exerciseId) }
    }

    fun onDeleteSeries(sectionId: String, exerciseId: String, seriesId: String) {
        updateSession { it.deleteExerciseSeries(sectionId, exerciseId, seriesId) }
    }

    fun onSeriesChange(sectionId: String, exerciseId: String, updatedSeries: ExerciseSeries) {
        updateSession { it.updateExerciseSeries(sectionId, exerciseId, updatedSeries) }
    }


    // --- Akcje edycji sekcji oraz wspólne dialogi potwierdzenia ---
    fun onToggleSectionEditing(sectionId: String) {
        _uiState.update { state ->
            state.copy(editingSectionId = if (state.editingSectionId == sectionId) null else sectionId)
        }
    }

    fun onSectionTitleChange(sectionId: String, title: String) {
        updateSession { it.updateSectionTitle(sectionId, title) }
    }

    fun onSectionNoteChange(sectionId: String, note: String) {
        updateSession { it.updateSectionNote(sectionId, note) }
    }

    fun onClearSectionNote(sectionId: String) {
        updateSession { it.clearSectionNote(sectionId) }
    }

    fun onRequestPinSectionNote(sectionId: String) {
        val section = _uiState.value.session?.sections?.firstOrNull { it.id == sectionId } ?: return
        if (section.note.isNullOrBlank()) return

        _uiState.update {
            it.copy(
                pinNoteTarget = PinNoteTarget.SectionNote(
                    sectionId = sectionId,
                    sectionTitle = section.title.ifBlank { "this section" },
                    isCurrentlyPinned = section.isNotePinned
                )
            )
        }
    }

    fun onDismissPinNoteDialog() {
        _uiState.update { it.copy(pinNoteTarget = null) }
    }

    fun onConfirmPinNote() {
        val target = _uiState.value.pinNoteTarget ?: return
        val newPinnedState = !target.isCurrentlyPinned

        when (target) {
            is PinNoteTarget.ExerciseNote -> {
                updateSession {
                    it.updateExercise(target.sectionId, target.exerciseId) { ex ->
                        ex.copy(isNotePinned = newPinnedState)
                    }
                }
            }

            is PinNoteTarget.SectionNote -> {
                updateSession { it.setSectionNotePinned(target.sectionId, newPinnedState) }
            }
        }
        _uiState.update { it.copy(pinNoteTarget = null) }
    }

    fun onRequestDeleteSection(sectionId: String) {
        val section = _uiState.value.session?.sections?.firstOrNull { it.id == sectionId } ?: return
        _uiState.update {
            it.copy(
                deleteSectionTarget = DeleteSectionTarget(
                    sectionId = sectionId,
                    sectionTitle = section.title.ifBlank { "this section" }
                )
            )
        }
    }

    fun onDismissDeleteSection() {
        _uiState.update { it.copy(deleteSectionTarget = null) }
    }

    fun onConfirmDeleteSection() {
        val target = _uiState.value.deleteSectionTarget ?: return
        updateSession { it.deleteSection(target.sectionId) }
        _uiState.update { state ->
            state.copy(
                deleteSectionTarget = null,
                editingSectionId = if (state.editingSectionId == target.sectionId) null else state.editingSectionId
            )
        }
    }


    // --- Akcje na poziomie całego treningu ---
    fun onAddSection(isBouldering: Boolean = false) {
        val newSection: TrainingSection = if (isBouldering) {
            TrainingSection.BoulderingSection(title = "BOULDERING SECTION")
        } else {
            TrainingSection.ExerciseSection(
                title = "NEW SECTION",
                exercises = listOf(Exercise(name = "Exercise nr. 1"))
            )
        }
        updateSession { it.addSection(newSection) }
    }

    fun onFinishTraining() {
        viewModelScope.launch {
            trainingRepository.finishActiveSession(_uiState.value.elapsedSeconds)
            _uiState.update { it.copy(isTrainingClosed = true) }
        }
    }

    fun onDiscardTraining() {
        viewModelScope.launch {
            trainingRepository.discardActiveSession()
            _uiState.update { it.copy(isTrainingClosed = true) }
        }
    }
}

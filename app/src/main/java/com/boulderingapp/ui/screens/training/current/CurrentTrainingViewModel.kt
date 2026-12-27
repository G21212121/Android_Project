package com.boulderingapp.ui.screens.training.current

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.domain.repository.ProfileRepository
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.screens.training.shared.dialogs.SectionPreset
import com.boulderingapp.ui.screens.training.shared.mutations.addExercise
import com.boulderingapp.ui.screens.training.shared.mutations.addExerciseSeries
import com.boulderingapp.ui.screens.training.shared.mutations.addHangboardExercise
import com.boulderingapp.ui.screens.training.shared.mutations.addHangboardSeries
import com.boulderingapp.ui.screens.training.shared.mutations.addRoute
import com.boulderingapp.ui.screens.training.shared.mutations.addRouteMedia
import com.boulderingapp.ui.screens.training.shared.mutations.addRouteMediaList
import com.boulderingapp.ui.screens.training.shared.mutations.addSection
import com.boulderingapp.ui.screens.training.shared.mutations.clearSectionNote
import com.boulderingapp.ui.screens.training.shared.mutations.deleteExercise
import com.boulderingapp.ui.screens.training.shared.mutations.deleteExerciseSeries
import com.boulderingapp.ui.screens.training.shared.mutations.deleteHangboardExercise
import com.boulderingapp.ui.screens.training.shared.mutations.deleteHangboardSeries
import com.boulderingapp.ui.screens.training.shared.mutations.deleteRoute
import com.boulderingapp.ui.screens.training.shared.mutations.deleteSection
import com.boulderingapp.ui.screens.training.shared.mutations.findExercise
import com.boulderingapp.ui.screens.training.shared.mutations.findHangboardExercise
import com.boulderingapp.ui.screens.training.shared.mutations.findRoute
import com.boulderingapp.ui.screens.training.shared.mutations.refreshRouteCommitTimeIfNewest
import com.boulderingapp.ui.screens.training.shared.mutations.removeRouteMedia
import com.boulderingapp.ui.screens.training.shared.mutations.setSectionNotePinned
import com.boulderingapp.ui.screens.training.shared.mutations.updateExercise
import com.boulderingapp.ui.screens.training.shared.mutations.updateExerciseSeries
import com.boulderingapp.ui.screens.training.shared.mutations.updateHangboardExercise
import com.boulderingapp.ui.screens.training.shared.mutations.updateHangboardSeries
import com.boulderingapp.ui.screens.training.shared.mutations.updateRoute
import com.boulderingapp.ui.screens.training.shared.mutations.updateSectionNote
import com.boulderingapp.ui.screens.training.shared.mutations.updateSectionTitle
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
    savedStateHandle: SavedStateHandle,
    private val trainingRepository: TrainingRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val editingHistorySessionId: String? =
        savedStateHandle[Screen.EditHistoryTraining.ARG_SESSION_ID]
    private val isHistoryEditMode: Boolean = !editingHistorySessionId.isNullOrBlank()

    private val _uiState = MutableStateFlow(
        CurrentTrainingUiState(isHistoryEditMode = isHistoryEditMode)
    )
    val uiState: StateFlow<CurrentTrainingUiState> = _uiState.asStateFlow()

    // Zapamiętuje ostatnio wybrany tryb ćwiczenia (Reps / Time) przy dodawaniu kolejnych ćwiczeń
    private var lastChosenMetricType: ExerciseMetricType? = null

    // Aktualne BW z profilu (używane tylko dla aktywnego treningu — nie zmienia zakończonych treningów)
    private var currentProfileBodyWeightKg: Float? = null

    // Pauza timera na czas wyświetlania podsumowania FINISH
    private var accumulatedPausedMillis: Long = 0L
    private var pausedAtMillis: Long? = null

    init {
        observeProfileBodyWeight()
        if (isHistoryEditMode) {
            loadHistorySessionForEditing(editingHistorySessionId!!)
        } else {
            observeActiveSession()
            startTimer()
        }
    }

    private fun observeProfileBodyWeight() {
        viewModelScope.launch {
            profileRepository.getUserProfile().collect { profile ->
                currentProfileBodyWeightKg = profile.bodyWeightKg
            }
        }
    }

    private fun loadHistorySessionForEditing(sessionId: String) {
        viewModelScope.launch {
            val session = trainingRepository.getSessionById(sessionId)
            _uiState.update { state ->
                state.copy(
                    session = session,
                    elapsedSeconds = session?.durationSeconds ?: 0L,
                    isHistoryEditMode = true,
                    isLoading = false
                )
            }
        }
    }

    private fun observeActiveSession() {
        viewModelScope.launch {
            trainingRepository.getActiveSession().collect { session ->
                _uiState.update { state ->
                    val isNewSession = session != null && !session.isFinished && session.id != state.session?.id
                    if (isNewSession) {
                        pausedAtMillis = null
                        accumulatedPausedMillis = 0L
                    }
                    val isPaused = !isNewSession && (state.finishSummary != null || state.isDiscardConfirmOpen)
                    state.copy(
                        session = session,
                        isLoading = false,
                        isTrainingClosed = if (isNewSession) false else state.isTrainingClosed,
                        finishSummary = if (isNewSession) null else state.finishSummary,
                        isDiscardConfirmOpen = if (isNewSession) false else state.isDiscardConfirmOpen,
                        elapsedSeconds = when {
                            session == null -> 0L
                            isPaused -> state.elapsedSeconds
                            else -> calculateElapsedSeconds(session)
                        }
                    )
                }
            }
        }
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                val currentSession = state.session
                val isPaused = state.finishSummary != null || state.isDiscardConfirmOpen
                if (currentSession != null && !currentSession.isFinished && !isPaused) {
                    _uiState.update {
                        it.copy(elapsedSeconds = calculateElapsedSeconds(currentSession))
                    }
                }
            }
        }
    }

    private fun calculateElapsedSeconds(session: TrainingSession): Long {
        val effectiveNow = pausedAtMillis ?: System.currentTimeMillis()
        val activeMillis = effectiveNow - session.startedAtMillis - accumulatedPausedMillis
        return (activeMillis / 1000L).coerceAtLeast(0L)
    }

    private fun updateSession(transform: (TrainingSession) -> TrainingSession) {
        val current = _uiState.value.session ?: return
        val updated = transform(current)
        if (isHistoryEditMode) {
            _uiState.update { it.copy(session = updated) }
        } else {
            viewModelScope.launch {
                trainingRepository.updateActiveSession(updated)
            }
        }
    }

    private fun updateRouteWithTimestamp(
        sectionId: String,
        routeId: String,
        transform: (BoulderRoute) -> BoulderRoute
    ) {
        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { session ->
            val targetTimestamp = if (isHistoryEditMode) {
                session.findRoute(sectionId, routeId)?.loggedAtSeconds ?: nowElapsed
            } else {
                nowElapsed
            }
            session.updateRoute(sectionId, routeId, targetTimestamp, transform)
        }
    }


    // --- Akcje dla tras boulderowych ---
    fun onToggleRouteExpanded(routeId: String) {
        val previousExpandedId = _uiState.value.expandedRouteId
        val isClosingCurrent = previousExpandedId == routeId
        val nowElapsed = _uiState.value.elapsedSeconds

        _uiState.update { state ->
            state.copy(expandedRouteId = if (isClosingCurrent) null else routeId)
        }

        // W edycji historycznego treningu nie zmieniamy historycznych czasów commitu
        if (isHistoryEditMode) return

        // Czas commitu aktualizujemy wyłącznie dla najnowszej trasy w aktywnym treningu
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

    fun onOpenTagPicker(sectionId: String, routeId: String) {
        val route = _uiState.value.session?.findRoute(sectionId, routeId) ?: return
        _uiState.update {
            it.copy(
                tagPickerTarget = TagPickerTarget(
                    sectionId = sectionId,
                    routeId = routeId,
                    currentTags = route.tags
                )
            )
        }
    }

    fun onDismissTagPicker() {
        _uiState.update { it.copy(tagPickerTarget = null) }
    }

    fun onConfirmTags(tags: List<BoulderTag>) {
        val target = _uiState.value.tagPickerTarget ?: return
        updateRouteWithTimestamp(target.sectionId, target.routeId) { it.copy(tags = tags) }
        _uiState.update { it.copy(tagPickerTarget = null) }
    }

    fun onRemoveTag(sectionId: String, routeId: String, tag: BoulderTag) {
        updateRouteWithTimestamp(sectionId, routeId) { route ->
            route.copy(tags = route.tags.filterNot { it.matches(tag) })
        }
    }

    fun onAddTag(sectionId: String, routeId: String, tag: BoulderTag) {
        updateRouteWithTimestamp(sectionId, routeId) { route ->
            if (route.tags.any { it.matches(tag) }) route
            else route.copy(tags = route.tags + tag)
        }
    }

    fun onRouteNoteChange(sectionId: String, routeId: String, note: String) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(note = note.ifEmpty { null }) }
    }

    fun onClearRouteNote(sectionId: String, routeId: String) {
        updateRouteWithTimestamp(sectionId, routeId) { it.copy(note = null) }
    }

    fun onOpenAddMediaDialog(sectionId: String, routeId: String) {
        val route = _uiState.value.session?.findRoute(sectionId, routeId) ?: return
        _uiState.update {
            it.copy(
                addMediaTarget = AddMediaTarget(
                    sectionId = sectionId,
                    routeId = routeId,
                    photoCount = route.media.count { media -> media.type == MediaType.IMAGE },
                    videoCount = route.media.count { media -> media.type == MediaType.VIDEO }
                )
            )
        }
    }

    fun onDismissAddMediaDialog() {
        _uiState.update { it.copy(addMediaTarget = null) }
    }

    fun onOpenMediaViewer(items: List<TrainingMedia>) {
        if (items.isEmpty()) return
        _uiState.update { it.copy(mediaViewerTarget = MediaViewerTarget(items = items)) }
    }

    fun onDismissMediaViewer() {
        _uiState.update { it.copy(mediaViewerTarget = null) }
    }

    fun onConfirmAddMedia(mediaItems: List<TrainingMedia>) {
        val target = _uiState.value.addMediaTarget ?: return
        if (mediaItems.isNotEmpty()) {
            val nowElapsed = _uiState.value.elapsedSeconds
            updateSession {
                it.addRouteMediaList(target.sectionId, target.routeId, mediaItems, nowElapsed)
            }
        }
        _uiState.update { it.copy(addMediaTarget = null) }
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

    fun onExerciseUsesBodyWeightChange(
        sectionId: String,
        exerciseId: String,
        usesBodyWeight: Boolean
    ) {
        updateSession {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(usesBodyWeight = usesBodyWeight) }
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


    // --- Akcje dla sekcji HANGBOARD ---
    fun onToggleHangboardEditing(exerciseId: String) {
        _uiState.update { state ->
            state.copy(editingHangboardId = if (state.editingHangboardId == exerciseId) null else exerciseId)
        }
    }

    fun onAddHangboardExercise(sectionId: String) {
        val targetSection = _uiState.value.session
            ?.sections
            ?.filterIsInstance<TrainingSection.HangboardSection>()
            ?.firstOrNull { it.id == sectionId }
            ?: return

        val lastHang = targetSection.exercises.lastOrNull()
        val newHang = HangboardExercise(
            name = "Hang nr. ${targetSection.exercises.size + 1}",
            hand = lastHang?.hand ?: HangboardHand.BOTH,
            gripType = lastHang?.gripType ?: HangboardGripType.OPEN_HAND,
            fingers = lastHang?.fingers ?: HangboardFinger.DEFAULT_FOUR,
            edgeWidthMm = lastHang?.edgeWidthMm ?: 20,
            slopeAngleDeg = lastHang?.slopeAngleDeg ?: 0,
            metricType = lastHang?.metricType ?: ExerciseMetricType.TIME
        )
        updateSession { it.addHangboardExercise(sectionId, newHang) }
        _uiState.update { it.copy(editingHangboardId = newHang.id) }
    }

    fun onHangboardNameChange(sectionId: String, exerciseId: String, name: String) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(name = name) } }
    }

    fun onHangboardHandChange(
        sectionId: String,
        exerciseId: String,
        hand: HangboardHand
    ) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(hand = hand) } }
    }

    fun onHangboardGripTypeChange(
        sectionId: String,
        exerciseId: String,
        gripType: HangboardGripType
    ) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(gripType = gripType) } }
    }

    fun onHangboardToggleFinger(
        sectionId: String,
        exerciseId: String,
        finger: HangboardFinger
    ) {
        updateSession {
            it.updateHangboardExercise(sectionId, exerciseId) { hb ->
                val updatedFingers = if (finger in hb.fingers) {
                    if (hb.fingers.size > 1) hb.fingers - finger else hb.fingers
                } else {
                    hb.fingers + finger
                }
                hb.copy(fingers = updatedFingers)
            }
        }
    }

    fun onHangboardEdgeWidthChange(sectionId: String, exerciseId: String, widthMm: Int?) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(edgeWidthMm = widthMm) } }
    }

    fun onHangboardSlopeAngleChange(sectionId: String, exerciseId: String, angleDeg: Int) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(slopeAngleDeg = angleDeg) } }
    }

    fun onHangboardMetricTypeChange(
        sectionId: String,
        exerciseId: String,
        metricType: ExerciseMetricType
    ) {
        updateSession { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(metricType = metricType) } }
    }

    fun onHangboardNoteChange(sectionId: String, exerciseId: String, note: String) {
        updateSession {
            it.updateHangboardExercise(sectionId, exerciseId) { hb ->
                val cleaned = note.ifEmpty { null }
                hb.copy(
                    note = cleaned,
                    isNotePinned = if (cleaned.isNullOrBlank()) false else hb.isNotePinned
                )
            }
        }
    }

    fun onClearHangboardNote(sectionId: String, exerciseId: String) {
        updateSession {
            it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(note = null, isNotePinned = false) }
        }
    }

    fun onRequestPinHangboardNote(sectionId: String, exerciseId: String) {
        val hang = _uiState.value.session?.findHangboardExercise(sectionId, exerciseId) ?: return
        if (hang.note.isNullOrBlank()) return

        _uiState.update {
            it.copy(
                pinNoteTarget = PinNoteTarget.HangboardNote(
                    sectionId = sectionId,
                    exerciseId = exerciseId,
                    exerciseName = hang.name.ifBlank { "this hang" },
                    isCurrentlyPinned = hang.isNotePinned
                )
            )
        }
    }

    fun onDeleteHangboardExercise(sectionId: String, exerciseId: String) {
        updateSession { it.deleteHangboardExercise(sectionId, exerciseId) }
        _uiState.update { state ->
            if (state.editingHangboardId == exerciseId) state.copy(editingHangboardId = null) else state
        }
    }

    fun onAddHangboardSeries(sectionId: String, exerciseId: String) {
        updateSession { it.addHangboardSeries(sectionId, exerciseId) }
    }

    fun onDeleteHangboardSeries(sectionId: String, exerciseId: String, seriesId: String) {
        updateSession { it.deleteHangboardSeries(sectionId, exerciseId, seriesId) }
    }

    fun onHangboardSeriesChange(
        sectionId: String,
        exerciseId: String,
        updatedSeries: ExerciseSeries
    ) {
        updateSession { it.updateHangboardSeries(sectionId, exerciseId, updatedSeries) }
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

            is PinNoteTarget.HangboardNote -> {
                updateSession {
                    it.updateHangboardExercise(target.sectionId, target.exerciseId) { hb ->
                        hb.copy(isNotePinned = newPinnedState)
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
    fun onOpenAddSectionDialog() {
        _uiState.update { it.copy(isAddSectionDialogOpen = true) }
    }

    fun onDismissAddSectionDialog() {
        _uiState.update { it.copy(isAddSectionDialogOpen = false) }
    }

    fun onAddSectionPreset(preset: SectionPreset) {
        val newSection: TrainingSection = when (preset) {
            SectionPreset.BOULDERING -> TrainingSection.BoulderingSection(
                title = "BOULDERING"
            )

            SectionPreset.WEIGHTLIFTING -> TrainingSection.ExerciseSection(
                title = "WEIGHTLIFTING",
                exercises = listOf(
                    Exercise(
                        name = "Exercise nr. 1",
                        metricType = ExerciseMetricType.REPS
                    )
                )
            )

            SectionPreset.HANGBOARD -> TrainingSection.HangboardSection(
                title = "HANGBOARD",
                exercises = listOf(HangboardExercise(name = "Hang nr. 1"))
            )

            SectionPreset.STRETCHING -> TrainingSection.ExerciseSection(
                title = "STRETCHING",
                exercises = listOf(
                    Exercise(
                        name = "Stretch nr. 1",
                        metricType = ExerciseMetricType.TIME
                    )
                )
            )

            SectionPreset.WARM_UP -> TrainingSection.ExerciseSection(
                title = "WARM UP",
                exercises = listOf(
                    Exercise(
                        name = "Warm up nr. 1",
                        metricType = ExerciseMetricType.REPS
                    )
                )
            )
        }
        updateSession { it.addSection(newSection) }
        _uiState.update { state ->
            state.copy(
                isAddSectionDialogOpen = false,
                editingHangboardId = if (newSection is TrainingSection.HangboardSection) {
                    newSection.exercises.firstOrNull()?.id
                } else {
                    state.editingHangboardId
                }
            )
        }
    }

    // --- Zapis edycji historycznego treningu ---
    fun onSaveHistoryChanges() {
        val editedSession = _uiState.value.session ?: return
        viewModelScope.launch {
            trainingRepository.updateFinishedSession(editedSession)
            _uiState.update { it.copy(isTrainingClosed = true) }
        }
    }

    // --- Zakończenie treningu (FINISH dialog, zapis planu i porzucenie sesji) ---
    fun onOpenFinishDialog() {
        val session = _uiState.value.session ?: return
        if (pausedAtMillis == null) {
            pausedAtMillis = System.currentTimeMillis()
        }
        val frozenSeconds = calculateElapsedSeconds(session)
        _uiState.update {
            it.copy(
                elapsedSeconds = frozenSeconds,
                finishSummary = session.toSummary(
                    durationSeconds = frozenSeconds,
                    bodyWeightOverrideKg = currentProfileBodyWeightKg
                ),
                isDiscardConfirmOpen = false
            )
        }
    }

    fun onContinueTraining() {
        pausedAtMillis?.let { startedPause ->
            accumulatedPausedMillis += (System.currentTimeMillis() - startedPause).coerceAtLeast(0L)
        }
        pausedAtMillis = null
        _uiState.update {
            it.copy(
                finishSummary = null,
                isDiscardConfirmOpen = false
            )
        }
    }

    fun onRequestDiscardTraining() {
        _uiState.update { it.copy(isDiscardConfirmOpen = true) }
    }

    fun onDismissDiscardTraining() {
        _uiState.update { it.copy(isDiscardConfirmOpen = false) }
    }

    fun onConfirmDiscardTraining() {
        viewModelScope.launch {
            trainingRepository.discardActiveSession()
            pausedAtMillis = null
            accumulatedPausedMillis = 0L
            _uiState.update {
                it.copy(
                    finishSummary = null,
                    isDiscardConfirmOpen = false,
                    isTrainingClosed = true
                )
            }
        }
    }

    fun onSaveTrainingWithoutChangingPlan(onFinished: () -> Unit = {}) {
        val duration = _uiState.value.finishSummary?.durationSeconds ?: _uiState.value.elapsedSeconds
        val bodyWeightSnapshot = currentProfileBodyWeightKg
        viewModelScope.launch {
            trainingRepository.finishActiveSession(duration, bodyWeightSnapshot)
            pausedAtMillis = null
            accumulatedPausedMillis = 0L
            _uiState.update {
                it.copy(
                    finishSummary = null,
                    isDiscardConfirmOpen = false,
                    isTrainingClosed = true
                )
            }
            onFinished()
        }
    }

    fun onSaveTrainingAndUpdatePlan(onFinished: () -> Unit = {}) {
        val state = _uiState.value
        val session = state.session ?: return
        val sourcePlanId = session.planId
        val duration = state.finishSummary?.durationSeconds ?: state.elapsedSeconds
        val bodyWeightSnapshot = currentProfileBodyWeightKg

        viewModelScope.launch {
            if (!sourcePlanId.isNullOrBlank()) {
                val existingPlan = trainingRepository.getPlanById(sourcePlanId)
                val updatedPlan = TrainingPlan.fromSession(
                    session = session,
                    id = sourcePlanId,
                    name = session.title,
                    scheduledDays = existingPlan?.scheduledDays.orEmpty()
                )
                trainingRepository.savePlan(updatedPlan)
            }
            trainingRepository.finishActiveSession(duration, bodyWeightSnapshot)
            pausedAtMillis = null
            accumulatedPausedMillis = 0L
            _uiState.update {
                it.copy(
                    finishSummary = null,
                    isDiscardConfirmOpen = false,
                    isTrainingClosed = true
                )
            }
            onFinished()
        }
    }

    fun onSaveTrainingAndCreateNewPlan(
        planName: String,
        onFinished: () -> Unit = {}
    ) {
        val state = _uiState.value
        val session = state.session ?: return
        val cleanedName = planName.trim().ifBlank { session.title }
        val duration = state.finishSummary?.durationSeconds ?: state.elapsedSeconds
        val bodyWeightSnapshot = currentProfileBodyWeightKg

        viewModelScope.launch {
            val newPlan = TrainingPlan.fromSession(
                session = session,
                name = cleanedName
            )
            trainingRepository.savePlan(newPlan)
            trainingRepository.finishActiveSession(duration, bodyWeightSnapshot)
            pausedAtMillis = null
            accumulatedPausedMillis = 0L
            _uiState.update {
                it.copy(
                    finishSummary = null,
                    isDiscardConfirmOpen = false,
                    isTrainingClosed = true
                )
            }
            onFinished()
        }
    }
}

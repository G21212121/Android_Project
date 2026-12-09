package com.boulderingapp.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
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


    // --- Helpery do niemutowalnych aktualizacji sesji ---
    private fun updateSession(transform: (TrainingSession) -> TrainingSession) {
        val current = _uiState.value.session ?: return
        val updated = transform(current)
        viewModelScope.launch {
            trainingRepository.updateActiveSession(updated)
        }
    }

    private fun findNewestRouteId(session: TrainingSession): String? =
        session.sections
            .filterIsInstance<TrainingSection.BoulderingSection>()
            .lastOrNull { it.routes.isNotEmpty() }
            ?.routes
            ?.lastOrNull()
            ?.id

    private fun refreshRouteCommitTimeIfNewest(routeId: String) {
        val currentSession = _uiState.value.session ?: return
        if (findNewestRouteId(currentSession) != routeId) return

        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { session ->
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.BoulderingSection) {
                        section.copy(
                            routes = section.routes.map { route ->
                                if (route.id == routeId) {
                                    route.copy(loggedAtSeconds = nowElapsed)
                                } else {
                                    route
                                }
                            }
                        )
                    } else {
                        section
                    }
                }
            )
        }
    }

    private fun updateRoute(
        sectionId: String,
        routeId: String,
        transform: (BoulderRoute) -> BoulderRoute
    ) {
        val nowElapsed = _uiState.value.elapsedSeconds
        updateSession { session ->
            val newestRouteId = findNewestRouteId(session)
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
                        section.copy(
                            routes = section.routes.map { route ->
                                if (route.id == routeId) {
                                    val updated = transform(route)
                                    if (routeId == newestRouteId) {
                                        updated.copy(loggedAtSeconds = nowElapsed)
                                    } else {
                                        updated
                                    }
                                } else {
                                    route
                                }
                            }
                        )
                    } else {
                        section
                    }
                }
            )
        }
    }

    private fun updateExercise(
        sectionId: String,
        exerciseId: String,
        transform: (Exercise) -> Exercise
    ) {
        updateSession { session ->
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.ExerciseSection && section.id == sectionId) {
                        section.copy(
                            exercises = section.exercises.map { exercise ->
                                if (exercise.id == exerciseId) transform(exercise) else exercise
                            }
                        )
                    } else {
                        section
                    }
                }
            )
        }
    }


    // --- Akcje dla kart boulderów ---
    fun onToggleRouteExpanded(routeId: String) {
        val previousExpandedId = _uiState.value.expandedRouteId
        val isClosingCurrent = previousExpandedId == routeId

        _uiState.update { state ->
            state.copy(
                expandedRouteId = if (isClosingCurrent) null else routeId
            )
        }

        // Czas commitu aktualizujemy wyłącznie dla najnowszej trasy (wcześniejsze zachowują swój czas)
        if (isClosingCurrent) {
            refreshRouteCommitTimeIfNewest(routeId)
        } else {
            previousExpandedId?.let(::refreshRouteCommitTimeIfNewest)
            refreshRouteCommitTimeIfNewest(routeId)
        }
    }

    fun onOpenGradePicker(sectionId: String, routeId: String) {
        val route = _uiState.value.session
            ?.sections
            ?.filterIsInstance<TrainingSection.BoulderingSection>()
            ?.firstOrNull { it.id == sectionId }
            ?.routes
            ?.firstOrNull { it.id == routeId }
            ?: return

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
        updateRoute(sectionId, routeId) { route ->
            route.copy(grade = grade)
        }
    }

    fun onChangeSendType(sectionId: String, routeId: String, sendType: SendType) {
        updateRoute(sectionId, routeId) { route ->
            route.copy(
                sendType = sendType,
                attempts = if (sendType == SendType.FLASH) 1 else route.attempts
            )
        }
    }

    fun onChangeAttempts(sectionId: String, routeId: String, delta: Int) {
        updateRoute(sectionId, routeId) { route ->
            if (route.sendType == SendType.FLASH) {
                route.copy(attempts = 1)
            } else {
                route.copy(attempts = (route.attempts + delta).coerceIn(1, 99))
            }
        }
    }

    fun onRemoveTag(sectionId: String, routeId: String, tag: String) {
        updateRoute(sectionId, routeId) { route ->
            route.copy(tags = route.tags - tag)
        }
    }

    fun onAddTag(sectionId: String, routeId: String, tag: String) {
        val cleaned = tag.trim()
        if (cleaned.isEmpty()) return
        updateRoute(sectionId, routeId) { route ->
            if (route.tags.any { it.equals(cleaned, ignoreCase = true) }) {
                route
            } else {
                route.copy(tags = route.tags + cleaned)
            }
        }
    }

    fun onRouteNoteChange(sectionId: String, routeId: String, note: String) {
        updateRoute(sectionId, routeId) { route ->
            route.copy(note = note.ifEmpty { null })
        }
    }

    fun onClearRouteNote(sectionId: String, routeId: String) {
        updateRoute(sectionId, routeId) { route ->
            route.copy(note = null)
        }
    }

    fun onAddMedia(sectionId: String, routeId: String, media: TrainingMedia) {
        updateRoute(sectionId, routeId) { route ->
            val currentCount = route.media.count { it.type == media.type }
            val limit = when (media.type) {
                MediaType.IMAGE -> BoulderRoute.MAX_IMAGES
                MediaType.VIDEO -> BoulderRoute.MAX_VIDEOS
            }
            if (currentCount >= limit) {
                route
            } else {
                route.copy(media = route.media + media)
            }
        }
    }

    fun onRemoveMedia(sectionId: String, routeId: String, mediaId: String) {
        updateRoute(sectionId, routeId) { route ->
            route.copy(media = route.media.filterNot { it.id == mediaId })
        }
    }

    fun onDeleteRoute(sectionId: String, routeId: String) {
        updateSession { session ->
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
                        section.copy(routes = section.routes.filterNot { it.id == routeId })
                    } else {
                        section
                    }
                }
            )
        }
        _uiState.update { state ->
            if (state.expandedRouteId == routeId) state.copy(expandedRouteId = null) else state
        }
    }

    fun onAddRoute(sectionId: String) {
        val currentSections = _uiState.value.session?.sections.orEmpty()
        val lastGrade = currentSections
            .filterIsInstance<TrainingSection.BoulderingSection>()
            .firstOrNull { it.id == sectionId }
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
        updateSession { session ->
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
                        section.copy(routes = section.routes + newRoute)
                    } else {
                        section
                    }
                }
            )
        }
        _uiState.update { it.copy(expandedRouteId = newRoute.id) }
    }


    // --- Akcje dla sekcji ćwiczeń ---
    fun onAddExercise(sectionId: String) {
        updateSession { session ->
            session.copy(
                sections = session.sections.map { section ->
                    if (section is TrainingSection.ExerciseSection && section.id == sectionId) {
                        val nextNumber = section.exercises.size + 1
                        section.copy(
                            exercises = section.exercises + Exercise(name = "Exercise nr. $nextNumber")
                        )
                    } else {
                        section
                    }
                }
            )
        }
    }

    fun onAddSeries(sectionId: String, exerciseId: String) {
        updateExercise(sectionId, exerciseId) { exercise ->
            val template = exercise.series.lastOrNull()
            val newSeries = if (template != null) {
                ExerciseSeries(
                    seriesCount = template.seriesCount,
                    reps = template.reps,
                    weightKg = template.weightKg
                )
            } else {
                ExerciseSeries()
            }
            exercise.copy(series = exercise.series + newSeries)
        }
    }

    fun onSeriesChange(sectionId: String, exerciseId: String, updatedSeries: ExerciseSeries) {
        updateExercise(sectionId, exerciseId) { exercise ->
            exercise.copy(
                series = exercise.series.map { series ->
                    if (series.id == updatedSeries.id) updatedSeries else series
                }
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
        updateSession { session ->
            session.copy(sections = session.sections + newSection)
        }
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

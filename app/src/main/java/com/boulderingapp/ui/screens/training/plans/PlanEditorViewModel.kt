package com.boulderingapp.ui.screens.training.plans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.screens.training.current.DeleteSectionTarget
import com.boulderingapp.ui.screens.training.shared.dialogs.SectionPreset
import com.boulderingapp.ui.screens.training.shared.mutations.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PlanEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val trainingRepository: TrainingRepository
) : ViewModel() {
    private val editingPlanId: String? = savedStateHandle[Screen.PlanEditor.ARG_PLAN_ID]

    private val _uiState = MutableStateFlow(PlanEditorUiState())
    val uiState: StateFlow<PlanEditorUiState> = _uiState.asStateFlow()

    private var originalCreatedAtMillis: Long? = null
    private var lastChosenMetricType: ExerciseMetricType? = null

    init {
        loadInitialPlan()
    }

    private fun loadInitialPlan() {
        val id = editingPlanId
        if (id.isNullOrBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }
        viewModelScope.launch {
            val plan = trainingRepository.getPlanById(id)
            if (plan != null) {
                originalCreatedAtMillis = plan.createdAtMillis
                _uiState.update {
                    it.copy(
                        planId = plan.id,
                        name = plan.name,
                        scheduledDays = plan.scheduledDays,
                        sections = plan.sections,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // Pomocnik reużywający wszystkie gotowe mutacje z shared/mutations/!
    private fun updateSections(transform: (TrainingSession) -> TrainingSession) {
        _uiState.update { state ->
            val updated = transform(TrainingSession(sections = state.sections))
            state.copy(sections = updated.sections)
        }
    }

    // --- Nazwa i dni tygodnia ---
    fun onNameChange(newName: String) {
        _uiState.update { it.copy(name = newName.take(40)) }
    }

    fun onToggleDay(day: DayOfWeek) {
        _uiState.update { state ->
            val updatedDays = if (day in state.scheduledDays) {
                state.scheduledDays - day
            } else {
                state.scheduledDays + day
            }
            state.copy(scheduledDays = updatedDays)
        }
    }

    // --- Zapis i usuwanie planu ---
    fun onSavePlan() {
        val state = _uiState.value
        val cleanedName = state.name.trim()
        if (cleanedName.isEmpty()) return

        // W planie każda niepusta notatka jest automatycznie przypięta (isNotePinned = true),
        // a sekcje boulderingowe mają pustą listę tras.
        val normalizedSections = state.sections.map { section ->
            val sectionHasNote = !section.note.isNullOrBlank()
            when (section) {
                is TrainingSection.BoulderingSection -> section.copy(
                    isNotePinned = sectionHasNote,
                    routes = emptyList()
                )
                is TrainingSection.ExerciseSection -> section.copy(
                    isNotePinned = sectionHasNote,
                    exercises = section.exercises.map { ex ->
                        ex.copy(isNotePinned = !ex.note.isNullOrBlank())
                    }
                )
                is TrainingSection.HangboardSection -> section.copy(
                    isNotePinned = sectionHasNote,
                    exercises = section.exercises.map { hb ->
                        hb.copy(isNotePinned = !hb.note.isNullOrBlank())
                    }
                )
            }
        }

        val now = System.currentTimeMillis()
        val planToSave = TrainingPlan(
            id = state.planId ?: UUID.randomUUID().toString(),
            name = cleanedName,
            sections = normalizedSections,
            scheduledDays = state.scheduledDays,
            createdAtMillis = originalCreatedAtMillis ?: now,
            updatedAtMillis = now
        )

        viewModelScope.launch {
            trainingRepository.savePlan(planToSave)
            _uiState.update { it.copy(isFinished = true) }
        }
    }

    fun onRequestDeletePlan() {
        if (!_uiState.value.isExistingPlan) return
        _uiState.update { it.copy(isDeletePlanConfirmOpen = true) }
    }

    fun onDismissDeletePlan() {
        _uiState.update { it.copy(isDeletePlanConfirmOpen = false) }
    }

    fun onConfirmDeletePlan() {
        val id = _uiState.value.planId ?: return
        viewModelScope.launch {
            trainingRepository.deletePlan(id)
            _uiState.update {
                it.copy(
                    isDeletePlanConfirmOpen = false,
                    isFinished = true
                )
            }
        }
    }

    // --- Dialog dodawania sekcji ---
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

        updateSections { it.addSection(newSection) }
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

    // --- Akcje edycji i usuwania sekcji ---
    fun onToggleSectionEditing(sectionId: String) {
        _uiState.update { state ->
            state.copy(
                editingSectionId = if (state.editingSectionId == sectionId) null else sectionId
            )
        }
    }

    fun onSectionTitleChange(sectionId: String, title: String) {
        updateSections { it.updateSectionTitle(sectionId, title) }
    }

    fun onSectionNoteChange(sectionId: String, note: String) {
        updateSections {
            it.updateSectionNote(sectionId, note)
                .setSectionNotePinned(sectionId, note.isNotBlank())
        }
    }

    fun onClearSectionNote(sectionId: String) {
        updateSections { it.clearSectionNote(sectionId) }
    }

    fun onRequestDeleteSection(sectionId: String) {
        val section = _uiState.value.sections.firstOrNull { it.id == sectionId } ?: return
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
        updateSections { it.deleteSection(target.sectionId) }
        _uiState.update { state ->
            state.copy(
                deleteSectionTarget = null,
                editingSectionId = if (state.editingSectionId == target.sectionId) null else state.editingSectionId
            )
        }
    }

    // --- Akcje dla ćwiczeń i serii ---
    fun onToggleExerciseEditing(exerciseId: String) {
        _uiState.update { state ->
            state.copy(
                editingExerciseId = if (state.editingExerciseId == exerciseId) null else exerciseId
            )
        }
    }

    fun onAddExercise(sectionId: String) {
        val targetSection = _uiState.value.sections
            .filterIsInstance<TrainingSection.ExerciseSection>()
            .firstOrNull { it.id == sectionId }
            ?: return

        val inheritedMetricType = lastChosenMetricType
            ?: targetSection.exercises.lastOrNull()?.metricType
            ?: ExerciseMetricType.REPS

        val newExercise = Exercise(
            name = "Exercise nr. ${targetSection.exercises.size + 1}",
            metricType = inheritedMetricType
        )
        updateSections { it.addExercise(sectionId, newExercise) }
        _uiState.update { it.copy(editingExerciseId = newExercise.id) }
    }

    fun onExerciseNameChange(sectionId: String, exerciseId: String, name: String) {
        updateSections { it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(name = name) } }
    }

    fun onExerciseMetricTypeChange(
        sectionId: String,
        exerciseId: String,
        metricType: ExerciseMetricType
    ) {
        lastChosenMetricType = metricType
        updateSections {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(metricType = metricType) }
        }
    }

    fun onExerciseUsesBodyWeightChange(
        sectionId: String,
        exerciseId: String,
        usesBodyWeight: Boolean
    ) {
        updateSections {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(usesBodyWeight = usesBodyWeight) }
        }
    }

    fun onExerciseNoteChange(sectionId: String, exerciseId: String, note: String) {
        updateSections {
            it.updateExercise(sectionId, exerciseId) { ex ->
                val cleaned = note.ifEmpty { null }
                ex.copy(
                    note = cleaned,
                    isNotePinned = !cleaned.isNullOrBlank()
                )
            }
        }
    }

    fun onClearExerciseNote(sectionId: String, exerciseId: String) {
        updateSections {
            it.updateExercise(sectionId, exerciseId) { ex -> ex.copy(note = null, isNotePinned = false) }
        }
    }

    fun onDeleteExercise(sectionId: String, exerciseId: String) {
        updateSections { it.deleteExercise(sectionId, exerciseId) }
        _uiState.update { state ->
            if (state.editingExerciseId == exerciseId) state.copy(editingExerciseId = null) else state
        }
    }

    fun onAddSeries(sectionId: String, exerciseId: String) {
        updateSections { it.addExerciseSeries(sectionId, exerciseId) }
    }

    fun onDeleteSeries(sectionId: String, exerciseId: String, seriesId: String) {
        updateSections { it.deleteExerciseSeries(sectionId, exerciseId, seriesId) }
    }

    fun onSeriesChange(sectionId: String, exerciseId: String, updatedSeries: ExerciseSeries) {
        updateSections { it.updateExerciseSeries(sectionId, exerciseId, updatedSeries) }
    }

    // --- Akcje dla sekcji HANGBOARD ---
    fun onToggleHangboardEditing(exerciseId: String) {
        _uiState.update { state ->
            state.copy(
                editingHangboardId = if (state.editingHangboardId == exerciseId) null else exerciseId
            )
        }
    }

    fun onAddHangboardExercise(sectionId: String) {
        val targetSection = _uiState.value.sections
            .filterIsInstance<TrainingSection.HangboardSection>()
            .firstOrNull { it.id == sectionId }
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
        updateSections { it.addHangboardExercise(sectionId, newHang) }
        _uiState.update { it.copy(editingHangboardId = newHang.id) }
    }

    fun onHangboardNameChange(sectionId: String, exerciseId: String, name: String) {
        updateSections { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(name = name) } }
    }

    fun onHangboardHandChange(sectionId: String, exerciseId: String, hand: HangboardHand) {
        updateSections { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(hand = hand) } }
    }

    fun onHangboardGripTypeChange(
        sectionId: String,
        exerciseId: String,
        gripType: HangboardGripType
    ) {
        updateSections { it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(gripType = gripType) } }
    }

    fun onHangboardToggleFinger(
        sectionId: String,
        exerciseId: String,
        finger: HangboardFinger
    ) {
        updateSections {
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
        updateSections {
            it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(edgeWidthMm = widthMm) }
        }
    }

    fun onHangboardSlopeAngleChange(sectionId: String, exerciseId: String, angleDeg: Int) {
        updateSections {
            it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(slopeAngleDeg = angleDeg) }
        }
    }

    fun onHangboardMetricTypeChange(
        sectionId: String,
        exerciseId: String,
        metricType: ExerciseMetricType
    ) {
        updateSections {
            it.updateHangboardExercise(sectionId, exerciseId) { hb -> hb.copy(metricType = metricType) }
        }
    }

    fun onHangboardNoteChange(sectionId: String, exerciseId: String, note: String) {
        updateSections {
            it.updateHangboardExercise(sectionId, exerciseId) { hb ->
                val cleaned = note.ifEmpty { null }
                hb.copy(
                    note = cleaned,
                    isNotePinned = !cleaned.isNullOrBlank()
                )
            }
        }
    }

    fun onClearHangboardNote(sectionId: String, exerciseId: String) {
        updateSections {
            it.updateHangboardExercise(sectionId, exerciseId) { hb ->
                hb.copy(note = null, isNotePinned = false)
            }
        }
    }

    fun onDeleteHangboardExercise(sectionId: String, exerciseId: String) {
        updateSections { it.deleteHangboardExercise(sectionId, exerciseId) }
        _uiState.update { state ->
            if (state.editingHangboardId == exerciseId) state.copy(editingHangboardId = null) else state
        }
    }

    fun onAddHangboardSeries(sectionId: String, exerciseId: String) {
        updateSections { it.addHangboardSeries(sectionId, exerciseId) }
    }

    fun onDeleteHangboardSeries(sectionId: String, exerciseId: String, seriesId: String) {
        updateSections { it.deleteHangboardSeries(sectionId, exerciseId, seriesId) }
    }

    fun onHangboardSeriesChange(
        sectionId: String,
        exerciseId: String,
        updatedSeries: ExerciseSeries
    ) {
        updateSections { it.updateHangboardSeries(sectionId, exerciseId, updatedSeries) }
    }
}
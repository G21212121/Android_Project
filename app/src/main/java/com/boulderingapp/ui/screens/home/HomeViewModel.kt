package com.boulderingapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.isWarmUp
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.domain.repository.HomeRepository
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var activeSessionStartedAtMillis: Long? = null

    init {
        observeCalendarData()
        observeFinishedSessions()
        observeScheduledPlans()
        observeActiveTraining()
        startActiveTimer()
    }

    fun onMonthChanged(month: YearMonth) {
        _uiState.update { it.copy(displayedMonth = month) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onStartScheduledPlan(plan: TrainingPlan) {
        viewModelScope.launch {
            trainingRepository.startSession(plan.toNewSession())
        }
    }

    private fun observeCalendarData() {
        viewModelScope.launch {
            homeRepository.getCalendarData().collect { data ->
                _uiState.update {
                    it.copy(
                        weeksStreak = data.weeksStreak,
                        workoutGradesByDate = data.workoutGradesByDate
                    )
                }
            }
        }
    }

    private fun observeFinishedSessions() {
        viewModelScope.launch {
            trainingRepository.getFinishedSessions().collect { sessions ->
                val latest = sessions.maxByOrNull { it.startedAtMillis }
                val preview = latest?.let { session ->
                    LastWorkoutPreview(
                        sessionId = session.id,
                        startedAtMillis = session.startedAtMillis,
                        summary = session.toSummary(session.durationSeconds)
                    )
                }
                _uiState.update { it.copy(lastWorkout = preview) }
            }
        }
    }

    private fun observeScheduledPlans() {
        viewModelScope.launch {
            trainingRepository.getPlans().collect { plans ->
                val today = LocalDate.now().dayOfWeek
                val scheduled = resolveScheduledPlans(plans, today)
                _uiState.update { it.copy(scheduledPlans = scheduled) }
            }
        }
    }

    private fun observeActiveTraining() {
        viewModelScope.launch {
            trainingRepository.getActiveSession().collect { session ->
                if (session != null && !session.isFinished) {
                    activeSessionStartedAtMillis = session.startedAtMillis
                    val preview = session.toActiveWorkoutPreview()
                    _uiState.update { it.copy(activeWorkout = preview) }
                } else {
                    activeSessionStartedAtMillis = null
                    _uiState.update { it.copy(activeWorkout = null) }
                }
            }
        }
    }

    private fun startActiveTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val startedAt = activeSessionStartedAtMillis
                if (startedAt != null) {
                    val elapsed = ((System.currentTimeMillis() - startedAt) / 1000L).coerceAtLeast(0L)
                    _uiState.update { state ->
                        val active = state.activeWorkout ?: return@update state
                        state.copy(activeWorkout = active.copy(elapsedSeconds = elapsed))
                    }
                }
            }
        }
    }

    private fun resolveScheduledPlans(
        plans: List<TrainingPlan>,
        today: DayOfWeek
    ): List<ScheduledPlanPreview> {
        val todayPlans = plans.filter { today in it.scheduledDays }
        if (todayPlans.isNotEmpty()) {
            return todayPlans.map { plan ->
                ScheduledPlanPreview(
                    plan = plan,
                    scheduledDay = today,
                    isToday = true
                )
            }
        }

        // Jeśli na dziś nie ma planu, znajdź najbliższy zaplanowany dzień tygodnia
        for (offset in 1L..6L) {
            val upcomingDay = today.plus(offset)
            val upcomingPlans = plans.filter { upcomingDay in it.scheduledDays }
            if (upcomingPlans.isNotEmpty()) {
                return upcomingPlans.map { plan ->
                    ScheduledPlanPreview(
                        plan = plan,
                        scheduledDay = upcomingDay,
                        isToday = false
                    )
                }
            }
        }

        return emptyList()
    }

    private fun TrainingSession.toActiveWorkoutPreview(): ActiveWorkoutPreview {
        val elapsedSeconds = ((System.currentTimeMillis() - startedAtMillis) / 1000L).coerceAtLeast(0L)
        val hasBouldering = sections.any { it is TrainingSection.BoulderingSection }
        val allRoutes = sections
            .filterIsInstance<TrainingSection.BoulderingSection>()
            .flatMap { it.routes }
        val routesDone = allRoutes.count {
            it.sendType == SendType.TOP || it.sendType == SendType.FLASH
        }
        val totalAttempts = allRoutes.sumOf { it.attempts }

        val nonWarmUpSections = sections.filterNot { it.isWarmUp }
        val hasNonWarmUpExercises = nonWarmUpSections.any { section ->
            (section is TrainingSection.ExerciseSection && section.exercises.isNotEmpty()) ||
                (section is TrainingSection.HangboardSection && section.exercises.isNotEmpty())
        }
        val exerciseTargetSections = when {
            hasNonWarmUpExercises -> nonWarmUpSections
            !hasBouldering -> sections
            else -> emptyList()
        }

        val exerciseSeriesLists = exerciseTargetSections.flatMap { section ->
            when (section) {
                is TrainingSection.ExerciseSection -> section.exercises.map { it.series }
                is TrainingSection.HangboardSection -> section.exercises.map { it.series }
                is TrainingSection.BoulderingSection -> emptyList()
            }
        }
        val totalExercises = exerciseSeriesLists.size
        val completedExercises = exerciseSeriesLists.count { seriesList ->
            seriesList.isNotEmpty() && seriesList.all { it.isCompleted }
        }
        val allSeries = exerciseSeriesLists.flatten()
        val totalSets = allSeries.sumOf { it.seriesCount.coerceAtLeast(0) }
        val completedSets = allSeries
            .filter { it.isCompleted }
            .sumOf { it.seriesCount.coerceAtLeast(0) }

        return ActiveWorkoutPreview(
            title = title.ifBlank { "Training" },
            elapsedSeconds = elapsedSeconds,
            hasBouldering = hasBouldering,
            hasSections = sections.isNotEmpty(),
            routesDone = routesDone,
            totalAttempts = totalAttempts,
            completedExercises = completedExercises,
            totalExercises = totalExercises,
            completedSets = completedSets,
            totalSets = totalSets
        )
    }
}

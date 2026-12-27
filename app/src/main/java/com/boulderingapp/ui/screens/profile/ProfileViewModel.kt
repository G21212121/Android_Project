package com.boulderingapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.BodyWeightChartRange
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.repository.HomeRepository
import com.boulderingapp.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var statsJob: Job? = null

    init {
        observeUserProfile()
        observeBodyWeightHistory()
        observeCalendarData()
        loadProfileData(TimePeriod.TOTAL)
    }

    fun onPeriodSelected(period: TimePeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadProfileData(period)
    }

    fun onBwRangeSelected(range: BodyWeightChartRange) {
        _uiState.update { it.copy(selectedBwRange = range) }
    }

    fun onMonthChanged(month: YearMonth) {
        _uiState.update { it.copy(displayedMonth = month) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onAvatarSelected(avatarUri: String) {
        viewModelScope.launch {
            profileRepository.updateAvatar(avatarUri)
        }
    }

    fun onUsernameChanged(newUsername: String) {
        val trimmed = newUsername.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                profileRepository.updateUsername(trimmed)
            }
        }
    }

    fun onBodyWeightSaved(bodyWeightKg: Float?) {
        viewModelScope.launch {
            profileRepository.updateBodyWeight(bodyWeightKg)
        }
    }

    fun onAvatarReset() {
        viewModelScope.launch {
            profileRepository.resetAvatar()
        }
    }

    private fun observeUserProfile() {
        viewModelScope.launch {
            profileRepository.getUserProfile().collect { profile ->
                _uiState.update {
                    it.copy(
                        username = profile.username,
                        email = profile.email,
                        avatarUrl = profile.avatarUrl,
                        bodyWeightKg = profile.bodyWeightKg
                    )
                }
            }
        }
    }

    private fun observeBodyWeightHistory() {
        viewModelScope.launch {
            profileRepository.getBodyWeightHistory().collect { history ->
                _uiState.update { it.copy(bodyWeightHistory = history) }
            }
        }
    }

    private fun observeCalendarData() {
        viewModelScope.launch {
            homeRepository.getCalendarData().collect { data ->
                _uiState.update { it.copy(workoutGradesByDate = data.workoutGradesByDate) }
            }
        }
    }

    private fun loadProfileData(period: TimePeriod) {
        statsJob?.cancel()
        statsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            profileRepository.getProfileStats(period).collect { stats ->
                _uiState.update {
                    it.copy(
                        highestGrade = stats.highestGrade,
                        topCount = stats.topCount,
                        flashCount = stats.flashCount,
                        gradePyramid = stats.gradePyramid,
                        isLoading = false
                    )
                }
            }
        }
    }
}

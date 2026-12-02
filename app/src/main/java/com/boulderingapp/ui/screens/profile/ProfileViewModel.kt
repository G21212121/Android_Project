package com.boulderingapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var statsJob: Job? = null

    init {
        observeUserProfile()
        loadProfileData(TimePeriod.TOTAL)
    }

    fun onPeriodSelected(period: TimePeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadProfileData(period)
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
                        avatarUrl = profile.avatarUrl
                    )
                }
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

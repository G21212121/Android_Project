package com.boulderingapp.ui.screens.profile

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.TimePeriod

data class ProfileUiState(
    val username: String = "",
    val avatarUrl: String? = null,
    val highestGrade: ClimbGrade? = null,
    val selectedPeriod: TimePeriod = TimePeriod.TOTAL,
    val topCount: Int = 0,
    val flashCount: Int = 0,
    val gradePyramid: List<GradePyramidItem> = emptyList(),
    val isLoading: Boolean = false
)

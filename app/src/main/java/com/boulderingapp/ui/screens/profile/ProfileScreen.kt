package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.profile.components.GradePyramidCard
import com.boulderingapp.ui.screens.profile.components.ProfileHeaderCard
import com.boulderingapp.ui.screens.profile.components.StatsSectionCard
import com.boulderingapp.ui.theme.BoulderingAppTheme

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onPeriodSelected: (TimePeriod) -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {}
) {
    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = bottomBar,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 240.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    SettingsTopBar(onSettingsClick = onSettingsClick)
                }

                // 1. Karta profilu (Avatar + odznaka stopnia + nazwa + EDIT PROFILE)
                item {
                    ProfileHeaderCard(
                        username = uiState.username,
                        avatarUrl = uiState.avatarUrl,
                        highestGrade = uiState.highestGrade?.label ?: "-",
                        onEditProfileClick = onEditProfileClick
                    )
                }

                // 2. Piramida stopni (pionowe słupki)
                item {
                    GradePyramidCard(
                        items = uiState.gradePyramid,
                        isLoading = uiState.isLoading
                    )
                }

                // 3. Sekcja Total (rozwijana lista + Top i Flash)
                item {
                    StatsSectionCard(
                        selectedPeriod = uiState.selectedPeriod,
                        topCount = uiState.topCount,
                        flashCount = uiState.flashCount,
                        onPeriodSelected = onPeriodSelected
                    )
                }
            }
        }
    }
}

private fun sampleProfileUiState() = ProfileUiState(
    username = "Profile name",
    avatarUrl = null,
    highestGrade = ClimbGrade.G6B,
    selectedPeriod = TimePeriod.TOTAL,
    topCount = 303,
    flashCount = 147,
    gradePyramid = listOf(
        GradePyramidItem(ClimbGrade.G4C, 3),
        GradePyramidItem(ClimbGrade.G5A, 16),
        GradePyramidItem(ClimbGrade.G5A_PLUS, 8),
        GradePyramidItem(ClimbGrade.G5B, 24),
        GradePyramidItem(ClimbGrade.G5B_PLUS, 12),
        GradePyramidItem(ClimbGrade.G5C, 29),
        GradePyramidItem(ClimbGrade.G5C_PLUS, 43),
        GradePyramidItem(ClimbGrade.G6A, 51),
        GradePyramidItem(ClimbGrade.G6A_PLUS, 29),
        GradePyramidItem(ClimbGrade.G6B, 9),
        GradePyramidItem(ClimbGrade.G6B_PLUS, 0)
    ),
    isLoading = false
)

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun ProfileScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ProfileScreen(
            uiState = sampleProfileUiState(),
            onPeriodSelected = {},
            onEditProfileClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun ProfileScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ProfileScreen(
            uiState = sampleProfileUiState(),
            onPeriodSelected = {},
            onEditProfileClick = {},
            onSettingsClick = {}
        )
    }
}

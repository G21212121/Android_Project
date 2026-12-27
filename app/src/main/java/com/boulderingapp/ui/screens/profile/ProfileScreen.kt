package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeHomeRepository
import com.boulderingapp.data.repository.FakeProfileRepository
import com.boulderingapp.domain.model.BodyWeightChartRange
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.components.WorkoutCalendar
import com.boulderingapp.ui.screens.profile.components.BodyWeightChartCard
import com.boulderingapp.ui.screens.profile.components.GradePyramidCard
import com.boulderingapp.ui.screens.profile.components.ProfileHeaderCard
import com.boulderingapp.ui.screens.profile.components.StatsSectionCard
import com.boulderingapp.ui.theme.BoulderingAppTheme
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onPeriodSelected: (TimePeriod) -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBwRangeSelected: (BodyWeightChartRange) -> Unit = {},
    onBodyWeightLogged: (Float) -> Unit = {},
    onMonthChanged: (YearMonth) -> Unit = {},
    onDateSelected: (LocalDate) -> Unit = {},
    bottomBar: @Composable () -> Unit = {}
) {
    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = bottomBar,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SettingsTopBar(
                    title = "Profile",
                    onSettingsClick = onSettingsClick
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Karta profilu (Avatar + odznaka stopnia + nazwa + EDIT PROFILE)
                    item {
                        ProfileHeaderCard(
                            username = uiState.username,
                            avatarUrl = uiState.avatarUrl,
                            highestGrade = uiState.highestGrade?.label ?: "-",
                            onEditProfileClick = onEditProfileClick
                        )
                    }

                    // 2. Piramida stopni (pionowe słupki, przewijane 1–9A)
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

                    // 4. Wykres zmian masy ciała (BW) w czasie
                    item {
                        BodyWeightChartCard(
                            entries = uiState.bodyWeightHistory,
                            currentBodyWeightKg = uiState.bodyWeightKg,
                            selectedRange = uiState.selectedBwRange,
                            onRangeSelected = onBwRangeSelected,
                            onLogBodyWeight = onBodyWeightLogged
                        )
                    }

                    // 5. Kalendarz treningów
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WorkoutCalendar(
                                displayedMonth = uiState.displayedMonth,
                                workoutGradesByDate = uiState.workoutGradesByDate,
                                selectedDate = uiState.selectedDate,
                                onMonthChange = onMonthChanged,
                                onDateSelected = onDateSelected
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sampleProfileUiState(): ProfileUiState {
    val stats = FakeProfileRepository.createSampleStats(TimePeriod.TOTAL)
    val month = YearMonth.of(2025, 9)
    val calendarData = FakeHomeRepository.createSampleCalendarData(month)
    return ProfileUiState(
        username = "Profile name",
        email = "climber@example.com",
        avatarUrl = null,
        bodyWeightKg = 70f,
        bodyWeightHistory = FakeProfileRepository.createSampleBodyWeightHistory(),
        highestGrade = stats.highestGrade,
        selectedPeriod = stats.period,
        topCount = stats.topCount,
        flashCount = stats.flashCount,
        gradePyramid = stats.gradePyramid,
        displayedMonth = month,
        selectedDate = month.atDay(13),
        workoutGradesByDate = calendarData.workoutGradesByDate,
        isLoading = false
    )
}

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

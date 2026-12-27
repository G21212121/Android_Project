package com.boulderingapp.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeHomeRepository
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.toSummary
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.components.WeeksStreakBanner
import com.boulderingapp.ui.components.WorkoutCalendar
import com.boulderingapp.ui.screens.profile.SettingsTopBar
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onLastWorkoutClick: (sessionId: String) -> Unit = {},
    onStartPlanClick: (TrainingPlan) -> Unit = {},
    onOpenStartWorkoutClick: () -> Unit = {},
    onContinueWorkoutClick: () -> Unit = {},
    onMonthChanged: (YearMonth) -> Unit = {},
    onDateSelected: (LocalDate) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SettingsTopBar(
                    title = "Home",
                    onSettingsClick = onSettingsClick
                )

                // Układ z góry na dół: kalendarz zawsze rozszerza się w dół przy zmianie miesiąca
                // (np. Aug 2026), więc strzałki miesiąca i Weeks Streak nie podskakują pod palcem.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp, bottom = 14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Last workout:",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LastWorkoutHomeCard(
                            lastWorkout = uiState.lastWorkout,
                            onClick = onLastWorkoutClick
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = if (uiState.hasActiveTraining) {
                                "Continue your workout:"
                            } else {
                                "Start your workout:"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val activeWorkout = uiState.activeWorkout
                        if (activeWorkout != null) {
                            ActiveWorkoutHomeCard(
                                activeWorkout = activeWorkout,
                                onClick = onContinueWorkoutClick
                            )
                        } else if (uiState.scheduledPlans.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.scheduledPlans.forEach { scheduled ->
                                    ScheduledPlanHomeCard(
                                        scheduled = scheduled,
                                        onStartClick = { onStartPlanClick(scheduled.plan) }
                                    )
                                }
                            }
                        } else {
                            NoScheduledPlanHomeCard(onClick = onOpenStartWorkoutClick)
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        WeeksStreakBanner(weeksStreak = uiState.weeksStreak)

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

private fun sampleHomeUiState(
    hasActiveTraining: Boolean,
    hasBoulderingActive: Boolean = true,
    month: YearMonth = YearMonth.of(2025, 9),
    weeksStreak: Int? = null
): HomeUiState {
    val data = FakeHomeRepository.createSampleCalendarData(month)
    val lastSession = FakeTrainingRepository.createSampleFinishedSessions().first()
    val samplePlan = FakeTrainingRepository.createSamplePlans().first().copy(
        scheduledDays = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
    )
    return HomeUiState(
        lastWorkout = LastWorkoutPreview(
            sessionId = lastSession.id,
            startedAtMillis = lastSession.startedAtMillis,
            summary = lastSession.toSummary(lastSession.durationSeconds)
        ),
        scheduledPlans = listOf(
            ScheduledPlanPreview(
                plan = samplePlan,
                scheduledDay = DayOfWeek.MONDAY,
                isToday = true
            )
        ),
        activeWorkout = if (hasActiveTraining) {
            ActiveWorkoutPreview(
                title = if (hasBoulderingActive) "Plan A" else "Strength & Hangboard",
                elapsedSeconds = 4125L,
                hasBouldering = hasBoulderingActive,
                hasSections = true,
                routesDone = 6,
                totalAttempts = 11,
                completedExercises = 2,
                totalExercises = 4,
                completedSets = 7,
                totalSets = 12
            )
        } else {
            null
        },
        weeksStreak = weeksStreak ?: data.weeksStreak,
        displayedMonth = month,
        selectedDate = month.atDay(13),
        workoutGradesByDate = data.workoutGradesByDate
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark - Continue Bouldering")
@Composable
private fun HomeScreenDarkActivePreview() {
    BoulderingAppTheme(darkTheme = true) {
        HomeScreen(uiState = sampleHomeUiState(hasActiveTraining = true, hasBoulderingActive = true))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark - Continue Strength")
@Composable
private fun HomeScreenDarkStrengthPreview() {
    BoulderingAppTheme(darkTheme = true) {
        HomeScreen(uiState = sampleHomeUiState(hasActiveTraining = true, hasBoulderingActive = false))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light - Scheduled Plan (Aug 2026)")
@Composable
private fun HomeScreenLightIdlePreview() {
    BoulderingAppTheme(darkTheme = false) {
        HomeScreen(
            uiState = sampleHomeUiState(
                hasActiveTraining = false,
                month = YearMonth.of(2026, 8),
                weeksStreak = 257
            )
        )
    }
}

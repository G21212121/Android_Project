package com.boulderingapp.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeHomeRepository
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.components.WeeksStreakBanner
import com.boulderingapp.ui.components.WorkoutActionBox
import com.boulderingapp.ui.components.WorkoutCalendar
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onGoToWorkoutClick: () -> Unit = {},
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
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp)
            ) {
                // Górny wiersz: "Last workout:" + przycisk Settings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 8.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Last workout:",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )

                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = colors.textMuted,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Zarezerwowane miejsce pod "Last workout:" (na razie puste)
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (uiState.hasActiveTraining) "Go to workout:" else "Start your workout:",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.hasActiveTraining) {
                    WorkoutActionBox(onClick = onGoToWorkoutClick)
                } else {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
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

private fun sampleHomeUiState(hasActiveTraining: Boolean): HomeUiState {
    val month = YearMonth.of(2025, 9)
    val data = FakeHomeRepository.createSampleCalendarData(month)
    return HomeUiState(
        hasActiveTraining = hasActiveTraining,
        weeksStreak = data.weeksStreak,
        displayedMonth = month,
        selectedDate = month.atDay(13),
        workoutGradesByDate = data.workoutGradesByDate
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark - Active Workout")
@Composable
private fun HomeScreenDarkActivePreview() {
    BoulderingAppTheme(darkTheme = true) {
        HomeScreen(uiState = sampleHomeUiState(hasActiveTraining = true))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light - Start Workout")
@Composable
private fun HomeScreenLightIdlePreview() {
    BoulderingAppTheme(darkTheme = false) {
        HomeScreen(uiState = sampleHomeUiState(hasActiveTraining = false))
    }
}

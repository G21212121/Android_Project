package com.boulderingapp.ui.screens.training.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun HistoryTrainingsScreen(
    uiState: HistoryTrainingsUiState,
    onFilterSelected: (HistoryTrainingFilter) -> Unit = {},
    onSessionClick: (sessionId: String) -> Unit = {},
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
                // 1. Górny pasek: tytuł + ikona Settings (spójna z HomeScreen)
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 4.dp)
                ) {
                    Text(
                        text = "Training History",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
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

                // 2. Pasek filtrów kategorii treningów
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = HistoryTrainingFilter.entries,
                        key = { it.name }
                    ) { filter ->
                        val isSelected = filter == uiState.selectedFilter
                        Surface(
                            onClick = { onFilterSelected(filter) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                colors.primaryButtonContainer
                            } else {
                                colors.cardContainer
                            },
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder)
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) {
                                    colors.primaryButtonContent
                                } else {
                                    colors.textPrimary
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // 3. Treść: ładowanie, stan pusty lub lista pogrupowana po miesiącach
                when {
                    uiState.isLoading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            CircularProgressIndicator(color = colors.textPrimary)
                        }
                    }

                    uiState.monthGroups.isEmpty() -> {
                        HistoryEmptyState(
                            hasAnySessions = uiState.totalSessionsCount > 0,
                            selectedFilter = uiState.selectedFilter,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            uiState.monthGroups.forEach { group ->
                                item(key = "month_${group.monthKey}") {
                                    HistoryMonthHeader(
                                        monthLabel = group.monthLabel,
                                        sessionCount = group.items.size
                                    )
                                }

                                items(
                                    items = group.items,
                                    key = { it.sessionId }
                                ) { item ->
                                    HistoryTrainingCard(
                                        item = item,
                                        onClick = { onSessionClick(item.sessionId) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMonthHeader(
    monthLabel: String,
    sessionCount: Int
) {
    val colors = BoulderingTheme.colors
    val countText = if (sessionCount == 1) "1 training" else "$sessionCount trainings"

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp)
    ) {
        Text(
            text = monthLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )

        Text(
            text = countText,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted
        )
    }
}

@Composable
private fun HistoryEmptyState(
    hasAnySessions: Boolean,
    selectedFilter: HistoryTrainingFilter,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardContainer,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(38.dp)
                )

                Text(
                    text = if (hasAnySessions) {
                        "No ${selectedFilter.label.lowercase()} trainings"
                    } else {
                        "No completed trainings yet"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (hasAnySessions) {
                        "Try switching the filter above to view your other sessions."
                    } else {
                        "Finish and save a workout to see your training history here."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, showSystemUi = true, name = "History - Dark")
@Composable
private fun HistoryTrainingsDarkPreview() {
    val sampleState = buildHistoryUiState(
        sessions = FakeTrainingRepository.createSampleFinishedSessions(),
        filter = HistoryTrainingFilter.ALL
    )
    BoulderingAppTheme(darkTheme = true) {
        HistoryTrainingsScreen(uiState = sampleState)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "History - Light")
@Composable
private fun HistoryTrainingsLightPreview() {
    val sampleState = buildHistoryUiState(
        sessions = FakeTrainingRepository.createSampleFinishedSessions(),
        filter = HistoryTrainingFilter.ALL
    )
    BoulderingAppTheme(darkTheme = false) {
        HistoryTrainingsScreen(uiState = sampleState)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "History - Empty Dark")
@Composable
private fun HistoryTrainingsEmptyPreview() {
    BoulderingAppTheme(darkTheme = true) {
        HistoryTrainingsScreen(
            uiState = HistoryTrainingsUiState(
                isLoading = false,
                totalSessionsCount = 0
            )
        )
    }
}

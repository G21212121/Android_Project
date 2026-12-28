package com.boulderingapp.ui.screens.training.plans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.profile.SettingsTopBar
import com.boulderingapp.ui.screens.training.shared.components.buttons.EditCircleBtn
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val PLAN_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun formatPlanDate(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(PLAN_DATE_FORMATTER)

private fun formatScheduledDays(days: Set<DayOfWeek>): String =
    days.sortedBy { it.value }
        .joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) }

// Ekran startowy treningu oraz lista zapisanych planów (wyświetlany pod ikoną hantla, gdy brak aktywnej sesji)
@Composable
fun StartWorkoutScreen(
    uiState: TrainingPlansUiState,
    onStartEmptyWorkout: () -> Unit,
    onStartFromPlan: (TrainingPlan) -> Unit,
    onCreatePlanClick: () -> Unit,
    onEditPlanClick: (TrainingPlan) -> Unit,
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
                    title = "Workout",
                    onSettingsClick = onSettingsClick
                )

                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                // 1. Główna karta: nagłówek + przycisk START EMPTY WORKOUT
                item(key = "start_header_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardContainer,
                        border = BorderStroke(1.dp, colors.dialogBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryButtonContainer,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = colors.primaryButtonContent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Ready to climb?",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Start an empty workout or pick one of your saved plans below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = onStartEmptyWorkout,
                                colors = BoulderingButtonDefaults.primaryActionColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "START EMPTY WORKOUT",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // 2. Nagłówek sekcji planów + przycisk "+ New plan"
                item(key = "plans_section_header") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(thickness = 1.dp, color = colors.divider)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your training plans",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )

                            SmallAddPillBtn(
                                text = "+ New plan",
                                onClick = onCreatePlanClick
                            )
                        }
                    }
                }

                // 3. Lista kart planów (lub stan pusty, gdy brak planów)
                if (uiState.plans.isEmpty()) {
                    item(key = "plans_empty_state") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.cardContainer,
                            border = BorderStroke(1.dp, colors.dialogBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EventNote,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "No training plans yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tap \"+ New plan\" above or save a finished workout as a new plan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.plans,
                        key = { it.id }
                    ) { plan ->
                        TrainingPlanCard(
                            plan = plan,
                            onStartClick = { onStartFromPlan(plan) },
                            onEditClick = { onEditPlanClick(plan) }
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun TrainingPlanCard(
    plan: TrainingPlan,
    onStartClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val sectionsPreview = if (plan.sections.isEmpty()) {
        "Empty plan"
    } else {
        val countLabel = if (plan.sections.size == 1) "1 section" else "${plan.sections.size} sections"
        val titles = plan.sections.joinToString(", ") { it.title }
        "$countLabel · $titles"
    }
    val scheduledDaysLabel = remember(plan.scheduledDays) {
        if (plan.scheduledDays.isEmpty()) null else formatScheduledDays(plan.scheduledDays)
    }
    val createdDate = remember(plan.createdAtMillis) { formatPlanDate(plan.createdAtMillis) }
    val updatedDate = remember(plan.updatedAtMillis) { formatPlanDate(plan.updatedAtMillis) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = sectionsPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (scheduledDaysLabel != null) {
                    Text(
                        text = "Days: $scheduledDaysLabel",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primaryButtonContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Created: $createdDate",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = colors.textMuted,
                    maxLines = 1
                )

                Text(
                    text = "Updated: $updatedDate",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = colors.textMuted,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EditCircleBtn(
                    onClick = onEditClick,
                    contentDescription = "Edit plan ${plan.name}"
                )

                // Wyraźnie powiększony przycisk startu (52.dp > 44.dp z navbara)
                Surface(
                    onClick = onStartClick,
                    shape = CircleShape,
                    color = colors.sendTopBadge,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start ${plan.name}",
                            tint = colors.sendBadgeContent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, showSystemUi = true, name = "StartWorkout - Empty Dark")
@Composable
private fun StartWorkoutEmptyDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        StartWorkoutScreen(
            uiState = TrainingPlansUiState(plans = emptyList()),
            onStartEmptyWorkout = {},
            onStartFromPlan = {},
            onCreatePlanClick = {},
            onEditPlanClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "StartWorkout - With Plans Light")
@Composable
private fun StartWorkoutWithPlansLightPreview() {
    val now = System.currentTimeMillis()
    val samplePlan = FakeTrainingRepository.createSamplePlans().first().copy(
        scheduledDays = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
        createdAtMillis = now - 5L * 24 * 60 * 60 * 1000,
        updatedAtMillis = now
    )
    BoulderingAppTheme(darkTheme = false) {
        StartWorkoutScreen(
            uiState = TrainingPlansUiState(plans = listOf(samplePlan)),
            onStartEmptyWorkout = {},
            onStartFromPlan = {},
            onCreatePlanClick = {},
            onEditPlanClick = {}
        )
    }
}

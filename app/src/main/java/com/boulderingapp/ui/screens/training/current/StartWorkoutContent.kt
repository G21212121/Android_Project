package com.boulderingapp.ui.screens.training.current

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

// Widok wyświetlany na zakładce treningu, gdy żadna sesja nie jest aktualnie uruchomiona
@Composable
fun StartWorkoutContent(
    plans: List<TrainingPlan>,
    onStartEmptyWorkout: () -> Unit,
    onStartFromPlan: (TrainingPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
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

        // 2. Nagłówek sekcji planów
        item(key = "plans_section_header") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(thickness = 1.dp, color = colors.divider)
                Text(
                    text = "Your training plans",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }
        }

        // 3. Lista przycisków z nazwami planów (lub stan pusty, gdy brak planów)
        if (plans.isEmpty()) {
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
                            text = "Finish a workout and select \"Save & Create New Plan\" to add your first plan here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = plans,
                key = { it.id }
            ) { plan ->
                TrainingPlanButton(
                    plan = plan,
                    onClick = { onStartFromPlan(plan) }
                )
            }
        }
    }
}

@Composable
private fun TrainingPlanButton(
    plan: TrainingPlan,
    onClick: () -> Unit,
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

    Surface(
        onClick = onClick,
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
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sectionsPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = colors.primaryButtonContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start ${plan.name}",
                        tint = colors.primaryButtonContent,
                        modifier = Modifier.size(20.dp)
                    )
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
        AppBackground(animated = false) {
            StartWorkoutContent(
                plans = emptyList(),
                onStartEmptyWorkout = {},
                onStartFromPlan = {}
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "StartWorkout - With Plans Light")
@Composable
private fun StartWorkoutWithPlansLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        AppBackground(animated = false) {
            StartWorkoutContent(
                plans = FakeTrainingRepository.createSamplePlans(),
                onStartEmptyWorkout = {},
                onStartFromPlan = {}
            )
        }
    }
}

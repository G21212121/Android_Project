package com.boulderingapp.ui.screens.training.plans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.screens.training.shared.dialogs.AddSectionDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.SectionPreset
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun EditPlanDialog(
    plan: TrainingPlan,
    onDismiss: () -> Unit,
    onSave: (TrainingPlan) -> Unit,
    onRequestDelete: (TrainingPlan) -> Unit
) {
    var showAddSectionDialog by remember { mutableStateOf(false) }
    var editedName by remember(plan.id) { mutableStateOf(plan.name) }
    var editedSections by remember(plan.id) { mutableStateOf(plan.sections) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        EditPlanDialogContent(
            name = editedName,
            sections = editedSections,
            onNameChange = { editedName = it.take(40) },
            onRemoveSection = { sectionId ->
                editedSections = editedSections.filterNot { it.id == sectionId }
            },
            onAddSectionClick = { showAddSectionDialog = true },
            onDeletePlanClick = { onRequestDelete(plan) },
            onDismiss = onDismiss,
            onSave = {
                onSave(
                    plan.copy(
                        name = editedName.trim(),
                        sections = editedSections
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }

    if (showAddSectionDialog) {
        AddSectionDialog(
            onDismiss = { showAddSectionDialog = false },
            onSelectPreset = { preset ->
                editedSections = editedSections + createSectionFromPreset(preset)
                showAddSectionDialog = false
            }
        )
    }
}

@Composable
private fun EditPlanDialogContent(
    name: String,
    sections: List<TrainingSection>,
    onNameChange: (String) -> Unit,
    onRemoveSection: (sectionId: String) -> Unit,
    onAddSectionClick: () -> Unit,
    onDeletePlanClick: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val canSave = name.trim().isNotEmpty()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 1. Nagłówek + X
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Edit Plan",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close edit plan",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Nazwa planu
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Plan name",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.dialogBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = name,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (name.isEmpty()) {
                                    Text(
                                        text = "Enter plan name...",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            // 3. Sekcje planu
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Sections (${sections.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (sections.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.innerSurface,
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No sections in this plan yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        sections.forEach { section ->
                            val details = when (section) {
                                is TrainingSection.BoulderingSection -> "Bouldering routes"
                                is TrainingSection.ExerciseSection -> "${section.exercises.size} exercises"
                                is TrainingSection.HangboardSection -> "${section.exercises.size} hangs"
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.innerSurface,
                                border = BorderStroke(1.dp, colors.dialogBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = section.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = details,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted
                                        )
                                    }

                                    Surface(
                                        onClick = { onRemoveSection(section.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.dangerContainer,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Remove ${section.title}",
                                                tint = colors.dangerContent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SmallAddPillBtn(
                    text = "+ Add section",
                    onClick = onAddSectionClick
                )
            }

            HorizontalDivider(thickness = 1.dp, color = colors.divider)

            // 4. Przyciski akcji: Cancel / Save + Delete plan
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onDismiss,
                    colors = BoulderingButtonDefaults.surfaceActionColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Button(
                    onClick = onSave,
                    enabled = canSave,
                    colors = BoulderingButtonDefaults.primaryActionColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = onDeletePlanClick,
                colors = BoulderingButtonDefaults.dangerActionColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                Text(
                    text = "DELETE PLAN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun createSectionFromPreset(preset: SectionPreset): TrainingSection = when (preset) {
    SectionPreset.BOULDERING -> TrainingSection.BoulderingSection(
        title = "BOULDERING"
    )

    SectionPreset.WEIGHTLIFTING -> TrainingSection.ExerciseSection(
        title = "WEIGHTLIFTING",
        exercises = listOf(
            Exercise(name = "Exercise nr. 1", metricType = ExerciseMetricType.REPS)
        )
    )

    SectionPreset.HANGBOARD -> TrainingSection.HangboardSection(
        title = "HANGBOARD",
        exercises = listOf(HangboardExercise(name = "Hang nr. 1"))
    )

    SectionPreset.STRETCHING -> TrainingSection.ExerciseSection(
        title = "STRETCHING",
        exercises = listOf(
            Exercise(name = "Stretch nr. 1", metricType = ExerciseMetricType.TIME)
        )
    )

    SectionPreset.WARM_UP -> TrainingSection.ExerciseSection(
        title = "WARM UP",
        exercises = listOf(
            Exercise(name = "Warm up nr. 1", metricType = ExerciseMetricType.REPS)
        )
    )
}

// --- Preview ---

@Preview(showBackground = true, name = "EditPlan - Dark")
@Composable
private fun EditPlanDarkPreview() {
    val sample = FakeTrainingRepository.createSamplePlans().first()
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            EditPlanDialogContent(
                name = sample.name,
                sections = sample.sections,
                onNameChange = {},
                onRemoveSection = {},
                onAddSectionClick = {},
                onDeletePlanClick = {},
                onDismiss = {},
                onSave = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

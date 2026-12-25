package com.boulderingapp.ui.screens.training.shared.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

internal enum class FinishDialogStep {
    SUMMARY,
    SAVE_OPTIONS,
    NEW_PLAN_NAME
}

@Composable
internal fun FinishTrainingButtons(
    step: FinishDialogStep,
    hasSourcePlan: Boolean,
    newPlanName: String,
    onNewPlanNameChange: (String) -> Unit,
    onGoToSaveOptions: () -> Unit,
    onGoToNewPlanName: () -> Unit,
    onContinue: () -> Unit,
    onRequestDiscard: () -> Unit,
    onSaveAndUpdatePlan: () -> Unit,
    onSaveAndCreateNewPlan: (planName: String) -> Unit,
    onSaveWithoutChangingPlan: () -> Unit
) {
    when (step) {
        FinishDialogStep.SUMMARY -> FinishSummaryButtons(
            onSaveClick = onGoToSaveOptions,
            onContinueClick = onContinue,
            onDiscardClick = onRequestDiscard
        )

        FinishDialogStep.SAVE_OPTIONS -> FinishSaveOptionsButtons(
            hasSourcePlan = hasSourcePlan,
            onSaveAndUpdatePlan = onSaveAndUpdatePlan,
            onSaveAndCreateNewPlan = onGoToNewPlanName,
            onSaveWithoutChangingPlan = onSaveWithoutChangingPlan,
            onCancel = onContinue
        )

        FinishDialogStep.NEW_PLAN_NAME -> FinishNewPlanNameButtons(
            planName = newPlanName,
            onPlanNameChange = onNewPlanNameChange,
            onConfirmCreate = { onSaveAndCreateNewPlan(newPlanName.trim()) },
            onBack = onGoToSaveOptions,
            onCancel = onContinue
        )
    }
}

@Composable
private fun FinishSummaryButtons(
    onSaveClick: () -> Unit,
    onContinueClick: () -> Unit,
    onDiscardClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onSaveClick,
            colors = BoulderingButtonDefaults.primaryActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Text(
                text = "SAVE TRAINING",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onContinueClick,
            colors = BoulderingButtonDefaults.surfaceActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "CONTINUE",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Button(
            onClick = onDiscardClick,
            colors = BoulderingButtonDefaults.dangerActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "DISCARD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FinishSaveOptionsButtons(
    hasSourcePlan: Boolean,
    onSaveAndUpdatePlan: () -> Unit,
    onSaveAndCreateNewPlan: () -> Unit,
    onSaveWithoutChangingPlan: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Save options",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSaveAndUpdatePlan,
            enabled = hasSourcePlan,
            colors = BoulderingButtonDefaults.primaryActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "SAVE & UPDATE PLAN",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onSaveAndCreateNewPlan,
            colors = BoulderingButtonDefaults.secondaryActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "SAVE & CREATE NEW PLAN",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onSaveWithoutChangingPlan,
            colors = BoulderingButtonDefaults.surfaceActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "SAVE WITHOUT CHANGING",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onCancel,
            colors = BoulderingButtonDefaults.surfaceActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "CANCEL",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun FinishNewPlanNameButtons(
    planName: String,
    onPlanNameChange: (String) -> Unit,
    onConfirmCreate: () -> Unit,
    onBack: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = BoulderingTheme.colors
    val canSaveNewPlan = planName.trim().isNotEmpty()

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "New plan name",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted
        )

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.innerSurface,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                value = planName,
                onValueChange = { onPlanNameChange(it.take(40)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.textPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (canSaveNewPlan) onConfirmCreate()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (planName.isEmpty()) {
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

        Button(
            onClick = onConfirmCreate,
            enabled = canSaveNewPlan,
            colors = BoulderingButtonDefaults.primaryActionColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text(
                text = "CREATE & SAVE",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onBack,
                colors = BoulderingButtonDefaults.surfaceActionColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Text(
                    text = "BACK",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = onCancel,
                colors = BoulderingButtonDefaults.surfaceActionColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Text(
                    text = "CANCEL",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

package com.boulderingapp.ui.screens.training.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme


@Composable
fun EditCircleBtn(
    onClick: () -> Unit,
    contentDescription: String = "Edit",
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.primaryButtonContainer,
        border = BorderStroke(1.dp, colors.avatarRing),
        shadowElevation = 4.dp,
        modifier = modifier.size(40.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = contentDescription,
                tint = colors.primaryButtonContent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// Nagłówek sekcji: Nazwa, EditBtn
@Composable
fun SectionHeader(
    title: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Tytuł sekcji:
        Text(
            text = title,
            style = BoulderingTheme.textStyles.sectionTitle,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 52.dp)
        )

        EditCircleBtn(
            onClick = onEditClick,
            contentDescription = "Edit $title",
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}




@Composable
fun AttemptsCounter(
    attempts: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = BoulderingTheme.colors
    val canDecrement = enabled && attempts > 1
    val canIncrement = enabled && attempts < 99

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = "Number of attempts:",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textMuted
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Przycisk " - "
        Surface(
            onClick = onDecrement,
            enabled = canDecrement,
            shape = RoundedCornerShape(6.dp),
            color = if (canDecrement) colors.innerSurface else colors.secondaryButtonDisabledContainer,
            border = BorderStroke(
                width = 1.dp,
                color = if (canDecrement) colors.textMuted else colors.dialogBorder
            ),
            shadowElevation = if (canDecrement) 4.dp else 0.dp,
            modifier = Modifier.size(36.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Decrease attempts",
                    tint = if (canDecrement) colors.textPrimary else colors.disabledIcon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Liczba prób (Number of attempts) – wypełnia przestrzeń między "-" a "+":
        Text(
            text = attempts.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        // Przycisk " + "
        Surface(
            onClick = onIncrement,
            enabled = canIncrement,
            shape = RoundedCornerShape(6.dp),
            color = if (canIncrement) colors.innerSurface else colors.secondaryButtonDisabledContainer,
            border = BorderStroke(
                width = 1.dp,
                color = if (canIncrement) colors.textMuted else colors.dialogBorder
            ),
            shadowElevation = if (canIncrement) 4.dp else 0.dp,
            modifier = Modifier.size(36.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Increase attempts",
                    tint = if (canIncrement) colors.textPrimary else colors.disabledIcon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


@Composable
fun GradeCircle(
    grade: ClimbGrade,
    sendType: SendType,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val circleColor = when (sendType) {
        SendType.FLASH -> colors.sendFlashBadge
        SendType.TOP -> colors.sendTopBadge
        SendType.ATTEMPT -> colors.sendAttemptBadge
    }

    // Zbudowanie różnych rozmiarów dla liczby (np.: '5') i tekstu (np.: 'A+')
    val textStyles = BoulderingTheme.textStyles
    val gradeText = buildAnnotatedString {
        withStyle(textStyles.gradeCircleMain.toSpanStyle()) {
            append(grade.label.take(1))
        }
        if (grade.label.length > 1) {
            withStyle(textStyles.gradeCircleSuffix.toSpanStyle()) {
                append(grade.label.drop(1))
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(circleColor)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
    ) {
        Text(
            text = gradeText,
            color = colors.sendBadgeContent,
            maxLines = 1
        )
    }
}




// Przyciski: +Add series +Add exercise +Add route +Add Tag
@Composable
fun SmallAddPillBtn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(25),
        color = if (enabled) colors.innerSurface else colors.secondaryButtonDisabledContainer,
        shadowElevation = if (enabled) 2.dp else 0.dp,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = BoulderingTheme.textStyles.pillButton,
            color = if (enabled) colors.textPrimary else colors.disabledIcon,
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 9.dp)
        )
    }
}


@Composable
fun RemovableTagChip(
    tag: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.tagChipContainer,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textMuted
            )

            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove $tag",
                tint = colors.textMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove)
            )
        }
    }
}









// Preview componentów z TrainingComponents.kt:
@Composable
private fun TrainingComponentsPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionHeader(
                title = "BOULDERING\nSECTION",
                onEditClick = {}
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GradeCircle(grade = ClimbGrade.G5C_PLUS, sendType = SendType.FLASH)
                GradeCircle(grade = ClimbGrade.G6A, sendType = SendType.TOP)
                GradeCircle(grade = ClimbGrade.G6B_PLUS, sendType = SendType.ATTEMPT)
            }

            SmallAddPillBtn(
                text = "+ Add series",
                onClick = {}
            )

            AttemptsCounter(
                attempts = 3,
                onDecrement = {},
                onIncrement = {}
            )

            AttemptsCounter(
                attempts = 1,
                onDecrement = {},
                onIncrement = {}
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                RemovableTagChip(
                    tag = "slab",
                    onRemove = {}
                )

                RemovableTagChip(
                    tag = "overhang",
                    onRemove = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun TrainingComponentsDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        TrainingComponentsPreviewContent()
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun TrainingComponentsLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        TrainingComponentsPreviewContent()
    }
}

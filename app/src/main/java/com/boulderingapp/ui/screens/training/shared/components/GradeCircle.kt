package com.boulderingapp.ui.screens.training.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Kolorowe kółko ze stopniem trudności (żółty = Flash, zielony = Top, niebieski = Attempt)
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

// --- Preview ---

@Composable
private fun GradeCirclePreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            GradeCircle(grade = ClimbGrade.G5C_PLUS, sendType = SendType.FLASH)
            GradeCircle(grade = ClimbGrade.G6A, sendType = SendType.TOP)
            GradeCircle(grade = ClimbGrade.G6B_PLUS, sendType = SendType.ATTEMPT)
        }
    }
}

@Preview(showBackground = true, name = "GradeCircle - Dark")
@Composable
private fun GradeCircleDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        GradeCirclePreviewContent()
    }
}

@Preview(showBackground = true, name = "GradeCircle - Light")
@Composable
private fun GradeCircleLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        GradeCirclePreviewContent()
    }
}

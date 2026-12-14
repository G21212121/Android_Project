package com.boulderingapp.ui.screens.training.shared.components.buttons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Okrągły przycisk edycji (karty i nagłówki sekcji)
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
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = contentDescription,
                tint = colors.primaryButtonContent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// Przycisk pigułkowy: + Add series, + Add exercise, + Add hang, + Add route, Add picture / video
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
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
        )
    }
}

// --- Preview ---

@Composable
private fun TrainingButtonsPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditCircleBtn(onClick = {})
                SmallAddPillBtn(text = "+ Add series", onClick = {})
                SmallAddPillBtn(text = "Disabled", onClick = {}, enabled = false)
            }
        }
    }
}

@Preview(showBackground = true, name = "TrainingButtons - Dark")
@Composable
private fun TrainingButtonsDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        TrainingButtonsPreviewContent()
    }
}

@Preview(showBackground = true, name = "TrainingButtons - Light")
@Composable
private fun TrainingButtonsLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        TrainingButtonsPreviewContent()
    }
}

package com.boulderingapp.ui.screens.training.shared.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Licznik liczby prób (- N +) na karcie boulderu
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
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease attempts",
                    tint = if (canDecrement) colors.textPrimary else colors.disabledIcon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = attempts.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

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
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase attempts",
                    tint = if (canIncrement) colors.textPrimary else colors.disabledIcon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// --- Preview ---

@Composable
private fun AttemptsCounterPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            AttemptsCounter(attempts = 3, onDecrement = {}, onIncrement = {})
            AttemptsCounter(attempts = 1, onDecrement = {}, onIncrement = {}, enabled = false)
        }
    }
}

@Preview(showBackground = true, name = "AttemptsCounter - Dark")
@Composable
private fun AttemptsCounterDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        AttemptsCounterPreviewContent()
    }
}

@Preview(showBackground = true, name = "AttemptsCounter - Light")
@Composable
private fun AttemptsCounterLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        AttemptsCounterPreviewContent()
    }
}

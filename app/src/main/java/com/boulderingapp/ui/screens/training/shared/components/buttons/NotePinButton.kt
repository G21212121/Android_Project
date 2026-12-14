package com.boulderingapp.ui.screens.training.shared.components.buttons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Wspólny przycisk przypinania notatki (używany na kartach ćwiczeń, hangboardu oraz w nagłówku sekcji)
@Composable
fun NotePinButton(
    isPinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        color = when {
            !enabled -> colors.secondaryButtonDisabledContainer
            isPinned -> colors.primaryButtonContainer
            else -> colors.tagChipContainer
        },
        border = if (!isPinned && enabled) BorderStroke(1.dp, colors.dialogBorder) else null,
        modifier = modifier.size(30.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "Unpin note" else "Pin note to plan",
                tint = when {
                    !enabled -> colors.disabledIcon
                    isPinned -> colors.primaryButtonContent
                    else -> colors.textMuted
                },
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// --- Preview ---

@Composable
private fun NotePinButtonPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            NotePinButton(isPinned = true, onClick = {})
            NotePinButton(isPinned = false, onClick = {})
            NotePinButton(isPinned = false, enabled = false, onClick = {})
        }
    }
}

@Preview(showBackground = true, name = "NotePinButton - Dark")
@Composable
private fun NotePinButtonDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        NotePinButtonPreviewContent()
    }
}

@Preview(showBackground = true, name = "NotePinButton - Light")
@Composable
private fun NotePinButtonLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        NotePinButtonPreviewContent()
    }
}

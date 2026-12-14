package com.boulderingapp.ui.screens.training.shared.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Chip tagu trasy boulderowej z przyciskiem usunięcia "×"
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

// --- Preview ---

@Composable
private fun RemovableTagChipPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            RemovableTagChip(tag = "slab", onRemove = {})
            RemovableTagChip(tag = "overhang", onRemove = {})
        }
    }
}

@Preview(showBackground = true, name = "RemovableTagChip - Dark")
@Composable
private fun RemovableTagChipDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        RemovableTagChipPreviewContent()
    }
}

@Preview(showBackground = true, name = "RemovableTagChip - Light")
@Composable
private fun RemovableTagChipLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        RemovableTagChipPreviewContent()
    }
}

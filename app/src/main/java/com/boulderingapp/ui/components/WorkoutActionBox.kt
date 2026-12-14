package com.boulderingapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

/**
 * Reużywalny kontener-przycisk o rozmiarze karty treningowej (np. "Go to workout" na HomeScreen).
 */
@Composable
fun WorkoutActionBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = BoulderingTheme.colors.cardContainer,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            content = content
        )
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun WorkoutActionBoxDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        WorkoutActionBox(onClick = {})
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun WorkoutActionBoxLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        WorkoutActionBox(onClick = {})
    }
}

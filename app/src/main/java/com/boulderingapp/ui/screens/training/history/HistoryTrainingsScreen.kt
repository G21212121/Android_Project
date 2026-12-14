package com.boulderingapp.ui.screens.training.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.boulderingapp.ui.components.ComingSoonScreen
import com.boulderingapp.ui.theme.BoulderingAppTheme

@Composable
fun HistoryTrainingsScreen(
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ComingSoonScreen(
        title = "History Trainings",
        subtitle = "Training history is coming soon.",
        onSettingsClick = onSettingsClick,
        modifier = modifier
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun HistoryTrainingsScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        HistoryTrainingsScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun HistoryTrainingsScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        HistoryTrainingsScreen()
    }
}

package com.boulderingapp.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.boulderingapp.ui.components.ComingSoonScreen
import com.boulderingapp.ui.theme.BoulderingAppTheme

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ComingSoonScreen(
        title = "Home",
        subtitle = "Home screen is coming soon.",
        onSettingsClick = onSettingsClick,
        modifier = modifier
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun HomeScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        HomeScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun HomeScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        HomeScreen()
    }
}

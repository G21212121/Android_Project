package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.theme.BackgroundAnimationFps
import com.boulderingapp.ui.theme.BoulderingTheme

@Stable
class SettingsState(
    initialDarkTheme: Boolean = true,
    initialAnimationFps: BackgroundAnimationFps = BackgroundAnimationFps.FPS_60
) {
    var isVisible by mutableStateOf(false)
        private set

    var isDarkTheme by mutableStateOf(initialDarkTheme)
        private set

    var animationFps by mutableStateOf(initialAnimationFps)
        private set

    fun open() {
        isVisible = true
    }

    fun dismiss() {
        isVisible = false
    }

    fun toggleTheme() {
        isDarkTheme = !isDarkTheme
        // TODO: Zapisz wybór motywu lokalnie w DataStore
    }

    fun updateAnimationFps(fps: BackgroundAnimationFps) {
        animationFps = fps
        // TODO: Zapisz ustawienie animacji tła lokalnie w DataStore
    }
}

@Composable
fun rememberSettingsState(
    initialDarkTheme: Boolean = true,
    initialAnimationFps: BackgroundAnimationFps = BackgroundAnimationFps.FPS_60
): SettingsState = remember {
    SettingsState(
        initialDarkTheme = initialDarkTheme,
        initialAnimationFps = initialAnimationFps
    )
}

// Funkcja wyświetlająca popout Settings na całą aplikację.
@Composable
fun SettingsHost(
    state: SettingsState,
    onChangePasswordClick: () -> Unit,
    onLogout: () -> Unit
) {
    if (state.isVisible) {
        SettingsDialog(
            isDarkTheme = state.isDarkTheme,
            animationFps = state.animationFps,
            onDismiss = state::dismiss,
            onToggleTheme = state::toggleTheme,
            onAnimationFpsSelected = state::updateAnimationFps,
            onChangePasswordClick = onChangePasswordClick,
            onLogOutClick = {
                state.dismiss()
                // TODO: FirebaseAuth.getInstance().signOut()
                onLogout()
            }
        )
    }
}

// Gotowy pasek z ikoną zębatki (zakłada, że rodzic / Scaffold obsługuje insety systemowe).
@Composable
fun SettingsTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        IconButton(onClick = onSettingsClick) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Settings",
                tint = BoulderingTheme.colors.textMuted,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

    fun applyPersisted(
        isDarkTheme: Boolean,
        animationFps: BackgroundAnimationFps
    ) {
        this.isDarkTheme = isDarkTheme
        this.animationFps = animationFps
    }

    fun toggleTheme(): Boolean {
        val next = !isDarkTheme
        isDarkTheme = next
        return next
    }

    fun updateAnimationFps(fps: BackgroundAnimationFps) {
        animationFps = fps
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
    onLogout: () -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit = {},
    onAnimationFpsChanged: (BackgroundAnimationFps) -> Unit = {}
) {
    if (state.isVisible) {
        SettingsDialog(
            isDarkTheme = state.isDarkTheme,
            animationFps = state.animationFps,
            onDismiss = state::dismiss,
            onToggleTheme = {
                val next = state.toggleTheme()
                onDarkThemeChanged(next)
            },
            onAnimationFpsSelected = { fps ->
                state.updateAnimationFps(fps)
                onAnimationFpsChanged(fps)
            },
            onChangePasswordClick = onChangePasswordClick,
            onLogOutClick = {
                state.dismiss()
                onLogout()
            }
        )
    }
}

// Gotowy pasek z opcjonalnym wyśrodkowanym tytułem i ikoną zębatki po prawej
// (zakłada, że rodzic / Scaffold obsługuje insety systemowe).
@Composable
fun SettingsTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = BoulderingTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 52.dp)
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Settings",
                tint = BoulderingTheme.colors.textMuted,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

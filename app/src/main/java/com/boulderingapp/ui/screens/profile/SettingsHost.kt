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
import com.boulderingapp.ui.components.TopSuccessBanner
import com.boulderingapp.ui.theme.BoulderingTheme

@Stable
class SettingsState(
    initialDarkTheme: Boolean = true,
    initialVolume: Float = 0.75f
) {
    var isVisible by mutableStateOf(false)
        private set

    var isDarkTheme by mutableStateOf(initialDarkTheme)
        private set

    var volume by mutableFloatStateOf(initialVolume)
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

    fun updateVolume(newVolume: Float) {
        volume = newVolume
        // TODO: Zapisz głośność w DataStore / zaktualizuj AudioManager
    }
}

@Composable
fun rememberSettingsState(
    initialDarkTheme: Boolean = true,
    initialVolume: Float = 0.75f
): SettingsState = remember {
    SettingsState(
        initialDarkTheme = initialDarkTheme,
        initialVolume = initialVolume
    )
}


 // funkcja wyświetlająca popout Settings na całą aplikacją.

@Composable
fun SettingsHost(
    state: SettingsState,
    onLogout: () -> Unit
) {
    var showChangePassword by remember { mutableStateOf(false) }
    var showPasswordSuccess by remember { mutableStateOf(false) }

    if (state.isVisible) {
        SettingsDialog(
            isDarkTheme = state.isDarkTheme,
            volume = state.volume,
            onDismiss = state::dismiss,
            onToggleTheme = state::toggleTheme,
            onVolumeChange = state::updateVolume,
            onChangePasswordClick = { showChangePassword = true },
            onLogOutClick = {
                state.dismiss()
                // TODO: FirebaseAuth.getInstance().signOut()
                onLogout()
            }
        )
    }

    if (showChangePassword) {
        ChangePasswordOverlay(
            onNavigateBack = { showChangePassword = false },
            onPasswordChanged = { oldPassword, newPassword ->
                // TODO: Zweryfikować oldPassword i zaktualizować hasło w backendzie / FirebaseAuth
                showChangePassword = false
                showPasswordSuccess = true
            }
        )
    }

    TopSuccessBanner(
        visible = showPasswordSuccess,
        message = "Your password was changed successfully",
        onDismiss = { showPasswordSuccess = false }
    )
}


 //  gotowy pasek z ikoną zębatki.

@Composable
fun SettingsTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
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

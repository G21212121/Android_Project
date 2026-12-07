package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.components.TopSuccessBanner
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.utils.PasswordValidator

@Stable
class ChangePasswordState {
    var isVisible by mutableStateOf(false)
        private set

    var isSuccessBannerVisible by mutableStateOf(false)
        private set

    fun open() {
        isVisible = true
    }

    fun dismiss() {
        isVisible = false
    }

    fun onPasswordChanged() {
        dismiss()
        showSuccessBanner()
    }

    fun showSuccessBanner() {
        isSuccessBannerVisible = true
    }

    fun dismissSuccessBanner() {
        isSuccessBannerVisible = false
    }
}

@Composable
fun rememberChangePasswordState(): ChangePasswordState = remember { ChangePasswordState() }

@Composable
fun ChangePasswordHost(
    state: ChangePasswordState,
    onPasswordChanged: (oldPassword: String, newPassword: String) -> Unit = { _, _ -> }
) {
    if (state.isVisible) {
        ChangePasswordOverlay(
            onNavigateBack = state::dismiss,
            onPasswordChanged = { oldPassword, newPassword ->
                onPasswordChanged(oldPassword, newPassword)
                state.onPasswordChanged()
            }
        )
    }

    TopSuccessBanner(
        visible = state.isSuccessBannerVisible,
        message = "Your password was changed successfully",
        onDismiss = state::dismissSuccessBanner
    )
}

/*
  Pełnoekranowa nakładka — wyświetla ChangePasswordScreen nad bieżącym ekranem/popupem,
  dzięki czemu zamknięcie (Back) wraca dokładnie do poprzedniego widoku z nadal otwartym popupem.
 */
@Composable
fun ChangePasswordOverlay(
    onNavigateBack: () -> Unit,
    onPasswordChanged: (oldPassword: String, newPassword: String) -> Unit
) {
    Dialog(
        onDismissRequest = onNavigateBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        ChangePasswordScreen(
            onNavigateBack = onNavigateBack,
            onConfirmClick = onPasswordChanged
        )
    }
}

@Composable
fun ChangePasswordScreen(
    onNavigateBack: () -> Unit = {},
    onConfirmClick: (oldPassword: String, newPassword: String) -> Unit = { _, _ -> }
) {
    val colors = BoulderingTheme.colors
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Górny przycisk Back
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onNavigateBack() }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Change Password",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your current password and choose a new one, if you forgot you password please logout and reset it.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textHint
            )

            Spacer(modifier = Modifier.height(32.dp))

            DarkPasswordField(
                value = oldPassword,
                onValueChange = {
                    oldPassword = it
                    errorMessage = null
                },
                placeholder = "Old Password"
            )

            Spacer(modifier = Modifier.height(16.dp))

            DarkPasswordField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    errorMessage = null
                },
                placeholder = "New Password"
            )

            Spacer(modifier = Modifier.height(16.dp))

            DarkPasswordField(
                value = confirmNewPassword,
                onValueChange = {
                    confirmNewPassword = it
                    errorMessage = null
                },
                placeholder = "Confirm New Password"
            )

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    color = colors.errorText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    val error = PasswordValidator.validateChangePassword(
                        oldPassword = oldPassword,
                        newPassword = newPassword,
                        confirmNewPassword = confirmNewPassword
                    )
                    if (error != null) {
                        errorMessage = error
                    } else {
                        errorMessage = null
                        onConfirmClick(oldPassword, newPassword)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = BoulderingButtonDefaults.primaryActionColors()
            ) {
                Text(
                    text = "CHANGE PASSWORD",
                    style = BoulderingTheme.textStyles.actionButtonLarge
                )
            }
        }
    }
}

@Composable
private fun DarkPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    val colors = BoulderingTheme.colors
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = colors.textHint) },
        singleLine = true,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            Text(
                text = if (passwordVisible) "Hide" else "Show",
                color = colors.textHint,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .clickable { passwordVisible = !passwordVisible }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        },
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedContainerColor = colors.dialogContainer,
            unfocusedContainerColor = colors.dialogContainer,
            focusedBorderColor = colors.primaryButtonContainer,
            unfocusedBorderColor = colors.dialogBorder,
            cursorColor = colors.textPrimary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChangePasswordScreenPreview() {
    BoulderingAppTheme {
        ChangePasswordScreen()
    }
}

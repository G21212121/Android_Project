package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.repository.AuthResult
import com.boulderingapp.ui.screens.profile.components.AccountActionOverlayHost
import com.boulderingapp.ui.screens.profile.components.AccountActionState
import com.boulderingapp.ui.screens.profile.components.AccountCredentialOverlay
import com.boulderingapp.ui.screens.profile.components.AccountCredentialScreenLayout
import com.boulderingapp.ui.screens.profile.components.AccountOutlinedField
import com.boulderingapp.ui.screens.profile.components.rememberAccountActionState
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.utils.PasswordValidator
import kotlinx.coroutines.launch

typealias ChangePasswordState = AccountActionState

@Composable
fun rememberChangePasswordState(): ChangePasswordState = rememberAccountActionState()

@Composable
fun ChangePasswordHost(
    state: ChangePasswordState,
    onPasswordSubmit: suspend (oldPassword: String, newPassword: String) -> AuthResult = { _, _ -> AuthResult.Success }
) {
    val scope = rememberCoroutineScope()

    AccountActionOverlayHost(
        state = state,
        successMessage = "Your password was changed successfully"
    ) { onDismiss, onCompleted ->
        ChangePasswordScreen(
            externalError = state.errorMessage,
            onClearExternalError = state::clearError,
            onNavigateBack = onDismiss,
            onConfirmClick = { oldPassword, newPassword ->
                scope.launch {
                    when (val result = onPasswordSubmit(oldPassword, newPassword)) {
                        is AuthResult.Success -> onCompleted()
                        is AuthResult.Error -> state.showError(result.message)
                    }
                }
            }
        )
    }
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
    AccountCredentialOverlay(onNavigateBack = onNavigateBack) {
        ChangePasswordScreen(
            onNavigateBack = onNavigateBack,
            onConfirmClick = onPasswordChanged
        )
    }
}

@Composable
fun ChangePasswordScreen(
    onNavigateBack: () -> Unit = {},
    onConfirmClick: (oldPassword: String, newPassword: String) -> Unit = { _, _ -> },
    externalError: String? = null,
    onClearExternalError: () -> Unit = {}
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AccountCredentialScreenLayout(
        title = "Change Password",
        subtitle = "Enter your current password and choose a new one, if you forgot you password please logout and reset it.",
        submitButtonText = "CHANGE PASSWORD",
        errorMessage = errorMessage ?: externalError,
        onNavigateBack = onNavigateBack,
        onSubmitClick = {
            val error = PasswordValidator.validateChangePassword(
                oldPassword = oldPassword,
                newPassword = newPassword,
                confirmNewPassword = confirmNewPassword
            )
            if (error != null) {
                errorMessage = error
            } else {
                errorMessage = null
                onClearExternalError()
                onConfirmClick(oldPassword, newPassword)
            }
        }
    ) {
        AccountOutlinedField(
            value = oldPassword,
            onValueChange = {
                oldPassword = it
                errorMessage = null
                onClearExternalError()
            },
            placeholder = "Old Password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        AccountOutlinedField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                errorMessage = null
                onClearExternalError()
            },
            placeholder = "New Password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        AccountOutlinedField(
            value = confirmNewPassword,
            onValueChange = {
                confirmNewPassword = it
                errorMessage = null
                onClearExternalError()
            },
            placeholder = "Confirm New Password",
            isPassword = true
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChangePasswordScreenPreview() {
    BoulderingAppTheme {
        ChangePasswordScreen()
    }
}

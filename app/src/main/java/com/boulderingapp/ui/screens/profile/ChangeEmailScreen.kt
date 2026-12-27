package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.domain.repository.AuthResult
import com.boulderingapp.ui.screens.profile.components.AccountActionOverlayHost
import com.boulderingapp.ui.screens.profile.components.AccountActionState
import com.boulderingapp.ui.screens.profile.components.AccountCredentialScreenLayout
import com.boulderingapp.ui.screens.profile.components.AccountOutlinedField
import com.boulderingapp.ui.screens.profile.components.rememberAccountActionState
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.utils.PasswordValidator
import kotlinx.coroutines.launch

typealias ChangeEmailState = AccountActionState

@Composable
fun rememberChangeEmailState(): ChangeEmailState = rememberAccountActionState()

@Composable
fun ChangeEmailHost(
    state: ChangeEmailState,
    onEmailSubmit: suspend (newEmail: String, currentPassword: String) -> AuthResult = { _, _ -> AuthResult.Success }
) {
    val scope = rememberCoroutineScope()

    AccountActionOverlayHost(
        state = state,
        successMessage = "Your email was changed successfully"
    ) { onDismiss, onCompleted ->
        ChangeEmailScreen(
            externalError = state.errorMessage,
            onClearExternalError = state::clearError,
            onNavigateBack = onDismiss,
            onConfirmClick = { newEmail, currentPassword ->
                scope.launch {
                    when (val result = onEmailSubmit(newEmail, currentPassword)) {
                        is AuthResult.Success -> onCompleted()
                        is AuthResult.Error -> state.showError(result.message)
                    }
                }
            }
        )
    }
}

@Composable
fun ChangeEmailScreen(
    onNavigateBack: () -> Unit = {},
    onConfirmClick: (newEmail: String, currentPassword: String) -> Unit = { _, _ -> },
    externalError: String? = null,
    onClearExternalError: () -> Unit = {}
) {
    var newEmail by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pendingConfirmedEmail by remember { mutableStateOf<String?>(null) }

    AccountCredentialScreenLayout(
        title = "Change Email",
        subtitle = "Enter your new email address and confirm the change with your current password.",
        submitButtonText = "CHANGE EMAIL",
        errorMessage = errorMessage ?: externalError,
        onNavigateBack = onNavigateBack,
        onSubmitClick = {
            val error = PasswordValidator.validateChangeEmail(
                newEmail = newEmail,
                currentPassword = currentPassword
            )
            if (error != null) {
                errorMessage = error
            } else {
                errorMessage = null
                onClearExternalError()
                pendingConfirmedEmail = newEmail.trim()
            }
        }
    ) {
        AccountOutlinedField(
            value = newEmail,
            onValueChange = {
                newEmail = it
                errorMessage = null
                onClearExternalError()
            },
            placeholder = "New Email",
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        AccountOutlinedField(
            value = currentPassword,
            onValueChange = {
                currentPassword = it
                errorMessage = null
                onClearExternalError()
            },
            placeholder = "Current Password",
            isPassword = true
        )
    }

    pendingConfirmedEmail?.let { emailToConfirm ->
        ConfirmEmailChangeDialog(
            newEmail = emailToConfirm,
            onDismiss = { pendingConfirmedEmail = null },
            onConfirm = {
                pendingConfirmedEmail = null
                onConfirmClick(emailToConfirm, currentPassword)
            }
        )
    }
}

@Composable
private fun ConfirmEmailChangeDialog(
    newEmail: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Confirm Email Change",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Are you sure you want to change your email to:",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = newEmail,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = BoulderingButtonDefaults.secondaryActionColors()
                    ) {
                        Text(
                            text = "CANCEL",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = BoulderingButtonDefaults.primaryActionColors()
                    ) {
                        Text(
                            text = "CONFIRM",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun ChangeEmailScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ChangeEmailScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun ChangeEmailScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ChangeEmailScreen()
    }
}

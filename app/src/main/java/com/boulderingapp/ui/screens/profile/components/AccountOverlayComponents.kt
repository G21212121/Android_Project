package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.components.TopSuccessBanner
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

@Stable
class AccountActionState {
    var isVisible by mutableStateOf(false)
        private set

    var isSuccessBannerVisible by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun open() {
        errorMessage = null
        isVisible = true
    }

    fun dismiss() {
        errorMessage = null
        isVisible = false
    }

    fun showError(message: String) {
        errorMessage = message
    }

    fun clearError() {
        errorMessage = null
    }

    fun complete() {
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
fun rememberAccountActionState(): AccountActionState = remember { AccountActionState() }

@Composable
fun AccountActionOverlayHost(
    state: AccountActionState,
    successMessage: String,
    overlayContent: @Composable (onDismiss: () -> Unit, onCompleted: () -> Unit) -> Unit
) {
    if (state.isVisible) {
        AccountCredentialOverlay(onNavigateBack = state::dismiss) {
            overlayContent(state::dismiss, state::complete)
        }
    }

    TopSuccessBanner(
        visible = state.isSuccessBannerVisible,
        message = successMessage,
        onDismiss = state::dismissSuccessBanner
    )
}

@Composable
fun AccountCredentialOverlay(
    onNavigateBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onNavigateBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        content()
    }
}

@Composable
fun AccountCredentialScreenLayout(
    title: String,
    subtitle: String,
    submitButtonText: String,
    errorMessage: String?,
    onNavigateBack: () -> Unit,
    onSubmitClick: () -> Unit,
    fields: @Composable ColumnScope.() -> Unit
) {
    val colors = BoulderingTheme.colors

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
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textHint
            )

            Spacer(modifier = Modifier.height(32.dp))

            fields()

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
                onClick = onSubmitClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = BoulderingButtonDefaults.primaryActionColors()
            ) {
                Text(
                    text = submitButtonText,
                    style = BoulderingTheme.textStyles.actionButtonLarge
                )
            }
        }
    }
}

@Composable
fun AccountOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text
) {
    val colors = BoulderingTheme.colors
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = colors.textHint) },
        singleLine = true,
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailingIcon = if (isPassword) {
            {
                Text(
                    text = if (passwordVisible) "Hide" else "Show",
                    color = colors.textHint,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clickable { passwordVisible = !passwordVisible }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        } else {
            null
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

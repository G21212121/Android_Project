package com.boulderingapp.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.auth.components.CustomButton
import com.boulderingapp.ui.screens.auth.components.CustomTextField
import com.boulderingapp.ui.screens.auth.components.HeaderLogo
import com.boulderingapp.ui.screens.auth.components.OutlinedAuthText
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.utils.PasswordValidator

//Ekran resetu halsa:
@Composable
fun ResetPasswordScreen(
    onNavigateBack: () -> Unit = {},
    onResetPasswordClick: (String) -> Unit = { _ -> },
    externalError: String? = null,
    onClearExternalError: () -> Unit = {}
) {
    var new_password by remember { mutableStateOf("") }
    var confirm_new_password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val colors = BoulderingTheme.colors

    AppBackground(waveColors = colors.authWave) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            HeaderLogo()

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedAuthText(
                text = "Password Reset",
                style = MaterialTheme.typography.headlineMedium,
                textColor = colors.authAccent
            )

            Spacer(modifier = Modifier.height(32.dp))

            CustomTextField(
                value = new_password,
                onValueChange = {
                    new_password = it
                    errorMessage = null
                    onClearExternalError()
                },
                placeholder = "New Password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = confirm_new_password,
                onValueChange = {
                    confirm_new_password = it
                    errorMessage = null
                    onClearExternalError()
                },
                placeholder = "Confirm New Password",
                isPassword = true
            )

            (errorMessage ?: externalError)?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedAuthText(
                    text = error,
                    textColor = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            CustomButton(
                text = "Change Password",
                onClick = {
                    val error = PasswordValidator.validate(new_password, confirm_new_password)

                    if (error != null) {
                        errorMessage = error
                    } else {
                        errorMessage = null
                        onResetPasswordClick(new_password)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(
                text = "Back",
                onClick = onNavigateBack
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResetPasswordScreenPreview() {
    BoulderingAppTheme {
        ResetPasswordScreen()
    }
}

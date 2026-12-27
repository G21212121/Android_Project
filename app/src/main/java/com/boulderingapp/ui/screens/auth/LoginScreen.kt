package com.boulderingapp.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

// Ekran logowania:
@Composable
fun LoginScreen(
    onNavigateToStart: () -> Unit = {},
    onLoginClick: (String, String) -> Unit = { _, _ -> },
    onNavigateToRegister: () -> Unit = {},
    onNavigateToForgotPassword: () -> Unit = {},
    externalError: String? = null,
    onClearExternalError: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Box(modifier = Modifier.clickable { onNavigateToStart() }) {
                HeaderLogo()
            }

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedAuthText(
                text = "Log In",
                style = MaterialTheme.typography.headlineMedium,
                textColor = colors.authAccent,
                modifier = Modifier.padding(bottom = 30.dp)
            )

            CustomTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                    onClearExternalError()
                },
                placeholder = "Email",
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                    onClearExternalError()
                },
                placeholder = "Password",
                isPassword = true,
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedAuthText(
                text = "Forgot the password",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.clickable { onNavigateToForgotPassword() }
            )

            (errorMessage ?: externalError)?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedAuthText(
                    text = error,
                    textColor = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            CustomButton(
                text = "Login",
                onClick = {
                    val error = PasswordValidator.validateLogin(email, password)

                    if (error != null) {
                        errorMessage = error
                    } else {
                        errorMessage = null
                        onLoginClick(email, password)
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedAuthText(
                text = "Don't have an account",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    BoulderingAppTheme {
        LoginScreen()
    }
}

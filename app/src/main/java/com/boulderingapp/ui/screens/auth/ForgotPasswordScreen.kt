package com.boulderingapp.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

//Ekran sprawdzeniu maila do resetu halsa:
@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit = {},
    onSendCodeClick: (String) -> Unit = {},
    onNavigateToResetPassword: () -> Unit = {},
    onResetPasswordClick: (String, String) -> Unit = { _, _ -> }
) {
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var isCodeSent by remember { mutableStateOf(false) }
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
                textColor = colors.authBodyText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your email address to receive a code to reset your password.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.authBodyText
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Email address",
                    modifier = Modifier
                        .weight(0.6f)
                        .heightIn(min = 52.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                CustomButton(
                    text = if (isCodeSent) "Send again" else "Send code",
                    onClick = {
                        isCodeSent = true
                        onSendCodeClick(email)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(0.4f)
                        .heightIn(min = 52.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = code,
                onValueChange = { code = it },
                placeholder = "Code",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            CustomButton(
                text = "Create new password",
                onClick = onNavigateToResetPassword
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
fun ForgotPasswordScreenPreview() {
    BoulderingAppTheme {
        ForgotPasswordScreen()
    }
}

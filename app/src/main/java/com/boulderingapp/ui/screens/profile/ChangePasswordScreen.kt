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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.utils.PasswordValidator

private val FieldBg = Color(0xFF2B2B2B)
private val FieldBorder = Color(0xFF555555)
private val PrimaryButtonGrey = Color(0xFFE0E0E0)
private val PrimaryButtonText = Color(0xFF1A1A1A)
private val MutedHint = Color(0xFFA0A0A0)
private val ErrorRed = Color(0xFFFF5252)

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
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AppBackground(
        darkColor = Color(0xFF191818),
        medColor = Color(0xFF1C1D1E),
        lightColor = Color(0xFF212326),
        bgColor = Color(0xFF000000)
    ) {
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
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Change Password",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your current password and choose a new one, if you forgot you password please logout and reset it.",
                fontSize = 14.sp,
                color = MutedHint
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
                    color = ErrorRed,
                    fontSize = 13.sp,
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryButtonGrey,
                    contentColor = PrimaryButtonText
                )
            ) {
                Text(
                    text = "CHANGE PASSWORD",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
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
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = MutedHint) },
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
                color = MutedHint,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { passwordVisible = !passwordVisible }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        },
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,
            focusedBorderColor = PrimaryButtonGrey,
            unfocusedBorderColor = FieldBorder,
            cursorColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChangePasswordScreenPreview() {
    ChangePasswordScreen()
}
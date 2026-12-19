package com.boulderingapp.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.screens.auth.components.CustomButton
import com.boulderingapp.ui.screens.auth.components.HeaderLogo
import com.boulderingapp.ui.screens.auth.components.OutlinedAuthText
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

//Ekran Startowy
@Composable
fun StartingScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    val colors = BoulderingTheme.colors

    AppBackground(waveColors = colors.authWave) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(40.dp))

            HeaderLogo()

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedAuthText(
                text = "Bouldering\nTraining App",
                style = MaterialTheme.typography.displaySmall,
                textColor = colors.authAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 60.dp)
            )

            CustomButton(text = "Login", onClick = onNavigateToLogin)

            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(text = "Register", onClick = onNavigateToRegister)

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedAuthText(
                text = "for new users only",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// Funkcja podglądu do testowania w edytorze
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StartingScreenPreview() {
    BoulderingAppTheme {
        StartingScreen()
    }
}

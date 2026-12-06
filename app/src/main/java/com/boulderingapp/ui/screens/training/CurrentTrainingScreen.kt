package com.boulderingapp.ui.screens.training

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme


// Nagłówek treningów:
@Composable
private fun TrainingHeader(
    title: String,
    formattedTime: String,
    onCloseClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.dangerContainer, CircleShape)
                        .clickable(onClick = onCloseClick)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close training",
                        tint = colors.textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .border(1.dp, colors.divider, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}


@Composable
fun CurrentTrainingScreen(
    uiState: CurrentTrainingUiState,
    onCloseClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Surface(
                color = colors.cardContainer,          // Dark: #262728 (94% alpha), Light: biały (94%)
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    TrainingHeader(
                        title = uiState.session?.title.orEmpty(),
                        formattedTime = uiState.formattedTime,
                        onCloseClick = onCloseClick
                    )

                }
            }
        }
    }
}


private fun sampleTrainingUiState() = CurrentTrainingUiState(
    session = FakeTrainingRepository.createInitialActiveSession(),
    elapsedSeconds = 4139L, // 1 : 08 : 59
    expandedRouteId = "route-4",
    isLoading = false
)

@Preview(showBackground = true, showSystemUi = true, name = "Dark")
@Composable
private fun CurrentTrainingScreenDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CurrentTrainingScreen(
            uiState = sampleTrainingUiState()
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun CurrentTrainingScreenLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CurrentTrainingScreen(
            uiState = sampleTrainingUiState()
        )
    }
}
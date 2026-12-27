package com.boulderingapp.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

private data class BottomNavTab(
    val route: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val contentDescription: String
)

private val BottomNavTabs = listOf(
    BottomNavTab(
        route = Screen.HistoryTrainings.route,
        icon = Icons.Outlined.CalendarMonth,
        selectedIcon = Icons.Filled.CalendarMonth,
        contentDescription = "History Trainings"
    ),
    BottomNavTab(
        route = Screen.CurrentTraining.route,
        icon = Icons.Filled.FitnessCenter,
        selectedIcon = Icons.Filled.FitnessCenter,
        contentDescription = "Workout"
    ),
    BottomNavTab(
        route = Screen.Home.route,
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
        contentDescription = "Home"
    ),
    BottomNavTab(
        route = Screen.Profile.route,
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
        contentDescription = "Profile"
    )
)

@Composable
fun AppBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    hasActiveTraining: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        color = colors.navBarContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTabs.forEach { tab ->
                val isSelected = currentRoute == tab.route
                NavCircleButton(
                    icon = if (isSelected) tab.selectedIcon else tab.icon,
                    contentDescription = tab.contentDescription,
                    containerColor = if (isSelected) colors.primaryButtonContainer else colors.navItemContainer,
                    iconColor = if (isSelected) colors.primaryButtonContent else colors.navItemIcon,
                    borderColor = if (isSelected) Color.Transparent else colors.navItemBorder,
                    selected = isSelected,
                    showActiveIndicator = hasActiveTraining && tab.route == Screen.CurrentTraining.route,
                    onClick = { onNavigate(tab.route) }
                )
            }
        }
    }
}

@Composable
private fun NavCircleButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconColor: Color,
    borderColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    showActiveIndicator: Boolean = false
) {
    val border = if (borderColor != Color.Transparent) {
        BorderStroke(1.dp, borderColor)
    } else {
        null
    }

    Box(modifier = Modifier.size(44.dp)) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            border = border,
            shadowElevation = if (selected) 3.dp else 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .semantics { this.selected = selected }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (showActiveIndicator) {
            BlinkingActiveDot(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = (-1).dp)
            )
        }
    }
}

// Mała zielona kropka migająca co 1 sekundę (500ms wygaszania + 500ms rozjaśniania) przy aktywnym treningu
@Composable
private fun BlinkingActiveDot(modifier: Modifier = Modifier) {
    val colors = BoulderingTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "activeTrainingBlink")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "activeTrainingDotAlpha"
    )

    Box(
        modifier = modifier
            .size(12.dp)
            .graphicsLayer { alpha = dotAlpha }
            .clip(CircleShape)
            .background(colors.sendTopBadge)
            .border(1.5.dp, colors.navBarContainer, CircleShape)
    )
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun AppBottomNavBarDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        AppBottomNavBar(
            currentRoute = Screen.Home.route,
            onNavigate = {},
            hasActiveTraining = true
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun AppBottomNavBarLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        AppBottomNavBar(
            currentRoute = Screen.Profile.route,
            onNavigate = {},
            hasActiveTraining = true
        )
    }
}

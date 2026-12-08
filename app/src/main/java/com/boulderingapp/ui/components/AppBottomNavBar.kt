package com.boulderingapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    val contentDescription: String
)

private val BottomNavTabs = listOf(
    BottomNavTab(
        route = Screen.HistoryTrainings.route,
        icon = Icons.Outlined.CalendarMonth,
        contentDescription = "History Trainings"
    ),
    BottomNavTab(
        route = Screen.CurrentTraining.route,
        icon = Icons.Default.FitnessCenter,
        contentDescription = "Current Training"
    ),
    BottomNavTab(
        route = Screen.Home.route,
        icon = Icons.Outlined.Home,
        contentDescription = "Home"
    ),
    BottomNavTab(
        route = Screen.Profile.route,
        icon = Icons.Outlined.Person,
        contentDescription = "Profile"
    )
)

@Composable
fun AppBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onAddClick: () -> Unit = {},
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTabs.forEach { tab ->
                NavCircleButton(
                    icon = tab.icon,
                    contentDescription = tab.contentDescription,
                    containerColor = colors.navItemContainer,
                    iconColor = colors.navItemIcon,
                    borderColor = colors.navItemBorder,
                    selected = currentRoute == tab.route,
                    onClick = { onNavigate(tab.route) }
                )
            }

            NavCircleButton(
                icon = Icons.Default.Add,
                contentDescription = "Add",
                containerColor = colors.navAddContainer,
                iconColor = colors.navAddIcon,
                borderColor = Color.Transparent,
                selected = false,
                onClick = onAddClick
            )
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
    onClick: () -> Unit
) {
    val border = if (borderColor != Color.Transparent) {
        BorderStroke(1.dp, borderColor)
    } else {
        null
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        border = border,
        modifier = Modifier
            .size(44.dp)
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
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun AppBottomNavBarDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        AppBottomNavBar(
            currentRoute = Screen.Profile.route,
            onNavigate = {}
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun AppBottomNavBarLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        AppBottomNavBar(
            currentRoute = Screen.Profile.route,
            onNavigate = {}
        )
    }
}

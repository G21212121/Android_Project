package com.boulderingapp.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import com.boulderingapp.R
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.ui.components.AppBackground
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onPeriodSelected: (TimePeriod) -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {}
) {
    val colors = BoulderingTheme.colors

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = bottomBar,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 240.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Górny pasek z zębatką po prawej stronie
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = colors.textMuted,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                // 1. Karta profilu (Avatar + odznaka stopnia + nazwa + EDIT PROFILE)
                item {
                    ProfileHeaderCard(
                        username = uiState.username,
                        avatarUrl = uiState.avatarUrl,
                        highestGrade = uiState.highestGrade?.label ?: "-",
                        onEditProfileClick = onEditProfileClick
                    )
                }

                // 2. Piramida stopni (pionowe słupki)
                item {
                    GradePyramidCard(
                        items = uiState.gradePyramid,
                        isLoading = uiState.isLoading
                    )
                }

                // 3. Sekcja Total (rozwijana lista + Top i Flash)
                item {
                    StatsSectionCard(
                        selectedPeriod = uiState.selectedPeriod,
                        topCount = uiState.topCount,
                        flashCount = uiState.flashCount,
                        onPeriodSelected = onPeriodSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    username: String,
    avatarUrl: String?,
    highestGrade: String,
    onEditProfileClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardContainer)
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar z nachodzącą od dołu czerwoną pigułką ze stopniem
        Box(
            modifier = Modifier.padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
                    .background(colors.avatarRing),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "User Avatar",
                    placeholder = painterResource(id = R.drawable.default_avatar),
                    error = painterResource(id = R.drawable.default_avatar),
                    fallback = painterResource(id = R.drawable.default_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                )
            }

            if (highestGrade.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp),
                    color = colors.gradeBadgeContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = highestGrade,
                        color = colors.gradeBadgeContent,
                        style = BoulderingTheme.textStyles.gradeBadge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = username,
            color = colors.textUsername,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onEditProfileClick,
            shape = RoundedCornerShape(8.dp),
            colors = BoulderingButtonDefaults.surfaceActionColors(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = "EDIT PROFILE",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun GradePyramidCard(
    items: List<GradePyramidItem>,
    isLoading: Boolean
) {
    val colors = BoulderingTheme.colors
    val maxCount = remember(items) { (items.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1) }
    val maxBarHeight = 165.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardContainer)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Grade Pyramid",
            color = colors.textPrimary,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxBarHeight + 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.pyramidBar)
            }
        } else if (items.isEmpty()) {
            Text(
                text = "No climbs recorded for this period.",
                color = colors.textMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            // Pionowe słupki + czerwone pigułki z liczbami
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxBarHeight + 28.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                items.forEach { item ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (item.count > 0) {
                            Box(
                                modifier = Modifier
                                    .background(colors.gradeBadgeContainer, CircleShape)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.count.toString(),
                                    color = colors.gradeBadgeContent,
                                    style = BoulderingTheme.textStyles.pyramidCountBadge,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            val heightFraction = (item.count.toFloat() / maxCount.toFloat())
                                .coerceIn(0.04f, 1f)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(maxBarHeight * heightFraction)
                                    .background(
                                        color = colors.pyramidBar,
                                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                    )
                            )
                        }
                    }
                }
            }

            // Linia bazowa wykresu
            HorizontalDivider(
                thickness = 1.5.dp,
                color = colors.divider
            )

            // Etykiety stopni pod osią
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEach { item ->
                    Text(
                        text = item.grade.label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        color = colors.textSecondary,
                        style = BoulderingTheme.textStyles.pyramidAxisLabel,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsSectionCard(
    selectedPeriod: TimePeriod,
    topCount: Int,
    flashCount: Int,
    onPeriodSelected: (TimePeriod) -> Unit
) {
    val colors = BoulderingTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardContainer)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // Rozwijany przycisk wyboru okresu ("Total")
        Column {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.innerSurface)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedPeriod.label,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(24.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select period",
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box {
                if (expanded) {
                    Popup(
                        alignment = Alignment.TopStart,
                        onDismissRequest = { expanded = false },
                        properties = PopupProperties(focusable = true)
                    ) {
                        Surface(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .width(150.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = colors.popupContainer,
                            shadowElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                TimePeriod.entries.forEach { period ->
                                    Text(
                                        text = period.label,
                                        color = colors.textPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                expanded = false
                                                onPeriodSelected(period)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Wewnętrzny boks ze statystykami Top i Flash
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.innerSurface,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Top: $topCount",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Flash: $flashCount",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    BoulderingAppTheme {
        ProfileScreen(
            uiState = ProfileUiState(
                username = "Profile name",
                avatarUrl = null,
                highestGrade = ClimbGrade.G6B,
                selectedPeriod = TimePeriod.TOTAL,
                topCount = 303,
                flashCount = 147,
                gradePyramid = listOf(
                    GradePyramidItem(ClimbGrade.G4C, 3),
                    GradePyramidItem(ClimbGrade.G5A, 16),
                    GradePyramidItem(ClimbGrade.G5A_PLUS, 8),
                    GradePyramidItem(ClimbGrade.G5B, 24),
                    GradePyramidItem(ClimbGrade.G5B_PLUS, 12),
                    GradePyramidItem(ClimbGrade.G5C, 29),
                    GradePyramidItem(ClimbGrade.G5C_PLUS, 43),
                    GradePyramidItem(ClimbGrade.G6A, 51),
                    GradePyramidItem(ClimbGrade.G6A_PLUS, 29),
                    GradePyramidItem(ClimbGrade.G6B, 9),
                    GradePyramidItem(ClimbGrade.G6B_PLUS, 0)
                ),
                isLoading = false
            ),
            onPeriodSelected = {},
            onEditProfileClick = {},
            onSettingsClick = {}
        )
    }
}

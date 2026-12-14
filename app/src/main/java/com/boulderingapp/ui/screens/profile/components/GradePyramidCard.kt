package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun GradePyramidCard(
    items: List<GradePyramidItem>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val maxCount = remember(items) { (items.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1) }
    val maxBarHeight = 165.dp

    Column(
        modifier = modifier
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

private fun samplePyramidItems() = listOf(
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
)

@Preview(showBackground = true, name = "Dark")
@Composable
private fun GradePyramidCardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        GradePyramidCard(items = samplePyramidItems(), isLoading = false)
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun GradePyramidCardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        GradePyramidCard(items = samplePyramidItems(), isLoading = false)
    }
}

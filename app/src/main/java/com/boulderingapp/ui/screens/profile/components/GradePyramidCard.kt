package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.boulderingapp.data.repository.FakeProfileRepository
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

private const val DEFAULT_VISIBLE_GRADE_COUNT = 11
private val MIN_BAR_SLOT_WIDTH = 30.dp

@Composable
fun GradePyramidCard(
    items: List<GradePyramidItem>,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    defaultStartGrade: ClimbGrade = ClimbGrade.G4C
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
            val defaultStartIndex = remember(items.map { it.grade }, defaultStartGrade) {
                items.indexOfFirst { it.grade == defaultStartGrade }.coerceAtLeast(0)
            }
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = defaultStartIndex)

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val visibleCount = minOf(items.size, DEFAULT_VISIBLE_GRADE_COUNT).coerceAtLeast(1)
                val slotWidth = (maxWidth / visibleCount).coerceAtLeast(MIN_BAR_SLOT_WIDTH)

                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = items,
                        key = { it.grade.name }
                    ) { item ->
                        Column(
                            modifier = Modifier.width(slotWidth),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Pionowy słupek + pigułka z liczbą (w stałej wysokości dla równej osi)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(maxBarHeight + 28.dp)
                                    .padding(horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (item.count > 0) {
                                    Box(
                                        modifier = Modifier
                                            .background(colors.gradeBadgeContainer, CircleShape)
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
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

                            // Ciągła linia bazowa wykresu (bez przerw między kolumnami)
                            HorizontalDivider(
                                thickness = 1.5.dp,
                                color = colors.divider
                            )

                            // Etykieta stopnia pod osią
                            Text(
                                text = item.grade.label,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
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
    }
}

private fun samplePyramidItems(): List<GradePyramidItem> =
    FakeProfileRepository.createSampleStats(TimePeriod.TOTAL).gradePyramid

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

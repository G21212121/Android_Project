package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun StatsSectionCard(
    selectedPeriod: TimePeriod,
    topCount: Int,
    flashCount: Int,
    onPeriodSelected: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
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

@Preview(showBackground = true, name = "Dark")
@Composable
private fun StatsSectionCardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        StatsSectionCard(
            selectedPeriod = TimePeriod.TOTAL,
            topCount = 303,
            flashCount = 147,
            onPeriodSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun StatsSectionCardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        StatsSectionCard(
            selectedPeriod = TimePeriod.TOTAL,
            topCount = 303,
            flashCount = 147,
            onPeriodSelected = {}
        )
    }
}

package com.boulderingapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val WEEKDAY_LABELS = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")

@Composable
fun WeeksStreakBanner(
    weeksStreak: Int,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Weeks Streak:",
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 46.dp, minHeight = 46.dp)
                    .clip(CircleShape)
                    .background(colors.pyramidBar)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = weeksStreak.toString(),
                    color = colors.gradeBadgeContent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun WorkoutCalendar(
    displayedMonth: YearMonth,
    workoutGradesByDate: Map<LocalDate, ClimbGrade>,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    selectedDate: LocalDate? = null,
    onDateSelected: (LocalDate) -> Unit = {},
    today: LocalDate = LocalDate.now()
) {
    val colors = BoulderingTheme.colors
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var yearMenuExpanded by remember { mutableStateOf(false) }

    val availableYears = remember(workoutGradesByDate, today, displayedMonth) {
        val minYear = minOf(
            today.year - 5,
            displayedMonth.year,
            workoutGradesByDate.keys.minOfOrNull { it.year } ?: today.year
        )
        val maxYear = maxOf(
            today.year + 1,
            displayedMonth.year,
            workoutGradesByDate.keys.maxOfOrNull { it.year } ?: today.year
        )
        (minYear..maxYear).toList()
    }

    val leadingEmptyCells = displayedMonth.atDay(1).dayOfWeek.value % 7
    val daysInMonth = displayedMonth.lengthOfMonth()
    val totalCells = ((leadingEmptyCells + daysInMonth + 6) / 7) * 7
    val weekCount = totalCells / 7

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 340.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            // Nagłówek kalendarza: <  [Month v]  [Year v]  >
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onMonthChange(displayedMonth.minusMonths(1)) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = colors.textSecondary
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.05f)) {
                        CalendarDropdownPill(
                            label = displayedMonth.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                            onClick = { monthMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = monthMenuExpanded,
                            onDismissRequest = { monthMenuExpanded = false },
                            containerColor = colors.popupContainer
                        ) {
                            Month.entries.forEach { month ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    onClick = {
                                        monthMenuExpanded = false
                                        onMonthChange(displayedMonth.withMonth(month.value))
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(0.95f)) {
                        CalendarDropdownPill(
                            label = displayedMonth.year.toString(),
                            onClick = { yearMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = yearMenuExpanded,
                            onDismissRequest = { yearMenuExpanded = false },
                            containerColor = colors.popupContainer
                        ) {
                            availableYears.forEach { year ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = year.toString(),
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    onClick = {
                                        yearMenuExpanded = false
                                        onMonthChange(displayedMonth.withYear(year))
                                    }
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { onMonthChange(displayedMonth.plusMonths(1)) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dni tygodnia: Su Mo Tu We Th Fr Sa
            Row(modifier = Modifier.fillMaxWidth()) {
                WEEKDAY_LABELS.forEach { label ->
                    Text(
                        text = label,
                        textAlign = TextAlign.Center,
                        color = colors.textHint,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Siatka dni miesiąca
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (week in 0 until weekCount) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (dayOfWeek in 0 until 7) {
                            val cellIndex = week * 7 + dayOfWeek
                            when {
                                cellIndex < leadingEmptyCells -> {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    )
                                }

                                cellIndex >= leadingEmptyCells + daysInMonth -> {
                                    val nextMonthDay = cellIndex - (leadingEmptyCells + daysInMonth) + 1
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    ) {
                                        Text(
                                            text = nextMonthDay.toString(),
                                            color = colors.disabledIcon,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                else -> {
                                    val dayNumber = cellIndex - leadingEmptyCells + 1
                                    val date = displayedMonth.atDay(dayNumber)
                                    CalendarDayCell(
                                        dayNumber = dayNumber,
                                        grade = workoutGradesByDate[date],
                                        isSelected = date == selectedDate,
                                        isToday = date == today,
                                        onClick = { onDateSelected(date) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDropdownPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.heightIn(min = 38.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Text(
                text = label,
                color = colors.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                softWrap = false
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    grade: ClimbGrade?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val cellBg = when {
        isSelected -> colors.primaryButtonContainer
        isToday -> colors.innerSurface
        else -> Color.Transparent
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 40.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(cellBg)
            .clickable(onClick = onClick)
    ) {
        if (grade != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .sizeIn(maxWidth = 34.dp, maxHeight = 34.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(colors.pyramidBar)
            ) {
                Text(
                    text = grade.label,
                    color = colors.gradeBadgeContent,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    softWrap = false
                )
            }
        } else {
            Text(
                text = dayNumber.toString(),
                color = if (isSelected) colors.primaryButtonContent else colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun sampleCalendarPreviewGrades(): Map<LocalDate, ClimbGrade> {
    val month = YearMonth.of(2025, 9)
    return mapOf(
        month.atDay(3) to ClimbGrade.G5C,
        month.atDay(5) to ClimbGrade.G5A,
        month.atDay(9) to ClimbGrade.G6A_PLUS,
        month.atDay(12) to ClimbGrade.G5C_PLUS
    )
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun WorkoutCalendarDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            WeeksStreakBanner(weeksStreak = 257)
            WorkoutCalendar(
                displayedMonth = YearMonth.of(2025, 9),
                workoutGradesByDate = sampleCalendarPreviewGrades(),
                selectedDate = LocalDate.of(2025, 9, 13),
                today = LocalDate.of(2025, 9, 10),
                onMonthChange = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun WorkoutCalendarLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            WeeksStreakBanner(weeksStreak = 257)
            WorkoutCalendar(
                displayedMonth = YearMonth.of(2025, 9),
                workoutGradesByDate = sampleCalendarPreviewGrades(),
                selectedDate = LocalDate.of(2025, 9, 13),
                today = LocalDate.of(2025, 9, 10),
                onMonthChange = {}
            )
        }
    }
}

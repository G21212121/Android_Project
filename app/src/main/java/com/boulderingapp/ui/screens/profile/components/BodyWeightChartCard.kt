package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.data.repository.FakeProfileRepository
import com.boulderingapp.domain.model.BodyWeightChartRange
import com.boulderingapp.domain.model.BodyWeightEntry
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

private val CHART_HEIGHT = 176.dp
private val X_AXIS_HEIGHT = 24.dp
private val Y_AXIS_WIDTH = 44.dp
private val CANVAS_HORIZONTAL_PADDING = 14.dp
private val CANVAS_TOP_PADDING = 14.dp
private val CANVAS_BOTTOM_PADDING = 10.dp

private val DAY_MONTH_FORMATTER = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val MONTH_YEAR_FORMATTER = DateTimeFormatter.ofPattern("MMM ''yy", Locale.ENGLISH)
private val FULL_DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

@Composable
fun BodyWeightChartCard(
    entries: List<BodyWeightEntry>,
    currentBodyWeightKg: Float?,
    selectedRange: BodyWeightChartRange,
    onRangeSelected: (BodyWeightChartRange) -> Unit,
    onLogBodyWeight: (Float) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now()
) {
    val colors = BoulderingTheme.colors
    var isLogDialogOpen by remember { mutableStateOf(false) }
    var selectedEntry by remember(selectedRange, entries) { mutableStateOf<BodyWeightEntry?>(null) }

    // Bierzemy tylko wpisy <= today (brak przyszłości) posortowane chronologicznie
    val validEntries = remember(entries, today) {
        entries.filter { !it.date.isAfter(today) }.sortedBy { it.date }
    }

    val latestWeight = currentBodyWeightKg ?: validEntries.lastOrNull()?.weightKg

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.cardContainer)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // 1. Nagłówek: tytuł + bieżąca waga + przycisk "+ Log"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Body Weight",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = latestWeight?.let { "Current: ${formatKg(it)} kg" } ?: "Not logged yet",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                onClick = { isLogDialogOpen = true },
                shape = RoundedCornerShape(10.dp),
                color = colors.primaryButtonContainer
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Log body weight",
                        tint = colors.primaryButtonContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Log BW",
                        color = colors.primaryButtonContent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Zakresy czasu: 1M / 3M / 1Y / ALL
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            BodyWeightChartRange.entries.forEach { range ->
                val isSelected = range == selectedRange
                Surface(
                    onClick = { onRangeSelected(range) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = range.label,
                        color = if (isSelected) colors.primaryButtonContent else colors.textSecondary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (validEntries.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.innerSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 28.dp)
                ) {
                    Text(
                        text = "No body weight logs yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "Tap \"+ Log BW\" above or set your weight in Edit Profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            ScrollableBodyWeightPlot(
                entries = validEntries,
                selectedRange = selectedRange,
                today = today,
                selectedEntry = selectedEntry,
                onSelectEntry = { clicked ->
                    selectedEntry = if (selectedEntry == clicked) null else clicked
                }
            )
        }
    }

    if (isLogDialogOpen) {
        LogBodyWeightDialog(
            initialWeightKg = latestWeight,
            onDismiss = { isLogDialogOpen = false },
            onSave = { weight ->
                isLogDialogOpen = false
                onLogBodyWeight(weight)
            }
        )
    }
}

@Composable
private fun ScrollableBodyWeightPlot(
    entries: List<BodyWeightEntry>,
    selectedRange: BodyWeightChartRange,
    today: LocalDate,
    selectedEntry: BodyWeightEntry?,
    onSelectEntry: (BodyWeightEntry?) -> Unit
) {
    val colors = BoulderingTheme.colors
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // Stabilna skala osi Y dla wszystkich wpisów, żeby linia nie podskakiwała podczas przewijania w poziomie
    val (yMin, yMax) = remember(entries) {
        val rawMin = entries.minOf { it.weightKg }
        val rawMax = entries.maxOf { it.weightKg }
        val minBound = floor(rawMin - 1f).coerceAtLeast(0f)
        val maxBound = ceil(rawMax + 1f).coerceAtLeast(minBound + 2f)
        minBound to maxBound
    }
    val yMid = (yMin + yMax) / 2f

    // Oś czasu: prawy brzeg jest ZAWSZE zablokowany na 'today' (nie można przewinąć w przyszłość)
    val earliestDate = entries.first().date
    val visibleDaysLong = remember(selectedRange, earliestDate, today) {
        selectedRange.visibleDays?.toLong()
            ?: ChronoUnit.DAYS.between(earliestDate, today).coerceAtLeast(7L)
    }
    val timelineStartDate = remember(earliestDate, today, visibleDaysLong) {
        val minStart = today.minusDays(visibleDaysLong)
        if (earliestDate.isBefore(minStart)) earliestDate else minStart
    }
    val totalDays = remember(timelineStartDate, today) {
        ChronoUnit.DAYS.between(timelineStartDate, today).coerceAtLeast(1L)
    }

    val scrollState = rememberScrollState()

    // Po pierwszym layoucie oraz po zmianie zakresu (1M / 3M / 1Y / ALL) ustawiamy wykres na prawym końcu (= dzisiaj)
    LaunchedEffect(selectedRange, totalDays, scrollState.maxValue) {
        if (scrollState.maxValue < Int.MAX_VALUE) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    // Wewnętrzna część wykresu (stała oś Y po lewej + przewijany poziomo Canvas po prawej)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val plotViewportWidth = (maxWidth - Y_AXIS_WIDTH).coerceAtLeast(120.dp)
        val usableViewportWidth = (plotViewportWidth - CANVAS_HORIZONTAL_PADDING * 2).coerceAtLeast(80.dp)
        val dpPerDay = usableViewportWidth / visibleDaysLong.toFloat()
        val canvasWidth = if (selectedRange == BodyWeightChartRange.ALL) {
            plotViewportWidth
        } else {
            (dpPerDay * totalDays.toFloat() + CANVAS_HORIZONTAL_PADDING * 2)
                .coerceAtLeast(plotViewportWidth)
        }

        val horizontalPaddingPx = with(density) { CANVAS_HORIZONTAL_PADDING.toPx() }
        val plotViewportWidthPx = with(density) { plotViewportWidth.toPx() }
        val canvasWidthPx = with(density) { canvasWidth.toPx() }
        val pxPerDay = ((canvasWidthPx - horizontalPaddingPx * 2f) / totalDays.toFloat())
            .coerceAtLeast(0.01f)

        // Dynamicznie obliczane widoczne okno dat podczas przewijania w lewo/prawo
        val visibleWindow by remember(
            scrollState,
            timelineStartDate,
            today,
            totalDays,
            pxPerDay,
            horizontalPaddingPx,
            plotViewportWidthPx
        ) {
            derivedStateOf {
                val startOffset = ((scrollState.value - horizontalPaddingPx) / pxPerDay)
                    .toLong()
                    .coerceIn(0L, totalDays)
                val endOffset = ((scrollState.value + plotViewportWidthPx - horizontalPaddingPx) / pxPerDay)
                    .toLong()
                    .coerceIn(startOffset, totalDays)
                timelineStartDate.plusDays(startOffset) to timelineStartDate.plusDays(endOffset)
            }
        }

        val visibleEntries = remember(entries, visibleWindow) {
            val (start, end) = visibleWindow
            entries.filter { !it.date.isBefore(start) && !it.date.isAfter(end) }
        }

        val windowDelta = remember(visibleEntries) {
            if (visibleEntries.size >= 2) {
                visibleEntries.last().weightKg - visibleEntries.first().weightKg
            } else {
                null
            }
        }

        val ticks = remember(timelineStartDate, today, selectedRange) {
            buildDateTicks(timelineStartDate, today, selectedRange)
        }

        val axisLabelStyle = BoulderingTheme.textStyles.pyramidAxisLabel.copy(
            color = colors.textMuted
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            // Pasek widocznego przedziału dat + wybrany punkt (po tapnięciu) lub delta w oknie
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                val windowText = "${visibleWindow.first.format(DAY_MONTH_FORMATTER)} – ${visibleWindow.second.format(FULL_DATE_FORMATTER)}"
                Text(
                    text = windowText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val badgeText = when {
                    selectedEntry != null -> "${selectedEntry.date.format(DAY_MONTH_FORMATTER)}: ${formatKg(selectedEntry.weightKg)} kg"
                    windowDelta != null -> formatDeltaKg(windowDelta)
                    else -> null
                }

                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.innerSurface
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedEntry != null) colors.textPrimary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Właściwy wykres: przypięta oś Y po lewej + przewijany Canvas po prawej
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CHART_HEIGHT + X_AXIS_HEIGHT)
            ) {
                // Stała oś Y (kg)
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .width(Y_AXIS_WIDTH)
                        .height(CHART_HEIGHT)
                        .padding(
                            top = CANVAS_TOP_PADDING - 6.dp,
                            bottom = CANVAS_BOTTOM_PADDING - 4.dp,
                            end = 6.dp
                        )
                ) {
                    Text(
                        text = "${formatKg(yMax)}",
                        style = BoulderingTheme.textStyles.pyramidAxisLabel,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                    Text(
                        text = "${formatKg(yMid)}",
                        style = BoulderingTheme.textStyles.pyramidAxisLabel,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                    Text(
                        text = "${formatKg(yMin)}",
                        style = BoulderingTheme.textStyles.pyramidAxisLabel,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }

                // Przewijany poziomo wykres (prawy brzeg = dzisiaj, brak przewijania w przyszłość)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(scrollState)
                ) {
                    val lineColor = colors.pyramidBar
                    val gridColor = colors.divider.copy(alpha = 0.55f)
                    val baselineColor = colors.divider
                    val dotRingColor = colors.cardContainer
                    val selectedGuideColor = colors.textMuted.copy(alpha = 0.5f)
                    val tapThresholdPx = with(density) { 28.dp.toPx() }
                    val topPadPx = with(density) { CANVAS_TOP_PADDING.toPx() }
                    val bottomPadPx = with(density) { CANVAS_BOTTOM_PADDING.toPx() }
                    val chartHeightPx = with(density) { CHART_HEIGHT.toPx() }

                    Canvas(
                        modifier = Modifier
                            .width(canvasWidth)
                            .height(CHART_HEIGHT + X_AXIS_HEIGHT)
                            .pointerInput(entries, timelineStartDate, pxPerDay, horizontalPaddingPx) {
                                detectTapGestures { tapOffset ->
                                    val nearest = entries.minByOrNull { entry ->
                                        val days = ChronoUnit.DAYS.between(timelineStartDate, entry.date)
                                        val entryX = horizontalPaddingPx + days * pxPerDay
                                        abs(entryX - tapOffset.x)
                                    }
                                    if (nearest != null) {
                                        val days = ChronoUnit.DAYS.between(timelineStartDate, nearest.date)
                                        val entryX = horizontalPaddingPx + days * pxPerDay
                                        if (abs(entryX - tapOffset.x) <= tapThresholdPx) {
                                            onSelectEntry(nearest)
                                        } else {
                                            onSelectEntry(null)
                                        }
                                    }
                                }
                            }
                    ) {
                        val plotTop = topPadPx
                        val plotBottom = chartHeightPx - bottomPadPx
                        val plotSpanY = (plotBottom - plotTop).coerceAtLeast(1f)
                        val plotMid = (plotTop + plotBottom) / 2f
                        val yRange = (yMax - yMin).coerceAtLeast(0.1f)

                        fun xForDate(date: LocalDate): Float {
                            val days = ChronoUnit.DAYS.between(timelineStartDate, date)
                            return horizontalPaddingPx + days * pxPerDay
                        }

                        fun yForWeight(weightKg: Float): Float {
                            val fraction = ((weightKg - yMin) / yRange).coerceIn(0f, 1f)
                            return plotBottom - fraction * plotSpanY
                        }

                        // Poziome linie pomocnicze (góra, środek, dół)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, plotTop),
                            end = Offset(size.width, plotTop),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, plotMid),
                            end = Offset(size.width, plotMid),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = baselineColor,
                            start = Offset(0f, plotBottom),
                            end = Offset(size.width, plotBottom),
                            strokeWidth = 1.5.dp.toPx()
                        )

                        val points = entries.map { entry ->
                            entry to Offset(xForDate(entry.date), yForWeight(entry.weightKg))
                        }

                        // Gradientowe wypełnienie i linia trendu
                        if (points.size >= 2) {
                            val linePath = Path().apply {
                                points.forEachIndexed { index, (_, pt) ->
                                    if (index == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                }
                            }
                            val fillPath = Path().apply {
                                addPath(linePath)
                                lineTo(points.last().second.x, plotBottom)
                                lineTo(points.first().second.x, plotBottom)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        lineColor.copy(alpha = 0.24f),
                                        Color.Transparent
                                    ),
                                    startY = plotTop,
                                    endY = plotBottom
                                )
                            )

                            drawPath(
                                path = linePath,
                                color = lineColor,
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Pionowa prowadnica dla wybranego punktu
                        selectedEntry?.let { picked ->
                            val pickedX = xForDate(picked.date)
                            drawLine(
                                color = selectedGuideColor,
                                start = Offset(pickedX, plotTop),
                                end = Offset(pickedX, plotBottom),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Kropki dla zapisanych pomiarów
                        points.forEach { (entry, pt) ->
                            val isPicked = entry == selectedEntry
                            val outerRadius = if (isPicked) 6.5.dp.toPx() else 4.dp.toPx()
                            val innerRadius = if (isPicked) 4.dp.toPx() else 2.5.dp.toPx()

                            drawCircle(
                                color = dotRingColor,
                                radius = outerRadius,
                                center = pt
                            )
                            drawCircle(
                                color = lineColor,
                                radius = innerRadius,
                                center = pt
                            )
                        }

                        // Etykiety dat na osi X (z zabezpieczeniem przed nachodzeniem na siebie)
                        var lastLabelRightX = Float.NEGATIVE_INFINITY
                        val minGapPx = 10.dp.toPx()
                        val labelTopY = plotBottom + 6.dp.toPx()

                        ticks.forEach { (tickDate, label) ->
                            val measured = textMeasurer.measure(text = label, style = axisLabelStyle)
                            val centerX = xForDate(tickDate)
                            val leftX = (centerX - measured.size.width / 2f)
                                .coerceIn(0f, (size.width - measured.size.width).coerceAtLeast(0f))
                            if (leftX >= lastLabelRightX + minGapPx) {
                                drawText(
                                    textLayoutResult = measured,
                                    topLeft = Offset(leftX, labelTopY)
                                )
                                lastLabelRightX = leftX + measured.size.width
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stopka z podsumowaniem Min / Avg / Max dla widocznego fragmentu wykresu
            val summarySource = if (visibleEntries.isNotEmpty()) visibleEntries else entries
            val minVal = summarySource.minOf { it.weightKg }
            val maxVal = summarySource.maxOf { it.weightKg }
            val avgVal = summarySource.map { it.weightKg.toDouble() }.average().toFloat()

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.innerSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    BwStatColumn(label = "Min", value = "${formatKg(minVal)} kg")
                    BwStatColumn(label = "Avg", value = "${formatKg(avgVal)} kg")
                    BwStatColumn(label = "Max", value = "${formatKg(maxVal)} kg")
                }
            }
        }
    }
}

@Composable
private fun BwStatColumn(
    label: String,
    value: String
) {
    val colors = BoulderingTheme.colors

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun LogBodyWeightDialog(
    initialWeightKg: Float?,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    val colors = BoulderingTheme.colors
    var inputText by remember(initialWeightKg) {
        mutableStateOf(initialWeightKg?.let { formatKg(it) }.orEmpty())
    }
    val parsedWeight = inputText.trim().replace(',', '.').toFloatOrNull()
    val canSave = parsedWeight != null && parsedWeight in 20f..250f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Log Body Weight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )

                Text(
                    text = "Saves today's measurement (20–250 kg). If logged again today, it updates today's entry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { input ->
                        val normalized = input.replace(',', '.')
                        if (normalized.isEmpty() || normalized.matches(Regex("^\\d{0,3}(\\.\\d?)?$"))) {
                            inputText = normalized
                        }
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "e.g. 70.5",
                            color = colors.textHint,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    suffix = {
                        Text(
                            text = "kg",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (canSave && parsedWeight != null) {
                                onSave(parsedWeight)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.dialogContainer,
                        unfocusedContainerColor = colors.dialogContainer,
                        focusedBorderColor = colors.primaryButtonContainer,
                        unfocusedBorderColor = colors.dialogBorder,
                        cursorColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = BoulderingButtonDefaults.secondaryActionColors(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "CANCEL", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = { if (canSave && parsedWeight != null) onSave(parsedWeight) },
                        enabled = canSave,
                        colors = BoulderingButtonDefaults.primaryActionColors(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "SAVE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

private fun buildDateTicks(
    startDate: LocalDate,
    endDate: LocalDate,
    range: BodyWeightChartRange
): List<Pair<LocalDate, String>> {
    val result = mutableListOf<Pair<LocalDate, String>>()
    when (range) {
        BodyWeightChartRange.ONE_MONTH -> {
            // Co 7 dni licząc wstecz od dzisiaj, żeby dzisiaj zawsze miało czytelną etykietę
            var current = endDate
            while (!current.isBefore(startDate)) {
                result.add(current to current.format(DAY_MONTH_FORMATTER))
                current = current.minusDays(7)
            }
            result.reverse()
        }

        BodyWeightChartRange.THREE_MONTHS -> {
            // 1. i 15. dzień miesiąca
            var current = startDate.withDayOfMonth(1)
            while (!current.isAfter(endDate)) {
                if (!current.isBefore(startDate)) {
                    result.add(current to current.format(DAY_MONTH_FORMATTER))
                }
                val mid = current.withDayOfMonth(15)
                if (!mid.isBefore(startDate) && !mid.isAfter(endDate)) {
                    result.add(mid to mid.format(DAY_MONTH_FORMATTER))
                }
                current = current.plusMonths(1)
            }
            if (result.lastOrNull()?.first != endDate) {
                result.add(endDate to endDate.format(DAY_MONTH_FORMATTER))
            }
        }

        BodyWeightChartRange.ONE_YEAR -> {
            // Co 2 miesiące (1. dzień miesiąca)
            var current = startDate.withDayOfMonth(1)
            while (!current.isAfter(endDate)) {
                if (!current.isBefore(startDate)) {
                    result.add(current to current.format(MONTH_YEAR_FORMATTER))
                }
                current = current.plusMonths(2)
            }
            if (result.lastOrNull()?.first != endDate) {
                result.add(endDate to endDate.format(MONTH_YEAR_FORMATTER))
            }
        }

        BodyWeightChartRange.ALL -> {
            val totalDays = ChronoUnit.DAYS.between(startDate, endDate).coerceAtLeast(1L)
            val formatter = if (totalDays > 120L) MONTH_YEAR_FORMATTER else DAY_MONTH_FORMATTER
            val steps = 3
            for (i in 0..steps) {
                val date = startDate.plusDays((totalDays * i) / steps)
                result.add(date to date.format(formatter))
            }
        }
    }
    return result
}

private fun formatKg(value: Float): String =
    if (abs(value - value.toInt()) < 0.05f) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }

private fun formatDeltaKg(delta: Float): String {
    val absFormatted = String.format(Locale.US, "%.1f", abs(delta))
    return when {
        delta > 0.05f -> "+$absFormatted kg"
        delta < -0.05f -> "-$absFormatted kg"
        else -> "0.0 kg"
    }
}

@Preview(showBackground = true, name = "Dark - 1M")
@Composable
private fun BodyWeightChartCardDarkPreview() {
    val today = LocalDate.of(2026, 12, 27)
    BoulderingAppTheme(darkTheme = true) {
        BodyWeightChartCard(
            entries = FakeProfileRepository.createSampleBodyWeightHistory(today),
            currentBodyWeightKg = 70.0f,
            selectedRange = BodyWeightChartRange.ONE_MONTH,
            onRangeSelected = {},
            onLogBodyWeight = {},
            today = today
        )
    }
}

@Preview(showBackground = true, name = "Light - ALL")
@Composable
private fun BodyWeightChartCardLightPreview() {
    val today = LocalDate.of(2026, 12, 27)
    BoulderingAppTheme(darkTheme = false) {
        BodyWeightChartCard(
            entries = FakeProfileRepository.createSampleBodyWeightHistory(today),
            currentBodyWeightKg = 70.0f,
            selectedRange = BodyWeightChartRange.ALL,
            onRangeSelected = {},
            onLogBodyWeight = {},
            today = today
        )
    }
}

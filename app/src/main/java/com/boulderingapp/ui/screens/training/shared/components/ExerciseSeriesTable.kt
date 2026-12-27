package com.boulderingapp.ui.screens.training.shared.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.ui.theme.BoulderingTheme

// Wspólna tabelka serii (Series | Reps / Time (s) | Weight / BW ± kg) używana przez karty Exercise i Hangboard
@Composable
fun ExerciseSeriesTable(
    seriesList: List<ExerciseSeries>,
    metricType: ExerciseMetricType,
    onSeriesChange: (ExerciseSeries) -> Unit = {},
    usesBodyWeight: Boolean = false,
    showDeleteRowButton: Boolean = false,
    showCompletionToggle: Boolean = false,
    readOnly: Boolean = false,
    onDeleteSeriesClick: (seriesId: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val canDeleteRow = showDeleteRowButton && !readOnly
    val canToggleCompletion = showCompletionToggle && !readOnly && !canDeleteRow

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Series",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = metricType.columnLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (usesBodyWeight) "BW ± kg" else "Weight",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            if (canDeleteRow) {
                Spacer(modifier = Modifier.width(30.dp))
            } else if (canToggleCompletion) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(34.dp)
                )
            }
        }

        seriesList.forEach { row ->
            ExerciseSeriesInputRow(
                series = row,
                metricType = metricType,
                usesBodyWeight = usesBodyWeight,
                showDeleteRowButton = canDeleteRow,
                showCompletionToggle = canToggleCompletion,
                readOnly = readOnly,
                onSeriesChange = onSeriesChange,
                onDeleteClick = { onDeleteSeriesClick(row.id) }
            )
        }
    }
}

@Composable
private fun ExerciseSeriesInputRow(
    series: ExerciseSeries,
    metricType: ExerciseMetricType,
    usesBodyWeight: Boolean,
    showDeleteRowButton: Boolean,
    showCompletionToggle: Boolean,
    readOnly: Boolean,
    onSeriesChange: (ExerciseSeries) -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    var seriesText by remember(series.id, series.seriesCount) {
        mutableStateOf(series.seriesCount.toString())
    }
    val metricValue = when (metricType) {
        ExerciseMetricType.REPS -> series.reps
        ExerciseMetricType.TIME -> series.durationSeconds
    }
    var metricText by remember(series.id, metricType, metricValue) {
        mutableStateOf(metricValue.toString())
    }
    var weightText by remember(series.id, series.weightKg, usesBodyWeight) {
        mutableStateOf(formatWeightValue(series.weightKg, usesBodyWeight))
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        SeriesInputCell(
            value = seriesText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }.take(3)
                seriesText = filtered
                filtered.toIntOrNull()?.takeIf { it > 0 }?.let { parsed ->
                    onSeriesChange(series.copy(seriesCount = parsed))
                }
            },
            keyboardType = KeyboardType.Number,
            readOnly = readOnly,
            modifier = Modifier.weight(1f)
        )

        SeriesInputCell(
            value = metricText,
            onValueChange = { input ->
                val maxDigits = if (metricType == ExerciseMetricType.TIME) 4 else 3
                val filtered = input.filter { it.isDigit() }.take(maxDigits)
                metricText = filtered
                filtered.toIntOrNull()?.takeIf { it > 0 }?.let { parsed ->
                    val updated = when (metricType) {
                        ExerciseMetricType.REPS -> series.copy(reps = parsed)
                        ExerciseMetricType.TIME -> series.copy(durationSeconds = parsed)
                    }
                    onSeriesChange(updated)
                }
            },
            suffix = if (metricType == ExerciseMetricType.TIME) " s" else null,
            keyboardType = KeyboardType.Number,
            readOnly = readOnly,
            modifier = Modifier.weight(1f)
        )

        SeriesInputCell(
            value = weightText,
            onValueChange = { input ->
                val normalized = input.replace(',', '.')
                val pattern = if (usesBodyWeight) {
                    Regex("^[+-]?\\d{0,3}(\\.\\d{0,2})?$")
                } else {
                    Regex("^\\d{0,3}(\\.\\d{0,2})?$")
                }
                val isValid = normalized.isEmpty() || normalized.matches(pattern)
                if (isValid) {
                    weightText = normalized
                    if (normalized.isEmpty()) {
                        onSeriesChange(series.copy(weightKg = null))
                    } else if (normalized != "-" && normalized != "+") {
                        normalized.toFloatOrNull()?.let { parsed ->
                            onSeriesChange(series.copy(weightKg = parsed))
                        }
                    }
                }
            },
            suffix = " kg",
            placeholder = if (usesBodyWeight) "BW" else "0",
            keyboardType = KeyboardType.Number,
            readOnly = readOnly,
            modifier = Modifier.weight(1f)
        )

        if (showDeleteRowButton) {
            Surface(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(6.dp),
                color = colors.dangerContainer,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove series row",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else if (showCompletionToggle) {
            Surface(
                onClick = { onSeriesChange(series.copy(isCompleted = !series.isCompleted)) },
                shape = RoundedCornerShape(6.dp),
                color = if (series.isCompleted) colors.sendTopBadge else colors.tagChipContainer,
                border = if (series.isCompleted) null else BorderStroke(1.dp, colors.dialogBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (series.isCompleted) "Mark set incomplete" else "Mark set completed",
                        tint = if (series.isCompleted) colors.sendBadgeContent else colors.textHint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeriesInputCell(
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    suffix: String? = null,
    placeholder: String? = null
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colors.tagChipContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.height(34.dp)
    ) {
        if (readOnly) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp)
            ) {
                if (value.isEmpty() && placeholder != null) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textHint
                    )
                } else {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                    if (suffix != null && value.isNotEmpty()) {
                        Text(
                            text = suffix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted
                        )
                    }
                }
            }
        } else {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(colors.textPrimary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxSize(),
                decorationBox = { innerTextField ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            if (value.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textHint
                                )
                            }
                            innerTextField()
                        }
                        if (suffix != null && value.isNotEmpty()) {
                            Text(
                                text = suffix,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            )
        }
    }
}

private fun formatWeightValue(weightKg: Float?, usesBodyWeight: Boolean): String {
    if (weightKg == null) return ""
    if (usesBodyWeight && weightKg == 0f) return ""
    val number = if (weightKg % 1f == 0f) weightKg.toInt().toString() else weightKg.toString()
    return if (usesBodyWeight && weightKg > 0f) "+$number" else number
}

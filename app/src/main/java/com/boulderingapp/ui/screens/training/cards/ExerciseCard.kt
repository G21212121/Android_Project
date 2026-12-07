package com.boulderingapp.ui.screens.training.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.ui.screens.training.components.EditCircleBtn
import com.boulderingapp.ui.screens.training.components.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta pojedynczego ćwiczenia (np. WARM UP: Exercise nr. 1 / Exercise nr. 2)
@Composable
fun ExerciseCard(
    exercise: Exercise,
    onEditClick: () -> Unit,
    onAddSeriesClick: () -> Unit,
    onSeriesChange: (ExerciseSeries) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            // Nagłówek karty: nazwa ćwiczenia + przycisk edycji
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                EditCircleBtn(
                    onClick = onEditClick,
                    contentDescription = "Edit ${exercise.name}"
                )
            }

            // Opcjonalna przypięta notatka (wyświetlana tylko gdy istnieje)
            exercise.note?.takeIf { it.isNotBlank() }?.let { note ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "Note: $note",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.primaryButtonContainer,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = "Pinned note",
                                    tint = colors.primaryButtonContent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tabelka serii: Series | Reps | Weight (klikalne pola input)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        text = "Reps",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Weight",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }

                exercise.series.forEach { row ->
                    ExerciseSeriesInputRow(
                        series = row,
                        onSeriesChange = onSeriesChange
                    )
                }
            }

            // Dolny przycisk "+ Add series"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallAddPillBtn(
                    text = "+ Add series",
                    onClick = onAddSeriesClick
                )
            }
        }
    }
}

@Composable
private fun ExerciseSeriesInputRow(
    series: ExerciseSeries,
    onSeriesChange: (ExerciseSeries) -> Unit
) {
    var seriesText by remember(series.id, series.seriesCount) {
        mutableStateOf(series.seriesCount.toString())
    }
    var repsText by remember(series.id, series.reps) {
        mutableStateOf(series.reps.toString())
    }
    var weightText by remember(series.id, series.weightKg) {
        mutableStateOf(formatWeightValue(series.weightKg))
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Kolumna: Series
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
            modifier = Modifier.weight(1f)
        )

        // Kolumna: Reps
        SeriesInputCell(
            value = repsText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }.take(3)
                repsText = filtered
                filtered.toIntOrNull()?.takeIf { it > 0 }?.let { parsed ->
                    onSeriesChange(series.copy(reps = parsed))
                }
            },
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )

        // Kolumna: Weight (np. "15 kg" lub pusty -> "BW")
        SeriesInputCell(
            value = weightText,
            onValueChange = { input ->
                val normalized = input.replace(',', '.')
                val isValid = normalized.isEmpty() || normalized.matches(Regex("^\\d{0,3}(\\.\\d{0,2})?$"))
                if (isValid) {
                    weightText = normalized
                    if (normalized.isEmpty()) {
                        onSeriesChange(series.copy(weightKg = null))
                    } else {
                        normalized.toFloatOrNull()?.let { parsed ->
                            onSeriesChange(series.copy(weightKg = parsed))
                        }
                    }
                }
            },
            suffix = " kg",
            placeholder = "BW",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SeriesInputCell(
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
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

private fun formatWeightValue(weightKg: Float?): String = when {
    weightKg == null -> ""
    weightKg % 1f == 0f -> weightKg.toInt().toString()
    else -> weightKg.toString()
}

// --- Preview ---

@Composable
private fun ExerciseCardPreviewContent() {
    val exerciseWithoutNote = Exercise(
        id = "preview-ex-1",
        name = "Exercise nr. 1",
        note = null,
        series = listOf(
            ExerciseSeries(seriesCount = 1, reps = 15, weightKg = 15f),
            ExerciseSeries(seriesCount = 1, reps = 15, weightKg = 20f)
        )
    )
    val exerciseWithNote = Exercise(
        id = "preview-ex-2",
        name = "Exercise nr. 2",
        note = "Text example",
        series = listOf(
            ExerciseSeries(seriesCount = 1, reps = 12, weightKg = null)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ExerciseCard(
                exercise = exerciseWithoutNote,
                onEditClick = {},
                onAddSeriesClick = {}
            )

            ExerciseCard(
                exercise = exerciseWithNote,
                onEditClick = {},
                onAddSeriesClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ExerciseCard - Dark")
@Composable
private fun ExerciseCardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ExerciseCardPreviewContent()
    }
}

@Preview(showBackground = true, name = "ExerciseCard - Light")
@Composable
private fun ExerciseCardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ExerciseCardPreviewContent()
    }
}

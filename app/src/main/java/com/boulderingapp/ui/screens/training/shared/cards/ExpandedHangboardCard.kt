package com.boulderingapp.ui.screens.training.shared.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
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
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.formatFingersSummary
import com.boulderingapp.ui.screens.training.shared.components.ExerciseSeriesTable
import com.boulderingapp.ui.screens.training.shared.components.HandFingerPicker
import com.boulderingapp.ui.screens.training.shared.components.buttons.NotePinButton
import com.boulderingapp.ui.screens.training.shared.components.buttons.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

private val EDGE_WIDTH_PRESETS_MM = listOf(8, 10, 15, 20)
private val SLOPE_ANGLE_PRESETS_DEG = listOf(0, 15, 30, 45)
private val HANGBOARD_METRIC_ORDER = listOf(ExerciseMetricType.TIME, ExerciseMetricType.REPS)

// Karta ćwiczenia w sekcji HANGBOARD w trybie edycji
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandedHangboardCard(
    exercise: HangboardExercise,
    onNameChange: (String) -> Unit,
    onHandChange: (HangboardHand) -> Unit,
    onGripTypeChange: (HangboardGripType) -> Unit,
    onToggleFinger: (HangboardFinger) -> Unit,
    onEdgeWidthChange: (Int?) -> Unit,
    onSlopeAngleChange: (Int) -> Unit,
    onMetricTypeChange: (ExerciseMetricType) -> Unit,
    onNoteChange: (String) -> Unit,
    onClearNote: () -> Unit,
    onPinNoteClick: () -> Unit,
    onAddSeriesClick: () -> Unit,
    onSeriesChange: (ExerciseSeries) -> Unit,
    onDeleteSeriesClick: (seriesId: String) -> Unit,
    onDeleteExerciseClick: () -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    var edgeWidthText by remember(exercise.id, exercise.edgeWidthMm) {
        mutableStateOf(exercise.edgeWidthMm?.toString().orEmpty())
    }
    var slopeAngleText by remember(exercise.id, exercise.slopeAngleDeg) {
        mutableStateOf(exercise.slopeAngleDeg.toString())
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            // 1. Nazwa ćwiczenia + czerwony kosz (usuń ćwiczenie)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    BasicTextField(
                        value = exercise.name,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (exercise.name.isEmpty()) {
                                    Text(
                                        text = "Hang name...",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                Surface(
                    onClick = onDeleteExerciseClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete hangboard exercise",
                            tint = colors.dangerContent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Edytowalna notatka (zaraz pod nazwą) + pinezka + wyczyszczenie
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.innerSurface,
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Text(
                        text = "Note:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )

                    BasicTextField(
                        value = exercise.note.orEmpty(),
                        onValueChange = onNoteChange,
                        singleLine = false,
                        maxLines = 3,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (exercise.note.isNullOrEmpty()) {
                                    Text(
                                        text = "Add note...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    NotePinButton(
                        isPinned = exercise.isNotePinned,
                        enabled = !exercise.note.isNullOrBlank(),
                        onClick = onPinNoteClick
                    )

                    Surface(
                        onClick = onClearNote,
                        shape = RoundedCornerShape(6.dp),
                        color = colors.dangerContainer,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Clear note",
                                tint = colors.dangerContent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. Tryb serii: Time (s) (bazowy) lub Reps (np. podciągnięcia)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Mode:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                HANGBOARD_METRIC_ORDER.forEach { metric ->
                    val isSelected = exercise.metricType == metric
                    Surface(
                        onClick = { onMetricTypeChange(metric) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = metric.columnLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            // 4. Wybór ręki: Both / Left / Right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Hand:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                HangboardHand.entries.forEach { handOption ->
                    val isSelected = exercise.hand == handOption
                    Surface(
                        onClick = { onHandChange(handOption) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = handOption.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            // 5. Typ chwytu
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Grip type:",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HangboardGripType.entries.forEach { grip ->
                        val isSelected = exercise.gripType == grip
                        Surface(
                            onClick = { onGripTypeChange(grip) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder)
                        ) {
                            Text(
                                text = grip.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 6. Interaktywny zarys dłoni do wyboru palców
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Fingers:",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                    Text(
                        text = exercise.fingers.formatFingersSummary(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                HandFingerPicker(
                    selectedFingers = exercise.fingers,
                    hand = exercise.hand,
                    onToggleFinger = onToggleFinger
                )
            }

            // 7. Szerokość chwytu (mm): 8, 10, 15, 20 + własna wartość
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Edge width (mm):",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EDGE_WIDTH_PRESETS_MM.forEach { presetMm ->
                        val isSelected = exercise.edgeWidthMm == presetMm
                        Surface(
                            onClick = {
                                edgeWidthText = presetMm.toString()
                                onEdgeWidthChange(presetMm)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$presetMm",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.primaryButtonContent else colors.textPrimary
                                )
                            }
                        }
                    }

                    CompactMetricInput(
                        value = edgeWidthText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(3)
                            edgeWidthText = filtered
                            onEdgeWidthChange(filtered.toIntOrNull()?.takeIf { it > 0 })
                        },
                        suffix = " mm",
                        placeholder = "-",
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }

            // 8. Nachylenie chwytu (°): 0° (domyślne), 15°, 30°, 45° + własny kąt
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Angle / Slope (°):",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SLOPE_ANGLE_PRESETS_DEG.forEach { presetDeg ->
                        val isSelected = exercise.slopeAngleDeg == presetDeg
                        Surface(
                            onClick = {
                                slopeAngleText = presetDeg.toString()
                                onSlopeAngleChange(presetDeg)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${presetDeg}°",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.primaryButtonContent else colors.textPrimary
                                )
                            }
                        }
                    }

                    CompactMetricInput(
                        value = slopeAngleText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(2)
                            slopeAngleText = filtered
                            onSlopeAngleChange(filtered.toIntOrNull()?.coerceIn(0, 90) ?: 0)
                        },
                        suffix = "°",
                        placeholder = "0",
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }

            // 9. Tabelka serii z przyciskiem usuwania wiersza (Hangboard zawsze używa BW ± kg)
            ExerciseSeriesTable(
                seriesList = exercise.series,
                metricType = exercise.metricType,
                usesBodyWeight = true,
                showDeleteRowButton = true,
                onSeriesChange = onSeriesChange,
                onDeleteSeriesClick = onDeleteSeriesClick
            )

            // 10. Dolny wiersz: "+ Add series" po lewej + zielony przycisk zatwierdzenia "✓" po prawej
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallAddPillBtn(
                    text = "+ Add series",
                    onClick = onAddSeriesClick
                )

                Surface(
                    onClick = onCollapseClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.sendTopBadge,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done editing hangboard exercise",
                            tint = colors.sendBadgeContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMetricInput(
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.tagChipContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.height(34.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(colors.textPrimary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxSize(),
            decorationBox = { innerTextField ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textHint
                            )
                        }
                        innerTextField()
                    }
                    if (value.isNotEmpty()) {
                        Text(
                            text = suffix,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        )
    }
}

// --- Preview ---

@Composable
private fun ExpandedHangboardPreviewContent() {
    val sampleHang = HangboardExercise(
        id = "preview-expanded-hb-1",
        name = "Max Hangs",
        hand = HangboardHand.BOTH,
        gripType = HangboardGripType.OPEN_HAND,
        fingers = HangboardFinger.DEFAULT_FOUR,
        edgeWidthMm = 20,
        slopeAngleDeg = 0,
        metricType = ExerciseMetricType.TIME,
        note = "3 min rest between sets",
        isNotePinned = true,
        series = listOf(
            ExerciseSeries(seriesCount = 3, durationSeconds = 10, weightKg = 10f),
            ExerciseSeries(seriesCount = 1, durationSeconds = 10, weightKg = -5f)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ExpandedHangboardCard(
                exercise = sampleHang,
                onNameChange = {},
                onHandChange = {},
                onGripTypeChange = {},
                onToggleFinger = {},
                onEdgeWidthChange = {},
                onSlopeAngleChange = {},
                onMetricTypeChange = {},
                onNoteChange = {},
                onClearNote = {},
                onPinNoteClick = {},
                onAddSeriesClick = {},
                onSeriesChange = {},
                onDeleteSeriesClick = {},
                onDeleteExerciseClick = {},
                onCollapseClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ExpandedHangboard - Dark")
@Composable
private fun ExpandedHangboardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ExpandedHangboardPreviewContent()
    }
}

@Preview(showBackground = true, name = "ExpandedHangboard - Light")
@Composable
private fun ExpandedHangboardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ExpandedHangboardPreviewContent()
    }
}

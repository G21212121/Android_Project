package com.boulderingapp.ui.screens.training

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Videocam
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.theme.Black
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






// Karta pojedynczego boulderu w trybie zwiniętym (podgląd + opcjonalne miniatury zdjęć i filmów)
@Composable
fun CollapsedBoulderCard(
    route: BoulderRoute,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val images = route.media.filter { it.type == MediaType.IMAGE }
    val videos = route.media.filter { it.type == MediaType.VIDEO }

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
            // Górny wiersz: kółko stopnia + status + tagi + przycisk edycji
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GradeCircle(
                    grade = route.grade,
                    sendType = route.sendType
                )

                Text(
                    text = route.sendType.label,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )

                WholeTagsSummaryText(
                    tags = route.tags,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f)
                )

                EditCircleBtn(
                    onClick = onEditClick,
                    contentDescription = "Edit route ${route.grade.label}"
                )
            }

            // Dolna sekcja mediów: osobny slot na zdjęcia oraz osobny slot na filmiki
            if (images.isNotEmpty() || videos.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (images.isNotEmpty()) {
                        RouteMediaTile(
                            media = images.first(),
                            count = images.size,
                            isVideo = false,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (videos.isNotEmpty()) {
                        RouteMediaTile(
                            media = videos.first(),
                            count = videos.size,
                            isVideo = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Gdy jest tylko jeden typ mediów, wypełniamy drugą połowę szerokości,
                    // żeby pojedynczy kafelek zachował normalny rozmiar
                    if (images.isEmpty() || videos.isEmpty()) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Wyświetla wyłącznie pełne tagi w nawiasach; gdy kolejny tag nie mieści się w całości, dodaje "..."
@Composable
private fun WholeTagsSummaryText(
    tags: List<String>,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 2
) {
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.roundToPx() }
        val displayText = remember(tags, maxWidthPx, style, maxLines) {
            if (tags.isEmpty() || maxWidthPx <= 0) {
                ""
            } else {
                // Zamiana spacji w tagu na twardą spację trzyma cały tag jako niepodzielną całość
                val formatted = tags.map { "(${it.replace(' ', '\u00A0')})" }
                val measureConstraints = Constraints(maxWidth = maxWidthPx)

                fun fits(candidate: String): Boolean {
                    val result = textMeasurer.measure(
                        text = candidate,
                        style = style,
                        maxLines = maxLines,
                        overflow = TextOverflow.Clip,
                        constraints = measureConstraints
                    )
                    return !result.hasVisualOverflow
                }

                val fullText = formatted.joinToString(" ")
                if (fits(fullText)) {
                    fullText
                } else {
                    var best = "..."
                    for (count in (formatted.size - 1) downTo 1) {
                        val candidate = formatted.take(count).joinToString(" ") + " ..."
                        if (fits(candidate)) {
                            best = candidate
                            break
                        }
                    }
                    best
                }
            }
        }

        Text(
            text = displayText,
            style = style,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RouteMediaTile(
    media: TrainingMedia,
    count: Int,
    isVideo: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.innerSurface)
    ) {
        // Placeholder widoczny dla mocków / w Preview / podczas ładowania
        Icon(
            imageVector = if (isVideo) Icons.Outlined.Videocam else Icons.Outlined.Image,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.45f),
            modifier = Modifier.size(36.dp)
        )

        // Ładowanie prawdziwego pliku po podpięciu galerii
        if (media.uri.contains("://") || media.uri.startsWith("/")) {
            AsyncImage(
                model = media.uri,
                contentDescription = if (isVideo) "Route video thumbnail" else "Route photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Przyciemnienie gdy są 2 lub więcej zdjęcia/filmiki
        if (count >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Black.copy(alpha = 0.45f))
            )
        }

        // Nakładka z ikoną Play i/lub licznikiem +count
        if (isVideo) {
            // Ikona Play zawsze dokładnie na środku kafelka
            Icon(
                imageVector = Icons.Outlined.PlayCircle,
                contentDescription = "Play video",
                tint = colors.sendBadgeContent,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(68.dp)
            )
            // "+count" pod ikoną Play bez przesuwania jej ze środka
            if (count >= 2) {
                Text(
                    text = "+ $count",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.sendBadgeContent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }
        } else if (count >= 2) {
            Text(
                text = "+ $count",
                style = MaterialTheme.typography.displayMedium,
                color = colors.sendBadgeContent,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

// Karta pojedynczego boulderu w trybie rozwiniętym (edycja)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandedBoulderCard(
    route: BoulderRoute,
    onGradeClick: () -> Unit,
    onSendTypeChange: (SendType) -> Unit,
    onAttemptsChange: (Int) -> Unit,
    onRemoveTag: (String) -> Unit,
    onAddTagClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onClearNote: () -> Unit,
    onAddMediaClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val isFlash = route.sendType == SendType.FLASH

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
            // 1. Górny wiersz: klikalne kółko stopnia + Flash/Top/Attempt + czerwony kosz
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GradeCircle(
                    grade = route.grade,
                    sendType = route.sendType,
                    onClick = onGradeClick
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SendType.entries.forEach { type ->
                        val isSelected = type == route.sendType
                        Surface(
                            onClick = { onSendTypeChange(type) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                            shadowElevation = if (isSelected) 2.dp else 0.dp
                        ) {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onDeleteClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete route",
                            tint = colors.dangerContent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Edytowalna notatka z przyciskiem kosza (zaraz pod nagłówkiem karty)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.tagChipContainer,
                border = BorderStroke(1.dp, colors.dialogBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Text(
                        text = "Note:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )

                    BasicTextField(
                        value = route.note.orEmpty(),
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
                                if (route.note.isNullOrEmpty()) {
                                    Text(
                                        text = "Add note...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textHint
                                    )
                                }
                                innerTextField()
                            }
                        }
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

            // 3. Licznik prób – dla Flash oba przyciski "-" i "+" są zablokowane
            AttemptsCounter(
                attempts = if (isFlash) 1 else route.attempts,
                onDecrement = { onAttemptsChange(-1) },
                onIncrement = { onAttemptsChange(+1) },
                enabled = !isFlash
            )

            // 4. Tagi (zawijane automatycznie) + "+ Add Tag"
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                route.tags.forEach { tag ->
                    RemovableTagChip(
                        tag = tag,
                        onRemove = { onRemoveTag(tag) },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }

                SmallAddPillBtn(
                    text = "+ Add Tag",
                    onClick = onAddTagClick,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            // 5. Dolny przycisk "Add picture / video"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallAddPillBtn(
                    text = "Add picture / video",
                    onClick = onAddMediaClick
                )
            }
        }
    }
}

// --- Preview kart z TrainingCards.kt ---

@Composable
private fun TrainingCardsPreviewContent() {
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
private fun TrainingCardsDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        TrainingCardsPreviewContent()
    }
}

@Preview(showBackground = true, name = "ExerciseCard - Light")
@Composable
private fun TrainingCardsLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        TrainingCardsPreviewContent()
    }
}

@Composable
private fun CollapsedBoulderPreviewContent() {
    val flashRoute = BoulderRoute(
        id = "preview-route-1",
        grade = ClimbGrade.G5C_PLUS,
        sendType = SendType.FLASH,
        attempts = 1,
        tags = listOf("overhang", "dyno")
    )
    val topRoute = BoulderRoute(
        id = "preview-route-2",
        grade = ClimbGrade.G6A,
        sendType = SendType.TOP,
        attempts = 2,
        tags = listOf("slab")
    )
    // 2 zdjęcia (+2) + 1 filmik (ikona Play) – dokładnie jak na makiecie
    val attemptWithMediaRoute = BoulderRoute(
        id = "preview-route-3",
        grade = ClimbGrade.G6B_PLUS,
        sendType = SendType.ATTEMPT,
        attempts = 5,
        tags = listOf("crimps", "power", "technical", "heel hook"),
        media = listOf(
            TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_2", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO)
        )
    )
    // 1 zdjęcie (bez +) + 2 filmiki (przyciemnione + Play + "+2" pod spodem)
    val singlePhotoAndTwoVideosRoute = BoulderRoute(
        id = "preview-route-4",
        grade = ClimbGrade.G6A_PLUS,
        sendType = SendType.TOP,
        attempts = 3,
        tags = listOf("balance"),
        media = listOf(
            TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO),
            TrainingMedia(uri = "sample_video_2", type = MediaType.VIDEO)
        )
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            CollapsedBoulderCard(route = flashRoute, onEditClick = {})
            CollapsedBoulderCard(route = topRoute, onEditClick = {})
            CollapsedBoulderCard(route = attemptWithMediaRoute, onEditClick = {})
            CollapsedBoulderCard(route = singlePhotoAndTwoVideosRoute, onEditClick = {})
        }
    }
}

@Preview(showBackground = true, name = "CollapsedBoulder - Dark")
@Composable
private fun CollapsedBoulderDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CollapsedBoulderPreviewContent()
    }
}

@Preview(showBackground = true, name = "CollapsedBoulder - Light")
@Composable
private fun CollapsedBoulderLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CollapsedBoulderPreviewContent()
    }
}

@Composable
private fun ExpandedBoulderPreviewContent() {
    val topRoute = BoulderRoute(
        id = "preview-expanded-top",
        grade = ClimbGrade.G6B,
        sendType = SendType.TOP,
        attempts = 3,
        tags = listOf("Slab", "Technical"),
        note = "Text example"
    )
    // Dla Flash przyciski "-" i "+" w AttemptsCounter są oba zablokowane
    val flashRoute = BoulderRoute(
        id = "preview-expanded-flash",
        grade = ClimbGrade.G5C_PLUS,
        sendType = SendType.FLASH,
        attempts = 1,
        tags = listOf("Overhang", "Dyno"),
        note = null
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ExpandedBoulderCard(
                route = topRoute,
                onGradeClick = {},
                onSendTypeChange = {},
                onAttemptsChange = {},
                onRemoveTag = {},
                onAddTagClick = {},
                onNoteChange = {},
                onClearNote = {},
                onAddMediaClick = {},
                onDeleteClick = {}
            )

            ExpandedBoulderCard(
                route = flashRoute,
                onGradeClick = {},
                onSendTypeChange = {},
                onAttemptsChange = {},
                onRemoveTag = {},
                onAddTagClick = {},
                onNoteChange = {},
                onClearNote = {},
                onAddMediaClick = {},
                onDeleteClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ExpandedBoulder - Dark")
@Composable
private fun ExpandedBoulderDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ExpandedBoulderPreviewContent()
    }
}

@Preview(showBackground = true, name = "ExpandedBoulder - Light")
@Composable
private fun ExpandedBoulderLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ExpandedBoulderPreviewContent()
    }
}

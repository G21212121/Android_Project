package com.boulderingapp.ui.screens.training.cards

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.screens.training.components.EditCircleBtn
import com.boulderingapp.ui.screens.training.components.GradeCircle
import com.boulderingapp.ui.theme.Black
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Formatuje czas dodania trasy względem startu treningu: "12 min" (< 1h) lub "1:08 h" (>= 1h)
private fun formatRouteTrainingTime(elapsedSeconds: Long): String {
    val totalMinutes = (elapsedSeconds / 60L).coerceAtLeast(0L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return if (hours > 0L) {
        "$hours:%02d h".format(minutes)
    } else {
        "$minutes min"
    }
}

// Karta pojedynczego boulderu w trybie zwiniętym (podgląd + opcjonalne miniatury zdjęć i filmów)
@Composable
fun CollapsedBoulderingCard(
    route: BoulderRoute,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val images = route.media.filter { it.type == MediaType.IMAGE }
    val videos = route.media.filter { it.type == MediaType.VIDEO }
    val formattedCommitTime = remember(route.loggedAtSeconds) {
        formatRouteTrainingTime(route.loggedAtSeconds)
    }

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
            // Górny wiersz: kółko stopnia + status z liczbą prób i godziną + tagi + przycisk edycji
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GradeCircle(
                    grade = route.grade,
                    sendType = route.sendType
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = route.sendType.label,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${route.attempts} att. ·",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Logged time",
                            tint = colors.textMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = formattedCommitTime,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }
                }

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

            // Opcjonalna notatka – pod górnym wierszem, a nad zdjęciami/filmami
            route.note?.takeIf { it.isNotBlank() }?.let { note ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Note: $note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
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
@SuppressLint("UnusedBoxWithConstraintsScope")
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
        val maxWidthPx = constraints.maxWidth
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

        // Przyciemnienie gdy są 2 lub więcej zdjęcia/filmiki (1 pokazane + pozostałe ukryte)
        val hiddenCount = count - 1
        if (hiddenCount >= 1) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Black.copy(alpha = 0.45f))
            )
        }

        // Nakładka z ikoną Play i/lub licznikiem +hiddenCount (dodatkowe media poza wyświetlaną miniaturą)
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
            // "+N" pod ikoną Play bez przesuwania jej ze środka
            if (hiddenCount >= 1) {
                Text(
                    text = "+ $hiddenCount",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.sendBadgeContent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }
        } else if (hiddenCount >= 1) {
            Text(
                text = "+ $hiddenCount",
                style = MaterialTheme.typography.displayMedium,
                color = colors.sendBadgeContent,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

// --- Preview ---

@Composable
private fun CollapsedBoulderingPreviewContent() {
    val flashRoute = BoulderRoute(
        id = "preview-route-1",
        grade = ClimbGrade.G5C_PLUS,
        sendType = SendType.FLASH,
        attempts = 1,
        tags = listOf("overhang", "dyno"),
        loggedAtSeconds = 12 * 60L
    )
    val topRoute = BoulderRoute(
        id = "preview-route-2",
        grade = ClimbGrade.G6A,
        sendType = SendType.TOP,
        attempts = 2,
        tags = listOf("slab"),
        loggedAtSeconds = 28 * 60L
    )
    // 3 zdjęcia (1 pokazane + "+ 2" ukryte) + 1 filmik (ikona Play) – dokładnie jak na makiecie
    val attemptWithMediaRoute = BoulderRoute(
        id = "preview-route-3",
        grade = ClimbGrade.G6B_PLUS,
        sendType = SendType.ATTEMPT,
        attempts = 5,
        tags = listOf("crimps", "power", "technical", "heel hook"),
        note = "Heel hook on the left volume",
        media = listOf(
            TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_2", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_3", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO)
        ),
        loggedAtSeconds = 51 * 60L
    )
    // 1 zdjęcie (bez +) + 3 filmiki (przyciemnione + Play + "+ 2" pod spodem)
    val singlePhotoAndMultipleVideosRoute = BoulderRoute(
        id = "preview-route-4",
        grade = ClimbGrade.G6A_PLUS,
        sendType = SendType.TOP,
        attempts = 3,
        tags = listOf("balance"),
        media = listOf(
            TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO),
            TrainingMedia(uri = "sample_video_2", type = MediaType.VIDEO),
            TrainingMedia(uri = "sample_video_3", type = MediaType.VIDEO)
        ),
        loggedAtSeconds = 68 * 60L
    )

    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            CollapsedBoulderingCard(route = flashRoute, onEditClick = {})
            CollapsedBoulderingCard(route = topRoute, onEditClick = {})
            CollapsedBoulderingCard(route = attemptWithMediaRoute, onEditClick = {})
            CollapsedBoulderingCard(route = singlePhotoAndMultipleVideosRoute, onEditClick = {})
        }
    }
}

@Preview(showBackground = true, name = "CollapsedBouldering - Dark")
@Composable
private fun CollapsedBoulderingDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        CollapsedBoulderingPreviewContent()
    }
}

@Preview(showBackground = true, name = "CollapsedBouldering - Light")
@Composable
private fun CollapsedBoulderingLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        CollapsedBoulderingPreviewContent()
    }
}

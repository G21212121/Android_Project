package com.boulderingapp.ui.screens.training.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.screens.training.components.AttemptsCounter
import com.boulderingapp.ui.screens.training.components.GradeCircle
import com.boulderingapp.ui.screens.training.components.RemovableTagChip
import com.boulderingapp.ui.screens.training.components.SmallAddPillBtn
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Karta pojedynczego boulderu w trybie rozwiniętym (edycja)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandedBoulderingCard(
    route: BoulderRoute,
    onGradeClick: () -> Unit,
    onSendTypeChange: (SendType) -> Unit,
    onAttemptsChange: (Int) -> Unit,
    onRemoveTag: (String) -> Unit,
    onAddTagClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onClearNote: () -> Unit,
    onAddMediaClick: () -> Unit,
    onRemoveMedia: (String) -> Unit,
    onCollapseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val isFlash = route.sendType == SendType.FLASH
    val images = route.media
        .filter { it.type == MediaType.IMAGE }
        .take(BoulderRoute.MAX_IMAGES)
    val videos = route.media
        .filter { it.type == MediaType.VIDEO }
        .take(BoulderRoute.MAX_VIDEOS)
    val canAddMoreMedia =
        images.size < BoulderRoute.MAX_IMAGES || videos.size < BoulderRoute.MAX_VIDEOS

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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GradeCircle(
                    grade = route.grade,
                    sendType = route.sendType,
                    onClick = onGradeClick
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SendType.entries.forEach { type ->
                        val isSelected = type == route.sendType
                        Surface(
                            onClick = { onSendTypeChange(type) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder),
                            shadowElevation = if (isSelected) 2.dp else 0.dp
                        ) {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) colors.primaryButtonContent else colors.textPrimary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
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
                color = colors.innerSurface,
                border = BorderStroke(1.dp, colors.divider),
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
                        color = colors.textSecondary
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
                                        color = colors.textMuted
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

            // 4. Tagi (zawijane automatycznie) + "+ Add Tag" w tym samym stylu co chipy tagów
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

                Surface(
                    onClick = onAddTagClick,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.tagChipContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Tag",
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add Tag",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // 5. Osobne sekcje miniaturek w siatce po 4 w rzędzie: u góry zdjęcia (max 12), niżej wideo (max 4)
            if (images.isNotEmpty()) {
                EditableMediaSection(
                    title = "Photos (${images.size}/${BoulderRoute.MAX_IMAGES})",
                    items = images,
                    onRemoveMedia = onRemoveMedia
                )
            }

            if (videos.isNotEmpty()) {
                EditableMediaSection(
                    title = "Videos (${videos.size}/${BoulderRoute.MAX_VIDEOS})",
                    items = videos,
                    onRemoveMedia = onRemoveMedia
                )
            }

            // 6. Dolny wiersz: "Add picture / video" po lewej + przycisk zatwierdzenia "✓" po prawej
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallAddPillBtn(
                    text = "Add picture / video",
                    onClick = onAddMediaClick,
                    enabled = canAddMoreMedia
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
                            contentDescription = "Done editing",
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
private fun EditableMediaSection(
    title: String,
    items: List<TrainingMedia>,
    onRemoveMedia: (String) -> Unit,
    columns: Int = 4,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )

        items.chunked(columns).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { media ->
                    EditableMediaThumbnail(
                        media = media,
                        onRemoveClick = { onRemoveMedia(media.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun EditableMediaThumbnail(
    media: TrainingMedia,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val isVideo = media.type == MediaType.VIDEO

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.innerSurface)
    ) {
        Icon(
            imageVector = if (isVideo) Icons.Outlined.Videocam else Icons.Outlined.Image,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.Center)
                .size(26.dp)
        )

        if (media.uri.contains("://") || media.uri.startsWith("/")) {
            AsyncImage(
                model = media.uri,
                contentDescription = if (isVideo) "Route video" else "Route photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isVideo) {
            Icon(
                imageVector = Icons.Outlined.PlayCircle,
                contentDescription = "Video",
                tint = colors.sendBadgeContent,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        }

        // Mały czerwony przycisk "×" w prawym górnym rogu miniaturki
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(colors.dangerContainer)
                .clickable(onClick = onRemoveClick)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove media",
                tint = colors.dangerContent,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

// --- Preview ---

@Composable
private fun ExpandedBoulderingPreviewContent() {
    val topRoute = BoulderRoute(
        id = "preview-expanded-top",
        grade = ClimbGrade.G6B,
        sendType = SendType.TOP,
        attempts = 3,
        tags = listOf("Slab", "Technical"),
        note = "Text example",
        media = listOf(
            TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_2", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_3", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_4", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_image_5", type = MediaType.IMAGE),
            TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO),
            TrainingMedia(uri = "sample_video_2", type = MediaType.VIDEO)
        )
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
            ExpandedBoulderingCard(
                route = topRoute,
                onGradeClick = {},
                onSendTypeChange = {},
                onAttemptsChange = {},
                onRemoveTag = {},
                onAddTagClick = {},
                onNoteChange = {},
                onClearNote = {},
                onAddMediaClick = {},
                onRemoveMedia = {},
                onCollapseClick = {},
                onDeleteClick = {}
            )

            ExpandedBoulderingCard(
                route = flashRoute,
                onGradeClick = {},
                onSendTypeChange = {},
                onAttemptsChange = {},
                onRemoveTag = {},
                onAddTagClick = {},
                onNoteChange = {},
                onClearNote = {},
                onAddMediaClick = {},
                onRemoveMedia = {},
                onCollapseClick = {},
                onDeleteClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ExpandedBouldering - Dark")
@Composable
private fun ExpandedBoulderingDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ExpandedBoulderingPreviewContent()
    }
}

@Preview(showBackground = true, name = "ExpandedBouldering - Light")
@Composable
private fun ExpandedBoulderingLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ExpandedBoulderingPreviewContent()
    }
}

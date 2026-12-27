package com.boulderingapp.ui.screens.training.shared.dialogs

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.theme.Black
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.ui.theme.White
import kotlinx.coroutines.launch

@Composable
fun MediaViewerDialog(
    mediaItems: List<TrainingMedia>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    if (mediaItems.isEmpty()) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        MediaViewerContent(
            mediaItems = mediaItems,
            initialIndex = initialIndex.coerceIn(0, mediaItems.lastIndex),
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun MediaViewerContent(
    mediaItems: List<TrainingMedia>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val isVideoCollection = mediaItems.first().type == MediaType.VIDEO

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black.copy(alpha = 0.95f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (isVideoCollection) {
            VideoViewerBody(
                videos = mediaItems,
                initialIndex = initialIndex,
                onDismiss = onDismiss
            )
        } else {
            PhotoViewerBody(
                photos = mediaItems,
                initialIndex = initialIndex,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun PhotoViewerBody(
    photos: List<TrainingMedia>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { photos.size }
    )
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val photo = photos[page]
            PhotoPageItem(photo = photo)
        }

        MediaViewerTopBar(
            title = "Photo ${pagerState.currentPage + 1} / ${photos.size}",
            onDismiss = onDismiss,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (photos.size > 1) {
            MediaPagerBottomControls(
                currentIndex = pagerState.currentPage,
                totalCount = photos.size,
                onPrevious = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                onNext = {
                    if (pagerState.currentPage < photos.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun PhotoPageItem(photo: TrainingMedia) {
    val hasRealUri = photo.uri.contains("://") || photo.uri.startsWith("/")
    var scale by remember(photo.id) { mutableFloatStateOf(1f) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 64.dp, horizontal = 8.dp)
            .pointerInput(photo.id) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = if (scale > 1.1f) 1f else 2.2f
                    }
                )
            }
    ) {
        if (hasRealUri) {
            AsyncImage(
                model = photo.uri,
                contentDescription = "Route photo full screen",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        } else {
            SampleMediaPlaceholder(
                isVideo = false,
                label = photo.uri
            )
        }
    }
}

@Composable
private fun VideoViewerBody(
    videos: List<TrainingMedia>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var currentIndex by remember(videos, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, videos.lastIndex))
    }
    val currentVideo = videos[currentIndex]
    val hasRealUri = currentVideo.uri.contains("://") || currentVideo.uri.startsWith("/")
    var playbackError by remember(currentVideo.id) { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = if (videos.size > 1) 80.dp else 24.dp)
        ) {
            if (hasRealUri && !playbackError) {
                key(currentVideo.id) {
                    AndroidView(
                        factory = { context ->
                            VideoView(context).apply {
                                val controller = MediaController(context)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setOnPreparedListener { mediaPlayer ->
                                    mediaPlayer.isLooping = true
                                    start()
                                }
                                setOnErrorListener { _, _, _ ->
                                    playbackError = true
                                    true
                                }
                                setVideoURI(Uri.parse(currentVideo.uri))
                            }
                        },
                        onRelease = { videoView ->
                            runCatching { videoView.stopPlayback() }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                SampleMediaPlaceholder(
                    isVideo = true,
                    label = if (playbackError) {
                        "Unable to play this video"
                    } else {
                        currentVideo.uri
                    }
                )
            }
        }

        MediaViewerTopBar(
            title = "Video ${currentIndex + 1} / ${videos.size}",
            onDismiss = onDismiss,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (videos.size > 1) {
            MediaPagerBottomControls(
                currentIndex = currentIndex,
                totalCount = videos.size,
                onPrevious = {
                    if (currentIndex > 0) currentIndex -= 1
                },
                onNext = {
                    if (currentIndex < videos.lastIndex) currentIndex += 1
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun MediaViewerTopBar(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Black.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = White,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.dangerContainer)
                .clickable(onClick = onDismiss)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close media viewer",
                tint = colors.dangerContent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MediaPagerBottomControls(
    currentIndex: Int,
    totalCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canGoPrev = currentIndex > 0
    val canGoNext = currentIndex < totalCount - 1

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.padding(bottom = 20.dp)
    ) {
        Surface(
            onClick = onPrevious,
            enabled = canGoPrev,
            shape = CircleShape,
            color = White.copy(alpha = if (canGoPrev) 0.2f else 0.08f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous",
                    tint = White.copy(alpha = if (canGoPrev) 1f else 0.35f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalCount) { idx ->
                val isCurrent = idx == currentIndex
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 9.dp else 6.dp)
                        .clip(CircleShape)
                        .background(White.copy(alpha = if (isCurrent) 1f else 0.4f))
                )
            }
        }

        Surface(
            onClick = onNext,
            enabled = canGoNext,
            shape = CircleShape,
            color = White.copy(alpha = if (canGoNext) 0.2f else 0.08f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next",
                    tint = White.copy(alpha = if (canGoNext) 1f else 0.35f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun SampleMediaPlaceholder(
    isVideo: Boolean,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = White.copy(alpha = 0.08f),
        modifier = Modifier.padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp)
        ) {
            Icon(
                imageVector = if (isVideo) Icons.Outlined.Videocam else Icons.Outlined.Image,
                contentDescription = null,
                tint = White.copy(alpha = 0.7f),
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = if (isVideo) "Video preview" else "Photo preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, showSystemUi = true, name = "MediaViewer - Photos")
@Composable
private fun MediaViewerPhotosPreview() {
    BoulderingAppTheme(darkTheme = true) {
        MediaViewerContent(
            mediaItems = listOf(
                TrainingMedia(uri = "sample_image_1", type = MediaType.IMAGE),
                TrainingMedia(uri = "sample_image_2", type = MediaType.IMAGE),
                TrainingMedia(uri = "sample_image_3", type = MediaType.IMAGE)
            ),
            initialIndex = 0,
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "MediaViewer - Videos")
@Composable
private fun MediaViewerVideosPreview() {
    BoulderingAppTheme(darkTheme = true) {
        MediaViewerContent(
            mediaItems = listOf(
                TrainingMedia(uri = "sample_video_1", type = MediaType.VIDEO),
                TrainingMedia(uri = "sample_video_2", type = MediaType.VIDEO)
            ),
            initialIndex = 0,
            onDismiss = {}
        )
    }
}

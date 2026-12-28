package com.boulderingapp.ui.screens.training.shared.dialogs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.data.local.storage.LocalMediaStorage
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.ui.screens.training.shared.components.createCameraMediaUri
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlinx.coroutines.launch

@Composable
fun AddMediaDialog(
    photoCount: Int,
    videoCount: Int,
    onDismiss: () -> Unit,
    onMediaAdded: (List<TrainingMedia>) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val remainingPhotos = (BoulderRoute.MAX_IMAGES - photoCount).coerceAtLeast(0)
    val remainingVideos = (BoulderRoute.MAX_VIDEOS - videoCount).coerceAtLeast(0)

    var pendingPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingVideoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun handlePickedUris(uris: List<Uri>, type: MediaType, maxCount: Int) {
        if (uris.isEmpty() || maxCount <= 0) return
        val selected = uris.take(maxCount)
        coroutineScope.launch {
            val items = selected.map { uri ->
                val persistedUri = LocalMediaStorage.persistRouteMedia(context, uri, type)
                TrainingMedia(uri = persistedUri, type = type)
            }
            if (items.isNotEmpty()) {
                onMediaAdded(items)
            }
        }
    }

    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { handlePickedUris(listOf(it), MediaType.IMAGE, remainingPhotos) }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(BoulderRoute.MAX_IMAGES)
    ) { uris ->
        handlePickedUris(uris, MediaType.IMAGE, remainingPhotos)
    }

    val singleVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { handlePickedUris(listOf(it), MediaType.VIDEO, remainingVideos) }
    }

    val multiVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(BoulderRoute.MAX_VIDEOS)
    ) { uris ->
        handlePickedUris(uris, MediaType.VIDEO, remainingVideos)
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uriString = pendingPhotoUri
        pendingPhotoUri = null
        if (uriString != null) {
            if (success) {
                onMediaAdded(listOf(TrainingMedia(uri = uriString, type = MediaType.IMAGE)))
            } else {
                runCatching { context.contentResolver.delete(Uri.parse(uriString), null, null) }
            }
        }
    }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val uriString = pendingVideoUri
        pendingVideoUri = null
        if (uriString != null) {
            if (success) {
                onMediaAdded(listOf(TrainingMedia(uri = uriString, type = MediaType.VIDEO)))
            } else {
                runCatching { context.contentResolver.delete(Uri.parse(uriString), null, null) }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AddMediaDialogContent(
            photoCount = photoCount,
            videoCount = videoCount,
            errorMessage = errorMessage,
            onDismiss = onDismiss,
            onPickPhotosFromGallery = {
                errorMessage = null
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                runCatching {
                    if (remainingPhotos == 1) {
                        singlePhotoPicker.launch(request)
                    } else {
                        multiPhotoPicker.launch(request)
                    }
                }.onFailure {
                    errorMessage = "Could not open photo gallery."
                }
            },
            onPickVideosFromGallery = {
                errorMessage = null
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                runCatching {
                    if (remainingVideos == 1) {
                        singleVideoPicker.launch(request)
                    } else {
                        multiVideoPicker.launch(request)
                    }
                }.onFailure {
                    errorMessage = "Could not open video gallery."
                }
            },
            onTakePhoto = {
                errorMessage = null
                runCatching {
                    val uri = createCameraMediaUri(context, MediaType.IMAGE)
                    pendingPhotoUri = uri.toString()
                    takePhotoLauncher.launch(uri)
                }.onFailure {
                    pendingPhotoUri = null
                    errorMessage = "Camera is unavailable on this device."
                }
            },
            onRecordVideo = {
                errorMessage = null
                runCatching {
                    val uri = createCameraMediaUri(context, MediaType.VIDEO)
                    pendingVideoUri = uri.toString()
                    captureVideoLauncher.launch(uri)
                }.onFailure {
                    pendingVideoUri = null
                    errorMessage = "Video camera is unavailable on this device."
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun AddMediaDialogContent(
    photoCount: Int,
    videoCount: Int,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onPickPhotosFromGallery: () -> Unit,
    onPickVideosFromGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRecordVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val remainingPhotos = (BoulderRoute.MAX_IMAGES - photoCount).coerceAtLeast(0)
    val remainingVideos = (BoulderRoute.MAX_VIDEOS - videoCount).coerceAtLeast(0)
    val canAddPhotos = remainingPhotos > 0
    val canAddVideos = remainingVideos > 0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 1. Nagłówek + przycisk X w prawym górnym rogu
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Add Media",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close add media",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Aktualne wykorzystanie limitów zdjęć i filmów
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MediaLimitBadge(
                    label = "Photos: $photoCount / ${BoulderRoute.MAX_IMAGES}",
                    isFull = !canAddPhotos,
                    modifier = Modifier.weight(1f)
                )
                MediaLimitBadge(
                    label = "Videos: $videoCount / ${BoulderRoute.MAX_VIDEOS}",
                    isFull = !canAddVideos,
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. Opcje dodawania (galeria + aparat)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MediaSourceOptionRow(
                    title = "Photos from gallery",
                    subtitle = if (canAddPhotos) {
                        val suffix = if (remainingPhotos == 1) "photo" else "photos"
                        "Select up to $remainingPhotos $suffix"
                    } else {
                        "Photo limit reached (${BoulderRoute.MAX_IMAGES}/${BoulderRoute.MAX_IMAGES})"
                    },
                    icon = Icons.Outlined.PhotoLibrary,
                    enabled = canAddPhotos,
                    onClick = onPickPhotosFromGallery
                )

                MediaSourceOptionRow(
                    title = "Videos from gallery",
                    subtitle = if (canAddVideos) {
                        val suffix = if (remainingVideos == 1) "video" else "videos"
                        "Select up to $remainingVideos $suffix"
                    } else {
                        "Video limit reached (${BoulderRoute.MAX_VIDEOS}/${BoulderRoute.MAX_VIDEOS})"
                    },
                    icon = Icons.Outlined.VideoLibrary,
                    enabled = canAddVideos,
                    onClick = onPickVideosFromGallery
                )

                MediaSourceOptionRow(
                    title = "Take photo",
                    subtitle = if (canAddPhotos) {
                        "Capture the boulder with camera"
                    } else {
                        "Photo limit reached (${BoulderRoute.MAX_IMAGES}/${BoulderRoute.MAX_IMAGES})"
                    },
                    icon = Icons.Outlined.PhotoCamera,
                    enabled = canAddPhotos,
                    onClick = onTakePhoto
                )

                MediaSourceOptionRow(
                    title = "Record video",
                    subtitle = if (canAddVideos) {
                        "Record your attempt with camera"
                    } else {
                        "Video limit reached (${BoulderRoute.MAX_VIDEOS}/${BoulderRoute.MAX_VIDEOS})"
                    },
                    icon = Icons.Outlined.Videocam,
                    enabled = canAddVideos,
                    onClick = onRecordVideo
                )
            }

            // 4. Ewentualny komunikat błędu (np. brak aparatu w emulatorze)
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.dangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.dangerContent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaLimitBadge(
    label: String,
    isFull: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isFull) colors.dangerContainer else colors.innerSurface,
        border = if (isFull) null else BorderStroke(1.dp, colors.divider),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isFull) colors.dangerContent else colors.textSecondary
            )
        }
    }
}

@Composable
private fun MediaSourceOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = BoulderingTheme.colors

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = colors.innerSurface,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (enabled) {
                    colors.primaryButtonContainer
                } else {
                    colors.secondaryButtonDisabledContainer
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) {
                            colors.primaryButtonContent
                        } else {
                            colors.disabledIcon
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, name = "AddMedia - Dark")
@Composable
private fun AddMediaDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            AddMediaDialogContent(
                photoCount = 3,
                videoCount = 4,
                errorMessage = null,
                onDismiss = {},
                onPickPhotosFromGallery = {},
                onPickVideosFromGallery = {},
                onTakePhoto = {},
                onRecordVideo = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "AddMedia - Light")
@Composable
private fun AddMediaLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            AddMediaDialogContent(
                photoCount = 0,
                videoCount = 1,
                errorMessage = null,
                onDismiss = {},
                onPickPhotosFromGallery = {},
                onPickVideosFromGallery = {},
                onTakePhoto = {},
                onRecordVideo = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

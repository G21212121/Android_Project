package com.boulderingapp.ui.screens.training.shared.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

// Tworzy tymczasowy plik docelowy dla zdjęcia lub wideo z aparatu i zwraca jego FileProvider Uri
internal fun createCameraMediaUri(
    context: Context,
    type: MediaType
): Uri {
    val mediaDir = File(context.filesDir, "route_media").apply { mkdirs() }
    val (prefix, extension) = when (type) {
        MediaType.IMAGE -> "photo_" to ".jpg"
        MediaType.VIDEO -> "video_" to ".mp4"
    }
    val file = File(mediaDir, "$prefix${UUID.randomUUID()}$extension")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

// Próbuje utrwalić uprawnienie odczytu URI z systemowego Photo Pickera (bezpiecznie ignoruje wyjątek na urządzeniach bez tej obsługi)
internal fun tryPersistReadPermission(context: Context, uri: Uri) {
    runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
}

// Renderuje miniaturę zdjęcia (Coil) lub klatkę filmu wideo (MediaMetadataRetriever)
@Composable
fun RouteMediaThumbnailImage(
    media: TrainingMedia,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!media.uri.contains("://") && !media.uri.startsWith("/")) return

    when (media.type) {
        MediaType.IMAGE -> {
            AsyncImage(
                model = media.uri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        MediaType.VIDEO -> {
            val context = LocalContext.current
            val videoFrame by produceState<ImageBitmap?>(initialValue = null, key1 = media.uri) {
                value = withContext(Dispatchers.IO) {
                    extractVideoFrame(context, media.uri)?.asImageBitmap()
                }
            }

            videoFrame?.let { frame ->
                Image(
                    bitmap = frame,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            }
        }
    }
}

private fun extractVideoFrame(context: Context, uriString: String): Bitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        val uri = Uri.parse(uriString)
        if (uriString.startsWith("/")) {
            retriever.setDataSource(uriString)
        } else {
            retriever.setDataSource(context, uri)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            retriever.getScaledFrameAtTime(
                0L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                360,
                360
            )
        } else {
            retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        }
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

package com.boulderingapp.data.local.storage

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.ui.screens.training.shared.components.tryPersistReadPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/**
 * Zarządza kopiowaniem wybranych plików (avatarów oraz zdjęć/wideo tras) do pamięci wewnętrznej
 * aplikacji (`filesDir`), aby zachowały trwałość po restarcie urządzenia i cofnięciu tymczasowych
 * uprawnień Photo Pickera. Bezpiecznie usuwa wyłącznie pliki z zarządzanych podkatalogów.
 */
object LocalMediaStorage {
    const val AVATARS_DIR = "avatars"
    const val ROUTE_MEDIA_DIR = "route_media"

    suspend fun persistAvatar(context: Context, sourceUri: Uri): String =
        withContext(Dispatchers.IO) {
            copyIntoManagedDir(
                context = context,
                sourceUri = sourceUri,
                subdirectory = AVATARS_DIR,
                filePrefix = "avatar_",
                defaultExtension = "jpg"
            )
        }

    suspend fun persistRouteMedia(
        context: Context,
        sourceUri: Uri,
        type: MediaType
    ): String = withContext(Dispatchers.IO) {
        val (prefix, defaultExt) = when (type) {
            MediaType.IMAGE -> "photo_" to "jpg"
            MediaType.VIDEO -> "video_" to "mp4"
        }
        copyIntoManagedDir(
            context = context,
            sourceUri = sourceUri,
            subdirectory = ROUTE_MEDIA_DIR,
            filePrefix = prefix,
            defaultExtension = defaultExt
        )
    }

    fun deleteAvatarIfManaged(context: Context, uriString: String?) {
        deleteIfManaged(context, uriString, AVATARS_DIR)
    }

    fun deleteRouteMediaIfManaged(context: Context, uriString: String?) {
        deleteIfManaged(context, uriString, ROUTE_MEDIA_DIR)
    }

    internal fun resolveExtension(
        mimeType: String?,
        defaultExtension: String,
        mimeResolver: (String) -> String? = {
            runCatching { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }.getOrNull()
        }
    ): String {
        val mapped = mimeType?.let(mimeResolver)
        val normalized = mapped?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
            ?: return defaultExtension
        return if (normalized.all { it.isLetterOrDigit() }) normalized else defaultExtension
    }

    internal fun isPathInsideDirectory(candidatePath: String, directoryPath: String): Boolean {
        val dirPrefix = if (directoryPath.endsWith(File.separator)) {
            directoryPath
        } else {
            directoryPath + File.separator
        }
        return candidatePath.startsWith(dirPrefix)
    }

    private fun copyIntoManagedDir(
        context: Context,
        sourceUri: Uri,
        subdirectory: String,
        filePrefix: String,
        defaultExtension: String
    ): String {
        val existingManagedFile = resolveManagedFile(context, sourceUri.toString(), subdirectory)
        if (existingManagedFile != null && existingManagedFile.exists()) {
            return sourceUri.toString()
        }

        val targetDir = File(context.filesDir, subdirectory).apply { mkdirs() }
        val mimeType = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull()
        val extension = resolveExtension(mimeType, defaultExtension)
        val destinationFile = File(targetDir, "$filePrefix${UUID.randomUUID()}.$extension")

        return try {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: throw IOException("Unable to open input stream for $sourceUri")
            input.use { inStream ->
                destinationFile.outputStream().use { outStream ->
                    inStream.copyTo(outStream)
                }
            }
            Uri.fromFile(destinationFile).toString()
        } catch (_: Exception) {
            runCatching { destinationFile.delete() }
            tryPersistReadPermission(context, sourceUri)
            sourceUri.toString()
        }
    }

    private fun deleteIfManaged(context: Context, uriString: String?, subdirectory: String) {
        if (uriString.isNullOrBlank()) return
        val file = resolveManagedFile(context, uriString, subdirectory) ?: return
        runCatching {
            if (file.exists()) {
                file.delete()
            }
        }
    }

    private fun resolveManagedFile(
        context: Context,
        uriString: String,
        subdirectory: String
    ): File? {
        val managedDir = File(context.filesDir, subdirectory)
        val candidate: File = when {
            uriString.startsWith("file://") -> {
                val path = Uri.parse(uriString).path ?: return null
                File(path)
            }

            uriString.startsWith("/") -> {
                File(uriString)
            }

            uriString.startsWith("content://${context.packageName}.fileprovider/$ROUTE_MEDIA_DIR/") &&
                subdirectory == ROUTE_MEDIA_DIR -> {
                val fileName = Uri.parse(uriString).lastPathSegment ?: return null
                File(managedDir, fileName)
            }

            else -> return null
        }

        return try {
            val canonicalDir = managedDir.canonicalPath
            val canonicalCandidate = candidate.canonicalPath
            if (isPathInsideDirectory(canonicalCandidate, canonicalDir)) {
                File(canonicalCandidate)
            } else {
                null
            }
        } catch (_: IOException) {
            null
        }
    }
}

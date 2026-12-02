package com.example.myapplication.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import kotlin.math.roundToInt

/** Maximum file size accepted by KoAkademy's avatar and student document endpoints (5 MB). */
const val KO_MAX_UPLOAD_BYTES: Long = 5L * 1024L * 1024L

/**
 * In-memory representation of an image or document picked by the user from Gallery, Camera,
 * or Android's Storage Access Framework, normalized and ready for multipart upload.
 */
data class PickedMediaFile(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
) {
    val sizeBytes: Long get() = bytes.size.toLong()
    val isImage: Boolean get() = mimeType.startsWith("image/", ignoreCase = true)
    val isPdf: Boolean get() = mimeType.equals("application/pdf", ignoreCase = true) ||
        fileName.endsWith(".pdf", ignoreCase = true)

    val formattedSize: String get() = formatFileSizeLabel(sizeBytes)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickedMediaFile) return false
        return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

fun formatFileSizeLabel(sizeBytes: Long?): String {
    if (sizeBytes == null || sizeBytes <= 0L) return ""
    return when {
        sizeBytes < 1024L -> "$sizeBytes B"
        sizeBytes < 1024L * 1024L -> "${(sizeBytes / 1024.0).roundToInt().coerceAtLeast(1)} KB"
        else -> {
            val tenths = ((sizeBytes * 10.0) / (1024.0 * 1024.0)).roundToInt()
            "${tenths / 10}.${tenths % 10} MB"
        }
    }
}

/** Platform media & document picker bound to the active host window. */
interface MediaPickerHandle {
    fun pickPhotoFromGallery(
        onResult: (PickedMediaFile?) -> Unit,
        onError: (String) -> Unit = {},
    )

    fun capturePhotoWithCamera(
        onResult: (PickedMediaFile?) -> Unit,
        onError: (String) -> Unit = {},
    )

    fun pickDocument(
        imageOnly: Boolean = false,
        onResult: (PickedMediaFile?) -> Unit,
        onError: (String) -> Unit = {},
    )
}

@Composable
expect fun rememberMediaPicker(): MediaPickerHandle

/**
 * Loads and displays a remote photo or authenticated private document image with smooth
 * crossfade transitions and automatic fallback rendering while loading or unavailable.
 */
@Composable
expect fun KoRemotePhoto(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    bearerToken: String? = null,
    cacheKey: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit,
)

/**
 * Decodes and renders an in-memory picked image off the UI thread for instant preview before upload.
 */
@Composable
expect fun KoPickedImagePreview(
    bytes: ByteArray,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
)

/**
 * Returns an opener lambda that writes a downloaded document (e.g. PDF or image) into a scoped
 * FileProvider cache path and opens it in the user's preferred viewer app.
 */
@Composable
expect fun rememberDocumentOpener(): (fileName: String, mimeType: String, bytes: ByteArray, onError: (String) -> Unit) -> Unit

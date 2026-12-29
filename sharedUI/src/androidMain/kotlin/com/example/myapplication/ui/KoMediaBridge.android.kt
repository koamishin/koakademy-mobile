package com.example.myapplication.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.myapplication.server.isSecureOrLocalUrl
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_IMAGE_DIMENSION_PX = 1600
private const val PHOTO_COMPRESS_THRESHOLD_BYTES = 1_200_000L

internal object RemotePhotoCache {
    private const val MAX_MEMORY_CACHE_KB = 20 * 1024
    private val memoryCache = object : LruCache<String, Bitmap>(MAX_MEMORY_CACHE_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    fun keyFor(url: String, cacheKey: String?, isPrivate: Boolean): String =
        "${if (isPrivate) "priv" else "pub"}|$url|${cacheKey.orEmpty()}"

    fun getMemory(key: String): Bitmap? = memoryCache.get(key)

    fun putMemory(key: String, bitmap: Bitmap) {
        memoryCache.put(key, bitmap)
    }

    fun clearMemory() {
        memoryCache.evictAll()
    }

    private fun diskFile(context: Context, key: String): File {
        val dir = File(context.cacheDir, "photo_cache").apply { mkdirs() }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(32)
        return File(dir, "$digest.img")
    }

    fun readDisk(context: Context, key: String): Bitmap? {
        val file = diskFile(context, key)
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            val bytes = file.readBytes()
            decodeSampledBitmap(bytes, maxDimension = 1280)
        }.getOrNull()
    }

    fun writeDisk(context: Context, key: String, bytes: ByteArray) {
        runCatching {
            diskFile(context, key).writeBytes(bytes)
        }
    }
}

@Composable
actual fun rememberMediaPicker(): MediaPickerHandle {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingResult by remember { mutableStateOf<((PickedMediaFile?) -> Unit)?>(null) }
    var pendingError by remember { mutableStateOf<((String) -> Unit)?>(null) }
    var pendingImageOnly by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    fun deliverUri(uri: Uri?, imageOnly: Boolean) {
        val onResult = pendingResult
        val onError = pendingError
        pendingResult = null
        pendingError = null
        if (uri == null) {
            onResult?.invoke(null)
            return
        }
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                preparePickedUri(context = context, uri = uri, imageOnly = imageOnly)
            }
            loaded.fold(
                onSuccess = { picked -> onResult?.invoke(picked) },
                onFailure = { err -> onError?.invoke(err.message ?: "Could not read selected file.") },
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        deliverUri(uri = uri, imageOnly = true)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        deliverUri(uri = uri, imageOnly = pendingImageOnly)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val captureFile = pendingCameraFile
        val onResult = pendingResult
        val onError = pendingError
        pendingCameraFile = null
        pendingResult = null
        pendingError = null

        if (!success || captureFile == null || !captureFile.exists() || captureFile.length() <= 0L) {
            captureFile?.delete()
            onResult?.invoke(null)
            return@rememberLauncherForActivityResult
        }

        scope.launch {
            val prepared = withContext(Dispatchers.IO) {
                prepareCameraCapture(captureFile)
            }
            prepared.fold(
                onSuccess = { picked -> onResult?.invoke(picked) },
                onFailure = { err -> onError?.invoke(err.message ?: "Could not process captured photo.") },
            )
        }
    }

    return remember(context, photoPickerLauncher, documentPickerLauncher, cameraLauncher) {
        object : MediaPickerHandle {
            override fun pickPhotoFromGallery(
                onResult: (PickedMediaFile?) -> Unit,
                onError: (String) -> Unit,
            ) {
                pendingResult = onResult
                pendingError = onError
                pendingImageOnly = true
                runCatching {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                }.onFailure {
                    // Fallback to standard document picker if system photo picker is unavailable.
                    runCatching {
                        documentPickerLauncher.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
                    }.onFailure { fallbackErr ->
                        pendingResult = null
                        pendingError = null
                        onError(fallbackErr.localizedMessage ?: "Unable to open photo library.")
                    }
                }
            }

            override fun capturePhotoWithCamera(
                onResult: (PickedMediaFile?) -> Unit,
                onError: (String) -> Unit,
            ) {
                val uploadDir = File(context.cacheDir, "uploads").apply { mkdirs() }
                val targetFile = File(uploadDir, "capture_${System.currentTimeMillis()}.jpg")
                val uri = runCatching {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
                }.getOrElse { err ->
                    onError(err.localizedMessage ?: "Unable to prepare camera capture.")
                    return
                }
                pendingCameraFile = targetFile
                pendingResult = onResult
                pendingError = onError
                pendingImageOnly = true
                runCatching {
                    cameraLauncher.launch(uri)
                }.onFailure { err ->
                    targetFile.delete()
                    pendingCameraFile = null
                    pendingResult = null
                    pendingError = null
                    onError(err.localizedMessage ?: "Camera is unavailable on this device.")
                }
            }

            override fun pickDocument(
                imageOnly: Boolean,
                onResult: (PickedMediaFile?) -> Unit,
                onError: (String) -> Unit,
            ) {
                pendingResult = onResult
                pendingError = onError
                pendingImageOnly = imageOnly
                val mimeTypes = if (imageOnly) {
                    arrayOf("image/jpeg", "image/png", "image/webp")
                } else {
                    arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp")
                }
                runCatching {
                    documentPickerLauncher.launch(mimeTypes)
                }.onFailure { err ->
                    pendingResult = null
                    pendingError = null
                    onError(err.localizedMessage ?: "Unable to open file picker.")
                }
            }
        }
    }
}

@Composable
actual fun KoRemotePhoto(
    url: String?,
    contentDescription: String?,
    modifier: Modifier,
    bearerToken: String?,
    cacheKey: String?,
    contentScale: ContentScale,
    fallback: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val cleanUrl = url?.trim()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    val isPrivate = !bearerToken.isNullOrBlank()
    val resolvedKey = remember(cleanUrl, cacheKey, isPrivate) {
        cleanUrl?.let { RemotePhotoCache.keyFor(it, cacheKey, isPrivate) }
    }

    var bitmap by remember(resolvedKey) {
        mutableStateOf<Bitmap?>(resolvedKey?.let { RemotePhotoCache.getMemory(it) })
    }

    LaunchedEffect(resolvedKey, cleanUrl, bearerToken) {
        if (cleanUrl == null || resolvedKey == null) {
            bitmap = null
            return@LaunchedEffect
        }
        RemotePhotoCache.getMemory(resolvedKey)?.let { cached ->
            bitmap = cached
            return@LaunchedEffect
        }

        val fetched = withContext(Dispatchers.IO) {
            if (!isPrivate) {
                RemotePhotoCache.readDisk(context, resolvedKey)?.let { diskBmp ->
                    RemotePhotoCache.putMemory(resolvedKey, diskBmp)
                    return@withContext diskBmp
                }
            }
            fetchRemoteBitmap(
                context = context,
                url = cleanUrl,
                bearerToken = bearerToken,
                cacheKey = resolvedKey,
                allowDiskCache = !isPrivate,
            )
        }
        if (fetched != null) {
            bitmap = fetched
        }
    }

    AnimatedContent(
        targetState = bitmap,
        modifier = modifier,
        transitionSpec = {
            fadeIn(tween(durationMillis = 260)) togetherWith fadeOut(tween(durationMillis = 160))
        },
        label = "koRemotePhotoCrossfade",
    ) { loaded ->
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                fallback()
            }
        }
    }
}

@Composable
actual fun KoPickedImagePreview(
    bytes: ByteArray,
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale,
) {
    var bitmap by remember(bytes) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(bytes) {
        bitmap = withContext(Dispatchers.Default) {
            decodeSampledBitmap(bytes, maxDimension = 1280)
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        Box(modifier = modifier)
    }
}

@Composable
actual fun rememberDocumentOpener(): (fileName: String, mimeType: String, bytes: ByteArray, onError: (String) -> Unit) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { fileName, mimeType, bytes, onError ->
            runCatching {
                val safeName = fileName
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "document_${System.currentTimeMillis()}" }
                val previewDir = File(context.cacheDir, "document_previews").apply { mkdirs() }
                val targetFile = File(previewDir, safeName)
                targetFile.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
                val cleanMime = mimeType.trim()
                val resolvedMime = if (cleanMime.isBlank() || cleanMime.equals("application/octet-stream", ignoreCase = true)) {
                    inferDocumentMimeForOpener(safeName)
                } else {
                    cleanMime
                }
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, resolvedMime)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (viewIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(viewIntent)
                } else {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = resolvedMime
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Open $safeName").apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        },
                    )
                }
            }.onFailure { err ->
                onError(err.localizedMessage ?: "No app available to open this document.")
            }
        }
    }
}

internal fun inferDocumentMimeForOpener(fileName: String): String {
    val lower = fileName.lowercase()
    return when {
        lower.endsWith(".pdf") -> "application/pdf"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".webp") -> "image/webp"
        lower.endsWith(".gif") -> "image/gif"
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".doc") -> "application/msword"
        lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        lower.endsWith(".xls") -> "application/vnd.ms-excel"
        lower.endsWith(".xlsx") -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        lower.endsWith(".ppt") -> "application/vnd.ms-powerpoint"
        lower.endsWith(".pptx") -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        lower.endsWith(".txt") -> "text/plain"
        else -> "application/octet-stream"
    }
}

private fun preparePickedUri(
    context: Context,
    uri: Uri,
    imageOnly: Boolean,
): Result<PickedMediaFile> = runCatching {
    val resolver = context.contentResolver
    val detectedName = resolveDisplayName(context, uri)
    val detectedMime = resolver.getType(uri)
        ?: inferMimeFromName(detectedName)
        ?: if (imageOnly) "image/jpeg" else "application/octet-stream"

    val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
        ?: error("Unable to open the selected file.")
    if (rawBytes.isEmpty()) error("The selected file is empty.")

    val isPdf = detectedMime.equals("application/pdf", ignoreCase = true) ||
        detectedName.endsWith(".pdf", ignoreCase = true)
    val isImage = detectedMime.startsWith("image/", ignoreCase = true)

    if (imageOnly && !isImage) {
        error("Please select a JPG, PNG, or WebP image.")
    }
    if (!isImage && !isPdf) {
        error("Unsupported file format. Please choose a PDF, JPG, PNG, or WebP file.")
    }

    if (isPdf) {
        if (rawBytes.size.toLong() > KO_MAX_UPLOAD_BYTES) {
            error("PDF is ${formatFileSizeLabel(rawBytes.size.toLong())} — maximum allowed size is 5 MB.")
        }
        val cleanName = if (detectedName.endsWith(".pdf", ignoreCase = true)) {
            detectedName
        } else {
            "${detectedName.substringBeforeLast('.')}.pdf"
        }
        return@runCatching PickedMediaFile(
            fileName = cleanName,
            mimeType = "application/pdf",
            bytes = rawBytes,
        )
    }

    normalizeImageBytes(
        rawBytes = rawBytes,
        originalName = detectedName,
        originalMime = detectedMime,
    )
}

private fun prepareCameraCapture(file: File): Result<PickedMediaFile> = runCatching {
    try {
        val rawBytes = file.readBytes()
        if (rawBytes.isEmpty()) error("Captured photo was empty.")
        normalizeImageBytes(
            rawBytes = rawBytes,
            originalName = "camera_${System.currentTimeMillis()}.jpg",
            originalMime = "image/jpeg",
            exifFilePath = file.absolutePath,
        )
    } finally {
        file.delete()
    }
}

private fun normalizeImageBytes(
    rawBytes: ByteArray,
    originalName: String,
    originalMime: String,
    exifFilePath: String? = null,
): PickedMediaFile {
    val orientation = readExifOrientation(rawBytes, exifFilePath)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val width = bounds.outWidth
    val height = bounds.outHeight
    if (width <= 0 || height <= 0) {
        error("The selected file is not a readable image.")
    }

    val needsTransform = orientation != ExifInterface.ORIENTATION_NORMAL &&
        orientation != ExifInterface.ORIENTATION_UNDEFINED
    val exceedsDimension = maxOf(width, height) > MAX_IMAGE_DIMENSION_PX
    val exceedsCompressionThreshold = rawBytes.size.toLong() > PHOTO_COMPRESS_THRESHOLD_BYTES
    val isSupportedMime = originalMime.equals("image/jpeg", ignoreCase = true) ||
        originalMime.equals("image/jpg", ignoreCase = true) ||
        originalMime.equals("image/png", ignoreCase = true) ||
        originalMime.equals("image/webp", ignoreCase = true)

    if (!needsTransform && !exceedsDimension && !exceedsCompressionThreshold && isSupportedMime) {
        val safeMime = if (originalMime.equals("image/jpg", ignoreCase = true)) "image/jpeg" else originalMime.lowercase()
        val ext = when (safeMime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val cleanName = ensureExtension(originalName, ext)
        return PickedMediaFile(fileName = cleanName, mimeType = safeMime, bytes = rawBytes)
    }

    val decoded = decodeSampledBitmap(rawBytes, maxDimension = MAX_IMAGE_DIMENSION_PX)
        ?: error("Unable to process selected image.")
    val rotated = applyExifRotation(decoded, orientation)
    if (rotated !== decoded) decoded.recycle()

    val scaled = scaleBitmapIfNeeded(rotated, MAX_IMAGE_DIMENSION_PX)
    if (scaled !== rotated) rotated.recycle()

    var quality = 88
    var encoded = compressJpeg(scaled, quality)
    while (encoded.size.toLong() > KO_MAX_UPLOAD_BYTES && quality > 50) {
        quality -= 10
        encoded = compressJpeg(scaled, quality)
    }
    scaled.recycle()

    if (encoded.size.toLong() > KO_MAX_UPLOAD_BYTES) {
        error("Image is still larger than 5 MB after compression. Please pick a smaller image.")
    }

    val baseName = originalName.substringBeforeLast('.').ifBlank { "photo_${System.currentTimeMillis()}" }
    return PickedMediaFile(
        fileName = "$baseName.jpg",
        mimeType = "image/jpeg",
        bytes = encoded,
    )
}

private fun readExifOrientation(rawBytes: ByteArray, filePath: String?): Int = runCatching {
    val exif = when {
        !filePath.isNullOrBlank() -> ExifInterface(filePath)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.N -> ExifInterface(ByteArrayInputStream(rawBytes))
        else -> null
    }
    exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ?: ExifInterface.ORIENTATION_NORMAL
}.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val longest = maxOf(bitmap.width, bitmap.height)
    if (longest <= maxDimension) return bitmap
    val ratio = maxDimension.toFloat() / longest.toFloat()
    val newW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
    val newH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
}

private fun compressJpeg(bitmap: Bitmap, quality: Int): ByteArray {
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    return out.toByteArray()
}

private fun decodeSampledBitmap(bytes: ByteArray, maxDimension: Int): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    if (opts.outWidth <= 0 || opts.outHeight <= 0) return null

    var sampleSize = 1
    while ((opts.outWidth / sampleSize) > maxDimension * 2 || (opts.outHeight / sampleSize) > maxDimension * 2) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return runCatching {
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
    }.getOrNull()
}

private fun fetchRemoteBitmap(
    context: Context,
    url: String,
    bearerToken: String?,
    cacheKey: String,
    allowDiskCache: Boolean,
): Bitmap? {
    if (!isSecureOrLocalUrl(url)) return null
    var conn: HttpURLConnection? = null
    var completedCleanly = false
    fun effectivePort(u: URL): Int = if (u.port != -1) u.port else u.defaultPort

    return try {
        val originUrl = URL(url)
        var currentUrl = originUrl
        var sendAuth = !bearerToken.isNullOrBlank()
        var code = -1

        for (hop in 0..3) {
            conn?.disconnect()
            val activeConn = (currentUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 10_000
                readTimeout = 20_000
                setRequestProperty("Accept", "image/*, */*;q=0.8")
                setRequestProperty("User-Agent", "KoAkademyMobile/${currentKoClientAppVersion()}")
                setRequestProperty("X-KoAkademy-Client", "android")
                setRequestProperty("X-KoAkademy-App-Version", currentKoClientAppVersion())
                setRequestProperty("X-KoAkademy-App-Variant", currentKoClientAppVariant())
                if (sendAuth && !bearerToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
            }
            conn = activeConn
            code = activeConn.responseCode

            val isRedirect = code in 301..303 || code == 307 || code == 308
            if (!isRedirect || hop == 3) break

            val loc = activeConn.getHeaderField("Location")?.trim()?.takeIf { it.isNotEmpty() } ?: break
            val nextUrl = URL(currentUrl, loc)
            if (!isSecureOrLocalUrl(nextUrl.toString())) return null
            val sameOrigin = nextUrl.protocol.equals(originUrl.protocol, ignoreCase = true) &&
                nextUrl.host.equals(originUrl.host, ignoreCase = true) &&
                effectivePort(nextUrl) == effectivePort(originUrl)
            if (!sameOrigin || !nextUrl.path.startsWith("/api/", ignoreCase = true)) {
                sendAuth = false
            }
            currentUrl = nextUrl
        }

        val activeConn = conn ?: return null
        if (code !in 200..299) {
            runCatching { activeConn.errorStream?.close() }
            return null
        }
        val bytes = activeConn.inputStream.use { readBoundedBytes(it, maxBytes = 15 * 1024 * 1024) }
        completedCleanly = true
        if (bytes.isEmpty()) return null
        val bmp = decodeSampledBitmap(bytes, maxDimension = 1280) ?: return null
        RemotePhotoCache.putMemory(cacheKey, bmp)
        if (allowDiskCache) {
            RemotePhotoCache.writeDisk(context, cacheKey, bytes)
        }
        bmp
    } catch (_: Throwable) {
        null
    } finally {
        if (!completedCleanly) {
            conn?.disconnect()
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = cursor.getString(idx)?.trim()
                    if (!name.isNullOrEmpty()) return name
                }
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null }
        ?: "upload_${System.currentTimeMillis()}"
}

private fun inferMimeFromName(name: String): String? = when (name.substringAfterLast('.', "").lowercase()) {
    "pdf" -> "application/pdf"
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    "webp" -> "image/webp"
    else -> null
}

private fun ensureExtension(fileName: String, ext: String): String {
    val clean = fileName.trim().ifEmpty { "photo_${System.currentTimeMillis()}" }
    return if (clean.endsWith(".$ext", ignoreCase = true)) {
        clean
    } else {
        "${clean.substringBeforeLast('.')}.$ext"
    }
}

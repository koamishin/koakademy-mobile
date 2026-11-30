package com.example.myapplication.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.example.myapplication.server.CURRENT_MOBILE_VERSION
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_ICON_BYTES = 2 * 1024 * 1024
private const val MAX_STORED_PX = 384

/**
 * Disk + memory cache for fetched KoAkademy server icons and dominant brand-color extraction
 * when a server omits an explicit `theme_color`.
 */
object InstitutionIconStore {
    private val memoryCache = ConcurrentHashMap<String, Bitmap>()

    fun cacheFileFor(context: Context, iconUrl: String): File {
        val dir = File(context.filesDir, "institution_icons").apply { mkdirs() }
        val digest = MessageDigest.getInstance("SHA-256").digest(iconUrl.toByteArray(Charsets.UTF_8))
        val name = digest.take(12).joinToString("") { "%02x".format(it) } + ".png"
        return File(dir, name)
    }

    fun loadCachedBitmap(context: Context, iconUrl: String?): Bitmap? {
        val cleanUrl = iconUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        memoryCache[cleanUrl]?.let { return it }
        val file = cacheFileFor(context, cleanUrl)
        if (!file.exists()) return null
        val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return null
        memoryCache[cleanUrl] = decoded
        return decoded
    }

    suspend fun fetchAndCacheBitmap(context: Context, iconUrl: String?): Bitmap? = withContext(Dispatchers.IO) {
        val cleanUrl = iconUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return@withContext null
        loadCachedBitmap(context, cleanUrl)?.let { return@withContext it }

        val bytes = downloadImageBytes(cleanUrl) ?: return@withContext null
        val rawBitmap = runCatching {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull() ?: return@withContext null

        val normalized = normalizeBitmapSize(rawBitmap, MAX_STORED_PX)
        runCatching {
            val outFile = cacheFileFor(context, cleanUrl)
            ByteArrayOutputStream().use { pngOut ->
                normalized.compress(Bitmap.CompressFormat.PNG, 95, pngOut)
                outFile.writeBytes(pngOut.toByteArray())
            }
        }
        memoryCache[cleanUrl] = normalized
        normalized
    }

    fun extractDominantBrandHex(bitmap: Bitmap): String? {
        val sample = Bitmap.createScaledBitmap(bitmap, 32, 32, true)
        val bucketScores = FloatArray(24)
        val bucketSumR = FloatArray(24)
        val bucketSumG = FloatArray(24)
        val bucketSumB = FloatArray(24)
        val bucketWeight = FloatArray(24)
        val hsv = FloatArray(3)

        for (y in 0 until sample.height) {
            for (x in 0 until sample.width) {
                val pixel = sample.getPixel(x, y)
                val alpha = Color.alpha(pixel)
                if (alpha < 128) continue
                Color.colorToHSV(pixel, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]
                // Ignore neutral paper whites, deep blacks, and muddy grays.
                if (sat < 0.22f || value < 0.16f || (value > 0.94f && sat < 0.25f)) continue

                val bucket = ((hue / 15f).toInt()).coerceIn(0, 23)
                val weight = (alpha / 255f) * (0.4f + sat * 1.6f) * (0.5f + value * 0.5f)
                bucketScores[bucket] += weight
                bucketSumR[bucket] += Color.red(pixel) * weight
                bucketSumG[bucket] += Color.green(pixel) * weight
                bucketSumB[bucket] += Color.blue(pixel) * weight
                bucketWeight[bucket] += weight
            }
        }

        val bestBucket = bucketScores.indices.maxByOrNull { bucketScores[it] } ?: return null
        val totalWeight = bucketWeight[bestBucket]
        if (totalWeight <= 0f) return null

        val r = (bucketSumR[bestBucket] / totalWeight).toInt().coerceIn(0, 255)
        val g = (bucketSumG[bestBucket] / totalWeight).toInt().coerceIn(0, 255)
        val b = (bucketSumB[bestBucket] / totalWeight).toInt().coerceIn(0, 255)
        return "#%02X%02X%02X".format(r, g, b)
    }

    private fun downloadImageBytes(urlString: String): ByteArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("Accept", "image/*,*/*;q=0.8")
                setRequestProperty("User-Agent", "KoAkademyMobile/$CURRENT_MOBILE_VERSION")
            }
            if (conn.responseCode !in 200..299) return null
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            conn.inputStream.use { input ->
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    if (out.size() + read > MAX_ICON_BYTES) return null
                    out.write(buf, 0, read)
                }
            }
            out.toByteArray()
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun normalizeBitmapSize(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxEdge || largest <= 0) return bitmap
        val scale = maxEdge.toFloat() / largest
        val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}

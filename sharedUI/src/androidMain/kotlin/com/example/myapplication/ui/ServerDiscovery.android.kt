package com.example.myapplication.ui

import com.example.myapplication.server.BundledSchoolDirectory
import com.example.myapplication.server.CURRENT_MOBILE_VERSION
import com.example.myapplication.server.SchoolDirectoryEntry
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.extractIconUrlFromHtml
import com.example.myapplication.server.isMobileVersionCompatible
import com.example.myapplication.server.normalizeServerUrl
import com.example.myapplication.server.parseInstitutionManifestJson
import com.example.myapplication.server.parseSchoolDirectoryJson
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_HTML_PEEK_CHARS = 131_072

actual suspend fun probeKoAkademyServer(
    rawUrl: String,
    fallbackBrand: WhiteLabelBrand,
): ServerProbeResult = withContext(Dispatchers.IO) {
    val baseUrl = normalizeServerUrl(rawUrl)
        ?: return@withContext ServerProbeResult.Failure("Enter a valid host, e.g. portal.school.edu.ph")

    val endpoints = listOf(
        "$baseUrl/api/v1/public/mobile-config",
        "$baseUrl/api/v1/public/settings",
    )

    var lastError = "Unable to reach $baseUrl"
    for ((index, endpoint) in endpoints.withIndex()) {
        val outcome = fetchText(endpoint, accept = "application/json")
        when {
            outcome.code in 200..299 && outcome.body.contains('{') -> {
                val parsed = parseInstitutionManifestJson(
                    serverUrl = baseUrl,
                    json = outcome.body,
                    fallback = fallbackBrand,
                )
                if (!isMobileVersionCompatible(CURRENT_MOBILE_VERSION, parsed.minMobileVersion)) {
                    return@withContext ServerProbeResult.Failure(
                        "${parsed.name} requires KoAkademy Mobile v${parsed.minMobileVersion}+ (you have v$CURRENT_MOBILE_VERSION).",
                    )
                }
                val discoveredIcon = parsed.iconUrl ?: discoverHtmlOrRootIcon(baseUrl)
                return@withContext ServerProbeResult.Success(parsed.copy(iconUrl = discoveredIcon))
            }

            outcome.code == 404 && index == 0 -> {
                // Server is on an older KoAkademy release without /mobile-config; try /settings next.
                continue
            }

            outcome.code > 0 -> {
                lastError = "Server returned HTTP ${outcome.code} at $endpoint"
            }

            outcome.error != null -> {
                lastError = outcome.error
            }
        }
    }
    ServerProbeResult.Failure(lastError)
}

actual suspend fun fetchSchoolDirectory(
    directoryUrl: String,
): List<SchoolDirectoryEntry> = withContext(Dispatchers.IO) {
    val outcome = fetchText(directoryUrl, accept = "application/json")
    val remote = if (outcome.code in 200..299 && outcome.body.contains("schools")) {
        parseSchoolDirectoryJson(outcome.body)
    } else {
        emptyList()
    }
    if (remote.isEmpty()) {
        BundledSchoolDirectory.entries
    } else {
        // Keep bundled local dev and KoAkademy preview options alongside remote directory schools.
        val seenUrls = remote.map { it.serverUrl }.toSet()
        val extras = BundledSchoolDirectory.entries.filter { it.serverUrl !in seenUrls }
        remote + extras
    }
}

private fun discoverHtmlOrRootIcon(baseUrl: String): String? {
    val home = fetchText("$baseUrl/", accept = "text/html,application/xhtml+xml")
    if (home.code in 200..299 && home.body.isNotBlank()) {
        extractIconUrlFromHtml(baseUrl, home.body)?.let { return it }
    }

    val candidates = listOf(
        "$baseUrl/apple-touch-icon.png",
        "$baseUrl/favicon.png",
        "$baseUrl/favicon.ico",
    )
    return candidates.firstOrNull { urlExistsAsImage(it) }
}

private data class HttpResponse(
    val code: Int,
    val body: String = "",
    val error: String? = null,
)

private fun fetchText(endpoint: String, accept: String): HttpResponse {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 5_000
            readTimeout = 5_000
            setRequestProperty("Accept", accept)
            setRequestProperty("User-Agent", "KoAkademyMobile/$CURRENT_MOBILE_VERSION")
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { reader ->
            val buf = CharArray(MAX_HTML_PEEK_CHARS)
            var total = 0
            while (total < buf.size) {
                val read = reader.read(buf, total, buf.size - total)
                if (read <= 0) break
                total += read
            }
            String(buf, 0, total)
        }.orEmpty()
        HttpResponse(code = code, body = text)
    } catch (e: IOException) {
        HttpResponse(code = -1, error = e.localizedMessage ?: "Connection failed")
    } catch (e: Exception) {
        HttpResponse(code = -1, error = e.localizedMessage ?: "Invalid server address")
    } finally {
        conn?.disconnect()
    }
}

private fun urlExistsAsImage(endpoint: String): Boolean {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 3_500
            readTimeout = 3_500
            setRequestProperty("User-Agent", "KoAkademyMobile/$CURRENT_MOBILE_VERSION")
        }
        val code = conn.responseCode
        val type = conn.contentType?.lowercase().orEmpty()
        if (code !in 200..299 || ("text/html" in type)) return false
        val firstByte = conn.inputStream?.use { it.read() } ?: -1
        firstByte >= 0
    } catch (_: Exception) {
        false
    } finally {
        conn?.disconnect()
    }
}

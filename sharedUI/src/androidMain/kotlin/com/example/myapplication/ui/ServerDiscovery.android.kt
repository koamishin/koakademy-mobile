package com.example.myapplication.ui

import com.example.myapplication.server.CURRENT_MOBILE_VERSION
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.extractIconUrlFromHtml
import com.example.myapplication.server.isMobileVersionCompatible
import com.example.myapplication.server.normalizeServerUrl
import com.example.myapplication.server.parseInstitutionManifestJson
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

    var lastError: KoApiError? = null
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

            outcome.code in 200..299 -> {
                lastError = buildDecodeApiError(
                    actionLabel = "Unexpected response from server config",
                    method = "GET",
                    endpointUrl = endpoint,
                    httpStatus = outcome.code,
                    body = outcome.body,
                    parseError = "Response did not contain a JSON object",
                    contentType = outcome.contentType,
                    finalUrl = outcome.finalUrl,
                    requestIdHeader = outcome.requestId,
                    durationMs = outcome.durationMs,
                    timestamp = outcome.timestamp,
                )
            }

            outcome.code == 404 && index == 0 -> {
                // Server is on an older KoAkademy release without /mobile-config; try /settings next.
                continue
            }

            outcome.code > 0 -> {
                lastError = buildHttpApiError(
                    actionLabel = "Unable to connect to campus server",
                    method = "GET",
                    endpointUrl = endpoint,
                    httpStatus = outcome.code,
                    httpReason = outcome.httpReason,
                    body = outcome.body,
                    contentType = outcome.contentType,
                    finalUrl = outcome.finalUrl,
                    requestIdHeader = outcome.requestId,
                    durationMs = outcome.durationMs,
                    timestamp = outcome.timestamp,
                )
            }

            else -> {
                lastError = buildNetworkApiError(
                    actionLabel = "Unable to reach $baseUrl",
                    method = "GET",
                    endpointUrl = endpoint,
                    exceptionClass = outcome.exceptionClass,
                    exceptionMessage = outcome.error,
                    durationMs = outcome.durationMs,
                    timestamp = outcome.timestamp,
                    timeoutSeconds = 8,
                )
            }
        }
    }

    val recordedError = lastError
    if (recordedError != null) {
        KoErrorDiagnosticsStore.record(recordedError)
        logApiDiagnostic(recordedError)
        ServerProbeResult.Failure(reason = recordedError.compactBannerMessage, error = recordedError)
    } else {
        ServerProbeResult.Failure("Unable to reach $baseUrl")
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
    val httpReason: String? = null,
    val contentType: String? = null,
    val finalUrl: String? = null,
    val requestId: String? = null,
    val exceptionClass: String? = null,
    val durationMs: Long = 0L,
    val timestamp: String = SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date()),
)

private fun fetchText(endpoint: String, accept: String): HttpResponse {
    var conn: HttpURLConnection? = null
    val startedAt = System.currentTimeMillis()
    val timestamp = SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date())
    return try {
        conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", accept)
            setRequestProperty("X-Requested-With", "XMLHttpRequest")
            setRequestProperty("User-Agent", "KoAkademyMobile/${currentKoClientAppVersion()}")
        }
        val code = conn.responseCode
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        val contentType = conn.contentType?.trim()?.takeIf { it.isNotEmpty() }
        val finalUrl = conn.url?.toString()?.takeIf { it.isNotBlank() }
        val httpReason = runCatching { conn.responseMessage }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        val requestId = listOf("X-Request-Id", "X-Correlation-Id", "X-Trace-Id", "CF-Ray")
            .firstNotNullOfOrNull { conn.getHeaderField(it)?.trim()?.takeIf { v -> v.isNotEmpty() } }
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
        HttpResponse(
            code = code,
            body = text,
            httpReason = httpReason,
            contentType = contentType,
            finalUrl = finalUrl,
            requestId = requestId,
            durationMs = durationMs,
            timestamp = timestamp,
        )
    } catch (e: IOException) {
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        HttpResponse(
            code = -1,
            error = e.localizedMessage ?: "Connection failed",
            exceptionClass = e::class.java.simpleName,
            durationMs = durationMs,
            timestamp = timestamp,
        )
    } catch (e: Exception) {
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        HttpResponse(
            code = -1,
            error = e.localizedMessage ?: "Invalid server address",
            exceptionClass = e::class.java.simpleName,
            durationMs = durationMs,
            timestamp = timestamp,
        )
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
            setRequestProperty("User-Agent", "KoAkademyMobile/${currentKoClientAppVersion()}")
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

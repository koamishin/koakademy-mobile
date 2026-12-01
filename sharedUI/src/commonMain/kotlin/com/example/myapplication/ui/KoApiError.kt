package com.example.myapplication.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** High-level classification for every mobile network, HTTP, and payload error. */
enum class KoErrorCategory(val title: String) {
    NoInternet("No internet connection"),
    DnsError("Server not found"),
    ConnectionRefused("Server unreachable"),
    Timeout("Request timed out"),
    SslError("Secure connection failed"),
    Unauthorized("Session expired"),
    Forbidden("Access denied"),
    NotFound("Endpoint not found"),
    Validation("Validation error"),
    RateLimited("Too many requests"),
    ServerError("Internal server error"),
    BadGateway("Server unavailable"),
    DecodeError("Unexpected server response"),
    Unknown("Request failed"),
}

/**
 * Rich, sanitized diagnostic record for any failed network call, HTTP response, or JSON decode error.
 * Never holds auth tokens, passwords, or raw Authorization headers.
 */
data class KoApiError(
    val category: KoErrorCategory,
    val headline: String,
    val detail: String,
    val suggestion: String,
    val httpStatus: Int? = null,
    val httpReason: String? = null,
    val method: String? = null,
    val endpoint: String? = null,
    val serverHost: String? = null,
    val finalUrl: String? = null,
    val contentType: String? = null,
    val requestId: String? = null,
    val serverException: String? = null,
    val validationErrors: List<String> = emptyList(),
    val rawSnippet: String? = null,
    val exceptionName: String? = null,
    val durationMs: Long? = null,
    val timestamp: String = "",
    val isRetryable: Boolean = true,
    val requiresReauth: Boolean = false,
    val unsupported: Boolean = false,
) {
    /** Compact status tag shown in error chips and diagnostics headers (e.g. `HTTP 500`, `Timeout`). */
    val statusBadgeLabel: String
        get() = when {
            httpStatus != null && httpStatus > 0 -> "HTTP $httpStatus"
            category == KoErrorCategory.Timeout -> "Timeout"
            category == KoErrorCategory.NoInternet -> "Offline"
            category == KoErrorCategory.DnsError -> "DNS Error"
            category == KoErrorCategory.ConnectionRefused -> "Unreachable"
            category == KoErrorCategory.SslError -> "SSL/TLS"
            category == KoErrorCategory.DecodeError -> "Decode Error"
            else -> "Error"
        }

    /** Short endpoint label like `GET /api/v1/student/portal`. */
    val requestLabel: String?
        get() {
            val cleanEndpoint = endpoint?.takeIf { it.isNotBlank() } ?: return null
            return if (!method.isNullOrBlank()) "$method $cleanEndpoint" else cleanEndpoint
        }

    /**
     * Concise, informative message suitable for banners, snackbars, and `Result.failure` exceptions
     * so users immediately see what failed and where — even before opening full diagnostics.
     */
    val compactBannerMessage: String
        get() = buildString {
            append(detail.ifBlank { headline })
            val tags = buildList {
                if (httpStatus != null && httpStatus > 0 && !detail.contains("HTTP $httpStatus", ignoreCase = true)) {
                    add("HTTP $httpStatus")
                }
                val ep = endpoint?.takeIf { it.isNotBlank() }
                if (ep != null && !detail.contains(ep, ignoreCase = true)) {
                    add(ep)
                }
                if (!requestId.isNullOrBlank() && !detail.contains(requestId, ignoreCase = true)) {
                    add("Ref $requestId")
                }
            }
            if (tags.isNotEmpty()) {
                append(" (")
                append(tags.joinToString(" · "))
                append(")")
            }
        }

    /** Formats a sanitized, copy-ready troubleshooting report for developers or campus IT support. */
    fun toDiagnosticReport(): String = buildString {
        appendLine("KoAkademy Mobile Error Diagnostics")
        appendLine("──────────────────────────────────")
        append("Status: ")
        append(category.title)
        if (httpStatus != null && httpStatus > 0) {
            append(" (HTTP $httpStatus")
            if (!httpReason.isNullOrBlank()) append(" $httpReason")
            append(")")
        }
        appendLine()
        if (timestamp.isNotBlank() || durationMs != null) {
            append("When: ")
            append(timestamp.ifBlank { "Just now" })
            if (durationMs != null) append(" · ${durationMs} ms")
            appendLine()
        }
        requestLabel?.let { appendLine("Request: $it") }
        serverHost?.takeIf { it.isNotBlank() }?.let { appendLine("Server: $it") }
        finalUrl?.takeIf { it.isNotBlank() }?.let { appendLine("Redirected to: $it") }
        contentType?.takeIf { it.isNotBlank() }?.let { appendLine("Content-Type: $it") }
        requestId?.takeIf { it.isNotBlank() }?.let { appendLine("Request ID: $it") }
        exceptionName?.takeIf { it.isNotBlank() }?.let { appendLine("Client Exception: $it") }
        appendLine()
        appendLine("Summary: $detail")
        serverException?.takeIf { it.isNotBlank() }?.let {
            appendLine("Server Exception: $it")
        }
        if (validationErrors.isNotEmpty()) {
            appendLine("Validation Errors:")
            validationErrors.forEach { appendLine("  • $it") }
        }
        if (suggestion.isNotBlank()) {
            appendLine("Suggested Action: $suggestion")
        }
        rawSnippet?.takeIf { it.isNotBlank() }?.let {
            appendLine()
            appendLine("Response Preview:")
            appendLine(it)
        }
    }.trimEnd()
}

/** Exception wrapper that carries full [KoApiError] metadata through `Result<T>` APIs. */
class KoApiException(val apiError: KoApiError) : Exception(apiError.compactBannerMessage)

/** Extracts a structured [KoApiError] if this throwable came from [KoApiException], or wraps it cleanly. */
fun Throwable.asKoApiError(fallbackAction: String = "Request failed"): KoApiError = when (this) {
    is KoApiException -> apiError
    else -> KoApiError(
        category = KoErrorCategory.Unknown,
        headline = fallbackAction,
        detail = message?.takeIf { it.isNotBlank() } ?: fallbackAction,
        suggestion = "Try again in a moment or inspect Connection & error log in Settings.",
        exceptionName = this::class.simpleName,
    )
}

/**
 * Thread-safe in-memory ring buffer of recent failed API calls (newest first) so users,
 * admins, and developers can inspect exactly why a fetch or action failed.
 */
object KoErrorDiagnosticsStore {
    private const val MAX_ENTRIES = 25
    private val _entries = MutableStateFlow<List<KoApiError>>(emptyList())
    val entries: StateFlow<List<KoApiError>> = _entries.asStateFlow()

    val latest: KoApiError?
        get() = _entries.value.firstOrNull()

    fun record(error: KoApiError) {
        while (true) {
            val current = _entries.value
            val updated = (listOf(error) + current).take(MAX_ENTRIES)
            if (_entries.compareAndSet(current, updated)) break
        }
    }

    fun clear() {
        _entries.value = emptyList()
    }

    fun exportAllReports(): String {
        val snapshot = _entries.value
        if (snapshot.isEmpty()) return "No API errors recorded in this session."
        return snapshot.mapIndexed { index, err ->
            "[#${index + 1}] ${err.toDiagnosticReport()}"
        }.joinToString("\n\n══════════════════════════════════\n\n")
    }
}

private val GENERIC_SERVER_MESSAGES = setOf(
    "server error",
    "internal server error",
    "an internal server error occurred",
    "an internal server error occurred.",
    "something went wrong",
    "something went wrong.",
    "whoops, looks like something went wrong.",
    "whoops! something went wrong.",
    "unexpected error",
    "unexpected error.",
    "error",
)

private val GENERIC_VALIDATION_MESSAGES = setOf(
    "the given data was invalid.",
    "the given data was invalid",
    "validation failed.",
    "validation failed",
    "validation error.",
    "validation error",
)

private val SENSITIVE_QUERY_KEYS = setOf(
    "token", "access_token", "auth", "password", "passwd", "secret", "code", "api_key", "key",
)

private val SENSITIVE_JSON_VALUE_REGEX = Regex(
    """("(?:token|access_token|refresh_token|password|password_confirmation|secret|authorization)"\s*:\s*")([^"]*)(")""",
    RegexOption.IGNORE_CASE,
)

private val HTML_TAG_REGEX = Regex("<[^>]+>")
private val HTML_SCRIPT_STYLE_REGEX = Regex("<(script|style)[^>]*>[\\s\\S]*?</\\1>", RegexOption.IGNORE_CASE)
private val HTML_TITLE_REGEX = Regex("<title[^>]*>([\\s\\S]*?)</title>", RegexOption.IGNORE_CASE)
private val HTML_H1_REGEX = Regex("<h1[^>]*>([\\s\\S]*?)</h1>", RegexOption.IGNORE_CASE)
private val PHP_ERROR_REGEX = Regex(
    """((?:Fatal error|Parse error|Uncaught [A-Za-z0-9_\\]+|SQLSTATE\[[^\]]+\]|Allowed memory size|Maximum execution time)[^\n]{0,260})""",
    RegexOption.IGNORE_CASE,
)

private fun extractPhpErrorSnippet(raw: String): String? {
    val plain = HTML_SCRIPT_STYLE_REGEX.replace(raw, " ")
        .let { HTML_TAG_REGEX.replace(it, "") }
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
    return PHP_ERROR_REGEX.find(plain)
        ?.groupValues
        ?.getOrNull(1)
        ?.replace(Regex("\\s+"), " ")
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}

internal fun extractHostFromUrl(url: String?): String? {
    val clean = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val withoutScheme = clean.substringAfter("://", clean)
    return withoutScheme.substringBefore('/').takeIf { it.isNotBlank() }
}

internal fun sanitizeEndpointPath(url: String?): String? {
    val clean = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val afterScheme = clean.substringAfter("://", clean)
    val pathAndQuery = if ('/' in afterScheme) "/" + afterScheme.substringAfter('/') else "/"
    val path = pathAndQuery.substringBefore('?')
    val query = pathAndQuery.substringAfter('?', "")
    if (query.isEmpty()) return path
    val safeParams = query.split('&').mapNotNull { part ->
        val trimmed = part.trim()
        if (trimmed.isEmpty()) return@mapNotNull null
        val key = trimmed.substringBefore('=').lowercase()
        if (key in SENSITIVE_QUERY_KEYS) {
            "${trimmed.substringBefore('=')}=[redacted]"
        } else {
            trimmed
        }
    }
    return if (safeParams.isEmpty()) path else "$path?${safeParams.joinToString("&")}"
}

internal fun sanitizeRawBodySnippet(raw: String?, maxChars: Int = 1_100): String? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val looksHtml = trimmed.startsWith("<") || trimmed.contains("<html", ignoreCase = true) || trimmed.contains("<!doctype", ignoreCase = true)
    val cleaned = if (looksHtml) {
        HTML_SCRIPT_STYLE_REGEX.replace(trimmed, " ")
            .let { HTML_TAG_REGEX.replace(it, " ") }
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace(Regex("\\s+"), " ")
            .trim()
    } else {
        trimmed
    }
    val redacted = SENSITIVE_JSON_VALUE_REGEX.replace(cleaned) { m ->
        "${m.groupValues[1]}[redacted]${m.groupValues[3]}"
    }
    return if (redacted.length > maxChars) redacted.take(maxChars) + "…" else redacted
}

internal data class ParsedServerErrorBody(
    val primaryMessage: String? = null,
    val secondaryDetail: String? = null,
    val serverException: String? = null,
    val validationErrors: List<String> = emptyList(),
    val requestId: String? = null,
    val isGenericMessage: Boolean = false,
    val looksLikeHtml: Boolean = false,
)

/**
 * Inspects JSON (Laravel, Sanctum, RFC 7807, KoAkademy custom errors) or HTML/PHP error responses
 * and pulls out every useful diagnostic field instead of stopping at `{"message": "..."}`.
 */
internal fun parseServerErrorBody(body: String): ParsedServerErrorBody {
    if (body.isBlank()) return ParsedServerErrorBody()
    val trimmed = body.trim()
    val parsedJson = parseKoJson(trimmed) as? KoJson.Obj
    if (parsedJson != null) {
        val rawMessage = parsedJson.str("message")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("error_description")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("title")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("status_message")?.trim()?.takeIf { it.isNotEmpty() }

        val nestedErrorObj = parsedJson.obj("error")
        val nestedErrorText = nestedErrorObj?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
            ?: nestedErrorObj?.str("detail")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("error")?.trim()?.takeIf { it.isNotEmpty() }

        val secondaryDetail = listOfNotNull(
            nestedErrorText,
            parsedJson.str("detail")?.trim()?.takeIf { it.isNotEmpty() },
            parsedJson.str("details")?.trim()?.takeIf { it.isNotEmpty() },
            parsedJson.str("reason")?.trim()?.takeIf { it.isNotEmpty() },
            parsedJson.str("debug")?.trim()?.takeIf { it.isNotEmpty() },
            parsedJson.str("hint")?.trim()?.takeIf { it.isNotEmpty() },
            parsedJson.str("description")?.trim()?.takeIf { it.isNotEmpty() },
        ).firstOrNull { !it.equals(rawMessage, ignoreCase = true) }

        val exceptionClass = parsedJson.str("exception")?.trim()?.takeIf { it.isNotEmpty() }
        val fileRaw = parsedJson.str("file")?.trim()?.takeIf { it.isNotEmpty() }
        val lineRaw = parsedJson.str("line")?.trim()?.takeIf { it.isNotEmpty() }
        val serverException = buildString {
            if (exceptionClass != null) {
                append(exceptionClass.substringAfterLast('\\'))
            }
            if (fileRaw != null) {
                val shortFile = shortenServerFilePath(fileRaw)
                if (isNotEmpty()) append(" in ")
                append(shortFile)
                if (lineRaw != null) append(":$lineRaw")
            }
        }.takeIf { it.isNotBlank() }

        val validationErrors = extractValidationErrors(parsedJson)

        val requestId = parsedJson.str("request_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("trace_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("correlation_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("error_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: parsedJson.str("incident_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: nestedErrorObj?.str("request_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: nestedErrorObj?.str("code")?.trim()?.takeIf { it.isNotEmpty() }

        val normalizedMsg = rawMessage?.lowercase()?.trim().orEmpty()
        val isGeneric = normalizedMsg in GENERIC_SERVER_MESSAGES

        return ParsedServerErrorBody(
            primaryMessage = rawMessage,
            secondaryDetail = secondaryDetail,
            serverException = serverException,
            validationErrors = validationErrors,
            requestId = requestId,
            isGenericMessage = isGeneric,
            looksLikeHtml = false,
        )
    }

    // Non-JSON body: check for PHP fatal/SQL errors, HTML <title>/<h1>, or plain text
    val looksHtml = trimmed.startsWith("<") || trimmed.contains("<html", ignoreCase = true) || trimmed.contains("<!doctype", ignoreCase = true)
    val phpMatch = extractPhpErrorSnippet(trimmed)
    val htmlTitle = if (looksHtml) {
        HTML_TITLE_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
            ?.let { HTML_TAG_REGEX.replace(it, " ").replace(Regex("\\s+"), " ").trim() }
            ?.takeIf { it.isNotEmpty() }
    } else {
        null
    }
    val htmlHeading = if (looksHtml) {
        HTML_H1_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
            ?.let { HTML_TAG_REGEX.replace(it, " ").replace(Regex("\\s+"), " ").trim() }
            ?.takeIf { it.isNotEmpty() && !it.equals(htmlTitle, ignoreCase = true) }
    } else {
        null
    }

    val primary = phpMatch
        ?: htmlTitle
        ?: htmlHeading
        ?: trimmed.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(180)

    val secondary = when {
        phpMatch != null && htmlTitle != null && !phpMatch.contains(htmlTitle, ignoreCase = true) -> htmlTitle
        htmlHeading != null && primary != htmlHeading -> htmlHeading
        else -> null
    }

    return ParsedServerErrorBody(
        primaryMessage = primary,
        secondaryDetail = secondary,
        serverException = phpMatch,
        isGenericMessage = primary?.lowercase()?.trim() in GENERIC_SERVER_MESSAGES,
        looksLikeHtml = looksHtml,
    )
}

private fun shortenServerFilePath(raw: String): String {
    val normalized = raw.replace('\\', '/')
    for (marker in listOf("/app/", "/routes/", "/resources/", "/database/", "/vendor/")) {
        val idx = normalized.indexOf(marker)
        if (idx >= 0) return normalized.substring(idx + 1)
    }
    return normalized.substringAfterLast('/')
}

private fun extractValidationErrors(root: KoJson.Obj): List<String> {
    val out = mutableListOf<String>()
    val errorsField = root["errors"] ?: root.obj("data")?.get("errors")
    when (errorsField) {
        is KoJson.Obj -> {
            errorsField.fields.forEach { (field, value) ->
                val prettyField = field.replace('_', ' ').replaceFirstChar { it.uppercaseChar() }
                when (value) {
                    is KoJson.Arr -> value.items.forEach { item ->
                        val msg = (item as? KoJson.Str)?.value?.trim()?.takeIf { it.isNotEmpty() }
                        if (msg != null) {
                            out.add(if (msg.contains(field, ignoreCase = true) || msg.contains(prettyField, ignoreCase = true)) msg else "$prettyField: $msg")
                        }
                    }
                    is KoJson.Str -> value.value.trim().takeIf { it.isNotEmpty() }?.let { msg ->
                        out.add(if (msg.contains(field, ignoreCase = true)) msg else "$prettyField: $msg")
                    }
                    else -> Unit
                }
            }
        }
        is KoJson.Arr -> {
            errorsField.items.forEach { item ->
                when (item) {
                    is KoJson.Str -> item.value.trim().takeIf { it.isNotEmpty() }?.let(out::add)
                    is KoJson.Obj -> {
                        val msg = item.str("message") ?: item.str("detail") ?: item.str("error")
                        msg?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
                    }
                    else -> Unit
                }
            }
        }
        else -> Unit
    }
    return out.distinct().take(8)
}

/**
 * Builds a rich [KoApiError] from a non-2xx HTTP response with full diagnostic metadata.
 */
internal fun buildHttpApiError(
    actionLabel: String,
    method: String,
    endpointUrl: String,
    httpStatus: Int,
    httpReason: String? = null,
    body: String = "",
    contentType: String? = null,
    finalUrl: String? = null,
    requestIdHeader: String? = null,
    retryAfterHeader: String? = null,
    durationMs: Long? = null,
    timestamp: String = "",
): KoApiError {
    val parsed = parseServerErrorBody(body)
    val path = sanitizeEndpointPath(endpointUrl)
    val host = extractHostFromUrl(endpointUrl)
    val redirectedTo = finalUrl?.takeIf {
        it.isNotBlank() && !it.equals(endpointUrl, ignoreCase = true)
    }?.let { sanitizeEndpointPath(it) ?: it }
    val requestId = requestIdHeader?.trim()?.takeIf { it.isNotEmpty() } ?: parsed.requestId
    val cleanSnippet = sanitizeRawBodySnippet(body)
    val isUnsupported = httpStatus == 404 || httpStatus == 405 || httpStatus == 501

    val category = when (httpStatus) {
        401 -> KoErrorCategory.Unauthorized
        403 -> KoErrorCategory.Forbidden
        404, 405, 501 -> KoErrorCategory.NotFound
        400, 422 -> KoErrorCategory.Validation
        429 -> KoErrorCategory.RateLimited
        502, 503, 504, in 520..526 -> KoErrorCategory.BadGateway
        in 500..599 -> KoErrorCategory.ServerError
        else -> KoErrorCategory.Unknown
    }

    val headline = when (category) {
        KoErrorCategory.Unauthorized -> "Session expired (HTTP 401)"
        KoErrorCategory.Forbidden -> "Access denied (HTTP 403)"
        KoErrorCategory.NotFound -> "Endpoint unavailable (HTTP $httpStatus)"
        KoErrorCategory.Validation -> "Validation failed (HTTP $httpStatus)"
        KoErrorCategory.RateLimited -> "Too many requests (HTTP 429)"
        KoErrorCategory.BadGateway -> when (httpStatus) {
            502 -> "Bad gateway (HTTP 502)"
            503 -> "Service unavailable (HTTP 503)"
            504 -> "Gateway timed out (HTTP 504)"
            else -> "Server proxy error (HTTP $httpStatus)"
        }
        KoErrorCategory.ServerError -> "Server error (HTTP $httpStatus)"
        else -> "$actionLabel (HTTP $httpStatus)"
    }

    val detail = when {
        // 422 Validation: surface the first concrete field error instead of generic "The given data was invalid."
        category == KoErrorCategory.Validation && parsed.validationErrors.isNotEmpty() -> {
            val first = parsed.validationErrors.first()
            val extraCount = parsed.validationErrors.size - 1
            if (extraCount > 0) "$first (+$extraCount more)" else first
        }

        // Generic 500 message like "An internal server error occurred." — promote hidden error/exception if available!
        category == KoErrorCategory.ServerError && parsed.isGenericMessage -> when {
            !parsed.secondaryDetail.isNullOrBlank() -> parsed.secondaryDetail
            !parsed.serverException.isNullOrBlank() -> "${parsed.primaryMessage ?: "Internal server error"} — ${parsed.serverException}"
            else -> buildString {
                append(parsed.primaryMessage ?: "An internal server error occurred")
                if (!path.isNullOrBlank()) {
                    append(" while loading $path")
                }
                append(". The campus server hid exception details.")
            }
        }

        // Non-generic message from server + optional extra context
        !parsed.primaryMessage.isNullOrBlank() && parsed.primaryMessage.lowercase() !in GENERIC_VALIDATION_MESSAGES -> {
            buildString {
                append(parsed.primaryMessage)
                if (!parsed.secondaryDetail.isNullOrBlank() &&
                    !parsed.primaryMessage.contains(parsed.secondaryDetail, ignoreCase = true)
                ) {
                    append(" — ")
                    append(parsed.secondaryDetail)
                }
            }
        }

        !parsed.secondaryDetail.isNullOrBlank() -> parsed.secondaryDetail

        category == KoErrorCategory.Unauthorized ->
            "Your login token expired or was revoked. Please sign in again."

        category == KoErrorCategory.Forbidden ->
            "Your account does not have permission to access ${path ?: "this resource"}."

        category == KoErrorCategory.NotFound ->
            "This campus server does not expose ${path ?: "this endpoint"} (HTTP $httpStatus)."

        category == KoErrorCategory.RateLimited -> {
            val retryHint = retryAfterHeader?.trim()?.takeIf { it.isNotEmpty() }
            if (retryHint != null) {
                "Rate limit reached on ${path ?: "server"}. Please wait ${retryHint}s before retrying."
            } else {
                "Too many requests sent to ${path ?: "the server"}. Please pause briefly and try again."
            }
        }

        category == KoErrorCategory.BadGateway ->
            "The campus web server or reverse proxy returned HTTP $httpStatus while reaching ${path ?: "the app backend"}."

        category == KoErrorCategory.ServerError ->
            "The campus server crashed while handling $method ${path ?: endpointUrl} (HTTP $httpStatus)."

        else -> "$actionLabel — server returned HTTP $httpStatus."
    }

    val suggestion = when (category) {
        KoErrorCategory.Unauthorized ->
            "Tap \"Sign in\" to refresh your campus session token."
        KoErrorCategory.Forbidden ->
            "Confirm your account role and permissions with your campus registrar or IT admin."
        KoErrorCategory.NotFound ->
            "Your campus server may be running an older KoAkademy version that hasn't enabled this route yet."
        KoErrorCategory.Validation ->
            "Review the highlighted details above and submit again."
        KoErrorCategory.RateLimited ->
            "Wait a few seconds before retrying."
        KoErrorCategory.BadGateway ->
            "The campus server may be restarting, overloaded, or behind an unreachable proxy. Wait 15–30 seconds and tap Retry."
        KoErrorCategory.ServerError -> buildString {
            append("Retry in a moment. If it keeps failing, share this report with campus IT or check the server log (`storage/logs/laravel.log`)")
            if (timestamp.isNotBlank()) append(" around $timestamp")
            if (!path.isNullOrBlank()) append(" for $method $path")
            if (!requestId.isNullOrBlank()) append(" (Ref: $requestId)")
            append(".")
        }
        else -> "Retry the request. If it persists, copy this diagnostic report for campus IT."
    }

    return KoApiError(
        category = category,
        headline = headline,
        detail = detail,
        suggestion = suggestion,
        httpStatus = httpStatus,
        httpReason = httpReason?.takeIf { it.isNotBlank() },
        method = method,
        endpoint = path,
        serverHost = host,
        finalUrl = redirectedTo,
        contentType = contentType?.substringBefore(';')?.trim()?.takeIf { it.isNotEmpty() },
        requestId = requestId,
        serverException = parsed.serverException,
        validationErrors = parsed.validationErrors,
        rawSnippet = cleanSnippet,
        durationMs = durationMs,
        timestamp = timestamp,
        isRetryable = category !in setOf(KoErrorCategory.Unauthorized, KoErrorCategory.Forbidden, KoErrorCategory.Validation),
        requiresReauth = httpStatus == 401,
        unsupported = isUnsupported,
    )
}

/**
 * Builds a rich [KoApiError] when HTTP returned 2xx (or empty) but the payload could not be decoded
 * (e.g., HTML login redirect, PHP warning prepended to JSON, truncated body, or missing expected schema).
 */
internal fun buildDecodeApiError(
    actionLabel: String,
    method: String,
    endpointUrl: String,
    httpStatus: Int,
    body: String,
    parseError: String?,
    contentType: String? = null,
    finalUrl: String? = null,
    requestIdHeader: String? = null,
    durationMs: Long? = null,
    timestamp: String = "",
): KoApiError {
    val path = sanitizeEndpointPath(endpointUrl)
    val host = extractHostFromUrl(endpointUrl)
    val redirectedTo = finalUrl?.takeIf {
        it.isNotBlank() && !it.equals(endpointUrl, ignoreCase = true)
    }?.let { sanitizeEndpointPath(it) ?: it }
    val trimmed = body.trim()
    val cleanType = contentType?.substringBefore(';')?.trim()?.takeIf { it.isNotEmpty() }
    val looksHtml = trimmed.startsWith("<") || cleanType?.contains("html", ignoreCase = true) == true
    val phpWarning = extractPhpErrorSnippet(trimmed)
    val htmlTitle = if (looksHtml) {
        HTML_TITLE_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
            ?.let { HTML_TAG_REGEX.replace(it, " ").replace(Regex("\\s+"), " ").trim() }
            ?.takeIf { it.isNotEmpty() }
    } else {
        null
    }
    val looksLikeLoginRedirect = looksHtml && (
        redirectedTo?.contains("login", ignoreCase = true) == true ||
            htmlTitle?.contains("login", ignoreCase = true) == true ||
            htmlTitle?.contains("sign in", ignoreCase = true) == true
        )

    val detail = when {
        trimmed.isEmpty() ->
            "Server returned an empty response (HTTP $httpStatus) for $method ${path ?: endpointUrl}."
        phpWarning != null ->
            "Server printed a PHP error instead of clean JSON: $phpWarning"
        looksLikeLoginRedirect ->
            "Server redirected $method ${path ?: "this request"} to an HTML login page${redirectedTo?.let { " ($it)" } ?: ""} instead of returning JSON."
        looksHtml ->
            "Server returned an HTML page${htmlTitle?.let { " (\"$it\")" } ?: ""} instead of JSON (${cleanType ?: "text/html"})."
        !parseError.isNullOrBlank() ->
            "$actionLabel — malformed JSON response ($parseError)."
        else ->
            "$actionLabel — response JSON was missing expected fields."
    }

    val suggestion = when {
        looksLikeLoginRedirect ->
            "Your session may have expired, or the server's API route redirected to web login. Try signing in again or check `Accept: application/json` handling on the server."
        phpWarning != null ->
            "Disable `display_errors` in PHP on the campus server and inspect the PHP/Laravel error log."
        looksHtml ->
            "Verify your campus server URL points directly to a KoAkademy installation and is not intercepted by a captive portal or proxy page."
        else ->
            "Retry once. If this keeps happening, copy the diagnostic report so campus IT can inspect the response payload."
    }

    return KoApiError(
        category = if (looksLikeLoginRedirect) KoErrorCategory.Unauthorized else KoErrorCategory.DecodeError,
        headline = if (looksLikeLoginRedirect) "Redirected to web login" else "Unexpected response format",
        detail = detail,
        suggestion = suggestion,
        httpStatus = httpStatus.takeIf { it > 0 },
        method = method,
        endpoint = path,
        serverHost = host,
        finalUrl = redirectedTo,
        contentType = cleanType,
        requestId = requestIdHeader?.trim()?.takeIf { it.isNotEmpty() },
        serverException = phpWarning ?: parseError,
        rawSnippet = sanitizeRawBodySnippet(body),
        durationMs = durationMs,
        timestamp = timestamp,
        isRetryable = true,
        requiresReauth = looksLikeLoginRedirect,
    )
}

/**
 * Builds a rich [KoApiError] for client-side transport/network exceptions (DNS, timeout, refused, SSL, EOF).
 */
internal fun buildNetworkApiError(
    actionLabel: String,
    method: String,
    endpointUrl: String,
    exceptionClass: String?,
    exceptionMessage: String?,
    durationMs: Long? = null,
    timestamp: String = "",
    timeoutSeconds: Int? = null,
): KoApiError {
    val path = sanitizeEndpointPath(endpointUrl)
    val host = extractHostFromUrl(endpointUrl)
    val exClass = exceptionClass.orEmpty()
    val exMsg = exceptionMessage?.trim().orEmpty()

    val category = when {
        exClass.contains("UnknownHost", ignoreCase = true) ||
            exMsg.contains("Unable to resolve host", ignoreCase = true) -> KoErrorCategory.DnsError
        exClass.contains("Timeout", ignoreCase = true) ||
            exMsg.contains("timed out", ignoreCase = true) -> KoErrorCategory.Timeout
        exClass.contains("SSL", ignoreCase = true) ||
            exClass.contains("Cert", ignoreCase = true) ||
            exMsg.contains("certificate", ignoreCase = true) ||
            exMsg.contains("handshake", ignoreCase = true) -> KoErrorCategory.SslError
        exClass.contains("ConnectException", ignoreCase = true) ||
            exClass.contains("NoRouteToHost", ignoreCase = true) ||
            exClass.contains("EOFException", ignoreCase = true) ||
            exMsg.contains("ECONNREFUSED", ignoreCase = true) ||
            exMsg.contains("failed to connect", ignoreCase = true) -> KoErrorCategory.ConnectionRefused
        exMsg.contains("Network is unreachable", ignoreCase = true) -> KoErrorCategory.NoInternet
        else -> KoErrorCategory.ConnectionRefused
    }

    val headline = when (category) {
        KoErrorCategory.DnsError -> "Cannot resolve server address"
        KoErrorCategory.Timeout -> "Campus server timed out"
        KoErrorCategory.SslError -> "HTTPS certificate error"
        KoErrorCategory.NoInternet -> "No internet connection"
        KoErrorCategory.ConnectionRefused -> "Could not connect to server"
        else -> actionLabel
    }

    val detail = when (category) {
        KoErrorCategory.DnsError ->
            "Could not find ${host ?: "the campus server"}. Check your internet connection or campus URL."
        KoErrorCategory.Timeout -> {
            val secLabel = timeoutSeconds?.let { " after ${it}s" } ?: ""
            "Timed out$secLabel waiting for ${path ?: host ?: "the campus server"}."
        }
        KoErrorCategory.SslError ->
            "Secure HTTPS handshake with ${host ?: "the server"} failed${exMsg.takeIf { it.isNotEmpty() }?.let { " ($it)" } ?: ""}."
        KoErrorCategory.NoInternet ->
            "Your device appears to be offline."
        KoErrorCategory.ConnectionRefused -> when {
            exClass.contains("EOFException", ignoreCase = true) ->
                "The campus server closed the connection unexpectedly while sending ${path ?: "the response"}."
            else ->
                "Unable to reach ${host ?: "the campus server"}${exMsg.takeIf { it.isNotEmpty() }?.let { " ($it)" } ?: ""}."
        }
        else -> exMsg.ifBlank { "Network request failed while calling ${path ?: endpointUrl}." }
    }

    val suggestion = when (category) {
        KoErrorCategory.DnsError ->
            "Check Wi-Fi or mobile data, then verify the server domain in Switch Campus."
        KoErrorCategory.Timeout ->
            "The campus server took too long to respond (slow database query or heavy load). Tap Retry in a few seconds."
        KoErrorCategory.SslError ->
            "Make sure your phone's date & time are automatic, and verify the server's HTTPS certificate is valid and not expired."
        KoErrorCategory.NoInternet ->
            "Reconnect to Wi-Fi or mobile data and tap Retry."
        KoErrorCategory.ConnectionRefused ->
            "The campus server may be offline, restarting, or unreachable on your current network."
        else -> "Check your connection and tap Retry."
    }

    return KoApiError(
        category = category,
        headline = headline,
        detail = detail,
        suggestion = suggestion,
        method = method,
        endpoint = path,
        serverHost = host,
        exceptionName = listOfNotNull(
            exClass.takeIf { it.isNotBlank() },
            exMsg.takeIf { it.isNotBlank() && it.length <= 160 },
        ).joinToString(": ").takeIf { it.isNotBlank() },
        durationMs = durationMs,
        timestamp = timestamp,
        isRetryable = true,
    )
}

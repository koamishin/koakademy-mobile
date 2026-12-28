package com.example.myapplication.server

import com.example.myapplication.auth.AppPreferences
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

const val CURRENT_MOBILE_VERSION = "1.0.0"

object KoCapabilities {
    const val AUTH_SANCTUM = "auth.sanctum"
    const val AUTH_MFA = "auth.mfa"
    const val AUTH_EMAIL_OTP = "auth.email_otp"
    const val AUTH_PASSKEYS = "auth.passkeys"
    const val AUTH_PASSWORD_RESET = "auth.password_reset"
    const val AUTH_MAGIC_LINK = "auth.magic_link"
    const val AUTH_SOCIAL_GOOGLE = "auth.social.google"
    const val STUDENT_SCHEDULE = "student.schedule"
    const val STUDENT_GRADES = "student.grades"
    const val STUDENT_FINANCE = "student.finance"
    const val FACULTY_ATTENDANCE = "faculty.attendance"
    const val FACULTY_GRADING = "faculty.grading"
    const val MODULE_ANNOUNCEMENTS = "module.announcements"
    const val MODULE_LIBRARY = "module.library"
    const val MODULE_CLEARANCE = "module.clearance"
    const val MODULE_ENROLLMENT = "module.enrollment"
    const val ADMIN_PORTAL = "admin.portal"
    const val LMS_CLASSROOM = "lms.classroom"
}

val DEFAULT_CAPABILITIES: Set<String> = setOf(
    KoCapabilities.AUTH_SANCTUM,
    KoCapabilities.STUDENT_SCHEDULE,
    KoCapabilities.STUDENT_GRADES,
    KoCapabilities.STUDENT_FINANCE,
    KoCapabilities.FACULTY_ATTENDANCE,
    KoCapabilities.FACULTY_GRADING,
    KoCapabilities.MODULE_ANNOUNCEMENTS,
)

/**
 * Compile-time Tier 2 White-Label configuration loaded from `brand.properties`.
 * When [lockedServerUrl] is set, the app locks exclusively to that school's instance.
 */
data class WhiteLabelBrand(
    val appName: String = "KoAkademy",
    val shortCode: String = "K",
    val lockedServerUrl: String? = null,
    val defaultPrimaryHex: String = "#3B5BDB",
    val supportEmail: String = "registrar@school.edu",
    val supportPhone: String = "+63285550142",
    /** GitHub owner/repo whose latest release this build self-updates from and reads changelogs from. */
    val updateRepo: String = "koamishin/koakademy-mobile",
    /** Installed app versionName used for update comparison. */
    val appVersionName: String = "",
    /** True on direct-distribution APK builds; false on Google Play Store AAB builds. */
    val allowSelfUpdate: Boolean = true,
) {
    val isLocked: Boolean get() = !lockedServerUrl.isNullOrBlank()
}

/**
 * Runtime Tier 1 institution configuration resolved either from the school's KoAkademy server
 * (`/api/v1/public/mobile-config` or `/api/v1/public/settings`) or from built-in preview campuses.
 */
data class InstitutionBrandConfig(
    val serverUrl: String,
    val name: String,
    val shortCode: String,
    val subtitle: String,
    val primaryColorHex: String?,
    val iconUrl: String? = null,
    val supportEmail: String,
    val supportPhone: String,
    val currencySymbol: String = "₱",
    val apiVersion: Int = 1,
    val serverVersion: String = "1.0.0-preview",
    val minMobileVersion: String = "1.0.0",
    val capabilities: Set<String> = DEFAULT_CAPABILITIES,
    val isDemo: Boolean = false,
) {
    /** True if the connected server version supports [capability]. */
    fun supports(capability: String): Boolean = capability in capabilities
}

object InstitutionDirectory {
    fun defaultPreview(brand: WhiteLabelBrand = WhiteLabelBrand()): InstitutionBrandConfig {
        val lockedUrl = brand.lockedServerUrl?.let(::normalizeServerUrl)
        return InstitutionBrandConfig(
            serverUrl = lockedUrl ?: "",
            name = brand.appName,
            shortCode = brand.shortCode.ifBlank { deriveShortCode(brand.appName) },
            subtitle = if (lockedUrl != null) lockedUrl else "Built-in preview campus",
            primaryColorHex = brand.defaultPrimaryHex,
            supportEmail = brand.supportEmail,
            supportPhone = brand.supportPhone,
            capabilities = if (lockedUrl == null) {
                DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM
            } else {
                DEFAULT_CAPABILITIES
            },
            isDemo = lockedUrl == null,
        )
    }

    val sampleInstitutions: List<InstitutionBrandConfig> = listOf(
        defaultPreview(),
        InstitutionBrandConfig(
            serverUrl = "https://portal.stjude.edu.ph",
            name = "St. Jude College",
            shortCode = "SJC",
            subtitle = "portal.stjude.edu.ph · Sample campus",
            primaryColorHex = "#1B6B4A",
            supportEmail = "registrar@stjude.edu.ph",
            supportPhone = "+63284440100",
            capabilities = DEFAULT_CAPABILITIES + setOf("module.library", "module.clearance", KoCapabilities.LMS_CLASSROOM),
            isDemo = true,
        ),
        InstitutionBrandConfig(
            serverUrl = "https://my.northbridge.edu.ph",
            name = "Northbridge Institute",
            shortCode = "NI",
            subtitle = "my.northbridge.edu.ph · Sample campus",
            primaryColorHex = "#1D5FA7",
            supportEmail = "registrar@northbridge.edu.ph",
            supportPhone = "+63287770200",
            capabilities = DEFAULT_CAPABILITIES + setOf("auth.passkeys", "module.library", KoCapabilities.LMS_CLASSROOM),
            isDemo = true,
        ),
        InstitutionBrandConfig(
            serverUrl = "http://10.0.2.2:8000",
            name = "Local Laravel Dev",
            shortCode = "KO",
            subtitle = "10.0.2.2:8000 · Local composer dev",
            primaryColorHex = "#3B5BDB",
            supportEmail = "registrar@school.edu",
            supportPhone = "+63285550142",
            isDemo = false,
        ),
    )
}

fun AppPreferences.loadInstitutionConfig(brand: WhiteLabelBrand = WhiteLabelBrand()): InstitutionBrandConfig {
    if (brand.isLocked) {
        val lockedUrl = normalizeServerUrl(brand.lockedServerUrl.orEmpty()).orEmpty()
        val storedSameServer = serverUrl == lockedUrl
        val resolvedName = if (storedSameServer && !institutionName.isNullOrBlank()) {
            institutionName!!
        } else {
            brand.appName
        }
        return InstitutionBrandConfig(
            serverUrl = lockedUrl,
            name = resolvedName,
            shortCode = deriveShortCode(resolvedName).ifEmpty { brand.shortCode },
            subtitle = lockedUrl,
            primaryColorHex = (if (storedSameServer) institutionPrimaryHex else null) ?: brand.defaultPrimaryHex,
            iconUrl = if (storedSameServer) institutionIconUrl else null,
            supportEmail = (if (storedSameServer) institutionSupportEmail else null) ?: brand.supportEmail,
            supportPhone = (if (storedSameServer) institutionSupportPhone else null) ?: brand.supportPhone,
            apiVersion = if (storedSameServer) institutionApiVersion.coerceAtLeast(1) else 1,
            serverVersion = (if (storedSameServer) institutionServerVersion?.takeIf { it.isNotBlank() } else null) ?: "1.0.0",
            capabilities = parseCapabilitiesCsv(if (storedSameServer) institutionCapabilitiesCsv else null),
            isDemo = false,
        )
    }

    val storedUrl = serverUrl
    val storedName = institutionName
    if (storedUrl == null && storedName == null) {
        return InstitutionDirectory.defaultPreview(brand)
    }
    val name = storedName?.takeIf { it.isNotBlank() } ?: brand.appName
    val cleanUrl = storedUrl?.trim().orEmpty()
    val preset = InstitutionDirectory.sampleInstitutions.firstOrNull {
        it.serverUrl.isNotEmpty() && it.serverUrl == cleanUrl
    }
    return InstitutionBrandConfig(
        serverUrl = cleanUrl,
        name = name,
        shortCode = deriveShortCode(name).ifEmpty { brand.shortCode },
        subtitle = if (cleanUrl.isEmpty()) "Built-in preview campus" else cleanUrl.removePrefix("https://").removePrefix("http://"),
        primaryColorHex = institutionPrimaryHex ?: brand.defaultPrimaryHex,
        iconUrl = institutionIconUrl,
        supportEmail = institutionSupportEmail ?: brand.supportEmail,
        supportPhone = institutionSupportPhone ?: brand.supportPhone,
        apiVersion = institutionApiVersion.coerceAtLeast(1),
        serverVersion = institutionServerVersion?.takeIf { it.isNotBlank() }
            ?: if (cleanUrl.isEmpty() || (preset?.isDemo == true)) "1.0.0-preview" else "Unknown",
        capabilities = parseCapabilitiesCsv(institutionCapabilitiesCsv),
        isDemo = cleanUrl.isEmpty() || (preset?.isDemo == true),
    )
}

fun AppPreferences.saveInstitutionConfig(config: InstitutionBrandConfig) {
    serverUrl = config.serverUrl.ifBlank { null }
    institutionName = config.name
    institutionPrimaryHex = config.primaryColorHex
    institutionIconUrl = config.iconUrl?.takeIf { it.isNotBlank() }
    institutionSupportEmail = config.supportEmail
    institutionSupportPhone = config.supportPhone
    institutionCapabilitiesCsv = config.capabilities.sorted().joinToString(",")
    institutionServerVersion = config.serverVersion.takeIf { it.isNotBlank() && it != "Unknown" }
    institutionApiVersion = config.apiVersion.coerceAtLeast(1)
}

private fun parseCapabilitiesCsv(csv: String?): Set<String> =
    csv?.split(',')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.toSet()
        ?.ifEmpty { DEFAULT_CAPABILITIES }
        ?: DEFAULT_CAPABILITIES

/** True when [hostPort] targets a local emulator/loopback dev host where plain HTTP is permitted. */
fun isLocalDevHost(hostPort: String): Boolean {
    val clean = hostPort.trim().lowercase()
    val host = if (clean.startsWith("[")) {
        clean.substringAfter('[').substringBefore(']')
    } else {
        clean.substringBefore(':')
    }
    return host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2" || host == "::1"
}

/**
 * True when [rawUrl] targets an emulator host (`10.0.2.2`), loopback, RFC1918 LAN IP, link-local,
 * or `.local` mDNS host that requires Android 17+ `ACCESS_LOCAL_NETWORK` permission.
 */
fun isLocalNetworkUrl(rawUrl: String): Boolean {
    val candidate = normalizeServerUrl(rawUrl) ?: rawUrl.trim()
    if (candidate.isBlank()) return false
    val withoutScheme = candidate.substringAfter("://", candidate)
    val hostPort = withoutScheme.substringBefore('/')
    val host = if (hostPort.startsWith("[")) {
        hostPort.substringAfter('[').substringBefore(']').lowercase()
    } else {
        hostPort.substringBefore(':').lowercase()
    }
    if (host.isBlank()) return false
    if (host == "localhost" || host == "::1" || host == "10.0.2.2" || host.endsWith(".local")) {
        return true
    }
    if (host.startsWith("fe80:") || host.startsWith("fc") || host.startsWith("fd")) {
        return true
    }
    val octets = host.split('.')
    if (octets.size == 4) {
        val a = octets[0].toIntOrNull()
        val b = octets[1].toIntOrNull()
        val c = octets[2].toIntOrNull()
        val d = octets[3].toIntOrNull()
        if (a != null && b != null && c != null && d != null &&
            a in 0..255 && b in 0..255 && c in 0..255 && d in 0..255
        ) {
            return a == 10 ||
                a == 127 ||
                (a == 172 && b in 16..31) ||
                (a == 192 && b == 168) ||
                (a == 169 && b == 254)
        }
    }
    return false
}

/** True when [url] uses HTTPS, or HTTP exclusively to a local loopback/emulator development host. */
fun isSecureOrLocalUrl(url: String): Boolean {
    val trimmed = url.trim()
    if (trimmed.startsWith("https://", ignoreCase = true)) return true
    if (trimmed.startsWith("http://", ignoreCase = true)) {
        val hostPort = trimmed.substringAfter("://").substringBefore('/')
        return isLocalDevHost(hostPort)
    }
    return false
}

/** Normalizes user-entered or scanned server addresses (including `koakademy://connect?...`) into scheme + host(+port). */
fun normalizeServerUrl(raw: String): String? {
    val trimmed = raw.trim().trimEnd('/')
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
    if (trimmed.startsWith("koakademy://connect", ignoreCase = true)) {
        return parseConnectDeepLink(trimmed)
    }
    val withScheme = when {
        trimmed.startsWith("https://", ignoreCase = true) -> "https://" + trimmed.substring(8)
        trimmed.startsWith("http://", ignoreCase = true) -> {
            val hostPort = trimmed.substring(7).substringBefore('/')
            if (!isLocalDevHost(hostPort)) return null
            "http://" + trimmed.substring(7)
        }
        trimmed.startsWith("localhost", ignoreCase = true) ||
            trimmed.startsWith("127.0.0.1") ||
            trimmed.startsWith("10.0.2.2") -> "http://$trimmed"
        "://" in trimmed -> return null
        else -> "https://$trimmed"
    }
    val afterScheme = withScheme.substringAfter("://")
    val hostPort = afterScheme.substringBefore('/')
    if (hostPort.isBlank() || '.' !in hostPort && !hostPort.startsWith("localhost", ignoreCase = true)) {
        return null
    }
    return withScheme.trimEnd('/')
}

/**
 * Extracts and normalizes server URL from a `koakademy://connect?server=...` QR deep link or
 * an verified HTTPS App Link (`https://portal.school.edu/mobile/connect?server=...`).
 */
fun parseConnectDeepLink(uri: String): String? {
    val trimmed = uri.trim()
    val isCustomScheme = trimmed.startsWith("koakademy://connect", ignoreCase = true)
    val isHttpsAppLink = (trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)) &&
        "/mobile/connect" in trimmed.lowercase()

    if (!isCustomScheme && !isHttpsAppLink) return null

    val query = trimmed.substringAfter('?', "")
    if (query.isNotEmpty()) {
        val params = query.split('&').mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null else pair.substring(0, idx) to decodePercentEncoded(pair.substring(idx + 1))
        }.toMap()
        val rawServer = params["server"] ?: params["url"]
        if (rawServer != null) return normalizeServerUrl(rawServer)
    }

    if (isHttpsAppLink) {
        val origin = trimmed.substringBefore("/mobile/connect")
        return normalizeServerUrl(origin)
    }
    return null
}

internal fun decodePercentEncoded(value: String): String {
    val out = StringBuilder(value.length)
    var i = 0
    while (i < value.length) {
        val ch = value[i]
        when {
            ch == '+' -> out.append(' ')
            ch == '%' && i + 2 < value.length -> {
                val hex = value.substring(i + 1, i + 3).toIntOrNull(16)
                if (hex != null) {
                    out.append(hex.toChar())
                    i += 2
                } else {
                    out.append(ch)
                }
            }
            else -> out.append(ch)
        }
        i++
    }
    return out.toString()
}

fun deriveShortCode(name: String): String {
    val trimmed = name.trim()
    if (trimmed.equals("KoAkademy", ignoreCase = true)) return "K"
    val letters = trimmed
        .split(' ', '-', '.')
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.first().isLetterOrDigit() }
    return when {
        letters.isEmpty() -> "K"
        letters.size == 1 -> letters.first().take(2).uppercase()
        else -> letters.take(3).joinToString("") { it.first().uppercaseChar().toString() }
    }
}

enum class LauncherIconVariant(val aliasSuffix: String, val label: String) {
    Terracotta("Terracotta", "Terracotta"),
    Emerald("Emerald", "Emerald"),
    Cobalt("Cobalt", "Cobalt"),
    Plum("Plum", "Plum"),
    Amber("Amber", "Amber"),
}

/**
 * Maps an arbitrary server hex accent color onto the closest packaged adaptive launcher icon
 * variant so Tier 1 users get a visually harmonized drawer icon when setting a default campus.
 */
fun matchLauncherIconVariant(hex: String?): LauncherIconVariant {
    val hsl = hex?.let(::parseHexColorToHsl) ?: return LauncherIconVariant.Terracotta
    val (hue, saturation) = hsl
    if (saturation < 0.14f) return LauncherIconVariant.Terracotta
    return when {
        hue < 28f || hue >= 330f -> LauncherIconVariant.Terracotta
        hue < 75f -> LauncherIconVariant.Amber
        hue < 175f -> LauncherIconVariant.Emerald
        hue < 255f -> LauncherIconVariant.Cobalt
        else -> LauncherIconVariant.Plum
    }
}

/** Parses `#RRGGBB` or `RRGGBB` into `(hue 0..360, saturation 0..1)` for Material 3 seed theming. */
fun parseHexColorToHsl(hex: String): Pair<Float, Float>? {
    val clean = hex.trim().removePrefix("#")
    val rgb = when (clean.length) {
        6 -> clean
        8 -> clean.substring(2) // strip alpha if AARRGGBB
        else -> return null
    }
    val rInt = rgb.substring(0, 2).toIntOrNull(16) ?: return null
    val gInt = rgb.substring(2, 4).toIntOrNull(16) ?: return null
    val bInt = rgb.substring(4, 6).toIntOrNull(16) ?: return null

    val r = rInt / 255f
    val g = gInt / 255f
    val b = bInt / 255f
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val lightness = (maxC + minC) / 2f

    if (delta < 0.0001f) return 0f to 0f

    val saturation = delta / (1f - abs(2f * lightness - 1f)).coerceAtLeast(0.0001f)
    val hueSegment = when (maxC) {
        r -> ((g - b) / delta) % 6f
        g -> (b - r) / delta + 2f
        else -> (r - g) / delta + 4f
    }
    val hue = ((hueSegment * 60f) % 360f + 360f) % 360f
    return hue to saturation.coerceIn(0f, 1f)
}

fun isMobileVersionCompatible(appVersion: String, minRequired: String): Boolean {
    fun parseParts(v: String): List<Int> = v.trim()
        .substringBefore('-')
        .split('.')
        .map { it.toIntOrNull() ?: 0 }

    val actual = parseParts(appVersion)
    val required = parseParts(minRequired)
    val count = max(actual.size, required.size)
    for (i in 0 until count) {
        val a = actual.getOrElse(i) { 0 }
        val r = required.getOrElse(i) { 0 }
        if (a != r) return a > r
    }
    return true
}

/**
 * Parses either KoAkademy's `/api/v1/public/mobile-config` or existing `/api/v1/public/settings`
 * JSON response into an [InstitutionBrandConfig].
 */
fun parseInstitutionManifestJson(
    serverUrl: String,
    json: String,
    fallback: WhiteLabelBrand = WhiteLabelBrand(),
): InstitutionBrandConfig {
    val cleanUrl = normalizeServerUrl(serverUrl) ?: serverUrl.trim()
    val name = findJsonString(json, "name")
        ?: findJsonString(json, "school_portal_title")
        ?: findJsonString(json, "site_name")
        ?: fallback.appName
    val shortName = findJsonString(json, "short_name")?.takeIf { it.isNotBlank() }
        ?: deriveShortCode(name)
    val primaryHex = findJsonString(json, "primary_color")?.takeIf { it.isNotBlank() }
        ?: findJsonString(json, "theme_color")?.takeIf { it.isNotBlank() }
        ?: if (fallback.isLocked) fallback.defaultPrimaryHex else null
    val rawIcon = listOf("icon_url", "logo_url", "school_portal_logo", "site_logo", "school_portal_favicon", "site_favicon")
        .firstNotNullOfOrNull { key -> findJsonString(json, key)?.takeIf { it.isNotBlank() } }
    val iconUrl = resolveAssetUrl(cleanUrl, rawIcon)
    val supportEmail = findJsonString(json, "support_email") ?: fallback.supportEmail
    val supportPhone = findJsonString(json, "support_phone") ?: fallback.supportPhone
    val currencyCode = findJsonString(json, "currency") ?: "PHP"
    val currencySymbol = when (currencyCode.uppercase()) {
        "USD" -> "$"
        "EUR" -> "€"
        "PHP", "₱" -> "₱"
        else -> currencyCode.take(3)
    }
    val apiVersion = findJsonInt(json, "api_version") ?: 1
    val serverVersion = findJsonString(json, "server_version") ?: "1.0.0"
    val minMobileVersion = findJsonString(json, "min_mobile_version") ?: "1.0.0"

    val explicitCaps = findJsonStringArray(json, "capabilities")
    val capabilities = if (explicitCaps != null) {
        explicitCaps
    } else {
        buildSet {
            addAll(DEFAULT_CAPABILITIES)
            if (findJsonBoolean(json, "library_module_enabled") == true) add("module.library")
            if (findJsonBoolean(json, "enable_clearance_check") == true) add("module.clearance")
            if (findJsonBoolean(json, "online_enrollment_enabled") == true) add("module.enrollment")
            if (findJsonBoolean(json, "enable_qr_codes") == true) add("module.qr")
        }
    }

    return InstitutionBrandConfig(
        serverUrl = cleanUrl,
        name = name,
        shortCode = shortName,
        subtitle = cleanUrl.removePrefix("https://").removePrefix("http://"),
        primaryColorHex = primaryHex,
        iconUrl = iconUrl,
        supportEmail = supportEmail,
        supportPhone = supportPhone,
        currencySymbol = currencySymbol,
        apiVersion = apiVersion,
        serverVersion = serverVersion,
        minMobileVersion = minMobileVersion,
        capabilities = capabilities,
        isDemo = false,
    )
}

/** Resolves an absolute, protocol-relative, root-relative, or path-relative icon/asset URL against [baseUrl]. */
fun resolveAssetUrl(baseUrl: String, rawAsset: String?): String? {
    val cleanAsset = rawAsset?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val lower = cleanAsset.lowercase()
    if (lower.startsWith("data:") || lower.startsWith("javascript:")) return null
    if (lower.startsWith("http://") || lower.startsWith("https://")) return cleanAsset

    val cleanBase = baseUrl.trim().trimEnd('/')
    val scheme = cleanBase.substringBefore("://", "https").lowercase()
    if (cleanAsset.startsWith("//")) return "$scheme:$cleanAsset"

    val afterScheme = cleanBase.substringAfter("://", cleanBase)
    val origin = "$scheme://${afterScheme.substringBefore('/')}"
    return if (cleanAsset.startsWith('/')) {
        "$origin$cleanAsset"
    } else {
        "$cleanBase/$cleanAsset"
    }
}

/**
 * Extracts the highest-priority school icon/logo URL from a KoAkademy web portal HTML page:
 * `<link rel="apple-touch-icon">` first, then non-SVG `<link rel="icon">`, then `og:image`.
 */
fun extractIconUrlFromHtml(baseUrl: String, html: String): String? {
    val linkTags = Regex("<link\\b[^>]*>", RegexOption.IGNORE_CASE).findAll(html).map { it.value }
    var appleTouchIcon: String? = null
    var rasterIcon: String? = null
    var anyIcon: String? = null

    for (tag in linkTags) {
        val rel = findHtmlAttr(tag, "rel")?.lowercase().orEmpty()
        val href = findHtmlAttr(tag, "href") ?: continue
        val resolved = resolveAssetUrl(baseUrl, href) ?: continue
        val relTokens = rel.split(Regex("\\s+")).filter { it.isNotEmpty() }.toSet()

        when {
            "apple-touch-icon" in relTokens || "apple-touch-icon-precomposed" in relTokens -> {
                if (appleTouchIcon == null) appleTouchIcon = resolved
            }

            "icon" in relTokens -> {
                val pathWithoutQuery = resolved.substringBefore('?').substringBefore('#').lowercase()
                if (!pathWithoutQuery.endsWith(".svg") && rasterIcon == null) {
                    rasterIcon = resolved
                } else if (anyIcon == null) {
                    anyIcon = resolved
                }
            }
        }
    }

    appleTouchIcon?.let { return it }
    rasterIcon?.let { return it }
    anyIcon?.let { return it }

    val metaTags = Regex("<meta\\b[^>]*>", RegexOption.IGNORE_CASE).findAll(html).map { it.value }
    for (tag in metaTags) {
        val prop = (findHtmlAttr(tag, "property") ?: findHtmlAttr(tag, "name"))?.lowercase()
        if (prop == "og:image" || prop == "twitter:image") {
            val resolved = resolveAssetUrl(baseUrl, findHtmlAttr(tag, "content"))
            if (resolved != null) return resolved
        }
    }
    return null
}

private fun findHtmlAttr(tag: String, attrName: String): String? {
    val pattern = Regex(
        """\b${Regex.escape(attrName)}\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))""",
        RegexOption.IGNORE_CASE,
    )
    val match = pattern.find(tag) ?: return null
    return match.groupValues.drop(1).firstOrNull { it.isNotEmpty() }
}

private fun findJsonString(json: String, key: String): String? {
    val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
    val match = pattern.find(json) ?: return null
    val raw = match.groupValues[1]
    return raw.replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\")
}

private fun findJsonInt(json: String, key: String): Int? {
    val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(\\d+)")
    return pattern.find(json)?.groupValues?.get(1)?.toIntOrNull()
}

private fun findJsonBoolean(json: String, key: String): Boolean? {
    val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(true|false)")
    return when (pattern.find(json)?.groupValues?.get(1)) {
        "true" -> true
        "false" -> false
        else -> null
    }
}

private fun findJsonStringArray(json: String, key: String): Set<String>? {
    val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\\[(.*?)]", RegexOption.DOT_MATCHES_ALL)
    val inside = pattern.find(json)?.groupValues?.get(1) ?: return null
    val items = Regex("\"((?:\\\\.|[^\"\\\\])*)\"")
        .findAll(inside)
        .map { it.groupValues[1] }
        .filter { it.isNotBlank() }
        .toSet()
    return items
}

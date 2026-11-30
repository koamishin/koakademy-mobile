package com.example.myapplication.auth

import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.server.decodePercentEncoded
import com.example.myapplication.server.normalizeServerUrl

/**
 * Sign-in methods a KoAkademy server offers besides username + password. Resolved from the
 * server's `GET /api/v1/auth/methods` manifest, falling back to the capability list advertised by
 * `/api/v1/public/mobile-config`.
 */
data class AuthMethods(
    val passwordReset: Boolean = false,
    val magicLink: Boolean = false,
    val emailOtp: Boolean = false,
    val passkeys: Boolean = false,
    /** OAuth *web* client id the server uses to validate Google ID tokens; null disables Google. */
    val googleClientId: String? = null,
) {
    val google: Boolean get() = !googleClientId.isNullOrBlank()
    val hasPasswordlessEmail: Boolean get() = magicLink || emailOtp
    val hasAlternatives: Boolean get() = passkeys || hasPasswordlessEmail || google
}

/** Best-effort methods derived purely from advertised capabilities (no network). */
fun InstitutionBrandConfig.advertisedAuthMethods(): AuthMethods = AuthMethods(
    passwordReset = supports(KoCapabilities.AUTH_PASSWORD_RESET),
    magicLink = supports(KoCapabilities.AUTH_MAGIC_LINK),
    emailOtp = supports(KoCapabilities.AUTH_EMAIL_OTP),
    passkeys = supports(KoCapabilities.AUTH_PASSKEYS),
    googleClientId = null,
)

/** A magic-link sign-in token extracted from an opened link. */
data class MagicLinkTarget(val token: String, val serverUrl: String?)

private const val CUSTOM_MAGIC_PREFIX = "koakademy://auth/magic"
private const val HTTPS_MAGIC_PATH = "/mobile/magic-link"

/**
 * Parses `koakademy://auth/magic?token=…[&server=…]` or the verified App Link
 * `https://portal.school.edu/mobile/magic-link?token=…`.
 */
fun parseMagicLinkDeepLink(uri: String): MagicLinkTarget? {
    val trimmed = uri.trim().substringBefore('#')
    val lower = trimmed.lowercase()
    val isCustom = lower.startsWith(CUSTOM_MAGIC_PREFIX)
    val isHttps = (lower.startsWith("https://") || lower.startsWith("http://")) &&
        HTTPS_MAGIC_PATH in lower
    if (!isCustom && !isHttps) return null

    val params = trimmed.substringAfter('?', "")
        .split('&')
        .mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null else pair.substring(0, idx) to decodePercentEncoded(pair.substring(idx + 1))
        }
        .toMap()
    val token = params["token"]?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    val server = params["server"]?.let(::normalizeServerUrl)
        ?: if (isHttps) normalizeServerUrl(trimmed.substringBefore(HTTPS_MAGIC_PATH, "")) else null
    return MagicLinkTarget(token = token, serverUrl = server)
}

private val EmailShape = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")

fun isValidEmail(value: String): Boolean = EmailShape.matches(value.trim())

/** Password policy shared by the reset form (mirrors the web portal's 8 character minimum). */
fun validateNewPassword(password: String, confirmation: String): String? = when {
    password.length < 8 -> "Use at least 8 characters"
    password != confirmation -> "Passwords don't match"
    else -> null
}

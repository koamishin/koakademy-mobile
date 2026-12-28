package com.example.myapplication.auth

import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.server.decodePercentEncoded
import com.example.myapplication.server.normalizeServerUrl

/**
 * A social OAuth provider advertised by the school's KoAkademy server
 * (mirrors `SocialiteProviderService::enabledProviders()` in the web portal).
 */
data class SocialProvider(
    val key: String,
    val label: String,
    val redirectUrl: String? = null,
)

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
    /** Server-verified status of whether THIS installed app's package + SHA-256 is in `assetlinks.json`. */
    val passkeyAppVerified: Boolean? = null,
    /** WebAuthn Relying Party ID (domain) advertised by the campus server. */
    val passkeyRpId: String? = null,
    /** OAuth *web* client id the server uses to validate Google ID tokens. */
    val googleClientId: String? = null,
    /**
     * True only when the campus explicitly registered an Android OAuth client (package + SHA-1)
     * in Google Cloud Console for Credential Manager. Defaults to false so self-hosted KoAkademy
     * servers use the zero-config themed Chrome Custom Tab OAuth flow instead of hitting Play Services
     * error 28444 ("Developer console is not set up correctly").
     */
    val googleNativeEnabled: Boolean = false,
    /** Enabled Socialite providers (google, github, facebook, twitter, linkedin). */
    val socialProviders: List<SocialProvider> = emptyList(),
) {
    /** True when Android Credential Manager Google Sign-In should be attempted first. */
    val google: Boolean get() = googleNativeEnabled && !googleClientId.isNullOrBlank()
    val hasPasswordlessEmail: Boolean get() = magicLink || emailOtp

    /** Google provider entry advertised by the server (used for Custom Tab OAuth / fallback). */
    val googleProvider: SocialProvider?
        get() = socialProviders.firstOrNull { it.key.equals("google", ignoreCase = true) }

    /** Social providers that launch via themed Chrome Custom Tabs (all providers unless native Google is opted in). */
    val webSocialProviders: List<SocialProvider>
        get() = socialProviders.filter { provider ->
            !(provider.key.equals("google", ignoreCase = true) && google)
        }

    val hasAlternatives: Boolean
        get() = passkeys || hasPasswordlessEmail || google || webSocialProviders.isNotEmpty()
}

/** Best-effort methods derived purely from advertised capabilities (no network). */
fun InstitutionBrandConfig.advertisedAuthMethods(): AuthMethods = AuthMethods(
    passwordReset = supports(KoCapabilities.AUTH_PASSWORD_RESET) || !isDemo,
    magicLink = supports(KoCapabilities.AUTH_MAGIC_LINK),
    emailOtp = supports(KoCapabilities.AUTH_EMAIL_OTP),
    passkeys = supports(KoCapabilities.AUTH_PASSKEYS),
    googleClientId = null,
    socialProviders = emptyList(),
)

/** A magic-link sign-in token extracted from an opened link. */
data class MagicLinkTarget(val token: String, val serverUrl: String?)

/** A one-time social sign-in exchange code (or server error message) extracted from an OAuth callback deep link. */
data class SocialCallbackTarget(
    val code: String = "",
    val serverUrl: String?,
    val error: String? = null,
    val provider: String? = null,
)

private const val CUSTOM_MAGIC_PREFIX = "koakademy://auth/magic"
private const val HTTPS_MAGIC_PATH = "/mobile/magic-link"
private const val CUSTOM_SOCIAL_PREFIX = "koakademy://auth/social"
private const val HTTPS_SOCIAL_PATH = "/mobile/social-callback"

/**
 * Parses `koakademy://auth/magic?token=…[&server=…]` or the verified App Link
 * `https://portal.school.edu/mobile/magic-link?token=…`.
 */
fun parseMagicLinkDeepLink(uri: String): MagicLinkTarget? {
    val (params, inferredServer) = parseAuthLink(uri, CUSTOM_MAGIC_PREFIX, HTTPS_MAGIC_PATH) ?: return null
    val token = params["token"]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return MagicLinkTarget(token = token, serverUrl = inferredServer)
}

/**
 * Parses `koakademy://auth/social?code=…[&provider=…&server=…]`,
 * `koakademy://auth/social?error=…[&provider=…&server=…]`, or the verified App Link
 * `https://portal.school.edu/mobile/social-callback?code=…`.
 */
fun parseSocialCallbackDeepLink(uri: String): SocialCallbackTarget? {
    val (params, inferredServer) = parseAuthLink(uri, CUSTOM_SOCIAL_PREFIX, HTTPS_SOCIAL_PATH) ?: return null
    val code = (params["code"] ?: params["token"])?.trim().orEmpty()
    val error = params["error"]?.trim()?.takeIf { it.isNotEmpty() }
    val provider = params["provider"]?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
    if (code.isEmpty() && error == null) return null
    return SocialCallbackTarget(
        code = code,
        serverUrl = inferredServer,
        error = error,
        provider = provider,
    )
}

private fun parseAuthLink(
    uri: String,
    customPrefix: String,
    httpsPath: String,
): Pair<Map<String, String>, String?>? {
    val trimmed = uri.trim().substringBefore('#')
    val lower = trimmed.lowercase()
    val isCustom = lower.startsWith(customPrefix)
    val isHttps = (lower.startsWith("https://") || lower.startsWith("http://")) &&
        httpsPath in lower
    if (!isCustom && !isHttps) return null

    val params = trimmed.substringAfter('?', "")
        .split('&')
        .mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null else pair.substring(0, idx) to decodePercentEncoded(pair.substring(idx + 1))
        }
        .toMap()

    val server = params["server"]?.let(::normalizeServerUrl)
        ?: if (isHttps) normalizeServerUrl(trimmed.substringBefore(httpsPath, "")) else null
    return params to server
}

private val EmailShape = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")

fun isValidEmail(value: String): Boolean = EmailShape.matches(value.trim())

/**
 * Compares a deep-link callback's server origin against the currently selected campus server.
 * Ignores scheme differences (`http` vs `https`) when host and port match (common behind TLS reverse proxies)
 * while still rejecting callbacks from a different campus host.
 */
fun serverUrlsMatchCampus(callbackServer: String?, currentServer: String): Boolean {
    if (callbackServer.isNullOrBlank()) return true
    val rawCallback = callbackServer.trim()
    val schemeEnd = rawCallback.indexOf("://")
    if (schemeEnd > 0) {
        val scheme = rawCallback.substring(0, schemeEnd).lowercase()
        if (scheme != "http" && scheme != "https") return false
    }
    val normCallback = normalizeServerUrl(rawCallback) ?: rawCallback.trimEnd('/')
    val normCurrent = normalizeServerUrl(currentServer) ?: currentServer.trim().trimEnd('/')
    val cbAuthority = normCallback.substringAfter("://", normCallback)
        .substringBefore('/')
        .substringBefore('?')
        .substringBefore('#')
        .lowercase()
    val curAuthority = normCurrent.substringAfter("://", normCurrent)
        .substringBefore('/')
        .substringBefore('?')
        .substringBefore('#')
        .lowercase()
    if (cbAuthority.isEmpty() || curAuthority.isEmpty()) return false
    if ('@' in cbAuthority || cbAuthority.any { it.isWhitespace() }) return false
    return cbAuthority == curAuthority
}

/** Password policy shared by the reset & change-password forms (mirrors the web portal's 8-char minimum). */
fun validateNewPassword(password: String, confirmation: String): String? = when {
    password.length < 8 -> "Use at least 8 characters"
    password != confirmation -> "Passwords don't match"
    else -> null
}

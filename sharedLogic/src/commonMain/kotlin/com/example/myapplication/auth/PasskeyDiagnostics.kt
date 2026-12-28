package com.example.myapplication.auth

/** Formats raw SHA-256 certificate digest bytes as uppercase colon-separated `AA:BB:...:FF`. */
fun formatSha256Fingerprint(bytes: ByteArray): String {
    if (bytes.isEmpty()) return ""
    val hexChars = "0123456789ABCDEF"
    val out = StringBuilder(bytes.size * 3 - 1)
    bytes.forEachIndexed { idx, byte ->
        if (idx > 0) out.append(':')
        val v = byte.toInt() and 0xFF
        out.append(hexChars[v ushr 4])
        out.append(hexChars[v and 0x0F])
    }
    return out.toString()
}

/** Validates and normalizes a 64-character hex SHA-256 string into `AA:BB:...:FF` form. */
fun normalizeSha256Fingerprint(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    if (!trimmed.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' || it == ':' || it == '-' || it.isWhitespace() }) {
        return null
    }
    val hex = trimmed.filter { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }.uppercase()
    if (hex.length != 64) return null
    return hex.chunked(2).joinToString(":")
}

/** Builds a copy-ready Digital Asset Links JSON statement for KoAkademy admins. */
fun buildAssetLinksSnippet(packageName: String, sha256: String): String {
    val cleanPkg = packageName.trim().ifEmpty { "com.koamishin.koakademy" }
    val normalizedSha = normalizeSha256Fingerprint(sha256) ?: sha256.trim()
    return """
        {
          "relation": [
            "delegate_permission/common.handle_all_urls",
            "delegate_permission/common.get_login_creds"
          ],
          "target": {
            "namespace": "android_app",
            "package_name": "$cleanPkg",
            "sha256_cert_fingerprints": [
              "$normalizedSha"
            ]
          }
        }
    """.trimIndent()
}

/**
 * Translates low-level Android Credential Manager / WebAuthn DOMException strings into
 * clear, actionable guidance for students, faculty, and white-label campus admins.
 */
fun classifyPasskeyError(
    rawMessage: String?,
    domErrorType: String? = null,
    isCreate: Boolean = false,
    appPackage: String = "",
    appSha256: String = "",
    appVerified: Boolean? = null,
): String {
    val msg = rawMessage.orEmpty()
    val dom = domErrorType.orEmpty()
    val combined = "$dom $msg".lowercase()

    val isAlreadyRegistered = "invalidstate" in combined ||
        "already registered" in combined ||
        "credential already exists" in combined ||
        "excluded" in combined

    if (isCreate && isAlreadyRegistered) {
        return "A passkey for this account is already saved on this device."
    }

    val isHttpsIssue = "https" in combined ||
        "secure context" in combined ||
        "insecure" in combined ||
        "http://" in combined

    if (isHttpsIssue) {
        return "Android passkeys require a campus server using HTTPS with a valid SSL certificate."
    }

    val isAssetLinksOrRpValidation = "cannot be validated" in combined ||
        "unable to validate" in combined ||
        "calling app" in combined ||
        "rp id" in combined ||
        "assetlinks" in combined ||
        "origin" in combined ||
        "28436" in combined ||
        "28444" in combined ||
        "securityerror" in combined ||
        "notallowederror" in combined ||
        appVerified == false

    if (isAssetLinksOrRpValidation) {
        val pkgHint = appPackage.trim().takeIf { it.isNotEmpty() }
        val shaPreview = appSha256.trim().takeIf { it.length >= 11 }?.let { "${it.take(11)}…" }
        val identityDetail = when {
            pkgHint != null && shaPreview != null -> " ($pkgHint · SHA-256 $shaPreview)"
            pkgHint != null -> " ($pkgHint)"
            else -> ""
        }
        return "This campus server hasn't authorized this app's signing certificate$identityDetail for passkeys yet. " +
            "Ask your campus IT admin to add this app under System Management → API & Integrations → Mobile & Passkeys " +
            "(served at /.well-known/assetlinks.json)."
    }

    val isProviderMissing = "no create option" in combined ||
        "provider" in combined ||
        "play services" in combined ||
        "not supported" in combined ||
        "unavailable" in combined

    if (isProviderMissing) {
        return "No passkey manager is active on this device. Enable Google Password Manager or another passkey provider in Android Settings → Passwords, passkeys & accounts."
    }

    return msg.trim().takeIf { it.isNotEmpty() } ?: if (isCreate) {
        "Couldn't create a passkey on this device. Try again or check Android passkey settings."
    } else {
        "Passkey sign-in couldn't be completed on this device. Try again or sign in with your password."
    }
}

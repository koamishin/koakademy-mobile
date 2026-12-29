package com.example.myapplication.ui

import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.SocialProvider
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val FALLBACK_DEVICE_NAME = "KoAkademy Android"

private fun resolvedMobileDeviceName(): String =
    AndroidAppIdentity.resolvedDeviceName().trim().ifEmpty { FALLBACK_DEVICE_NAME }

private fun appendAndroidAppIdentityQuery(path: String): String {
    val pkg = AndroidAppIdentity.packageName.trim()
    val sha = AndroidAppIdentity.signingSha256.trim()
    if (pkg.isEmpty() || sha.isEmpty()) return path
    val sep = if ('?' in path) '&' else '?'
    val encPkg = URLEncoder.encode(pkg, "UTF-8")
    val encSha = URLEncoder.encode(sha, "UTF-8")
    return "$path${sep}android_package=$encPkg&android_sha256=$encSha"
}

private val FACULTY_ROLE_NAMES = setOf(
    "professor",
    "associate_professor",
    "assistant_professor",
    "instructor",
    "part_time_faculty",
    "faculty",
    "dean",
    "associate_dean",
    "department_head",
    "program_chair",
)

private fun cleanBaseUrl(serverUrl: String) = serverUrl.trim().trimEnd('/')

private fun noServer() = KoApiResult.Failure("No KoAkademy server URL is configured.")

private fun isUnsupported(code: Int) = code == 404 || code == 405 || code == 501

private fun failureFrom(res: ApiHttpResponse, cleanBase: String, fallback: String): KoApiResult.Failure {
    val unsupported = isUnsupported(res.code)
    val err = res.toKoApiError(actionLabel = fallback, record = !unsupported)
    val msg = if (res.code == 401 || res.code == 422) {
        // Keep clean validation / credential messages concise for auth forms while still attaching full KoApiError
        err.detail
    } else {
        err.compactBannerMessage
    }
    return KoApiResult.Failure(message = msg, unsupported = unsupported, error = err)
}

private fun requestJson(
    base: String,
    path: String,
    method: String = "POST",
    bearerToken: String? = null,
    fields: Map<String, KoJson>? = null,
): ApiHttpResponse = executeApiRequest(
    endpoint = "$base$path",
    method = method,
    bearerToken = bearerToken,
    jsonBody = fields?.let { KoJson.Obj(it).toJsonText() },
)

/** Shared handling of every endpoint that ends in a Sanctum token (or 202 two-factor challenge). */
internal fun toLoginResult(res: ApiHttpResponse, cleanBase: String, fallbackEmail: String): KoLoginResult {
    if (res.code == 202) {
        val root = parseKoJson(res.body) as? KoJson.Obj
        val data = root?.obj("data") ?: root
        val challengeId = data?.str("challenge_id")?.trim().orEmpty()
        if (challengeId.isNotEmpty()) {
            val methods = data?.arr("methods")
                ?.mapNotNull { (it as? KoJson.Str)?.value?.trim()?.lowercase()?.takeIf { m -> m.isNotEmpty() } }
                .orEmpty()
                .ifEmpty { listOf("authenticator") }
            return KoLoginResult.TwoFactorRequired(
                challengeId = challengeId,
                methods = methods,
                expiresAt = data?.str("expires_at"),
                message = root?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Additional authentication is required.",
                emailCodeSent = data?.bool("email_code_sent", false) ?: false,
            )
        }
        val err = res.toDecodeApiError("Two-factor challenge missing challenge_id", "Missing challenge_id field")
        return KoLoginResult.Failure(
            message = extractApiErrorMessage(res.body) ?: "Additional authentication is required.",
            error = err,
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Sign-in failed")
        val msg = if (res.code == 401 || res.code == 422) {
            err.detail
        } else {
            err.compactBannerMessage
        }
        return KoLoginResult.Failure(message = msg, error = err)
    }

    val (parsedJson, parseErr) = parseKoJsonWithError(res.body)
    val root = parsedJson as? KoJson.Obj
    if (root == null) {
        val err = res.toDecodeApiError("Unexpected sign-in response from $cleanBase", parseErr)
        return KoLoginResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = root.obj("data") ?: root
    val token = data.str("token")?.trim().orEmpty()
    if (token.isEmpty()) {
        val err = res.toDecodeApiError("Server did not issue an access token", "Missing token field in auth response")
        return KoLoginResult.Failure(message = err.compactBannerMessage, error = err)
    }

    val userObj = data.obj("user")
    val roleStr = userObj?.str("role")?.trim()?.lowercase().orEmpty()
    val role = when {
        roleStr in ADMIN_ROLES -> PortalRole.Admin
        roleStr in FACULTY_ROLE_NAMES -> PortalRole.Faculty
        else -> PortalRole.Student
    }
    val userEmail = userObj?.str("email")?.trim()?.ifEmpty { null } ?: fallbackEmail
    val fullName = userObj?.str("name")?.trim()?.ifEmpty { null } ?: userEmail
    val department = userObj?.str("department")?.trim().orEmpty()
    val hasExplicitFacultyFlag = userObj?.fields?.containsKey("can_switch_to_faculty") == true
    val hasExplicitAdminFlag = userObj?.fields?.containsKey("can_switch_to_admin") == true
    val canSwitchToFaculty = if (hasExplicitFacultyFlag) {
        userObj?.bool("can_switch_to_faculty", false) == true
    } else {
        roleStr in setOf("dean", "associate_dean", "department_head", "program_chair")
    }
    val canSwitchToAdmin = if (hasExplicitAdminFlag) {
        userObj?.bool("can_switch_to_admin", false) == true
    } else {
        canSwitchToFaculty && role == PortalRole.Admin
    }
    val account = PortalAccount(
        id = userEmail.ifEmpty { fullName },
        name = fullName.ifEmpty { null },
        role = role,
        affiliation = when (role) {
            PortalRole.Student -> department.ifEmpty { "Student · Connected campus" }
            PortalRole.Faculty -> department.ifEmpty { "Faculty · Connected campus" }
            PortalRole.Admin -> department.ifEmpty {
                roleStr.replace('_', ' ').replaceFirstChar { it.uppercaseChar() }.ifEmpty { "Campus Admin" } +
                    " · Connected campus"
            }
        },
        canSwitchToFaculty = canSwitchToFaculty,
        canSwitchToAdmin = canSwitchToAdmin,
    )
    return KoLoginResult.Success(
        token = token,
        account = account,
        accountJson = serializeAccountCache(account),
    )
}

internal fun parseAuthMethods(body: String): AuthMethods? {
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val social = data.obj("social")
    val google = social?.obj("google")
    val providers = social?.arr("providers")
        ?.filterIsInstance<KoJson.Obj>()
        ?.mapNotNull { obj ->
            val key = obj.str("key")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val label = obj.str("label")?.trim()?.takeIf { it.isNotEmpty() }
                ?: key.replaceFirstChar { it.uppercase() }
            val redirect = obj.str("redirect_url")?.trim()?.takeIf { it.isNotEmpty() }
            SocialProvider(key = key, label = label, redirectUrl = redirect)
        }
        .orEmpty()

    val appVerified = (data["passkey_app_verified"] as? KoJson.Bool)?.value
    val rpId = data.str("passkey_rp_id")?.trim()?.takeIf { it.isNotEmpty() }

    return AuthMethods(
        passwordReset = data.bool("password_reset", true),
        magicLink = data.bool("magic_link", false),
        emailOtp = data.bool("email_otp", false),
        passkeys = data.bool("passkeys", false),
        passkeyAppVerified = appVerified,
        passkeyRpId = rpId,
        googleClientId = google?.str("client_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: social?.str("google_client_id")?.trim()?.takeIf { it.isNotEmpty() },
        googleNativeEnabled = google?.bool("native_enabled", false) ?: false,
        socialProviders = providers,
    )
}

actual suspend fun fetchAuthMethods(serverUrl: String): AuthMethods? = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext null
    val endpoint = "$base${appendAndroidAppIdentityQuery("/api/v1/auth/methods")}"
    val res = executeApiRequest(endpoint = endpoint, method = "GET")
    if (res.code !in 200..299) return@withContext null
    parseAuthMethods(res.body)
}

actual suspend fun sendTwoFactorEmailCode(
    serverUrl: String,
    challengeId: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/challenge/email",
        fields = mapOf("challenge_id" to KoJson.Str(challengeId)),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(
            extractApiSuccessMessage(res.body)
                ?: "An authentication code was sent to your email address.",
        )
    } else {
        failureFrom(res, base, "Couldn't send verification code")
    }
}

actual suspend fun requestTwoFactorPasskeyOptions(
    serverUrl: String,
    challengeId: String,
): KoApiResult<KoPasskeyChallenge> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/challenge/passkey/options",
        fields = mapOf("challenge_id" to KoJson.Str(challengeId)),
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't start passkey verification")
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoApiResult.Failure("Unexpected response from $base")
    val data = root.obj("data") ?: root
    val resolvedChallengeId = data.str("challenge_id")?.trim()?.ifEmpty { challengeId } ?: challengeId
    val options = data.obj("options") ?: data.obj("publicKey")
        ?: return@withContext KoApiResult.Failure("Server returned invalid two-factor passkey options.")
    KoApiResult.Success(KoPasskeyChallenge(resolvedChallengeId, options.toJsonText()))
}

actual suspend fun verifyTwoFactorPasskeyChallenge(
    serverUrl: String,
    challengeId: String,
    credentialJson: String,
): KoLoginResult = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
    val credential = parseKoJson(credentialJson)
        ?: return@withContext KoLoginResult.Failure("The passkey response was malformed.")
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/challenge/verify",
        fields = mapOf(
            "challenge_id" to KoJson.Str(challengeId),
            "method" to KoJson.Str("passkey"),
            "credential" to credential,
            "device_name" to KoJson.Str(resolvedMobileDeviceName()),
        ),
    )
    toLoginResult(res, base, fallbackEmail = "")
}

actual suspend fun verifyTwoFactorChallenge(
    serverUrl: String,
    challengeId: String,
    code: String?,
    recoveryCode: String?,
    method: String?,
): KoLoginResult = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
    val fields = buildMap<String, KoJson> {
        put("challenge_id", KoJson.Str(challengeId))
        put("device_name", KoJson.Str(resolvedMobileDeviceName()))
        method?.trim()?.takeIf { it.isNotEmpty() }?.let { put("method", KoJson.Str(it)) }
        code?.trim()?.takeIf { it.isNotEmpty() }?.let { put("code", KoJson.Str(it)) }
        recoveryCode?.trim()?.takeIf { it.isNotEmpty() }?.let { put("recovery_code", KoJson.Str(it)) }
    }
    val res = requestJson(base = base, path = "/api/v1/auth/challenge/verify", fields = fields)
    toLoginResult(res, base, fallbackEmail = "")
}

actual suspend fun requestPasswordReset(serverUrl: String, email: String): KoApiResult<String> =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext noServer()
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/forgot-password",
            fields = mapOf("email" to KoJson.Str(email.trim())),
        )
        if (res.code in 200..299) {
            KoApiResult.Success(
                extractApiSuccessMessage(res.body)
                    ?: "If that account exists, a reset code is on its way to your inbox.",
            )
        } else {
            failureFrom(res, base, "Couldn't start the reset")
        }
    }

actual suspend fun confirmPasswordReset(
    serverUrl: String,
    email: String,
    code: String,
    password: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/reset-password",
        fields = mapOf(
            "email" to KoJson.Str(email.trim()),
            "token" to KoJson.Str(code.trim()),
            "password" to KoJson.Str(password),
            "password_confirmation" to KoJson.Str(password),
        ),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Password updated. You can sign in now.")
    } else {
        failureFrom(res, base, "Couldn't reset the password")
    }
}

actual suspend fun updateAccountPassword(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String,
    newPassword: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/password",
        method = "PUT",
        bearerToken = bearerToken,
        fields = mapOf(
            "current_password" to KoJson.Str(currentPassword),
            "password" to KoJson.Str(newPassword),
            "password_confirmation" to KoJson.Str(newPassword),
        ),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(
            extractApiSuccessMessage(res.body) ?: "Password updated. Other sessions have been signed out.",
        )
    } else {
        failureFrom(res, base, "Couldn't update password")
    }
}

actual suspend fun requestEmailSignIn(serverUrl: String, email: String): KoApiResult<String> =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext noServer()
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/email/request",
            fields = mapOf(
                "email" to KoJson.Str(email.trim()),
                "device_name" to KoJson.Str(resolvedMobileDeviceName()),
            ),
        )
        if (res.code in 200..299) {
            KoApiResult.Success(
                extractApiSuccessMessage(res.body) ?: "Check your inbox for a sign-in link and code.",
            )
        } else {
            failureFrom(res, base, "Couldn't send the sign-in email")
        }
    }

actual suspend fun verifyMagicLink(serverUrl: String, token: String): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/magic-link/verify",
            fields = mapOf("token" to KoJson.Str(token), "device_name" to KoJson.Str(resolvedMobileDeviceName())),
        )
        toLoginResult(res, base, fallbackEmail = "")
    }

actual suspend fun verifyEmailCode(serverUrl: String, email: String, code: String): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/email/verify",
            fields = mapOf(
                "email" to KoJson.Str(email.trim()),
                "code" to KoJson.Str(code.trim()),
                "device_name" to KoJson.Str(resolvedMobileDeviceName()),
            ),
        )
        toLoginResult(res, base, fallbackEmail = email.trim())
    }

actual suspend fun requestPasskeyChallenge(
    serverUrl: String,
    email: String?,
): KoApiResult<KoPasskeyChallenge> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        email?.trim()?.takeIf { it.isNotEmpty() }?.let { put("email", KoJson.Str(it)) }
    }
    val res = requestJson(base = base, path = "/api/v1/auth/passkeys/options", fields = fields)
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Passkeys are unavailable")

    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoApiResult.Failure("Unexpected response from $base")
    val data = root.obj("data") ?: root
    val challengeId = data.str("challenge_id")?.trim().orEmpty()
    val options = data.obj("options") ?: data.obj("publicKey")
    if (challengeId.isEmpty() || options == null) {
        return@withContext KoApiResult.Failure("Server returned an invalid passkey challenge.")
    }
    KoApiResult.Success(KoPasskeyChallenge(challengeId, options.toJsonText()))
}

actual suspend fun verifyPasskeyAssertion(
    serverUrl: String,
    challengeId: String,
    credentialJson: String,
): KoLoginResult = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
    val credential = parseKoJson(credentialJson)
        ?: return@withContext KoLoginResult.Failure("The passkey response was malformed.")
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/passkeys/verify",
        fields = mapOf(
            "challenge_id" to KoJson.Str(challengeId),
            "credential" to credential,
            "device_name" to KoJson.Str(resolvedMobileDeviceName()),
        ),
    )
    toLoginResult(res, base, fallbackEmail = "")
}

actual suspend fun fetchPasskeys(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<KoPasskeyItem>> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/passkeys",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't load passkeys")
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoApiResult.Failure("Unexpected response from $base")
    val list = (root.arr("data").ifEmpty { root.arr("passkeys") })
        .filterIsInstance<KoJson.Obj>()
        .mapNotNull { obj ->
            val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val name = obj.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: "Passkey"
            KoPasskeyItem(
                id = id,
                name = name,
                createdAt = obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() },
                lastUsedAt = obj.str("last_used_at")?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
    KoApiResult.Success(list)
}

actual suspend fun requestPasskeyRegistrationOptions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoPasskeyRegistrationChallenge> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/passkeys/register/options",
        method = "POST",
        bearerToken = bearerToken,
        fields = emptyMap(),
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't start passkey setup")
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoApiResult.Failure("Unexpected response from $base")
    val data = root.obj("data") ?: root
    val challengeId = data.str("challenge_id")?.trim().orEmpty()
    val options = data.obj("options") ?: data.obj("publicKey")
    if (challengeId.isEmpty() || options == null) {
        return@withContext KoApiResult.Failure("Server returned invalid passkey registration options.")
    }
    KoApiResult.Success(KoPasskeyRegistrationChallenge(challengeId, options.toJsonText()))
}

actual suspend fun registerPasskey(
    serverUrl: String,
    bearerToken: String,
    challengeId: String,
    name: String,
    credentialJson: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val credential = parseKoJson(credentialJson)
        ?: return@withContext KoApiResult.Failure("The passkey response was malformed.")
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/passkeys/register",
        method = "POST",
        bearerToken = bearerToken,
        fields = mapOf(
            "challenge_id" to KoJson.Str(challengeId),
            "name" to KoJson.Str(name.trim().ifEmpty { resolvedMobileDeviceName() }),
            "credential" to credential,
        ),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Passkey added to your account.")
    } else {
        failureFrom(res, base, "Couldn't save passkey")
    }
}

actual suspend fun deletePasskey(
    serverUrl: String,
    bearerToken: String,
    passkeyId: String,
    currentPassword: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/passkeys/$passkeyId",
        method = "DELETE",
        bearerToken = bearerToken,
        fields = mapOf("password" to KoJson.Str(currentPassword)),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Passkey removed.")
    } else {
        failureFrom(res, base, "Couldn't remove passkey")
    }
}

private val authSecureRandom = SecureRandom()

actual fun generatePkcePair(): KoPkcePair {
    val bytes = ByteArray(48)
    authSecureRandom.nextBytes(bytes)
    val verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
    val challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    return KoPkcePair(codeVerifier = verifier, codeChallenge = challenge)
}

actual fun generateAuthNonce(): String {
    val bytes = ByteArray(32)
    authSecureRandom.nextBytes(bytes)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
}

actual suspend fun signInWithGoogleIdToken(
    serverUrl: String,
    idToken: String,
    nonce: String?,
): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val fields = buildMap<String, KoJson> {
            put("id_token", KoJson.Str(idToken))
            put("device_name", KoJson.Str(resolvedMobileDeviceName()))
            nonce?.trim()?.takeIf { it.isNotEmpty() }?.let { put("nonce", KoJson.Str(it)) }
        }
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/social/google",
            fields = fields,
        )
        toLoginResult(res, base, fallbackEmail = "")
    }

actual suspend fun exchangeSocialAuthCode(
    serverUrl: String,
    code: String,
    codeVerifier: String?,
): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val fields = buildMap<String, KoJson> {
            put("code", KoJson.Str(code))
            put("device_name", KoJson.Str(resolvedMobileDeviceName()))
            codeVerifier?.trim()?.takeIf { it.isNotEmpty() }?.let { put("code_verifier", KoJson.Str(it)) }
        }
        val res = requestJson(
            base = base,
            path = "/api/v1/auth/social/exchange",
            fields = fields,
        )
        toLoginResult(res, base, fallbackEmail = "")
    }

actual suspend fun lookupSignupEmail(
    serverUrl: String,
    email: String,
): KoApiResult<KoSignupLookupResult> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/signup/email-lookup",
        fields = mapOf("email" to KoJson.Str(email.trim().lowercase())),
    )
    val root = parseKoJson(res.body) as? KoJson.Obj
    if (res.code in 200..299 && root != null) {
        val found = root.bool("found", false)
        KoApiResult.Success(
            KoSignupLookupResult(
                found = found,
                userType = root.str("type")?.trim()?.lowercase().orEmpty(),
                accountExists = root.bool("account_exists", false),
                message = root.str("message")?.trim().orEmpty(),
            ),
        )
    } else {
        failureFrom(res, base, "Couldn't check that email")
    }
}

actual suspend fun sendSignupOtp(
    serverUrl: String,
    email: String,
    userType: String,
    identifier: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        put("email", KoJson.Str(email.trim().lowercase()))
        put("user_type", KoJson.Str(userType.trim().lowercase()))
        val cleanId = identifier.trim()
        if (userType.equals("faculty", ignoreCase = true)) {
            if (cleanId.isNotEmpty()) put("faculty_id_number", KoJson.Str(cleanId))
        } else {
            put("identifier", KoJson.Str(cleanId))
        }
    }
    val res = requestJson(base = base, path = "/api/v1/auth/signup/send-otp", fields = fields)
    if (res.code in 200..299) {
        KoApiResult.Success(
            extractApiErrorMessage(res.body) ?: "Verification code sent to your email.",
        )
    } else {
        failureFrom(res, base, "Couldn't send verification code")
    }
}

actual suspend fun completeAccountSignup(
    serverUrl: String,
    email: String,
    userType: String,
    name: String,
    identifier: String,
    otp: String,
    password: String,
): KoLoginResult = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
    val fields = buildMap<String, KoJson> {
        put("email", KoJson.Str(email.trim().lowercase()))
        put("user_type", KoJson.Str(userType.trim().lowercase()))
        put("name", KoJson.Str(name.trim()))
        put("otp", KoJson.Str(otp.trim()))
        put("password", KoJson.Str(password))
        put("password_confirmation", KoJson.Str(password))
        val cleanId = identifier.trim()
        if (userType.equals("faculty", ignoreCase = true)) {
            if (cleanId.isNotEmpty()) put("faculty_id_number", KoJson.Str(cleanId))
        } else {
            put("identifier", KoJson.Str(cleanId))
        }
    }
    val res = requestJson(base = base, path = "/api/v1/auth/signup", fields = fields)
    toLoginResult(res, base, fallbackEmail = email.trim().lowercase())
}

actual suspend fun fetchActiveSessions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<KoDeviceSession>> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/tokens",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't load active sessions")
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoApiResult.Failure("Unexpected response from $base")
    val list = root.arr("data").filterIsInstance<KoJson.Obj>().mapNotNull { obj ->
        val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        KoDeviceSession(
            id = id,
            name = obj.str("name")?.trim()?.ifEmpty { "Mobile device" } ?: "Mobile device",
            lastUsedAt = obj.str("last_used_at")?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() },
            expiresAt = obj.str("expires_at")?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
    KoApiResult.Success(list)
}

actual suspend fun revokeDeviceSession(
    serverUrl: String,
    bearerToken: String,
    tokenId: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/tokens/$tokenId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiErrorMessage(res.body) ?: "Device signed out.")
    } else {
        failureFrom(res, base, "Couldn't sign out that device")
    }
}

actual suspend fun revokeAllDeviceSessions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/logout-all",
        method = "POST",
        bearerToken = bearerToken,
        fields = emptyMap(),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiErrorMessage(res.body) ?: "All mobile devices signed out.")
    } else {
        failureFrom(res, base, "Couldn't sign out all devices")
    }
}

internal fun parseMfaStatusObj(obj: KoJson.Obj): KoMfaStatus {
    val appObj = obj.obj("authenticator_app")
    val emailObj = obj.obj("email_authentication")
    val passkeyObj = obj.obj("passkeys")
    val appEnabled = appObj?.bool("enabled", false) ?: obj.bool("two_factor_enabled", false)
    val recoveryCount = appObj?.int("recovery_codes_count", 0) ?: obj.int("recovery_codes_count", 0)
    val emailEnabled = emailObj?.bool("enabled", false) ?: obj.bool("email_two_factor_enabled", false)
    val passkeysCount = passkeyObj?.int("count", 0) ?: 0
    val derivedCount = (if (appEnabled) 1 else 0) + (if (emailEnabled) 1 else 0) + (if (passkeysCount > 0) 1 else 0)
    return KoMfaStatus(
        securityTwoFactorEnabled = obj.bool("security_two_factor_enabled", true),
        requiresTwoFactorChallenge = obj.bool("requires_two_factor_challenge", false),
        hasPassword = obj.bool("has_password", true),
        authenticatorAppEnabled = appEnabled,
        recoveryCodesCount = recoveryCount.coerceAtLeast(0),
        emailAuthEnabled = emailEnabled,
        emailAddress = emailObj?.str("email")?.trim()?.takeIf { it.isNotEmpty() },
        passkeysSupported = passkeyObj?.bool("supported", false) ?: false,
        passkeysCount = passkeysCount.coerceAtLeast(0),
        passkeyAppVerified = (passkeyObj?.get("app_verified") as? KoJson.Bool)?.value,
        passkeyRpId = passkeyObj?.str("rp_id")?.trim()?.takeIf { it.isNotEmpty() },
        configuredMethodsCount = obj.int("configured_methods_count", derivedCount).coerceAtLeast(0),
    )
}

internal fun parseMfaStatus(body: String): KoMfaStatus? {
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseMfaStatusObj(data)
}

internal fun parseMfaAppSetup(body: String): KoMfaAppSetup? {
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val setupId = data.str("setup_id")?.trim().orEmpty()
    val secret = data.str("secret")?.trim().orEmpty()
    val otpauthUri = data.str("otpauth_uri")?.trim().orEmpty()
    if (setupId.isEmpty() || secret.isEmpty()) return null
    return KoMfaAppSetup(
        setupId = setupId,
        secret = secret,
        otpauthUri = otpauthUri.ifEmpty { "otpauth://totp/KoAkademy?secret=$secret" },
        qrCodeDataUri = data.str("qr_code")?.trim()?.takeIf { it.isNotEmpty() },
        expiresAt = data.str("expires_at")?.trim()?.takeIf { it.isNotEmpty() },
    )
}

internal fun parseMfaActionOutcome(body: String, fallbackMessage: String): KoMfaActionOutcome? {
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: return null
    val codes = root.arr("recovery_codes")
        .mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { c -> c.isNotEmpty() } }
    val msg = root.str("message")?.trim()?.takeIf { it.isNotEmpty() } ?: fallbackMessage
    return KoMfaActionOutcome(
        message = msg,
        status = parseMfaStatusObj(data),
        recoveryCodes = codes,
    )
}

actual suspend fun fetchMfaStatus(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoMfaStatus> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = appendAndroidAppIdentityQuery("/api/v1/auth/mfa"),
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't load MFA settings")
    val parsed = parseMfaStatus(res.body)
        ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

actual suspend fun updateMfaProtection(
    serverUrl: String,
    bearerToken: String,
    enabled: Boolean,
    currentPassword: String?,
): KoApiResult<KoMfaActionOutcome> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        put("enabled", KoJson.Bool(enabled))
        currentPassword?.takeIf { it.isNotEmpty() }?.let { put("password", KoJson.Str(it)) }
    }
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/protection",
        method = "PUT",
        bearerToken = bearerToken,
        fields = fields,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't update login protection")
    val parsed = parseMfaActionOutcome(
        res.body,
        if (enabled) "Two-factor login protection is now on." else "Two-factor login protection paused.",
    ) ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

actual suspend fun updateMfaEmailAuth(
    serverUrl: String,
    bearerToken: String,
    enabled: Boolean,
    currentPassword: String?,
): KoApiResult<KoMfaActionOutcome> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        put("enabled", KoJson.Bool(enabled))
        currentPassword?.takeIf { it.isNotEmpty() }?.let { put("password", KoJson.Str(it)) }
    }
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/email",
        method = "PUT",
        bearerToken = bearerToken,
        fields = fields,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't update email codes")
    val parsed = parseMfaActionOutcome(
        res.body,
        if (enabled) "Email verification codes enabled." else "Email verification codes disabled.",
    ) ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

actual suspend fun beginMfaAppSetup(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoMfaAppSetup> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/app/setup",
        method = "POST",
        bearerToken = bearerToken,
        fields = emptyMap(),
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't start authenticator setup")
    val parsed = parseMfaAppSetup(res.body)
        ?: return@withContext KoApiResult.Failure("Server returned invalid authenticator setup details.")
    KoApiResult.Success(parsed)
}

actual suspend fun confirmMfaAppSetup(
    serverUrl: String,
    bearerToken: String,
    setupId: String,
    code: String,
): KoApiResult<KoMfaActionOutcome> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/app/confirm",
        method = "POST",
        bearerToken = bearerToken,
        fields = mapOf(
            "setup_id" to KoJson.Str(setupId),
            "code" to KoJson.Str(code.trim()),
        ),
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't verify authenticator code")
    val parsed = parseMfaActionOutcome(res.body, "Authenticator app enabled.")
        ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

actual suspend fun regenerateMfaRecoveryCodes(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String?,
): KoApiResult<KoMfaActionOutcome> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        currentPassword?.takeIf { it.isNotEmpty() }?.let { put("password", KoJson.Str(it)) }
    }
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/app/recovery-codes",
        method = "POST",
        bearerToken = bearerToken,
        fields = fields,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't regenerate recovery codes")
    val parsed = parseMfaActionOutcome(res.body, "Recovery codes have been regenerated.")
        ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

actual suspend fun disableMfaApp(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String?,
): KoApiResult<KoMfaActionOutcome> = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext noServer()
    val fields = buildMap<String, KoJson> {
        currentPassword?.takeIf { it.isNotEmpty() }?.let { put("password", KoJson.Str(it)) }
    }
    val res = requestJson(
        base = base,
        path = "/api/v1/auth/mfa/app",
        method = "DELETE",
        bearerToken = bearerToken,
        fields = fields,
    )
    if (res.code !in 200..299) return@withContext failureFrom(res, base, "Couldn't remove authenticator app")
    val parsed = parseMfaActionOutcome(res.body, "Authenticator app removed.")
        ?: return@withContext KoApiResult.Failure("Unexpected MFA response from $base")
    KoApiResult.Success(parsed)
}

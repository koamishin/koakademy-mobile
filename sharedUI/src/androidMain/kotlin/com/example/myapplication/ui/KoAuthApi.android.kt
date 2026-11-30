package com.example.myapplication.ui

import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DEVICE_NAME = "KoAkademy Android"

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
    val message = extractApiErrorMessage(res.body)
        ?: res.error
        ?: if (res.code > 0) "$fallback (HTTP ${res.code})" else "Unable to connect to $cleanBase"
    return KoApiResult.Failure(message, unsupported = isUnsupported(res.code))
}

private fun post(base: String, path: String, fields: Map<String, KoJson>): ApiHttpResponse =
    executeApiRequest(
        endpoint = "$base$path",
        method = "POST",
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )

/** Shared handling of every endpoint that ends in a Sanctum token (password, magic link, passkey…). */
internal fun toLoginResult(res: ApiHttpResponse, cleanBase: String, fallbackEmail: String): KoLoginResult {
    if (res.code == 202) {
        return KoLoginResult.Failure(
            "Two-factor verification is enabled on this account and is not yet supported in this screen.",
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val message = extractApiErrorMessage(res.body)
            ?: res.error
            ?: if (res.code > 0) "Sign-in failed (HTTP ${res.code})" else "Unable to connect to $cleanBase"
        return KoLoginResult.Failure(message)
    }

    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return KoLoginResult.Failure("Unexpected response from $cleanBase")
    val data = root.obj("data") ?: root
    val token = data.str("token")?.trim().orEmpty()
    if (token.isEmpty()) return KoLoginResult.Failure("Server did not issue an access token.")

    val userObj = data.obj("user")
    val roleStr = userObj?.str("role")?.trim()?.lowercase().orEmpty()
    val role = if (roleStr in FACULTY_ROLE_NAMES) PortalRole.Faculty else PortalRole.Student
    val userEmail = userObj?.str("email")?.trim()?.ifEmpty { null } ?: fallbackEmail
    val fullName = userObj?.str("name")?.trim()?.ifEmpty { null } ?: userEmail
    val department = userObj?.str("department")?.trim().orEmpty()
    val account = PortalAccount(
        id = userEmail.ifEmpty { fullName },
        name = fullName.ifEmpty { null },
        role = role,
        affiliation = when (role) {
            PortalRole.Student -> department.ifEmpty { "Student · Connected campus" }
            PortalRole.Faculty -> department.ifEmpty { "Faculty · Connected campus" }
        },
    )
    return KoLoginResult.Success(
        token = token,
        account = account,
        accountJson = serializeAccountCache(account),
    )
}

actual suspend fun fetchAuthMethods(serverUrl: String): AuthMethods? = withContext(Dispatchers.IO) {
    val base = cleanBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext null
    val res = executeApiRequest(endpoint = "$base/api/v1/auth/methods", method = "GET")
    if (res.code !in 200..299) return@withContext null
    val root = parseKoJson(res.body) as? KoJson.Obj ?: return@withContext null
    val data = root.obj("data") ?: root
    val social = data.obj("social")
    val google = social?.obj("google")
    AuthMethods(
        passwordReset = data.bool("password_reset", false),
        magicLink = data.bool("magic_link", false),
        emailOtp = data.bool("email_otp", false),
        passkeys = data.bool("passkeys", false),
        googleClientId = google?.str("client_id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: social?.str("google_client_id")?.trim()?.takeIf { it.isNotEmpty() },
    )
}

actual suspend fun requestPasswordReset(serverUrl: String, email: String): KoApiResult<String> =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext noServer()
        val res = post(base, "/api/v1/auth/forgot-password", mapOf("email" to KoJson.Str(email.trim())))
        if (res.code in 200..299) {
            KoApiResult.Success(
                extractApiErrorMessage(res.body)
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
    val res = post(
        base,
        "/api/v1/auth/reset-password",
        mapOf(
            "email" to KoJson.Str(email.trim()),
            "token" to KoJson.Str(code.trim()),
            "password" to KoJson.Str(password),
            "password_confirmation" to KoJson.Str(password),
        ),
    )
    if (res.code in 200..299) {
        KoApiResult.Success(extractApiErrorMessage(res.body) ?: "Password updated. You can sign in now.")
    } else {
        failureFrom(res, base, "Couldn't reset the password")
    }
}

actual suspend fun requestEmailSignIn(serverUrl: String, email: String): KoApiResult<String> =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext noServer()
        val res = post(
            base,
            "/api/v1/auth/email/request",
            mapOf(
                "email" to KoJson.Str(email.trim()),
                "device_name" to KoJson.Str(DEVICE_NAME),
            ),
        )
        if (res.code in 200..299) {
            KoApiResult.Success(
                extractApiErrorMessage(res.body) ?: "Check your inbox for a sign-in link and code.",
            )
        } else {
            failureFrom(res, base, "Couldn't send the sign-in email")
        }
    }

actual suspend fun verifyMagicLink(serverUrl: String, token: String): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val res = post(
            base,
            "/api/v1/auth/magic-link/verify",
            mapOf("token" to KoJson.Str(token), "device_name" to KoJson.Str(DEVICE_NAME)),
        )
        toLoginResult(res, base, fallbackEmail = "")
    }

actual suspend fun verifyEmailCode(serverUrl: String, email: String, code: String): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val res = post(
            base,
            "/api/v1/auth/email/verify",
            mapOf(
                "email" to KoJson.Str(email.trim()),
                "code" to KoJson.Str(code.trim()),
                "device_name" to KoJson.Str(DEVICE_NAME),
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
    val res = post(base, "/api/v1/auth/passkeys/options", fields)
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
    val res = post(
        base,
        "/api/v1/auth/passkeys/verify",
        mapOf(
            "challenge_id" to KoJson.Str(challengeId),
            "credential" to credential,
            "device_name" to KoJson.Str(DEVICE_NAME),
        ),
    )
    toLoginResult(res, base, fallbackEmail = "")
}

actual suspend fun signInWithGoogleIdToken(serverUrl: String, idToken: String): KoLoginResult =
    withContext(Dispatchers.IO) {
        val base = cleanBaseUrl(serverUrl)
        if (base.isEmpty()) return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
        val res = post(
            base,
            "/api/v1/auth/social/google",
            mapOf("id_token" to KoJson.Str(idToken), "device_name" to KoJson.Str(DEVICE_NAME)),
        )
        toLoginResult(res, base, fallbackEmail = "")
    }

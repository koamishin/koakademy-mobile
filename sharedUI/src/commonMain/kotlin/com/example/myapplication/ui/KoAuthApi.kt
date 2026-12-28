package com.example.myapplication.ui

import com.example.myapplication.auth.AuthMethods

/** Outcome of a non-login auth call (reset email requested, password changed, challenge issued…). */
sealed interface KoApiResult<out T> {
    data class Success<T>(val value: T) : KoApiResult<T>

    /** [unsupported] is true when the server doesn't implement the endpoint (404/405/501). */
    data class Failure(
        val message: String,
        val unsupported: Boolean = false,
        val error: KoApiError? = null,
    ) : KoApiResult<Nothing>
}

/** WebAuthn assertion challenge issued by the server for a passkey sign-in. */
data class KoPasskeyChallenge(
    val challengeId: String,
    /** `PublicKeyCredentialRequestOptions` JSON handed verbatim to the platform credential API. */
    val requestOptionsJson: String,
)

/** WebAuthn creation challenge issued by the server to register a new passkey on this device. */
data class KoPasskeyRegistrationChallenge(
    val challengeId: String,
    /** `PublicKeyCredentialCreationOptions` JSON handed verbatim to Android Credential Manager. */
    val creationOptionsJson: String,
)

/** Registered passkey metadata listed in Profile → Security → Passkeys. */
data class KoPasskeyItem(
    val id: String,
    val name: String,
    val createdAt: String? = null,
    val lastUsedAt: String? = null,
)

/** Unified Multi-Factor Authentication snapshot from `GET /api/v1/auth/mfa`. */
data class KoMfaStatus(
    val securityTwoFactorEnabled: Boolean = true,
    val requiresTwoFactorChallenge: Boolean = false,
    val hasPassword: Boolean = true,
    val authenticatorAppEnabled: Boolean = false,
    val recoveryCodesCount: Int = 0,
    val emailAuthEnabled: Boolean = false,
    val emailAddress: String? = null,
    val passkeysSupported: Boolean = false,
    val passkeysCount: Int = 0,
    val passkeyAppVerified: Boolean? = null,
    val passkeyRpId: String? = null,
    val configuredMethodsCount: Int = 0,
) {
    val hasAnyMethodConfigured: Boolean
        get() = configuredMethodsCount > 0 || authenticatorAppEnabled || emailAuthEnabled || passkeysCount > 0
}

/** Pending authenticator app enrollment payload from `POST /api/v1/auth/mfa/app/setup`. */
data class KoMfaAppSetup(
    val setupId: String,
    val secret: String,
    val otpauthUri: String,
    val qrCodeDataUri: String? = null,
    val expiresAt: String? = null,
)

/** Outcome returned by MFA mutations, including one-time plaintext [recoveryCodes] when generated. */
data class KoMfaActionOutcome(
    val message: String,
    val status: KoMfaStatus,
    val recoveryCodes: List<String> = emptyList(),
)

/** `GET /api/v1/auth/methods` — which alternative sign-in methods the school enabled. */
expect suspend fun fetchAuthMethods(serverUrl: String): AuthMethods?

/** `POST /api/v1/auth/challenge/email` — emails a 6-digit 2FA verification code (KoAkademy built-in). */
expect suspend fun sendTwoFactorEmailCode(serverUrl: String, challengeId: String): KoApiResult<String>

/** `POST /api/v1/auth/challenge/passkey/options` — issues user-scoped WebAuthn assertion options for 2FA. */
expect suspend fun requestTwoFactorPasskeyOptions(
    serverUrl: String,
    challengeId: String,
): KoApiResult<KoPasskeyChallenge>

/** `POST /api/v1/auth/challenge/verify` — verifies a WebAuthn passkey assertion to complete a 2FA challenge. */
expect suspend fun verifyTwoFactorPasskeyChallenge(
    serverUrl: String,
    challengeId: String,
    credentialJson: String,
): KoLoginResult

/** `POST /api/v1/auth/challenge/verify` — verifies a TOTP/email code or recovery code (KoAkademy built-in). */
expect suspend fun verifyTwoFactorChallenge(
    serverUrl: String,
    challengeId: String,
    code: String? = null,
    recoveryCode: String? = null,
    method: String? = null,
): KoLoginResult

/** `POST /api/v1/auth/forgot-password` — emails a reset code/link (KoAkademy built-in). */
expect suspend fun requestPasswordReset(serverUrl: String, email: String): KoApiResult<String>

/** `POST /api/v1/auth/reset-password` — completes a reset with the emailed [code] (KoAkademy built-in). */
expect suspend fun confirmPasswordReset(
    serverUrl: String,
    email: String,
    code: String,
    password: String,
): KoApiResult<String>

/** `PUT /api/v1/auth/password` — updates the signed-in user's password (KoAkademy built-in). */
expect suspend fun updateAccountPassword(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String,
    newPassword: String,
): KoApiResult<String>

/** `POST /api/v1/auth/email/request` — emails a one-tap magic link plus optional 6-digit code. */
expect suspend fun requestEmailSignIn(serverUrl: String, email: String): KoApiResult<String>

/** `POST /api/v1/auth/magic-link/verify` — exchanges a magic-link token for a bearer token. */
expect suspend fun verifyMagicLink(serverUrl: String, token: String): KoLoginResult

/** `POST /api/v1/auth/email/verify` — exchanges the emailed one-time code for a bearer token. */
expect suspend fun verifyEmailCode(serverUrl: String, email: String, code: String): KoLoginResult

/** `POST /api/v1/auth/passkeys/options` — starts a discoverable passkey sign-in. */
expect suspend fun requestPasskeyChallenge(serverUrl: String, email: String?): KoApiResult<KoPasskeyChallenge>

/** `POST /api/v1/auth/passkeys/verify` — validates the signed assertion and issues a bearer token. */
expect suspend fun verifyPasskeyAssertion(
    serverUrl: String,
    challengeId: String,
    credentialJson: String,
): KoLoginResult

/** `GET /api/v1/auth/passkeys` — lists passkeys registered to the signed-in account. */
expect suspend fun fetchPasskeys(serverUrl: String, bearerToken: String): KoApiResult<List<KoPasskeyItem>>

/** `POST /api/v1/auth/passkeys/register/options` — requests WebAuthn creation options for this device. */
expect suspend fun requestPasskeyRegistrationOptions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoPasskeyRegistrationChallenge>

/** `POST /api/v1/auth/passkeys/register` — persists a newly created passkey on the server. */
expect suspend fun registerPasskey(
    serverUrl: String,
    bearerToken: String,
    challengeId: String,
    name: String,
    credentialJson: String,
): KoApiResult<String>

/** `DELETE /api/v1/auth/passkeys/{id}` — removes a passkey after confirming current password. */
expect suspend fun deletePasskey(
    serverUrl: String,
    bearerToken: String,
    passkeyId: String,
    currentPassword: String,
): KoApiResult<String>

/** PKCE S256 verifier + challenge pair for binding mobile Custom Tab OAuth callbacks to this app. */
data class KoPkcePair(
    val codeVerifier: String,
    val codeChallenge: String,
)

/** In-memory holder for the active Custom Tab OAuth PKCE verifier (never persisted to disk). */
object PendingSocialPkceStore {
    private var activeServerUrl: String? = null
    private var activeVerifier: String? = null

    fun store(serverUrl: String, codeVerifier: String) {
        activeServerUrl = serverUrl.trim().trimEnd('/').lowercase()
        activeVerifier = codeVerifier
    }

    fun consume(serverUrl: String): String? {
        val normalized = serverUrl.trim().trimEnd('/').lowercase()
        val storedServer = activeServerUrl
        val verifier = activeVerifier
        activeServerUrl = null
        activeVerifier = null
        return if (storedServer == null || storedServer == normalized) verifier else null
    }
}

/** Generates a cryptographically random PKCE S256 verifier/challenge pair. */
expect fun generatePkcePair(): KoPkcePair

/** Generates a cryptographically random URL-safe nonce for native Google ID token replay protection. */
expect fun generateAuthNonce(): String

/** `POST /api/v1/auth/social/google` — exchanges a native Google ID token for a bearer token. */
expect suspend fun signInWithGoogleIdToken(
    serverUrl: String,
    idToken: String,
    nonce: String? = null,
): KoLoginResult

/** `POST /api/v1/auth/social/exchange` — exchanges a one-time social callback code for a bearer token. */
expect suspend fun exchangeSocialAuthCode(
    serverUrl: String,
    code: String,
    codeVerifier: String? = null,
): KoLoginResult

/** Result of looking up an institutional email for self-service account activation. */
data class KoSignupLookupResult(
    val found: Boolean,
    val userType: String = "",
    val accountExists: Boolean = false,
    val message: String = "",
)

/** An active Sanctum mobile device session returned by `GET /api/v1/auth/tokens`. */
data class KoDeviceSession(
    val id: String,
    val name: String,
    val lastUsedAt: String? = null,
    val createdAt: String? = null,
    val expiresAt: String? = null,
)

/** `POST /api/v1/auth/signup/email-lookup` — checks if the email belongs to an unactivated student/faculty record. */
expect suspend fun lookupSignupEmail(serverUrl: String, email: String): KoApiResult<KoSignupLookupResult>

/** `POST /api/v1/auth/signup/send-otp` — validates student/faculty ID and sends a 6-digit activation OTP. */
expect suspend fun sendSignupOtp(
    serverUrl: String,
    email: String,
    userType: String,
    identifier: String,
): KoApiResult<String>

/** `POST /api/v1/auth/signup` — activates the account with the OTP + chosen password and signs the user in. */
expect suspend fun completeAccountSignup(
    serverUrl: String,
    email: String,
    userType: String,
    name: String,
    identifier: String,
    otp: String,
    password: String,
): KoLoginResult

/** `GET /api/v1/auth/tokens` — lists active mobile device tokens for the signed-in user. */
expect suspend fun fetchActiveSessions(serverUrl: String, bearerToken: String): KoApiResult<List<KoDeviceSession>>

/** `DELETE /api/v1/auth/tokens/{id}` — revokes a specific mobile device token. */
expect suspend fun revokeDeviceSession(
    serverUrl: String,
    bearerToken: String,
    tokenId: String,
): KoApiResult<String>

/** `POST /api/v1/auth/logout-all` — signs out all mobile devices for the signed-in user. */
expect suspend fun revokeAllDeviceSessions(serverUrl: String, bearerToken: String): KoApiResult<String>

/** `GET /api/v1/auth/mfa` — fetches current MFA methods, login protection state, and recovery-code count. */
expect suspend fun fetchMfaStatus(serverUrl: String, bearerToken: String): KoApiResult<KoMfaStatus>

/** `PUT /api/v1/auth/mfa/protection` — enables or pauses two-factor challenges on login. */
expect suspend fun updateMfaProtection(
    serverUrl: String,
    bearerToken: String,
    enabled: Boolean,
    currentPassword: String? = null,
): KoApiResult<KoMfaActionOutcome>

/** `PUT /api/v1/auth/mfa/email` — enables or disables email one-time authentication codes. */
expect suspend fun updateMfaEmailAuth(
    serverUrl: String,
    bearerToken: String,
    enabled: Boolean,
    currentPassword: String? = null,
): KoApiResult<KoMfaActionOutcome>

/** `POST /api/v1/auth/mfa/app/setup` — starts TOTP authenticator app setup and returns secret/QR/URI. */
expect suspend fun beginMfaAppSetup(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoMfaAppSetup>

/** `POST /api/v1/auth/mfa/app/confirm` — confirms TOTP setup with a 6-digit code and returns recovery codes once. */
expect suspend fun confirmMfaAppSetup(
    serverUrl: String,
    bearerToken: String,
    setupId: String,
    code: String,
): KoApiResult<KoMfaActionOutcome>

/** `POST /api/v1/auth/mfa/app/recovery-codes` — regenerates recovery codes after password confirmation. */
expect suspend fun regenerateMfaRecoveryCodes(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String? = null,
): KoApiResult<KoMfaActionOutcome>

/** `DELETE /api/v1/auth/mfa/app` — removes the authenticator app and invalidates recovery codes. */
expect suspend fun disableMfaApp(
    serverUrl: String,
    bearerToken: String,
    currentPassword: String? = null,
): KoApiResult<KoMfaActionOutcome>

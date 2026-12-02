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

/** `POST /api/v1/auth/challenge/verify` — verifies a TOTP/email code or recovery code (KoAkademy built-in). */
expect suspend fun verifyTwoFactorChallenge(
    serverUrl: String,
    challengeId: String,
    code: String? = null,
    recoveryCode: String? = null,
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

/** `POST /api/v1/auth/social/google` — exchanges a native Google ID token for a bearer token. */
expect suspend fun signInWithGoogleIdToken(serverUrl: String, idToken: String): KoLoginResult

/** `POST /api/v1/auth/social/exchange` — exchanges a one-time social callback code for a bearer token. */
expect suspend fun exchangeSocialAuthCode(serverUrl: String, code: String): KoLoginResult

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

package com.example.myapplication.ui

import com.example.myapplication.auth.AuthMethods

/** Outcome of a non-login auth call (reset email requested, password changed, challenge issued…). */
sealed interface KoApiResult<out T> {
    data class Success<T>(val value: T) : KoApiResult<T>

    /** [unsupported] is true when the server doesn't implement the endpoint (404/405/501). */
    data class Failure(val message: String, val unsupported: Boolean = false) : KoApiResult<Nothing>
}

/** WebAuthn assertion challenge issued by the server for a passkey sign-in. */
data class KoPasskeyChallenge(
    val challengeId: String,
    /** `PublicKeyCredentialRequestOptions` JSON handed verbatim to the platform credential API. */
    val requestOptionsJson: String,
)

/** `GET /api/v1/auth/methods` — which alternative sign-in methods the school enabled. */
expect suspend fun fetchAuthMethods(serverUrl: String): AuthMethods?

/** `POST /api/v1/auth/forgot-password` — emails a reset code/link. */
expect suspend fun requestPasswordReset(serverUrl: String, email: String): KoApiResult<String>

/** `POST /api/v1/auth/reset-password` — completes a reset with the emailed [code]. */
expect suspend fun confirmPasswordReset(
    serverUrl: String,
    email: String,
    code: String,
    password: String,
): KoApiResult<String>

/** `POST /api/v1/auth/email/request` — emails a one-tap magic link plus a 6-digit code. */
expect suspend fun requestEmailSignIn(serverUrl: String, email: String): KoApiResult<String>

/** `POST /api/v1/auth/magic-link/verify` — exchanges a magic-link token for a bearer token. */
expect suspend fun verifyMagicLink(serverUrl: String, token: String): KoLoginResult

/** `POST /api/v1/auth/email/verify` — exchanges the emailed one-time code for a bearer token. */
expect suspend fun verifyEmailCode(serverUrl: String, email: String, code: String): KoLoginResult

/** `POST /api/v1/auth/passkeys/options` — starts a (usernameless when [email] is blank) passkey sign-in. */
expect suspend fun requestPasskeyChallenge(serverUrl: String, email: String?): KoApiResult<KoPasskeyChallenge>

/** `POST /api/v1/auth/passkeys/verify` — validates the signed assertion and issues a bearer token. */
expect suspend fun verifyPasskeyAssertion(
    serverUrl: String,
    challengeId: String,
    credentialJson: String,
): KoLoginResult

/** `POST /api/v1/auth/social/google` — exchanges a Google ID token for a bearer token. */
expect suspend fun signInWithGoogleIdToken(serverUrl: String, idToken: String): KoLoginResult

package com.example.myapplication.ui

import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.StudentPortalData

sealed interface KoLoginResult {
    data class Success(
        val token: String,
        val account: PortalAccount,
        val accountJson: String,
    ) : KoLoginResult

    /** Returned on HTTP 202 when the account has 2FA (TOTP authenticator and/or email OTP) enabled. */
    data class TwoFactorRequired(
        val challengeId: String,
        val methods: List<String>,
        val expiresAt: String? = null,
        val message: String = "Additional authentication is required.",
    ) : KoLoginResult

    data class Failure(val message: String) : KoLoginResult
}

sealed interface KoPortalSyncResult<out T> {
    data class Success<T>(
        val data: T,
        val account: PortalAccount,
        val rawJson: String,
        val syncedAt: String,
    ) : KoPortalSyncResult<T>

    data class Failure(
        val message: String,
        val isUnauthorized: Boolean = false,
    ) : KoPortalSyncResult<Nothing>
}

sealed interface PortalSyncState {
    data object Demo : PortalSyncState
    data object Syncing : PortalSyncState
    data class Synced(val syncedAt: String) : PortalSyncState
    data class OfflineCached(val syncedAt: String?, val reason: String) : PortalSyncState
    data class Error(val message: String) : PortalSyncState
}

/** Authenticates against `$serverUrl/api/v1/auth/login` and issues a Sanctum bearer token. */
expect suspend fun loginToKoAkademy(
    serverUrl: String,
    email: String,
    password: String,
): KoLoginResult

/** Fetches live student portal data from `$serverUrl/api/v1/student/portal`. */
expect suspend fun fetchStudentPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<StudentPortalData>

/** Fetches live faculty profile, assigned classes, schedules, and student rosters. */
expect suspend fun fetchFacultyPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<FacultyPortalData>

/** Best-effort token revocation on sign-out. */
expect suspend fun logoutFromKoAkademy(serverUrl: String, token: String)

expect fun serializeAccountCache(account: PortalAccount): String

expect fun parseCachedAccount(json: String?): PortalAccount?

expect fun parseCachedStudentPortal(json: String?): StudentPortalData?

expect fun parseCachedFacultyPortal(json: String?): FacultyPortalData?

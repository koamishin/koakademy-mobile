package com.example.myapplication.ui

import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminGradeReleaseItem
import com.example.myapplication.portal.AdminManagedUser
import com.example.myapplication.portal.AdminPageResult
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminPresenceRefreshPayload
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentHoldBadge
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.GradingPolicyBand
import com.example.myapplication.portal.GradingPolicyComponent
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.StudentGradingPolicy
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
        val emailCodeSent: Boolean = false,
    ) : KoLoginResult

    data class Failure(
        val message: String,
        val error: KoApiError? = null,
    ) : KoLoginResult
}

sealed interface KoPortalSyncResult<out T> {
    data class Success<T>(
        val data: T,
        val account: PortalAccount,
        val rawJson: String,
        val syncedAt: String,
        val etag: String? = null,
    ) : KoPortalSyncResult<T>

    data class NotModified(
        val syncedAt: String,
    ) : KoPortalSyncResult<Nothing>

    data class Failure(
        val message: String,
        val isUnauthorized: Boolean = false,
        val error: KoApiError? = null,
    ) : KoPortalSyncResult<Nothing>
}

sealed interface PortalSyncState {
    data object Demo : PortalSyncState
    data object Syncing : PortalSyncState
    data class Synced(val syncedAt: String) : PortalSyncState
    data class OfflineCached(
        val syncedAt: String?,
        val reason: String,
        val error: KoApiError? = null,
    ) : PortalSyncState
    data class Error(
        val message: String,
        val error: KoApiError? = null,
    ) : PortalSyncState
}

/** Returns the attached [KoApiError] when either a hard error or a cached-fallback sync error occurred. */
val PortalSyncState.activeError: KoApiError?
    get() = when (this) {
        is PortalSyncState.Error -> error
        is PortalSyncState.OfflineCached -> error
        else -> null
    }

val PortalSyncState.hasSyncFailure: Boolean
    get() = this is PortalSyncState.Error || (this is PortalSyncState.OfflineCached && error != null)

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
    ifNoneMatch: String? = null,
): KoPortalSyncResult<StudentPortalData>

/** Fetches live faculty profile, assigned classes, schedules, and student rosters. */
expect suspend fun fetchFacultyPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<FacultyPortalData>

/** Result of a live student verification call against `POST /api/students/verify`. */
data class StudentVerifyResult(
    val exists: Boolean,
    val studentId: String,
    val fullName: String,
    val email: String,
    val status: GateScanStatus,
    val note: String,
    val syncedToServer: Boolean,
)

/** Fetches live admin overview, pending approvals, and campus pulse from `$serverUrl/api/v1/admin/portal`. */
expect suspend fun fetchAdminPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
    ifNoneMatch: String? = null,
): KoPortalSyncResult<AdminPortalData>

/** Verifies a scanned or typed student ID/email against `$serverUrl/api/students/verify`. */
expect suspend fun verifyStudentOnServer(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
): StudentVerifyResult?

/** Toggles user suspension via `POST /api/v1/admin/users/{userId}/toggle-suspend`. */
expect suspend fun toggleAdminUserSuspension(
    serverUrl: String,
    token: String,
    userId: String,
): Result<Boolean>

/** Revokes all active Sanctum tokens & sessions via `POST /api/v1/admin/users/{userId}/revoke-sessions`. */
expect suspend fun revokeAdminUserSessions(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String>

/** Posts a reply to a help ticket via `POST /api/v1/admin/tickets/{ticketId}/reply`. */
expect suspend fun replyAdminTicket(
    serverUrl: String,
    token: String,
    ticketId: String,
    message: String,
): Result<String>

/** Updates help ticket status via `PATCH /api/v1/admin/tickets/{ticketId}/status`. */
expect suspend fun updateAdminTicketStatus(
    serverUrl: String,
    token: String,
    ticketId: String,
    statusApiValue: String,
): Result<String>

/** Updates an institutional feature toggle via `PATCH /api/v1/admin/feature-toggles`. */
expect suspend fun updateAdminFeatureToggle(
    serverUrl: String,
    token: String,
    key: String,
    enabled: Boolean,
): Result<Boolean>

/** Approves or returns an inbox approval item via `POST /api/v1/admin/approvals/{approvalId}/decide`. */
expect suspend fun decideAdminApproval(
    serverUrl: String,
    token: String,
    approvalId: String,
    decision: String,
    note: String? = null,
    approvedAmount: Double? = null,
    paymentMethod: String? = null,
    referenceNumber: String? = null,
): Result<String>

/** Publishes a campus-wide announcement via `POST /api/v1/admin/broadcasts`. */
expect suspend fun sendAdminBroadcast(
    serverUrl: String,
    token: String,
    title: String,
    message: String,
    audience: String,
    urgent: Boolean,
): Result<AdminBroadcastItem>

/** Searches managed users across the full directory via `GET /api/v1/admin/users`. */
expect suspend fun searchAdminUsers(
    serverUrl: String,
    token: String,
    query: String,
    filter: String = "all",
): Result<List<AdminManagedUser>>

/** Paginated user search via `GET /api/v1/admin/users?page=...&per_page=...`. */
expect suspend fun searchAdminUsersPaged(
    serverUrl: String,
    token: String,
    query: String,
    filter: String = "all",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminManagedUser>>

/** Sends a password reset email via `POST /api/v1/admin/users/{userId}/send-password-reset`. */
expect suspend fun sendAdminUserPasswordReset(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String>

/** Marks a user's email as verified via `POST /api/v1/admin/users/{userId}/verify-email`. */
expect suspend fun verifyAdminUserEmail(
    serverUrl: String,
    token: String,
    userId: String,
): Result<Boolean>

/** Retries all failed queue jobs via `POST /api/v1/admin/jobs/retry-failed`. */
expect suspend fun retryAdminFailedJobs(
    serverUrl: String,
    token: String,
): Result<String>

/** Toggles campus room availability via `POST /api/v1/admin/rooms/{roomId}/toggle-active`. */
expect suspend fun toggleAdminRoomActive(
    serverUrl: String,
    token: String,
    roomId: String,
): Result<Boolean>

/** Switches active academic semester via `PATCH /api/v1/admin/term`. */
expect suspend fun updateAdminAcademicTerm(
    serverUrl: String,
    token: String,
    semester: Int,
): Result<String>

/** Searches student dossiers via `GET /api/v1/admin/students`. */
expect suspend fun searchAdminStudents(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminStudentDossier>>

/** Paginated student dossiers search via `GET /api/v1/admin/students?page=...&per_page=...`. */
expect suspend fun searchAdminStudentsPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminStudentDossier>>

/** Places an administrative or financial hold via `POST /api/v1/admin/students/{studentId}/holds`. */
expect suspend fun placeAdminStudentHold(
    serverUrl: String,
    token: String,
    studentDbId: String,
    office: String,
    title: String,
    reason: String,
    severity: String = "blocking",
): Result<AdminStudentHoldBadge>

/** Searches active classes & enrollment capacities via `GET /api/v1/admin/classes`. */
expect suspend fun searchAdminClasses(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminClassSnapshot>>

/** Paginated classes search via `GET /api/v1/admin/classes?page=...&per_page=...`. */
expect suspend fun searchAdminClassesPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int = 1,
    perPage: Int = 30,
): Result<AdminPageResult<AdminClassSnapshot>>

/** Persists a field inspection incident report via `POST /api/v1/admin/incidents`. */
expect suspend fun submitAdminIncidentReport(
    serverUrl: String,
    token: String,
    location: String,
    notes: String,
    category: String = "Field Inspection",
): Result<FieldIncidentReport>

/** Queries the Mobile Admin AI Assistant via `POST /api/v1/admin/ai/ask`. */
expect suspend fun askAdminAssistant(
    serverUrl: String,
    token: String,
    prompt: String,
): Result<AdminAiReply>

/** Fetches grade release readiness per class via `GET /api/v1/admin/grade-releases`. */
expect suspend fun fetchAdminGradeReleases(
    serverUrl: String,
    token: String,
): Result<List<AdminGradeReleaseItem>>

/** Publishes finalized grades for a class via `POST /api/v1/admin/grade-releases/{classId}/publish`. */
expect suspend fun publishAdminClassGrades(
    serverUrl: String,
    token: String,
    classId: String,
): Result<String>

/** Configures client headers (`X-KoAkademy-Client`, version, variant) sent on every API request. */
expect fun configureKoClientIdentity(appVersion: String, isWhitelabel: Boolean)

/** Lightweight foreground presence heartbeat (`POST /api/v1/auth/heartbeat`). */
expect suspend fun sendPresenceHeartbeat(serverUrl: String, token: String)

/** Fetches fresh real-time Mobile & Web active presence, active versions, and platform trends (`GET /api/v1/admin/presence`). */
expect suspend fun fetchAdminPresence(
    serverUrl: String,
    token: String,
): Result<AdminPresenceRefreshPayload>

/** Best-effort token revocation on sign-out. */
expect suspend fun logoutFromKoAkademy(serverUrl: String, token: String)

expect fun serializeAccountCache(account: PortalAccount): String

expect fun parseCachedAccount(json: String?): PortalAccount?

expect fun parseCachedStudentPortal(json: String?): StudentPortalData?

expect fun parseCachedFacultyPortal(json: String?): FacultyPortalData?

expect fun parseCachedAdminPortal(json: String?): AdminPortalData?

internal fun parseGradingPolicyFromObj(obj: KoJson.Obj?): StudentGradingPolicy? {
    if (obj == null) return null
    val bands = obj.arr("bands").filterIsInstance<KoJson.Obj>().mapIndexed { idx, b ->
        GradingPolicyBand(
            symbol = b.koCleanStr("symbol").orEmpty(),
            label = b.koCleanStr("label"),
            min = b.koDouble("min"),
            max = b.koDouble("max"),
            outcome = b.koCleanStr("outcome") ?: "pass",
            qualityPoints = b.koDouble("quality_points"),
            sortOrder = b.int("sort_order", idx),
        )
    }
    val components = obj.arr("components").filterIsInstance<KoJson.Obj>().mapIndexedNotNull { idx, c ->
        val key = c.koCleanStr("key") ?: return@mapIndexedNotNull null
        GradingPolicyComponent(
            key = key,
            label = c.koCleanStr("label") ?: key.replaceFirstChar { it.uppercaseChar() },
            weight = c.koDouble("weight") ?: 0.0,
            required = c.bool("required", true),
            sortOrder = c.int("sort_order", idx),
        )
    }
    return StudentGradingPolicy(
        name = obj.koCleanStr("name") ?: "Grading Policy",
        inputType = obj.koCleanStr("input_type") ?: "numeric",
        numericMin = obj.koDouble("numeric_min") ?: 1.0,
        numericMax = obj.koDouble("numeric_max") ?: 5.0,
        direction = obj.koCleanStr("direction") ?: "lower_is_better",
        decimalPlaces = obj.int("decimal_places", 2).coerceIn(0, 4),
        passingThreshold = obj.koDouble("passing_threshold"),
        scaleLabel = obj.koCleanStr("scale_label").orEmpty(),
        bands = bands,
        components = components,
    )
}

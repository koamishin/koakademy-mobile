package com.example.myapplication.ui

import com.example.myapplication.portal.AdminAiPendingApproval
import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.AdminAiToolCallSummary
import com.example.myapplication.portal.AdminApprovalItem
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
import com.example.myapplication.portal.KoAiAgentOption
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

/** Fetches live faculty portal snapshot (`GET /api/v1/faculty/portal` with ETag & legacy fallback). */
expect suspend fun fetchFacultyPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
    ifNoneMatch: String? = null,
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

/** Verifies and persists a campus gate scan via `POST /api/v1/admin/gate-logs` (with verify fallback). */
expect suspend fun recordGateScanOnServer(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
    direction: String = "entry",
    gateLabel: String = "Main Gate",
    checkpointType: String = "gate_entry",
    scannedAtIso: String? = null,
    clientScanId: String? = null,
): StudentVerifyResult?

/** Verifies and persists a campus gate scan while preserving structured [KoApiException] errors for offline replay. */
expect suspend fun recordGateScanOnServerResult(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
    direction: String = "entry",
    gateLabel: String = "Main Gate",
    checkpointType: String = "gate_entry",
    scannedAtIso: String? = null,
    clientScanId: String? = null,
): Result<StudentVerifyResult>

/** Generates a collision-free unique client ID (UUID) for offline mutations & gate scan idempotency. */
expect fun generateKoClientUuid(): String

/** Returns the current UTC ISO-8601 timestamp string for offline scan capture. */
expect fun currentIsoUtcTimestamp(): String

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

/** Lists role-gated AI Copilot agents enabled for the authenticated user (`GET /api/v1/ai/agents`). */
expect suspend fun fetchAiCopilotAgents(
    serverUrl: String,
    token: String,
): Result<List<KoAiAgentOption>>

/** Sends a prompt or approval decisions to a role-gated AI Copilot agent (`POST /api/v1/ai/chat`). */
expect suspend fun sendAiCopilotMessage(
    serverUrl: String,
    token: String,
    agentKey: String? = null,
    message: String? = null,
    conversationId: String? = null,
    decisions: Map<String, String>? = null,
): Result<AdminAiReply>

/** Fetches paginated admin approvals inbox (`GET /api/v1/admin/approvals`). */
expect suspend fun fetchAdminApprovalsPage(
    serverUrl: String,
    token: String,
    category: String = "all",
    page: Int = 1,
    perPage: Int = 30,
): Result<AdminPageResult<AdminApprovalItem>>

data class BatchApprovalDecisionResult(
    val message: String,
    val succeededIds: List<String>,
    val failedItems: List<Pair<String, String>> = emptyList(),
)

/** Batch approves or returns multiple approval items (`POST /api/v1/admin/approvals/batch-decide`). */
expect suspend fun batchDecideAdminApprovals(
    serverUrl: String,
    token: String,
    approvalIds: List<String>,
    decision: String,
    note: String? = null,
): Result<BatchApprovalDecisionResult>

/** Fetches grade release readiness per class via `GET /api/v1/admin/grade-releases`. */
expect suspend fun fetchAdminGradeReleases(
    serverUrl: String,
    token: String,
): Result<List<AdminGradeReleaseItem>>

/** Fetches paginated grade release readiness (`GET /api/v1/admin/grade-releases?q=&page=&per_page=`). */
expect suspend fun fetchAdminGradeReleasesPage(
    serverUrl: String,
    token: String,
    query: String = "",
    page: Int = 1,
    perPage: Int = 25,
): Result<AdminPageResult<AdminGradeReleaseItem>>

data class GlobalSearchHit(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val classId: Long? = null,
    val postId: Long? = null,
)

/** Searches across campus entities for Admin (`GET /api/v1/admin/search`). */
expect suspend fun searchAdminGlobal(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<GlobalSearchHit>>

/** Searches across classes, students, and posts for Faculty (`GET /api/v1/faculty/search`). */
expect suspend fun searchFacultyGlobal(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<GlobalSearchHit>>

data class AdminCampusOrganization(
    val id: String,
    val name: String,
    val code: String,
    val isCurrent: Boolean,
)

data class AdminCredentialRequestItem(
    val id: Long,
    val referenceNumber: String,
    val studentName: String,
    val studentId: String,
    val credentialLabel: String,
    val status: String,
    val requestedAt: String,
    val notes: String = "",
)

/** Lists multi-campus organizations (`GET /api/v1/admin/organizations`). */
expect suspend fun fetchAdminOrganizations(
    serverUrl: String,
    token: String,
): Result<List<AdminCampusOrganization>>

/** Switches active campus/organization context (`PUT /api/v1/admin/context`). */
expect suspend fun switchAdminOrganizationContext(
    serverUrl: String,
    token: String,
    schoolId: String,
): Result<String>

/** Lists registrar credential requests (`GET /api/v1/admin/credential-requests`). */
expect suspend fun fetchAdminCredentialRequests(
    serverUrl: String,
    token: String,
    status: String = "all",
): Result<List<AdminCredentialRequestItem>>

/** Updates a credential request status (`PATCH /api/v1/admin/credential-requests/{id}`). */
expect suspend fun updateAdminCredentialRequestStatus(
    serverUrl: String,
    token: String,
    requestId: Long,
    status: String,
    notes: String? = null,
): Result<String>

data class AdminDeskOptionItem(
    val id: String,
    val title: String,
    val description: String = "",
)

data class AdminDeskKpiItem(
    val label: String,
    val value: String,
    val trend: String = "",
)

data class AdminDeskQueueItem(
    val label: String,
    val count: Int,
    val description: String = "",
)

data class AdminDeskDetailSnapshot(
    val id: String,
    val title: String,
    val description: String,
    val periodLabel: String,
    val kpis: List<AdminDeskKpiItem>,
    val queues: List<AdminDeskQueueItem>,
)

data class AdminEnrollmentPipelineItem(
    val id: Long,
    val studentName: String,
    val studentNumber: String,
    val program: String,
    val status: String,
    val schoolYear: String,
    val semester: Int,
    val balanceLabel: String = "",
    val nextStageLabel: String = "",
    val nextTransitionKey: String? = null,
    val isCompleted: Boolean = false,
    val isCancelled: Boolean = false,
)

data class AdminWaitlistEntryItem(
    val id: Long,
    val studentName: String,
    val subjectCode: String,
    val section: String,
    val position: Int,
    val status: String,
)

data class AdminWaitlistSnapshot(
    val schoolYear: String = "",
    val semester: Int = 1,
    val entries: List<AdminWaitlistEntryItem> = emptyList(),
)

data class AdminLoadChangeItem(
    val id: Long,
    val enrollmentId: Long,
    val changeType: String,
    val status: String,
    val summary: String,
    val reason: String,
    val tuitionDeltaLabel: String = "",
)

data class AdminExportJobItem(
    val id: String,
    val label: String,
    val status: String,
    val progressPercent: Int = 0,
    val createdAt: String = "",
    val errorMessage: String? = null,
    val canRetry: Boolean = false,
    val canCancel: Boolean = false,
    val canDismiss: Boolean = false,
)

data class AdminDuplicateStudentRecord(
    val id: Long,
    val studentNumber: String,
    val fullName: String,
    val email: String,
    val program: String,
)

data class AdminDuplicateCluster(
    val key: String,
    val reason: String,
    val students: List<AdminDuplicateStudentRecord>,
)

/** Lists role-specific admin dashboard desks (`GET /api/v1/admin/desks`). */
expect suspend fun fetchAdminDesks(
    serverUrl: String,
    token: String,
): Result<Pair<String?, List<AdminDeskOptionItem>>>

/** Fetches live KPIs & queues for a specific desk (`GET /api/v1/admin/desks/{desk}`). */
expect suspend fun fetchAdminDeskDetail(
    serverUrl: String,
    token: String,
    deskId: String,
): Result<AdminDeskDetailSnapshot>

/** Lists enrollment pipeline records (`GET /api/v1/admin/enrollments`). */
expect suspend fun fetchAdminEnrollments(
    serverUrl: String,
    token: String,
    status: String = "",
): Result<List<AdminEnrollmentPipelineItem>>

/** Transitions an enrollment workflow step (`POST /api/v1/admin/enrollments/{id}/transition`). */
expect suspend fun transitionAdminEnrollment(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
    transitionKey: String? = null,
    note: String? = null,
): Result<String>

/** Lists active waitlists and term context (`GET /api/v1/admin/enrollments/waitlists`). */
expect suspend fun fetchAdminWaitlists(
    serverUrl: String,
    token: String,
): Result<AdminWaitlistSnapshot>

/** Promotes a waitlist entry (`POST /api/v1/admin/enrollments/waitlists/{id}/promote`). */
expect suspend fun promoteAdminWaitlist(
    serverUrl: String,
    token: String,
    waitlistId: Long,
): Result<String>

/** Runs automatic waitlist seat assignment (`POST /api/v1/admin/enrollments/waitlists/auto-assign`). */
expect suspend fun autoAssignAdminWaitlists(
    serverUrl: String,
    token: String,
    schoolYear: String,
    semester: Int,
    confirmEntireTerm: Boolean = true,
): Result<String>

/** Fetches Change-of-Load requests for an enrollment (`GET /api/v1/admin/enrollments/{id}/load-changes`). */
expect suspend fun fetchAdminLoadChanges(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
): Result<List<AdminLoadChangeItem>>

/** Approves or rejects a Change-of-Load request (`POST /api/v1/admin/enrollments/{enrollmentId}/load-changes/{loadChangeId}/approve|reject`). */
expect suspend fun decideAdminLoadChange(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
    loadChangeId: Long,
    approve: Boolean,
    note: String? = null,
): Result<String>

/** Fetches active background export jobs (`GET /api/v1/active-jobs`). */
expect suspend fun fetchAdminExportJobs(
    serverUrl: String,
    token: String,
): Result<List<AdminExportJobItem>>

/** Retries, cancels, or dismisses an export job (`POST /api/v1/active-jobs/{id}/retry|cancel` or `DELETE`). */
expect suspend fun mutateAdminExportJob(
    serverUrl: String,
    token: String,
    jobId: String,
    action: String, // retry | cancel | dismiss
): Result<String>

/** Detects potential duplicate student records (`GET /api/v1/admin/students/duplicates`). */
expect suspend fun fetchAdminDuplicateStudents(
    serverUrl: String,
    token: String,
): Result<List<AdminDuplicateCluster>>

/** Merges a duplicate student record into the canonical student (`POST /api/v1/admin/students/duplicates/merge`). */
expect suspend fun mergeAdminDuplicateStudents(
    serverUrl: String,
    token: String,
    primaryStudentId: Long,
    duplicateStudentId: Long,
): Result<String>

/** Fetches compact offline Admin delta sync snapshot (`GET /api/v1/admin/sync/delta?entities=students,classes,faculty,courses,holds,gate_logs`). */
expect suspend fun fetchAdminDeltaSnapshot(
    serverUrl: String,
    token: String,
    sinceIso: String? = null,
): Result<String>

/** Performs instant pure-Kotlin offline global search against a cached Admin delta snapshot JSON. */
fun searchLocalAdminDelta(deltaJson: String?, query: String): List<GlobalSearchHit> {
    val cleanQuery = query.trim().lowercase()
    if (cleanQuery.length < 2 || deltaJson.isNullOrBlank()) return emptyList()
    val root = parseKoJson(deltaJson) as? KoJson.Obj ?: return emptyList()
    val data = root.obj("data") ?: root
    val hits = mutableListOf<GlobalSearchHit>()

    fun scanBucket(key: String, category: String, titleKeys: List<String>, subKeys: List<String>) {
        val upserts = data.obj(key)?.arr("upserts").orEmpty()
        for (node in upserts) {
            val item = node as? KoJson.Obj ?: continue
            val title = titleKeys.firstNotNullOfOrNull { item.str(it)?.trim()?.takeIf { s -> s.isNotEmpty() } } ?: continue
            val sub = subKeys.mapNotNull { item.str(it)?.trim()?.takeIf { s -> s.isNotEmpty() } }.joinToString(" · ")
            if (title.lowercase().contains(cleanQuery) || sub.lowercase().contains(cleanQuery)) {
                hits += GlobalSearchHit(
                    id = item.str("id") ?: title,
                    title = title,
                    subtitle = if (sub.isNotEmpty()) "$sub (Offline cache)" else "Offline cache",
                    category = category,
                )
                if (hits.size >= 30) return
            }
        }
    }

    scanBucket("students", "Student", listOf("full_name", "name"), listOf("student_id", "program", "course", "email"))
    scanBucket("classes", "Class", listOf("subject_code", "subject_title", "title"), listOf("section", "faculty_name"))
    scanBucket("faculty", "Faculty", listOf("full_name", "name"), listOf("faculty_id_number", "faculty_id", "department"))
    scanBucket("holds", "Hold", listOf("title", "student_name"), listOf("office", "status", "student_id"))
    scanBucket("gate_logs", "Gate Log", listOf("student_name", "student_id"), listOf("gate_label", "direction", "status"))
    return hits
}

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

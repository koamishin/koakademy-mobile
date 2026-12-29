package com.example.myapplication.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.OfflinePendingMutation
import com.example.myapplication.portal.SubmissionRubricScore
import com.example.myapplication.portal.parsePendingMutations
import com.example.myapplication.portal.serializePendingMutations
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val SharedMutationFlushMutex = Mutex()
private val SharedMutationStorageLock = Any()

/**
 * Persisted offline-first write queue backing field operations (Gate Scans, Field Issue Reports,
 * Approval Decisions, Tuition Approvals/Returns, and Faculty Attendance).
 *
 * Writes that happen while campus Wi-Fi/LTE is unavailable or fail transiently are durably stored
 * in [AppPreferences.pendingMutationsJson] and automatically replayed FIFO when connectivity returns.
 */
@Stable
class OfflineMutationQueueController(
    private val preferences: AppPreferences,
) {
    var pending by mutableStateOf(parsePendingMutations(preferences.pendingMutationsJson))
        private set

    var isFlushing by mutableStateOf(false)
        private set

    var lastFlushSummary by mutableStateOf<String?>(null)
        private set

    var lastPermanentError by mutableStateOf<String?>(null)
        private set

    var requiresReauth by mutableStateOf(false)
        private set

    private fun readPersisted(): List<OfflinePendingMutation> =
        parsePendingMutations(preferences.pendingMutationsJson)

    private fun persist(next: List<OfflinePendingMutation>) {
        pending = next
        preferences.pendingMutationsJson = if (next.isEmpty()) null else serializePendingMutations(next)
    }

    /**
     * Enqueues a mutation durably. If [dedupeKey] matches an existing queued mutation's payload
     * `"_dedupe"` value, replaces that entry in place so repeated edits don't pile up duplicates.
     */
    fun enqueue(
        kind: OfflineMutationKind,
        summary: String,
        payload: Map<String, String>,
        dedupeKey: String? = null,
    ): OfflinePendingMutation {
        val fullPayload = if (dedupeKey != null) payload + ("_dedupe" to dedupeKey) else payload
        val uniqueSuffix = generateKoClientUuid().take(12)
        val item = OfflinePendingMutation(
            id = "MQ-${kind.name.take(3)}-$uniqueSuffix",
            kind = kind,
            summary = summary,
            createdAtLabel = "Pending sync",
            payload = fullPayload,
        )
        synchronized(SharedMutationStorageLock) {
            val latest = readPersisted()
            val filtered = if (dedupeKey != null) {
                latest.filterNot { it.kind == kind && it.payload["_dedupe"] == dedupeKey }
            } else {
                latest
            }
            persist(filtered + item)
        }
        return item
    }

    fun remove(id: String) {
        synchronized(SharedMutationStorageLock) {
            persist(readPersisted().filterNot { it.id == id })
        }
    }

    fun clearAll() {
        synchronized(SharedMutationStorageLock) {
            persist(emptyList())
        }
        lastFlushSummary = null
        lastPermanentError = null
        requiresReauth = false
    }

    fun dismissSummary() {
        lastFlushSummary = null
    }

    fun dismissPermanentError() {
        lastPermanentError = null
        requiresReauth = false
    }

    /**
     * Replays queued mutations in FIFO order against the live campus server.
     * Coordinates across foreground & background instances via [SharedMutationFlushMutex] and merges
     * any mutations enqueued while network replay is in flight so concurrent writes are never lost.
     * Returns the number of mutations that synced cleanly.
     */
    suspend fun flush(
        serverUrl: String,
        token: String,
        isNetworkAvailable: () -> Boolean,
        onAnySynced: () -> Unit = {},
    ): Int = SharedMutationFlushMutex.withLock {
        if (isFlushing) return@withLock 0
        val snapshot = synchronized(SharedMutationStorageLock) {
            val latest = readPersisted()
            pending = latest
            latest
        }
        if (snapshot.isEmpty()) return@withLock 0
        if (serverUrl.isBlank() || token.isBlank()) return@withLock 0
        if (!isNetworkAvailable()) return@withLock 0

        isFlushing = true
        var syncedCount = 0
        val permanentErrors = mutableListOf<String>()
        val remaining = mutableListOf<OfflinePendingMutation>()
        val snapshotIds = snapshot.mapTo(hashSetOf()) { it.id }
        var stopDueToNetwork = false
        var stopDueToAuth = false

        try {
            for (item in snapshot) {
                if (stopDueToNetwork || stopDueToAuth || !isNetworkAvailable()) {
                    remaining += item
                    continue
                }
                val result = replaySingle(serverUrl, token, item)
                if (result.isSuccess) {
                    syncedCount++
                    requiresReauth = false
                } else {
                    val throwable = result.exceptionOrNull()
                    val apiError = (throwable as? KoApiException)?.apiError
                    val errMsg = apiError?.detail?.takeIf { it.isNotBlank() }
                        ?: throwable?.message
                        ?: "Sync failed"

                    if (isAuthMutationError(apiError)) {
                        // Never drop queued work on 401; pause replay until the user signs in again.
                        requiresReauth = true
                        stopDueToAuth = true
                        remaining += item.copy(lastError = "Session expired — sign in again to sync")
                    } else if (isPermanentMutationError(apiError, errMsg)) {
                        // Drop non-retryable 403/404/409/422 errors so they do not loop indefinitely,
                        // and surface the exact conflict or server message to the user.
                        permanentErrors += "${item.summary}: $errMsg"
                    } else {
                        val isLikelyOffline = apiError?.category in setOf(
                            KoErrorCategory.NoInternet,
                            KoErrorCategory.Timeout,
                            KoErrorCategory.ConnectionRefused,
                            KoErrorCategory.DnsError,
                        ) || errMsg.contains("connect", ignoreCase = true) ||
                            errMsg.contains("timeout", ignoreCase = true) ||
                            errMsg.contains("network", ignoreCase = true) ||
                            errMsg.contains("host", ignoreCase = true)
                        remaining += item.copy(
                            attempts = item.attempts + 1,
                            lastError = errMsg,
                        )
                        if (isLikelyOffline) {
                            stopDueToNetwork = true
                        }
                    }
                }
            }
            val merged = synchronized(SharedMutationStorageLock) {
                val newlyEnqueued = readPersisted().filter { it.id !in snapshotIds }
                val combined = remaining + newlyEnqueued
                persist(combined)
                combined
            }
            if (permanentErrors.isNotEmpty()) {
                lastPermanentError = permanentErrors.joinToString("\n")
            } else if (stopDueToAuth) {
                lastPermanentError = "Your session expired. Sign in again to finish syncing ${merged.size} pending offline action(s)."
            }
            if (syncedCount > 0) {
                lastFlushSummary = "Synced $syncedCount offline action${if (syncedCount == 1) "" else "s"} to campus server."
                onAnySynced()
            }
        } finally {
            isFlushing = false
        }
        return@withLock syncedCount
    }

    private fun isAuthMutationError(apiError: KoApiError?): Boolean =
        apiError != null && (apiError.httpStatus == 401 || apiError.requiresReauth || apiError.category == KoErrorCategory.Unauthorized)

    private fun isPermanentMutationError(apiError: KoApiError?, message: String): Boolean {
        if (apiError != null) {
            if (apiError.httpStatus in setOf(403, 404, 409, 422)) return true
            if (apiError.category in setOf(KoErrorCategory.Forbidden, KoErrorCategory.NotFound, KoErrorCategory.Validation)) {
                return true
            }
            val snippet = apiError.rawSnippet.orEmpty()
            if (snippet.contains("GRADES_FINALIZED", ignoreCase = true) ||
                snippet.contains("GRADES_VERIFIED", ignoreCase = true) ||
                snippet.contains("LIS_MANAGED", ignoreCase = true) ||
                snippet.contains("SESSION_LOCKED", ignoreCase = true)
            ) {
                return true
            }
        }
        return message.contains("GRADES_FINALIZED", ignoreCase = true) ||
            message.contains("GRADES_VERIFIED", ignoreCase = true) ||
            message.contains("LIS_MANAGED", ignoreCase = true) ||
            message.contains("SESSION_LOCKED", ignoreCase = true)
    }

    private suspend fun replaySingle(
        serverUrl: String,
        token: String,
        item: OfflinePendingMutation,
    ): Result<Unit> = when (item.kind) {
        OfflineMutationKind.GateScan -> {
            val studentId = item.payload["student_id"].orEmpty()
            val email = item.payload["email"].orEmpty()
            val direction = item.payload["direction"].orEmpty().ifBlank { "entry" }
            val gateLabel = item.payload["gate_label"].orEmpty().ifBlank { "Main Gate" }
            val checkpointType = item.payload["checkpoint_type"].orEmpty().ifBlank { "gate_entry" }
            val scannedAtIso = item.payload["scanned_at"]?.takeIf { it.isNotBlank() }
            val clientScanId = item.payload["client_scan_id"]?.takeIf { it.isNotBlank() } ?: item.id
            val res = recordGateScanOnServerResult(
                serverUrl = serverUrl,
                token = token,
                studentId = studentId,
                email = email,
                direction = direction,
                gateLabel = gateLabel,
                checkpointType = checkpointType,
                scannedAtIso = scannedAtIso,
                clientScanId = clientScanId,
            )
            res.fold(
                onSuccess = { verified ->
                    if (verified.syncedToServer) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IllegalStateException("Campus server did not confirm gate scan."))
                    }
                },
                onFailure = { err -> Result.failure(err) },
            )
        }

        OfflineMutationKind.FieldIncident -> {
            submitAdminIncidentReport(
                serverUrl = serverUrl,
                token = token,
                location = item.payload["location"].orEmpty().ifBlank { "Campus" },
                notes = item.payload["notes"].orEmpty(),
                category = item.payload["category"].orEmpty().ifBlank { "Field Inspection" },
            ).map { }
        }

        OfflineMutationKind.ApprovalDecision -> {
            decideAdminApproval(
                serverUrl = serverUrl,
                token = token,
                approvalId = item.payload["approval_id"].orEmpty(),
                decision = item.payload["decision"].orEmpty().ifBlank { "approved" },
                note = item.payload["note"]?.takeIf { it.isNotBlank() },
                approvedAmount = item.payload["approved_amount"]?.toDoubleOrNull(),
                paymentMethod = item.payload["payment_method"]?.takeIf { it.isNotBlank() },
                referenceNumber = item.payload["reference_number"]?.takeIf { it.isNotBlank() },
            ).map { }
        }

        OfflineMutationKind.TuitionApprove -> {
            val requestId = item.payload["request_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing tuition request ID on queued approval.")
            approveAdminTuitionUpdateRequest(
                serverUrl = serverUrl,
                token = token,
                requestId = requestId,
                approvedAmount = item.payload["approved_amount"]?.toDoubleOrNull(),
                paymentMethod = item.payload["payment_method"]?.takeIf { it.isNotBlank() },
                referenceNumber = item.payload["reference_number"]?.takeIf { it.isNotBlank() },
                note = item.payload["note"]?.takeIf { it.isNotBlank() },
            ).map { }
        }

        OfflineMutationKind.TuitionReject -> {
            val requestId = item.payload["request_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing tuition request ID on queued rejection.")
            rejectAdminTuitionUpdateRequest(
                serverUrl = serverUrl,
                token = token,
                requestId = requestId,
                note = item.payload["note"].orEmpty().ifBlank { "Returned for additional verification." },
            ).map { }
        }

        OfflineMutationKind.FacultyAttendance -> {
            val classId = item.payload["class_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing class ID on queued attendance entry.")
            val sessionDate = item.payload["session_date"]?.takeIf { it.isNotBlank() }
                ?: currentIsoUtcTimestamp().take(10)
            val records = parseAttendanceRecordsPayloadJson(item.payload["records_json"])
            if (records.isEmpty()) {
                return Result.success(Unit)
            }
            val existingSessionId = item.payload["session_id"]?.toLongOrNull()
            val resolvedSessionId = if (existingSessionId != null && existingSessionId > 0L) {
                existingSessionId
            } else {
                when (
                    val sessRes = ensureFacultyAttendanceSession(
                        serverUrl = serverUrl,
                        bearerToken = token,
                        classId = classId,
                        sessionDate = sessionDate,
                        topic = item.payload["topic"]?.takeIf { it.isNotBlank() },
                    )
                ) {
                    is KoApiResult.Success -> sessRes.value
                    is KoApiResult.Failure -> return Result.failure(
                        sessRes.error?.let(::KoApiException) ?: IllegalStateException(sessRes.message),
                    )
                }
            }
            when (
                val saveRes = saveFacultyAttendanceRecords(
                    serverUrl = serverUrl,
                    bearerToken = token,
                    classId = classId,
                    sessionId = resolvedSessionId,
                    records = records,
                )
            ) {
                is KoApiResult.Success -> Result.success(Unit)
                is KoApiResult.Failure -> Result.failure(
                    saveRes.error?.let(::KoApiException) ?: IllegalStateException(saveRes.message),
                )
            }
        }

        OfflineMutationKind.FacultyGrade -> {
            val classId = item.payload["class_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing class ID on queued grade entry.")
            val enrollmentId = item.payload["enrollment_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing enrollment ID on queued grade entry.")
            val components = parseComponentsPayloadJson(item.payload["components_json"])
            val average = item.payload["average"]?.toDoubleOrNull()
            val gradeSymbol = item.payload["grade_symbol"]?.takeIf { it.isNotBlank() }
            val remarks = item.payload["remarks"]?.takeIf { it.isNotBlank() }
            when (
                val res = saveFacultyEnrollmentGrade(
                    serverUrl = serverUrl,
                    bearerToken = token,
                    classId = classId,
                    enrollmentId = enrollmentId,
                    components = components,
                    average = average,
                    gradeSymbol = gradeSymbol,
                    remarks = remarks,
                )
            ) {
                is KoApiResult.Success -> Result.success(Unit)
                is KoApiResult.Failure -> Result.failure(
                    res.error?.let(::KoApiException) ?: IllegalStateException(res.message),
                )
            }
        }

        OfflineMutationKind.FacultySubmissionGrade -> {
            val classId = item.payload["class_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing class ID on queued submission grade.")
            val postId = item.payload["post_id"]?.toLongOrNull()
                ?: return permanentValidationFailure("Missing post ID on queued submission grade.")
            val submissionId = item.payload["submission_id"]?.toLongOrNull()
            val studentId = item.payload["student_id"]?.toLongOrNull()
            val points = item.payload["points"]?.toDoubleOrNull()
            val feedback = item.payload["feedback"]?.takeIf { it.isNotBlank() }
            val isExcused = item.payload["is_excused"]?.equals("true", ignoreCase = true) == true
            val rubricScores = parseRubricScoresPayloadJson(item.payload["rubric_scores_json"])
            when (
                val res = gradeFacultySubmission(
                    serverUrl = serverUrl,
                    bearerToken = token,
                    classId = classId,
                    postId = postId,
                    submissionId = submissionId,
                    studentId = studentId,
                    points = points,
                    feedback = feedback,
                    isExcused = isExcused,
                    rubricScores = rubricScores,
                )
            ) {
                is KoApiResult.Success -> Result.success(Unit)
                is KoApiResult.Failure -> Result.failure(
                    res.error?.let(::KoApiException) ?: IllegalStateException(res.message),
                )
            }
        }
    }

    private fun permanentValidationFailure(detail: String): Result<Unit> = Result.failure(
        KoApiException(
            KoApiError(
                category = KoErrorCategory.Validation,
                httpStatus = 422,
                headline = "Queued action skipped",
                detail = detail,
                suggestion = "Re-open the record and submit the change again.",
            ),
        ),
    )

    private fun parseComponentsPayloadJson(raw: String?): Map<String, Double?> {
        val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyMap()
        val obj = parseKoJson(clean) as? KoJson.Obj ?: return emptyMap()
        val out = linkedMapOf<String, Double?>()
        obj.fields.forEach { (k, v) ->
            out[k] = when (v) {
                is KoJson.Num -> v.toDoubleOrNull()
                is KoJson.Str -> v.value.trim().toDoubleOrNull()
                else -> null
            }
        }
        return out
    }

    private fun parseRubricScoresPayloadJson(raw: String?): List<SubmissionRubricScore> {
        val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyList()
        val arr = parseKoJson(clean) as? KoJson.Arr ?: return emptyList()
        return arr.items.filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricScoreObject)
    }

    private fun parseAttendanceRecordsPayloadJson(raw: String?): List<FacultyAttendanceRecordPayload> {
        val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyList()
        val arr = parseKoJson(clean) as? KoJson.Arr ?: return emptyList()
        return arr.items.filterIsInstance<KoJson.Obj>().mapNotNull { obj ->
            val enrollmentId = obj.koLong("enrollment_id") ?: return@mapNotNull null
            val status = obj.koCleanStr("status")?.lowercase()?.takeIf {
                it in setOf("present", "late", "absent", "excused")
            } ?: return@mapNotNull null
            FacultyAttendanceRecordPayload(
                enrollmentId = enrollmentId,
                status = status,
                remarks = obj.koCleanStr("remarks"),
            )
        }
    }
}

/** Provides the durable offline write queue to any portal screen or tool page. */
val LocalOfflineMutationQueue = compositionLocalOf<OfflineMutationQueueController?> { null }

/**
 * Triggers a silent background re-fetch of the active portal snapshot (`/api/v1/admin/portal`, etc.)
 * after any mutation so Pulse KPIs and tab badges stay synced without manual pull-to-refresh.
 */
val LocalSilentPortalRefresh = compositionLocalOf<() -> Unit> { {} }

/** Current [AppPreferences] instance for offline drafts, pinned attachments, and cached delta search. */
val LocalAppPreferences = compositionLocalOf<AppPreferences?> { null }

/** Opens the role-gated AI Copilot sheet (Faculty Teaching Copilot or Student Academic Advisor). */
val LocalOpenRoleAiCopilot = compositionLocalOf<(() -> Unit)?> { null }

/** Opens the Student self-service Add/Drop/Swap & Waitlist Tracker sheet. */
val LocalOpenStudentLoadChanges = compositionLocalOf<(() -> Unit)?> { null }

/** Opens the Student Parent/Guardian Read-Only Companion sheet. */
val LocalOpenGuardianCompanion = compositionLocalOf<(() -> Unit)?> { null }

/** Triggers Android device calendar sync for Faculty teaching schedules. */
val LocalSyncFacultyCalendar = compositionLocalOf<(() -> Unit)?> { null }

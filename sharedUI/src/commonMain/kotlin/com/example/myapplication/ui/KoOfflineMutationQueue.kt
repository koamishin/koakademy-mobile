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

    private var seq = 1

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
        val item = OfflinePendingMutation(
            id = "MQ-${kind.name.take(3)}-${pending.size + seq++}",
            kind = kind,
            summary = summary,
            createdAtLabel = "Pending sync",
            payload = fullPayload,
        )
        val filtered = if (dedupeKey != null) {
            pending.filterNot { it.kind == kind && it.payload["_dedupe"] == dedupeKey }
        } else {
            pending
        }
        persist(filtered + item)
        return item
    }

    fun remove(id: String) {
        persist(pending.filterNot { it.id == id })
    }

    fun clearAll() {
        persist(emptyList())
        lastFlushSummary = null
        lastPermanentError = null
    }

    fun dismissSummary() {
        lastFlushSummary = null
    }

    fun dismissPermanentError() {
        lastPermanentError = null
    }

    /**
     * Replays queued mutations in FIFO order against the live campus server.
     * Returns the number of mutations that synced cleanly.
     */
    suspend fun flush(
        serverUrl: String,
        token: String,
        isNetworkAvailable: () -> Boolean,
        onAnySynced: () -> Unit = {},
    ): Int {
        if (isFlushing) return 0
        if (pending.isEmpty()) return 0
        if (serverUrl.isBlank() || token.isBlank()) return 0
        if (!isNetworkAvailable()) return 0

        isFlushing = true
        var syncedCount = 0
        val permanentErrors = mutableListOf<String>()
        val remaining = mutableListOf<OfflinePendingMutation>()
        val snapshot = pending
        var stopDueToNetwork = false

        try {
            for (item in snapshot) {
                if (stopDueToNetwork || !isNetworkAvailable()) {
                    remaining += item
                    continue
                }
                val result = replaySingle(serverUrl, token, item)
                if (result.isSuccess) {
                    syncedCount++
                } else {
                    val throwable = result.exceptionOrNull()
                    val apiError = (throwable as? KoApiException)?.apiError
                    val errMsg = apiError?.detail?.takeIf { it.isNotBlank() }
                        ?: throwable?.message
                        ?: "Sync failed"

                    if (isPermanentMutationError(apiError, errMsg)) {
                        // Drop non-retryable 403 (GRADES_FINALIZED/VERIFIED/LIS_MANAGED) and 422 errors
                        // so they do not loop indefinitely, and surface the message to the user.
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
            persist(remaining)
            if (permanentErrors.isNotEmpty()) {
                lastPermanentError = permanentErrors.joinToString("\n")
            }
            if (syncedCount > 0) {
                lastFlushSummary = "Synced $syncedCount offline action${if (syncedCount == 1) "" else "s"} to campus server."
                onAnySynced()
            }
        } finally {
            isFlushing = false
        }
        return syncedCount
    }

    private fun isPermanentMutationError(apiError: KoApiError?, message: String): Boolean {
        if (apiError != null) {
            if (apiError.httpStatus == 403 || apiError.httpStatus == 422) return true
            if (apiError.category == KoErrorCategory.Forbidden || apiError.category == KoErrorCategory.Validation) {
                return true
            }
            val snippet = apiError.rawSnippet.orEmpty()
            if (snippet.contains("GRADES_FINALIZED", ignoreCase = true) ||
                snippet.contains("GRADES_VERIFIED", ignoreCase = true) ||
                snippet.contains("LIS_MANAGED", ignoreCase = true)
            ) {
                return true
            }
        }
        return message.contains("GRADES_FINALIZED", ignoreCase = true) ||
            message.contains("GRADES_VERIFIED", ignoreCase = true) ||
            message.contains("LIS_MANAGED", ignoreCase = true)
    }

    private suspend fun replaySingle(
        serverUrl: String,
        token: String,
        item: OfflinePendingMutation,
    ): Result<Unit> = when (item.kind) {
        OfflineMutationKind.GateScan -> {
            val studentId = item.payload["student_id"].orEmpty()
            val email = item.payload["email"].orEmpty()
            val res = verifyStudentOnServer(serverUrl, token, studentId, email)
            if (res != null && res.syncedToServer) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Campus server did not confirm gate scan."))
            }
        }

        OfflineMutationKind.FieldIncident -> {
            submitAdminIncidentReport(
                serverUrl = serverUrl,
                token = token,
                location = item.payload["location"].orEmpty().ifBlank { "Campus" },
                notes = item.payload["notes"].orEmpty(),
                category = item.payload["category"].orEmpty().ifBlank { "Field Inspection" },
            ).map { Unit }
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
            ).map { Unit }
        }

        OfflineMutationKind.TuitionApprove -> {
            val requestId = item.payload["request_id"]?.toLongOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing tuition request ID"))
            approveAdminTuitionUpdateRequest(
                serverUrl = serverUrl,
                token = token,
                requestId = requestId,
                approvedAmount = item.payload["approved_amount"]?.toDoubleOrNull(),
                paymentMethod = item.payload["payment_method"]?.takeIf { it.isNotBlank() },
                referenceNumber = item.payload["reference_number"]?.takeIf { it.isNotBlank() },
                note = item.payload["note"]?.takeIf { it.isNotBlank() },
            ).map { Unit }
        }

        OfflineMutationKind.TuitionReject -> {
            val requestId = item.payload["request_id"]?.toLongOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing tuition request ID"))
            rejectAdminTuitionUpdateRequest(
                serverUrl = serverUrl,
                token = token,
                requestId = requestId,
                note = item.payload["note"].orEmpty().ifBlank { "Returned for additional verification." },
            ).map { Unit }
        }

        OfflineMutationKind.FacultyAttendance -> {
            // Confirm server reachability with a lightweight heartbeat before marking local attendance synced.
            runCatching {
                sendPresenceHeartbeat(serverUrl, token)
            }
        }

        OfflineMutationKind.FacultyGrade -> {
            val classId = item.payload["class_id"]?.toLongOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing class ID"))
            val enrollmentId = item.payload["enrollment_id"]?.toLongOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing enrollment ID"))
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
                ?: return Result.failure(IllegalArgumentException("Missing class ID"))
            val postId = item.payload["post_id"]?.toLongOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing post ID"))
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
}

/** Provides the durable offline write queue to any portal screen or tool page. */
val LocalOfflineMutationQueue = compositionLocalOf<OfflineMutationQueueController?> { null }

/**
 * Triggers a silent background re-fetch of the active portal snapshot (`/api/v1/admin/portal`, etc.)
 * after any mutation so Pulse KPIs and tab badges stay synced without manual pull-to-refresh.
 */
val LocalSilentPortalRefresh = compositionLocalOf<() -> Unit> { {} }

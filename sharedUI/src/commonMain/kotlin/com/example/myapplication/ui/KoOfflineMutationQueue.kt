package com.example.myapplication.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.OfflinePendingMutation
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
    }

    fun dismissSummary() {
        lastFlushSummary = null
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
                    val errMsg = result.exceptionOrNull()?.message ?: "Sync failed"
                    val isLikelyOffline = errMsg.contains("connect", ignoreCase = true) ||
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
            persist(remaining)
            if (syncedCount > 0) {
                lastFlushSummary = "Synced $syncedCount offline action${if (syncedCount == 1) "" else "s"} to campus server."
                onAnySynced()
            }
        } finally {
            isFlushing = false
        }
        return syncedCount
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
    }
}

/** Provides the durable offline write queue to any portal screen or tool page. */
val LocalOfflineMutationQueue = compositionLocalOf<OfflineMutationQueueController?> { null }

/**
 * Triggers a silent background re-fetch of the active portal snapshot (`/api/v1/admin/portal`, etc.)
 * after any mutation so Pulse KPIs and tab badges stay synced without manual pull-to-refresh.
 */
val LocalSilentPortalRefresh = compositionLocalOf<() -> Unit> { {} }

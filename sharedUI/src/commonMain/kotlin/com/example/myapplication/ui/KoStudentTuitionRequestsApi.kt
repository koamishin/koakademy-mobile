package com.example.myapplication.ui

import com.example.myapplication.portal.BillingTerm
import kotlin.math.roundToLong

enum class TuitionUpdateConcernType(
    val wireValue: String,
    val shortLabel: String,
    val title: String,
    val description: String,
    val hint: String,
) {
    MissingPayment(
        wireValue = "missing_payment",
        shortLabel = "Payment",
        title = "Payment not reflected",
        description = "Paid an installment or downpayment not yet posted.",
        hint = "Include payment date, amount, channel (Cashier, Bank, GCash), and OR / reference number.",
    ),
    Discount(
        wireValue = "discount",
        shortLabel = "Discount",
        title = "Discount or scholarship",
        description = "A grant, voucher, or discount is missing or incorrect.",
        hint = "Specify the scholarship or discount name and the percentage or peso amount expected.",
    ),
    SubjectChange(
        wireValue = "subject_change",
        shortLabel = "Subjects",
        title = "Subject load change",
        description = "Added or dropped units aren't reflected in tuition.",
        hint = "List added/dropped subject codes and unit counts that differ from your assessment.",
    ),
    Other(
        wireValue = "other",
        shortLabel = "Other",
        title = "Other assessment issue",
        description = "Another discrepancy on your fees or ledger.",
        hint = "Describe what appears incorrect on your tuition ledger and what you expected to see.",
    ),
    ;

    val requiresReceipts: Boolean get() = this == MissingPayment

    companion object {
        fun fromWire(raw: String?): TuitionUpdateConcernType = entries.firstOrNull {
            it.wireValue.equals(raw?.trim(), ignoreCase = true)
        } ?: Other
    }
}

enum class TuitionUpdateRequestStatus(
    val wireValue: String,
    val label: String,
    val stepIndex: Int,
) {
    Pending("pending", "Awaiting review", 0),
    InReview("in_review", "In review", 1),
    Resolved("resolved", "Resolved", 2),
    Rejected("rejected", "Not approved", 2),
    ;

    val isOpen: Boolean get() = this == Pending || this == InReview

    companion object {
        fun fromWire(raw: String?): TuitionUpdateRequestStatus = when (raw?.trim()?.lowercase()) {
            "in_review" -> InReview
            "resolved" -> Resolved
            "rejected" -> Rejected
            else -> Pending
        }
    }
}

data class TuitionUpdatePeriodOption(
    val schoolYear: String,
    val semester: Int,
    val label: String,
    val overallTuition: Double? = null,
    val paid: Double? = null,
    val balance: Double? = null,
    val discount: Double? = null,
    val status: String? = null,
) {
    val key: String get() = "$schoolYear|$semester"
}

data class TuitionUpdateReceiptRecord(
    val id: Long,
    val receiptNumber: String,
    val amount: Double? = null,
    val fileName: String? = null,
    val mimeType: String? = null,
    val fileSize: Long? = null,
    val hasImage: Boolean = false,
    val imageUrl: String? = null,
    val localPreviewBytes: ByteArray? = null,
) {
    val isImage: Boolean
        get() = mimeType?.startsWith("image/", ignoreCase = true) == true ||
            fileName?.let { n ->
                n.endsWith(".jpg", true) || n.endsWith(".jpeg", true) || n.endsWith(".png", true) || n.endsWith(".webp", true)
            } == true ||
            (hasImage && !isPdf)

    val isPdf: Boolean
        get() = mimeType.equals("application/pdf", ignoreCase = true) ||
            fileName?.endsWith(".pdf", ignoreCase = true) == true

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TuitionUpdateReceiptRecord) return false
        return id == other.id &&
            receiptNumber == other.receiptNumber &&
            amount == other.amount &&
            fileName == other.fileName &&
            mimeType == other.mimeType &&
            fileSize == other.fileSize &&
            hasImage == other.hasImage &&
            imageUrl == other.imageUrl &&
            ((localPreviewBytes == null && other.localPreviewBytes == null) ||
                (localPreviewBytes != null && other.localPreviewBytes != null && localPreviewBytes.contentEquals(other.localPreviewBytes)))
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + receiptNumber.hashCode()
        result = 31 * result + (imageUrl?.hashCode() ?: 0)
        result = 31 * result + (localPreviewBytes?.contentHashCode() ?: 0)
        return result
    }
}

data class TuitionUpdateEventRecord(
    val id: Long,
    val event: String,
    val fromStatus: String? = null,
    val toStatus: String? = null,
    val note: String? = null,
    val actorName: String? = null,
    val createdAtLabel: String = "",
) {
    val displayTitle: String
        get() = when (event.lowercase()) {
            "submitted" -> "Submitted to Finance"
            "claimed" -> "Claimed for review"
            "transaction_adjusted" -> "Payment transaction adjusted"
            "resolved_with_payment", "resolved_with_recorded_payment", "resolved_with_adjusted_transaction" ->
                "Payment verified & resolved"
            "resolved_with_adjustment" -> "Tuition adjustment applied"
            "resolved" -> "Marked resolved"
            "rejected" -> "Request not approved"
            else -> event.replace('_', ' ').replaceFirstChar { it.uppercaseChar() }
        }
}

data class StudentTuitionUpdateRequestItem(
    val id: Long,
    val schoolYear: String,
    val semester: Int,
    val periodLabel: String,
    val concernType: TuitionUpdateConcernType,
    val amount: Double? = null,
    val receiptNumber: String? = null,
    val details: String,
    val status: TuitionUpdateRequestStatus,
    val canWithdraw: Boolean = status == TuitionUpdateRequestStatus.Pending,
    val resolutionNote: String? = null,
    val reviewerName: String? = null,
    val submittedAtLabel: String = "Just now",
    val resolvedAtLabel: String? = null,
    val receipts: List<TuitionUpdateReceiptRecord> = emptyList(),
    val events: List<TuitionUpdateEventRecord> = emptyList(),
)

data class StudentTuitionUpdateRequestSummary(
    val total: Int = 0,
    val open: Int = 0,
    val pending: Int = 0,
    val inReview: Int = 0,
    val resolved: Int = 0,
    val rejected: Int = 0,
)

data class StudentTuitionUpdateRequestsBoard(
    val currency: String = "₱",
    val summary: StudentTuitionUpdateRequestSummary = StudentTuitionUpdateRequestSummary(),
    val periods: List<TuitionUpdatePeriodOption> = emptyList(),
    val requests: List<StudentTuitionUpdateRequestItem> = emptyList(),
) {
    fun findActiveDuplicate(
        schoolYear: String,
        semester: Int,
        concernType: TuitionUpdateConcernType,
    ): StudentTuitionUpdateRequestItem? = requests.firstOrNull {
        it.schoolYear == schoolYear &&
            it.semester == semester &&
            it.concernType == concernType &&
            it.status.isOpen
    }

    fun withLocalCreated(item: StudentTuitionUpdateRequestItem): StudentTuitionUpdateRequestsBoard {
        val next = listOf(item) + requests
        return copy(requests = next, summary = recomputeTuitionRequestSummary(next))
    }

    fun withLocalWithdrawn(requestId: Long): StudentTuitionUpdateRequestsBoard {
        val next = requests.filterNot { it.id == requestId && it.canWithdraw }
        return copy(requests = next, summary = recomputeTuitionRequestSummary(next))
    }
}

data class ReceiptDraftInput(
    val receiptNumber: String = "",
    val amountText: String = "",
    val attachment: PickedMediaFile? = null,
)

data class TuitionUpdateSubmissionPayload(
    val schoolYear: String,
    val semester: Int,
    val concernType: TuitionUpdateConcernType,
    val amount: Double?,
    val receiptNumber: String?,
    val details: String,
    val receipts: List<ReceiptDraftInput> = emptyList(),
)

data class TuitionUpdateMutationResult(
    val message: String,
    val board: StudentTuitionUpdateRequestsBoard,
    val createdId: Long? = null,
)

fun recomputeTuitionRequestSummary(items: List<StudentTuitionUpdateRequestItem>): StudentTuitionUpdateRequestSummary {
    var pending = 0
    var inReview = 0
    var resolved = 0
    var rejected = 0
    for (item in items) {
        when (item.status) {
            TuitionUpdateRequestStatus.Pending -> pending++
            TuitionUpdateRequestStatus.InReview -> inReview++
            TuitionUpdateRequestStatus.Resolved -> resolved++
            TuitionUpdateRequestStatus.Rejected -> rejected++
        }
    }
    return StudentTuitionUpdateRequestSummary(
        total = items.size,
        open = pending + inReview,
        pending = pending,
        inReview = inReview,
        resolved = resolved,
        rejected = rejected,
    )
}

fun formatTuitionPeriodLabel(schoolYear: String, semester: Int): String {
    val semText = when (semester) {
        1 -> "1st Semester"
        2 -> "2nd Semester"
        3 -> "Summer Term"
        else -> "Semester $semester"
    }
    return if (schoolYear.isBlank()) semText else "$schoolYear · $semText"
}

/** Realistic demo board hydrated directly from the student's billing terms so Demo Mode works end-to-end. */
fun sampleStudentTuitionUpdateRequestsBoard(terms: List<BillingTerm>): StudentTuitionUpdateRequestsBoard {
    val periods = terms.map { t ->
        TuitionUpdatePeriodOption(
            schoolYear = t.schoolYear,
            semester = t.semester,
            label = formatTuitionPeriodLabel(t.schoolYear, t.semester),
            overallTuition = t.tuitionTotal,
            paid = t.tuitionPaid,
            balance = t.tuitionBalanceAmount,
            status = t.status,
        )
    }
    val current = periods.firstOrNull() ?: TuitionUpdatePeriodOption("2026-2027", 1, "2026-2027 · 1st Semester")
    val previous = periods.getOrNull(1) ?: TuitionUpdatePeriodOption("2025-2026", 2, "2025-2026 · 2nd Semester")

    val sampleRequests = listOf(
        StudentTuitionUpdateRequestItem(
            id = 204L,
            schoolYear = current.schoolYear,
            semester = current.semester,
            periodLabel = current.label,
            concernType = TuitionUpdateConcernType.MissingPayment,
            amount = 4500.0,
            receiptNumber = "GCASH-2026-88341",
            details = "Paid ₱4,500.00 via GCash Bills Payment on Oct 19 for Prelim installment; confirmation SMS received but still unposted on my ledger.",
            status = TuitionUpdateRequestStatus.InReview,
            canWithdraw = false,
            reviewerName = "Ms. Lorna Perez",
            submittedAtLabel = "Oct 20, 2026 · 10:14 AM",
            receipts = listOf(
                TuitionUpdateReceiptRecord(
                    id = 901L,
                    receiptNumber = "GCASH-2026-88341",
                    amount = 4500.0,
                    fileName = "gcash_receipt_88341.jpg",
                    mimeType = "image/jpeg",
                    hasImage = false,
                ),
            ),
            events = listOf(
                TuitionUpdateEventRecord(
                    id = 1L,
                    event = "submitted",
                    toStatus = "pending",
                    createdAtLabel = "Oct 20, 2026 · 10:14 AM",
                ),
                TuitionUpdateEventRecord(
                    id = 2L,
                    event = "claimed",
                    fromStatus = "pending",
                    toStatus = "in_review",
                    actorName = "Ms. Lorna Perez",
                    createdAtLabel = "Oct 20, 2026 · 1:40 PM",
                ),
            ),
        ),
        StudentTuitionUpdateRequestItem(
            id = 187L,
            schoolYear = previous.schoolYear,
            semester = previous.semester,
            periodLabel = previous.label,
            concernType = TuitionUpdateConcernType.Discount,
            amount = 3250.0,
            details = "Dean's Lister 15% academic grant was approved by OSA; requesting ledger discount posting before finals clearance.",
            status = TuitionUpdateRequestStatus.Resolved,
            canWithdraw = false,
            resolutionNote = "Verified Dean's Lister certificate #DL-2026-114. Applied ₱3,250.00 academic scholarship credit to your assessment.",
            reviewerName = "Ms. Lorna Perez",
            submittedAtLabel = "Mar 11, 2026 · 9:05 AM",
            resolvedAtLabel = "Mar 12, 2026 · 2:22 PM",
            events = listOf(
                TuitionUpdateEventRecord(10L, "submitted", toStatus = "pending", createdAtLabel = "Mar 11, 2026 · 9:05 AM"),
                TuitionUpdateEventRecord(11L, "claimed", fromStatus = "pending", toStatus = "in_review", actorName = "Ms. Lorna Perez", createdAtLabel = "Mar 11, 2026 · 3:10 PM"),
                TuitionUpdateEventRecord(
                    id = 12L,
                    event = "resolved_with_adjustment",
                    fromStatus = "in_review",
                    toStatus = "resolved",
                    actorName = "Ms. Lorna Perez",
                    note = "Applied ₱3,250.00 academic scholarship credit.",
                    createdAtLabel = "Mar 12, 2026 · 2:22 PM",
                ),
            ),
        ),
    )

    return StudentTuitionUpdateRequestsBoard(
        currency = "₱",
        summary = recomputeTuitionRequestSummary(sampleRequests),
        periods = periods,
        requests = sampleRequests,
    )
}

/** `GET /api/v1/student/tuition-update-requests` */
expect suspend fun fetchStudentTuitionUpdateRequests(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentTuitionUpdateRequestsBoard>

/** `POST /api/v1/student/tuition-update-requests` (multipart form-data supporting multiple receipts & photos/PDFs) */
expect suspend fun submitStudentTuitionUpdateRequest(
    serverUrl: String,
    bearerToken: String,
    payload: TuitionUpdateSubmissionPayload,
): KoApiResult<TuitionUpdateMutationResult>

/** `DELETE /api/v1/student/tuition-update-requests/{id}` (withdraw pending request before Finance claims it) */
expect suspend fun withdrawStudentTuitionUpdateRequest(
    serverUrl: String,
    bearerToken: String,
    requestId: Long,
): KoApiResult<TuitionUpdateMutationResult>

/** `GET /api/v1/student/tuition-update-requests/receipts/{receiptId}` (authenticated private receipt download) */
expect suspend fun downloadTuitionRequestReceiptFile(
    serverUrl: String,
    bearerToken: String,
    receiptId: Long,
    fallbackFileName: String? = null,
    fallbackMimeType: String? = null,
): KoApiResult<DownloadedStudentDocument>

internal fun formatTuitionAmount(amount: Double, currency: String = "₱"): String {
    val cents = (amount * 100.0).roundToLong()
    val negative = cents < 0L
    val abs = if (negative) -cents else cents
    val whole = abs / 100L
    val rem = abs % 100L
    val wholeStr = whole.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    val sign = if (negative) "-" else ""
    return "$sign$currency$wholeStr.${rem.toString().padStart(2, '0')}"
}

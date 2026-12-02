package com.example.myapplication.ui

import com.example.myapplication.portal.PortalAccount

enum class StudentDocumentStatus(val wireValue: String, val displayLabel: String) {
    Missing("missing", "Missing"),
    PendingReview("pending_review", "In review"),
    Verified("verified", "Verified"),
    Rejected("rejected", "Needs re-upload"),
    Waived("waived", "Waived"),
    PhysicalOnFile("physical_on_file", "On file"),
    ;

    val isCompliant: Boolean
        get() = this == Verified || this == Waived || this == PhysicalOnFile

    val needsAction: Boolean
        get() = this == Missing || this == Rejected

    companion object {
        fun fromWire(raw: String?): StudentDocumentStatus = when (raw?.trim()?.lowercase()) {
            "pending_review" -> PendingReview
            "verified" -> Verified
            "rejected" -> Rejected
            "waived" -> Waived
            "physical_on_file" -> PhysicalOnFile
            else -> Missing
        }
    }
}

data class StudentDocumentSlot(
    val key: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val accepted: String,
    val required: Boolean,
    val imageOnly: Boolean,
    val status: StudentDocumentStatus,
    val isCompliant: Boolean,
    val hasFile: Boolean,
    val canDelete: Boolean,
    val fileRevision: String? = null,
    val fileName: String? = null,
    val mimeType: String? = null,
    val fileSize: Long? = null,
    val uploadedAtLabel: String? = null,
    val verifiedAtLabel: String? = null,
    val verifierName: String? = null,
    val rejectionReason: String? = null,
    val waiverReason: String? = null,
    val notes: String? = null,
    val expiresAt: String? = null,
    val downloadUrl: String? = null,
    val previewUrl: String? = null,
    val localPreviewBytes: ByteArray? = null,
) {
    val isImageFile: Boolean
        get() = imageOnly ||
            mimeType?.startsWith("image/", ignoreCase = true) == true ||
            fileName?.let { name ->
                name.endsWith(".jpg", true) ||
                    name.endsWith(".jpeg", true) ||
                    name.endsWith(".png", true) ||
                    name.endsWith(".webp", true)
            } == true

    val isPdfFile: Boolean
        get() = mimeType.equals("application/pdf", ignoreCase = true) ||
            fileName?.endsWith(".pdf", ignoreCase = true) == true

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StudentDocumentSlot) return false
        return key == other.key &&
            label == other.label &&
            shortLabel == other.shortLabel &&
            description == other.description &&
            accepted == other.accepted &&
            required == other.required &&
            imageOnly == other.imageOnly &&
            status == other.status &&
            isCompliant == other.isCompliant &&
            hasFile == other.hasFile &&
            canDelete == other.canDelete &&
            fileRevision == other.fileRevision &&
            fileName == other.fileName &&
            mimeType == other.mimeType &&
            fileSize == other.fileSize &&
            uploadedAtLabel == other.uploadedAtLabel &&
            verifiedAtLabel == other.verifiedAtLabel &&
            verifierName == other.verifierName &&
            rejectionReason == other.rejectionReason &&
            waiverReason == other.waiverReason &&
            notes == other.notes &&
            expiresAt == other.expiresAt &&
            downloadUrl == other.downloadUrl &&
            previewUrl == other.previewUrl &&
            ((localPreviewBytes == null && other.localPreviewBytes == null) ||
                (localPreviewBytes != null && other.localPreviewBytes != null && localPreviewBytes.contentEquals(other.localPreviewBytes)))
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + (fileRevision?.hashCode() ?: 0)
        result = 31 * result + (fileName?.hashCode() ?: 0)
        result = 31 * result + (localPreviewBytes?.contentHashCode() ?: 0)
        return result
    }
}

data class StudentDocumentSummary(
    val totalSlots: Int = 0,
    val totalRequired: Int = 0,
    val uploadedCount: Int = 0,
    val compliantCount: Int = 0,
    val verifiedCount: Int = 0,
    val physicalCount: Int = 0,
    val waivedCount: Int = 0,
    val pendingReviewCount: Int = 0,
    val rejectedCount: Int = 0,
    val missingCount: Int = 0,
    val compliancePercent: Int = 100,
    val isComplete: Boolean = false,
) {
    val actionNeededCount: Int get() = missingCount + rejectedCount
}

data class StudentDocumentVault(
    val studentId: String = "",
    val studentName: String = "",
    val courseLabel: String? = null,
    val summary: StudentDocumentSummary = StudentDocumentSummary(),
    val documents: List<StudentDocumentSlot> = emptyList(),
) {
    fun withLocalUpload(slotKey: String, file: PickedMediaFile): StudentDocumentVault {
        val updatedDocs = documents.map { slot ->
            if (slot.key != slotKey) {
                slot
            } else {
                val nextStatus = if (slot.status == StudentDocumentStatus.PhysicalOnFile) {
                    StudentDocumentStatus.PhysicalOnFile
                } else {
                    StudentDocumentStatus.PendingReview
                }
                slot.copy(
                    status = nextStatus,
                    isCompliant = nextStatus.isCompliant,
                    hasFile = true,
                    canDelete = !nextStatus.isCompliant,
                    fileRevision = "local-${file.bytes.size}-${file.fileName.hashCode()}",
                    fileName = file.fileName,
                    mimeType = file.mimeType,
                    fileSize = file.sizeBytes,
                    uploadedAtLabel = "Just now",
                    rejectionReason = null,
                    localPreviewBytes = file.bytes,
                )
            }
        }
        return copy(documents = updatedDocs, summary = recomputeDocumentSummary(updatedDocs))
    }

    fun withLocalRemoval(slotKey: String): StudentDocumentVault {
        val updatedDocs = documents.map { slot ->
            if (slot.key != slotKey || !slot.canDelete) {
                slot
            } else {
                slot.copy(
                    status = StudentDocumentStatus.Missing,
                    isCompliant = false,
                    hasFile = false,
                    canDelete = false,
                    fileRevision = null,
                    fileName = null,
                    mimeType = null,
                    fileSize = null,
                    uploadedAtLabel = null,
                    rejectionReason = null,
                    downloadUrl = null,
                    previewUrl = null,
                    localPreviewBytes = null,
                )
            }
        }
        return copy(documents = updatedDocs, summary = recomputeDocumentSummary(updatedDocs))
    }
}

data class DownloadedStudentDocument(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DownloadedStudentDocument) return false
        return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

data class StudentDocumentMutationResponse(
    val message: String,
    val vault: StudentDocumentVault,
)

fun recomputeDocumentSummary(slots: List<StudentDocumentSlot>): StudentDocumentSummary {
    var totalRequired = 0
    var compliantCount = 0
    var verifiedCount = 0
    var physicalCount = 0
    var waivedCount = 0
    var pendingReviewCount = 0
    var rejectedCount = 0
    var missingCount = 0
    var uploadedCount = 0

    for (slot in slots) {
        if (slot.hasFile) uploadedCount++
        if (slot.required) {
            totalRequired++
            when {
                slot.isCompliant -> compliantCount++
                slot.status == StudentDocumentStatus.PendingReview -> pendingReviewCount++
                slot.status == StudentDocumentStatus.Rejected -> rejectedCount++
                else -> missingCount++
            }
        } else if (slot.status == StudentDocumentStatus.PendingReview) {
            pendingReviewCount++
        } else if (slot.status == StudentDocumentStatus.Rejected) {
            rejectedCount++
        }

        when (slot.status) {
            StudentDocumentStatus.Verified -> verifiedCount++
            StudentDocumentStatus.PhysicalOnFile -> physicalCount++
            StudentDocumentStatus.Waived -> waivedCount++
            else -> Unit
        }
    }

    val compliancePercent = if (totalRequired > 0) {
        ((compliantCount * 100.0) / totalRequired).toInt().coerceIn(0, 100)
    } else {
        100
    }

    return StudentDocumentSummary(
        totalSlots = slots.size,
        totalRequired = totalRequired,
        uploadedCount = uploadedCount,
        compliantCount = compliantCount,
        verifiedCount = verifiedCount,
        physicalCount = physicalCount,
        waivedCount = waivedCount,
        pendingReviewCount = pendingReviewCount,
        rejectedCount = rejectedCount,
        missingCount = missingCount,
        compliancePercent = compliancePercent,
        isComplete = totalRequired == 0 || compliantCount >= totalRequired,
    )
}

/** Rich realistic Demo Mode vault so students can experience every document status & interactive upload. */
fun sampleStudentDocumentVault(account: PortalAccount): StudentDocumentVault {
    val docs = listOf(
        StudentDocumentSlot(
            key = "picture_1x1",
            label = "1x1 ID Photo",
            shortLabel = "ID Photo",
            description = "Recent clear 1x1 or 2x2 plain-background student identification photo.",
            accepted = "JPG, PNG, or WebP up to 5 MB",
            required = true,
            imageOnly = true,
            status = StudentDocumentStatus.Verified,
            isCompliant = true,
            hasFile = true,
            canDelete = false,
            fileName = "ada_santos_id.jpg",
            mimeType = "image/jpeg",
            fileSize = 412_800L,
            uploadedAtLabel = "Aug 10, 2026",
            verifiedAtLabel = "Aug 11, 2026",
            verifierName = "Registrar Office",
        ),
        StudentDocumentSlot(
            key = "birth_certificate",
            label = "Birth Certificate (PSA)",
            shortLabel = "Birth Cert",
            description = "Clear scan or photo of your PSA / NSO Birth Certificate.",
            accepted = "PDF, JPG, PNG, or WebP up to 5 MB",
            required = true,
            imageOnly = false,
            status = StudentDocumentStatus.PendingReview,
            isCompliant = false,
            hasFile = true,
            canDelete = true,
            fileName = "psa_birth_certificate.pdf",
            mimeType = "application/pdf",
            fileSize = 1_240_500L,
            uploadedAtLabel = "Yesterday, 4:15 PM",
        ),
        StudentDocumentSlot(
            key = "form_138",
            label = "Form 138 (Report Card)",
            shortLabel = "Form 138",
            description = "Latest official high school or prior school report card (SF9).",
            accepted = "PDF, JPG, PNG, or WebP up to 5 MB",
            required = true,
            imageOnly = false,
            status = StudentDocumentStatus.Rejected,
            isCompliant = false,
            hasFile = true,
            canDelete = true,
            fileName = "sf9_scan_blurry.jpg",
            mimeType = "image/jpeg",
            fileSize = 824_100L,
            uploadedAtLabel = "3 days ago",
            rejectionReason = "Bottom grade table is slightly cut off. Please scan or photograph the full page clearly.",
        ),
        StudentDocumentSlot(
            key = "good_moral_cert",
            label = "Good Moral Certificate",
            shortLabel = "Good Moral",
            description = "Certificate of Good Moral Character from your previous school.",
            accepted = "PDF, JPG, PNG, or WebP up to 5 MB",
            required = true,
            imageOnly = false,
            status = StudentDocumentStatus.Missing,
            isCompliant = false,
            hasFile = false,
            canDelete = false,
        ),
        StudentDocumentSlot(
            key = "form_137",
            label = "Form 137 (SF10)",
            shortLabel = "Form 137",
            description = "Permanent student academic record (SF10) requested from prior school.",
            accepted = "PDF, JPG, PNG, or WebP up to 5 MB",
            required = false,
            imageOnly = false,
            status = StudentDocumentStatus.PhysicalOnFile,
            isCompliant = true,
            hasFile = false,
            canDelete = false,
            verifiedAtLabel = "Aug 14, 2026",
            verifierName = "Registrar Office",
            notes = "Sealed physical copy received at Registrar Window 2.",
        ),
        StudentDocumentSlot(
            key = "transcript_records",
            label = "Transcript of Records (TOR)",
            shortLabel = "Transcript",
            description = "Official Transcript of Records (for transferees or graduate entrants).",
            accepted = "PDF, JPG, PNG, or WebP up to 5 MB",
            required = false,
            imageOnly = false,
            status = StudentDocumentStatus.Missing,
            isCompliant = false,
            hasFile = false,
            canDelete = false,
        ),
    )

    return StudentDocumentVault(
        studentId = account.id,
        studentName = account.name ?: "Ada Santos",
        courseLabel = "BS Computer Science",
        summary = recomputeDocumentSummary(docs),
        documents = docs,
    )
}

/** `GET /api/v1/student/documents` — loads the student's checklist, status, and compliance summary. */
expect suspend fun fetchStudentDocuments(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentDocumentVault>

/** `POST /api/v1/student/documents` — uploads a file into a specific checklist slot. */
expect suspend fun uploadStudentDocument(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
    file: PickedMediaFile,
): KoApiResult<StudentDocumentMutationResponse>

/** `DELETE /api/v1/student/documents/{documentType}` — deletes an unverified/rejected upload. */
expect suspend fun deleteStudentDocument(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
): KoApiResult<StudentDocumentMutationResponse>

/** `GET /api/v1/student/documents/{documentType}/file` — downloads a student's stored document bytes. */
expect suspend fun downloadStudentDocumentFile(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
    fallbackFileName: String? = null,
    fallbackMimeType: String? = null,
): KoApiResult<DownloadedStudentDocument>

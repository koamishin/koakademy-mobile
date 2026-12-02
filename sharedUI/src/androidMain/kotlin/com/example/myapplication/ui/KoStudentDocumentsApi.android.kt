package com.example.myapplication.ui

import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun fetchStudentDocuments(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentDocumentVault> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/documents",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "Student document uploads are not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load student documents")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentDocumentVault(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode student documents", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun uploadStudentDocument(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
    file: PickedMediaFile,
): KoApiResult<StudentDocumentMutationResponse> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeMultipartApiRequest(
        endpoint = "$cleanBase/api/v1/student/documents",
        bearerToken = bearerToken,
        fields = mapOf("document_type" to documentType.trim()),
        filePart = MultipartFilePart(
            fieldName = "file",
            fileName = file.fileName,
            contentType = file.mimeType,
            bytes = file.bytes,
        ),
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "Student document uploads are not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not upload document")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentDocumentVault(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode upload response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = extractApiSuccessMessage(res.body) ?: "Document submitted for registrar review."
    KoApiResult.Success(StudentDocumentMutationResponse(message = msg, vault = parsed))
}

actual suspend fun deleteStudentDocument(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
): KoApiResult<StudentDocumentMutationResponse> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val encodedType = URLEncoder.encode(documentType.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/documents/$encodedType",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not remove document")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentDocumentVault(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode updated documents", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = extractApiSuccessMessage(res.body) ?: "Document removed."
    KoApiResult.Success(StudentDocumentMutationResponse(message = msg, vault = parsed))
}

actual suspend fun downloadStudentDocumentFile(
    serverUrl: String,
    bearerToken: String,
    documentType: String,
    fallbackFileName: String?,
    fallbackMimeType: String?,
): KoApiResult<DownloadedStudentDocument> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val encodedType = URLEncoder.encode(documentType.trim(), "UTF-8")
    val res = executeBinaryGetRequest(
        endpoint = "$cleanBase/api/v1/student/documents/$encodedType/file",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.bytes.isEmpty()) {
        val err = res.errorResponse?.toKoApiError("Could not download document")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Could not download document.",
            error = err,
        )
    }
    val fileName = res.fileName?.takeIf { it.isNotBlank() }
        ?: fallbackFileName?.takeIf { it.isNotBlank() }
        ?: "$documentType.pdf"
    val mimeType = res.contentType?.takeIf { it.isNotBlank() }
        ?: fallbackMimeType?.takeIf { it.isNotBlank() }
        ?: if (fileName.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/jpeg"

    KoApiResult.Success(
        DownloadedStudentDocument(
            fileName = fileName,
            mimeType = mimeType,
            bytes = res.bytes,
        ),
    )
}

internal fun parseStudentDocumentVault(json: String): StudentDocumentVault? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val studentObj = data.obj("student")
    val summaryObj = data.obj("summary")
    val rawDocs = data.arr("documents")

    fun cleanStr(obj: KoJson.Obj?, key: String): String? =
        obj?.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val documents = rawDocs.filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val key = cleanStr(item, "key") ?: return@mapNotNull null
        val status = StudentDocumentStatus.fromWire(cleanStr(item, "status"))
        val hasFile = item.bool("has_file", false)
        val isCompliant = item.bool("is_compliant", status.isCompliant)
        val sizeVal = item.str("file_size")?.trim()?.toLongOrNull()?.takeIf { it > 0L }

        StudentDocumentSlot(
            key = key,
            label = cleanStr(item, "label") ?: key,
            shortLabel = cleanStr(item, "short_label") ?: cleanStr(item, "label") ?: key,
            description = cleanStr(item, "description").orEmpty(),
            accepted = cleanStr(item, "accepted") ?: "PDF, JPG, PNG, or WebP up to 5 MB",
            required = item.bool("required", false),
            imageOnly = item.bool("image_only", key == "picture_1x1"),
            status = status,
            isCompliant = isCompliant,
            hasFile = hasFile,
            canDelete = item.bool("can_delete", hasFile && !isCompliant),
            fileRevision = cleanStr(item, "file_revision"),
            fileName = cleanStr(item, "file_name"),
            mimeType = cleanStr(item, "mime_type"),
            fileSize = sizeVal,
            uploadedAtLabel = cleanStr(item, "uploaded_at_label") ?: cleanStr(item, "uploaded_at"),
            verifiedAtLabel = cleanStr(item, "verified_at_label") ?: cleanStr(item, "verified_at"),
            verifierName = cleanStr(item, "verifier_name"),
            rejectionReason = cleanStr(item, "rejection_reason"),
            waiverReason = cleanStr(item, "waiver_reason"),
            notes = cleanStr(item, "notes"),
            expiresAt = cleanStr(item, "expires_at"),
            downloadUrl = cleanStr(item, "download_url"),
            previewUrl = cleanStr(item, "preview_url"),
        )
    }

    val summary = if (summaryObj != null) {
        val computed = recomputeDocumentSummary(documents)
        StudentDocumentSummary(
            totalSlots = summaryObj.int("total_slots", documents.size),
            totalRequired = summaryObj.int("total_required", computed.totalRequired),
            uploadedCount = summaryObj.int("uploaded_count", computed.uploadedCount),
            compliantCount = summaryObj.int("compliant_count", computed.compliantCount),
            verifiedCount = summaryObj.int("verified_count", computed.verifiedCount),
            physicalCount = summaryObj.int("physical_count", computed.physicalCount),
            waivedCount = summaryObj.int("waived_count", computed.waivedCount),
            pendingReviewCount = summaryObj.int("pending_review_count", computed.pendingReviewCount),
            rejectedCount = summaryObj.int("rejected_count", computed.rejectedCount),
            missingCount = summaryObj.int("missing_count", computed.missingCount),
            compliancePercent = summaryObj.int("compliance_percent", computed.compliancePercent),
            isComplete = summaryObj.bool("is_complete", computed.isComplete),
        )
    } else {
        recomputeDocumentSummary(documents)
    }

    return StudentDocumentVault(
        studentId = cleanStr(studentObj, "student_id").orEmpty(),
        studentName = cleanStr(studentObj, "full_name").orEmpty(),
        courseLabel = cleanStr(studentObj, "course"),
        summary = summary,
        documents = documents,
    )
}

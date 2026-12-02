package com.example.myapplication.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun fetchStudentTuitionUpdateRequests(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentTuitionUpdateRequestsBoard> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/tuition-update-requests",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "Tuition update requests API is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load tuition update requests")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseTuitionUpdateRequestsBoard(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode tuition requests", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun submitStudentTuitionUpdateRequest(
    serverUrl: String,
    bearerToken: String,
    payload: TuitionUpdateSubmissionPayload,
): KoApiResult<TuitionUpdateMutationResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = mutableListOf(
        "school_year" to payload.schoolYear.trim(),
        "semester" to payload.semester.toString(),
        "concern_type" to payload.concernType.wireValue,
        "details" to payload.details.trim(),
    )
    payload.amount?.takeIf { it > 0.0 }?.let { amt ->
        fields += "amount" to amt.toString()
    }
    if (payload.concernType.requiresReceipts && !payload.receiptNumber.isNullOrBlank()) {
        fields += "receipt_number" to payload.receiptNumber.trim()
    }

    val fileParts = mutableListOf<MultipartFilePart>()
    if (payload.concernType.requiresReceipts) {
        val activeReceipts = payload.receipts.filter {
            it.receiptNumber.isNotBlank() || it.amountText.isNotBlank() || it.attachment != null
        }
        activeReceipts.forEachIndexed { idx, slot ->
            slot.receiptNumber.trim().takeIf { it.isNotEmpty() }?.let { num ->
                fields += "receipts[$idx][receipt_number]" to num
            }
            slot.amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }?.let { amt ->
                fields += "receipts[$idx][amount]" to amt.toString()
            }
            slot.attachment?.let { file ->
                fileParts += MultipartFilePart(
                    fieldName = "receipts[$idx][image]",
                    fileName = file.fileName,
                    contentType = file.mimeType,
                    bytes = file.bytes,
                )
            }
        }
    }

    val res = executeMultiFileMultipartApiRequest(
        endpoint = "$cleanBase/api/v1/student/tuition-update-requests",
        bearerToken = bearerToken,
        fields = fields,
        fileParts = fileParts,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "Tuition update requests API is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not submit tuition update request")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseTuitionUpdateRequestsBoard(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode submitted tuition request", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val createdId = root?.obj("created_request")?.str("id")?.toLongOrNull()
        ?: parsed.requests.firstOrNull()?.id
    val msg = extractApiSuccessMessage(res.body) ?: "Your tuition update request was submitted to Finance."
    KoApiResult.Success(
        TuitionUpdateMutationResult(
            message = msg,
            board = parsed,
            createdId = createdId,
        ),
    )
}

actual suspend fun withdrawStudentTuitionUpdateRequest(
    serverUrl: String,
    bearerToken: String,
    requestId: Long,
): KoApiResult<TuitionUpdateMutationResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/tuition-update-requests/$requestId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not withdraw request")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseTuitionUpdateRequestsBoard(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode updated requests", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = extractApiSuccessMessage(res.body) ?: "Tuition update request withdrawn."
    KoApiResult.Success(TuitionUpdateMutationResult(message = msg, board = parsed))
}

actual suspend fun downloadTuitionRequestReceiptFile(
    serverUrl: String,
    bearerToken: String,
    receiptId: Long,
    fallbackFileName: String?,
    fallbackMimeType: String?,
): KoApiResult<DownloadedStudentDocument> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeBinaryGetRequest(
        endpoint = "$cleanBase/api/v1/student/tuition-update-requests/receipts/$receiptId",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.bytes.isEmpty()) {
        val err = res.errorResponse?.toKoApiError("Could not download receipt")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Could not load receipt file.",
            error = err,
        )
    }
    val fileName = res.fileName?.takeIf { it.isNotBlank() }
        ?: fallbackFileName?.takeIf { it.isNotBlank() }
        ?: "receipt_$receiptId.jpg"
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

internal fun parseTuitionUpdateRequestsBoard(json: String): StudentTuitionUpdateRequestsBoard? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root

    fun cleanStr(obj: KoJson.Obj?, key: String): String? =
        obj?.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    fun optDouble(obj: KoJson.Obj?, key: String): Double? =
        cleanStr(obj, key)?.toDoubleOrNull()

    val currency = cleanStr(data, "currency") ?: "₱"

    val periods = data.arr("periods").filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val sy = cleanStr(item, "school_year") ?: return@mapNotNull null
        val sem = item.int("semester", 1)
        val summaryObj = item.obj("tuition_summary")
        TuitionUpdatePeriodOption(
            schoolYear = sy,
            semester = sem,
            label = cleanStr(item, "label") ?: formatTuitionPeriodLabel(sy, sem),
            overallTuition = optDouble(summaryObj, "overall_tuition"),
            paid = optDouble(summaryObj, "paid"),
            balance = optDouble(summaryObj, "total_balance"),
            discount = optDouble(summaryObj, "discount"),
            status = cleanStr(summaryObj, "status"),
        )
    }

    val requests = data.arr("requests").filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val id = cleanStr(item, "id")?.toLongOrNull() ?: return@mapNotNull null
        val sy = cleanStr(item, "school_year").orEmpty()
        val sem = item.int("semester", 1)
        val status = TuitionUpdateRequestStatus.fromWire(cleanStr(item, "status"))

        val receipts = item.arr("receipts").filterIsInstance<KoJson.Obj>().mapIndexed { idx, r ->
            TuitionUpdateReceiptRecord(
                id = cleanStr(r, "id")?.toLongOrNull() ?: (idx + 1L),
                receiptNumber = cleanStr(r, "receipt_number") ?: "OR-${idx + 1}",
                amount = optDouble(r, "amount"),
                fileName = cleanStr(r, "file_name"),
                mimeType = cleanStr(r, "mime_type"),
                fileSize = cleanStr(r, "file_size")?.toLongOrNull(),
                hasImage = r.bool("has_image", cleanStr(r, "image_url") != null),
                imageUrl = cleanStr(r, "image_url"),
            )
        }

        val events = item.arr("events").filterIsInstance<KoJson.Obj>().mapIndexed { idx, ev ->
            TuitionUpdateEventRecord(
                id = cleanStr(ev, "id")?.toLongOrNull() ?: (idx + 1L),
                event = cleanStr(ev, "event") ?: "updated",
                fromStatus = cleanStr(ev, "from_status"),
                toStatus = cleanStr(ev, "to_status"),
                note = cleanStr(ev, "note"),
                actorName = cleanStr(ev, "actor_name"),
                createdAtLabel = cleanStr(ev, "created_at_label") ?: cleanStr(ev, "created_at").orEmpty(),
            )
        }

        StudentTuitionUpdateRequestItem(
            id = id,
            schoolYear = sy,
            semester = sem,
            periodLabel = cleanStr(item, "period_label") ?: formatTuitionPeriodLabel(sy, sem),
            concernType = TuitionUpdateConcernType.fromWire(cleanStr(item, "concern_type")),
            amount = optDouble(item, "amount"),
            receiptNumber = cleanStr(item, "receipt_number"),
            details = cleanStr(item, "details").orEmpty(),
            status = status,
            canWithdraw = item.bool("can_withdraw", status == TuitionUpdateRequestStatus.Pending),
            resolutionNote = cleanStr(item, "resolution_note"),
            reviewerName = cleanStr(item, "reviewer_name"),
            submittedAtLabel = cleanStr(item, "submitted_at_label") ?: cleanStr(item, "submitted_at") ?: "Recent",
            resolvedAtLabel = cleanStr(item, "resolved_at_label") ?: cleanStr(item, "resolved_at"),
            receipts = receipts,
            events = events,
        )
    }

    val summaryObj = data.obj("summary")
    val computed = recomputeTuitionRequestSummary(requests)
    val summary = if (summaryObj != null) {
        StudentTuitionUpdateRequestSummary(
            total = summaryObj.int("total", computed.total),
            open = summaryObj.int("open", computed.open),
            pending = summaryObj.int("pending", computed.pending),
            inReview = summaryObj.int("in_review", computed.inReview),
            resolved = summaryObj.int("resolved", computed.resolved),
            rejected = summaryObj.int("rejected", computed.rejected),
        )
    } else {
        computed
    }

    return StudentTuitionUpdateRequestsBoard(
        currency = currency,
        summary = summary,
        periods = periods,
        requests = requests,
    )
}

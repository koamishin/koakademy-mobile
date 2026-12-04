package com.example.myapplication.ui

import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class IssuedOfficialSoaMeta(
    val uuid: String,
    val documentNumber: String,
    val status: String,
    val issuedAt: String? = null,
    val verificationCode: String? = null,
    val verificationUrl: String? = null,
    val downloadUrl: String? = null,
)

internal fun parseIssuedOfficialSoaMeta(json: String): IssuedOfficialSoaMeta? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val obj = root.obj("issuance") ?: root.obj("data") ?: root
    fun cleanStr(key: String): String? =
        obj.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val uuid = cleanStr("uuid") ?: return null
    val docNumber = cleanStr("document_number") ?: "SOA"
    return IssuedOfficialSoaMeta(
        uuid = uuid,
        documentNumber = docNumber,
        status = cleanStr("status") ?: "ready",
        issuedAt = cleanStr("issued_at"),
        verificationCode = cleanStr("verification_code"),
        verificationUrl = cleanStr("verification_url"),
        downloadUrl = cleanStr("download_url"),
    )
}

actual suspend fun issueAndDownloadOfficialSoaPdf(
    serverUrl: String,
    bearerToken: String,
    schoolYear: String,
    semester: Int,
): KoApiResult<DownloadedOfficialFinancePdf> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payload = org.json.JSONObject().apply {
        put("school_year", schoolYear.trim())
        put("semester", semester)
    }.toString()

    val issueRes = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/finance/soa/issue",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
        readTimeoutMs = 45_000,
    )

    if (issueRes.code == 404 || issueRes.code == 405 || issueRes.code == 501) {
        val code = (parseKoJson(issueRes.body) as? KoJson.Obj)?.str("code")
        if (code != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Official signed SOA PDF is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }

    if (issueRes.code !in 200..299 || issueRes.body.isBlank()) {
        val err = issueRes.toKoApiError("Could not generate official SOA PDF")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }

    val meta = parseIssuedOfficialSoaMeta(issueRes.body)
        ?: return@withContext KoApiResult.Failure("Could not decode official SOA issuance metadata.")

    val downloadEndpoint = meta.downloadUrl?.takeIf { it.startsWith("http", ignoreCase = true) }
        ?: "$cleanBase/api/v1/student/finance/soa/${URLEncoder.encode(meta.uuid, "UTF-8")}/download"

    val pdfRes = executeBinaryGetRequest(
        endpoint = downloadEndpoint,
        bearerToken = bearerToken,
        readTimeoutMs = 45_000,
    )

    if (pdfRes.code !in 200..299 || pdfRes.bytes.isEmpty()) {
        val err = pdfRes.errorResponse?.toKoApiError("Could not download official SOA PDF")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Could not download official SOA PDF.",
            error = err,
        )
    }

    val fileName = pdfRes.fileName?.takeIf { it.isNotBlank() }
        ?: "${meta.documentNumber.lowercase()}.pdf"

    KoApiResult.Success(
        DownloadedOfficialFinancePdf(
            fileName = fileName,
            mimeType = pdfRes.contentType?.takeIf { it.isNotBlank() } ?: "application/pdf",
            bytes = pdfRes.bytes,
            documentNumber = pdfRes.documentNumber ?: meta.documentNumber,
            issuedAt = meta.issuedAt,
            verificationCode = meta.verificationCode,
            verificationUrl = meta.verificationUrl,
        ),
    )
}

actual suspend fun downloadOfficialAssessmentPdf(
    serverUrl: String,
    bearerToken: String,
    schoolYear: String,
    semester: Int,
    enrollmentId: Long?,
): KoApiResult<DownloadedOfficialFinancePdf> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val query = buildList {
        if (enrollmentId != null && enrollmentId > 0L) {
            add("enrollment_id=$enrollmentId")
        }
        if (schoolYear.isNotBlank()) {
            add("school_year=${URLEncoder.encode(schoolYear.trim(), "UTF-8")}")
        }
        if (semester > 0) {
            add("semester=$semester")
        }
    }.joinToString("&")

    val endpoint = if (query.isNotEmpty()) {
        "$cleanBase/api/v1/student/finance/assessment/download?$query"
    } else {
        "$cleanBase/api/v1/student/finance/assessment/download"
    }

    val pdfRes = executeBinaryGetRequest(
        endpoint = endpoint,
        bearerToken = bearerToken,
        readTimeoutMs = 40_000,
    )

    if (pdfRes.code == 404 || pdfRes.code == 405 || pdfRes.code == 501) {
        val errCode = pdfRes.errorResponse?.body?.let { (parseKoJson(it) as? KoJson.Obj)?.str("code") }
        if (errCode != "ASSESSMENT_NOT_FOUND" && errCode != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Official Assessment Form PDF is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }

    if (pdfRes.code !in 200..299 || pdfRes.bytes.isEmpty()) {
        val err = pdfRes.errorResponse?.toKoApiError("Assessment Form PDF unavailable")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Official Assessment Form PDF is not yet available for this term.",
            error = err,
        )
    }

    val fileName = pdfRes.fileName?.takeIf { it.isNotBlank() }
        ?: "Assessment_Form_${enrollmentId ?: semester}.pdf"

    KoApiResult.Success(
        DownloadedOfficialFinancePdf(
            fileName = fileName,
            mimeType = pdfRes.contentType?.takeIf { it.isNotBlank() } ?: "application/pdf",
            bytes = pdfRes.bytes,
            documentNumber = pdfRes.documentNumber,
        ),
    )
}

actual suspend fun downloadOfficialReceiptPdf(
    serverUrl: String,
    bearerToken: String,
    transactionId: Long,
    fallbackReference: String?,
): KoApiResult<DownloadedOfficialFinancePdf> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank() || transactionId <= 0L) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val pdfRes = executeBinaryGetRequest(
        endpoint = "$cleanBase/api/v1/student/finance/receipts/$transactionId/download",
        bearerToken = bearerToken,
        readTimeoutMs = 45_000,
    )

    if (pdfRes.code == 404 || pdfRes.code == 405 || pdfRes.code == 501) {
        val errCode = pdfRes.errorResponse?.body?.let { (parseKoJson(it) as? KoJson.Obj)?.str("code") }
        if (errCode != "RECEIPT_UNAVAILABLE" && errCode != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Official server eReceipt PDF is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }

    if (pdfRes.code !in 200..299 || pdfRes.bytes.isEmpty()) {
        val err = pdfRes.errorResponse?.toKoApiError("Could not download official eReceipt PDF")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Official eReceipt PDF unavailable.",
            error = err,
        )
    }

    val safeRef = fallbackReference?.replace(Regex("[^A-Za-z0-9._-]"), "_")?.ifBlank { "tx-$transactionId" }
        ?: "tx-$transactionId"
    val fileName = pdfRes.fileName?.takeIf { it.isNotBlank() }
        ?: "koakademy-ereceipt-$safeRef.pdf"

    KoApiResult.Success(
        DownloadedOfficialFinancePdf(
            fileName = fileName,
            mimeType = pdfRes.contentType?.takeIf { it.isNotBlank() } ?: "application/pdf",
            bytes = pdfRes.bytes,
            documentNumber = pdfRes.documentNumber,
        ),
    )
}

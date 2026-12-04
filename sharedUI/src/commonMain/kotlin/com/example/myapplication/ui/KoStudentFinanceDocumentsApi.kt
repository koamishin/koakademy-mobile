package com.example.myapplication.ui

/**
 * Official server-signed financial PDF downloaded from the KoAkademy student finance API
 * (Official SOA with QR verification code, Enrollment Assessment Form, or Official eReceipt).
 */
data class DownloadedOfficialFinancePdf(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val documentNumber: String? = null,
    val issuedAt: String? = null,
    val verificationCode: String? = null,
    val verificationUrl: String? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DownloadedOfficialFinancePdf) return false
        return fileName == other.fileName &&
            mimeType == other.mimeType &&
            bytes.contentEquals(other.bytes) &&
            documentNumber == other.documentNumber &&
            issuedAt == other.issuedAt &&
            verificationCode == other.verificationCode &&
            verificationUrl == other.verificationUrl
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + (documentNumber?.hashCode() ?: 0)
        return result
    }
}

/**
 * Issues and downloads an official cryptographically signed Statement of Account (SOA) PDF
 * via `POST /api/v1/student/finance/soa/issue` + `GET /api/v1/student/finance/soa/{uuid}/download`.
 */
expect suspend fun issueAndDownloadOfficialSoaPdf(
    serverUrl: String,
    bearerToken: String,
    schoolYear: String,
    semester: Int,
): KoApiResult<DownloadedOfficialFinancePdf>

/**
 * Downloads the student's official Enrollment Assessment Form PDF for a billing term
 * via `GET /api/v1/student/finance/assessment/download`.
 */
expect suspend fun downloadOfficialAssessmentPdf(
    serverUrl: String,
    bearerToken: String,
    schoolYear: String,
    semester: Int,
    enrollmentId: Long? = null,
): KoApiResult<DownloadedOfficialFinancePdf>

/**
 * Downloads an official server-signed eReceipt PDF for a posted payment transaction
 * via `GET /api/v1/student/finance/receipts/{transactionId}/download`.
 */
expect suspend fun downloadOfficialReceiptPdf(
    serverUrl: String,
    bearerToken: String,
    transactionId: Long,
    fallbackReference: String? = null,
): KoApiResult<DownloadedOfficialFinancePdf>

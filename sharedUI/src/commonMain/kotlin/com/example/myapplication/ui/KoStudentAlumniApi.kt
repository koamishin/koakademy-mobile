package com.example.myapplication.ui

import com.example.myapplication.portal.StudentAlumniProfile

data class CampusEventRsvpResult(
    val eventId: Long,
    val rsvpStatus: String,
    val isAttending: Boolean,
    val attendeesCount: Int,
    val message: String,
)

enum class AlumniEmploymentOption(
    val apiValue: String,
    val label: String,
    val showsEmployer: Boolean,
    val allowsInstitutionFlag: Boolean,
) {
    Employed("employed", "Employed", showsEmployer = true, allowsInstitutionFlag = true),
    SelfEmployed("self_employed", "Self-Employed", showsEmployer = true, allowsInstitutionFlag = true),
    Underemployed("underemployed", "Underemployed", showsEmployer = true, allowsInstitutionFlag = true),
    FurtherStudy("further_study", "Further Study", showsEmployer = true, allowsInstitutionFlag = false),
    Unemployed("unemployed", "Seeking Work", showsEmployer = false, allowsInstitutionFlag = false);

    companion object {
        fun fromApiValue(raw: String?): AlumniEmploymentOption =
            entries.firstOrNull { it.apiValue.equals(raw?.trim(), ignoreCase = true) } ?: Employed
    }
}

data class RegistrarCredentialPreset(
    val id: String,
    val apiCredentialType: String,
    val title: String,
    val rowTitle: String,
    val shortTitle: String,
    val subtitle: String,
    val rowSubtitle: String,
    val defaultPurpose: String,
    val estimatedDays: String,
)

data class StudentCredentialRequestItem(
    val id: Long,
    val referenceNumber: String,
    val credentialType: String,
    val credentialLabel: String,
    val credentialShortLabel: String,
    val copies: Int,
    val purpose: String,
    val releaseMethod: String,
    val releaseMethodLabel: String,
    val status: String,
    val statusLabel: String,
    val isOpen: Boolean,
    val canCancel: Boolean,
    val clearanceStatus: String = "cleared",
    val feeAmountFormatted: String? = null,
    val orNumber: String? = null,
    val registrarNotes: String? = null,
    val pickupInstructions: String? = null,
    val expectedReleaseLabel: String? = null,
    val createdAtLabel: String = "Just now",
)

internal fun releaseMethodApiValue(label: String): String = when {
    label.contains("Representative", ignoreCase = true) -> "authorized_representative"
    label.contains("Courier", ignoreCase = true) || label.contains("Mail", ignoreCase = true) -> "courier"
    else -> "campus_pickup"
}

val OfficialRegistrarCredentialPresets: List<RegistrarCredentialPreset> = listOf(
    RegistrarCredentialPreset(
        id = "tor",
        apiCredentialType = "official_tor",
        title = "Official Transcript of Records (TOR)",
        rowTitle = "Official Transcript (TOR)",
        shortTitle = "Official TOR",
        subtitle = "Complete academic transcript with official dry seal",
        rowSubtitle = "Dry-sealed transcript · 5–7 days",
        defaultPurpose = "Employment",
        estimatedDays = "5–7 working days",
    ),
    RegistrarCredentialPreset(
        id = "diploma",
        apiCredentialType = "diploma_copy",
        title = "Diploma / Certified Copy",
        rowTitle = "Diploma / Certified Copy",
        shortTitle = "Diploma Copy",
        subtitle = "Official degree diploma or certified true duplicate",
        rowSubtitle = "Degree certificate copy · 7–10 days",
        defaultPurpose = "Personal Copy",
        estimatedDays = "7–10 working days",
    ),
    RegistrarCredentialPreset(
        id = "cog",
        apiCredentialType = "certificate_of_graduation",
        title = "Certificate of Graduation",
        rowTitle = "Certificate of Graduation",
        shortTitle = "Cert. of Graduation",
        subtitle = "Registrar certification confirming degree conferred",
        rowSubtitle = "Degree conferral letter · 2–3 days",
        defaultPurpose = "Employment",
        estimatedDays = "2–3 working days",
    ),
    RegistrarCredentialPreset(
        id = "good_moral",
        apiCredentialType = "good_moral",
        title = "Certificate of Good Moral Character",
        rowTitle = "Certificate of Good Moral",
        shortTitle = "Good Moral",
        subtitle = "Conduct clearance for employment, boards, or grad school",
        rowSubtitle = "Character clearance · 2–3 days",
        defaultPurpose = "Board Exam / Licensure",
        estimatedDays = "2–3 working days",
    ),
    RegistrarCredentialPreset(
        id = "honorable_dismissal",
        apiCredentialType = "honorable_dismissal",
        title = "Honorable Dismissal / Transfer Credential",
        rowTitle = "Honorable Dismissal",
        shortTitle = "Honorable Dismissal",
        subtitle = "Official transfer release for graduate or second degree",
        rowSubtitle = "Transfer release · 5–7 days",
        defaultPurpose = "Graduate Study",
        estimatedDays = "5–7 working days",
    ),
    RegistrarCredentialPreset(
        id = "cav",
        apiCredentialType = "ched_cav",
        title = "CHED CAV / Document Authentication",
        rowTitle = "CHED CAV Authentication",
        shortTitle = "CHED CAV",
        subtitle = "Certification, Authentication & Verification package",
        rowSubtitle = "Authentication package · 7–10 days",
        defaultPurpose = "Abroad / CHED CAV",
        estimatedDays = "7–10 working days",
    ),
)

internal fun buildCredentialRequestTicketPayload(
    preset: RegistrarCredentialPreset,
    copies: Int,
    purpose: String,
    releaseMethod: String,
    notes: String,
    studentId: String,
    program: String,
    yearGraduated: Int?,
    hasUnpaidBalance: Boolean,
    unpaidBalanceFormatted: String?,
): Pair<String, String> {
    val cleanCopies = copies.coerceIn(1, 10)
    val copiesWord = if (cleanCopies == 1) "copy" else "copies"
    val subject = "Registrar: ${preset.title} ($cleanCopies $copiesWord)"
    val message = buildString {
        appendLine("Credential Request Summary")
        appendLine("• Document: ${preset.title}")
        appendLine("• Quantity: $cleanCopies $copiesWord")
        appendLine("• Purpose: ${purpose.trim().ifEmpty { preset.defaultPurpose }}")
        appendLine("• Release Preference: ${releaseMethod.trim().ifEmpty { "Campus Pickup" }}")
        appendLine("• Student ID: $studentId")
        appendLine("• Program: $program${yearGraduated?.let { " (Class of $it)" } ?: ""}")
        if (hasUnpaidBalance && !unpaidBalanceFormatted.isNullOrBlank()) {
            appendLine("• Clearance Note: Account currently shows $unpaidBalanceFormatted remaining balance.")
        }
        val cleanNotes = notes.trim()
        if (cleanNotes.isNotEmpty()) {
            appendLine()
            appendLine("Additional Notes:")
            append(cleanNotes)
        }
    }.trim()
    return subject to message
}

expect suspend fun updateStudentAlumniCareer(
    serverUrl: String,
    bearerToken: String,
    employmentStatus: String,
    employerName: String?,
    employmentDate: String?,
    employedByInstitution: Boolean,
): KoApiResult<StudentAlumniProfile>

expect suspend fun rsvpCampusEvent(
    serverUrl: String,
    bearerToken: String,
    eventId: Long,
    response: String,
): KoApiResult<CampusEventRsvpResult>

expect suspend fun fetchStudentCredentialRequests(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<StudentCredentialRequestItem>>

expect suspend fun submitStudentCredentialRequest(
    serverUrl: String,
    bearerToken: String,
    credentialType: String,
    copies: Int,
    purpose: String,
    releaseMethod: String,
    studentNotes: String?,
): KoApiResult<StudentCredentialRequestItem>

expect suspend fun cancelStudentCredentialRequest(
    serverUrl: String,
    bearerToken: String,
    requestId: Long,
): KoApiResult<StudentCredentialRequestItem>

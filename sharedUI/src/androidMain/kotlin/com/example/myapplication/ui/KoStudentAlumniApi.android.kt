package com.example.myapplication.ui

import com.example.myapplication.portal.StudentAlumniProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun updateStudentAlumniCareer(
    serverUrl: String,
    bearerToken: String,
    employmentStatus: String,
    employerName: String?,
    employmentDate: String?,
    employedByInstitution: Boolean,
): KoApiResult<StudentAlumniProfile> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payloadJson = buildString {
        append("{\"employment_status\":")
        append(escapeAlumniJsonString(employmentStatus.trim()))
        val cleanEmployer = employerName?.trim()?.takeIf { it.isNotEmpty() }
        append(",\"employer_name\":")
        append(if (cleanEmployer != null) escapeAlumniJsonString(cleanEmployer) else "null")
        val cleanDate = employmentDate?.trim()?.takeIf { it.isNotEmpty() }
        append(",\"employment_date\":")
        append(if (cleanDate != null) escapeAlumniJsonString(cleanDate) else "null")
        append(",\"employed_by_institution\":")
        append(if (employedByInstitution) "true" else "false")
        append("}")
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/alumni/career",
        method = "PATCH",
        bearerToken = bearerToken,
        jsonBody = payloadJson,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        if (code != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Graduate career updates are not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not save career profile")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseAlumniCareerUpdateResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode career profile", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun rsvpCampusEvent(
    serverUrl: String,
    bearerToken: String,
    eventId: Long,
    response: String,
): KoApiResult<CampusEventRsvpResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payloadJson = "{\"response\":${escapeAlumniJsonString(response.trim())}}"
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/events/$eventId/rsvp",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payloadJson,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        if (code != "EVENT_UNAVAILABLE") {
            return@withContext KoApiResult.Failure(
                "Event RSVP is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not update RSVP")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseCampusEventRsvpResponse(res.body, fallbackEventId = eventId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode RSVP response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

internal fun parseAlumniCareerUpdateResponse(rawJson: String): StudentAlumniProfile? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val alumniObj = data.obj("alumni") ?: data
    return parseStudentAlumniProfile(alumniObj)
}

internal fun parseCampusEventRsvpResponse(
    rawJson: String,
    fallbackEventId: Long = 0L,
): CampusEventRsvpResult? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: return null
    val id = data.str("id")?.trim()?.toLongOrNull() ?: data.int("id", fallbackEventId.toInt()).toLong()
    val status = data.str("rsvp_status")?.trim()?.takeIf { it.isNotEmpty() } ?: "attending"
    val isAttending = data.bool("is_attending", status == "attending")
    val attendees = data.int("attendees_count", 0).coerceAtLeast(0)
    val message = root.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (isAttending) "RSVP confirmed" else "RSVP updated"
    return CampusEventRsvpResult(
        eventId = id,
        rsvpStatus = status,
        isAttending = isAttending,
        attendeesCount = attendees,
        message = message,
    )
}

actual suspend fun fetchStudentCredentialRequests(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<StudentCredentialRequestItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/credential-requests",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        if (code != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Credential requests endpoint is not enabled on this server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not load credential requests")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseStudentCredentialRequestsResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode credential requests", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun submitStudentCredentialRequest(
    serverUrl: String,
    bearerToken: String,
    credentialType: String,
    copies: Int,
    purpose: String,
    releaseMethod: String,
    studentNotes: String?,
): KoApiResult<StudentCredentialRequestItem> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payloadJson = buildString {
        append("{\"credential_type\":")
        append(escapeAlumniJsonString(credentialType.trim()))
        append(",\"copies\":")
        append(copies.coerceIn(1, 10))
        append(",\"purpose\":")
        append(escapeAlumniJsonString(purpose.trim()))
        append(",\"release_method\":")
        append(escapeAlumniJsonString(releaseMethod.trim()))
        val cleanNotes = studentNotes?.trim()?.takeIf { it.isNotEmpty() }
        append(",\"student_notes\":")
        append(if (cleanNotes != null) escapeAlumniJsonString(cleanNotes) else "null")
        append("}")
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/credential-requests",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payloadJson,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        if (code != "NOT_FOUND") {
            return@withContext KoApiResult.Failure(
                "Credential requests endpoint is not enabled on this server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not submit credential request")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseCreatedCredentialRequestResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode credential request", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun cancelStudentCredentialRequest(
    serverUrl: String,
    bearerToken: String,
    requestId: Long,
): KoApiResult<StudentCredentialRequestItem> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/credential-requests/$requestId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not cancel credential request")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseCreatedCredentialRequestResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode cancelled request", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

internal fun parseStudentCredentialRequestsResponse(rawJson: String): List<StudentCredentialRequestItem>? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val items = data.arr("requests") ?: return emptyList()
    return items.mapNotNull { elem ->
        (elem as? KoJson.Obj)?.let(::parseCredentialRequestObject)
    }
}

internal fun parseCreatedCredentialRequestResponse(rawJson: String): StudentCredentialRequestItem? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val obj = root.obj("created_request")
        ?: root.obj("request")
        ?: root.obj("data")?.obj("request")
        ?: root.obj("data")
        ?: return null
    return parseCredentialRequestObject(obj)
}

private fun parseCredentialRequestObject(obj: KoJson.Obj): StudentCredentialRequestItem? {
    val id = obj.str("id")?.trim()?.toLongOrNull() ?: obj.int("id", 0).toLong()
    val ref = obj.str("reference_number")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val credentialType = obj.str("credential_type")?.trim().orEmpty()
    val credentialLabel = obj.str("credential_label")?.trim()?.takeIf { it.isNotEmpty() } ?: ref
    val credentialShortLabel = obj.str("credential_short_label")?.trim()?.takeIf { it.isNotEmpty() } ?: credentialLabel
    val copies = obj.int("copies", 1).coerceAtLeast(1)
    val purpose = obj.str("purpose")?.trim().orEmpty()
    val releaseMethod = obj.str("release_method")?.trim().orEmpty().ifEmpty { "campus_pickup" }
    val releaseMethodLabel = obj.str("release_method_label")?.trim()?.takeIf { it.isNotEmpty() } ?: "Registrar Counter Pickup"
    val status = obj.str("status")?.trim().orEmpty().ifEmpty { "pending" }
    val statusLabel = obj.str("status_label")?.trim()?.takeIf { it.isNotEmpty() } ?: status
    return StudentCredentialRequestItem(
        id = id,
        referenceNumber = ref,
        credentialType = credentialType,
        credentialLabel = credentialLabel,
        credentialShortLabel = credentialShortLabel,
        copies = copies,
        purpose = purpose,
        releaseMethod = releaseMethod,
        releaseMethodLabel = releaseMethodLabel,
        status = status,
        statusLabel = statusLabel,
        isOpen = obj.bool("is_open", status in setOf("pending", "in_review", "processing", "ready_for_pickup")),
        canCancel = obj.bool("can_cancel", status == "pending"),
        clearanceStatus = obj.str("clearance_status")?.trim()?.takeIf { it.isNotEmpty() } ?: "cleared",
        feeAmountFormatted = obj.str("fee_amount_formatted")?.trim()?.takeIf { it.isNotEmpty() },
        orNumber = obj.str("or_number")?.trim()?.takeIf { it.isNotEmpty() },
        registrarNotes = obj.str("registrar_notes")?.trim()?.takeIf { it.isNotEmpty() },
        pickupInstructions = obj.str("pickup_instructions")?.trim()?.takeIf { it.isNotEmpty() },
        expectedReleaseLabel = obj.str("expected_release_label")?.trim()?.takeIf { it.isNotEmpty() },
        createdAtLabel = obj.str("created_at_label")?.trim()?.takeIf { it.isNotEmpty() } ?: "Recently",
    )
}

private fun escapeAlumniJsonString(value: String): String = buildString {
    append('"')
    value.forEach { ch ->
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}

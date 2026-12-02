package com.example.myapplication.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun helpBaseUrl(serverUrl: String): String = serverUrl.trim().trimEnd('/')

private fun helpFailureFrom(res: ApiHttpResponse, fallback: String): KoApiResult.Failure {
    val unsupported = res.code == 404 || res.code == 405 || res.code == 501
    val err = res.toKoApiError(actionLabel = fallback, record = !unsupported)
    val msg = if (res.code == 401 || res.code == 422 || res.code == 403) {
        err.detail
    } else {
        err.compactBannerMessage
    }
    return KoApiResult.Failure(message = msg, unsupported = unsupported, error = err)
}

actual suspend fun fetchStudentHelpTickets(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<StudentHelpTicket>> = withContext(Dispatchers.IO) {
    val base = helpBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val res = executeApiRequest(
        endpoint = "$base/api/v1/help/tickets",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext helpFailureFrom(res, "Could not load support tickets.")
    }
    KoApiResult.Success(parseStudentHelpTicketsList(res.body))
}

actual suspend fun createStudentHelpTicket(
    serverUrl: String,
    bearerToken: String,
    type: String,
    priority: String,
    subject: String,
    message: String,
): KoApiResult<StudentHelpTicket> = withContext(Dispatchers.IO) {
    val base = helpBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val body = KoJson.Obj(
        mapOf(
            "type" to KoJson.Str(type.trim().lowercase()),
            "priority" to KoJson.Str(priority.trim().lowercase()),
            "subject" to KoJson.Str(subject.trim()),
            "message" to KoJson.Str(message.trim()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$base/api/v1/help/tickets",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = body,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext helpFailureFrom(res, "Could not submit your ticket.")
    }
    val ticket = parseStudentHelpTicketSingle(res.body)
        ?: return@withContext KoApiResult.Failure("Ticket submitted, but the response could not be parsed.")
    KoApiResult.Success(ticket)
}

actual suspend fun fetchStudentHelpTicketDetail(
    serverUrl: String,
    bearerToken: String,
    ticketId: String,
): KoApiResult<StudentHelpTicket> = withContext(Dispatchers.IO) {
    val base = helpBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val res = executeApiRequest(
        endpoint = "$base/api/v1/help/tickets/${ticketId.trim()}",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext helpFailureFrom(res, "Could not load ticket conversation.")
    }
    val ticket = parseStudentHelpTicketSingle(res.body)
        ?: return@withContext KoApiResult.Failure("Could not decode ticket details.")
    KoApiResult.Success(ticket)
}

actual suspend fun replyToStudentHelpTicket(
    serverUrl: String,
    bearerToken: String,
    ticketId: String,
    message: String,
): KoApiResult<StudentHelpTicket> = withContext(Dispatchers.IO) {
    val base = helpBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val body = KoJson.Obj(
        mapOf(
            "message" to KoJson.Str(message.trim()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$base/api/v1/help/tickets/${ticketId.trim()}/reply",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = body,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext helpFailureFrom(res, "Could not send reply.")
    }
    val ticket = parseStudentHelpTicketSingle(res.body)
        ?: return@withContext KoApiResult.Failure("Reply sent, but the updated ticket could not be parsed.")
    KoApiResult.Success(ticket)
}

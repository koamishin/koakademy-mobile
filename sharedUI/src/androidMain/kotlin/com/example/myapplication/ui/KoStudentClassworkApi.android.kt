package com.example.myapplication.ui

import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.StudentClassWorkspace
import com.example.myapplication.portal.StudentClassesOverview
import com.example.myapplication.server.isLocalDevHost
import com.example.myapplication.server.isSecureOrLocalUrl
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun fetchStudentClassesOverview(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentClassesOverview> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isClassworkEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure(
            "Student classwork is not enabled on this campus server yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load student classes")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentClassesOverview(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode student classes", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun fetchStudentClassWorkspace(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<StudentClassWorkspace> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isCapabilityDisabledResponse(res)) {
        return@withContext KoApiResult.Failure(
            "Classroom LMS is not enabled on this campus server.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load class workspace")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentClassWorkspace(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode class workspace", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun submitStudentAssignment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    content: String?,
    attachments: List<PickedMediaFile>,
): KoApiResult<StudentSubmissionMutationResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = buildList {
        content?.trim()?.takeIf { it.isNotEmpty() }?.let { add("content" to it) }
    }
    val fileParts = attachments.map { file ->
        MultipartFilePart(
            fieldName = "attachments[]",
            fileName = file.fileName,
            contentType = file.mimeType,
            bytes = file.bytes,
        )
    }

    val res = executeMultiFileMultipartApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/submit",
        bearerToken = bearerToken,
        fields = fields,
        fileParts = fileParts,
    )
    if (isCapabilityDisabledResponse(res)) {
        return@withContext KoApiResult.Failure(
            "Classroom LMS is not enabled on this campus server.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not submit assignment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentSubmissionResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode submission response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun downloadStudentClassAttachment(
    serverUrl: String,
    bearerToken: String,
    attachmentUrl: String,
    fallbackFileName: String?,
): KoApiResult<DownloadedClassAttachment> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val resolvedUrl = resolveClassworkAttachmentUrl(cleanBase, attachmentUrl)
        ?: return@withContext KoApiResult.Failure("Invalid or insecure attachment download URL.")

    val tokenForRequest = if (shouldSendClassworkBearerToken(resolvedUrl, cleanBase)) bearerToken else ""
    val res = executeBinaryGetRequest(
        endpoint = resolvedUrl,
        bearerToken = tokenForRequest,
    )
    if (res.code !in 200..299 || res.bytes.isEmpty()) {
        val err = res.errorResponse?.toKoApiError("Could not download attachment")
        return@withContext KoApiResult.Failure(
            message = err?.compactBannerMessage ?: "Could not download attachment.",
            error = err,
        )
    }

    val fileName = res.fileName?.takeIf { it.isNotBlank() }
        ?: fallbackFileName?.takeIf { it.isNotBlank() }
        ?: resolvedUrl.substringAfterLast('/').substringBefore('?').ifBlank { "attachment" }
    val rawContentType = res.contentType?.trim()?.takeIf { it.isNotBlank() }
    val mimeType = if (rawContentType == null || rawContentType.equals("application/octet-stream", ignoreCase = true)) {
        inferMimeTypeFromFileName(fileName)
    } else {
        rawContentType
    }

    KoApiResult.Success(
        DownloadedClassAttachment(
            fileName = fileName,
            mimeType = mimeType,
            bytes = res.bytes,
        ),
    )
}

actual suspend fun unsubmitSubmission(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<StudentSubmissionMutationResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/unsubmit",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (isCapabilityDisabledResponse(res)) {
        return@withContext KoApiResult.Failure(
            "Classroom LMS is not enabled on this campus server.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not unsubmit assignment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseStudentSubmissionResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode unsubmit response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun fetchComments(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<List<ClassComment>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/comments",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isClassworkEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure(
            "Post comments are not enabled on this campus server yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load comments")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassCommentsResponse(res.body, fallbackClassId = classId, fallbackPostId = postId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode comments", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun postComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    body: String,
    visibility: String,
): KoApiResult<ClassComment> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payload = KoJson.Obj(
        mapOf(
            "body" to KoJson.Str(body.trim()),
            "visibility" to KoJson.Str(visibility.trim().lowercase().ifEmpty { "class" }),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/comments",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (isCapabilityDisabledResponse(res)) {
        return@withContext KoApiResult.Failure(
            "Classroom LMS is not enabled on this campus server.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not post comment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassCommentMutationResponse(res.body, fallbackClassId = classId, fallbackPostId = postId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode comment response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun deleteComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    commentId: Long,
): KoApiResult<Unit> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/comments/$commentId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (isCapabilityDisabledResponse(res)) {
        return@withContext KoApiResult.Failure(
            "Classroom LMS is not enabled on this campus server.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not delete comment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(Unit)
}

internal fun shouldSendClassworkBearerToken(resolvedUrl: String, baseUrl: String): Boolean {
    val resolved = runCatching { URL(resolvedUrl.trim()) }.getOrNull() ?: return false
    val base = runCatching { URL(baseUrl.trim().trimEnd('/')) }.getOrNull() ?: return false
    fun effectivePort(u: URL): Int = if (u.port != -1) u.port else u.defaultPort
    val sameOrigin = resolved.protocol.equals(base.protocol, ignoreCase = true) &&
        resolved.host.equals(base.host, ignoreCase = true) &&
        effectivePort(resolved) == effectivePort(base)
    return sameOrigin && resolved.path.startsWith("/api/", ignoreCase = true)
}

internal fun resolveClassworkAttachmentUrl(serverUrl: String, rawUrl: String): String? {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val cleanRaw = rawUrl.trim()
    if (cleanBase.isEmpty() || cleanRaw.isEmpty()) return null

    val candidate = when {
        cleanRaw.startsWith("http://", ignoreCase = true) || cleanRaw.startsWith("https://", ignoreCase = true) -> {
            val baseParsed = runCatching { URL(cleanBase) }.getOrNull()
            val rawParsed = runCatching { URL(cleanRaw) }.getOrNull() ?: return null
            val canRewriteLocalOrigin = baseParsed != null &&
                rawParsed.path.startsWith("/api/", ignoreCase = true) &&
                (rawParsed.host.equals(baseParsed.host, ignoreCase = true) || isLocalDevHost(rawParsed.host))
            if (canRewriteLocalOrigin) {
                val query = rawParsed.query?.takeIf { it.isNotBlank() }?.let { "?$it" }.orEmpty()
                "$cleanBase${rawParsed.path}$query"
            } else {
                cleanRaw
            }
        }
        cleanRaw.startsWith("/") -> "$cleanBase$cleanRaw"
        else -> "$cleanBase/$cleanRaw"
    }
    return candidate.takeIf { isSecureOrLocalUrl(it) }
}

private fun inferMimeTypeFromFileName(fileName: String): String {
    val lower = fileName.lowercase()
    return when {
        lower.endsWith(".pdf") -> "application/pdf"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".webp") -> "image/webp"
        lower.endsWith(".gif") -> "image/gif"
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".doc") -> "application/msword"
        lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        lower.endsWith(".xls") -> "application/vnd.ms-excel"
        lower.endsWith(".xlsx") -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        lower.endsWith(".ppt") -> "application/vnd.ms-powerpoint"
        lower.endsWith(".pptx") -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        lower.endsWith(".rtf") -> "application/rtf"
        lower.endsWith(".txt") -> "text/plain"
        lower.endsWith(".zip") -> "application/zip"
        else -> "application/octet-stream"
    }
}

private fun isCapabilityDisabledResponse(res: ApiHttpResponse): Boolean {
    if (res.code != 403 || res.body.isBlank()) return false
    val obj = parseKoJson(res.body) as? KoJson.Obj ?: return false
    val code = obj.str("code") ?: obj.obj("error")?.str("code")
    return code.equals("CAPABILITY_DISABLED", ignoreCase = true)
}

private fun isClassworkEndpointUnsupported(res: ApiHttpResponse): Boolean {
    if (isCapabilityDisabledResponse(res)) return true
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        return code != "NOT_FOUND"
    }
    return false
}

actual suspend fun fetchStudentClassAttendance(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<StudentClassAttendanceLog> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/attendance",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isClassworkEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Attendance history is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load class attendance")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid attendance response.")
    val summary = data.obj("summary")
    val sessions = data.arr("sessions").filterIsInstance<KoJson.Obj>().map { row ->
        StudentAttendanceSessionRow(
            recordId = row.koLong("record_id"),
            sessionId = row.koLong("session_id") ?: 0L,
            sessionDate = row.koCleanStr("session_date").orEmpty(),
            startsAt = row.koCleanStr("starts_at"),
            endsAt = row.koCleanStr("ends_at"),
            topic = row.koCleanStr("topic"),
            status = row.koCleanStr("status")?.lowercase() ?: "unmarked",
            remarks = row.koCleanStr("remarks"),
            excuseStatus = row.koCleanStr("excuse_status")?.lowercase() ?: "none",
            excuseReason = row.koCleanStr("excuse_reason"),
            excuseAttachmentName = row.koCleanStr("excuse_attachment_name"),
            excuseReviewNote = row.koCleanStr("excuse_review_note"),
        )
    }
    KoApiResult.Success(
        StudentClassAttendanceLog(
            classId = data.koLong("class_id") ?: classId,
            subjectCode = data.koCleanStr("subject_code").orEmpty(),
            section = data.koCleanStr("section").orEmpty(),
            present = summary?.int("present", 0) ?: 0,
            late = summary?.int("late", 0) ?: 0,
            absent = summary?.int("absent", 0) ?: 0,
            excused = summary?.int("excused", 0) ?: 0,
            totalSessions = summary?.int("total_sessions", sessions.size) ?: sessions.size,
            attendancePercent = (summary?.get("attendance_percent") as? KoJson.Num)?.toIntOrNull(),
            sessions = sessions,
        ),
    )
}

actual suspend fun submitStudentQrCheckIn(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    token: String?,
    code: String?,
    sessionId: Long?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>()
    token?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["token"] = KoJson.Str(it) }
    code?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["code"] = KoJson.Str(it) }
    sessionId?.let { fields["session_id"] = KoJson.Num(it.toString()) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/attendance/check-in",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (isClassworkEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("QR attendance check-in is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not complete QR check-in")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Checked in successfully."
    KoApiResult.Success(msg)
}

actual suspend fun submitStudentAttendanceExcuse(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    reason: String,
    attachment: PickedMediaFile?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = if (attachment != null) {
        executeMultiFileMultipartApiRequest(
            endpoint = "$cleanBase/api/v1/student/classes/$classId/attendance/$sessionId/excuse",
            bearerToken = bearerToken,
            fields = listOf("reason" to reason.trim()),
            fileParts = listOf(
                MultipartFilePart(
                    fieldName = "attachment",
                    fileName = attachment.fileName,
                    contentType = attachment.mimeType,
                    bytes = attachment.bytes,
                ),
            ),
        )
    } else {
        executeApiRequest(
            endpoint = "$cleanBase/api/v1/student/classes/$classId/attendance/$sessionId/excuse",
            method = "POST",
            bearerToken = bearerToken,
            jsonBody = KoJson.Obj(mapOf("reason" to KoJson.Str(reason.trim()))).toJsonText(),
        )
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not submit excuse slip")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Excuse slip submitted."
    KoApiResult.Success(msg)
}

actual suspend fun submitStudentQuizAttempt(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    answers: Map<String, String>,
): KoApiResult<StudentQuizAttemptResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val answerFields = linkedMapOf<String, KoJson>()
    answers.forEach { (k, v) -> answerFields[k] = KoJson.Str(v) }
    val payload = KoJson.Obj(mapOf("answers" to KoJson.Obj(answerFields))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/classes/$classId/posts/$postId/quiz-attempt",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not submit quiz attempt")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val data = root?.obj("data") ?: return@withContext KoApiResult.Failure("Invalid quiz grade response.")
    val breakdown = data.arr("breakdown").filterIsInstance<KoJson.Obj>().map { b ->
        QuizAttemptBreakdownRow(
            id = b.koCleanStr("id").orEmpty(),
            given = b.koCleanStr("given").orEmpty(),
            expected = b.koCleanStr("expected").orEmpty(),
            correct = b.bool("correct", false),
            pointsEarned = b.int("points_earned", 0),
            pointsPossible = b.int("points_possible", 1),
        )
    }
    KoApiResult.Success(
        StudentQuizAttemptResult(
            earnedPoints = data.int("earned_points", 0),
            maxPoints = data.int("max_points", 0),
            correctCount = data.int("correct_count", 0),
            totalQuestions = data.int("total_questions", breakdown.size),
            percent = data.int("percent", 0),
            message = root.koCleanStr("message") ?: "Quiz graded.",
            breakdown = breakdown,
            submission = data.obj("submission")?.let(::parseStudentSubmissionObject),
        ),
    )
}

actual suspend fun fetchStudentLoadChangesAndWaitlists(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentLoadChangeWorkspace> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/enrollments/load-changes",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isClassworkEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Add/Drop & Waitlists endpoint is unavailable on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load enrollment changes")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid load-change payload.")
    val enrolled = data.arr("enrolled_subjects").filterIsInstance<KoJson.Obj>().mapNotNull { s ->
        val id = s.koLong("id") ?: return@mapNotNull null
        StudentEnrolledSubjectLoad(
            id = id,
            subjectId = s.koLong("subject_id") ?: 0L,
            code = s.koCleanStr("code") ?: "Subject",
            title = s.koCleanStr("title").orEmpty(),
            section = s.koCleanStr("section").orEmpty(),
            units = s.koDouble("units") ?: 0.0,
        )
    }
    val available = data.arr("available_subjects").filterIsInstance<KoJson.Obj>().mapNotNull { s ->
        val id = s.koLong("id") ?: return@mapNotNull null
        StudentAvailableSubjectOption(
            id = id,
            code = s.koCleanStr("code") ?: "Subject",
            title = s.koCleanStr("title").orEmpty(),
            units = s.koDouble("units") ?: 0.0,
        )
    }
    val changes = data.arr("load_changes").filterIsInstance<KoJson.Obj>().mapNotNull { lc ->
        val id = lc.koLong("id") ?: return@mapNotNull null
        val added = lc.obj("added_subject")?.koCleanStr("code") ?: lc.koCleanStr("added_subject_code").orEmpty()
        val dropped = lc.obj("dropped_subject")?.koCleanStr("code") ?: lc.koCleanStr("dropped_subject_code").orEmpty()
        val delta = lc.koDouble("tuition_delta") ?: 0.0
        StudentLoadChangeRecord(
            id = id,
            changeType = lc.koCleanStr("change_type")?.uppercase() ?: "SWAP",
            status = lc.koCleanStr("status") ?: "pending",
            reason = lc.koCleanStr("reason").orEmpty(),
            summary = listOfNotNull(
                added.takeIf { it.isNotEmpty() }?.let { "+$it" },
                dropped.takeIf { it.isNotEmpty() }?.let { "-$it" },
            ).joinToString(" / ").ifEmpty { lc.koCleanStr("change_type").orEmpty() },
            tuitionDeltaLabel = if (delta != 0.0) "${if (delta > 0) "+" else ""}₱${"%,.2f".format(java.util.Locale.US, delta)}" else "",
        )
    }
    val waitlists = data.arr("waitlists").filterIsInstance<KoJson.Obj>().mapNotNull { w ->
        val id = w.koLong("id") ?: return@mapNotNull null
        StudentWaitlistItem(
            id = id,
            subjectCode = w.koCleanStr("subject_code") ?: "Subject",
            subjectTitle = w.koCleanStr("subject_title").orEmpty(),
            section = w.koCleanStr("section").orEmpty(),
            status = w.koCleanStr("status") ?: "waiting",
            position = w.int("position", 1),
        )
    }
    KoApiResult.Success(
        StudentLoadChangeWorkspace(
            enrollmentId = data.koLong("enrollment_id"),
            addDropOpen = data.bool("add_drop_open", true),
            addDropDeadlineAt = data.koCleanStr("add_drop_deadline_at"),
            blockingHoldsCount = data.int("blocking_holds_count", 0),
            enrolledSubjects = enrolled,
            availableSubjects = available,
            loadChanges = changes,
            waitlists = waitlists,
        ),
    )
}

actual suspend fun previewStudentLoadChange(
    serverUrl: String,
    bearerToken: String,
    changeType: String,
    addedSubjectId: Long?,
    droppedSubjectEnrollmentId: Long?,
): KoApiResult<StudentLoadChangePreview> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>("change_type" to KoJson.Str(changeType.lowercase()))
    addedSubjectId?.let { fields["added_subject_id"] = KoJson.Num(it.toString()) }
    droppedSubjectEnrollmentId?.let { fields["dropped_subject_enrollment_id"] = KoJson.Num(it.toString()) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/enrollments/load-changes/preview",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not preview load change")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid preview response.")
    KoApiResult.Success(
        StudentLoadChangePreview(
            changeType = data.koCleanStr("change_type") ?: changeType,
            withinWindow = data.bool("within_window", true),
            blockingHoldsCount = data.int("blocking_holds_count", 0),
            unitsDelta = data.int("units_delta", 0),
            tuitionDelta = data.koDouble("tuition_delta") ?: 0.0,
            previousTuitionTotal = data.koDouble("previous_tuition_total") ?: 0.0,
            newTuitionTotal = data.koDouble("new_tuition_total") ?: 0.0,
        ),
    )
}

actual suspend fun submitStudentLoadChange(
    serverUrl: String,
    bearerToken: String,
    changeType: String,
    reason: String,
    addedSubjectId: Long?,
    droppedSubjectEnrollmentId: Long?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "change_type" to KoJson.Str(changeType.lowercase()),
        "reason" to KoJson.Str(reason.trim()),
    )
    addedSubjectId?.let { fields["added_subject_id"] = KoJson.Num(it.toString()) }
    droppedSubjectEnrollmentId?.let { fields["dropped_subject_enrollment_id"] = KoJson.Num(it.toString()) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/enrollments/load-changes",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not submit load change")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Load change request submitted."
    KoApiResult.Success(msg)
}

actual suspend fun fetchStudentGuardianLinks(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<GuardianLinkSummary>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/guardian-links",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load guardian links")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .mapNotNull { g ->
            val id = g.koLong("id") ?: return@mapNotNull null
            GuardianLinkSummary(
                id = id,
                guardianName = g.koCleanStr("guardian_name") ?: "Guardian",
                relationship = g.koCleanStr("relationship") ?: "Guardian",
                active = g.bool("active", true),
                expiresAt = g.koCleanStr("expires_at"),
                lastAccessedAt = g.koCleanStr("last_accessed_at"),
            )
        }
    KoApiResult.Success(list)
}

actual suspend fun createStudentGuardianLink(
    serverUrl: String,
    bearerToken: String,
    guardianName: String,
    relationship: String,
    expiresInDays: Int,
): KoApiResult<CreatedGuardianLink> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val payload = KoJson.Obj(
        mapOf(
            "guardian_name" to KoJson.Str(guardianName.trim()),
            "relationship" to KoJson.Str(relationship.trim().ifEmpty { "Guardian" }),
            "expires_in_days" to KoJson.Num(expiresInDays.coerceIn(1, 365).toString()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/guardian-links",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not create guardian link")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid guardian link response.")
    KoApiResult.Success(
        CreatedGuardianLink(
            id = data.koLong("id") ?: 0L,
            guardianName = data.koCleanStr("guardian_name") ?: guardianName,
            relationship = data.koCleanStr("relationship") ?: relationship,
            token = data.koCleanStr("token").orEmpty(),
            expiresAt = data.koCleanStr("expires_at"),
        ),
    )
}

actual suspend fun revokeStudentGuardianLink(
    serverUrl: String,
    bearerToken: String,
    linkId: Long,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/guardian-links/$linkId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not revoke guardian link")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Guardian link revoked."
    KoApiResult.Success(msg)
}

actual suspend fun fetchGuardianReadOnlySummary(
    serverUrl: String,
    guardianToken: String,
): KoApiResult<GuardianReadOnlySnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val cleanToken = guardianToken.trim()
    if (cleanBase.isEmpty() || cleanToken.isEmpty()) {
        return@withContext KoApiResult.Failure("Guardian access token is required.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/guardian/summary",
        method = "GET",
        extraHeaders = mapOf("X-Guardian-Token" to cleanToken),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Invalid or expired guardian token")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid guardian summary.")
    val st = data.obj("student")
    val att = data.obj("attendance")
    val fin = data.obj("finance")
    val bal = fin?.koDouble("balance")
    val deadlines = data.arr("upcoming_deadlines").filterIsInstance<KoJson.Obj>().mapNotNull { d ->
        val title = d.koCleanStr("title") ?: return@mapNotNull null
        val code = d.koCleanStr("subject_code").orEmpty()
        (if (code.isNotEmpty()) "$code · $title" else title) to (d.koCleanStr("due_at") ?: "")
    }
    KoApiResult.Success(
        GuardianReadOnlySnapshot(
            guardianName = data.koCleanStr("guardian_name") ?: "Guardian",
            relationship = data.koCleanStr("relationship") ?: "Guardian",
            studentName = st?.koCleanStr("full_name") ?: "Student",
            studentNumber = st?.koCleanStr("student_id").orEmpty(),
            program = st?.koCleanStr("program").orEmpty(),
            attendancePercent = (att?.get("attendance_percent") as? KoJson.Num)?.toIntOrNull(),
            present = att?.int("present", 0) ?: 0,
            late = att?.int("late", 0) ?: 0,
            absent = att?.int("absent", 0) ?: 0,
            excused = att?.int("excused", 0) ?: 0,
            balanceLabel = bal?.let { "₱${"%,.2f".format(java.util.Locale.US, it)}" },
            upcomingDeadlines = deadlines,
        ),
    )
}

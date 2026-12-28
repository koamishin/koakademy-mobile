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
    val mimeType = res.contentType?.takeIf { it.isNotBlank() }
        ?: inferMimeTypeFromFileName(fileName)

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
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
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

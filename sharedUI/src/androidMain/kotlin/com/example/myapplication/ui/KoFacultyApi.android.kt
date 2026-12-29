package com.example.myapplication.ui

import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.ClassGradingConfig
import com.example.myapplication.portal.ClassTopic
import com.example.myapplication.portal.ClassworkGradebookMatrix
import com.example.myapplication.portal.FacultyClassPost
import com.example.myapplication.portal.FacultyGradeSaveResult
import com.example.myapplication.portal.FacultyPostSubmissionsPayload
import com.example.myapplication.portal.FacultyPostUpsertRequest
import com.example.myapplication.portal.FacultySubmissionItem
import com.example.myapplication.portal.GradeSyncCommitResult
import com.example.myapplication.portal.GradeSyncPreview
import com.example.myapplication.portal.SubmissionRubricScore
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun saveFacultyEnrollmentGrade(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    enrollmentId: Long,
    components: Map<String, Double?>,
    average: Double?,
    gradeSymbol: String?,
    remarks: String?,
): KoApiResult<FacultyGradeSaveResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = linkedMapOf<String, KoJson>()
    if (components.isNotEmpty()) {
        val compMap = linkedMapOf<String, KoJson>()
        components.forEach { (k, v) ->
            compMap[k] = if (v != null) KoJson.Num(v.toString()) else KoJson.Null
        }
        fields["components"] = KoJson.Obj(compMap)
        // Backward compatibility with legacy prelim_grade/midterm_grade/finals_grade consumers
        components["prelim"]?.let { fields["prelim_grade"] = KoJson.Num(it.toString()) }
        components["midterm"]?.let { fields["midterm_grade"] = KoJson.Num(it.toString()) }
        (components["final"] ?: components["finals"])?.let { fields["finals_grade"] = KoJson.Num(it.toString()) }
    }
    if (average != null) {
        fields["average"] = KoJson.Num(average.toString())
    }
    if (gradeSymbol != null) {
        fields["grade_symbol"] = KoJson.Str(gradeSymbol.trim())
    }
    if (remarks != null) {
        fields["remarks"] = KoJson.Str(remarks.trim())
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/enrollments/$enrollmentId/grades",
        method = "PATCH",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not save grade")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyGradeSaveResponse(res.body, fallbackEnrollmentId = enrollmentId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode saved grade", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun submitFacultyClassGrades(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    term: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = buildMap<String, KoJson> {
        term?.trim()?.takeIf { it.isNotEmpty() }?.let { put("term", KoJson.Str(it)) }
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/grades/submit",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not submit final grades")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = extractApiSuccessMessage(res.body) ?: "Final grades submitted."
    KoApiResult.Success(msg)
}

actual suspend fun fetchFacultyClassPosts(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<List<FacultyClassPost>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Faculty classwork is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load class posts")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyClassPostsResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode class posts", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun createFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    request: FacultyPostUpsertRequest,
    attachments: List<PickedMediaFile>,
): KoApiResult<FacultyClassPost> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = buildPostMultipartFields(request)
    val fileParts = attachments.map { file ->
        MultipartFilePart(
            fieldName = "attachments[]",
            fileName = file.fileName,
            contentType = file.mimeType,
            bytes = file.bytes,
        )
    }
    val res = executeMultiFileMultipartApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts",
        bearerToken = bearerToken,
        fields = fields,
        fileParts = fileParts,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not create post")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyClassPostMutationResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode created post", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun updateFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    request: FacultyPostUpsertRequest,
    attachments: List<PickedMediaFile>,
    existingAttachments: List<ClassAttachment>,
    attachmentsPresent: Boolean,
): KoApiResult<FacultyClassPost> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = buildList {
        add("_method" to "PUT")
        if (attachmentsPresent) {
            add("attachments_present" to "1")
        }
        addAll(buildPostMultipartFields(request, includeEmptyForNulls = true))
        existingAttachments.forEachIndexed { idx, att ->
            add("existing_attachments[$idx][name]" to att.name)
            add("existing_attachments[$idx][url]" to att.url)
            add("existing_attachments[$idx][kind]" to att.kind)
            att.path?.let { add("existing_attachments[$idx][path]" to it) }
        }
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
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId",
        bearerToken = bearerToken,
        fields = fields,
        fileParts = fileParts,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not update post")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyClassPostMutationResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode updated post", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

private fun buildPostMultipartFields(
    request: FacultyPostUpsertRequest,
    includeEmptyForNulls: Boolean = false,
): List<Pair<String, String>> = buildList {
    add("title" to request.title.trim())
    add("content" to request.content.trim())
    val cleanInstruction = request.instruction?.trim()
    if (cleanInstruction != null) {
        add("instruction" to cleanInstruction)
    } else if (includeEmptyForNulls) {
        add("instruction" to "")
    }
    add("type" to request.type.wireValue)
    add("publication_status" to request.publicationStatus)
    val cleanPublishedAt = request.publishedAt?.trim()?.takeIf { it.isNotEmpty() }
    if (cleanPublishedAt != null) {
        add("published_at" to cleanPublishedAt)
    } else if (includeEmptyForNulls && request.publicationStatus != "scheduled") {
        add("published_at" to "")
    }
    val cleanDueDate = request.dueDate?.trim()?.takeIf { it.isNotEmpty() }
    if (cleanDueDate != null) {
        add("due_date" to cleanDueDate)
    } else if (includeEmptyForNulls) {
        add("due_date" to "")
    }
    val cleanDueAt = request.dueAt?.trim()?.takeIf { it.isNotEmpty() }
    if (cleanDueAt != null) {
        add("due_at" to cleanDueAt)
    } else if (includeEmptyForNulls) {
        add("due_at" to "")
    }
    val cleanLatePolicy = request.latePolicy?.trim()?.takeIf { it.isNotEmpty() }
    if (cleanLatePolicy != null) {
        add("late_policy" to cleanLatePolicy)
    } else if (includeEmptyForNulls) {
        add("late_policy" to "")
    }
    add("allow_unsubmit" to if (request.allowUnsubmit) "1" else "0")
    if (request.totalPoints != null) {
        add("total_points" to request.totalPoints.toString())
    } else if (includeEmptyForNulls) {
        add("total_points" to "")
    }
    if (request.topicId != null) {
        add("topic_id" to request.topicId.toString())
    } else if (includeEmptyForNulls) {
        add("topic_id" to "")
    }
    if (request.gradingCategoryId != null) {
        add("grading_category_id" to request.gradingCategoryId.toString())
    } else if (includeEmptyForNulls) {
        add("grading_category_id" to "")
    }
    val cleanTerm = request.termPeriodKey?.trim()?.takeIf { it.isNotEmpty() }
    if (cleanTerm != null) {
        add("term_period_key" to cleanTerm)
    } else if (includeEmptyForNulls) {
        add("term_period_key" to "")
    }
    add("audience_mode" to request.audienceMode)
    request.assignedStudentIds.forEachIndexed { idx, sid ->
        add("assigned_student_ids[$idx]" to sid.toString())
    }
    request.rubric.forEachIndexed { idx, criterion ->
        add("rubric[$idx][title]" to criterion.title)
        criterion.points?.let { add("rubric[$idx][points]" to it.toString()) }
        criterion.description?.let { add("rubric[$idx][description]" to it) }
        criterion.levels.forEachIndexed { lIdx, lvl ->
            add("rubric[$idx][levels][$lIdx][title]" to lvl.title)
            lvl.points?.let { add("rubric[$idx][levels][$lIdx][points]" to it.toString()) }
            lvl.description?.let { add("rubric[$idx][levels][$lIdx][description]" to it) }
        }
    }
    request.targetClassIds.distinct().forEachIndexed { idx, targetCid ->
        add("target_class_ids[$idx]" to targetCid.toString())
    }
    request.quizQuestions.forEachIndexed { idx, q ->
        add("quiz_questions[$idx][id]" to q.id)
        add("quiz_questions[$idx][kind]" to q.kind)
        add("quiz_questions[$idx][prompt]" to q.prompt)
        add("quiz_questions[$idx][points]" to q.points.coerceAtLeast(1).toString())
        q.correctAnswer?.let { add("quiz_questions[$idx][correct_answer]" to it) }
        q.choices.forEachIndexed { cIdx, choice ->
            add("quiz_questions[$idx][choices][$cIdx]" to choice)
        }
    }
}

actual suspend fun deleteFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not delete post")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Post deleted.")
}

actual suspend fun fetchFacultyClassTopics(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<List<ClassTopic>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/topics",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Topics are not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load topics")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyTopicsResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode topics", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun createFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    title: String,
    description: String?,
): KoApiResult<ClassTopic> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>("title" to KoJson.Str(title.trim()))
    description?.trim()?.let { fields["description"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/topics",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not create topic")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyTopicMutationResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode topic", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun updateFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicId: Long,
    title: String,
    description: String?,
    isCollapsed: Boolean?,
): KoApiResult<ClassTopic> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>("title" to KoJson.Str(title.trim()))
    description?.trim()?.let { fields["description"] = KoJson.Str(it) }
    isCollapsed?.let { fields["is_collapsed"] = KoJson.Bool(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/topics/$topicId",
        method = "PUT",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not update topic")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyTopicMutationResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode topic", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun deleteFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicId: Long,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/topics/$topicId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not delete topic")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Topic deleted.")
}

actual suspend fun reorderFacultyClassTopics(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicIds: List<Long>,
): KoApiResult<List<ClassTopic>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val payload = KoJson.Obj(
        mapOf("topic_ids" to KoJson.Arr(topicIds.map { KoJson.Num(it.toString()) })),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/topics/reorder",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not reorder topics")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyTopicsResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode reordered topics", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun fetchFacultyPostSubmissions(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<FacultyPostSubmissionsPayload> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/submissions",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load submissions")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultyPostSubmissionsResponse(res.body, fallbackClassId = classId, fallbackPostId = postId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode submissions", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun gradeFacultySubmission(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    submissionId: Long?,
    studentId: Long?,
    points: Double?,
    feedback: String?,
    isExcused: Boolean,
    rubricScores: List<SubmissionRubricScore>,
): KoApiResult<FacultySubmissionItem> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val fields = linkedMapOf<String, KoJson>()
    if (points != null) {
        fields["points"] = KoJson.Num(points.toString())
    }
    if (feedback != null) {
        fields["feedback"] = KoJson.Str(feedback.trim())
    }
    fields["is_excused"] = KoJson.Bool(isExcused)
    if (studentId != null && studentId > 0L) {
        fields["student_id"] = KoJson.Num(studentId.toString())
    }
    if (rubricScores.isNotEmpty()) {
        val arr = rubricScores.map { score ->
            KoJson.Obj(
                buildMap {
                    put("criterion_index", KoJson.Num(score.criterionIndex.toString()))
                    put("title", KoJson.Str(score.title))
                    put("points", KoJson.Num(score.points.toString()))
                    score.maxPoints?.let { put("max_points", KoJson.Num(it.toString())) }
                    score.levelTitle?.let { put("level_title", KoJson.Str(it)) }
                },
            )
        }
        fields["rubric_scores"] = KoJson.Arr(arr)
    }
    val payload = KoJson.Obj(fields).toJsonText()

    val res = if (submissionId != null && submissionId > 0L) {
        executeApiRequest(
            endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/submissions/$submissionId/grade",
            method = "POST",
            bearerToken = bearerToken,
            jsonBody = payload,
        )
    } else {
        val excuseRes = executeApiRequest(
            endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/submissions/excuse",
            method = "POST",
            bearerToken = bearerToken,
            jsonBody = payload,
        )
        if (excuseRes.code == 404 || excuseRes.code == 405) {
            executeApiRequest(
                endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/submissions/0/grade",
                method = "POST",
                bearerToken = bearerToken,
                jsonBody = payload,
            )
        } else {
            excuseRes
        }
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not grade submission")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseFacultySubmissionMutationResponse(res.body, fallbackPostId = postId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode graded submission", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun fetchFacultyComments(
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
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/comments",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Comments are not enabled on this server.", unsupported = true)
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

actual suspend fun postFacultyComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    body: String,
    visibility: String,
    studentId: Long?,
): KoApiResult<ClassComment> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>(
        "body" to KoJson.Str(body.trim()),
        "visibility" to KoJson.Str(visibility.trim().lowercase().ifEmpty { "class" }),
    )
    studentId?.let { fields["student_id"] = KoJson.Num(it.toString()) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/comments",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not post comment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassCommentMutationResponse(res.body, fallbackClassId = classId, fallbackPostId = postId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode comment", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun deleteFacultyComment(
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
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/comments/$commentId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not delete comment")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(Unit)
}

actual suspend fun fetchFacultyGradingSetup(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<ClassGradingConfig> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/grading-setup",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Grading setup is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load grading setup")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassGradingConfigResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode grading setup", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun updateFacultyGradingSetup(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    config: ClassGradingConfig,
): KoApiResult<ClassGradingConfig> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val categoriesJson = config.categories.mapIndexed { idx, cat ->
        KoJson.Obj(
            buildMap {
                cat.id?.let { put("id", KoJson.Num(it.toString())) }
                put("key", KoJson.Str(cat.key))
                put("label", KoJson.Str(cat.label))
                put("weight", KoJson.Num(cat.weight.toString()))
                put("drop_lowest_count", KoJson.Num(cat.dropLowestCount.toString()))
                put("sort_order", KoJson.Num((cat.sortOrder.takeIf { it >= 0 } ?: idx).toString()))
            },
        )
    }
    val payload = KoJson.Obj(
        buildMap {
            config.presetKey?.let { put("preset_key", KoJson.Str(it)) }
            put("score_entry_mode", KoJson.Str(config.scoreEntryMode.wireValue))
            put("transmutation_enabled", KoJson.Bool(config.transmutationEnabled))
            put("drop_lowest_enabled", KoJson.Bool(config.dropLowestEnabled))
            put("treat_missing_as_zero", KoJson.Bool(config.treatMissingAsZero))
            put("allow_excused", KoJson.Bool(config.allowExcused))
            put("categories", KoJson.Arr(categoriesJson))
        },
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/grading-setup",
        method = "PUT",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not update grading setup")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassGradingConfigResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode grading setup", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun fetchFacultyClassworkGradebook(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<ClassworkGradebookMatrix> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/classwork-gradebook",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Classwork gradebook is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load classwork gradebook")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseClassworkGradebookResponse(res.body, fallbackClassId = classId)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode classwork gradebook", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun previewFacultyGradeSync(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    termPeriodKey: String,
): KoApiResult<GradeSyncPreview> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val encodedKey = URLEncoder.encode(termPeriodKey.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/grades/sync-preview?term_period_key=$encodedKey",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not preview grade sync")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseGradeSyncPreviewResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode sync preview", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun commitFacultyGradeSync(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    termPeriodKey: String,
    enrollmentIds: List<Long>?,
): KoApiResult<GradeSyncCommitResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>(
        "term_period_key" to KoJson.Str(termPeriodKey.trim()),
    )
    if (enrollmentIds != null) {
        fields["enrollment_ids"] = KoJson.Arr(enrollmentIds.map { KoJson.Num(it.toString()) })
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/grades/sync-from-classwork",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not sync proposed grades")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseGradeSyncCommitResponse(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode sync result", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun downloadFacultyClassAttachment(
    serverUrl: String,
    bearerToken: String,
    attachmentUrl: String,
    fallbackFileName: String?,
): KoApiResult<DownloadedClassAttachment> = downloadStudentClassAttachment(
    serverUrl = serverUrl,
    bearerToken = bearerToken,
    attachmentUrl = attachmentUrl,
    fallbackFileName = fallbackFileName,
)

actual suspend fun fetchFacultyAttendanceSessions(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionDate: String?,
    includeRecords: Boolean,
): KoApiResult<List<FacultyAttendanceSessionDto>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val params = buildList {
        if (includeRecords) add("include_records=1")
        sessionDate?.trim()?.takeIf { it.isNotEmpty() }?.let { add("session_date=${java.net.URLEncoder.encode(it, "UTF-8")}") }
    }
    val query = if (params.isNotEmpty()) "?" + params.joinToString("&") else ""
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/attendance/sessions$query",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Attendance sessions API is unavailable on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load attendance sessions")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val sessions = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapNotNull { s ->
        val id = s.koLong("id") ?: return@mapNotNull null
        val recs = s.arr("records").filterIsInstance<KoJson.Obj>().mapNotNull { r ->
            val eid = r.koLong("enrollment_id") ?: return@mapNotNull null
            FacultyAttendanceSessionRecord(
                id = r.koLong("id") ?: 0L,
                enrollmentId = eid,
                studentId = r.koLong("student_id") ?: 0L,
                status = r.koCleanStr("status")?.lowercase() ?: "present",
                remarks = r.koCleanStr("remarks"),
                excuseStatus = r.koCleanStr("excuse_status")?.lowercase() ?: "none",
                excuseReason = r.koCleanStr("excuse_reason"),
                excuseAttachmentName = r.koCleanStr("excuse_attachment_name"),
                excuseAttachmentUrl = r.koCleanStr("excuse_attachment_url"),
            )
        }
        FacultyAttendanceSessionDto(
            id = id,
            sessionDate = s.koCleanStr("session_date").orEmpty(),
            topic = s.koCleanStr("topic"),
            isLocked = s.bool("is_locked", false),
            records = recs,
        )
    }.orEmpty()
    KoApiResult.Success(sessions)
}

actual suspend fun ensureFacultyAttendanceSession(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionDate: String,
    topic: String?,
): KoApiResult<Long> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>(
        "session_date" to KoJson.Str(sessionDate.trim()),
        "find_or_create" to KoJson.Bool(true),
    )
    topic?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["topic"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/attendance/sessions",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not start attendance session")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val id = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")?.koLong("id")
        ?: return@withContext KoApiResult.Failure("Attendance session ID missing in response.")
    KoApiResult.Success(id)
}

actual suspend fun saveFacultyAttendanceRecords(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    records: List<FacultyAttendanceRecordPayload>,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    if (records.isEmpty()) {
        return@withContext KoApiResult.Success("No attendance changes to save.")
    }
    val payload = KoJson.Obj(
        mapOf(
            "records" to KoJson.Arr(
                records.map { r ->
                    val objFields = linkedMapOf<String, KoJson>(
                        "enrollment_id" to KoJson.Num(r.enrollmentId.toString()),
                        "status" to KoJson.Str(r.status.lowercase()),
                    )
                    r.remarks?.trim()?.takeIf { it.isNotEmpty() }?.let { objFields["remarks"] = KoJson.Str(it) }
                    KoJson.Obj(objFields)
                },
            ),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/attendance/sessions/$sessionId/records",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not save attendance records")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Attendance saved."
    KoApiResult.Success(msg)
}

actual suspend fun generateFacultyAttendanceQrToken(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    ttlSeconds: Int,
): KoApiResult<FacultyAttendanceQrToken> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/attendance/sessions/$sessionId/qr-token",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(mapOf("ttl_seconds" to KoJson.Num(ttlSeconds.coerceIn(30, 600).toString()))).toJsonText(),
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("QR roll call is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not generate QR check-in code")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext KoApiResult.Failure("Invalid QR token response.")
    KoApiResult.Success(
        FacultyAttendanceQrToken(
            classId = data.koLong("class_id") ?: classId,
            sessionId = data.koLong("session_id") ?: sessionId,
            code = data.koCleanStr("code").orEmpty(),
            token = data.koCleanStr("token").orEmpty(),
            qrUri = data.koCleanStr("qr_uri").orEmpty(),
            expiresAt = data.koCleanStr("expires_at").orEmpty(),
            ttlSeconds = data.int("ttl_seconds", ttlSeconds),
        ),
    )
}

actual suspend fun runFacultyBulkSubmissionAction(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    action: String,
    defaultScore: Double?,
    penaltyPercent: Double?,
    feedback: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>(
        "action" to KoJson.Str(action),
    )
    defaultScore?.let { fields["default_score"] = KoJson.Num(it.toString()) }
    penaltyPercent?.let { fields["penalty_percent"] = KoJson.Num(it.toString()) }
    feedback?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["feedback"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/posts/$postId/submissions/bulk-action",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Bulk submission actions are not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not apply bulk grading action")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Bulk action applied."
    KoApiResult.Success(msg)
}

actual suspend fun bulkSaveFacultyTermGrades(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    entries: List<FacultyBulkGradeEntry>,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val gradesArr = entries.map { e ->
        val obj = linkedMapOf<String, KoJson>("enrollment_id" to KoJson.Num(e.enrollmentId.toString()))
        e.prelimGrade?.let { obj["prelim_grade"] = KoJson.Num(it.toString()) }
        e.midtermGrade?.let { obj["midterm_grade"] = KoJson.Num(it.toString()) }
        e.finalsGrade?.let { obj["finals_grade"] = KoJson.Num(it.toString()) }
        e.remarks?.trim()?.takeIf { it.isNotEmpty() }?.let { obj["remarks"] = KoJson.Str(it) }
        KoJson.Obj(obj)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/class-enrollments/class/$classId/bulk-grades",
        method = "PATCH",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(mapOf("grades" to KoJson.Arr(gradesArr))).toJsonText(),
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not bulk-update term grades")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Updated ${entries.size} student grades."
    KoApiResult.Success(msg)
}

actual suspend fun cloneFacultyClassBlueprint(
    serverUrl: String,
    bearerToken: String,
    sourceClassId: Long,
    targetClassId: Long,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val payload = KoJson.Obj(
        mapOf("source_class_id" to KoJson.Num(sourceClassId.toString())),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$targetClassId/clone-blueprint",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Term blueprint cloning is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not clone class blueprint")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Blueprint cloned as drafts."
    KoApiResult.Success(msg)
}

actual suspend fun sendFacultyIntervention(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    studentId: Long?,
    enrollmentId: Long?,
    category: String,
    message: String,
    followUpDate: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    if (enrollmentId == null && studentId == null) {
        return@withContext KoApiResult.Failure("Student or enrollment identifier is required.")
    }
    val fields = linkedMapOf<String, KoJson>(
        "category" to KoJson.Str(category.trim().lowercase().ifEmpty { "general" }),
        "message" to KoJson.Str(message.trim()),
    )
    if (enrollmentId != null) {
        fields["enrollment_id"] = KoJson.Num(enrollmentId.toString())
    } else if (studentId != null) {
        fields["student_id"] = KoJson.Num(studentId.toString())
    }
    followUpDate?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["follow_up_date"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/classes/$classId/interventions",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (isFacultyEndpointUnsupported(res)) {
        return@withContext KoApiResult.Failure("Student interventions endpoint is unavailable on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not send check-in")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Check-in sent."
    KoApiResult.Success(msg)
}

actual suspend fun reviewFacultyAttendanceExcuse(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    recordId: Long,
    decision: String,
    note: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val fields = linkedMapOf<String, KoJson>(
        "decision" to KoJson.Str(decision.trim().lowercase()),
    )
    note?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["note"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes/$classId/attendance/sessions/$sessionId/records/$recordId/review-excuse",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not review excuse slip")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.koCleanStr("message") ?: "Excuse updated."
    KoApiResult.Success(msg)
}

private fun isFacultyEndpointUnsupported(res: ApiHttpResponse): Boolean {
    if (res.code == 403 && res.body.isNotBlank()) {
        val obj = parseKoJson(res.body) as? KoJson.Obj
        val code = obj?.str("code") ?: obj?.obj("error")?.str("code")
        if (code.equals("CAPABILITY_DISABLED", ignoreCase = true)) return true
    }
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val code = (parseKoJson(res.body) as? KoJson.Obj)?.str("code")
        return code != "NOT_FOUND"
    }
    return false
}

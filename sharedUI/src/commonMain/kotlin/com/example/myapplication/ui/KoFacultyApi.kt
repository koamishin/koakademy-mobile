package com.example.myapplication.ui

import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.ClassGradingCategory
import com.example.myapplication.portal.ClassGradingConfig
import com.example.myapplication.portal.ClassGradingScoreMode
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.ClassTopic
import com.example.myapplication.portal.ClassworkGradebookCell
import com.example.myapplication.portal.ClassworkGradebookMatrix
import com.example.myapplication.portal.ClassworkGradebookStudentRow
import com.example.myapplication.portal.FacultyClassPost
import com.example.myapplication.portal.FacultyGradeSaveResult
import com.example.myapplication.portal.FacultyPostSubmissionsPayload
import com.example.myapplication.portal.FacultyPostUpsertRequest
import com.example.myapplication.portal.FacultySubmissionItem
import com.example.myapplication.portal.GradeSyncCommitResult
import com.example.myapplication.portal.GradeSyncPreview
import com.example.myapplication.portal.GradeSyncPreviewRow
import com.example.myapplication.portal.MissingSubmissionStudent
import com.example.myapplication.portal.QuizQuestionSpec
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.SubmissionAttempt
import com.example.myapplication.portal.SubmissionRubricScore

/** `PATCH /api/faculty/classes/{classId}/enrollments/{enrollmentId}/grades` */
expect suspend fun saveFacultyEnrollmentGrade(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    enrollmentId: Long,
    components: Map<String, Double?> = emptyMap(),
    average: Double? = null,
    gradeSymbol: String? = null,
    remarks: String? = null,
): KoApiResult<FacultyGradeSaveResult>

/** `POST /api/faculty/classes/{classId}/grades/submit` */
expect suspend fun submitFacultyClassGrades(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    term: String? = null,
): KoApiResult<String>

/** `GET /api/v1/faculty/classes/{classId}/posts` */
expect suspend fun fetchFacultyClassPosts(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<List<FacultyClassPost>>

/** `POST /api/v1/faculty/classes/{classId}/posts` */
expect suspend fun createFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    request: FacultyPostUpsertRequest,
    attachments: List<PickedMediaFile> = emptyList(),
): KoApiResult<FacultyClassPost>

/** `POST /api/v1/faculty/classes/{classId}/posts/{postId}` with `_method=PUT` & `attachments_present=1` multipart. */
expect suspend fun updateFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    request: FacultyPostUpsertRequest,
    attachments: List<PickedMediaFile> = emptyList(),
    existingAttachments: List<ClassAttachment> = emptyList(),
    attachmentsPresent: Boolean = true,
): KoApiResult<FacultyClassPost>

/** `DELETE /api/v1/faculty/classes/{classId}/posts/{postId}` */
expect suspend fun deleteFacultyClassPost(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<String>

/** `GET /api/v1/faculty/classes/{classId}/topics` */
expect suspend fun fetchFacultyClassTopics(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<List<ClassTopic>>

/** `POST /api/v1/faculty/classes/{classId}/topics` */
expect suspend fun createFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    title: String,
    description: String? = null,
): KoApiResult<ClassTopic>

/** `PUT /api/v1/faculty/classes/{classId}/topics/{topicId}` */
expect suspend fun updateFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicId: Long,
    title: String,
    description: String? = null,
    isCollapsed: Boolean? = null,
): KoApiResult<ClassTopic>

/** `DELETE /api/v1/faculty/classes/{classId}/topics/{topicId}` */
expect suspend fun deleteFacultyClassTopic(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicId: Long,
): KoApiResult<String>

/** `POST /api/v1/faculty/classes/{classId}/topics/reorder` */
expect suspend fun reorderFacultyClassTopics(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    topicIds: List<Long>,
): KoApiResult<List<ClassTopic>>

/** `GET /api/v1/faculty/classes/{classId}/posts/{postId}/submissions` (includes `missing_students`). */
expect suspend fun fetchFacultyPostSubmissions(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<FacultyPostSubmissionsPayload>

/** `POST /api/v1/faculty/classes/{classId}/posts/{postId}/submissions/{submissionId}/grade` (or excuse missing). */
expect suspend fun gradeFacultySubmission(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    submissionId: Long? = null,
    studentId: Long? = null,
    points: Double? = null,
    feedback: String? = null,
    isExcused: Boolean = false,
    rubricScores: List<SubmissionRubricScore> = emptyList(),
): KoApiResult<FacultySubmissionItem>

/** `GET /api/v1/faculty/classes/{classId}/posts/{postId}/comments` */
expect suspend fun fetchFacultyComments(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<List<ClassComment>>

/** `POST /api/v1/faculty/classes/{classId}/posts/{postId}/comments` */
expect suspend fun postFacultyComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    body: String,
    visibility: String = "class",
    studentId: Long? = null,
): KoApiResult<ClassComment>

/** `DELETE /api/v1/faculty/classes/{classId}/posts/{postId}/comments/{commentId}` */
expect suspend fun deleteFacultyComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    commentId: Long,
): KoApiResult<Unit>

/** `GET /api/v1/faculty/classes/{classId}/grading-setup` */
expect suspend fun fetchFacultyGradingSetup(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<ClassGradingConfig>

/** `PUT /api/v1/faculty/classes/{classId}/grading-setup` */
expect suspend fun updateFacultyGradingSetup(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    config: ClassGradingConfig,
): KoApiResult<ClassGradingConfig>

/** `GET /api/v1/faculty/classes/{classId}/classwork-gradebook` */
expect suspend fun fetchFacultyClassworkGradebook(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<ClassworkGradebookMatrix>

/** `GET /api/v1/faculty/classes/{classId}/grades/sync-preview?term_period_key=...` */
expect suspend fun previewFacultyGradeSync(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    termPeriodKey: String,
): KoApiResult<GradeSyncPreview>

/** `POST /api/v1/faculty/classes/{classId}/grades/sync-from-classwork` */
expect suspend fun commitFacultyGradeSync(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    termPeriodKey: String,
    enrollmentIds: List<Long>? = null,
): KoApiResult<GradeSyncCommitResult>

/** Bearer-authenticated attachment download for faculty post/submission attachments. */
expect suspend fun downloadFacultyClassAttachment(
    serverUrl: String,
    bearerToken: String,
    attachmentUrl: String,
    fallbackFileName: String? = null,
): KoApiResult<DownloadedClassAttachment>

data class FacultyAttendanceRecordPayload(
    val enrollmentId: Long,
    val status: String, // present | late | absent | excused
    val remarks: String? = null,
)

data class FacultyAttendanceSessionRecord(
    val id: Long = 0L,
    val enrollmentId: Long,
    val studentId: Long,
    val status: String,
    val remarks: String? = null,
    val excuseStatus: String = "none",
    val excuseReason: String? = null,
    val excuseAttachmentName: String? = null,
    val excuseAttachmentUrl: String? = null,
)

data class FacultyAttendanceSessionDto(
    val id: Long,
    val sessionDate: String,
    val topic: String? = null,
    val isLocked: Boolean = false,
    val records: List<FacultyAttendanceSessionRecord> = emptyList(),
)

data class FacultyAttendanceQrToken(
    val classId: Long,
    val sessionId: Long,
    val code: String,
    val token: String,
    val qrUri: String,
    val expiresAt: String,
    val ttlSeconds: Int,
)

data class FacultyBulkGradeEntry(
    val enrollmentId: Long,
    val prelimGrade: Double? = null,
    val midtermGrade: Double? = null,
    val finalsGrade: Double? = null,
    val remarks: String? = null,
)

/** `GET /api/faculty/classes/{classId}/attendance/sessions?include_records=1&session_date=...` */
expect suspend fun fetchFacultyAttendanceSessions(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionDate: String? = null,
    includeRecords: Boolean = true,
): KoApiResult<List<FacultyAttendanceSessionDto>>

/** `POST /api/faculty/classes/{classId}/attendance/sessions` (idempotent via `find_or_create: true`). */
expect suspend fun ensureFacultyAttendanceSession(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionDate: String,
    topic: String? = null,
): KoApiResult<Long>

/** `POST /api/faculty/classes/{classId}/attendance/sessions/{sessionId}/records` */
expect suspend fun saveFacultyAttendanceRecords(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    records: List<FacultyAttendanceRecordPayload>,
): KoApiResult<String>

/** `POST /api/faculty/classes/{classId}/attendance/sessions/{sessionId}/qr-token` */
expect suspend fun generateFacultyAttendanceQrToken(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    ttlSeconds: Int = 120,
): KoApiResult<FacultyAttendanceQrToken>

/** `POST /api/v1/faculty/classes/{classId}/posts/{postId}/submissions/bulk-action` */
expect suspend fun runFacultyBulkSubmissionAction(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    action: String,
    defaultScore: Double? = null,
    penaltyPercent: Double? = null,
    feedback: String? = null,
): KoApiResult<String>

/** `PATCH /api/class-enrollments/class/{classId}/bulk-grades` */
expect suspend fun bulkSaveFacultyTermGrades(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    entries: List<FacultyBulkGradeEntry>,
): KoApiResult<String>

/** `POST /api/v1/faculty/classes/{targetClassId}/clone-blueprint` — copies topics & draft posts from [sourceClassId] into [targetClassId]. */
expect suspend fun cloneFacultyClassBlueprint(
    serverUrl: String,
    bearerToken: String,
    sourceClassId: Long,
    targetClassId: Long,
): KoApiResult<String>

/** `POST /api/v1/faculty/classes/{classId}/interventions` — sends a closed-loop at-risk check-in to an enrolled student. */
expect suspend fun sendFacultyIntervention(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    studentId: Long? = null,
    enrollmentId: Long? = null,
    category: String,
    message: String,
    followUpDate: String? = null,
): KoApiResult<String>

/** `POST /api/faculty/classes/{classId}/attendance/sessions/{sessionId}/records/{recordId}/review-excuse` */
expect suspend fun reviewFacultyAttendanceExcuse(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    recordId: Long,
    decision: String, // approved | rejected
    note: String? = null,
): KoApiResult<String>

internal fun parseFacultyGradeSaveResponse(json: String, fallbackEnrollmentId: Long = 0L): FacultyGradeSaveResult? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val enrollmentId = data.koLong("enrollment_id") ?: data.koLong("id") ?: fallbackEnrollmentId
    val components = linkedMapOf<String, Double?>()
    data.obj("grading_components")?.fields?.forEach { (k, v) ->
        components[k] = when (v) {
            is KoJson.Num -> v.toDoubleOrNull()
            is KoJson.Str -> v.value.trim().toDoubleOrNull()
            else -> null
        }
    }
    data.obj("components")?.fields?.forEach { (k, v) ->
        components[k] = when (v) {
            is KoJson.Num -> v.toDoubleOrNull()
            is KoJson.Str -> v.value.trim().toDoubleOrNull()
            else -> null
        }
    }
    return FacultyGradeSaveResult(
        message = root.koCleanStr("message") ?: "Grade updated.",
        enrollmentId = enrollmentId,
        prelimGrade = data.koDouble("prelim_grade") ?: data.koDouble("prelim"),
        midtermGrade = data.koDouble("midterm_grade") ?: data.koDouble("midterm"),
        finalsGrade = data.koDouble("finals_grade") ?: data.koDouble("finals"),
        totalAverage = data.koDouble("total_average") ?: data.koDouble("average"),
        gradeSymbol = data.koCleanStr("grade_symbol") ?: data.koCleanStr("symbol"),
        gradeOutcome = data.koCleanStr("grade_outcome") ?: data.koCleanStr("outcome"),
        gradeQualityPoints = data.koDouble("grade_quality_points") ?: data.koDouble("quality_points"),
        components = components,
        isFinalized = data.bool("is_finalized", false),
        isVerified = data.bool("is_verified", false),
        remarks = data.koCleanStr("remarks"),
    )
}

internal fun parseFacultyClassPostsResponse(json: String, fallbackClassId: Long = 0L): List<FacultyClassPost>? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val rawList = when (val d = root["data"]) {
        is KoJson.Arr -> d.items
        is KoJson.Obj -> d.arr("posts")
        else -> root.arr("posts")
    }
    return rawList.filterIsInstance<KoJson.Obj>().mapNotNull {
        parseFacultyClassPostObject(it, fallbackClassId = fallbackClassId)
    }
}

internal fun parseFacultyClassPostMutationResponse(json: String, fallbackClassId: Long = 0L): FacultyClassPost? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseFacultyClassPostObject(data, fallbackClassId = fallbackClassId)
}

internal fun parseFacultyClassPostObject(
    obj: KoJson.Obj,
    fallbackClassId: Long = 0L,
): FacultyClassPost? {
    val id = obj.koLong("id") ?: return null
    val assignmentObj = obj.obj("assignment")
    val instruction = assignmentObj?.koCleanStr("instruction") ?: obj.koCleanStr("instruction")
    val audienceMode = assignmentObj?.koCleanStr("audience_mode")
        ?: obj.koCleanStr("audience_mode")
        ?: "all_students"
    val rawAssignedIds = assignmentObj?.arr("assigned_student_ids")?.takeIf { it.isNotEmpty() }
        ?: obj.arr("assigned_student_ids")
    val assignedIds = rawAssignedIds.mapNotNull { node ->
        when (node) {
            is KoJson.Num -> node.raw.trim().toLongOrNull() ?: node.toDoubleOrNull()?.toLong()
            is KoJson.Str -> node.value.trim().toLongOrNull()
            else -> null
        }
    }
    val rawRubric = assignmentObj?.arr("rubric")?.takeIf { it.isNotEmpty() } ?: obj.arr("rubric")
    val rubric = rawRubric.filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricCriterion)
    val attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment)
    val type = ClassPostType.fromWire(obj.koCleanStr("type"))
    val effectiveLatePolicy = obj.koCleanStr("effective_late_policy")
        ?: obj.koCleanStr("late_policy")
        ?: "block"

    return FacultyClassPost(
        id = id,
        classId = obj.koLong("class_id") ?: fallbackClassId,
        title = obj.koCleanStr("title") ?: "Untitled post",
        content = obj.koCleanStr("content").orEmpty(),
        instruction = instruction,
        type = type,
        publicationStatus = obj.koCleanStr("publication_status") ?: "published",
        publishedAt = obj.koCleanStr("published_at"),
        dueDate = obj.koCleanStr("due_date"),
        dueAt = obj.koCleanStr("due_at"),
        latePolicy = obj.koCleanStr("late_policy"),
        effectiveLatePolicy = effectiveLatePolicy,
        allowUnsubmit = obj.bool("allow_unsubmit", true),
        totalPoints = obj.koInt("total_points"),
        topicId = obj.koLong("topic_id"),
        topicTitle = obj.koCleanStr("topic_title") ?: obj.obj("topic")?.koCleanStr("title"),
        gradingCategoryId = obj.koLong("grading_category_id"),
        gradingCategoryLabel = obj.koCleanStr("grading_category_label")
            ?: obj.obj("grading_category")?.koCleanStr("label"),
        termPeriodKey = obj.koCleanStr("term_period_key"),
        audienceMode = audienceMode,
        assignedStudentIds = assignedIds,
        rubric = rubric,
        quizQuestions = obj.arr("quiz_questions").filterIsInstance<KoJson.Obj>().mapIndexedNotNull { idx, q ->
            val prompt = q.koCleanStr("prompt") ?: return@mapIndexedNotNull null
            QuizQuestionSpec(
                id = q.koCleanStr("id") ?: "q${idx + 1}",
                kind = q.koCleanStr("kind") ?: "multiple_choice",
                prompt = prompt,
                choices = q.arr("choices").mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } },
                points = q.int("points", 1).coerceAtLeast(1),
                correctAnswer = q.koCleanStr("correct_answer"),
            )
        },
        attachments = attachments,
        submissionsCount = obj.int("submissions_count", 0).coerceAtLeast(0),
        gradedCount = obj.int("graded_count", 0).coerceAtLeast(0),
        commentsCount = obj.int("comments_count", 0).coerceAtLeast(0),
        createdAt = obj.koCleanStr("created_at"),
    )
}

internal fun parseFacultyTopicsResponse(json: String, fallbackClassId: Long = 0L): List<ClassTopic>? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val raw = when (val d = root["data"]) {
        is KoJson.Arr -> d.items
        is KoJson.Obj -> d.arr("topics")
        else -> root.arr("topics")
    }
    return raw.filterIsInstance<KoJson.Obj>().mapNotNull {
        parseClassTopicObject(it, fallbackClassId = fallbackClassId)
    }
}

internal fun parseFacultyTopicMutationResponse(json: String, fallbackClassId: Long = 0L): ClassTopic? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseClassTopicObject(data, fallbackClassId = fallbackClassId)
}

internal fun parseFacultyPostSubmissionsResponse(
    json: String,
    fallbackClassId: Long = 0L,
    fallbackPostId: Long = 0L,
): FacultyPostSubmissionsPayload? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val dataNode = root["data"]
    val dataObj = dataNode as? KoJson.Obj
    val metaObj = root.obj("meta")
    val postObj = dataObj?.obj("post") ?: root.obj("post")
    val post = postObj?.let { parseFacultyClassPostObject(it, fallbackClassId = fallbackClassId) }

    val rawSubmissions = when {
        dataNode is KoJson.Arr -> dataNode.items
        dataObj != null -> dataObj.arr("submissions").takeIf { it.isNotEmpty() } ?: dataObj.arr("items")
        else -> root.arr("submissions")
    }
    val submissions = rawSubmissions.filterIsInstance<KoJson.Obj>().mapNotNull {
        parseFacultySubmissionObject(it, fallbackPostId = post?.id ?: fallbackPostId)
    }

    val rawMissing = dataObj?.arr("missing_students")?.takeIf { it.isNotEmpty() }
        ?: metaObj?.arr("missing_students")?.takeIf { it.isNotEmpty() }
        ?: root.arr("missing_students")
    val missing = rawMissing.filterIsInstance<KoJson.Obj>().mapNotNull { m ->
        val studentId = m.koLong("student_id") ?: m.koLong("id") ?: return@mapNotNull null
        MissingSubmissionStudent(
            studentId = studentId,
            studentNumber = m.koCleanStr("student_number") ?: m.koCleanStr("student_id_number").orEmpty(),
            studentName = m.koCleanStr("student_name") ?: m.koCleanStr("full_name") ?: "Student",
            enrollmentId = m.koLong("enrollment_id"),
        )
    }

    return FacultyPostSubmissionsPayload(
        post = post,
        submissions = submissions,
        missingStudents = missing,
    )
}

internal fun parseFacultySubmissionMutationResponse(
    json: String,
    fallbackPostId: Long = 0L,
): FacultySubmissionItem? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseFacultySubmissionObject(data, fallbackPostId = fallbackPostId)
}

internal fun parseFacultySubmissionObject(
    obj: KoJson.Obj,
    fallbackPostId: Long = 0L,
): FacultySubmissionItem? {
    val id = obj.koLong("id") ?: return null
    val studentObj = obj.obj("student")
    val studentId = obj.koLong("student_id") ?: studentObj?.koLong("id") ?: 0L
    val studentName = obj.koCleanStr("student_name")
        ?: studentObj?.koCleanStr("full_name")
        ?: studentObj?.koCleanStr("name")
        ?: "Student"
    val studentNumber = obj.koCleanStr("student_number")
        ?: studentObj?.koCleanStr("student_id")
        ?: studentObj?.koCleanStr("student_id_number")
        ?: ""
    return FacultySubmissionItem(
        id = id,
        postId = obj.koLong("class_post_id") ?: obj.koLong("post_id") ?: fallbackPostId,
        studentId = studentId,
        studentNumber = studentNumber,
        studentName = studentName,
        content = obj.koCleanStr("content"),
        status = StudentSubmissionStatus.fromWire(obj.koCleanStr("status")),
        isLate = obj.bool("is_late", false),
        isExcused = obj.bool("is_excused", false),
        points = obj.koDouble("points"),
        feedback = obj.koCleanStr("feedback"),
        attemptNumber = obj.int("attempt_number", 1).coerceAtLeast(1),
        rubricScores = obj.arr("rubric_scores").filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricScoreObject),
        attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment),
        attempts = obj.arr("attempts").filterIsInstance<KoJson.Obj>().mapNotNull(::parseSubmissionAttemptObject),
        submittedAt = obj.koCleanStr("submitted_at"),
        gradedAt = obj.koCleanStr("graded_at"),
    )
}

internal fun parseClassGradingConfigResponse(json: String): ClassGradingConfig? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val configObj = data.obj("config") ?: data
    val rawCategories = data.arr("categories").takeIf { it.isNotEmpty() } ?: configObj.arr("categories")
    val categories = rawCategories.filterIsInstance<KoJson.Obj>().mapIndexedNotNull { idx, c ->
        val label = c.koCleanStr("label") ?: return@mapIndexedNotNull null
        val key = c.koCleanStr("key") ?: label.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        ClassGradingCategory(
            id = c.koLong("id"),
            key = key,
            label = label,
            weight = c.koDouble("weight") ?: 0.0,
            dropLowestCount = c.int("drop_lowest_count", 0).coerceAtLeast(0),
            sortOrder = c.int("sort_order", idx),
        )
    }
    return ClassGradingConfig(
        presetKey = configObj.koCleanStr("preset_key"),
        scoreEntryMode = ClassGradingScoreMode.fromWire(configObj.koCleanStr("score_entry_mode")),
        transmutationEnabled = configObj.bool("transmutation_enabled", false),
        dropLowestEnabled = configObj.bool("drop_lowest_enabled", false),
        treatMissingAsZero = configObj.bool("treat_missing_as_zero", false),
        allowExcused = configObj.bool("allow_excused", true),
        categories = categories,
    )
}

internal fun parseClassworkGradebookResponse(json: String, fallbackClassId: Long = 0L): ClassworkGradebookMatrix? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val configObj = data.obj("config") ?: data.obj("grading_setup")
    val config = if (configObj != null) {
        parseClassGradingConfigResponse(KoJson.Obj(mapOf("data" to configObj)).toJsonText()) ?: ClassGradingConfig()
    } else {
        ClassGradingConfig()
    }
    val posts = data.arr("posts").filterIsInstance<KoJson.Obj>().mapNotNull {
        parseFacultyClassPostObject(it, fallbackClassId = fallbackClassId)
    }
    val students = data.arr("students").filterIsInstance<KoJson.Obj>().mapNotNull { s ->
        val enrollmentId = s.koLong("enrollment_id") ?: s.koLong("id") ?: return@mapNotNull null
        val studentId = s.koLong("student_id") ?: enrollmentId
        val cellsMap = linkedMapOf<Long, ClassworkGradebookCell>()
        when (val rawCells = s["cells"]) {
            is KoJson.Obj -> rawCells.fields.forEach { (k, v) ->
                val postId = k.toLongOrNull() ?: return@forEach
                val cellObj = v as? KoJson.Obj ?: return@forEach
                cellsMap[postId] = ClassworkGradebookCell(
                    postId = postId,
                    score = cellObj.koDouble("score") ?: cellObj.koDouble("points"),
                    percentage = cellObj.koDouble("percentage"),
                    status = cellObj.koCleanStr("status") ?: "missing",
                    isLate = cellObj.bool("is_late", false),
                    isExcused = cellObj.bool("is_excused", false),
                )
            }
            is KoJson.Arr -> rawCells.items.filterIsInstance<KoJson.Obj>().forEach { cellObj ->
                val postId = cellObj.koLong("post_id") ?: return@forEach
                cellsMap[postId] = ClassworkGradebookCell(
                    postId = postId,
                    score = cellObj.koDouble("score") ?: cellObj.koDouble("points"),
                    percentage = cellObj.koDouble("percentage"),
                    status = cellObj.koCleanStr("status") ?: "missing",
                    isLate = cellObj.bool("is_late", false),
                    isExcused = cellObj.bool("is_excused", false),
                )
            }
            else -> Unit
        }
        val catAvgs = linkedMapOf<String, Double?>()
        s.obj("category_averages")?.fields?.forEach { (k, v) ->
            catAvgs[k] = when (v) {
                is KoJson.Num -> v.toDoubleOrNull()
                is KoJson.Str -> v.value.trim().toDoubleOrNull()
                else -> null
            }
        }
        ClassworkGradebookStudentRow(
            enrollmentId = enrollmentId,
            studentId = studentId,
            studentNumber = s.koCleanStr("student_number") ?: s.koCleanStr("student_id_number").orEmpty(),
            studentName = s.koCleanStr("student_name") ?: s.koCleanStr("full_name") ?: "Student",
            cells = cellsMap,
            categoryAverages = catAvgs,
            overallPercentage = s.koDouble("overall_percentage"),
            proposedGrade = s.koCleanStr("proposed_grade"),
            proposedNumeric = s.koDouble("proposed_numeric"),
            proposedSymbol = s.koCleanStr("proposed_symbol"),
            proposedOutcome = s.koCleanStr("proposed_outcome"),
        )
    }
    return ClassworkGradebookMatrix(
        classId = data.koLong("class_id") ?: fallbackClassId,
        config = config,
        posts = posts,
        students = students,
    )
}

internal fun parseGradeSyncPreviewResponse(json: String): GradeSyncPreview? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val summaryObj = data.obj("summary")
    val rows = data.arr("rows").filterIsInstance<KoJson.Obj>().mapNotNull { r ->
        val enrollmentId = r.koLong("enrollment_id") ?: return@mapNotNull null
        GradeSyncPreviewRow(
            enrollmentId = enrollmentId,
            studentId = r.koCleanStr("student_id").orEmpty(),
            studentName = r.koCleanStr("student_name") ?: "Student",
            currentTermScore = r.koCleanStr("current_term_score"),
            proposedTermScore = r.koCleanStr("proposed_term_score"),
            proposedSymbol = r.koCleanStr("proposed_symbol"),
            proposedOutcome = r.koCleanStr("proposed_outcome"),
            delta = r.koDouble("delta"),
            isFinalized = r.bool("is_finalized", false),
            isVerified = r.bool("is_verified", false),
            willUpdate = r.bool("will_update", false),
            skipReason = r.koCleanStr("skip_reason"),
        )
    }
    return GradeSyncPreview(
        termPeriodKey = data.koCleanStr("term_period_key") ?: "final",
        termLabel = data.koCleanStr("term_label") ?: "Final",
        isShs = data.bool("is_shs", false),
        canSync = data.bool("can_sync", true),
        rows = rows,
        total = summaryObj?.int("total", rows.size) ?: rows.size,
        willUpdateCount = summaryObj?.int("will_update", rows.count { it.willUpdate }) ?: rows.count { it.willUpdate },
        skippedLockedCount = summaryObj?.int("skipped_locked", rows.count { it.isLocked }) ?: rows.count { it.isLocked },
        unchangedCount = summaryObj?.int("unchanged", 0) ?: 0,
    )
}

internal fun parseGradeSyncCommitResponse(json: String): GradeSyncCommitResult? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return GradeSyncCommitResult(
        message = root.koCleanStr("message") ?: "Proposed grades synced.",
        updatedCount = data.int("updated_count", 0),
        skippedLockedCount = data.int("skipped_locked_count", 0),
    )
}

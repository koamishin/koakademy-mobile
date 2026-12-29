package com.example.myapplication.ui

import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.ClassRubricCriterion
import com.example.myapplication.portal.ClassRubricLevel
import com.example.myapplication.portal.ClassTopic
import com.example.myapplication.portal.QuizQuestionSpec
import com.example.myapplication.portal.StudentClassPost
import com.example.myapplication.portal.StudentClassSummary
import com.example.myapplication.portal.StudentClassWorkspace
import com.example.myapplication.portal.StudentClassesOverview
import com.example.myapplication.portal.StudentClassworkCategorySummary
import com.example.myapplication.portal.StudentClassworkGradeItem
import com.example.myapplication.portal.StudentClassworkGradesSummary
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.StudentSubmission
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.SubmissionAttempt
import com.example.myapplication.portal.SubmissionRubricScore

data class StudentSubmissionMutationResult(
    val message: String,
    val submission: StudentSubmission,
)

data class DownloadedClassAttachment(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DownloadedClassAttachment) return false
        return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

/** `GET /api/v1/student/classes` — lists enrolled classes and upcoming `due_soon` items. */
expect suspend fun fetchStudentClassesOverview(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentClassesOverview>

/** `GET /api/v1/student/classes/{classId}` — loads class metadata and visible posts + `my_submission`. */
expect suspend fun fetchStudentClassWorkspace(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<StudentClassWorkspace>

/** `POST /api/v1/student/classes/{classId}/posts/{postId}/submit` — submits text and/or attachment files. */
expect suspend fun submitStudentAssignment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    content: String?,
    attachments: List<PickedMediaFile> = emptyList(),
): KoApiResult<StudentSubmissionMutationResult>

/** Bearer-authenticated binary download for post or submission attachments. */
expect suspend fun downloadStudentClassAttachment(
    serverUrl: String,
    bearerToken: String,
    attachmentUrl: String,
    fallbackFileName: String? = null,
): KoApiResult<DownloadedClassAttachment>

/** `POST /api/v1/student/classes/{classId}/posts/{postId}/unsubmit` — unsubmits an active submission when allowed. */
expect suspend fun unsubmitSubmission(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<StudentSubmissionMutationResult>

/** `GET /api/v1/student/classes/{classId}/posts/{postId}/comments` — loads class and private comments for the student. */
expect suspend fun fetchComments(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
): KoApiResult<List<ClassComment>>

data class StudentAttendanceSessionRow(
    val recordId: Long? = null,
    val sessionId: Long,
    val sessionDate: String,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val topic: String? = null,
    val status: String, // present | late | absent | excused | no_meeting | unmarked
    val remarks: String? = null,
    val excuseStatus: String = "none", // none | pending | approved | rejected
    val excuseReason: String? = null,
    val excuseAttachmentName: String? = null,
    val excuseReviewNote: String? = null,
)

data class QuizAttemptBreakdownRow(
    val id: String,
    val given: String,
    val expected: String,
    val correct: Boolean,
    val pointsEarned: Int,
    val pointsPossible: Int,
)

data class StudentQuizAttemptResult(
    val earnedPoints: Int,
    val maxPoints: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val percent: Int,
    val message: String,
    val breakdown: List<QuizAttemptBreakdownRow> = emptyList(),
    val submission: StudentSubmission? = null,
)

data class StudentEnrolledSubjectLoad(
    val id: Long,
    val subjectId: Long,
    val code: String,
    val title: String,
    val section: String,
    val units: Double,
)

data class StudentAvailableSubjectOption(
    val id: Long,
    val code: String,
    val title: String,
    val units: Double,
)

data class StudentLoadChangeRecord(
    val id: Long,
    val changeType: String,
    val status: String,
    val reason: String,
    val summary: String,
    val tuitionDeltaLabel: String = "",
)

data class StudentWaitlistItem(
    val id: Long,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val status: String,
    val position: Int,
)

data class StudentLoadChangeWorkspace(
    val enrollmentId: Long?,
    val addDropOpen: Boolean,
    val addDropDeadlineAt: String? = null,
    val blockingHoldsCount: Int = 0,
    val enrolledSubjects: List<StudentEnrolledSubjectLoad> = emptyList(),
    val availableSubjects: List<StudentAvailableSubjectOption> = emptyList(),
    val loadChanges: List<StudentLoadChangeRecord> = emptyList(),
    val waitlists: List<StudentWaitlistItem> = emptyList(),
)

data class StudentLoadChangePreview(
    val changeType: String,
    val withinWindow: Boolean,
    val blockingHoldsCount: Int,
    val unitsDelta: Int,
    val tuitionDelta: Double,
    val previousTuitionTotal: Double,
    val newTuitionTotal: Double,
)

data class GuardianLinkSummary(
    val id: Long,
    val guardianName: String,
    val relationship: String,
    val active: Boolean,
    val expiresAt: String? = null,
    val lastAccessedAt: String? = null,
)

data class CreatedGuardianLink(
    val id: Long,
    val guardianName: String,
    val relationship: String,
    val token: String,
    val expiresAt: String? = null,
)

data class GuardianReadOnlySnapshot(
    val guardianName: String,
    val relationship: String,
    val studentName: String,
    val studentNumber: String,
    val program: String,
    val attendancePercent: Int?,
    val present: Int,
    val late: Int,
    val absent: Int,
    val excused: Int,
    val balanceLabel: String?,
    val upcomingDeadlines: List<Pair<String, String>>,
)

data class StudentClassAttendanceLog(
    val classId: Long,
    val subjectCode: String,
    val section: String,
    val present: Int,
    val late: Int,
    val absent: Int,
    val excused: Int,
    val totalSessions: Int,
    val attendancePercent: Int?,
    val sessions: List<StudentAttendanceSessionRow>,
)

/** `GET /api/v1/student/classes/{classId}/attendance` — session-by-session student attendance history. */
expect suspend fun fetchStudentClassAttendance(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
): KoApiResult<StudentClassAttendanceLog>

/** `POST /api/v1/student/classes/{classId}/attendance/check-in` — verifies a rotating QR token or 6-digit code. */
expect suspend fun submitStudentQrCheckIn(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    token: String? = null,
    code: String? = null,
    sessionId: Long? = null,
): KoApiResult<String>

/** `POST /api/v1/student/classes/{classId}/attendance/{sessionId}/excuse` — uploads an attendance excuse slip. */
expect suspend fun submitStudentAttendanceExcuse(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    sessionId: Long,
    reason: String,
    attachment: PickedMediaFile? = null,
): KoApiResult<String>

/** `POST /api/v1/student/classes/{classId}/posts/{postId}/quiz-attempt` — auto-grades an interactive quiz. */
expect suspend fun submitStudentQuizAttempt(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    answers: Map<String, String>,
): KoApiResult<StudentQuizAttemptResult>

/** `GET /api/v1/student/enrollments/load-changes` — student Add/Drop/Swap & Waitlist Tracker. */
expect suspend fun fetchStudentLoadChangesAndWaitlists(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentLoadChangeWorkspace>

/** `POST /api/v1/student/enrollments/load-changes/preview` */
expect suspend fun previewStudentLoadChange(
    serverUrl: String,
    bearerToken: String,
    changeType: String,
    addedSubjectId: Long? = null,
    droppedSubjectEnrollmentId: Long? = null,
): KoApiResult<StudentLoadChangePreview>

/** `POST /api/v1/student/enrollments/load-changes` */
expect suspend fun submitStudentLoadChange(
    serverUrl: String,
    bearerToken: String,
    changeType: String,
    reason: String,
    addedSubjectId: Long? = null,
    droppedSubjectEnrollmentId: Long? = null,
): KoApiResult<String>

/** `GET /api/v1/student/guardian-links` */
expect suspend fun fetchStudentGuardianLinks(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<GuardianLinkSummary>>

/** `POST /api/v1/student/guardian-links` */
expect suspend fun createStudentGuardianLink(
    serverUrl: String,
    bearerToken: String,
    guardianName: String,
    relationship: String = "Parent/Guardian",
    expiresInDays: Int = 90,
): KoApiResult<CreatedGuardianLink>

/** `DELETE /api/v1/student/guardian-links/{id}` */
expect suspend fun revokeStudentGuardianLink(
    serverUrl: String,
    bearerToken: String,
    linkId: Long,
): KoApiResult<String>

/** `GET /api/v1/guardian/summary` — read-only companion summary using a revocable guardian token. */
expect suspend fun fetchGuardianReadOnlySummary(
    serverUrl: String,
    guardianToken: String,
): KoApiResult<GuardianReadOnlySnapshot>

/** `POST /api/v1/student/classes/{classId}/posts/{postId}/comments` — posts a class or private comment. */
expect suspend fun postComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    body: String,
    visibility: String = "class",
): KoApiResult<ClassComment>

/** `DELETE /api/v1/student/classes/{classId}/posts/{postId}/comments/{commentId}` — deletes a comment authored by the student. */
expect suspend fun deleteComment(
    serverUrl: String,
    bearerToken: String,
    classId: Long,
    postId: Long,
    commentId: Long,
): KoApiResult<Unit>

internal fun parseStudentDueSoonItem(item: KoJson.Obj): StudentDueSoonItem? {
    val postId = item.koLong("post_id") ?: item.koLong("id") ?: return null
    val classId = item.koLong("class_id") ?: return null
    return StudentDueSoonItem(
        postId = postId,
        classId = classId,
        subjectCode = item.koCleanStr("subject_code") ?: "CLASS",
        section = item.koCleanStr("section").orEmpty(),
        title = item.koCleanStr("title") ?: "Assignment",
        type = ClassPostType.fromWire(item.koCleanStr("type")),
        dueDate = item.koCleanStr("due_date"),
        dueAt = item.koCleanStr("due_at"),
        latePolicy = item.koCleanStr("late_policy"),
        totalPoints = item.koInt("total_points"),
        isOverdue = item.bool("is_overdue", false),
    )
}

internal fun parseStudentClassesOverview(json: String): StudentClassesOverview? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val rawClasses = root.arr("data")
    val rawDueSoon = root.arr("due_soon")

    val classes = rawClasses.filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val id = item.koLong("id") ?: return@mapNotNull null
        StudentClassSummary(
            id = id,
            subjectCode = item.koCleanStr("subject_code") ?: item.koCleanStr("code") ?: "CLASS",
            subjectTitle = item.koCleanStr("subject_title") ?: item.koCleanStr("title") ?: "Enrolled Class",
            section = item.koCleanStr("section").orEmpty(),
            schoolYear = item.koCleanStr("school_year").orEmpty(),
            semester = item.int("semester", 1),
            instructor = item.koCleanStr("instructor") ?: "TBA",
            room = item.koCleanStr("room") ?: "TBA",
            postsCount = item.int("posts_count", 0).coerceAtLeast(0),
            pendingAssignmentsCount = item.int("pending_assignments_count", 0).coerceAtLeast(0),
            nextDueAt = item.koCleanStr("next_due_at"),
            allowLateSubmissions = item.bool("allow_late_submissions", false),
        )
    }

    val dueSoon = rawDueSoon.filterIsInstance<KoJson.Obj>().mapNotNull(::parseStudentDueSoonItem)

    return StudentClassesOverview(classes = classes, dueSoon = dueSoon)
}

internal fun parseStudentClassWorkspace(json: String): StudentClassWorkspace? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val clsObj = data.obj("class") ?: return null
    val classId = clsObj.koLong("id") ?: return null

    val classInfo = StudentClassSummary(
        id = classId,
        subjectCode = clsObj.koCleanStr("subject_code") ?: clsObj.koCleanStr("code") ?: "CLASS",
        subjectTitle = clsObj.koCleanStr("subject_title") ?: clsObj.koCleanStr("title") ?: "Class",
        section = clsObj.koCleanStr("section").orEmpty(),
        schoolYear = clsObj.koCleanStr("school_year").orEmpty(),
        semester = clsObj.int("semester", 1),
        instructor = clsObj.koCleanStr("instructor") ?: "TBA",
        room = clsObj.koCleanStr("room") ?: "TBA",
        allowLateSubmissions = clsObj.bool("allow_late_submissions", false),
    )

    val topics = data.arr("topics").filterIsInstance<KoJson.Obj>().mapNotNull { t ->
        parseClassTopicObject(t, fallbackClassId = classId)
    }
    val posts = data.arr("posts").filterIsInstance<KoJson.Obj>().mapNotNull { postObj ->
        parseStudentClassPostObject(postObj, fallbackClassId = classId)
    }
    val classworkGrades = data.obj("classwork_grades")?.let(::parseStudentClassworkGradesSummary)

    val pendingCount = posts.count { it.type.isSubmittable && it.mySubmission?.isActiveTurnedIn != true }
    return StudentClassWorkspace(
        classInfo = classInfo.copy(
            postsCount = posts.size,
            pendingAssignmentsCount = pendingCount,
        ),
        posts = posts,
        topics = topics,
        classworkGrades = classworkGrades,
    )
}

internal fun parseClassTopicObject(
    obj: KoJson.Obj,
    fallbackClassId: Long = 0L,
): ClassTopic? {
    val id = obj.koLong("id") ?: return null
    val title = obj.koCleanStr("title") ?: return null
    return ClassTopic(
        id = id,
        classId = obj.koLong("class_id") ?: fallbackClassId,
        title = title,
        description = obj.koCleanStr("description"),
        sortOrder = obj.int("sort_order", 0),
        isCollapsed = obj.bool("is_collapsed", false),
    )
}

internal fun parseClassCommentObject(
    obj: KoJson.Obj,
    fallbackClassId: Long = 0L,
    fallbackPostId: Long = 0L,
): ClassComment? {
    val id = obj.koLong("id") ?: return null
    val body = obj.koCleanStr("body") ?: return null
    val userObj = obj.obj("user")
    val authorName = obj.koCleanStr("author_name")
        ?: userObj?.koCleanStr("name")
        ?: "Member"
    val authorRole = obj.koCleanStr("author_role")
        ?: userObj?.koCleanStr("role")
        ?: "student"
    return ClassComment(
        id = id,
        classId = obj.koLong("class_id") ?: fallbackClassId,
        classPostId = obj.koLong("class_post_id") ?: fallbackPostId,
        userId = obj.koLong("user_id") ?: userObj?.koLong("id") ?: 0L,
        authorName = authorName,
        authorRole = authorRole,
        studentId = obj.koLong("student_id"),
        visibility = obj.koCleanStr("visibility") ?: "class",
        body = body,
        canDelete = obj.bool("can_delete", false),
        createdAt = obj.koCleanStr("created_at"),
    )
}

internal fun parseClassCommentsResponse(
    json: String,
    fallbackClassId: Long = 0L,
    fallbackPostId: Long = 0L,
): List<ClassComment>? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val items = root.arr("data")
    return items.filterIsInstance<KoJson.Obj>().mapNotNull {
        parseClassCommentObject(it, fallbackClassId = fallbackClassId, fallbackPostId = fallbackPostId)
    }
}

internal fun parseClassCommentMutationResponse(
    json: String,
    fallbackClassId: Long = 0L,
    fallbackPostId: Long = 0L,
): ClassComment? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseClassCommentObject(data, fallbackClassId = fallbackClassId, fallbackPostId = fallbackPostId)
}

internal fun parseStudentClassworkGradesSummary(obj: KoJson.Obj): StudentClassworkGradesSummary {
    val categories = obj.arr("categories").filterIsInstance<KoJson.Obj>().mapNotNull { c ->
        val label = c.koCleanStr("label") ?: return@mapNotNull null
        StudentClassworkCategorySummary(
            key = c.koCleanStr("key") ?: label.lowercase().replace(' ', '_'),
            label = label,
            weight = c.koDouble("weight") ?: 0.0,
            percentage = c.koDouble("percentage"),
            gradedCount = c.int("graded_count", 0),
            totalCount = c.int("total_count", 0),
        )
    }
    val items = obj.arr("items").filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val postId = item.koLong("post_id") ?: item.koLong("id") ?: return@mapNotNull null
        StudentClassworkGradeItem(
            postId = postId,
            title = item.koCleanStr("title") ?: "Classwork",
            type = ClassPostType.fromWire(item.koCleanStr("type")),
            categoryLabel = item.koCleanStr("category_label") ?: item.koCleanStr("grading_category_label"),
            termPeriodKey = item.koCleanStr("term_period_key"),
            points = item.koDouble("points"),
            totalPoints = item.koDouble("total_points"),
            percentage = item.koDouble("percentage"),
            status = item.koCleanStr("status") ?: "assigned",
            isExcused = item.bool("is_excused", false),
            isLate = item.bool("is_late", false),
        )
    }
    return StudentClassworkGradesSummary(
        enabled = obj.bool("enabled", true),
        overallPercentage = obj.koDouble("overall_percentage"),
        proposedGrade = obj.koCleanStr("proposed_grade"),
        categories = categories,
        items = items,
    )
}

internal fun parseStudentSubmissionResponse(json: String): StudentSubmissionMutationResult? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val subObj = root.obj("data") ?: root
    val submission = parseStudentSubmissionObject(subObj) ?: return null
    val msg = root.koCleanStr("message") ?: "Submission updated."
    return StudentSubmissionMutationResult(message = msg, submission = submission)
}

internal fun parseStudentClassPostObject(
    obj: KoJson.Obj,
    fallbackClassId: Long = 0L,
): StudentClassPost? {
    val id = obj.koLong("id") ?: return null
    val classId = obj.koLong("class_id") ?: fallbackClassId
    val assignmentObj = obj.obj("assignment")
    val instruction = assignmentObj?.koCleanStr("instruction") ?: obj.koCleanStr("instruction")
    val audienceMode = assignmentObj?.koCleanStr("audience_mode")
        ?: obj.koCleanStr("audience_mode")
        ?: "all_students"
    val rawRubric = assignmentObj?.arr("rubric")?.takeIf { it.isNotEmpty() } ?: obj.arr("rubric")
    val rubric = rawRubric.filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricCriterion)
    val attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment)
    val mySubmission = obj.obj("my_submission")?.let(::parseStudentSubmissionObject)
    val type = ClassPostType.fromWire(obj.koCleanStr("type"))
    val effectiveLatePolicy = obj.koCleanStr("effective_late_policy")
        ?: obj.koCleanStr("late_policy")
        ?: "block"
    val isOverdue = obj.bool("is_overdue", false)
    val hasActiveSub = mySubmission?.isActiveTurnedIn == true
    val defaultCanSubmit = type.isSubmittable &&
        !hasActiveSub &&
        (!isOverdue || !effectiveLatePolicy.equals("block", ignoreCase = true))

    return StudentClassPost(
        id = id,
        classId = classId,
        title = obj.koCleanStr("title") ?: "Untitled post",
        content = obj.koCleanStr("content").orEmpty(),
        instruction = instruction,
        type = type,
        publicationStatus = obj.koCleanStr("publication_status") ?: "published",
        publishedAt = obj.koCleanStr("published_at"),
        workflowStatus = obj.koCleanStr("status") ?: "backlog",
        priority = obj.koCleanStr("priority"),
        startDate = obj.koCleanStr("start_date"),
        dueDate = obj.koCleanStr("due_date"),
        dueAt = obj.koCleanStr("due_at"),
        latePolicy = obj.koCleanStr("late_policy"),
        effectiveLatePolicy = effectiveLatePolicy,
        isOverdue = isOverdue,
        canSubmit = obj.bool("can_submit", defaultCanSubmit),
        totalPoints = obj.koInt("total_points"),
        audienceMode = audienceMode,
        rubric = rubric,
        quizQuestions = obj.arr("quiz_questions").filterIsInstance<KoJson.Obj>().mapIndexedNotNull { idx, q ->
            val prompt = q.koCleanStr("prompt") ?: return@mapIndexedNotNull null
            QuizQuestionSpec(
                id = q.koCleanStr("id") ?: "q${idx + 1}",
                kind = q.koCleanStr("kind") ?: "multiple_choice",
                prompt = prompt,
                choices = q.arr("choices").mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } },
                points = q.int("points", 1).coerceAtLeast(1),
            )
        },
        attachments = attachments,
        mySubmission = mySubmission,
        createdAt = obj.koCleanStr("created_at"),
        topicId = obj.koLong("topic_id"),
        topicTitle = obj.koCleanStr("topic_title") ?: obj.obj("topic")?.koCleanStr("title"),
        gradingCategoryId = obj.koLong("grading_category_id"),
        gradingCategoryLabel = obj.koCleanStr("grading_category_label")
            ?: obj.obj("grading_category")?.koCleanStr("label"),
        termPeriodKey = obj.koCleanStr("term_period_key"),
        allowUnsubmit = obj.bool("allow_unsubmit", true),
        commentsCount = obj.int("comments_count", 0).coerceAtLeast(0),
    )
}

internal fun parseRubricScoreObject(obj: KoJson.Obj): SubmissionRubricScore? {
    val pts = obj.koDouble("points") ?: return null
    return SubmissionRubricScore(
        criterionIndex = obj.int("criterion_index", 0),
        title = obj.koCleanStr("title").orEmpty(),
        points = pts,
        maxPoints = obj.koDouble("max_points"),
        levelTitle = obj.koCleanStr("level_title"),
    )
}

internal fun parseSubmissionAttemptObject(obj: KoJson.Obj): SubmissionAttempt? {
    val attemptNum = obj.int("attempt_number", -1).takeIf { it > 0 } ?: return null
    return SubmissionAttempt(
        id = obj.koLong("id") ?: 0L,
        attemptNumber = attemptNum,
        content = obj.koCleanStr("content"),
        attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment),
        status = StudentSubmissionStatus.fromWire(obj.koCleanStr("status")),
        isLate = obj.bool("is_late", false),
        isExcused = obj.bool("is_excused", false),
        points = obj.koDouble("points"),
        feedback = obj.koCleanStr("feedback"),
        rubricScores = obj.arr("rubric_scores").filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricScoreObject),
        submittedAt = obj.koCleanStr("submitted_at"),
        unsubmittedAt = obj.koCleanStr("unsubmitted_at"),
        gradedAt = obj.koCleanStr("graded_at"),
    )
}

internal fun parseStudentSubmissionObject(obj: KoJson.Obj): StudentSubmission? {
    val id = obj.koLong("id") ?: return null
    val attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment)
    return StudentSubmission(
        id = id,
        content = obj.koCleanStr("content"),
        status = StudentSubmissionStatus.fromWire(obj.koCleanStr("status")),
        isLate = obj.bool("is_late", false),
        points = obj.koDouble("points"),
        feedback = obj.koCleanStr("feedback"),
        submittedAt = obj.koCleanStr("submitted_at"),
        gradedAt = obj.koCleanStr("graded_at"),
        attachments = attachments,
        isExcused = obj.bool("is_excused", false),
        attemptNumber = obj.int("attempt_number", 1).coerceAtLeast(1),
        rubricScores = obj.arr("rubric_scores").filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricScoreObject),
        unsubmittedAt = obj.koCleanStr("unsubmitted_at"),
        attempts = obj.arr("attempts").filterIsInstance<KoJson.Obj>().mapNotNull(::parseSubmissionAttemptObject),
    )
}

internal fun parseRubricCriterion(obj: KoJson.Obj): ClassRubricCriterion? {
    val title = obj.koCleanStr("title")
        ?: obj.koCleanStr("criterion")
        ?: obj.koCleanStr("name")
        ?: return null
    val points = obj.koInt("points") ?: obj.koInt("max_points")
    val levels = obj.arr("levels").filterIsInstance<KoJson.Obj>().mapNotNull { lvl ->
        val lvlTitle = lvl.koCleanStr("title") ?: lvl.koCleanStr("label") ?: return@mapNotNull null
        ClassRubricLevel(
            title = lvlTitle,
            points = lvl.koInt("points") ?: lvl.koInt("score"),
            description = lvl.koCleanStr("description"),
        )
    }
    return ClassRubricCriterion(
        title = title,
        points = points,
        description = obj.koCleanStr("description"),
        levels = levels,
    )
}

internal fun parseClassAttachment(node: KoJson): ClassAttachment? = when (node) {
    is KoJson.Str -> {
        val raw = node.value.trim()
        if (raw.isEmpty()) null else {
            val fileName = raw.substringAfterLast('/').ifEmpty { "attachment" }
            ClassAttachment(name = fileName, url = raw, kind = "file", path = raw)
        }
    }
    is KoJson.Obj -> {
        val path = node.koCleanStr("path")
        val url = node.koCleanStr("url") ?: path ?: return null
        val kind = node.koCleanStr("kind") ?: if (path.isNullOrBlank() && !url.contains("/attachments/")) "link" else "file"
        val name = node.koCleanStr("name")
            ?: path?.substringAfterLast('/')
            ?: url.substringAfterLast('/').substringBefore('?').ifEmpty { "Attachment" }
        ClassAttachment(
            name = name,
            url = url,
            kind = kind,
            path = path,
        )
    }
    else -> null
}

internal fun KoJson.Obj.koCleanStr(key: String): String? =
    str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

internal fun KoJson.Obj.koLong(key: String): Long? =
    when (val v = this[key]) {
        is KoJson.Num -> v.raw.trim().toLongOrNull() ?: v.toDoubleOrNull()?.toLong()
        is KoJson.Str -> v.value.trim().toLongOrNull()
        else -> null
    }

internal fun KoJson.Obj.koInt(key: String): Int? =
    when (val v = this[key]) {
        is KoJson.Num -> v.toIntOrNull()
        is KoJson.Str -> v.value.trim().toIntOrNull()
        else -> null
    }

internal fun KoJson.Obj.koDouble(key: String): Double? =
    when (val v = this[key]) {
        is KoJson.Num -> v.toDoubleOrNull()
        is KoJson.Str -> v.value.trim().toDoubleOrNull()
        else -> null
    }

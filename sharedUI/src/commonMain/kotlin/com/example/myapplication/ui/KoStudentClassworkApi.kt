package com.example.myapplication.ui

import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.ClassRubricCriterion
import com.example.myapplication.portal.ClassRubricLevel
import com.example.myapplication.portal.StudentClassPost
import com.example.myapplication.portal.StudentClassSummary
import com.example.myapplication.portal.StudentClassWorkspace
import com.example.myapplication.portal.StudentClassesOverview
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.StudentSubmission
import com.example.myapplication.portal.StudentSubmissionStatus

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

internal fun parseStudentClassesOverview(json: String): StudentClassesOverview? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val rawClasses = root.arr("data")
    val rawDueSoon = root.arr("due_soon")

    val classes = rawClasses.filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val id = item.optLong("id") ?: return@mapNotNull null
        StudentClassSummary(
            id = id,
            subjectCode = item.optCleanStr("subject_code") ?: item.optCleanStr("code") ?: "CLASS",
            subjectTitle = item.optCleanStr("subject_title") ?: item.optCleanStr("title") ?: "Enrolled Class",
            section = item.optCleanStr("section").orEmpty(),
            schoolYear = item.optCleanStr("school_year").orEmpty(),
            semester = item.int("semester", 1),
            instructor = item.optCleanStr("instructor") ?: "TBA",
            room = item.optCleanStr("room") ?: "TBA",
            postsCount = item.int("posts_count", 0).coerceAtLeast(0),
            pendingAssignmentsCount = item.int("pending_assignments_count", 0).coerceAtLeast(0),
            nextDueAt = item.optCleanStr("next_due_at"),
            allowLateSubmissions = item.bool("allow_late_submissions", false),
        )
    }

    val dueSoon = rawDueSoon.filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val postId = item.optLong("post_id") ?: item.optLong("id") ?: return@mapNotNull null
        val classId = item.optLong("class_id") ?: return@mapNotNull null
        StudentDueSoonItem(
            postId = postId,
            classId = classId,
            subjectCode = item.optCleanStr("subject_code") ?: "CLASS",
            section = item.optCleanStr("section").orEmpty(),
            title = item.optCleanStr("title") ?: "Assignment",
            type = ClassPostType.fromWire(item.optCleanStr("type")),
            dueDate = item.optCleanStr("due_date"),
            dueAt = item.optCleanStr("due_at"),
            latePolicy = item.optCleanStr("late_policy"),
            totalPoints = item.optInt("total_points"),
            isOverdue = item.bool("is_overdue", false),
        )
    }

    return StudentClassesOverview(classes = classes, dueSoon = dueSoon)
}

internal fun parseStudentClassWorkspace(json: String): StudentClassWorkspace? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val clsObj = data.obj("class") ?: return null
    val classId = clsObj.optLong("id") ?: return null

    val classInfo = StudentClassSummary(
        id = classId,
        subjectCode = clsObj.optCleanStr("subject_code") ?: clsObj.optCleanStr("code") ?: "CLASS",
        subjectTitle = clsObj.optCleanStr("subject_title") ?: clsObj.optCleanStr("title") ?: "Class",
        section = clsObj.optCleanStr("section").orEmpty(),
        schoolYear = clsObj.optCleanStr("school_year").orEmpty(),
        semester = clsObj.int("semester", 1),
        instructor = clsObj.optCleanStr("instructor") ?: "TBA",
        room = clsObj.optCleanStr("room") ?: "TBA",
        allowLateSubmissions = clsObj.bool("allow_late_submissions", false),
    )

    val posts = data.arr("posts").filterIsInstance<KoJson.Obj>().mapNotNull { postObj ->
        parseStudentClassPostObject(postObj, fallbackClassId = classId)
    }

    val pendingCount = posts.count { it.type.isSubmittable && it.mySubmission == null }
    return StudentClassWorkspace(
        classInfo = classInfo.copy(
            postsCount = posts.size,
            pendingAssignmentsCount = pendingCount,
        ),
        posts = posts,
    )
}

internal fun parseStudentSubmissionResponse(json: String): StudentSubmissionMutationResult? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val subObj = root.obj("data") ?: root
    val submission = parseStudentSubmissionObject(subObj) ?: return null
    val msg = root.optCleanStr("message") ?: "Assignment submitted successfully."
    return StudentSubmissionMutationResult(message = msg, submission = submission)
}

internal fun parseStudentClassPostObject(
    obj: KoJson.Obj,
    fallbackClassId: Long = 0L,
): StudentClassPost? {
    val id = obj.optLong("id") ?: return null
    val classId = obj.optLong("class_id") ?: fallbackClassId
    val assignmentObj = obj.obj("assignment")
    val instruction = assignmentObj?.optCleanStr("instruction") ?: obj.optCleanStr("instruction")
    val audienceMode = assignmentObj?.optCleanStr("audience_mode")
        ?: obj.optCleanStr("audience_mode")
        ?: "all_students"
    val rawRubric = assignmentObj?.arr("rubric")?.takeIf { it.isNotEmpty() } ?: obj.arr("rubric")
    val rubric = rawRubric.filterIsInstance<KoJson.Obj>().mapNotNull(::parseRubricCriterion)
    val attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment)
    val mySubmission = obj.obj("my_submission")?.let(::parseStudentSubmissionObject)
    val type = ClassPostType.fromWire(obj.optCleanStr("type"))
    val effectiveLatePolicy = obj.optCleanStr("effective_late_policy")
        ?: obj.optCleanStr("late_policy")
        ?: "block"
    val isOverdue = obj.bool("is_overdue", false)
    val defaultCanSubmit = type.isSubmittable &&
        mySubmission == null &&
        (!isOverdue || !effectiveLatePolicy.equals("block", ignoreCase = true))

    return StudentClassPost(
        id = id,
        classId = classId,
        title = obj.optCleanStr("title") ?: "Untitled post",
        content = obj.optCleanStr("content").orEmpty(),
        instruction = instruction,
        type = type,
        publicationStatus = obj.optCleanStr("publication_status") ?: "published",
        publishedAt = obj.optCleanStr("published_at"),
        workflowStatus = obj.optCleanStr("status") ?: "backlog",
        priority = obj.optCleanStr("priority"),
        startDate = obj.optCleanStr("start_date"),
        dueDate = obj.optCleanStr("due_date"),
        dueAt = obj.optCleanStr("due_at"),
        latePolicy = obj.optCleanStr("late_policy"),
        effectiveLatePolicy = effectiveLatePolicy,
        isOverdue = isOverdue,
        canSubmit = obj.bool("can_submit", defaultCanSubmit),
        totalPoints = obj.optInt("total_points"),
        audienceMode = audienceMode,
        rubric = rubric,
        attachments = attachments,
        mySubmission = mySubmission,
        createdAt = obj.optCleanStr("created_at"),
    )
}

internal fun parseStudentSubmissionObject(obj: KoJson.Obj): StudentSubmission? {
    val id = obj.optLong("id") ?: return null
    val attachments = obj.arr("attachments").mapNotNull(::parseClassAttachment)
    return StudentSubmission(
        id = id,
        content = obj.optCleanStr("content"),
        status = StudentSubmissionStatus.fromWire(obj.optCleanStr("status")),
        isLate = obj.bool("is_late", false),
        points = obj.optInt("points"),
        feedback = obj.optCleanStr("feedback"),
        submittedAt = obj.optCleanStr("submitted_at"),
        gradedAt = obj.optCleanStr("graded_at"),
        attachments = attachments,
    )
}

private fun parseRubricCriterion(obj: KoJson.Obj): ClassRubricCriterion? {
    val title = obj.optCleanStr("title")
        ?: obj.optCleanStr("criterion")
        ?: obj.optCleanStr("name")
        ?: return null
    val points = obj.optInt("points") ?: obj.optInt("max_points")
    val levels = obj.arr("levels").filterIsInstance<KoJson.Obj>().mapNotNull { lvl ->
        val lvlTitle = lvl.optCleanStr("title") ?: lvl.optCleanStr("label") ?: return@mapNotNull null
        ClassRubricLevel(
            title = lvlTitle,
            points = lvl.optInt("points") ?: lvl.optInt("score"),
            description = lvl.optCleanStr("description"),
        )
    }
    return ClassRubricCriterion(
        title = title,
        points = points,
        description = obj.optCleanStr("description"),
        levels = levels,
    )
}

private fun parseClassAttachment(node: KoJson): ClassAttachment? = when (node) {
    is KoJson.Str -> {
        val raw = node.value.trim()
        if (raw.isEmpty()) null else {
            val fileName = raw.substringAfterLast('/').ifEmpty { "attachment" }
            ClassAttachment(name = fileName, url = raw, kind = "file", path = raw)
        }
    }
    is KoJson.Obj -> {
        val path = node.optCleanStr("path")
        val url = node.optCleanStr("url") ?: path ?: return null
        val kind = node.optCleanStr("kind") ?: if (path.isNullOrBlank() && !url.contains("/attachments/")) "link" else "file"
        val name = node.optCleanStr("name")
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

private fun KoJson.Obj.optCleanStr(key: String): String? =
    str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

private fun KoJson.Obj.optLong(key: String): Long? =
    when (val v = this[key]) {
        is KoJson.Num -> v.raw.trim().toLongOrNull() ?: v.toDoubleOrNull()?.toLong()
        is KoJson.Str -> v.value.trim().toLongOrNull()
        else -> null
    }

private fun KoJson.Obj.optInt(key: String): Int? =
    when (val v = this[key]) {
        is KoJson.Num -> v.toIntOrNull()
        is KoJson.Str -> v.value.trim().toIntOrNull()
        else -> null
    }

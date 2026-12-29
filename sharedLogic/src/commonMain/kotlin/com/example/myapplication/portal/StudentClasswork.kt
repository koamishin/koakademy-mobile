package com.example.myapplication.portal

import kotlin.math.round

enum class ClassPostType(val wireValue: String, val label: String) {
    Announcement("announcement", "Announcement"),
    Assignment("assignment", "Assignment"),
    Activity("activity", "Activity"),
    Quiz("quiz", "Quiz"),
    ;

    val isSubmittable: Boolean
        get() = this != Announcement

    companion object {
        fun fromWire(raw: String?): ClassPostType = when (raw?.trim()?.lowercase()) {
            "announcement" -> Announcement
            "activity" -> Activity
            "quiz" -> Quiz
            else -> Assignment
        }
    }
}

enum class StudentSubmissionStatus(val wireValue: String, val label: String) {
    Submitted("submitted", "Turned in"),
    Unsubmitted("unsubmitted", "Unsubmitted"),
    Graded("graded", "Graded"),
    Returned("returned", "Returned"),
    ;

    companion object {
        fun fromWire(raw: String?): StudentSubmissionStatus = when (raw?.trim()?.lowercase()) {
            "unsubmitted" -> Unsubmitted
            "graded" -> Graded
            "returned" -> Returned
            else -> Submitted
        }
    }
}

data class ClassTopic(
    val id: Long,
    val classId: Long = 0L,
    val title: String,
    val description: String? = null,
    val sortOrder: Int = 0,
    val isCollapsed: Boolean = false,
)

data class ClassComment(
    val id: Long,
    val classId: Long = 0L,
    val classPostId: Long,
    val userId: Long = 0L,
    val authorName: String,
    val authorRole: String = "student",
    val studentId: Long? = null,
    val visibility: String = "class",
    val body: String,
    val canDelete: Boolean = false,
    val createdAt: String? = null,
) {
    val isPrivate: Boolean
        get() = visibility.equals("private", ignoreCase = true)
}

data class SubmissionRubricScore(
    val criterionIndex: Int = 0,
    val title: String = "",
    val points: Double = 0.0,
    val maxPoints: Double? = null,
    val levelTitle: String? = null,
)

data class SubmissionAttempt(
    val id: Long = 0L,
    val attemptNumber: Int,
    val content: String? = null,
    val attachments: List<ClassAttachment> = emptyList(),
    val status: StudentSubmissionStatus = StudentSubmissionStatus.Submitted,
    val isLate: Boolean = false,
    val isExcused: Boolean = false,
    val points: Double? = null,
    val feedback: String? = null,
    val rubricScores: List<SubmissionRubricScore> = emptyList(),
    val submittedAt: String? = null,
    val unsubmittedAt: String? = null,
    val gradedAt: String? = null,
)

data class StudentClassworkCategorySummary(
    val key: String,
    val label: String,
    val weight: Double = 0.0,
    val percentage: Double? = null,
    val gradedCount: Int = 0,
    val totalCount: Int = 0,
)

data class StudentClassworkGradeItem(
    val postId: Long,
    val title: String,
    val type: ClassPostType = ClassPostType.Assignment,
    val categoryLabel: String? = null,
    val termPeriodKey: String? = null,
    val points: Double? = null,
    val totalPoints: Double? = null,
    val percentage: Double? = null,
    val status: String = "assigned",
    val isExcused: Boolean = false,
    val isLate: Boolean = false,
)

data class StudentClassworkGradesSummary(
    val enabled: Boolean = true,
    val overallPercentage: Double? = null,
    val proposedGrade: String? = null,
    val categories: List<StudentClassworkCategorySummary> = emptyList(),
    val items: List<StudentClassworkGradeItem> = emptyList(),
)

data class ClassAttachment(
    val name: String,
    val url: String,
    val kind: String = "file",
    val path: String? = null,
) {
    val isLink: Boolean
        get() = kind.equals("link", ignoreCase = true)
}

data class ClassRubricLevel(
    val title: String,
    val points: Int? = null,
    val description: String? = null,
)

data class ClassRubricCriterion(
    val title: String,
    val points: Int? = null,
    val description: String? = null,
    val levels: List<ClassRubricLevel> = emptyList(),
)

internal fun formatCleanClassworkPoints(value: Double): String {
    val rounded2 = round(value * 100.0) / 100.0
    val asLong = rounded2.toLong()
    if (kotlin.math.abs(rounded2 - asLong.toDouble()) < 0.0001) {
        return asLong.toString()
    }
    val text = formatDecimalPlaces(rounded2, 2)
    return text.trimEnd('0').trimEnd('.')
}

data class StudentSubmission(
    val id: Long,
    val content: String? = null,
    val status: StudentSubmissionStatus = StudentSubmissionStatus.Submitted,
    val isLate: Boolean = false,
    val points: Double? = null,
    val feedback: String? = null,
    val submittedAt: String? = null,
    val gradedAt: String? = null,
    val attachments: List<ClassAttachment> = emptyList(),
    val isExcused: Boolean = false,
    val attemptNumber: Int = 1,
    val rubricScores: List<SubmissionRubricScore> = emptyList(),
    val unsubmittedAt: String? = null,
    val attempts: List<SubmissionAttempt> = emptyList(),
) {
    val isGraded: Boolean
        get() = status == StudentSubmissionStatus.Graded || points != null || isExcused

    val isActiveTurnedIn: Boolean
        get() = status == StudentSubmissionStatus.Submitted ||
            status == StudentSubmissionStatus.Graded ||
            status == StudentSubmissionStatus.Returned
}

data class QuizQuestionSpec(
    val id: String,
    val kind: String = "multiple_choice",
    val prompt: String,
    val choices: List<String> = emptyList(),
    val points: Int = 1,
    val correctAnswer: String? = null,
)

data class StudentClassPost(
    val id: Long,
    val classId: Long,
    val title: String,
    val content: String = "",
    val instruction: String? = null,
    val type: ClassPostType = ClassPostType.Assignment,
    val publicationStatus: String = "published",
    val publishedAt: String? = null,
    val workflowStatus: String = "backlog",
    val priority: String? = null,
    val startDate: String? = null,
    val dueDate: String? = null,
    val dueAt: String? = null,
    val latePolicy: String? = null,
    val effectiveLatePolicy: String = "block",
    val isOverdue: Boolean = false,
    val canSubmit: Boolean = false,
    val totalPoints: Int? = null,
    val audienceMode: String = "all_students",
    val rubric: List<ClassRubricCriterion> = emptyList(),
    val quizQuestions: List<QuizQuestionSpec> = emptyList(),
    val attachments: List<ClassAttachment> = emptyList(),
    val mySubmission: StudentSubmission? = null,
    val createdAt: String? = null,
    val topicId: Long? = null,
    val topicTitle: String? = null,
    val gradingCategoryId: Long? = null,
    val gradingCategoryLabel: String? = null,
    val termPeriodKey: String? = null,
    val allowUnsubmit: Boolean = true,
    val commentsCount: Int = 0,
) {
    private val hasActiveSubmission: Boolean
        get() = mySubmission?.isActiveTurnedIn == true

    val isSubmissionBlockedByDeadline: Boolean
        get() = type.isSubmittable && !hasActiveSubmission && isOverdue &&
            effectiveLatePolicy.equals("block", ignoreCase = true)

    val willMarkLateOnSubmit: Boolean
        get() = type.isSubmittable && !hasActiveSubmission && isOverdue &&
            effectiveLatePolicy.equals("mark_late", ignoreCase = true)

    val canUnsubmitNow: Boolean
        get() = type.isSubmittable &&
            allowUnsubmit &&
            mySubmission?.status == StudentSubmissionStatus.Submitted &&
            (!isOverdue || !effectiveLatePolicy.equals("block", ignoreCase = true))

    val plainStatusLabel: String
        get() {
            val sub = mySubmission
            return when {
                sub?.isExcused == true -> "Excused"
                sub?.status == StudentSubmissionStatus.Graded || sub?.points != null -> "Graded"
                sub?.status == StudentSubmissionStatus.Returned -> "Returned"
                sub?.status == StudentSubmissionStatus.Submitted && sub.isLate -> "Late"
                sub?.status == StudentSubmissionStatus.Submitted -> "Turned in"
                isOverdue -> "Missing"
                else -> "Assigned"
            }
        }

    fun scoreLabel(): String? {
        val sub = mySubmission ?: return null
        if (sub.isExcused) return "Excused"
        val pts = sub.points ?: return null
        val formatted = formatCleanClassworkPoints(pts)
        return if (totalPoints != null) "$formatted / $totalPoints" else "$formatted pts"
    }

    fun scoreAndPercentLabel(): String? {
        val sub = mySubmission ?: return null
        if (sub.isExcused) return "Excused"
        val pts = sub.points ?: return null
        val formatted = formatCleanClassworkPoints(pts)
        return if (totalPoints != null && totalPoints > 0) {
            val pct = round((pts / totalPoints.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            "$formatted / $totalPoints · $pct%"
        } else {
            "$formatted pts"
        }
    }
}

data class StudentClassSummary(
    val id: Long,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String = "",
    val schoolYear: String = "",
    val semester: Int = 1,
    val instructor: String = "TBA",
    val room: String = "TBA",
    val postsCount: Int = 0,
    val pendingAssignmentsCount: Int = 0,
    val nextDueAt: String? = null,
    val allowLateSubmissions: Boolean = false,
)

data class StudentDueSoonItem(
    val postId: Long,
    val classId: Long,
    val subjectCode: String,
    val section: String = "",
    val title: String,
    val type: ClassPostType = ClassPostType.Assignment,
    val dueDate: String? = null,
    val dueAt: String? = null,
    val latePolicy: String? = null,
    val totalPoints: Int? = null,
    val isOverdue: Boolean = false,
)

data class StudentClassesOverview(
    val classes: List<StudentClassSummary> = emptyList(),
    val dueSoon: List<StudentDueSoonItem> = emptyList(),
)

data class StudentClassWorkspace(
    val classInfo: StudentClassSummary,
    val posts: List<StudentClassPost> = emptyList(),
    val topics: List<ClassTopic> = emptyList(),
    val classworkGrades: StudentClassworkGradesSummary? = null,
)

fun formatClassworkDueLabel(
    dueAt: String?,
    dueDate: String?,
    isOverdue: Boolean = false,
): String {
    val raw = dueAt?.trim()?.takeIf { it.isNotEmpty() }
        ?: dueDate?.trim()?.takeIf { it.isNotEmpty() }
        ?: return if (isOverdue) "Past due" else "No due date"
    val clean = formatCompactIsoTimestamp(raw)
    return if (isOverdue) "Overdue · $clean" else "Due $clean"
}

fun formatCompactIsoTimestamp(raw: String): String {
    val trimmed = raw.trim()
    val tIdx = trimmed.indexOf('T')
    if (tIdx <= 0) {
        val spaceIdx = trimmed.indexOf(' ')
        return if (spaceIdx > 0 && trimmed.length >= 16) {
            "${trimmed.substring(0, 10)} · ${trimmed.substring(spaceIdx + 1, (spaceIdx + 6).coerceAtMost(trimmed.length))}"
        } else {
            trimmed
        }
    }
    val datePart = trimmed.substring(0, tIdx)
    val timeRaw = trimmed.substring(tIdx + 1)
    val hm = if (timeRaw.length >= 5 && timeRaw[2] == ':') {
        val h24 = timeRaw.substring(0, 2).toIntOrNull()
        val min = timeRaw.substring(3, 5)
        if (h24 != null) {
            val suffix = if (h24 >= 12) "PM" else "AM"
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            "$h12:$min $suffix"
        } else {
            timeRaw.take(5)
        }
    } else {
        ""
    }
    return if (hm.isNotEmpty()) "$datePart · $hm" else datePart
}

object SampleStudentClasswork {

    private val samplePostsByClassId: Map<Long, List<StudentClassPost>> = mapOf(
        1L to listOf(
            StudentClassPost(
                id = 101L,
                classId = 1L,
                title = "Tree Traversal Lab",
                content = "Implement iterative and recursive BFS and DFS traversals for binary search trees and submit your annotated walkthrough.",
                instruction = "Upload a PDF report or source bundle. Cite time and space complexity for each traversal.",
                type = ClassPostType.Assignment,
                publicationStatus = "published",
                dueDate = "2026-12-30",
                dueAt = "2026-12-30T23:59:00+08:00",
                latePolicy = "mark_late",
                effectiveLatePolicy = "mark_late",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 100,
                rubric = listOf(
                    ClassRubricCriterion(
                        title = "Correctness & Edge Cases",
                        points = 60,
                        description = "Handles empty trees, skewed trees, and duplicate keys cleanly.",
                        levels = listOf(
                            ClassRubricLevel("Exemplary", 60, "Passes all traversal and edge-case checks."),
                            ClassRubricLevel("Proficient", 45, "Minor edge-case omission."),
                        ),
                    ),
                    ClassRubricCriterion(
                        title = "Complexity Analysis",
                        points = 40,
                        description = "Accurate Big-O analysis for BFS queue and DFS stack.",
                    ),
                ),
                attachments = listOf(
                    ClassAttachment(
                        name = "Tree_Traversal_Lab_Guide.pdf",
                        url = "https://example.koakademy.test/demo/tree-traversal-guide.pdf",
                        kind = "link",
                    ),
                ),
                createdAt = "2026-12-26T09:00:00+08:00",
            ),
            StudentClassPost(
                id = 102L,
                classId = 1L,
                title = "Linked List Implementation",
                content = "Build a doubly linked list with insert, delete, and reverse iterators.",
                instruction = "Include unit test output screenshots or PDF log.",
                type = ClassPostType.Activity,
                publicationStatus = "published",
                dueDate = "2026-12-22",
                dueAt = "2026-12-22T23:59:00+08:00",
                latePolicy = "block",
                effectiveLatePolicy = "block",
                isOverdue = true,
                canSubmit = false,
                totalPoints = 50,
                mySubmission = StudentSubmission(
                    id = 501L,
                    content = "Submitted doubly linked list implementation with boundary tests for head/tail removal.",
                    status = StudentSubmissionStatus.Graded,
                    isLate = false,
                    points = 47.0,
                    feedback = "Clean pointer handling and thorough edge-case coverage. Minor style note on helper naming.",
                    submittedAt = "2026-12-22T18:40:00+08:00",
                    gradedAt = "2026-12-24T11:15:00+08:00",
                ),
                createdAt = "2026-12-18T08:30:00+08:00",
            ),
            StudentClassPost(
                id = 103L,
                classId = 1L,
                title = "Midterm Review Session",
                content = "We will review recursion trees, AVL rotations, and heapify complexity this Friday in Room 304.",
                type = ClassPostType.Announcement,
                publicationStatus = "published",
                canSubmit = false,
                createdAt = "2026-12-25T10:00:00+08:00",
            ),
            StudentClassPost(
                id = 104L,
                classId = 1L,
                title = "Recursion & Complexity Check-in",
                content = "Short closed-window practice quiz on recurrence relations.",
                type = ClassPostType.Quiz,
                publicationStatus = "published",
                dueDate = "2026-12-20",
                dueAt = "2026-12-20T17:00:00+08:00",
                latePolicy = "block",
                effectiveLatePolicy = "block",
                isOverdue = true,
                canSubmit = false,
                totalPoints = 20,
                createdAt = "2026-12-17T08:00:00+08:00",
            ),
        ),
        2L to listOf(
            StudentClassPost(
                id = 201L,
                classId = 2L,
                title = "OOP Design Quiz",
                content = "Short design exercise on polymorphism, interfaces, and composition over inheritance.",
                type = ClassPostType.Quiz,
                publicationStatus = "published",
                dueDate = "2026-12-31",
                dueAt = "2026-12-31T20:00:00+08:00",
                latePolicy = "mark_late",
                effectiveLatePolicy = "mark_late",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 30,
                createdAt = "2026-12-26T13:00:00+08:00",
            ),
            StudentClassPost(
                id = 202L,
                classId = 2L,
                title = "SOLID Principles Reflection",
                content = "Write a brief reflection on refactoring a tightly coupled class using Dependency Inversion.",
                instruction = "Ungraded formative reflection — submit a paragraph or PDF diagram.",
                type = ClassPostType.Assignment,
                publicationStatus = "published",
                dueDate = "2027-01-03",
                dueAt = "2027-01-03T23:59:00+08:00",
                latePolicy = "allow",
                effectiveLatePolicy = "allow",
                isOverdue = false,
                canSubmit = true,
                totalPoints = null,
                createdAt = "2026-12-27T09:00:00+08:00",
            ),
        ),
        3L to listOf(
            StudentClassPost(
                id = 301L,
                classId = 3L,
                title = "Graph Theory Problem Set",
                content = "Solve problems 1–5 on Eulerian paths, planar graphs, and bipartite matching.",
                type = ClassPostType.Assignment,
                publicationStatus = "published",
                dueDate = "2027-01-02",
                dueAt = "2027-01-02T23:59:00+08:00",
                latePolicy = "mark_late",
                effectiveLatePolicy = "mark_late",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 100,
                createdAt = "2026-12-26T08:00:00+08:00",
            ),
        ),
        4L to listOf(
            StudentClassPost(
                id = 401L,
                classId = 4L,
                title = "Ethics Case Essay",
                content = "Analyze algorithmic transparency in academic decision systems (600–800 words).",
                type = ClassPostType.Assignment,
                publicationStatus = "published",
                dueDate = "2027-01-04",
                dueAt = "2027-01-04T23:59:00+08:00",
                latePolicy = "mark_late",
                effectiveLatePolicy = "mark_late",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 50,
                createdAt = "2026-12-26T10:00:00+08:00",
            ),
        ),
        5L to listOf(
            StudentClassPost(
                id = 501L,
                classId = 5L,
                title = "Talumpati Outline",
                content = "Ipasa ang balangkas ng talumpati tungkol sa responsableng paggamit ng teknolohiya.",
                type = ClassPostType.Activity,
                publicationStatus = "published",
                dueDate = "2027-01-05",
                dueAt = "2027-01-05T17:00:00+08:00",
                latePolicy = "allow",
                effectiveLatePolicy = "allow",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 40,
                createdAt = "2026-12-26T11:00:00+08:00",
            ),
        ),
        6L to listOf(
            StudentClassPost(
                id = 601L,
                classId = 6L,
                title = "Fitness Log Week 12",
                content = "Record your weekly cardio and mobility sessions.",
                type = ClassPostType.Activity,
                publicationStatus = "published",
                dueDate = "2027-01-06",
                dueAt = "2027-01-06T20:00:00+08:00",
                latePolicy = "allow",
                effectiveLatePolicy = "allow",
                isOverdue = false,
                canSubmit = true,
                totalPoints = 25,
                createdAt = "2026-12-26T12:00:00+08:00",
            ),
        ),
    )

    fun sampleOverview(
        portal: StudentPortalData = SampleStudentPortal,
    ): StudentClassesOverview {
        val classes = portal.courses.mapNotNull { course ->
            val cid = course.id ?: return@mapNotNull null
            val posts = samplePostsByClassId[cid].orEmpty()
            val pending = posts.filter { it.type.isSubmittable && it.mySubmission == null }
            val nextDue = pending
                .mapNotNull { it.dueAt ?: it.dueDate }
                .minOrNull()
            StudentClassSummary(
                id = cid,
                subjectCode = course.code,
                subjectTitle = course.title,
                section = portal.section,
                schoolYear = portal.schoolYear,
                semester = portal.semester,
                instructor = course.instructor,
                room = course.sessions.firstOrNull()?.room ?: "TBA",
                postsCount = posts.size,
                pendingAssignmentsCount = pending.size,
                nextDueAt = nextDue,
                allowLateSubmissions = false,
            )
        }
        val coursesById = portal.courses.mapNotNull { c -> c.id?.let { it to c } }.toMap()
        val dueSoon = samplePostsByClassId.values
            .flatten()
            .filter { it.type.isSubmittable && it.mySubmission == null && (it.dueAt != null || it.dueDate != null) }
            .sortedBy { it.dueAt ?: it.dueDate ?: "" }
            .take(10)
            .map { post ->
                val course = coursesById[post.classId]
                StudentDueSoonItem(
                    postId = post.id,
                    classId = post.classId,
                    subjectCode = course?.code ?: "CLASS",
                    section = portal.section,
                    title = post.title,
                    type = post.type,
                    dueDate = post.dueDate,
                    dueAt = post.dueAt,
                    latePolicy = post.latePolicy,
                    totalPoints = post.totalPoints,
                    isOverdue = post.isOverdue,
                )
            }
        return StudentClassesOverview(classes = classes, dueSoon = dueSoon)
    }

    fun sampleWorkspace(
        classId: Long,
        portal: StudentPortalData = SampleStudentPortal,
    ): StudentClassWorkspace {
        val course = portal.courses.firstOrNull { it.id == classId }
        val posts = samplePostsByClassId[classId].orEmpty()
        val pendingCount = posts.count { it.type.isSubmittable && it.mySubmission == null }
        val summary = StudentClassSummary(
            id = classId,
            subjectCode = course?.code ?: "CLASS",
            subjectTitle = course?.title ?: "Class Workspace",
            section = portal.section,
            schoolYear = portal.schoolYear,
            semester = portal.semester,
            instructor = course?.instructor ?: "TBA",
            room = course?.sessions?.firstOrNull()?.room ?: "TBA",
            postsCount = posts.size,
            pendingAssignmentsCount = pendingCount,
            nextDueAt = posts.filter { it.type.isSubmittable && it.mySubmission == null }
                .mapNotNull { it.dueAt ?: it.dueDate }
                .minOrNull(),
        )
        return StudentClassWorkspace(classInfo = summary, posts = posts)
    }
}

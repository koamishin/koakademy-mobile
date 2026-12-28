package com.example.myapplication.portal

import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.server.parseInstitutionManifestJson
import com.example.myapplication.server.saveInstitutionConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudentClassworkTest {

    @Test
    fun lmsClassroomCapabilityFailsClosedInDefaultsAndLegacyManifests() {
        assertFalse(KoCapabilities.LMS_CLASSROOM in DEFAULT_CAPABILITIES)

        val legacySettingsJson = """
            {
              "data": {
                "site_name": "Legacy KoAkademy",
                "library_module_enabled": true
              }
            }
        """.trimIndent()
        val legacyConfig = parseInstitutionManifestJson("https://legacy.school.edu.ph", legacySettingsJson)
        assertFalse(legacyConfig.supports(KoCapabilities.LMS_CLASSROOM))
        assertTrue(legacyConfig.supports("module.library"))

        val explicitWithoutLms = parseInstitutionManifestJson(
            "https://campus.school.edu.ph",
            """
            {
              "api_version": 1,
              "institution": { "name": "Campus A" },
              "capabilities": ["auth.sanctum", "student.schedule", "student.grades", "student.finance"]
            }
            """.trimIndent(),
        )
        assertFalse(explicitWithoutLms.supports(KoCapabilities.LMS_CLASSROOM))

        val explicitWithLms = parseInstitutionManifestJson(
            "https://campus.school.edu.ph",
            """
            {
              "api_version": 1,
              "institution": { "name": "Campus B" },
              "capabilities": ["auth.sanctum", "student.schedule", "lms.classroom"]
            }
            """.trimIndent(),
        )
        assertTrue(explicitWithLms.supports(KoCapabilities.LMS_CLASSROOM))
    }

    @Test
    fun demoPresetsEnableLmsClassroomWhileLockedWhiteLabelAndLocalDevFailClosedUntilSynced() {
        val defaultPreview = InstitutionDirectory.defaultPreview()
        assertTrue(defaultPreview.isDemo)
        assertTrue(defaultPreview.supports(KoCapabilities.LMS_CLASSROOM))

        val stJude = InstitutionDirectory.sampleInstitutions.first { it.name == "St. Jude College" }
        val northbridge = InstitutionDirectory.sampleInstitutions.first { it.name == "Northbridge Institute" }
        val localDev = InstitutionDirectory.sampleInstitutions.first { it.name == "Local Laravel Dev" }

        assertTrue(stJude.supports(KoCapabilities.LMS_CLASSROOM))
        assertTrue(northbridge.supports(KoCapabilities.LMS_CLASSROOM))
        assertFalse(localDev.supports(KoCapabilities.LMS_CLASSROOM))

        val lockedPreview = InstitutionDirectory.defaultPreview(
            WhiteLabelBrand(
                appName = "Locked School",
                shortCode = "LS",
                lockedServerUrl = "https://locked.school.edu.ph",
            ),
        )
        assertFalse(lockedPreview.isDemo)
        assertFalse(lockedPreview.supports(KoCapabilities.LMS_CLASSROOM))

        val prefs = InMemoryAppPreferences()
        prefs.saveInstitutionConfig(stJude)
        assertTrue(prefs.loadInstitutionConfig().supports(KoCapabilities.LMS_CLASSROOM))
    }

    @Test
    fun courseTrailingIdPreservesPositionalConstructorAndMatchesSampleClasswork() {
        val legacyCourse = Course(
            "CS 101",
            "Intro to CS",
            3,
            "Prof. Ada",
            emptyList(),
            "1.50",
            "1.25",
            "1.25",
            98,
        )
        assertNull(legacyCourse.id)
        assertFalse(legacyCourse.excludedFromGwa)

        val sampleIds = SampleStudentPortal.courses.map { it.id }
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L, 6L), sampleIds)

        val overview = SampleStudentClasswork.sampleOverview(SampleStudentPortal)
        assertEquals(sampleIds, overview.classes.map { it.id })
        assertTrue(overview.dueSoon.isNotEmpty())
        assertTrue(overview.dueSoon.all { it.classId in sampleIds.filterNotNull() })

        val cs201Overview = overview.classes.first { it.id == 1L }
        val cs201Workspace = SampleStudentClasswork.sampleWorkspace(1L, SampleStudentPortal)
        assertEquals(cs201Overview.postsCount, cs201Workspace.posts.size)
        assertEquals(cs201Overview.pendingAssignmentsCount, cs201Workspace.classInfo.pendingAssignmentsCount)
        assertEquals(2, cs201Workspace.classInfo.pendingAssignmentsCount)
        assertNotNull(cs201Workspace.posts.firstOrNull { it.totalPoints == 100 })
        val workspace2 = SampleStudentClasswork.sampleWorkspace(2L, SampleStudentPortal)
        assertTrue(workspace2.posts.any { it.totalPoints == null })
    }

    @Test
    fun classworkDomainEnumsAttachmentsAndScoreLabelsHandleEdgeCases() {
        assertEquals(ClassPostType.Announcement, ClassPostType.fromWire(" ANNOUNCEMENT "))
        assertEquals(ClassPostType.Activity, ClassPostType.fromWire("activity"))
        assertEquals(ClassPostType.Quiz, ClassPostType.fromWire("Quiz"))
        assertEquals(ClassPostType.Assignment, ClassPostType.fromWire("unknown"))
        assertEquals(ClassPostType.Assignment, ClassPostType.fromWire(null))

        assertFalse(ClassPostType.Announcement.isSubmittable)
        assertTrue(ClassPostType.Assignment.isSubmittable)
        assertTrue(ClassPostType.Activity.isSubmittable)
        assertTrue(ClassPostType.Quiz.isSubmittable)

        assertEquals(StudentSubmissionStatus.Submitted, StudentSubmissionStatus.fromWire(null))
        assertEquals(StudentSubmissionStatus.Graded, StudentSubmissionStatus.fromWire("graded"))
        assertEquals(StudentSubmissionStatus.Returned, StudentSubmissionStatus.fromWire("RETURNED"))

        val fileAttachment = ClassAttachment(name = "spec.pdf", url = "https://example.test/spec.pdf", kind = "file", path = "class-post-attachments/spec.pdf")
        val linkAttachment = ClassAttachment(name = "Slides", url = "https://example.test/slides", kind = "LINK")
        assertFalse(fileAttachment.isLink)
        assertTrue(linkAttachment.isLink)

        val ungradedSub = StudentSubmission(id = 1L, status = StudentSubmissionStatus.Submitted, points = null)
        assertFalse(ungradedSub.isGraded)

        val gradedWithNullTotal = StudentClassPost(
            id = 10L,
            classId = 1L,
            title = "Reflection",
            type = ClassPostType.Assignment,
            totalPoints = null,
            mySubmission = StudentSubmission(
                id = 20L,
                status = StudentSubmissionStatus.Graded,
                points = 42.0,
                feedback = "Thoughtful synthesis.",
            ),
        )
        assertTrue(gradedWithNullTotal.mySubmission!!.isGraded)
        assertEquals("42 pts", gradedWithNullTotal.scoreLabel())
        assertEquals("42 pts", gradedWithNullTotal.scoreAndPercentLabel())

        val gradedWithTotal = gradedWithNullTotal.copy(totalPoints = 50)
        assertEquals("42 / 50", gradedWithTotal.scoreLabel())
        assertEquals("42 / 50 · 84%", gradedWithTotal.scoreAndPercentLabel())

        val decimalGraded = gradedWithTotal.copy(
            mySubmission = gradedWithNullTotal.mySubmission.copy(points = 47.5),
        )
        assertEquals("47.5 / 50", decimalGraded.scoreLabel())
        assertEquals("47.5 / 50 · 95%", decimalGraded.scoreAndPercentLabel())

        val excusedPost = gradedWithTotal.copy(
            mySubmission = StudentSubmission(
                id = 21L,
                status = StudentSubmissionStatus.Submitted,
                points = null,
                isExcused = true,
            ),
        )
        assertTrue(excusedPost.mySubmission!!.isGraded)
        assertEquals("Excused", excusedPost.scoreLabel())
        assertEquals("Excused", excusedPost.scoreAndPercentLabel())
        assertEquals("Excused", excusedPost.plainStatusLabel)

        val ungradedPost = gradedWithTotal.copy(mySubmission = ungradedSub)
        assertNull(ungradedPost.scoreLabel())
        assertNull(ungradedPost.scoreAndPercentLabel())
    }

    @Test
    fun phase2UnsubmittedStatusUnsubmitEligibilityPlainLabelsAndModelsWork() {
        assertEquals(StudentSubmissionStatus.Unsubmitted, StudentSubmissionStatus.fromWire("UNSUBMITTED"))
        assertFalse(StudentSubmission(id = 1L, status = StudentSubmissionStatus.Unsubmitted).isActiveTurnedIn)
        assertTrue(StudentSubmission(id = 1L, status = StudentSubmissionStatus.Submitted).isActiveTurnedIn)
        assertTrue(StudentSubmission(id = 1L, status = StudentSubmissionStatus.Graded).isActiveTurnedIn)
        assertTrue(StudentSubmission(id = 1L, status = StudentSubmissionStatus.Returned).isActiveTurnedIn)

        val activeBeforeDue = StudentClassPost(
            id = 30L,
            classId = 1L,
            title = "Lab 3",
            type = ClassPostType.Activity,
            effectiveLatePolicy = "block",
            isOverdue = false,
            allowUnsubmit = true,
            mySubmission = StudentSubmission(id = 31L, status = StudentSubmissionStatus.Submitted, isLate = false),
        )
        assertTrue(activeBeforeDue.canUnsubmitNow)
        assertEquals("Turned in", activeBeforeDue.plainStatusLabel)

        assertFalse(activeBeforeDue.copy(allowUnsubmit = false).canUnsubmitNow)
        assertFalse(activeBeforeDue.copy(isOverdue = true, effectiveLatePolicy = "block").canUnsubmitNow)
        assertTrue(activeBeforeDue.copy(isOverdue = true, effectiveLatePolicy = "mark_late").canUnsubmitNow)
        assertFalse(
            activeBeforeDue.copy(
                mySubmission = activeBeforeDue.mySubmission!!.copy(status = StudentSubmissionStatus.Graded, points = 90.0),
            ).canUnsubmitNow,
        )
        assertFalse(
            activeBeforeDue.copy(
                mySubmission = activeBeforeDue.mySubmission.copy(status = StudentSubmissionStatus.Unsubmitted),
            ).canUnsubmitNow,
        )

        val lateSubmitted = activeBeforeDue.copy(
            mySubmission = activeBeforeDue.mySubmission.copy(isLate = true),
        )
        assertEquals("Late", lateSubmitted.plainStatusLabel)
        assertEquals("Missing", activeBeforeDue.copy(mySubmission = null, isOverdue = true).plainStatusLabel)
        assertEquals("Assigned", activeBeforeDue.copy(mySubmission = null, isOverdue = false).plainStatusLabel)
        assertEquals(
            "Returned",
            activeBeforeDue.copy(mySubmission = activeBeforeDue.mySubmission.copy(status = StudentSubmissionStatus.Returned)).plainStatusLabel,
        )

        val topic = ClassTopic(id = 5L, classId = 1L, title = "Week 1: Foundations", sortOrder = 1)
        val publicComment = ClassComment(id = 1L, classPostId = 30L, authorName = "Ada", body = "Clarification?", visibility = "class")
        val privateComment = ClassComment(id = 2L, classPostId = 30L, authorName = "Ada", studentId = 7L, body = "Private note", visibility = "PRIVATE")
        assertFalse(publicComment.isPrivate)
        assertTrue(privateComment.isPrivate)

        val attempt = SubmissionAttempt(attemptNumber = 2, status = StudentSubmissionStatus.Submitted, isLate = true, points = 85.5)
        assertEquals(2, attempt.attemptNumber)
        assertEquals(85.5, attempt.points)

        val gradesSummary = StudentClassworkGradesSummary(
            enabled = true,
            overallPercentage = 91.25,
            proposedGrade = "1.50",
            categories = listOf(StudentClassworkCategorySummary(key = "labs", label = "Labs", weight = 50.0, percentage = 91.25, gradedCount = 2, totalCount = 2)),
            items = listOf(StudentClassworkGradeItem(postId = 30L, title = "Lab 3", points = 45.5, totalPoints = 50.0, percentage = 91.0, status = "graded")),
        )
        assertEquals(1, topic.sortOrder)
        assertEquals("1.50", gradesSummary.proposedGrade)
        assertEquals(1, gradesSummary.items.size)
    }

    @Test
    fun deadlineBlockingLateMarkingAndDueLabelFormattingRespectPolicies() {
        val overdueBlock = StudentClassPost(
            id = 1L,
            classId = 1L,
            title = "Locked Task",
            type = ClassPostType.Assignment,
            effectiveLatePolicy = "block",
            isOverdue = true,
            mySubmission = null,
        )
        assertTrue(overdueBlock.isSubmissionBlockedByDeadline)
        assertFalse(overdueBlock.willMarkLateOnSubmit)

        val overdueMarkLate = overdueBlock.copy(effectiveLatePolicy = "mark_late")
        assertFalse(overdueMarkLate.isSubmissionBlockedByDeadline)
        assertTrue(overdueMarkLate.willMarkLateOnSubmit)

        val overdueAllow = overdueBlock.copy(effectiveLatePolicy = "allow")
        assertFalse(overdueAllow.isSubmissionBlockedByDeadline)
        assertFalse(overdueAllow.willMarkLateOnSubmit)

        val alreadySubmitted = overdueBlock.copy(
            mySubmission = StudentSubmission(id = 99L, status = StudentSubmissionStatus.Submitted),
        )
        assertFalse(alreadySubmitted.isSubmissionBlockedByDeadline)
        assertFalse(alreadySubmitted.willMarkLateOnSubmit)

        val announcementOverdue = overdueBlock.copy(type = ClassPostType.Announcement)
        assertFalse(announcementOverdue.isSubmissionBlockedByDeadline)
        assertFalse(announcementOverdue.willMarkLateOnSubmit)

        assertEquals("No due date", formatClassworkDueLabel(dueAt = null, dueDate = null, isOverdue = false))
        assertEquals("Past due", formatClassworkDueLabel(dueAt = null, dueDate = null, isOverdue = true))
        assertEquals("Due 2026-12-30 · 11:59 PM", formatClassworkDueLabel("2026-12-30T23:59:00+08:00", "2026-12-30", isOverdue = false))
        assertEquals("Overdue · 2026-12-22 · 12:05 AM", formatClassworkDueLabel("2026-12-22T00:05:00Z", null, isOverdue = true))
        assertEquals("2026-12-28 · 14:30", formatCompactIsoTimestamp("2026-12-28 14:30:00"))
    }
}

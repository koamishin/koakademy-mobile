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
                points = 42,
                feedback = "Thoughtful synthesis.",
            ),
        )
        assertTrue(gradedWithNullTotal.mySubmission!!.isGraded)
        assertEquals("42 pts", gradedWithNullTotal.scoreLabel())

        val gradedWithTotal = gradedWithNullTotal.copy(totalPoints = 50)
        assertEquals("42 / 50", gradedWithTotal.scoreLabel())

        val ungradedPost = gradedWithTotal.copy(mySubmission = ungradedSub)
        assertNull(ungradedPost.scoreLabel())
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

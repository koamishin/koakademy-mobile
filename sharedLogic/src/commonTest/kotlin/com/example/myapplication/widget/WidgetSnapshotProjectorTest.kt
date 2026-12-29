package com.example.myapplication.widget

import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.KoCapabilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WidgetSnapshotProjectorTest {

    private val studentAccount = PortalAccount("2024-00123", "Ada Santos", PortalRole.Student, "BSCS")
    private val facultyAccount = PortalAccount("F-2019-004", "Marisol Cruz", PortalRole.Faculty, "CS Dept")
    private val adminAccount = PortalAccount("A-2024-001", "Elena Reyes", PortalRole.Admin, "Security")

    @Test
    fun liveSessionWithoutCacheShowsSyncPendingNeverDemoData() {
        val liveStudentInput = WidgetInputSnapshot(
            institutionName = "DCCP Hub",
            institutionShortCode = "DH",
            account = studentAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            studentData = null,
        )
        val today = WidgetSnapshotProjector.projectToday(liveStudentInput)
        assertTrue(today.isSyncPending)
        assertFalse(today.heroTitle.contains("CS 201"))

        val study = WidgetSnapshotProjector.projectStudentStudy(liveStudentInput, StudentStudyTab.Deadlines)
        assertTrue(study.isSyncPending)
    }

    @Test
    fun studentStudySortsOverdueFirstAndRedactsWhenBiometricLocked() {
        val dueItems = listOf(
            StudentDueSoonItem(
                postId = 201L,
                classId = 2L,
                subjectCode = "CS 210",
                title = "Upcoming Quiz",
                type = ClassPostType.Quiz,
                dueAt = "2026-12-30T17:00:00+08:00",
                isOverdue = false,
            ),
            StudentDueSoonItem(
                postId = 104L,
                classId = 1L,
                subjectCode = "CS 201",
                title = "Overdue Lab",
                type = ClassPostType.Assignment,
                dueAt = "2026-12-20T23:59:00+08:00",
                isOverdue = true,
            ),
        )
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = studentAccount,
            isLiveSession = false,
            biometricLockEnabled = true,
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
            isoDayOfWeek = 3, // Wed
            nowMinutes = 10 * 60 + 20, // Inside CS 201 (10:00–11:00)
            studentData = SampleStudentPortal,
            studentDueSoon = dueItems,
        )

        val study = WidgetSnapshotProjector.projectStudentStudy(input, StudentStudyTab.Deadlines)
        assertEquals(1, study.overdueCount)
        assertEquals(2, study.dueSoonCount)
        assertEquals("Overdue Lab", study.rows.first().title)
        assertEquals("Overdue", study.rows.first().trailingBadge)
        assertTrue(study.heroEyebrow.startsWith("IN CLASS"))
        assertEquals("40m", study.heroStatValue)
        assertEquals("LEFT", study.heroStatUnit)
        assertEquals(6, study.weeklyLoadCounts.size)
        assertEquals(2, study.todayDayIndex)

        // Timetable Next Day toggle switches from Wed -> Thu
        val nextDayTimetable = WidgetSnapshotProjector.projectStudentStudy(
            input = input,
            tab = StudentStudyTab.Timetable,
            showNextDay = true,
        )
        assertTrue(nextDayTimetable.timetableDayLabel.contains("Thu"))
        assertTrue(nextDayTimetable.rows.any { it.title.contains("MATH 102") })

        // Biometric lock redacts GWA, Tuition Balance, and Campus ID number
        val today = WidgetSnapshotProjector.projectToday(input)
        assertEquals("Locked", today.metrics.first { it.label == "GWA" }.value)
        assertEquals("Locked", today.metrics.first { it.label == "Balance" }.value)

        val dock = WidgetSnapshotProjector.projectStudentQuickDock(input)
        assertTrue(dock.isPrivacyLocked)
        assertEquals("••••-••••", dock.idNumber)
    }

    @Test
    fun facultyDeskSortsHighestUngradedWorkloadFirst() {
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = facultyAccount,
            isLiveSession = false,
            biometricLockEnabled = false,
            isoDayOfWeek = 3, // Wed
            nowMinutes = 9 * 60 + 30, // 30m before CS 201 10:00 AM
            facultyData = SampleFacultyPortal,
        )

        // CS 210 has 38-31 = 7 ungraded; CS 201 has 42-38 = 4 ungraded; CS 314 has 27-27 = 0 ungraded
        val desk = WidgetSnapshotProjector.projectFacultyProductivity(input, FacultyProductivityTab.Grading)
        assertEquals(11, desk.totalUngradedCount)
        assertTrue(desk.rows.first().title.startsWith("CS 210"))
        assertEquals("7 left", desk.rows.first().trailingBadge)
        assertTrue(desk.heroEyebrow.contains("UP NEXT"))
        assertEquals(90, desk.overallGradedPercent)
        assertEquals("90%", desk.heroStatValue)
        assertEquals("GRADED", desk.heroStatUnit)
        assertTrue((desk.rows.first().progressFraction ?: 0f) in 0.80f..0.83f)
        assertEquals(6, desk.weeklyLoadCounts.size)
    }

    @Test
    fun restrictedAdminRoleNeverLeaksFinanceOrApprovals() {
        val guardPortal = SampleAdminPortal.copy(
            staffRole = "security_guard",
            permissions = setOf(AdminPermission.VIEW_DASHBOARD, AdminPermission.GATE_VERIFICATION),
        )
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = adminAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            localGateScansToday = 17,
            adminData = guardPortal,
        )

        val ops = WidgetSnapshotProjector.projectAdminOperations(input, AdminOpsTab.Queue)
        assertEquals("Campus Security", ops.deskTitle)
        assertTrue(ops.rows.isEmpty(), "Security guard without MANAGE_APPROVALS must not see approvals")
        assertFalse(ops.metrics.any { it.label == "Collected" || it.label == "Approvals" || it.label == "Tuition Q" })
        assertEquals("17", ops.metrics.first { it.label == "Scans" }.value)
        assertEquals(null, ops.heroGaugeFraction, "Security guard without VIEW_FINANCE must not receive finance gauge")
        assertEquals("17", ops.heroStatValue)
        assertEquals("SCANS", ops.heroStatUnit)

        val dock = WidgetSnapshotProjector.projectAdminQuickDock(input)
        assertTrue(dock.canUseGateScanner)
        assertEquals("17 scans today", dock.gateScansTodayLabel)
        assertFalse(dock.actions.any { it.id == "aq_inbox" || it.id == "aq_tuition" })
    }

    @Test
    fun roleGuardBlocksCrossRoleWidgetRendering() {
        val facultyInput = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = facultyAccount,
            isLiveSession = false,
            biometricLockEnabled = false,
            facultyData = SampleFacultyPortal,
        )
        val studentStudy = WidgetSnapshotProjector.projectStudentStudy(facultyInput, StudentStudyTab.Deadlines)
        assertTrue(studentStudy.isUnavailableForRole)

        val adminOps = WidgetSnapshotProjector.projectAdminOperations(facultyInput, AdminOpsTab.Queue)
        assertTrue(adminOps.isUnavailableForRole)
    }

    @Test
    fun malformedNegativeFacultyEnrolledCountNeverCrashesProjectors() {
        val corruptedFaculty = SampleFacultyPortal.copy(
            sections = SampleFacultyPortal.sections.map { it.copy(enrolled = -5, graded = 2) },
        )
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = facultyAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            facultyData = corruptedFaculty,
        )
        assertEquals(100, ExpressiveWidgetProjector.projectFacultyScheduleQueue(input).overallGradedPercent)
        assertEquals(100, WidgetSnapshotProjector.projectFacultyProductivity(input, FacultyProductivityTab.Grading).overallGradedPercent)
        assertEquals(1f, WidgetSnapshotProjector.projectFacultyQuickDock(input).gradedProgressFraction)
        assertFalse(WidgetSnapshotProjector.projectToday(input).isSyncPending)
    }
}

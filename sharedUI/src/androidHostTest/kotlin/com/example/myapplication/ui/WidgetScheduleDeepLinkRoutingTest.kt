package com.example.myapplication.ui

import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.buildWidgetDeepLinkUri
import com.example.myapplication.portal.parseWidgetDeepLink
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.tabsFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class WidgetScheduleDeepLinkRoutingTest {

    private val studentTabs = tabsFor(
        role = PortalRole.Student,
        institution = InstitutionDirectory.defaultPreview().copy(
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
        ),
    )

    @Test
    fun classCardWithLmsRoutesViaUriToSelectedStudentClassWorkspace() {
        val state = PortalSessionState().apply {
            selectedScheduleDayOverride = ClassDay.Wed
            selectedScheduleCourseCode = "CS 201"
        }
        val uri = buildWidgetDeepLinkUri(PushDeepLinkTarget.StudentClasswork(classId = 42L, postId = null))
        val parsed = assertIs<PushDeepLinkTarget.StudentClasswork>(parseWidgetDeepLink(uri))

        // Mirrors PortalScreen pendingPushTarget handling for StudentClasswork.
        state.selectedFacultyClassId = null
        state.selectedFacultyPostId = null
        state.selectedStudentClassId = parsed.classId
        state.selectedStudentPostId = parsed.postId

        assertEquals(42L, state.selectedStudentClassId)
        assertNull(state.selectedStudentPostId)
    }

    @Test
    fun classCardFallbackRoutesViaUriToStudentScheduleTabWithDayAndCourseDetail() {
        val state = PortalSessionState().apply {
            selectedStudentClassId = 99L
            selectedStudentPostId = 777L
        }
        val uri = buildWidgetDeepLinkUri(
            PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Thu, courseCode = "MATH 102"),
        )
        val parsed = assertIs<PushDeepLinkTarget.StudentScheduleDay>(parseWidgetDeepLink(uri))

        // Mirrors PortalScreen pendingPushTarget handling for StudentScheduleDay.
        state.selectedStudentClassId = null
        state.selectedStudentPostId = null
        state.applyScheduleDeepLink(parsed.day, parsed.courseCode)
        state.selectedTabIndex = studentTabs.indexOf(PortalTab.StudentSchedule)

        assertNull(state.selectedStudentClassId)
        assertNull(state.selectedStudentPostId)
        assertEquals(PortalTab.StudentSchedule, studentTabs[state.selectedTabIndex])
        assertEquals(ClassDay.Thu, state.selectedScheduleDayOverride)
        assertEquals("MATH 102", state.selectedScheduleCourseCode)

        state.consumeScheduleDeepLinkOverride()
        assertNull(state.selectedScheduleDayOverride)
        assertNull(state.selectedScheduleCourseCode)
    }

    @Test
    fun tappingDayTileRoutesViaUriToStudentScheduleDayAndClearsWorkspaceSelection() {
        val state = PortalSessionState().apply {
            selectedStudentClassId = 15L
            selectedStudentPostId = 301L
            selectedScheduleCourseCode = "OLD 101"
        }
        val uri = buildWidgetDeepLinkUri(PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Wed))
        val parsed = assertIs<PushDeepLinkTarget.StudentScheduleDay>(parseWidgetDeepLink(uri))

        state.selectedStudentClassId = null
        state.selectedStudentPostId = null
        state.applyScheduleDeepLink(parsed.day, parsed.courseCode)
        state.selectedTabIndex = studentTabs.indexOf(PortalTab.StudentSchedule)

        assertNull(state.selectedStudentClassId)
        assertNull(state.selectedStudentPostId)
        assertEquals(PortalTab.StudentSchedule, studentTabs[state.selectedTabIndex])
        assertEquals(ClassDay.Wed, state.selectedScheduleDayOverride)
        assertNull(state.selectedScheduleCourseCode)
    }

    @Test
    fun tappingSundayRoutesViaUriToStudentScheduleAndClearsOverrides() {
        val state = PortalSessionState().apply {
            selectedStudentClassId = 15L
            applyScheduleDeepLink(ClassDay.Tue, "GE 105")
        }
        val uri = buildWidgetDeepLinkUri(PushDeepLinkTarget.StudentSchedule)
        assertIs<PushDeepLinkTarget.StudentSchedule>(parseWidgetDeepLink(uri))

        state.selectedStudentClassId = null
        state.selectedStudentPostId = null
        state.consumeScheduleDeepLinkOverride()
        state.selectedTabIndex = studentTabs.indexOf(PortalTab.StudentSchedule)

        assertEquals(PortalTab.StudentSchedule, studentTabs[state.selectedTabIndex])
        assertNull(state.selectedScheduleDayOverride)
        assertNull(state.selectedScheduleCourseCode)
    }

    @Test
    fun studentDueSoonCachePreserves64BitIdsAndDistinguishesEmptyFromMissing() {
        val largePostId = 5_000_000_123L
        val largeClassId = 9_000_000_456L
        val items = listOf(
            StudentDueSoonItem(
                postId = largePostId,
                classId = largeClassId,
                subjectCode = "CS 301",
                section = "BSCS-3A",
                title = "Distributed Systems Lab",
                type = ClassPostType.Assignment,
                dueAt = "2026-12-30T23:59:00+08:00",
                totalPoints = 100,
                isOverdue = false,
            ),
        )
        val json = serializeStudentDueSoonCache(items)
        val parsed = parseCachedStudentDueSoonOrNull(json)
        assertEquals(1, parsed?.size)
        assertEquals(largePostId, parsed?.first()?.postId)
        assertEquals(largeClassId, parsed?.first()?.classId)

        val emptyJson = serializeStudentDueSoonCache(emptyList())
        assertEquals(emptyList(), parseCachedStudentDueSoonOrNull(emptyJson))
        assertNull(parseCachedStudentDueSoonOrNull(null))
        assertNull(parseCachedStudentDueSoonOrNull("   "))
        assertNull(parseCachedStudentDueSoonOrNull("not-json"))
    }
}

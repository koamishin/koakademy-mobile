package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WidgetDeepLinkTest {

    @Test
    fun roundTripsAllWidgetDeepLinkTargetsWithUniqueUris() {
        val targets: List<PushDeepLinkTarget> = listOf(
            PushDeepLinkTarget.OpenCampusId,
            PushDeepLinkTarget.StudentSchedule,
            PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Wed),
            PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Thu, courseCode = "MATH 102"),
            PushDeepLinkTarget.StudentScheduleDay(day = null, courseCode = "CS 201"),
            PushDeepLinkTarget.StudentGrades,
            PushDeepLinkTarget.StudentFinance(openRequestsTab = false),
            PushDeepLinkTarget.StudentFinance(openRequestsTab = true),
            PushDeepLinkTarget.StudentClasswork(),
            PushDeepLinkTarget.StudentClasswork(classId = 42L, postId = 9001L),
            PushDeepLinkTarget.StudentEnrollment,
            PushDeepLinkTarget.StudentDocuments,
            PushDeepLinkTarget.FacultyToday,
            PushDeepLinkTarget.FacultyGrading,
            PushDeepLinkTarget.FacultyClasses(),
            PushDeepLinkTarget.FacultyClasses(sectionCode = "CS 201 · BSCS-2A"),
            PushDeepLinkTarget.AdminInbox(),
            PushDeepLinkTarget.AdminInbox(approvalId = "APR-1042"),
            PushDeepLinkTarget.AdminInbox(ticketId = "TKT-99"),
            PushDeepLinkTarget.AdminTuitionQueue(),
            PushDeepLinkTarget.AdminTuitionQueue(requestId = 204L),
            PushDeepLinkTarget.AdminTool(pageId = "gate_scanner"),
            PushDeepLinkTarget.AdminTool(pageId = "tuition_requests", requestId = 310L),
            PushDeepLinkTarget.NotificationCenter(),
            PushDeepLinkTarget.NotificationCenter(notificationId = "n-55"),
        )

        val uris = targets.map { buildWidgetDeepLinkUri(it) }
        assertEquals(targets.size, uris.toSet().size, "Every target must produce a unique URI")

        targets.zip(uris).forEach { (expected, uri) ->
            assertEquals(expected, parseWidgetDeepLink(uri), "Round-trip mismatch for $uri")
        }
    }

    @Test
    fun rejectsUnknownOrMalformedWidgetDeepLinks() {
        assertNull(parseWidgetDeepLink("https://example.com/widget/open?target=campus_id"))
        assertNull(parseWidgetDeepLink("koakademy://widget/open"))
        assertNull(parseWidgetDeepLink("koakademy://widget/open?target=unknown_screen"))
        assertNull(parseWidgetDeepLink("koakademy://widget/open?target=admin_tool"))
    }
}

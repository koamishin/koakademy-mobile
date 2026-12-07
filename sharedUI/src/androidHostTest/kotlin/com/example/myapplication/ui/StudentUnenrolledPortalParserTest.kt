package com.example.myapplication.ui

import com.example.myapplication.portal.ChecklistGradingMeta
import com.example.myapplication.portal.ChecklistSummary
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentChecklistData
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.ui.portal.buildGradeSlipPdfSpec
import com.example.myapplication.ui.student.StudentSearchCategory
import com.example.myapplication.ui.student.searchStudentPortal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudentUnenrolledPortalParserTest {

    @Test
    fun parsesEligibleUnenrolledStudentWithPreviousTermArchiveAndInvalidDigitalId() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 10,
                  "student_id": "20250001",
                  "full_name": "Reyes, Camille",
                  "program": "BS Information Technology",
                  "year_level": "2nd Year",
                  "section": "Not Enrolled"
                },
                "term": "First Semester · A.Y. 2026 - 2027",
                "term_short": "First Semester",
                "is_enrolled_current_term": false,
                "enrollment_state": "eligible",
                "term_gwa": "1.25",
                "term_graded_units": 3,
                "term_gwa_is_historical": true,
                "courses": [],
                "previous_term_label": "Second Semester · A.Y. 2025 - 2026",
                "previous_term_courses": [
                  {
                    "code": "IT-102",
                    "title": "Intermediate Programming",
                    "units": 3,
                    "instructor": "Prof. Cruz",
                    "sessions": [{ "day": "Tue", "start": "10:00 AM", "end": "11:30 AM", "room": "Room 201" }],
                    "midterm_rating": "1.50",
                    "final_rating": "1.25",
                    "final_grade": "1.25",
                    "attendance_percent": 96
                  }
                ],
                "enrollment_status": {
                  "state": "eligible",
                  "is_enrolled_current_term": false,
                  "has_past_history": true,
                  "can_self_enroll": true,
                  "student_status": "enrolled",
                  "student_status_label": "Enrolled",
                  "headline": "Not yet enrolled · First Semester · A.Y. 2026 - 2027",
                  "message": "Submit your continuing enrollment subjects for advising.",
                  "digital_id_valid": false,
                  "digital_id_badge": "Not Enrolled (Current Term)",
                  "period": {
                    "configured": true,
                    "is_open": true,
                    "online_enrollment_enabled": true,
                    "phase": "regular",
                    "phase_label": "Regular Registration",
                    "days_remaining": 4,
                    "summary_text": "Regular closes Aug 15, 2026",
                    "web_enrollment_url": "https://koakademy.test/enrollment"
                  },
                  "last_completed_term": {
                    "school_year": "2025 - 2026",
                    "semester": 2,
                    "term_short": "Second Semester",
                    "term_label": "Second Semester · A.Y. 2025 - 2026",
                    "subjects_count": 1,
                    "units": 3,
                    "term_gwa": "1.25",
                    "graded_units": 3
                  },
                  "blockers": []
                },
                "finance": { "enabled": true, "currency": "₱", "tuition_total": 0, "tuition_paid": 0, "tuition_balance": "₱0.00", "tuition_due": "Up to date" },
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = parseStudentPortalFromObj(parseKoJson(json) as KoJson.Obj)
        assertNotNull(parsed)
        assertFalse(parsed.isEnrolledCurrentTerm)
        assertEquals(StudentEnrollmentState.Eligible, parsed.enrollmentStatus.state)
        assertTrue(parsed.enrollmentStatus.canSelfEnroll)
        assertFalse(parsed.enrollmentStatus.digitalIdValid)
        assertEquals("Not Enrolled (Current Term)", parsed.enrollmentStatus.digitalIdBadge)
        assertTrue(parsed.courses.isEmpty())
        assertEquals(1, parsed.previousTermCourses.size)
        assertEquals("IT-102", parsed.previousTermCourses.first().code)
        assertEquals("Second Semester · A.Y. 2025 - 2026", parsed.previousTermLabel)
        assertTrue(parsed.termGwaIsHistorical)
        assertEquals("1.25", parsed.formattedTermGwa)
        assertEquals(4, parsed.enrollmentStatus.period.daysRemaining)
        assertEquals(3, parsed.enrollmentStatus.lastCompletedTerm?.units)
    }

    @Test
    fun parsesInProgressJourneyStepperAndBlockedStateWithBlockers() {
        val inProgressJson = """
            {
              "data": {
                "student": { "program": "BSCS", "year_level": "3rd Year", "section": "Not Enrolled" },
                "term": "First Semester · A.Y. 2026 - 2027",
                "is_enrolled_current_term": false,
                "courses": [],
                "enrollment_status": {
                  "state": "in_progress",
                  "is_enrolled_current_term": false,
                  "can_self_enroll": false,
                  "digital_id_valid": false,
                  "digital_id_badge": "Enrollment In Progress",
                  "journey": {
                    "enrollment_id": 77,
                    "status": "Verified By Dept Head",
                    "status_label": "Awaiting Cashier Payment",
                    "current_step": 3,
                    "total_steps": 4,
                    "subjects_count": 6,
                    "downpayment_required": 5000,
                    "downpayment_paid": 1500,
                    "downpayment_remaining": 3500,
                    "downpayment_formatted": "₱3,500.00",
                    "submitted_label": "2 hours ago",
                    "steps": [
                      { "key": "submitted", "label": "Submitted", "completed": true, "current": false },
                      { "key": "advising", "label": "Dept Advising", "completed": true, "current": false },
                      { "key": "cashier", "label": "Cashier Payment", "completed": false, "current": true },
                      { "key": "enrolled", "label": "Enrolled", "completed": false, "current": false }
                    ]
                  },
                  "blockers": []
                }
              }
            }
        """.trimIndent()

        val inProgress = parseStudentPortalFromObj(parseKoJson(inProgressJson) as KoJson.Obj)
        assertNotNull(inProgress)
        assertEquals(StudentEnrollmentState.InProgress, inProgress.enrollmentStatus.state)
        assertEquals(3, inProgress.enrollmentStatus.journey?.currentStep)
        assertEquals(3500.0, inProgress.enrollmentStatus.journey?.downpaymentRemaining)
        assertEquals("₱3,500.00", inProgress.enrollmentStatus.journey?.downpaymentFormatted)
        assertEquals(4, inProgress.enrollmentStatus.journey?.steps?.size)

        val blockedJson = """
            {
              "data": {
                "student": { "program": "BSCS", "year_level": "3rd Year" },
                "term": "First Semester · A.Y. 2026 - 2027",
                "is_enrolled_current_term": false,
                "courses": [],
                "enrollment_status": {
                  "state": "blocked",
                  "is_enrolled_current_term": false,
                  "can_self_enroll": false,
                  "digital_id_valid": false,
                  "blockers": [
                    {
                      "type": "hold",
                      "office": "accounting",
                      "title": "Accounting Hold",
                      "detail": "Settle prior balance.",
                      "action_target": "finance",
                      "action_label": "View Finance",
                      "blocking": true
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val blocked = parseStudentPortalFromObj(parseKoJson(blockedJson) as KoJson.Obj)
        assertNotNull(blocked)
        assertEquals(StudentEnrollmentState.Blocked, blocked.enrollmentStatus.state)
        assertFalse(blocked.enrollmentStatus.canSelfEnroll)
        assertEquals(1, blocked.enrollmentStatus.blockers.size)
        assertTrue(blocked.enrollmentStatus.blockers.first().blocking)
        assertEquals("finance", blocked.enrollmentStatus.blockers.first().actionTarget)
    }

    @Test
    fun remainsBackwardsCompatibleWithLegacyServersOmittingEnrollmentStatus() {
        val legacyJson = """
            {
              "data": {
                "student": { "program": "BSIT", "year_level": "2nd Year", "section": "IT-2A" },
                "term": "First Semester · A.Y. 2026 - 2027",
                "courses": []
              }
            }
        """.trimIndent()

        val legacy = parseStudentPortalFromObj(parseKoJson(legacyJson) as KoJson.Obj)
        assertNotNull(legacy)
        assertTrue(legacy.isEnrolledCurrentTerm)
        assertEquals(StudentEnrollmentState.Enrolled, legacy.enrollmentStatus.state)
        assertTrue(legacy.enrollmentStatus.digitalIdValid)
    }

    @Test
    fun fallsBackToChecklistOverallGwaBuildsArchiveGradeSlipAndSearchesPastCoursesWhenUnenrolled() {
        val pastCourse = Course(
            code = "IT311",
            title = "Software Engineering",
            units = 3,
            instructor = "Prof. Reyes",
            sessions = emptyList(),
            midtermRating = "—",
            finalRating = "—",
            finalGrade = "—",
            attendancePercent = 100,
        )
        val unenrolled = SampleStudentPortal.copy(
            term = "Second Semester · A.Y. 2024 - 2025",
            section = "Not Enrolled",
            courses = emptyList(),
            serverTermGwa = null,
            isEnrolledCurrentTerm = false,
            previousTermLabel = "First Semester · A.Y. 2024 - 2025",
            previousTermCourses = listOf(pastCourse),
            checklist = StudentChecklistData(
                grading = ChecklistGradingMeta(
                    direction = "higher_is_better",
                    numericMin = 0.0,
                    numericMax = 100.0,
                    scaleLabel = "0–100",
                ),
                summary = ChecklistSummary(
                    overallGwa = "89.30",
                    totalUnits = 119,
                    completedUnits = 56,
                    completedSubjects = 20,
                    totalSubjects = 40,
                ),
            ),
        )

        assertTrue(unenrolled.isDisplayingOverallGwa)
        assertEquals(89.30, unenrolled.displayGwaOrNull)
        assertEquals("89.30", unenrolled.formattedDisplayGwa)
        assertEquals("Good standing", unenrolled.displayAcademicStanding)

        val account = PortalAccount(
            id = "20260001",
            role = PortalRole.Student,
            name = "John Student",
            affiliation = "BSIT",
        )
        val pdf = buildGradeSlipPdfSpec(account, unenrolled)
        assertEquals("ARCHIVED GRADE SLIP", pdf.eyebrow)
        assertEquals("First Semester · A.Y. 2024 - 2025", pdf.metaLeftValue)
        assertEquals(1, pdf.rows.size)
        assertTrue(pdf.rows.first().label.contains("IT311"))
        assertTrue(pdf.highlightValue.startsWith("89.30"))

        val searchHits = searchStudentPortal(unenrolled, "Software", StudentSearchCategory.Classes)
        assertEquals(1, searchHits.size)
        assertTrue(searchHits.first().title.contains("IT311"))
        assertEquals("Past · 3u", searchHits.first().meta)
    }
}

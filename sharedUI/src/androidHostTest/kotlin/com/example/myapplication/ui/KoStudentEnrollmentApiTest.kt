package com.example.myapplication.ui

import com.example.myapplication.portal.StudentEnrollmentState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KoStudentEnrollmentApiTest {

    @Test
    fun parsesContinuingEnrollmentOptionsWithPrerequisitesAndSummaryMath() {
        val raw = """
            {
              "data": {
                "can_submit": true,
                "currency": "₱",
                "miscellaneous_fee": 3500,
                "min_units": 1,
                "max_units": 27,
                "recommended_subject_ids": [11, 12],
                "student": {
                  "id": 42,
                  "student_id": "20250042",
                  "academic_year": 2,
                  "course_id": 5,
                  "course_code": "BSIT",
                  "course_title": "Bachelor of Science in Information Technology"
                },
                "term": {
                  "school_year": "2026 - 2027",
                  "semester": 1,
                  "term_short": "First Semester",
                  "term_label": "First Semester · A.Y. 2026 - 2027"
                },
                "enrollment_status": {
                  "state": "eligible",
                  "is_enrolled_current_term": false,
                  "can_self_enroll": true,
                  "digital_id_valid": false
                },
                "subjects": [
                  {
                    "id": 11,
                    "code": "IT-201",
                    "title": "Data Structures and Algorithms",
                    "units": 3,
                    "lecture_units": 2,
                    "laboratory_units": 1,
                    "academic_year": 2,
                    "semester": 1,
                    "has_open_class": true,
                    "recommended": true,
                    "prerequisites_met": true,
                    "missing_prerequisites": [],
                    "estimated_fee": 2100.0
                  },
                  {
                    "id": 12,
                    "code": "IT-202",
                    "title": "Information Management",
                    "units": 3,
                    "lecture_units": 3,
                    "laboratory_units": 0,
                    "academic_year": 2,
                    "semester": 1,
                    "has_open_class": true,
                    "recommended": true,
                    "prerequisites_met": true,
                    "missing_prerequisites": [],
                    "estimated_fee": 1800.0
                  },
                  {
                    "id": 13,
                    "code": "IT-301",
                    "title": "Software Engineering",
                    "units": 3,
                    "lecture_units": 3,
                    "laboratory_units": 0,
                    "academic_year": 3,
                    "semester": 1,
                    "has_open_class": false,
                    "recommended": false,
                    "prerequisites_met": false,
                    "missing_prerequisites": ["IT-201"],
                    "estimated_fee": 1800.0
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = parseStudentEnrollmentOptions(raw)
        assertNotNull(parsed)
        assertTrue(parsed.canSubmit)
        assertEquals("BSIT", parsed.courseCode)
        assertEquals(2, parsed.studentAcademicYear)
        assertEquals(listOf(11, 12), parsed.recommendedSubjectIds)
        assertEquals(3, parsed.subjects.size)
        assertTrue(parsed.subjects[0].hasOpenClass)
        assertFalse(parsed.subjects[2].prerequisitesMet)
        assertEquals(listOf("IT-201"), parsed.subjects[2].missingPrerequisites)

        val summary = computeContinuingEnrollmentSummary(
            subjects = parsed.subjects,
            selectedIds = setOf(11, 12),
            miscellaneousFee = parsed.miscellaneousFee,
        )
        assertEquals(2, summary.selectedCount)
        assertEquals(6, summary.totalUnits)
        assertEquals(7400.0, summary.estimatedTuition)
        assertEquals("₱7,400.00", formatEnrollmentCurrency(summary.estimatedTuition, parsed.currency))
    }

    @Test
    fun parsesContinuingEnrollmentSubmissionResultWithRefreshedJourney() {
        val raw = """
            {
              "message": "Enrollment request submitted for advising.",
              "data": {
                "enrollment_id": 88,
                "status": "Pending",
                "subjects_count": 2,
                "total_units": 6,
                "estimated_tuition": 7400.0,
                "estimated_tuition_formatted": "₱7,400.00",
                "enrollment_status": {
                  "state": "in_progress",
                  "is_enrolled_current_term": false,
                  "can_self_enroll": false,
                  "digital_id_valid": false,
                  "journey": {
                    "enrollment_id": 88,
                    "status": "Pending",
                    "status_label": "Awaiting Dept Head Advising",
                    "current_step": 2,
                    "total_steps": 4,
                    "subjects_count": 2
                  }
                }
              }
            }
        """.trimIndent()

        val result = parseStudentEnrollmentSubmitResult(raw)
        assertNotNull(result)
        assertEquals(88L, result.enrollmentId)
        assertEquals(2, result.subjectsCount)
        assertEquals(6, result.totalUnits)
        assertEquals("₱7,400.00", result.estimatedTuitionFormatted)
        assertEquals(StudentEnrollmentState.InProgress, result.enrollmentStatus.state)
        assertEquals(2, result.enrollmentStatus.journey?.currentStep)
    }
}

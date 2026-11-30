package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals

class PortalScheduleTest {

    @Test
    fun studentSessionsRunInClockOrder() {
        val thursday = SampleStudentPortal.sessionsFor(ClassDay.Thu)

        assertEquals(listOf("8:00 AM", "10:00 AM"), thursday.map { it.second.start })
        assertEquals(listOf("MATH 102", "GE 105"), thursday.map { it.first.code })
    }

    @Test
    fun facultySessionsRunInClockOrder() {
        val wednesday = SampleFacultyPortal.sessionsFor(ClassDay.Wed)
        val thursday = SampleFacultyPortal.sessionsFor(ClassDay.Thu)

        assertEquals(listOf("10:00 AM", "1:00 PM"), wednesday.map { it.second.start })
        assertEquals(listOf("2:30 PM"), thursday.map { it.second.start })
    }

    @Test
    fun generalAverageIsWeightedByUnits() {
        // 25.75 rating points over 17 units.
        assertEquals(1.51, SampleStudentPortal.gpa, 0.005)
        assertEquals(17, SampleStudentPortal.units)
        assertEquals("Dean's list", SampleStudentPortal.academicStanding)
    }

    @Test
    fun gpaHandlesNonNumericGradesAndEmptyCoursesSafely() {
        val sampleCourse = SampleStudentPortal.courses.first()
        val withIncomplete = SampleStudentPortal.copy(
            courses = listOf(
                sampleCourse.copy(units = 3, finalGrade = "INC"),
                sampleCourse.copy(code = "CS 202", units = 3, finalGrade = "2.00"),
            ),
        )
        assertEquals(2.00, withIncomplete.gpa, 0.005)
        assertEquals("Good standing", withIncomplete.academicStanding)

        val ungraded = SampleStudentPortal.copy(
            courses = listOf(sampleCourse.copy(finalGrade = "DRP")),
        )
        assertEquals(null, ungraded.gpaOrNull)
        assertEquals(0.0, ungraded.gpa)
        assertEquals("In progress", ungraded.academicStanding)
    }

    @Test
    fun paidFractionGuardsZeroAndOverpayment() {
        val freeTuition = SampleStudentPortal.copy(tuitionTotal = 0.0, tuitionPaid = 0.0)
        assertEquals(1f, freeTuition.paidFraction)

        val overpaid = SampleStudentPortal.copy(tuitionTotal = 1000.0, tuitionPaid = 1200.0)
        assertEquals(1f, overpaid.paidFraction)
    }

    @Test
    fun parseClockMinutesSupports12HourAnd24HourFormats() {
        assertEquals(0, parseClockMinutes("12:00 AM"))
        assertEquals(720, parseClockMinutes("12:00 PM"))
        assertEquals(810, parseClockMinutes("1:30 PM"))
        assertEquals(480, parseClockMinutes("08:00"))
        assertEquals(870, parseClockMinutes("14:30"))
        assertEquals(90, sessionDurationMinutes("1:00 PM", "2:30 PM"))
    }

    @Test
    fun facultyTotalsMatchTheirSections() {
        assertEquals(107, SampleFacultyPortal.studentCount)
        assertEquals(4, SampleFacultyPortal.pendingGrading)
    }
}

package com.example.myapplication.ui

import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KoAkademyApiParserTest {

    @Test
    fun parsesAndRestoresAccountCacheRoundTrip() {
        val original = PortalAccount(
            id = "20260001",
            name = "John Santos Student",
            role = PortalRole.Student,
            affiliation = "BS Information Technology · 3rd Year",
        )
        val encoded = serializeAccountCache(original)
        val restored = parseCachedAccount(encoded)
        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun parsesLiveStudentPortalJsonForOfflineAndOnlineUse() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 1,
                  "student_id": "20260001",
                  "full_name": "John Santos Student",
                  "program": "BS Information Technology",
                  "year_level": "3rd Year",
                  "section": "BSIT-3A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "term_short": "First Semester",
                "courses": [
                  {
                    "id": 12,
                    "code": "IT-301",
                    "title": "Mobile Computing",
                    "units": 3,
                    "instructor": "Dr. Roberto Cruz",
                    "sessions": [
                      {"day": "Mon", "start": "9:00 AM", "end": "10:30 AM", "room": "Lab 202"}
                    ],
                    "midterm_rating": "1.50",
                    "final_rating": "1.25",
                    "final_grade": "1.25",
                    "attendance_percent": 98
                  }
                ],
                "finance": {
                  "currency": "₱",
                  "tuition_total": 35000.0,
                  "tuition_paid": 20000.0,
                  "tuition_balance": "₱15,000.00",
                  "tuition_due": "Due Nov 15",
                  "fees": [{"label": "Tuition / Lecture fees", "amount": "₱30,000.00"}],
                  "payments": [{"date": "Sep 10, 2026", "method": "Cashier", "reference": "OR-101", "amount": "₱20,000.00"}]
                },
                "announcements": [
                  {"source": "Registrar", "title": "Midterm Week", "body": "Bring permit.", "date": "Oct 12"}
                ]
              }
            }
        """.trimIndent()

        val parsed = parseCachedStudentPortal(json)
        assertNotNull(parsed)
        assertEquals("BS Information Technology", parsed.program)
        assertEquals("BSIT-3A", parsed.section)
        assertEquals(1, parsed.courses.size)
        assertEquals("IT-301", parsed.courses.first().code)
        assertEquals("Lab 202", parsed.courses.first().sessions.first().room)
        assertEquals("₱15,000.00", parsed.tuitionBalance)
        assertEquals(1, parsed.payments.size)
    }

    @Test
    fun parsesCachedFacultySnapshotWithRosterAndSchedules() {
        val snapshotJson = """
            {
              "term": "First Semester · A.Y. 2026-2027",
              "department": "Information Technology",
              "classes": [
                {
                  "id": 5,
                  "subject_code": "IT-101",
                  "subject_title": "Introduction to Computing",
                  "section": "BSIT-1A",
                  "academic_year": "1",
                  "enrolled_count": 2,
                  "classification": "College",
                  "room": {"name": "Room 201"},
                  "schedules": [
                    {"day_of_week": "Tuesday", "start_time": "13:30", "end_time": "15:00", "room": {"name": "Room 201"}}
                  ],
                  "students": [
                    {"student_id": "20260001", "full_name": "Student, John", "grades": {"total_average": 1.50, "is_finalized": true}},
                    {"student_id": "20260002", "full_name": "Cruz, Maria", "grades": {"prelim": 2.00, "is_finalized": false}}
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = parseCachedFacultyPortal(snapshotJson)
        assertNotNull(parsed)
        assertEquals("Information Technology", parsed.department)
        assertEquals(1, parsed.sections.size)
        val section = parsed.sections.first()
        assertEquals("IT-101 · BSIT-1A", section.code)
        assertEquals("1:30 PM", section.sessions.first().start)
        assertEquals("3:00 PM", section.sessions.first().end)
        assertEquals(2, section.roster.size)
        assertEquals("Student, John", section.roster.first().name)
        assertEquals("1.50", section.roster.first().rating)
        assertNull(parseCachedStudentPortal("not json"))
    }

    @Test
    fun parsesTermMetadataHoldsPercentageGradesAndOfflinePreferences() {
        val json = """
            {
              "data": {
                "term": "First Semester · A.Y. 2024–2025",
                "term_short": "First semester",
                "term_week": 9,
                "term_weeks": 18,
                "month_label": "December",
                "day_dates": {"Mon": "1", "Tue": "2", "Wed": "3", "Thu": "4", "Fri": "5", "Sat": "6"},
                "hold_note": "Library Hold: Return overdue book",
                "student": {
                  "student_id": "20260001",
                  "full_name": "John Santos Student",
                  "program": "BSIT",
                  "year_level": "3rd Year",
                  "section": "BSIT-3A"
                },
                "courses": [
                  {
                    "code": "IT311",
                    "title": "Networking 2",
                    "units": 3,
                    "instructor": "Prof. Cruz",
                    "sessions": [],
                    "midterm_rating": "88.00",
                    "final_rating": "94.00",
                    "final_grade": "91.50",
                    "attendance_percent": 95
                  }
                ],
                "finance": {"tuition_total": 10000.0, "tuition_paid": 5000.0, "tuition_balance": "₱5,000.00"},
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertEquals(9, parsed.termWeek)
        assertEquals(18, parsed.termWeeks)
        assertEquals("December", parsed.monthLabel)
        assertEquals("1", parsed.dayDates[ClassDay.Mon])
        assertEquals("Library Hold: Return overdue book", parsed.holdNote)
        assertEquals("1.75", parsed.courses.first().midtermRating)
        assertEquals("1.25", parsed.courses.first().finalRating)
        assertEquals("1.50", parsed.courses.first().finalGrade)

        val prefs = InMemoryAppPreferences()
        assertFalse(prefs.offlineOnlyMode)
        assertNull(prefs.cachedPortalEtag)
        prefs.offlineOnlyMode = true
        prefs.cachedPortalEtag = "\"abc123\""
        assertTrue(prefs.offlineOnlyMode)
        assertEquals("\"abc123\"", prefs.cachedPortalEtag)
    }
}

package com.example.myapplication.ui

import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.ChecklistSubjectStatus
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
        assertEquals("88.00", parsed.courses.first().midtermRating)
        assertEquals("94.00", parsed.courses.first().finalRating)
        assertEquals("91.50", parsed.courses.first().finalGrade)

        val prefs = InMemoryAppPreferences()
        assertFalse(prefs.offlineOnlyMode)
        assertNull(prefs.cachedPortalEtag)
        prefs.offlineOnlyMode = true
        prefs.cachedPortalEtag = "\"abc123\""
        assertTrue(prefs.offlineOnlyMode)
        assertEquals("\"abc123\"", prefs.cachedPortalEtag)
    }

    @Test
    fun buildsStudentPortalFromLegacyKoAkademyEndpointsWhenUnifiedRouteIsMissing() {
        val profileRoot = parseKoJson(
            """
            {
              "data": {
                "user": {"id": 7, "name": "Ada Santos", "email": "ada@school.edu"},
                "student": {
                  "id": 42,
                  "student_id": "2024-00123",
                  "first_name": "Ada",
                  "last_name": "Santos",
                  "formatted_academic_year": "2nd Year",
                  "course": {"code": "BSCS", "title": "BS Computer Science"}
                }
              }
            }
            """.trimIndent(),
        ) as KoJson.Obj

        val enrollmentsRoot = parseKoJson(
            """
            {
              "data": [
                {
                  "id": 101,
                  "semester": 1,
                  "school_year": "2026-2027",
                  "course": {"code": "BSCS", "title": "BS Computer Science"},
                  "student": {
                    "full_name": "Ada Santos",
                    "formatted_academic_year": "2nd Year"
                  },
                  "subjects_enrolled": [
                    {
                      "class_id": 55,
                      "enrolled_lecture_units": 2,
                      "enrolled_laboratory_units": 1,
                      "subject": {"code": "CS 201", "title": "Data Structures", "units": 3},
                      "class": {
                        "id": 55,
                        "section": "CS-2A",
                        "faculty": {"full_name": "Dr. Ramon Bautista"},
                        "schedule": [
                          {
                            "day_of_week": "Tuesday",
                            "start_time": "10:00:00",
                            "end_time": "11:30:00",
                            "room": {"name": "Room 304"}
                          }
                        ]
                      }
                    }
                  ],
                  "tuition": {
                    "total_lectures": 18000.0,
                    "total_laboratory": 4500.0,
                    "total_miscelaneous_fees": 5500.0,
                    "overall_tuition": 28000.0,
                    "downpayment": 10000.0,
                    "total_balance": 12000.0,
                    "discount": 0.0
                  },
                  "additional_fees": {
                    "items": [
                      {"fee_name": "Lab Consumables", "amount": 500.0}
                    ]
                  }
                }
              ]
            }
            """.trimIndent(),
        ) as KoJson.Obj

        val classEnrollmentsRoot = parseKoJson(
            """
            {
              "data": [
                {
                  "class_id": 55,
                  "midterm_grade": "1.75",
                  "finals_grade": "1.50",
                  "grade_point": "1.50",
                  "class": {
                    "id": 55,
                    "section": "CS-2A",
                    "subject_code": "CS 201",
                    "subject_title": "Data Structures",
                    "faculty": "Dr. Ramon Bautista"
                  }
                }
              ]
            }
            """.trimIndent(),
        ) as KoJson.Obj

        val snapshot = buildStudentPortalSnapshotFromLegacy(
            profileRoot = profileRoot,
            enrollmentsRoot = enrollmentsRoot,
            classEnrollmentsRoot = classEnrollmentsRoot,
            scheduleRoot = null,
            assessmentRoot = null,
            fallbackAccount = PortalAccount(
                id = "ada@school.edu",
                name = null,
                role = PortalRole.Student,
                affiliation = "Student",
            ),
            syncedAt = "Dec 1, 8:55 PM",
        )
        val parsed = assertNotNull(parseCachedStudentPortal(snapshot.toJsonText()))
        assertEquals("First Semester · A.Y. 2026-2027", parsed.term)
        assertEquals("BS Computer Science", parsed.program)
        assertEquals("2nd Year", parsed.yearLevel)
        assertEquals("CS-2A", parsed.section)
        assertEquals(1, parsed.courses.size)
        val course = parsed.courses.first()
        assertEquals("CS 201", course.code)
        assertEquals("Data Structures", course.title)
        assertEquals(3, course.units)
        assertEquals("Dr. Ramon Bautista", course.instructor)
        assertEquals(ClassDay.Tue, course.sessions.first().day)
        assertEquals("10:00 AM", course.sessions.first().start)
        assertEquals("11:30 AM", course.sessions.first().end)
        assertEquals("Room 304", course.sessions.first().room)
        assertEquals("1.75", course.midtermRating)
        assertEquals("1.50", course.finalRating)
        assertEquals("1.50", course.finalGrade)
        assertEquals(28000.0, parsed.tuitionTotal)
        assertEquals(16000.0, parsed.tuitionPaid)
        assertEquals("₱12,000.00", parsed.tuitionBalance)
        assertEquals(4, parsed.fees.size)
        assertEquals(1, parsed.payments.size)
    }

    @Test
    fun parsesStudentChecklistWithYearsSemestersGradesAndRetakeHistory() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 1,
                  "student_id": "20260301",
                  "full_name": "Mika Villanueva",
                  "program": "BS Computer Science",
                  "year_level": "2nd Year",
                  "section": "CS-2A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "term_short": "First Semester",
                "courses": [],
                "checklist": {
                  "grading": {
                    "direction": "higher_is_better",
                    "decimal_places": 2,
                    "numeric_min": 0,
                    "numeric_max": 100,
                    "scale_label": "0–100"
                  },
                  "summary": {
                    "overall_gwa": "89.00",
                    "total_units": 12,
                    "completed_units": 6,
                    "in_progress_units": 3,
                    "failed_units": 0,
                    "remaining_units": 3,
                    "progress_percentage": 50.0,
                    "total_subjects": 4,
                    "completed_subjects": 2,
                    "in_progress_subjects": 1,
                    "failed_subjects": 0,
                    "dropped_subjects": 0,
                    "not_completed_subjects": 1,
                    "graded_subjects": 2,
                    "graded_units": 6
                  },
                  "years": [
                    {
                      "year": 1,
                      "label": "1st Year",
                      "gwa": "89.00",
                      "completed_subjects": 2,
                      "total_subjects": 2,
                      "completed_units": 6,
                      "total_units": 6,
                      "semesters": [
                        {
                          "semester": 1,
                          "label": "1st Semester",
                          "gwa": "89.00",
                          "graded_subjects": 2,
                          "total_subjects": 2,
                          "graded_units": 6,
                          "total_units": 6,
                          "subjects": [
                            {
                              "id": 10,
                              "code": "CS-101",
                              "title": "Intro to Computing",
                              "units": 3,
                              "classification": "credited",
                              "status": "Passed",
                              "status_key": "passed",
                              "is_passed": true,
                              "grade": "1.50",
                              "equivalent_grade": "93%",
                              "remarks": "Credited",
                              "school_year": "2025 - 2026",
                              "semester_taken": 1,
                              "school_name": "Metro State University",
                              "external_subject_code": "COMP-1",
                              "external_subject_title": "Computing Basics",
                              "retake_count": 0,
                              "history": []
                            },
                            {
                              "id": 11,
                              "code": "MATH-101",
                              "title": "Calculus 1",
                              "units": 3,
                              "classification": "internal",
                              "status": "Passed",
                              "status_key": "passed",
                              "is_passed": true,
                              "grade": "86.00",
                              "remarks": "Passed on retake",
                              "school_year": "2025 - 2026",
                              "semester_taken": 2,
                              "retake_count": 1,
                              "history": [
                                {
                                  "take_number": 2,
                                  "is_primary": true,
                                  "grade": "86.00",
                                  "status": "Passed",
                                  "status_key": "passed",
                                  "classification": "internal",
                                  "remarks": "Passed on retake",
                                  "school_year": "2025 - 2026",
                                  "semester": 2
                                },
                                {
                                  "take_number": 1,
                                  "is_primary": false,
                                  "grade": "68.00",
                                  "status": "Failed",
                                  "status_key": "failed",
                                  "classification": "internal",
                                  "remarks": "Needs retake",
                                  "school_year": "2025 - 2026",
                                  "semester": 1
                                }
                              ]
                            }
                          ]
                        }
                      ]
                    }
                  ]
                },
                "finance": {"tuition_total": 0.0, "tuition_paid": 0.0, "tuition_balance": "₱0.00"},
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertFalse(parsed.checklist.isEmpty)
        assertEquals("0–100", parsed.checklist.grading.scaleLabel)
        assertEquals("89.00", parsed.checklist.summary.overallGwa)
        assertEquals(6, parsed.checklist.summary.completedUnits)
        assertEquals(12, parsed.checklist.summary.totalUnits)
        assertEquals(0.5f, parsed.checklist.progressFraction)
        assertEquals(1, parsed.checklist.years.size)

        val subjects = parsed.checklist.years.first().semesters.first().subjects
        assertEquals(2, subjects.size)

        val credited = subjects[0]
        assertEquals("CS-101", credited.code)
        assertEquals(ChecklistSubjectStatus.Passed, credited.status)
        assertEquals("1.50", credited.grade)
        assertEquals("93%", credited.equivalentGrade)
        assertEquals("Metro State University", credited.schoolName)
        assertEquals("COMP-1", credited.externalSubjectCode)

        val retaken = subjects[1]
        assertEquals(1, retaken.retakeCount)
        assertEquals(2, retaken.history.size)
        assertEquals(2, retaken.history[0].takeNumber)
        assertEquals(ChecklistSubjectStatus.Passed, retaken.history[0].status)
        assertEquals(1, retaken.history[1].takeNumber)
        assertEquals(ChecklistSubjectStatus.Failed, retaken.history[1].status)
    }

    @Test
    fun parsesMultiSemesterBillingHistoryAndInstallmentsFromFinancePayload() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 1,
                  "student_id": "20260401",
                  "full_name": "Liam Navarro",
                  "program": "BSIT",
                  "year_level": "2nd Year",
                  "section": "IT-2A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "term_short": "First Semester",
                "courses": [],
                "finance": {
                  "currency": "₱",
                  "tuition_total": 30000.0,
                  "tuition_paid": 18000.0,
                  "tuition_balance": "₱12,000.00",
                  "tuition_due": "Finals installment",
                  "fees": [],
                  "payments": [],
                  "terms": [
                    {
                      "id": "11",
                      "school_year": "2026-2027",
                      "semester": 1,
                      "term_label": "1st Sem · 2026-2027",
                      "term_full": "First Semester · A.Y. 2026-2027",
                      "is_current": true,
                      "status": "Partial",
                      "tuition_total": 30000.0,
                      "tuition_paid": 18000.0,
                      "tuition_balance_amount": 12000.0,
                      "tuition_balance": "₱12,000.00",
                      "tuition_due": "Finals installment",
                      "fees": [{"label": "Tuition / Lecture fees", "amount": "₱25,000.00"}],
                      "installments": [
                        {"label": "Prelim", "amount": "₱8,000.00", "amount_value": 8000.0, "paid": true},
                        {"label": "Finals", "amount": "₱12,000.00", "amount_value": 12000.0, "paid": false}
                      ],
                      "payments": [{"date": "Aug 10, 2026", "method": "Cashier", "reference": "OR-501", "amount": "₱18,000.00"}]
                    },
                    {
                      "id": "10",
                      "school_year": "2025-2026",
                      "semester": 2,
                      "term_label": "2nd Sem · 2025-2026",
                      "term_full": "Second Semester · A.Y. 2025-2026",
                      "is_current": false,
                      "status": "Settled",
                      "tuition_total": 25000.0,
                      "tuition_paid": 25000.0,
                      "tuition_balance_amount": 0.0,
                      "tuition_balance": "₱0.00",
                      "tuition_due": "Up to date",
                      "fees": [{"label": "Tuition / Lecture fees", "amount": "₱25,000.00"}],
                      "installments": [],
                      "payments": []
                    }
                  ]
                },
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertEquals(2, parsed.billingTerms.size)
        val current = parsed.billingTerms[0]
        assertTrue(current.isCurrent)
        assertFalse(current.isSettled)
        assertEquals(2, current.installments.size)
        assertTrue(current.installments[0].paid)
        assertFalse(current.installments[1].paid)
        assertEquals(1, current.payments.size)

        val previous = parsed.billingTerms[1]
        assertFalse(previous.isCurrent)
        assertTrue(previous.isSettled)
        assertEquals("₱0.00", previous.tuitionBalance)
    }

    @Test
    fun parseCachedStudentPortalReadsTermGwaExcludedCoursesAndZeroUnits() {
        val json = """
            {
              "data": {
                "student": {"program": "BSCS", "year_level": "1st Year", "section": "CS-1A"},
                "term": "First Semester · A.Y. 2026-2027",
                "term_gwa": "85.00",
                "term_graded_units": 8,
                "courses": [
                  {"code": "CS-101", "title": "Programming 1", "units": 3, "final_grade": "90.00", "excluded_from_gwa": false, "sessions": []},
                  {"code": "MATH-101", "title": "Calculus 1", "units": 5, "final_grade": "82.00", "excluded_from_gwa": false, "sessions": []},
                  {"code": "NSTP-1", "title": "Civic Welfare", "units": 3, "final_grade": "100.00", "excluded_from_gwa": true, "sessions": []},
                  {"code": "SEM-0", "title": "Orientation", "units": 0, "final_grade": "100.00", "excluded_from_gwa": true, "sessions": []}
                ],
                "checklist": {
                  "grading": {
                    "direction": "higher_is_better",
                    "decimal_places": 2,
                    "numeric_min": 0,
                    "numeric_max": 100,
                    "scale_label": "0–100"
                  },
                  "summary": {},
                  "years": []
                },
                "finance": {"tuition_total": 0.0, "tuition_paid": 0.0, "tuition_balance": "₱0.00"},
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertEquals("85.00", parsed.serverTermGwa)
        assertEquals(8, parsed.serverTermGradedUnits)
        assertEquals(85.00, parsed.gpa, 0.005)
        assertEquals("85.00", parsed.formattedTermGwa)
        assertTrue(parsed.isHigherBetterGrading)
        assertEquals("Good standing", parsed.academicStanding)
        assertFalse(parsed.courses[0].excludedFromGwa)
        assertTrue(parsed.courses[2].excludedFromGwa)
        assertEquals(0, parsed.courses[3].units)
    }
}

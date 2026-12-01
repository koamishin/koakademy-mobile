package com.example.myapplication.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class KoProfileApiParserTest {

    @Test
    fun parsesStudentProfileFromKoAkademyProfileEndpoint() {
        val json = """
            {
              "data": {
                "user": {
                  "id": 42,
                  "name": "Ada Santos",
                  "email": "ada@school.edu",
                  "role": "student",
                  "phone": "+63 917 482 1034",
                  "address": "42 Katipunan Ave",
                  "city": "Quezon City",
                  "country": "Philippines"
                },
                "faculty": null,
                "student": {
                  "id": 9,
                  "student_id": "2024-00123",
                  "first_name": "Ada",
                  "last_name": "Santos",
                  "middle_name": "M.",
                  "email": "ada@school.edu",
                  "gender": "Female",
                  "birth_date": "2005-08-14",
                  "civil_status": "Single",
                  "nationality": "Filipino",
                  "formatted_academic_year": "2nd Year",
                  "course": {"id": 1, "code": "BSCS", "title": "BS Computer Science"},
                  "contacts": {
                    "emergency_contact_name": "Elena Santos",
                    "emergency_contact_phone": "+63 917 555 0198",
                    "emergency_contact_relationship": "Mother"
                  },
                  "education": {
                    "high_school": "QC Science High",
                    "high_school_year_graduated": "2022",
                    "senior_high_school": "QC Science SHS",
                    "senior_high_year_graduated": "2024"
                  },
                  "parents": {
                    "father_name": "Roberto Santos",
                    "mother_name": "Elena Santos"
                  }
                }
              }
            }
        """.trimIndent()

        val snapshot = assertNotNull(parseUserProfileSnapshot(json))
        assertEquals("Ada Santos", snapshot.name)
        assertEquals("ada@school.edu", snapshot.email)
        assertEquals("42 Katipunan Ave, Quezon City, Philippines", snapshot.fullLocation)
        assertNull(snapshot.faculty)
        val student = assertNotNull(snapshot.student)
        assertEquals("2024-00123", student.studentId)
        assertEquals("BS Computer Science", student.courseTitle)
        assertEquals("Elena Santos", student.emergencyContactName)
        assertEquals("Mother", student.emergencyContactRelationship)
        assertEquals("QC Science SHS", student.seniorHighSchool)
        assertEquals("Roberto Santos", student.fatherName)
    }

    @Test
    fun parsesFacultyProfileActiveTokensAndTermPreferences() {
        val profileJson = """
            {
              "data": {
                "user": {
                  "id": 12,
                  "name": "Dr. Ramon Bautista",
                  "email": "ramon@school.edu",
                  "role": "professor",
                  "department": "Computer Science",
                  "position": "Associate Professor"
                },
                "faculty": {
                  "id": 3,
                  "faculty_id_number": "F-2019-004",
                  "first_name": "Ramon",
                  "last_name": "Bautista",
                  "phone_number": "+63 918 320 4419",
                  "department": "Computer Science",
                  "office_hours": "Mon/Wed 1-4 PM",
                  "biography": "Algorithms & Discrete Math",
                  "education": "Ph.D. Computer Science",
                  "courses_taught": ["MATH 102", "CS 201"]
                },
                "student": null
              }
            }
        """.trimIndent()

        val profile = assertNotNull(parseUserProfileSnapshot(profileJson))
        val faculty = assertNotNull(profile.faculty)
        assertEquals("F-2019-004", faculty.facultyIdNumber)
        assertEquals("Mon/Wed 1-4 PM", faculty.officeHours)
        assertEquals(listOf("MATH 102", "CS 201"), faculty.coursesTaught)

        val tokensJson = """
            {
              "data": [
                {
                  "id": 17,
                  "name": "KoAkademy Android",
                  "abilities": ["mobile:read", "mobile:write"],
                  "created_at": "2026-12-01T08:30:00Z",
                  "last_used_at": "2026-12-01T12:45:00Z"
                }
              ]
            }
        """.trimIndent()
        val tokens = parseActiveDeviceTokens(tokensJson)
        assertEquals(1, tokens.size)
        assertEquals(17, tokens.first().id)
        assertEquals("KoAkademy Android", tokens.first().name)
        assertEquals("2026-12-01 · 12:45", tokens.first().lastUsedAt)

        val prefsJson = """
            {
              "data": {
                "current_semester": 2,
                "current_school_year_start": 2026,
                "current_school_year_string": "2026-2027"
              }
            }
        """.trimIndent()
        val prefs = assertNotNull(parseUserTermPreferences(prefsJson))
        assertEquals(2, prefs.currentSemester)
        assertEquals(2026, prefs.schoolYearStart)
        assertEquals("2026-2027", prefs.schoolYearLabel)
    }

    @Test
    fun buildsAccountAndStudentPersonalUpdatePayloadsAndUpdatesSnapshot() {
        val base = UserProfileSnapshot(
            id = "101",
            name = "Ada Santos",
            email = "ada@school.edu",
            role = "student",
            student = StudentProfileDetails(studentId = "2024-00123", fullName = "Ada Santos"),
        )
        val (initialPct, initialMissing) = base.completeness()
        assertEquals(0, initialPct)
        assertEquals(5, initialMissing.size)

        val accountPayload = UserProfileUpdatePayload(
            name = "Ada M. Santos",
            email = "ada.m@school.edu",
            phone = "+63 917 482 1034",
            address = "42 Katipunan Ave",
            city = "Quezon City",
            country = "Philippines",
            bio = "CS sophomore",
        )
        val accountJson = assertNotNull(parseKoJson(buildUserProfileUpdateJson(accountPayload)) as? KoJson.Obj)
        assertEquals("Ada M. Santos", accountJson.str("name"))
        assertEquals("Quezon City", accountJson.str("city"))

        val personalPayload = StudentPersonalUpdatePayload(
            birthDate = "2005-08-14",
            gender = "Female",
            civilStatus = "Single",
            nationality = "Filipino",
            emergencyContactName = "Elena Santos",
            emergencyContactPhone = "+63 917 555 0198",
            emergencyContactRelationship = "Mother",
        )
        val personalJson = assertNotNull(parseKoJson(buildStudentPersonalUpdateJson(personalPayload)) as? KoJson.Obj)
        assertEquals("2005-08-14", personalJson.str("birth_date"))
        assertEquals("Elena Santos", personalJson.str("emergency_contact_name"))

        val updated = base
            .withAccountUpdate(accountPayload)
            .withStudentPersonalUpdate(personalPayload)
        assertEquals("Ada M. Santos", updated.name)
        assertEquals("42 Katipunan Ave, Quezon City, Philippines", updated.fullLocation)
        assertEquals("Elena Santos", updated.student?.emergencyContactName)
        val (updatedPct, remainingMissing) = updated.completeness()
        assertEquals(100, updatedPct)
        assertEquals(emptyList(), remainingMissing)
    }
}

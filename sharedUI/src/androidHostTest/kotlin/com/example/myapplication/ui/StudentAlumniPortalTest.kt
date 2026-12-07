package com.example.myapplication.ui

import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.tabsFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudentAlumniPortalTest {

    @Test
    fun parsesGraduatedPortalPayloadWithAlumniMetadataAndCampusEvents() {
        val raw = """
            {
              "data": {
                "student": {
                  "id": 7,
                  "student_id": "20210007",
                  "full_name": "Marco Villanueva",
                  "email": "marco@koakademy.edu",
                  "program": "Bachelor of Science in Computer Science",
                  "year_level": "4th Year",
                  "section": "Class of 2025"
                },
                "term": "First Semester · A.Y. 2026 - 2027",
                "term_short": "First Semester",
                "school_year": "2026 - 2027",
                "semester": 1,
                "is_enrolled_current_term": false,
                "enrollment_state": "graduated",
                "enrollment_status": {
                  "state": "graduated",
                  "is_enrolled_current_term": false,
                  "has_past_history": true,
                  "can_self_enroll": false,
                  "student_status": "graduated",
                  "student_status_label": "Graduated",
                  "headline": "Class of 2025 · Alumni",
                  "message": "Your permanent academic record and alumni services remain available here.",
                  "digital_id_valid": false,
                  "digital_id_badge": "Alumni · Class of 2025",
                  "alumni": {
                    "year_graduated": 2025,
                    "graduation_school_year": "2024 - 2025",
                    "graduation_semester": 2,
                    "graduation_term_label": "Second Semester · A.Y. 2024 - 2025",
                    "employment_status": "employed",
                    "employment_status_label": "Employed",
                    "employer_name": "KoAkademy Labs",
                    "employment_date": "2025-07-01",
                    "employed_by_institution": true,
                    "clearance_status": "cleared",
                    "unpaid_balance": 0.0,
                    "unpaid_balance_formatted": "₱0.00",
                    "has_unpaid_balance": false,
                    "has_active_holds": false,
                    "career_profile_complete": true
                  }
                },
                "courses": [],
                "previous_term_label": "Second Semester · A.Y. 2024 - 2025",
                "previous_term_courses": [],
                "checklist": {
                  "summary": {
                    "overall_gwa": "1.48",
                    "total_units": 152,
                    "completed_units": 152
                  },
                  "years": []
                },
                "finance_enabled": true,
                "finance": {
                  "currency": "₱",
                  "tuition_total": 25000,
                  "tuition_paid": 25000,
                  "tuition_balance": "₱0.00",
                  "tuition_due": "Settled"
                },
                "announcements": [],
                "events": [
                  {
                    "id": 91,
                    "title": "Grand Alumni Homecoming 2026",
                    "description": "Reconnect with batchmates and faculty.",
                    "category": "Alumni",
                    "location": "Main Auditorium",
                    "date_label": "Dec 18, 2026",
                    "time_label": "6:00 PM – 9:00 PM",
                    "requires_rsvp": true,
                    "rsvp_status": "attending",
                    "is_attending": true,
                    "attendees_count": 48,
                    "max_attendees": 200
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = parseStudentPortalFromObj(parseKoJson(raw) as KoJson.Obj)
        assertNotNull(parsed)
        assertEquals(StudentEnrollmentState.Graduated, parsed.enrollmentStatus.state)
        assertTrue(parsed.isGraduated)
        assertFalse(parsed.isEnrolledCurrentTerm)
        assertFalse(parsed.enrollmentStatus.digitalIdValid)
        assertEquals("Alumni · Class of 2025", parsed.enrollmentStatus.digitalIdBadge)

        val alumni = parsed.effectiveAlumniProfile
        assertNotNull(alumni)
        assertEquals(2025, alumni.yearGraduated)
        assertEquals("Class of 2025", alumni.classLabel)
        assertEquals("employed", alumni.employmentStatus)
        assertEquals("KoAkademy Labs", alumni.employerName)
        assertTrue(alumni.employedByInstitution)
        assertFalse(alumni.hasUnpaidBalance)
        assertTrue(alumni.careerProfileComplete)

        assertEquals(1, parsed.events.size)
        val ev = parsed.events.first()
        assertEquals(91L, ev.id)
        assertEquals("Grand Alumni Homecoming 2026", ev.title)
        assertTrue(ev.isAttending)
        assertEquals(48, ev.attendeesCount)
        assertEquals(200, ev.maxAttendees)
    }

    @Test
    fun swapsBottomDockTabsForGraduatedStudentsWithoutAffectingEnrolledStudents() {
        val inst = InstitutionDirectory.defaultPreview()
        val normalTabs = tabsFor(PortalRole.Student, inst, isGraduatedStudent = false)
        assertEquals(
            listOf(
                PortalTab.StudentHome,
                PortalTab.StudentSchedule,
                PortalTab.StudentGrades,
                PortalTab.StudentFinance,
            ),
            normalTabs,
        )

        val alumniTabs = tabsFor(PortalRole.Student, inst, isGraduatedStudent = true)
        assertEquals(
            listOf(
                PortalTab.StudentHome,
                PortalTab.StudentRecords,
                PortalTab.StudentServices,
                PortalTab.StudentFinance,
            ),
            alumniTabs,
        )
    }

    @Test
    fun parsesAlumniCareerUpdateAndEventRsvpResponses() {
        val careerJson = """
            {
              "message": "Career profile updated successfully.",
              "data": {
                "alumni": {
                  "year_graduated": 2025,
                  "employment_status": "further_study",
                  "employment_status_label": "Pursuing Further Study",
                  "employer_name": "UP Diliman MSCS",
                  "employment_date": "2026-08-15",
                  "employed_by_institution": false,
                  "unpaid_balance": 1500.0,
                  "unpaid_balance_formatted": "₱1,500.00",
                  "has_unpaid_balance": true,
                  "career_profile_complete": true
                }
              }
            }
        """.trimIndent()
        val updated = parseAlumniCareerUpdateResponse(careerJson)
        assertNotNull(updated)
        assertEquals("further_study", updated.employmentStatus)
        assertEquals("UP Diliman MSCS", updated.employerName)
        assertTrue(updated.hasUnpaidBalance)
        assertTrue(updated.careerProfileComplete)

        val rsvpJson = """
            {
              "message": "RSVP confirmed — see you there!",
              "data": {
                "id": 91,
                "rsvp_status": "attending",
                "is_attending": true,
                "attendees_count": 49
              }
            }
        """.trimIndent()
        val rsvp = parseCampusEventRsvpResponse(rsvpJson)
        assertNotNull(rsvp)
        assertEquals(91L, rsvp.eventId)
        assertTrue(rsvp.isAttending)
        assertEquals(49, rsvp.attendeesCount)
        assertNull(parseCampusEventRsvpResponse("not json"))
    }

    @Test
    fun buildsStructuredRegistrarCredentialRequestTicketPayload() {
        val tor = OfficialRegistrarCredentialPresets.first { it.id == "tor" }
        val (subject, body) = buildCredentialRequestTicketPayload(
            preset = tor,
            copies = 2,
            purpose = "Employment",
            releaseMethod = "Campus Pickup",
            notes = "Please include dry seal for PRC.",
            studentId = "20210007",
            program = "BS Computer Science",
            yearGraduated = 2025,
            hasUnpaidBalance = true,
            unpaidBalanceFormatted = "₱2,500.00",
        )
        assertEquals("Registrar: Official Transcript of Records (TOR) (2 copies)", subject)
        assertTrue("Quantity: 2 copies" in body)
        assertTrue("Purpose: Employment" in body)
        assertTrue("Release Preference: Campus Pickup" in body)
        assertTrue("Class of 2025" in body)
        assertTrue("₱2,500.00 remaining balance" in body)
        assertTrue("Please include dry seal for PRC." in body)
    }

    @Test
    fun parsesFirstClassCredentialRequestListAndCreatedResponse() {
        val listJson = """
            {
              "data": {
                "requests": [
                  {
                    "id": 42,
                    "reference_number": "CR-2026-00001",
                    "credential_type": "official_tor",
                    "credential_label": "Official Transcript of Records (TOR)",
                    "credential_short_label": "Official TOR",
                    "copies": 2,
                    "purpose": "Employment",
                    "release_method": "campus_pickup",
                    "release_method_label": "Registrar Counter Pickup",
                    "status": "ready_for_pickup",
                    "status_label": "Ready for Pickup",
                    "is_open": true,
                    "can_cancel": false,
                    "clearance_status": "cleared",
                    "fee_amount_formatted": "₱350.00",
                    "or_number": "OR-2026-901",
                    "pickup_instructions": "Claim at Window 2 with valid ID.",
                    "expected_release_label": "Dec 14, 2026",
                    "created_at_label": "Dec 7, 2026 · 10:00 AM"
                  }
                ]
              }
            }
        """.trimIndent()

        val list = parseStudentCredentialRequestsResponse(listJson)
        assertNotNull(list)
        assertEquals(1, list.size)
        val item = list.first()
        assertEquals(42L, item.id)
        assertEquals("CR-2026-00001", item.referenceNumber)
        assertEquals("ready_for_pickup", item.status)
        assertEquals("Ready for Pickup", item.statusLabel)
        assertFalse(item.canCancel)
        assertEquals("₱350.00", item.feeAmountFormatted)
        assertEquals("OR-2026-901", item.orNumber)
        assertEquals("Claim at Window 2 with valid ID.", item.pickupInstructions)

        val createdJson = """
            {
              "message": "Credential request CR-2026-00002 submitted.",
              "created_request": {
                "id": 43,
                "reference_number": "CR-2026-00002",
                "credential_type": "diploma_copy",
                "credential_label": "Diploma / Certified True Copy",
                "credential_short_label": "Diploma Copy",
                "copies": 1,
                "purpose": "Personal Copy",
                "release_method": "courier",
                "release_method_label": "Courier Delivery",
                "status": "pending",
                "status_label": "Pending Review",
                "is_open": true,
                "can_cancel": true
              }
            }
        """.trimIndent()
        val created = parseCreatedCredentialRequestResponse(createdJson)
        assertNotNull(created)
        assertEquals("CR-2026-00002", created.referenceNumber)
        assertTrue(created.canCancel)
        assertEquals("authorized_representative", releaseMethodApiValue("Authorized Representative"))
        assertEquals("courier", releaseMethodApiValue("Courier / Mail"))
        assertEquals("campus_pickup", releaseMethodApiValue("Campus Pickup"))
        assertEquals("official_tor", OfficialRegistrarCredentialPresets.first { it.id == "tor" }.apiCredentialType)
    }
}

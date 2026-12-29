package com.example.myapplication.ui

import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.AdminApprovalCategory
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.GradingItem
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.ReceiptMetadataParser
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.ui.admin.isBatchApprovalEligible
import com.example.myapplication.ui.faculty.openExcuseAttachmentAction
import com.example.myapplication.ui.faculty.resolveExcuseAttachmentLabel
import com.example.myapplication.ui.faculty.resolveNextUngradedAfterSave
import com.example.myapplication.ui.portal.SubmissionDraftStore
import com.example.myapplication.ui.portal.buildFacultyRecurringSeries
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductivityPlatformMobileTest {

    @Test
    fun facultyPortalEndpointParsesRealAttendanceDeadlinesSundayAndHonorsEtag304(): Unit = runBlocking {
        var sawIfNoneMatch: String? = null
        var requests = 0
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            requests++
            sawIfNoneMatch = exchange.requestHeaders.getFirst("If-None-Match")
            if (exchange.requestURI.path == "/api/v1/faculty/portal" && sawIfNoneMatch == "\"fac-etag-1\"") {
                exchange.responseHeaders.add("ETag", "\"fac-etag-1\"")
                exchange.sendResponseHeaders(304, -1)
                exchange.close()
                return@createContext
            }
            val json = """
                {
                  "data": {
                    "term": "Summer Term · A.Y. 2026-2027",
                    "school_year": "2026-2027",
                    "semester": 3,
                    "department": "Computer Science",
                    "faculty_name": "Prof. Maria Reyes",
                    "faculty_id_number": "FAC-001",
                    "today": "Sun",
                    "grading_deadline_notice": "Department final encoding closes May 28 at 6:00 PM.",
                    "classes": [
                      {
                        "id": 42,
                        "subject_code": "CS 301",
                        "subject_title": "Operating Systems",
                        "section": "BSCS-3A",
                        "room": { "name": "Lab 4" },
                        "schedules": [
                          { "day_of_week": "Sunday", "start_time": "09:00", "end_time": "12:00", "room": { "name": "Lab 4" } }
                        ],
                        "students": [
                          {
                            "enrollment_id": 1001,
                            "student_id": "2024-001",
                            "full_name": "Santos, Ada",
                            "attendance_percent": 95,
                            "attendance": { "present": 19, "late": 0, "absent": 1, "excused": 0, "total_recorded": 20, "percent": 95 },
                            "at_risk": false,
                            "at_risk_signals": [],
                            "grades": { "total_average": 1.25 }
                          },
                          {
                            "enrollment_id": 1002,
                            "student_id": "2024-002",
                            "full_name": "Cruz, Ben",
                            "attendance_percent": 62,
                            "attendance": { "present": 6, "late": 2, "absent": 5, "excused": 0, "total_recorded": 13, "percent": 62 },
                            "at_risk": true,
                            "at_risk_signals": ["Low attendance (62%)", "Failing midterm (3.50)"],
                            "grades": { "total_average": 3.50 }
                          }
                        ]
                      }
                    ],
                    "grading_queue": [
                      {
                        "section_code": "CS 301",
                        "activity": "Lab 3: Process Scheduler",
                        "student_name": "Ada Santos",
                        "submitted_at": "2h ago",
                        "status": "needs_review",
                        "attachments_count": 1,
                        "content_preview": "Turned in",
                        "class_id": 42,
                        "post_id": 88,
                        "submission_id": 501,
                        "total_points": 100
                      }
                    ],
                    "deadlines": [
                      { "label": "Encode Summer Midterms", "due_label": "May 14, 2027 · 5:00 PM", "urgent": true }
                    ],
                    "messages": [
                      {
                        "sender": "Ada Santos",
                        "role": "Student",
                        "subject": "Question on Lab 3",
                        "preview": "Clarification on rubric",
                        "body": "Should we include round-robin?",
                        "timestamp": "10m ago",
                        "unread": true,
                        "class_id": 42,
                        "post_id": 88
                      }
                    ]
                  }
                }
            """.trimIndent().toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.responseHeaders.add("ETag", "\"fac-etag-1\"")
            exchange.sendResponseHeaders(200, json.size.toLong())
            exchange.responseBody.use { it.write(json) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val fallback = PortalAccount(id = "FAC-001", name = "Prof", role = PortalRole.Faculty, affiliation = "Computer Science")

            val first = fetchFacultyPortalFromServer(base, "tok", fallback, ifNoneMatch = null)
            assertIs<KoPortalSyncResult.Success<com.example.myapplication.portal.FacultyPortalData>>(first)
            assertEquals("\"fac-etag-1\"", first.etag)
            assertEquals(ClassDay.Sun, first.data.today)
            assertEquals("Department final encoding closes May 28 at 6:00 PM.", first.data.gradingDeadlineNotice)
            assertEquals(1, first.data.sections.size)
            val sec = first.data.sections.first()
            assertEquals(ClassDay.Sun, sec.sessions.first().day)
            val ben = sec.roster.first { it.id == "2024-002" }
            assertEquals(62, ben.attendancePercent)
            assertTrue(ben.attendanceRecorded)
            assertEquals(5, ben.absences)
            assertEquals(RosterStanding.AtRisk, ben.standing)
            assertEquals(2, ben.atRiskSignals.size)
            assertEquals(1, first.data.gradingQueue.size)
            assertEquals(1, first.data.deadlines.size)
            assertTrue(first.data.deadlines.first().urgent)

            val second = fetchFacultyPortalFromServer(base, "tok", fallback, ifNoneMatch = first.etag)
            assertIs<KoPortalSyncResult.NotModified>(second)
            assertEquals(2, requests)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun offlineMutationQueueUsesUniqueIdsReplaysGateAndAttendanceAndHandles401And404(): Unit = runBlocking {
        val capturedCalls = mutableListOf<Pair<String, String>>()
        var authExpired = false
        var return404ForApproval = false

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val effectiveMethod = exchange.requestHeaders.getFirst("X-HTTP-Method-Override")?.trim()?.uppercase()
                ?: exchange.requestMethod
            val key = "$effectiveMethod ${exchange.requestURI.rawPath}"
            val body = exchange.requestBody.bufferedReader().use { it.readText() }
            capturedCalls += key to body

            if (authExpired) {
                val err = """{"message":"Unauthenticated."}""".toByteArray()
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(401, err.size.toLong())
                exchange.responseBody.use { it.write(err) }
                return@createContext
            }

            if (return404ForApproval && key.contains("/admin/approvals/")) {
                val err = """{"message":"Approval no longer exists."}""".toByteArray()
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(404, err.size.toLong())
                exchange.responseBody.use { it.write(err) }
                return@createContext
            }

            val resp = when {
                key == "POST /api/v1/admin/gate-logs" ->
                    """{"data":{"id":99,"student_id":"2024-001","full_name":"Ada Santos","status":"verified","note":"Cleared","synced_to_server":true}}"""
                key == "POST /api/faculty/classes/42/attendance/sessions" ->
                    """{"data":{"id":777,"session_date":"2026-12-29"}}"""
                key == "POST /api/faculty/classes/42/attendance/sessions/777/records" ->
                    """{"message":"Saved 2 attendance records."}"""
                else -> """{"message":"ok"}"""
            }.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, resp.size.toLong())
            exchange.responseBody.use { it.write(resp) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val prefs = InMemoryAppPreferences()
            val queue = OfflineMutationQueueController(prefs)

            // 1. Unique UUID IDs even in rapid back-to-back enqueues
            queue.enqueue(
                kind = OfflineMutationKind.GateScan,
                summary = "Gate entry Ada",
                payload = mapOf(
                    "student_id" to "2024-001",
                    "direction" to "exit",
                    "gate_label" to "North Gate",
                    "checkpoint_type" to "gate_entry",
                    "scanned_at" to "2026-12-29T08:15:00Z",
                    "client_scan_id" to "scan-uuid-1",
                ),
            )
            queue.enqueue(
                kind = OfflineMutationKind.FacultyAttendance,
                summary = "CS 301 Roll Call",
                payload = mapOf(
                    "class_id" to "42",
                    "session_date" to "2026-12-29",
                    "records_json" to """[{"enrollment_id":1001,"status":"present"},{"enrollment_id":1002,"status":"excused"}]""",
                ),
            )
            assertEquals(2, queue.pending.size)
            assertNotEquals(queue.pending[0].id, queue.pending[1].id)

            // 2. Replay succeeds and preserves offline scanned_at + direction + excused attendance
            val synced = queue.flush(base, "tok", isNetworkAvailable = { true })
            assertEquals(2, synced)
            assertTrue(queue.pending.isEmpty())
            val gateCall = capturedCalls.first { it.first == "POST /api/v1/admin/gate-logs" }
            assertTrue(gateCall.second.contains("2026-12-29T08:15:00Z"))
            assertTrue(gateCall.second.contains("\"direction\":\"exit\""))
            assertTrue(gateCall.second.contains("scan-uuid-1"))
            val attRecCall = capturedCalls.first { it.first == "POST /api/faculty/classes/42/attendance/sessions/777/records" }
            assertTrue(attRecCall.second.contains("\"excused\""))

            // 3. HTTP 401 pauses queue without discarding pending items
            authExpired = true
            queue.enqueue(
                kind = OfflineMutationKind.FacultyAttendance,
                summary = "Queued while token expired",
                payload = mapOf(
                    "class_id" to "42",
                    "session_date" to "2026-12-30",
                    "records_json" to """[{"enrollment_id":1001,"status":"late"}]""",
                ),
            )
            val synced401 = queue.flush(base, "expired_tok", isNetworkAvailable = { true })
            assertEquals(0, synced401)
            assertTrue(queue.requiresReauth)
            assertEquals(1, queue.pending.size)
            queue.clearAll()

            // 4. HTTP 404 drops stale approval permanently instead of infinite retry
            authExpired = false
            return404ForApproval = true
            queue.enqueue(
                kind = OfflineMutationKind.ApprovalDecision,
                summary = "Approve deleted item",
                payload = mapOf("approval_id" to "AP-999", "decision" to "approved"),
            )
            val synced404 = queue.flush(base, "tok", isNetworkAvailable = { true })
            assertEquals(0, synced404)
            assertTrue(queue.pending.isEmpty())
            assertNotNull(queue.lastPermanentError)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun notificationPreferenceGateAndQuietHoursAndCurrencyGuardBehaveAccurately() {
        val lateNight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 30)
        }
        val earlyMorning = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 6)
            set(Calendar.MINUTE, 15)
        }
        val daytime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
        }

        // Disabled category blocks alert even during daytime
        assertFalse(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = false,
                notifyAnnouncements = true,
                notifyDues = true,
                notifyLms = true,
                channelId = CHANNEL_ACADEMIC,
                type = "grades_published",
                nowCalendar = daytime,
            ),
        )
        assertFalse(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = true,
                notifyAnnouncements = true,
                notifyDues = true,
                notifyLms = false,
                channelId = CHANNEL_ACADEMIC,
                type = "lms_submission",
                nowCalendar = daytime,
            ),
        )

        // Quiet hours block non-urgent overnight, allow daytime, and allow urgent overnight
        assertFalse(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = true,
                notifyAnnouncements = true,
                notifyDues = true,
                quietHoursStart = "22:00",
                quietHoursEnd = "07:00",
                channelId = CHANNEL_ANNOUNCEMENTS,
                type = "announcement",
                priority = "normal",
                nowCalendar = lateNight,
            ),
        )
        assertFalse(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = true,
                notifyAnnouncements = true,
                notifyDues = true,
                quietHoursStart = "22:00",
                quietHoursEnd = "07:00",
                channelId = CHANNEL_FINANCE,
                type = "tuition_due",
                priority = "normal",
                nowCalendar = earlyMorning,
            ),
        )
        assertTrue(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = true,
                notifyAnnouncements = true,
                notifyDues = true,
                quietHoursStart = "22:00",
                quietHoursEnd = "07:00",
                channelId = CHANNEL_ANNOUNCEMENTS,
                type = "emergency_suspension",
                priority = "urgent",
                nowCalendar = lateNight,
            ),
        )
        assertTrue(
            shouldAllowIncomingPushNotification(
                notifyClasses = true,
                notifyGrades = true,
                notifyAnnouncements = true,
                notifyDues = true,
                quietHoursStart = "22:00",
                quietHoursEnd = "07:00",
                channelId = CHANNEL_ANNOUNCEMENTS,
                type = "announcement",
                priority = "normal",
                nowCalendar = daytime,
            ),
        )

        // Currency parser guards tuition due alarm when balance is 0 or dash
        assertEquals(0.0, parsePositiveCurrencyAmount("₱0.00"))
        assertEquals(0.0, parsePositiveCurrencyAmount("—"))
        assertEquals(0.0, parsePositiveCurrencyAmount("Paid"))
        assertEquals(12450.5, parsePositiveCurrencyAmount("₱12,450.50"))
    }

    @Test
    fun profileEmailReauthSummerTermAndCalendarFeedAndAiCopilotAndStudentAttendanceWork(): Unit = runBlocking {
        var lastPutProfileBody = ""
        var lastAiBody = ""
        var lastCheckInBody = ""

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val effectiveMethod = exchange.requestHeaders.getFirst("X-HTTP-Method-Override")?.trim()?.uppercase()
                ?: exchange.requestMethod
            val key = "$effectiveMethod ${exchange.requestURI.rawPath}"
            val reqBody = exchange.requestBody.bufferedReader().use { it.readText() }
            val resp = when (key) {
                "PUT /api/v1/profile/me" -> {
                    lastPutProfileBody = reqBody
                    """{"data":{"user":{"id":10,"name":"Ada Santos","email":"ada@school.edu","email_verified":true,"pending_email_change":{"new_email":"ada.new@school.edu","expires_at":"2026-12-30T10:00:00Z"}}}}"""
                }
                "POST /api/v1/profile/email-change/reauth-code" ->
                    """{"message":"Verification code sent to your current email."}"""
                "DELETE /api/v1/profile/email-change" ->
                    """{"message":"Pending email change cancelled."}"""
                "GET /api/settings/user/preferences" ->
                    """{"data":{"current_school_year_start":2026,"current_semester":3,"current_school_year_string":"2026-2027"}}"""
                "GET /api/v1/profile/calendar-feed" ->
                    """{"data":{"enabled":true,"feed_url":"https://campus.test/cal/abc.ics","webcal_url":"webcal://campus.test/cal/abc.ics"}}"""
                "GET /api/v1/ai/agents" ->
                    """{"data":{"agents":[{"key":"admin_executive","label":"Executive Copilot","subtitle":"Campus ops","suggestions":["Check holds"]}]}}"""
                "POST /api/v1/ai/chat" -> {
                    lastAiBody = reqBody
                    """{"data":{"conversation_id":"conv-7","agent":"admin_executive","status":"approval_required","mode":"agent","answer":"Ready to release hold.","tool_calls":[{"id":"tc1","name":"release_student_hold","status":"pending","successful":true}],"pending_approvals":[{"approval_id":"appr-1","tool":"release_student_hold","reason":"Modifies student hold","arguments":{"student":"2024-001"}}]}}"""
                }
                "GET /api/v1/student/classes/42/attendance" ->
                    """{"data":{"class_id":42,"subject_code":"CS 301","section":"BSCS-3A","summary":{"present":8,"late":1,"absent":1,"excused":1,"total_sessions":11,"attendance_percent":91},"sessions":[{"session_id":5,"session_date":"2026-12-28","topic":"Threads","status":"excused","remarks":"Medical note"}]}}"""
                "POST /api/v1/student/classes/42/attendance/check-in" -> {
                    lastCheckInBody = reqBody
                    """{"message":"Attendance recorded as Present."}"""
                }
                else -> """{"message":"ok"}"""
            }.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, resp.size.toLong())
            exchange.responseBody.use { it.write(resp) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"

            // Email reauth + pending change
            val codeRes = sendEmailChangeReauthCode(base, "tok")
            assertIs<KoApiResult.Success<String>>(codeRes)
            val updRes = updateUserProfile(
                base,
                "tok",
                UserProfileUpdatePayload(
                    name = "Ada Santos",
                    email = "ada.new@school.edu",
                    currentPassword = "secret-password",
                    reauthCode = "654321",
                ),
            )
            assertIs<KoApiResult.Success<UserProfileSnapshot?>>(updRes)
            assertTrue(lastPutProfileBody.contains("\"current_password\":\"secret-password\""))
            assertTrue(lastPutProfileBody.contains("\"reauth_code\":\"654321\""))
            assertEquals("ada.new@school.edu", updRes.value?.pendingEmailChange)

            val cancelRes = cancelPendingEmailChange(base, "tok")
            assertIs<KoApiResult.Success<String>>(cancelRes)

            // Summer term (semester == 3) preserved without clamping to 2
            val termRes = fetchUserTermPreferences(base, "tok")
            assertIs<KoApiResult.Success<UserTermPreferences>>(termRes)
            assertEquals(3, termRes.value.currentSemester)

            // Calendar feed
            val calRes = fetchCalendarFeedUrls(base, "tok")
            assertIs<KoApiResult.Success<CalendarFeedInfo>>(calRes)
            assertEquals("webcal://campus.test/cal/abc.ics", calRes.value.webcalUrl)

            // AI Copilot
            val agentsRes = fetchAiCopilotAgents(base, "tok")
            assertTrue(agentsRes.isSuccess)
            assertEquals("admin_executive", agentsRes.getOrThrow().first().key)
            val chatRes = sendAiCopilotMessage(
                serverUrl = base,
                token = "tok",
                agentKey = "admin_executive",
                message = "Release hold for Ada",
                decisions = mapOf("appr-1" to "approve"),
            )
            assertTrue(chatRes.isSuccess)
            val reply = chatRes.getOrThrow()
            assertEquals("conv-7", reply.conversationId)
            assertEquals("Ready to release hold.", reply.answer)
            assertEquals("agent", reply.mode)
            assertEquals(1, reply.pendingApprovals.size)
            assertEquals("release_student_hold", reply.pendingApprovals.first().tool)
            assertTrue(lastAiBody.contains("\"appr-1\":{\"action\":\"approve\"}"))

            // Student attendance log & QR/code check-in
            val attRes = fetchStudentClassAttendance(base, "tok", 42L)
            assertIs<KoApiResult.Success<StudentClassAttendanceLog>>(attRes)
            assertEquals(91, attRes.value.attendancePercent)
            assertEquals(1, attRes.value.excused)
            assertEquals("excused", attRes.value.sessions.first().status)

            val checkInRes = submitStudentQrCheckIn(base, "tok", 42L, code = "482910")
            assertIs<KoApiResult.Success<String>>(checkInRes)
            assertTrue(lastCheckInBody.contains("482910"))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun receiptParserDraftStoreOfflineDeltaSearchDeadlineTimezoneAndHybridAccountCacheWork() {
        // 1. Receipt OCR/text parser (GCash + Bank OR + empty input)
        val gcash = ReceiptMetadataParser.parse(
            "GCash Express Send Ref No. 9012 456 789012 Amount PHP 5,250.75 Date Dec 10, 2026",
        )
        assertTrue(gcash.hasAnyField)
        assertEquals("9012456789012", gcash.referenceNumber)
        assertEquals(5250.75, gcash.amount)
        assertEquals("2026-12-10", gcash.paymentDate)
        assertEquals("GCash", gcash.channel)

        val bdo = ReceiptMetadataParser.parse("BDO InstaPay Transaction ID: BDO-8829104 Paid ₱12,000.00 on 2026-12-11")
        assertEquals("BDO-8829104", bdo.referenceNumber)
        assertEquals(12000.0, bdo.amount)
        assertEquals("2026-12-11", bdo.paymentDate)
        assertEquals("InstaPay", bdo.channel)

        // Regression: un-commad 5-digit amounts must NOT truncate to first 3 digits
        val uncommad = ReceiptMetadataParser.parse("Paid PHP 15000.00 via Maya Ref No. MY-994012 on Dec 12, 2026")
        assertEquals(15000.0, uncommad.amount)
        assertEquals("MY-994012", uncommad.referenceNumber)
        assertEquals("2026-12-12", uncommad.paymentDate)
        assertEquals("Maya", uncommad.channel)

        // Regression: multiline non-digit label word must not be misread as reference, and invalid day rejected
        val noise = ReceiptMetadataParser.parse("Ref No.\nPayment confirmed on Dec 99, 2026")
        assertEquals(null, noise.referenceNumber)
        assertEquals(null, noise.paymentDate)

        assertFalse(ReceiptMetadataParser.parse("Hello world").hasAnyField)

        // 2. Offline submission drafts & pinned attachments store
        val prefs = InMemoryAppPreferences()
        SubmissionDraftStore.saveDraft(prefs, 10L, 20L, "My draft essay paragraph")
        assertEquals("My draft essay paragraph", SubmissionDraftStore.getDraft(prefs, 10L, 20L))
        assertEquals("", SubmissionDraftStore.getDraft(prefs, 10L, 21L))
        SubmissionDraftStore.clearDraft(prefs, 10L, 20L)
        assertEquals("", SubmissionDraftStore.getDraft(prefs, 10L, 20L))

        assertTrue(SubmissionDraftStore.togglePinned(prefs, "https://campus.test/syllabus.pdf"))
        assertTrue("https://campus.test/syllabus.pdf" in SubmissionDraftStore.getPinnedUrls(prefs))
        assertFalse(SubmissionDraftStore.togglePinned(prefs, "https://campus.test/syllabus.pdf"))
        assertTrue(SubmissionDraftStore.getPinnedUrls(prefs).isEmpty())

        // 3. Offline Admin delta local search across students (program), classes (subject_title), holds & gate logs
        val deltaJson = """
            {
              "data": {
                "students": { "upserts": [{ "id": "1", "student_id": "2026-001", "full_name": "Ada Santos", "program": "BSCS" }] },
                "classes": { "upserts": [{ "id": "2", "subject_code": "CS301", "subject_title": "Operating Systems", "section": "BSCS-3A", "faculty_name": "Prof. Cruz" }] },
                "holds": { "upserts": [{ "id": "9", "title": "Library Book Overdue", "student_name": "Ben Cruz", "office": "library", "status": "active" }] },
                "gate_logs": { "upserts": [{ "id": "4", "student_id": "2026-001", "student_name": "Ada Santos", "gate_label": "North Gate", "direction": "entry", "status": "verified" }] }
              }
            }
        """.trimIndent()
        val hitsAda = searchLocalAdminDelta(deltaJson, "BSCS")
        assertTrue(hitsAda.any { it.category == "Student" && it.title == "Ada Santos" })
        assertTrue(hitsAda.any { it.category == "Class" && it.title == "CS301" })
        val hitsHold = searchLocalAdminDelta(deltaJson, "Library")
        assertEquals(1, hitsHold.size)
        assertEquals("Hold", hitsHold.first().category)

        // 4. Timezone-aware ISO-8601 deadline parsing (UTC Z vs +08:00 represent identical instant)
        val utcMs = ClassScheduleReminderScheduler.parseDeadlineIsoMillis("2026-12-15T10:00:00Z")
        val manilaMs = ClassScheduleReminderScheduler.parseDeadlineIsoMillis("2026-12-15T18:00:00+08:00")
        assertNotNull(utcMs)
        assertEquals(utcMs, manilaMs)

        // 5. Hybrid Dean/Chair account serialization round-trip
        val hybrid = PortalAccount(
            id = "dean@school.edu",
            name = "Dr. Elena Reyes",
            role = PortalRole.Admin,
            affiliation = "Dean · College of Computing",
            canSwitchToFaculty = true,
            canSwitchToAdmin = true,
        )
        val roundTripped = parseCachedAccount(serializeAccountCache(hybrid))
        assertNotNull(roundTripped)
        assertTrue(roundTripped.canSwitchToFaculty)
        assertTrue(roundTripped.canSwitchToAdmin)

        // 6. Faculty recurring calendar series builder
        val facultyData = FacultyPortalData(
            term = "1st Sem 2026-2027",
            department = "CS",
            today = ClassDay.Mon,
            sections = listOf(
                FacultySection(
                    code = "CS301",
                    title = "Operating Systems",
                    program = "BSCS",
                    yearLevel = "3rd Year",
                    schedule = "Mon/Wed 09:00-10:30",
                    room = "Lab 2",
                    enrolled = 30,
                    graded = 10,
                    average = "1.75",
                    atRisk = 2,
                    roster = emptyList(),
                    sessions = listOf(
                        ClassSession(ClassDay.Mon, "09:00", "10:30", "Lab 2"),
                        ClassSession(ClassDay.Wed, "09:00", "10:30", "Lab 2"),
                    ),
                ),
            ),
            gradingQueue = emptyList(),
            messages = emptyList(),
            deadlines = emptyList(),
        )
        val series = buildFacultyRecurringSeries(facultyData, instructorName = "Prof. Reyes")
        assertEquals(1, series.size)
        assertEquals(2, series.first().days.size)
        assertTrue(series.first().rrule.contains("MO"))
        assertTrue(series.first().rrule.contains("WE"))
    }

    @Test
    fun tier1AndTier2RestEndpointsWorkEndToEnd(): Unit = runBlocking {
        val capturedBodies = mutableMapOf<String, String>()
        var guardianHeaderSeen: String? = null
        var guardianQuerySeen: String? = null
        val jobUuid = "01a2c204-bc1a-7570-9fde-ac16248b6273"

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val effectiveMethod = exchange.requestHeaders.getFirst("X-HTTP-Method-Override")?.trim()?.uppercase()
                ?: exchange.requestMethod
            val key = "$effectiveMethod ${exchange.requestURI.rawPath}"
            val reqBody = exchange.requestBody.bufferedReader(Charsets.UTF_8).use { it.readText() }
            capturedBodies[key] = reqBody
            val (status, respText) = when (key) {
                "GET /api/v1/admin/desks" ->
                    200 to """{"data":{"default_desk_id":"registrar","desks":[{"id":"registrar","title":"Registrar Desk","description":"Admissions & records"}]}}"""
                "GET /api/v1/admin/desks/registrar" ->
                    200 to """{"data":{"id":"registrar","title":"Registrar Desk","description":"Records","period_label":"1st Sem","kpis":[{"label":"Active Students","value":1240,"display_value":"1,240","delta_percent":4.5,"description":"Current term"}],"queues":[{"title":"Pending Holds","count":4,"description":"Blocking accounts"}]}}"""
                "GET /api/v1/admin/enrollments" ->
                    200 to """{"data":[{"id":"55","student_name":"Ada Santos","student_id":"2026-001","program":"BSCS","status":"Pending","school_year":"2026 - 2027","semester":1,"balance":5000.0,"next_stage_label":"Verify Academic","allowed_transitions":[{"key":"academic_verify","label":"Verify Academic"}]}]}"""
                "POST /api/v1/admin/enrollments/55/transition" ->
                    if (reqBody.contains("\"transition_key\":\"academic_verify\"")) {
                        200 to """{"message":"Enrollment moved to Verified."}"""
                    } else {
                        422 to """{"message":"Missing transition_key"}"""
                    }
                "GET /api/v1/admin/enrollments/waitlists" ->
                    200 to """{"data":{"term":{"school_year":"2026 - 2027","semester":1},"waitlists":[{"id":7,"student_name":"Ada Santos","subject_code":"CS305","preferred_section":"BSCS-3B","position":1,"status":"waiting"}]}}"""
                "POST /api/v1/admin/enrollments/waitlists/7/promote" ->
                    200 to """{"message":"Promoted from waitlist."}"""
                "POST /api/v1/admin/enrollments/waitlists/auto-assign" ->
                    if (reqBody.contains("\"confirm_entire_term\":true") && reqBody.contains("\"school_year\":\"2026 - 2027\"") && reqBody.contains("\"semester\":1")) {
                        200 to """{"message":"Auto-assign completed: 2 assigned, 0 added to waitlist."}"""
                    } else {
                        422 to """{"message":"Missing term confirmation"}"""
                    }
                "POST /api/v1/admin/enrollments/55/load-changes/9/reject" ->
                    if (reqBody.contains("\"rejection_reason\":")) {
                        200 to """{"message":"Change-of-Load rejected."}"""
                    } else {
                        422 to """{"message":"The rejection reason field is required."}"""
                    }
                "GET /api/v1/active-jobs" ->
                    200 to """{"jobs":[{"id":"$jobUuid","title":"CHED Census Export","status":"failed","percentage":40,"error":{"summary":"Timeout"},"actions":{"can_retry":true,"can_cancel":false,"can_dismiss":true}}],"count":1,"has_active":false}"""
                "POST /api/v1/active-jobs/$jobUuid/retry" ->
                    202 to """{"job":{"id":"$jobUuid","message":"Job re-queued."}}"""
                "GET /api/v1/admin/students/duplicates" ->
                    200 to """{"data":{"clusters":[{"id":"email:ada@s.edu","match_type":"email","match_label":"Exact Email Match","match_value":"ada@s.edu","students":[{"id":10,"student_id":"2026-001","full_name":"Ada Santos","email":"ada@s.edu","program":"BSCS"},{"id":11,"student_id":"2026-001-DUP","full_name":"Ada Santos","email":"ada@s.edu","program":"BSCS"}]}]}}"""
                "POST /api/v1/admin/students/duplicates/merge" ->
                    if (reqBody.contains("\"target_student_id\":10") && reqBody.contains("\"source_student_id\":11")) {
                        200 to """{"message":"Merged duplicate record."}"""
                    } else {
                        422 to """{"message":"Invalid merge payload"}"""
                    }
                "POST /api/v1/faculty/classes/43/clone-blueprint" ->
                    if (reqBody.contains("\"source_class_id\":42")) {
                        201 to """{"message":"Cloned 4 topics and 8 posts."}"""
                    } else {
                        422 to """{"message":"source_class_id required"}"""
                    }
                "PATCH /api/class-enrollments/class/42/bulk-grades" ->
                    if (reqBody.contains("\"enrollment_id\":1001") && !reqBody.contains("\"id\":1001")) {
                        200 to """{"message":"Bulk grades updated."}"""
                    } else {
                        422 to """{"message":"grades.0.enrollment_id is required"}"""
                    }
                "POST /api/v1/faculty/classes/42/interventions" ->
                    if (reqBody.contains("\"enrollment_id\":1001") && !reqBody.contains("\"student_id\"")) {
                        201 to """{"message":"Check-in sent to Ada Santos."}"""
                    } else {
                        422 to """{"message":"Ambiguous target"}"""
                    }
                "POST /api/faculty/classes/42/attendance/sessions/5/records/9/review-excuse" ->
                    200 to """{"message":"Excuse slip approved and attendance marked Excused."}"""
                "POST /api/v1/student/classes/42/attendance/5/excuse" ->
                    201 to """{"message":"Excuse slip submitted for instructor review."}"""
                "POST /api/v1/student/classes/42/posts/88/quiz-attempt" ->
                    200 to """{"message":"Quiz graded: 4/5 points.","data":{"earned_points":4,"max_points":5,"correct_count":2,"total_questions":3,"percent":80,"breakdown":[{"id":"q1","given":"A","expected":"A","correct":true,"points_earned":2,"points_possible":2}],"submission":{"id":901,"status":"graded","points":4,"attempt_number":1}}}"""
                "GET /api/v1/student/enrollments/load-changes" ->
                    200 to """{"data":{"enrollment_id":55,"add_drop_open":true,"blocking_holds_count":0,"enrolled_subjects":[{"id":1,"subject_id":100,"code":"CS301","title":"OS","section":"A","units":3}],"available_subjects":[{"id":101,"code":"CS302","title":"Networks","units":3}],"load_changes":[],"waitlists":[{"id":7,"subject_code":"CS305","subject_title":"AI","section":"B","status":"waiting","position":2}]}}"""
                "POST /api/v1/student/enrollments/load-changes/preview" ->
                    200 to """{"data":{"change_type":"add","within_window":true,"blocking_holds_count":0,"units_delta":3,"tuition_delta":2400.0,"previous_tuition_total":15000.0,"new_tuition_total":17400.0}}"""
                "POST /api/v1/student/guardian-links" ->
                    201 to """{"data":{"id":3,"guardian_name":"Elena Reyes","relationship":"Mother","token":"kag_secret123","expires_at":"2027-03-01T00:00:00Z"}}"""
                "GET /api/v1/guardian/summary" -> {
                    guardianHeaderSeen = exchange.requestHeaders.getFirst("X-Guardian-Token")
                    guardianQuerySeen = exchange.requestURI.rawQuery
                    if (guardianHeaderSeen == "kag_secret123") {
                        200 to """{"data":{"guardian_name":"Elena Reyes","relationship":"Mother","student":{"student_id":"2026-001","full_name":"Ada Santos","program":"BSCS"},"attendance":{"present":10,"late":1,"absent":0,"excused":1,"attendance_percent":100},"finance":{"balance":3500.0},"upcoming_deadlines":[{"subject_code":"CS301","title":"Lab 4","due_at":"2026-12-20T23:59:00Z"}]}}"""
                    } else {
                        401 to """{"message":"Missing X-Guardian-Token header"}"""
                    }
                }
                else -> 404 to """{"message":"Unexpected endpoint: $key"}"""
            }
            val resp = respText.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, resp.size.toLong())
            exchange.responseBody.use { it.write(resp) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"

            // Admin Desks, Enrollments, Waitlists, Load Changes, Export Jobs (UUID), Duplicate Merge
            val desks = fetchAdminDesks(base, "tok").getOrThrow()
            assertEquals("registrar", desks.first)
            val deskDetail = fetchAdminDeskDetail(base, "tok", "registrar").getOrThrow()
            assertEquals("1,240", deskDetail.kpis.first().value)
            assertEquals("+4.5%", deskDetail.kpis.first().trend)

            val enrollments = fetchAdminEnrollments(base, "tok").getOrThrow()
            assertEquals(1, enrollments.size)
            assertEquals("2026-001", enrollments.first().studentNumber)
            assertEquals("academic_verify", enrollments.first().nextTransitionKey)
            assertEquals("Verify Academic", enrollments.first().nextStageLabel)
            assertEquals(
                "Enrollment moved to Verified.",
                transitionAdminEnrollment(base, "tok", 55L, transitionKey = "academic_verify").getOrThrow(),
            )

            val wlSnap = fetchAdminWaitlists(base, "tok").getOrThrow()
            assertEquals("2026 - 2027", wlSnap.schoolYear)
            assertEquals(1, wlSnap.semester)
            assertEquals("BSCS-3B", wlSnap.entries.first().section)
            assertEquals("Promoted from waitlist.", promoteAdminWaitlist(base, "tok", 7L).getOrThrow())
            assertTrue(autoAssignAdminWaitlists(base, "tok", wlSnap.schoolYear, wlSnap.semester).getOrThrow().contains("Auto-assign completed"))
            assertEquals("Change-of-Load rejected.", decideAdminLoadChange(base, "tok", 55L, 9L, approve = false, note = "Unit overload").getOrThrow())

            val jobs = fetchAdminExportJobs(base, "tok").getOrThrow()
            assertEquals(1, jobs.size)
            assertEquals(jobUuid, jobs.first().id)
            assertEquals(40, jobs.first().progressPercent)
            assertEquals("Timeout", jobs.first().errorMessage)
            assertTrue(jobs.first().canRetry)
            assertTrue(jobs.first().canDismiss)
            assertEquals("Job re-queued.", mutateAdminExportJob(base, "tok", jobUuid, "retry").getOrThrow())

            val clusters = fetchAdminDuplicateStudents(base, "tok").getOrThrow()
            assertEquals(1, clusters.size)
            assertEquals("email:ada@s.edu", clusters.first().key)
            assertEquals("BSCS", clusters.first().students.first().program)
            assertTrue(clusters.first().reason.contains("Exact Email Match"))
            assertEquals("Merged duplicate record.", mergeAdminDuplicateStudents(base, "tok", 10L, 11L).getOrThrow())

            // Faculty Blueprint Clone (real targetClassId URL + source_class_id body), Bulk Term Grades (enrollment_id), Intervention (enrollment_id only), Excuse Review
            assertIs<KoApiResult.Success<String>>(cloneFacultyClassBlueprint(base, "tok", sourceClassId = 42L, targetClassId = 43L))
            assertIs<KoApiResult.Success<String>>(
                bulkSaveFacultyTermGrades(base, "tok", 42L, listOf(FacultyBulkGradeEntry(enrollmentId = 1001L, prelimGrade = 91.5))),
            )
            assertIs<KoApiResult.Success<String>>(
                sendFacultyIntervention(base, "tok", 42L, enrollmentId = 1001L, category = "attendance", message = "Checking in!"),
            )
            assertIs<KoApiResult.Success<String>>(reviewFacultyAttendanceExcuse(base, "tok", 42L, 5L, 9L, "approved"))

            // Student Excuse, Quiz Auto-Grader (returns parsed submission), Add/Drop & Waitlists, Guardian Companion (header-only token)
            assertIs<KoApiResult.Success<String>>(submitStudentAttendanceExcuse(base, "tok", 42L, 5L, "Medical certificate attached"))
            val quiz = submitStudentQuizAttempt(base, "tok", 42L, 88L, mapOf("q1" to "A"))
            assertIs<KoApiResult.Success<StudentQuizAttemptResult>>(quiz)
            assertEquals(80, quiz.value.percent)
            assertEquals(901L, quiz.value.submission?.id)
            val lc = fetchStudentLoadChangesAndWaitlists(base, "tok")
            assertIs<KoApiResult.Success<StudentLoadChangeWorkspace>>(lc)
            assertEquals(2, lc.value.waitlists.first().position)
            val prev = previewStudentLoadChange(base, "tok", "add", addedSubjectId = 101L)
            assertIs<KoApiResult.Success<StudentLoadChangePreview>>(prev)
            assertEquals(2400.0, prev.value.tuitionDelta)
            val gl = createStudentGuardianLink(base, "tok", "Elena Reyes", "Mother")
            assertIs<KoApiResult.Success<CreatedGuardianLink>>(gl)
            val gs = fetchGuardianReadOnlySummary(base, gl.value.token)
            assertIs<KoApiResult.Success<GuardianReadOnlySnapshot>>(gs)
            assertEquals(100, gs.value.attendancePercent)
            assertEquals("kag_secret123", guardianHeaderSeen)
            assertEquals(null, guardianQuerySeen)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun facultyAttendanceExcuseAttachmentUrlParsesAndDownloadsWithBearerAuth(): Unit = runBlocking {
        var sawAuthHeader: String? = null
        val pdfBytes = "%PDF-1.4\nMedical Certificate\n%%EOF".toByteArray(Charsets.UTF_8)

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.rawPath
            when (path) {
                "/api/faculty/classes/42/attendance/sessions" -> {
                    val json = """
                        {
                          "data": [
                            {
                              "id": 5,
                              "session_date": "2026-12-29",
                              "topic": "Concurrency Lab",
                              "is_locked": false,
                              "records": [
                                {
                                  "id": 9,
                                  "enrollment_id": 1001,
                                  "student_id": 77,
                                  "status": "absent",
                                  "excuse_status": "pending",
                                  "excuse_reason": "Clinic consultation slip attached.",
                                  "excuse_attachment_name": "medcert.pdf",
                                  "excuse_attachment_url": "http://localhost:8000/api/faculty/classes/42/attendance/sessions/5/records/9/excuse-attachment"
                                }
                              ]
                            }
                          ]
                        }
                    """.trimIndent().toByteArray(Charsets.UTF_8)
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(200, json.size.toLong())
                    exchange.responseBody.use { it.write(json) }
                }
                "/api/faculty/classes/42/attendance/sessions/5/records/9/excuse-attachment" -> {
                    sawAuthHeader = exchange.requestHeaders.getFirst("Authorization")
                    exchange.responseHeaders.add("Content-Type", "application/pdf")
                    exchange.responseHeaders.add("Content-Disposition", "attachment; filename=\"medcert.pdf\"")
                    exchange.sendResponseHeaders(200, pdfBytes.size.toLong())
                    exchange.responseBody.use { it.write(pdfBytes) }
                }
                "/api/faculty/classes/42/attendance/sessions/5/records/10/excuse-attachment" -> {
                    exchange.responseHeaders.add("Content-Type", "application/octet-stream")
                    exchange.responseHeaders.add("Content-Disposition", "attachment; filename=\"clinic-letter.docx\"")
                    exchange.sendResponseHeaders(200, pdfBytes.size.toLong())
                    exchange.responseBody.use { it.write(pdfBytes) }
                }
                "/api/faculty/classes/42/attendance/sessions/5/records/11/excuse-attachment" -> {
                    exchange.responseHeaders.add("Content-Type", "application/octet-stream")
                    exchange.sendResponseHeaders(200, pdfBytes.size.toLong())
                    exchange.responseBody.use { it.write(pdfBytes) }
                }
                "/api/faculty/classes/42/attendance/sessions/5/records/999/excuse-attachment" -> {
                    val err = """{"error":true,"message":"Excuse attachment file is unavailable."}""".toByteArray(Charsets.UTF_8)
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(404, err.size.toLong())
                    exchange.responseBody.use { it.write(err) }
                }
                else -> {
                    exchange.sendResponseHeaders(404, -1)
                    exchange.close()
                }
            }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val sessionsRes = fetchFacultyAttendanceSessions(base, "secret-fac-token", 42L, sessionDate = null, includeRecords = true)
            assertIs<KoApiResult.Success<List<FacultyAttendanceSessionDto>>>(sessionsRes)
            val record = sessionsRes.value.single().records.single()
            assertEquals("medcert.pdf", record.excuseAttachmentName)
            val attachmentUrl = assertNotNull(record.excuseAttachmentUrl)

            val downloadRes = downloadFacultyClassAttachment(
                serverUrl = base,
                bearerToken = "secret-fac-token",
                attachmentUrl = attachmentUrl,
                fallbackFileName = record.excuseAttachmentName,
            )
            assertIs<KoApiResult.Success<DownloadedClassAttachment>>(downloadRes)
            assertEquals("Bearer secret-fac-token", sawAuthHeader)
            assertEquals("medcert.pdf", downloadRes.value.fileName)
            assertEquals("application/pdf", downloadRes.value.mimeType)
            assertEquals(pdfBytes.toList(), downloadRes.value.bytes.toList())

            // Generic application/octet-stream must fall back to filename MIME inference (docx & jpg)
            val docxRes = downloadFacultyClassAttachment(
                serverUrl = base,
                bearerToken = "secret-fac-token",
                attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/10/excuse-attachment",
                fallbackFileName = "fallback.bin",
            )
            assertIs<KoApiResult.Success<DownloadedClassAttachment>>(docxRes)
            assertEquals("clinic-letter.docx", docxRes.value.fileName)
            assertEquals(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                docxRes.value.mimeType,
            )

            val jpgRes = downloadFacultyClassAttachment(
                serverUrl = base,
                bearerToken = "secret-fac-token",
                attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/11/excuse-attachment",
                fallbackFileName = "doctor-note.JPG",
            )
            assertIs<KoApiResult.Success<DownloadedClassAttachment>>(jpgRes)
            assertEquals("image/jpeg", jpgRes.value.mimeType)

            assertEquals("application/pdf", inferDocumentMimeForOpener("slip.PDF"))
            assertEquals("image/webp", inferDocumentMimeForOpener("photo.webp"))
            assertEquals(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                inferDocumentMimeForOpener("excuse.docx"),
            )

            val missingRes = downloadFacultyClassAttachment(
                serverUrl = base,
                bearerToken = "secret-fac-token",
                attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/999/excuse-attachment",
                fallbackFileName = "missing.pdf",
            )
            assertIs<KoApiResult.Failure>(missingRes)
            assertTrue(missingRes.message.contains("unavailable", ignoreCase = true))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun quickRollCallExcuseAttachmentActionHandlesOfflineBusySuccessErrorsAndCancellation(): Unit = runBlocking {
        assertEquals("View excuse attachment", resolveExcuseAttachmentLabel(null))
        assertEquals("View excuse attachment", resolveExcuseAttachmentLabel("   "))
        assertEquals("medcert.pdf", resolveExcuseAttachmentLabel("  medcert.pdf  "))

        // 1. Offline tap clears stale status banner, sets offline error, and skips network call
        var downloadingId: Long? = null
        var statusBanner: String? = "Old status"
        var errorBanner: String? = null
        var downloadCalls = 0
        var openCalls = 0

        openExcuseAttachmentAction(
            excuseId = 9L,
            attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/9/excuse-attachment",
            attachmentName = "medcert.pdf",
            isOnline = false,
            isBusy = false,
            onSetDownloadingId = { downloadingId = it },
            onSetStatusBanner = { statusBanner = it },
            onSetErrorBanner = { errorBanner = it },
            downloadAttachment = { _, _ ->
                downloadCalls++
                KoApiResult.Failure("should not run")
            },
            openDocument = { _, _, _, _ -> openCalls++ },
        )
        assertNull(statusBanner)
        assertTrue(errorBanner.orEmpty().contains("offline", ignoreCase = true))
        assertNull(downloadingId)
        assertEquals(0, downloadCalls)
        assertEquals(0, openCalls)

        // 2. Busy guard blocks rapid double-tap
        errorBanner = null
        openExcuseAttachmentAction(
            excuseId = 9L,
            attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/9/excuse-attachment",
            attachmentName = "medcert.pdf",
            isOnline = true,
            isBusy = true,
            onSetDownloadingId = { downloadingId = it },
            onSetStatusBanner = { statusBanner = it },
            onSetErrorBanner = { errorBanner = it },
            downloadAttachment = { _, _ ->
                downloadCalls++
                KoApiResult.Failure("should not run")
            },
            openDocument = { _, _, _, _ -> openCalls++ },
        )
        assertEquals(0, downloadCalls)
        assertNull(errorBanner)

        // 3. Success transitions loading state, clears status banner, opens document, and propagates opener errors
        val seenLoadingIds = mutableListOf<Long?>()
        var openedFile: String? = null
        var openedMime: String? = null
        openExcuseAttachmentAction(
            excuseId = 9L,
            attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/9/excuse-attachment",
            attachmentName = "medcert.pdf",
            isOnline = true,
            isBusy = false,
            onSetDownloadingId = {
                downloadingId = it
                seenLoadingIds += it
            },
            onSetStatusBanner = { statusBanner = it },
            onSetErrorBanner = { errorBanner = it },
            downloadAttachment = { _, _ ->
                downloadCalls++
                KoApiResult.Success(DownloadedClassAttachment("medcert.pdf", "application/pdf", byteArrayOf(1, 2, 3)))
            },
            openDocument = { name, mime, _, onErr ->
                openCalls++
                openedFile = name
                openedMime = mime
                onErr("No PDF viewer installed.")
            },
        )
        assertEquals(listOf(9L, null), seenLoadingIds)
        assertNull(statusBanner)
        assertEquals("medcert.pdf", openedFile)
        assertEquals("application/pdf", openedMime)
        assertEquals("No PDF viewer installed.", errorBanner)

        // 4. Unexpected runtime exception clears "Downloading ..." banner and surfaces error without leaking loading state
        statusBanner = null
        errorBanner = null
        openExcuseAttachmentAction(
            excuseId = 10L,
            attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/10/excuse-attachment",
            attachmentName = "receipt.jpg",
            isOnline = true,
            isBusy = false,
            onSetDownloadingId = { downloadingId = it },
            onSetStatusBanner = { statusBanner = it },
            onSetErrorBanner = { errorBanner = it },
            downloadAttachment = { _, _ -> throw IllegalStateException("Socket exploded") },
            openDocument = { _, _, _, _ -> },
        )
        assertNull(downloadingId)
        assertNull(statusBanner)
        assertEquals("Socket exploded", errorBanner)

        // 5. CancellationException is rethrown (not swallowed as UI error) while still resetting loading state
        errorBanner = null
        assertFailsWith<CancellationException> {
            openExcuseAttachmentAction(
                excuseId = 11L,
                attachmentUrl = "/api/faculty/classes/42/attendance/sessions/5/records/11/excuse-attachment",
                attachmentName = "slip.png",
                isOnline = true,
                isBusy = false,
                onSetDownloadingId = { downloadingId = it },
                onSetStatusBanner = { statusBanner = it },
                onSetErrorBanner = { errorBanner = it },
                downloadAttachment = { _, _ -> throw CancellationException("Sheet dismissed") },
                openDocument = { _, _, _, _ -> },
            )
        }
        assertNull(downloadingId)
        assertNull(errorBanner)
    }

    @Test
    fun pagedAdminApprovalsParseTuitionRequestsAndExcludeFinanceFromBatchApproval(): Unit = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val json = """
                {
                  "data": [
                    {
                      "id": "TUR-44",
                      "student_name": "Ada Santos",
                      "student_id": "2026-001",
                      "program": "2026-2027 · Sem 1",
                      "category": "finance",
                      "title": "Tuition Request · Missing Payment",
                      "detail": "OR #99102",
                      "submitted_at": "1h ago",
                      "urgent": true,
                      "status": "pending",
                      "tuition_request": {
                        "id": 44,
                        "concern_type": "missing_payment",
                        "amount": 5250.5,
                        "receipt_number": "99102",
                        "school_year": "2026 - 2027",
                        "semester": 1,
                        "request_status": "pending",
                        "overall_tuition": 15000,
                        "paid_before": 5000,
                        "balance_before": 10000,
                        "receipts": [
                          {
                            "id": 88,
                            "receipt_number": "99102",
                            "amount": 5250.5,
                            "file_name": "gcash.jpg",
                            "mime_type": "image/jpeg",
                            "image_url": "http://localhost:8000/api/v1/student/tuition-update-requests/receipts/88"
                          }
                        ]
                      }
                    },
                    {
                      "id": "HOLD-12",
                      "student_name": "Ben Cruz",
                      "student_id": "2026-002",
                      "program": "Registrar",
                      "category": "clearance",
                      "title": "Active Hold · Missing Form 137",
                      "detail": "Requires verification",
                      "submitted_at": "2h ago",
                      "urgent": false,
                      "status": "pending"
                    }
                  ],
                  "meta": {
                    "current_page": 2,
                    "per_page": 30,
                    "total": 32,
                    "last_page": 2,
                    "has_more": false
                  }
                }
            """.trimIndent().toByteArray(Charsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, json.size.toLong())
            exchange.responseBody.use { it.write(json) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val page = fetchAdminApprovalsPage(base, "tok", category = "all", page = 2, perPage = 30).getOrThrow()
            assertEquals(2, page.items.size)
            val tur = page.items.first { it.id == "TUR-44" }
            val hold = page.items.first { it.id == "HOLD-12" }

            assertNotNull(tur.tuitionRequest)
            assertEquals(44L, tur.tuitionRequest?.requestId)
            assertEquals(5250.5, tur.tuitionRequest?.amount)
            assertEquals(10000.0, tur.tuitionRequest?.balanceBefore)
            assertEquals(1, tur.tuitionRequest?.receipts?.size)
            assertEquals("gcash.jpg", tur.tuitionRequest?.receipts?.first()?.fileName)

            assertFalse(isBatchApprovalEligible(tur))
            assertTrue(isBatchApprovalEligible(hold))

            // Even if tuitionRequest metadata is absent, Finance / TUR-* items remain excluded from blind batch approval
            val turWithoutMeta = AdminApprovalItem(
                id = "TUR-99",
                studentName = "Cara Lim",
                studentId = "2026-003",
                program = "BSIT",
                category = AdminApprovalCategory.Finance,
                title = "Tuition adjustment",
                detail = "Receipt attached",
                submittedAt = "now",
                urgent = true,
                status = AdminApprovalStatus.Pending,
                tuitionRequest = null,
            )
            assertFalse(isBatchApprovalEligible(turWithoutMeta))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun speedGraderNextUngradedHandlesFilteredRemovalAndWrapAroundWithoutSkipping() {
        val itemA = GradingItem("CS301", "Lab 1", "Ada", "1h", GradingStatus.Awaiting, "PDF", "")
        val itemB = GradingItem("CS301", "Lab 1", "Ben", "1h", GradingStatus.Awaiting, "PDF", "")
        val itemC = GradingItem("CS301", "Lab 1", "Cara", "1h", GradingStatus.Awaiting, "PDF", "")
        val itemDone = GradingItem("CS301", "Lab 1", "Dan", "1h", GradingStatus.Returned, "PDF", "")

        // In "Ungraded" filter: saving index 0 removes A so B shifts from 1 -> 0
        assertEquals(0, resolveNextUngradedAfterSave(listOf(itemA, itemB, itemC), 0, "Ungraded", GradingStatus.Returned))
        // Two items left in "Ungraded": saving index 0 shifts B from 1 -> 0 (does NOT close prematurely)
        assertEquals(0, resolveNextUngradedAfterSave(listOf(itemA, itemB), 0, "Ungraded", GradingStatus.Returned))
        // Saving last index (1) wraps to index 0 (A stays at 0)
        assertEquals(0, resolveNextUngradedAfterSave(listOf(itemA, itemB), 1, "Ungraded", GradingStatus.Returned))
        // Only one ungraded item left -> null
        assertNull(resolveNextUngradedAfterSave(listOf(itemA), 0, "Ungraded", GradingStatus.Returned))

        // In "All" filter: graded item stays in list, so next ungraded skips Returned (index 1) and lands on C (index 2)
        assertEquals(2, resolveNextUngradedAfterSave(listOf(itemA, itemDone, itemC), 0, "All", GradingStatus.Returned))
    }

    @Test
    fun offlineMutationQueuePreservesConcurrentEnqueuesHandlesGateScan401And422AndDropsMissingIds(): Unit = runBlocking {
        val prefs = InMemoryAppPreferences()
        val fgQueue = OfflineMutationQueueController(prefs)
        val bgQueue = OfflineMutationQueueController(prefs)

        var gateStatusCode = 200
        var injectedConcurrent = false
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            if (!injectedConcurrent && exchange.requestURI.rawPath == "/api/v1/admin/gate-logs") {
                injectedConcurrent = true
                // Simulate foreground user enqueuing a brand-new offline mutation while background flush is in flight
                fgQueue.enqueue(
                    kind = OfflineMutationKind.GateScan,
                    summary = "Concurrent gate entry Ben",
                    payload = mapOf(
                        "student_id" to "2026-002",
                        "direction" to "entry",
                        "gate_label" to "South Gate",
                        "client_scan_id" to "scan-concurrent-2",
                    ),
                )
            }
            val (code, body) = when (gateStatusCode) {
                401 -> 401 to """{"message":"Unauthenticated."}"""
                422 -> 422 to """{"message":"Invalid gate payload."}"""
                else -> 200 to """{"data":{"id":55,"student_id":"2026-001","full_name":"Ada","status":"verified","note":"OK"}}"""
            }
            val bytes = body.toByteArray(Charsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"

            // 1. Enqueue item A via fgQueue; bgQueue flushes it while fgQueue concurrently enqueues item B -> B MUST survive!
            fgQueue.enqueue(
                kind = OfflineMutationKind.GateScan,
                summary = "Gate entry Ada",
                payload = mapOf("student_id" to "2026-001", "direction" to "entry", "client_scan_id" to "scan-1"),
            )
            val synced1 = bgQueue.flush(base, "tok", isNetworkAvailable = { true })
            assertEquals(1, synced1)
            assertEquals(1, bgQueue.pending.size)
            assertEquals("Concurrent gate entry Ben", bgQueue.pending.first().summary)

            // 2. HTTP 401 on GateScan preserves queue and sets requiresReauth = true
            gateStatusCode = 401
            val synced401 = bgQueue.flush(base, "expired", isNetworkAvailable = { true })
            assertEquals(0, synced401)
            assertTrue(bgQueue.requiresReauth)
            assertEquals(1, bgQueue.pending.size)

            // 3. HTTP 422 on GateScan drops permanent error instead of infinite retry
            gateStatusCode = 422
            val synced422 = bgQueue.flush(base, "tok", isNetworkAvailable = { true })
            assertEquals(0, synced422)
            assertTrue(bgQueue.pending.isEmpty())
            assertTrue(bgQueue.lastPermanentError.orEmpty().contains("Concurrent gate entry Ben"))

            // 4. Malformed queued TuitionApprove / FacultyGrade with missing IDs drop permanently
            fgQueue.enqueue(
                kind = OfflineMutationKind.TuitionApprove,
                summary = "Broken tuition request",
                payload = emptyMap(),
            )
            fgQueue.enqueue(
                kind = OfflineMutationKind.FacultyGrade,
                summary = "Broken grade",
                payload = mapOf("class_id" to "42"),
            )
            val syncedMalformed = fgQueue.flush(base, "tok", isNetworkAvailable = { true })
            assertEquals(0, syncedMalformed)
            assertTrue(fgQueue.pending.isEmpty())
            assertTrue(fgQueue.lastPermanentError.orEmpty().contains("Broken tuition request"))
            assertTrue(fgQueue.lastPermanentError.orEmpty().contains("Broken grade"))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun batchApprovalPartialFailuresGlobalSearchBucketsAndQuietHoursNullClearWorkCleanly(): Unit = runBlocking {
        var capturedDeviceJson = ""
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.rawPath
            val reqBody = exchange.requestBody.bufferedReader().use { it.readText() }
            if (path == "/api/v1/notifications/devices") {
                capturedDeviceJson = reqBody
            }
            val json = when (path) {
                "/api/v1/admin/approvals/batch-decide" -> """
                    {
                      "message": "Processed 1 approval(s) (1 failed).",
                      "data": {
                        "succeeded": ["ENR-1"],
                        "failed": [{"id": "HOLD-2", "message": "Hold already released"}]
                      }
                    }
                """.trimIndent()
                "/api/v1/admin/search" -> """
                    {
                      "data": {
                        "students": [{"id": 1, "name": "Ada Santos", "student_id": "2026-001"}],
                        "enrollments": [{"id": 9, "student_name": "Ben Cruz", "course_code": "BSCS", "status": "Enrolled"}],
                        "subjects": [{"id": 12, "code": "CS301", "title": "Operating Systems"}],
                        "schedule": [{"id": 15, "record_title": "CS301 · A", "day_of_week": "Monday", "time_range": "08:00 - 10:00"}]
                      }
                    }
                """.trimIndent()
                "/api/v1/faculty/search" -> """
                    {
                      "data": {
                        "classes": [{"id": 42, "record_title": "CS455 · 4Z", "subject_code": "CS455", "subject_title": "Distributed Systems", "section": "4Z"}],
                        "students": [{"id": 7, "name": "Elena Vega", "student_id": "2026-777", "course": "BSCS"}],
                        "posts": [{"id": 88, "class_id": 42, "title": "Lab 1", "type": "assignment", "section_code": "CS455 · 4Z"}]
                      }
                    }
                """.trimIndent()
                "/api/v1/notifications/devices" -> """{"message":"Push notification device registered."}"""
                else -> """{"data":{}}"""
            }.toByteArray(Charsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, json.size.toLong())
            exchange.responseBody.use { it.write(json) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"

            // 1. Batch approval parses succeeded & failed lists accurately
            val batch = batchDecideAdminApprovals(base, "tok", listOf("ENR-1", "HOLD-2"), "approved").getOrThrow()
            assertEquals(listOf("ENR-1"), batch.succeededIds)
            assertEquals(listOf("HOLD-2" to "Hold already released"), batch.failedItems)

            // 2. Admin global search includes enrollments, subjects, and schedule hits
            val adminHits = searchAdminGlobal(base, "tok", "cs").getOrThrow()
            assertTrue(adminHits.any { it.category == "Enrollment" && it.title == "Ben Cruz" })
            assertTrue(adminHits.any { it.category == "Subject" && it.title == "Operating Systems" })
            assertTrue(adminHits.any { it.category == "Schedule" && it.title == "CS301 · A" })

            // 3. Faculty global search parses flat classes, students, and posts arrays
            val facultyHits = searchFacultyGlobal(base, "tok", "cs").getOrThrow()
            assertEquals(3, facultyHits.size)
            assertTrue(facultyHits.any { it.category == "Class" && it.classId == 42L && it.title == "CS455 · 4Z" })
            assertTrue(facultyHits.any { it.category == "Student" && it.title == "Elena Vega" })
            assertTrue(facultyHits.any { it.category == "Classwork" && it.postId == 88L })

            // 4. Clearing quiet hours sends explicit null fields to server
            val reg = registerRawPushDeviceToken(
                serverUrl = base,
                bearerToken = "tok",
                fcmToken = "fcm_token_01234567890123456789",
                quietHoursStart = null,
                quietHoursEnd = null,
            )
            assertIs<KoApiResult.Success<String>>(reg)
            assertTrue(capturedDeviceJson.contains("\"quiet_hours_start\":null"))
            assertTrue(capturedDeviceJson.contains("\"quiet_hours_end\":null"))

            // 5. Notification shade private reply preserves visibility & target studentId
            var seenVis: String? = null
            var seenStudentId: Long? = null
            val prev = KoWidgetBridge.onReplyToLmsPostFromShade
            try {
                KoWidgetBridge.onReplyToLmsPostFromShade = { _, _, _, vis, sid ->
                    seenVis = vis
                    seenStudentId = sid
                }
                KoWidgetBridge.replyToLmsPostFromShade(42L, 88L, "Private reply", visibility = "private", studentId = 77L)
                assertEquals("private", seenVis)
                assertEquals(77L, seenStudentId)
            } finally {
                KoWidgetBridge.onReplyToLmsPostFromShade = prev
            }
        } finally {
            server.stop(0)
        }
    }
}

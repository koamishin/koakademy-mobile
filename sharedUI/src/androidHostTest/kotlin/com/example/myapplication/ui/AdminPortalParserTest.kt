package com.example.myapplication.ui

import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPlatformTrendPoint
import com.example.myapplication.portal.AdminTicketPriority
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.OfflinePendingMutation
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.parsePendingMutations
import com.example.myapplication.portal.parsePushDeepLink
import com.example.myapplication.portal.serializePendingMutations
import com.example.myapplication.ui.admin.buildPresenceLinePoints
import com.example.myapplication.ui.admin.formatVersionDisplay
import com.example.myapplication.ui.admin.isUserMobileOutdated
import com.example.myapplication.ui.admin.isUserWebOutdated
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AdminPortalParserTest {

    @Test
    fun parsesServerMetricsOnlinePresenceUsersTicketsAndToggles() {
        val json = """
            {
              "data": {
                "term": "2nd Sem · 2026-2027",
                "server_health": "All campus services healthy",
                "stats": {
                  "active_students": 1200,
                  "active_faculty": 80,
                  "active_classes": 140,
                  "collection_rate_percent": 91,
                  "total_users": 1300,
                  "suspended_users": 3
                },
                "server_metrics": {
                  "online_total": 95,
                  "online_students": 80,
                  "online_faculty": 11,
                  "online_admins": 4,
                  "online_web": 40,
                  "online_mobile": 65,
                  "online_both": 10,
                  "php_version": "8.4.5",
                  "laravel_version": "12.4",
                  "environment": "production",
                  "db_driver": "mysql",
                  "cache_driver": "redis",
                  "queue_driver": "redis",
                  "pending_jobs": 2,
                  "failed_jobs": 1,
                  "disk_used_percent": 62,
                  "memory_mb": 128
                },
                "activity_series": [
                  {"label": "Mon", "value": 410},
                  {"label": "Tue", "value": 520}
                ],
                "platform_usage": {
                  "period_days": 7,
                  "web_users": 120,
                  "mobile_users": 210,
                  "both_users": 45,
                  "total_active_users": 285,
                  "web_share_percent": 36,
                  "mobile_share_percent": 64,
                  "popular_platform": "mobile",
                  "daily_trend": [
                    {"date": "2026-12-01", "label": "Dec 1", "web": 40, "mobile": 72}
                  ],
                  "app_versions": [
                    {"version": "0.2.2", "users": 180}
                  ]
                },
                "users": [
                  {
                    "id": "42",
                    "name": "Ada Santos",
                    "email": "ada@school.edu",
                    "role": "student",
                    "role_label": "Student",
                    "is_online": true,
                    "is_suspended": false,
                    "email_verified": false,
                    "last_active_at": "Active now",
                    "active_tokens": 2,
                    "last_platform": "mobile_android",
                    "last_app_version": "0.2.2"
                  }
                ],
                "audit_logs": [
                  {
                    "id": "77",
                    "description": "Approved enrollment #10",
                    "event": "updated",
                    "actor": "Elena Reyes",
                    "subject": "PendingEnrollment #10",
                    "created_at": "3m ago"
                  }
                ],
                "tickets": [
                  {
                    "id": "99",
                    "subject": "Cannot view balance",
                    "message": "Portal shows 0",
                    "type": "finance",
                    "status": "in_progress",
                    "priority": "urgent",
                    "reporter_name": "Ada Santos",
                    "reporter_email": "ada@school.edu",
                    "created_at": "5m ago",
                    "replies": [
                      {"id": "1", "author": "Admin", "message": "Checking now", "created_at": "2m ago"}
                    ]
                  }
                ],
                "feature_toggles": [
                  {"key": "online_enrollment_enabled", "label": "Online Enrollment", "description": "Allow online enrollment", "enabled": true}
                ],
                "desk": {
                  "key": "registrar",
                  "title": "Registrar Desk",
                  "subtitle": "Enrollments & clearances",
                  "highlights": [{"label": "Pending", "value": "4"}]
                },
                "term_context": {
                  "semester": 2,
                  "semester_label": "2nd Semester",
                  "school_year": "2026–2027",
                  "maintenance_mode": false
                },
                "finance_summary": {
                  "total_assessed": 1000000.0,
                  "total_collected": 910000.0,
                  "total_outstanding": 90000.0,
                  "collection_rate_percent": 91,
                  "open_tuition_requests": 3,
                  "active_holds": 5
                },
                "rooms": [
                  {"id": "10", "name": "Lab 301", "building": "Science", "type": "Lab", "capacity": 40, "is_active": true, "classes_count": 4}
                ],
                "upcoming_events": [
                  {"id": "20", "title": "Assembly", "category": "Campus", "location": "Auditorium", "starts_at": "Dec 4 · 9:00 AM", "day_badge": "04", "month_badge": "DEC", "rsvp_count": 120, "max_attendees": 300}
                ]
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedAdminPortal(json))
        assertEquals(95, parsed.serverMetrics.onlineTotal)
        assertEquals(40, parsed.serverMetrics.onlineWeb)
        assertEquals(65, parsed.serverMetrics.onlineMobile)
        assertEquals(10, parsed.serverMetrics.onlineBoth)
        assertEquals("mobile", parsed.platformUsage7d.popularPlatform)
        assertEquals(64, parsed.platformUsage7d.mobileSharePercent)
        assertEquals("0.2.2", parsed.platformUsage7d.appVersions.first().version)
        assertEquals("mobile_android", parsed.managedUsers.first().lastPlatform)
        assertEquals(80, parsed.serverMetrics.onlineStudents)
        assertEquals(11, parsed.serverMetrics.onlineFaculty)
        assertEquals(4, parsed.serverMetrics.onlineAdmins)
        assertEquals(1, parsed.serverMetrics.failedJobs)
        assertEquals(62, parsed.serverMetrics.diskUsedPercent)
        assertEquals(2, parsed.activitySeries.size)
        assertEquals(520, parsed.activitySeries[1].value)
        assertEquals(1, parsed.managedUsers.size)
        assertTrue(parsed.managedUsers.first().isOnline)
        assertEquals(false, parsed.managedUsers.first().emailVerified)
        assertEquals(1, parsed.auditLogs.size)
        assertEquals("Elena Reyes", parsed.auditLogs.first().actor)
        assertEquals(1, parsed.tickets.size)
        assertEquals(AdminTicketStatus.InProgress, parsed.tickets.first().status)
        assertEquals(AdminTicketPriority.Urgent, parsed.tickets.first().priority)
        assertEquals(1, parsed.tickets.first().replies.size)
        assertEquals(1, parsed.featureToggles.size)
        assertTrue(parsed.featureToggles.first().enabled)
        assertEquals("registrar", parsed.desk.key)
        assertEquals(2, parsed.termContext.semester)
        assertEquals(3, parsed.financeSummary.openTuitionRequests)
        assertEquals(1, parsed.rooms.size)
        assertEquals("Lab 301", parsed.rooms.first().name)
        assertEquals(1, parsed.upcomingEvents.size)
        assertEquals("04", parsed.upcomingEvents.first().dayBadge)
    }

    @Test
    fun parsesLivePresenceOnlineVersionsUsersAndBuckets30DayTrend() {
        val json = """
            {
              "data": {
                "server_metrics_presence": {
                  "online_total": 3,
                  "online_web": 2,
                  "online_mobile": 2,
                  "online_both": 1,
                  "online_students": 2,
                  "online_faculty": 0,
                  "online_admins": 1
                },
                "live_presence": {
                  "window_minutes": 15,
                  "online_total": 3,
                  "online_web": 2,
                  "online_mobile": 2,
                  "online_web_only": 1,
                  "online_mobile_only": 1,
                  "online_both": 1,
                  "online_students": 2,
                  "online_faculty": 0,
                  "online_admins": 1,
                  "web_current_version": "1.33.0",
                  "latest_mobile_version": "0.5.23",
                  "online_app_versions": [
                    {"version": "0.5.23", "users": 2, "share_percent": 100, "is_latest": true}
                  ],
                  "online_web_versions": [
                    {"version": "1.33.0", "users": 1, "share_percent": 50, "is_latest": true},
                    {"version": "Previous build", "users": 1, "share_percent": 50, "is_latest": false}
                  ],
                  "online_users": [
                    {
                      "id": "7",
                      "name": "Ada Santos",
                      "email": "ada@school.edu",
                      "role": "student",
                      "role_label": "Student",
                      "on_mobile": true,
                      "on_web": true,
                      "mobile_platform": "android",
                      "active_mobile_version": "0.5.23",
                      "active_web_version": "1.33.0",
                      "app_variant": "official",
                      "last_seen_label": "Active now"
                    }
                  ],
                  "refreshed_at": "2026-12-06T05:20:00Z"
                },
                "platform_usage": {
                  "period_days": 7,
                  "web_users": 10,
                  "mobile_users": 14,
                  "both_users": 4,
                  "total_active_users": 20,
                  "web_share_percent": 42,
                  "mobile_share_percent": 58,
                  "popular_platform": "mobile",
                  "app_versions": [{"version": "0.5.23", "users": 14}],
                  "web_versions": [{"version": "1.33.0", "users": 10}]
                }
              }
            }
        """.trimIndent()

        val root = assertIs<KoJson.Obj>(parseKoJson(json))
        val payload = parseAdminPresencePayload(assertNotNull(root.obj("data")))
        assertEquals(3, payload.livePresence.onlineTotal)
        assertEquals("0.5.23", payload.livePresence.latestMobileVersion)
        assertEquals("1.33.0", payload.livePresence.webCurrentVersion)
        assertEquals(1, payload.livePresence.onlineAppVersions.size)
        assertTrue(payload.livePresence.onlineAppVersions.first().isLatest)
        assertEquals(2, payload.livePresence.onlineWebVersions.size)
        assertEquals("Previous build", payload.livePresence.onlineWebVersions[1].version)
        assertFalse(payload.livePresence.onlineWebVersions[1].isLatest)
        assertEquals("Ada Santos", payload.livePresence.onlineUsers.first().name)
        assertEquals("0.5.23", payload.livePresence.onlineUsers.first().activeMobileVersion)
        assertEquals("1.33.0", payload.livePresence.onlineUsers.first().activeWebVersion)
        assertEquals("1.33.0", payload.platformUsage7d.webVersions.first().version)

        // Version display formatting handles semver and non-semver cleanly
        assertEquals("v0.5.23", formatVersionDisplay("0.5.23"))
        assertEquals("Previous build", formatVersionDisplay("Previous build"))

        // Outdated version detectors flag older Mobile & stale Web users accurately
        val currentUser = payload.livePresence.onlineUsers.first()
        assertFalse(isUserMobileOutdated(currentUser, "0.5.23"))
        assertFalse(isUserWebOutdated(currentUser, "1.33.0"))
        assertTrue(isUserMobileOutdated(currentUser.copy(activeMobileVersion = "0.5.22"), "0.5.23"))
        assertTrue(isUserWebOutdated(currentUser.copy(activeWebVersion = "Previous build"), "1.33.0"))

        // 7D and 30D line series preserve every daily point cleanly with compact/full labels
        val weekDays = List(7) { idx ->
            AdminPlatformTrendPoint(label = "Dec ${idx + 1}", web = 10 + idx, mobile = 20 + idx)
        }
        val weekLine = buildPresenceLinePoints(weekDays)
        assertEquals(7, weekLine.size)
        assertEquals("1", weekLine.first().shortLabel)
        assertEquals("Dec 1", weekLine.first().detailLabel)

        val thirtyDays = List(30) { idx ->
            AdminPlatformTrendPoint(label = "Nov ${idx + 1}", web = 10, mobile = 20)
        }
        val monthLine = buildPresenceLinePoints(thirtyDays)
        assertEquals(30, monthLine.size)
        assertEquals("Nov 1", monthLine.first().shortLabel)
        assertEquals(20, monthLine.first().mobile)
        assertEquals(10, monthLine.first().web)
    }

    @Test
    fun parsesStaffRoleAndPermissionsForRoleGuards() {
        val json = """
            {
              "data": {
                "term": "1st Sem · 2026-2027",
                "staff_role": "cashier",
                "permissions": [
                  "view_dashboard",
                  "view_finance",
                  "manage_tuition_requests",
                  "record_payments"
                ],
                "stats": {
                  "active_students": 100
                }
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedAdminPortal(json))
        assertEquals("cashier", parsed.staffRole)
        assertTrue(parsed.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS))
        assertTrue(parsed.hasPermission(AdminPermission.RECORD_PAYMENTS))
        assertFalse(parsed.hasPermission(AdminPermission.MANAGE_MAINTENANCE_MODE))
        assertFalse(parsed.hasPermission(AdminPermission.PUBLISH_GRADE_RELEASES))
    }

    @Test
    fun resolvesPushNotificationDeepLinksAcrossRoles() {
        assertNull(parsePushDeepLink(emptyMap()))
        assertNull(parsePushDeepLink(mapOf("profile" to "default")))

        val announcement = assertIs<PushDeepLinkTarget.NotificationCenter>(
            parsePushDeepLink(mapOf("channel_id" to "ko_announcements", "notification_id" to "N-9")),
        )
        assertEquals("N-9", announcement.notificationId)

        val ticket = assertIs<PushDeepLinkTarget.AdminInbox>(
            parsePushDeepLink(mapOf("type" to "ticket_reply", "ticket_id" to "408")),
        )
        assertEquals("408", ticket.ticketId)

        val tuitionApproval = assertIs<PushDeepLinkTarget.AdminTuitionQueue>(
            parsePushDeepLink(mapOf("approval_id" to "TUR-204")),
        )
        assertEquals(204L, tuitionApproval.requestId)

        val adminTuition = assertIs<PushDeepLinkTarget.AdminTuitionQueue>(
            parsePushDeepLink(mapOf("type" to "tuition_request_submitted", "tuition_request_id" to "512")),
        )
        assertEquals(512L, adminTuition.requestId)

        val studentFinance = assertIs<PushDeepLinkTarget.StudentFinance>(
            parsePushDeepLink(mapOf("channel_id" to "ko_finance", "type" to "tuition_approved")),
        )
        assertTrue(studentFinance.openRequestsTab)

        assertIs<PushDeepLinkTarget.StudentSchedule>(
            parsePushDeepLink(mapOf("channel_id" to "ko_classes")),
        )
    }

    @Test
    fun roundTripsPersistedOfflineMutationQueue() {
        val original = listOf(
            OfflinePendingMutation(
                id = "MQ-Gat-1",
                kind = OfflineMutationKind.GateScan,
                summary = "Gate scan: Ada Santos",
                createdAtLabel = "Pending sync",
                payload = mapOf("student_id" to "2024-00123", "checkpoint" to "Main Gate"),
                attempts = 1,
                lastError = "No internet",
            ),
            OfflinePendingMutation(
                id = "MQ-Tui-2",
                kind = OfflineMutationKind.TuitionApprove,
                summary = "Approve TUR-204",
                createdAtLabel = "Pending sync",
                payload = mapOf("request_id" to "204", "approved_amount" to "4500.0"),
            ),
        )
        val serialized = serializePendingMutations(original)
        val restored = parsePendingMutations(serialized)
        assertEquals(original, restored)
    }
}

package com.example.myapplication.ui

import com.example.myapplication.ui.notifications.NotificationClearScope
import com.example.myapplication.ui.notifications.NotificationFilter
import com.example.myapplication.ui.notifications.NotificationInboxState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KoNotificationsApiTest {
    @Test
    fun parsesNotificationFeedPaginationActionsAndPusherRealtimeConfig() {
        val json = """
            {
              "data": [
                {
                  "id": "notif-1",
                  "type": "GradePostedNotification",
                  "title": "Midterm Grade Posted",
                  "message": "Your IT-201 grade is ready.",
                  "icon": "heroicon-o-academic-cap",
                  "notificationType": "success",
                  "actionUrl": "/student/grades",
                  "actions": [
                    {
                      "name": "view_grades",
                      "label": "View Grades",
                      "url": "/student/grades",
                      "color": "primary",
                      "shouldOpenInNewTab": false
                    }
                  ],
                  "readAt": null,
                  "createdAt": "5 minutes ago"
                },
                {
                  "id": "notif-2",
                  "type": "TuitionPaymentApproved",
                  "title": "Payment Verified",
                  "message": "Receipt approved.",
                  "icon": "heroicon-o-banknotes",
                  "notificationType": "info",
                  "readAt": "Yesterday",
                  "createdAt": "Yesterday"
                },
                {
                  "id": "notif-2",
                  "type": "TuitionPaymentApproved",
                  "title": "Duplicate Ignored",
                  "message": "Should be deduplicated.",
                  "readAt": "Yesterday",
                  "createdAt": "Yesterday"
                }
              ],
              "meta": {
                "current_page": 1,
                "last_page": 3,
                "per_page": 30,
                "unread_count": 1,
                "total": 62
              },
              "realtime": {
                "enabled": true,
                "driver": "pusher",
                "key": "app-key-123",
                "cluster": "ap1",
                "ws_host": "ws-ap1.pusher.com",
                "ws_port": 443,
                "use_tls": true,
                "channel": "private-App.Models.User.7",
                "auth_endpoint": "/api/v1/broadcasting/auth"
              }
            }
        """.trimIndent()

        val feed = parseNotificationFeed(json)
        assertEquals(2, feed.items.size)
        assertEquals(1, feed.unreadCount)
        assertEquals(62, feed.total)
        assertEquals(1, feed.currentPage)
        assertEquals(3, feed.lastPage)
        assertTrue(feed.hasMore)
        assertTrue(feed.items[0].isUnread)
        assertEquals(1, feed.items[0].actions.size)
        assertEquals("View Grades", feed.items[0].actions[0].label)
        assertFalse(feed.items[1].isUnread)
        assertTrue(feed.realtime.isUsable)
        assertEquals("ws-ap1.pusher.com", feed.realtime.wsHost)
        assertEquals("private-App.Models.User.7", feed.realtime.channel)
    }

    @Test
    fun fallsBackToComputedUnreadCountWhenMetaOmitsUnreadCount() {
        val json = """
            {
              "data": [
                { "id": "a", "title": "One", "message": "Body", "readAt": null },
                { "id": "b", "title": "Two", "message": "Body", "readAt": "2026-12-03T08:00:00Z" }
              ],
              "meta": {
                "current_page": 1,
                "last_page": 1
              }
            }
        """.trimIndent()

        val feed = parseNotificationFeed(json)
        assertEquals(1, feed.unreadCount)
        assertEquals(2, feed.total)
    }

    @Test
    fun parsesMutationResponseAndRejectsHtmlBody() {
        val ok = parseNotificationMutationResult("""{"message":"Done","unread_count":4,"total":9}""", 200)
        assertNotNull(ok)
        assertEquals(4, ok.unreadCount)
        assertEquals(9, ok.total)
        assertEquals("Done", ok.message)

        val empty204 = parseNotificationMutationResult("", 204)
        assertNotNull(empty204)
        assertNull(empty204.unreadCount)

        val html200 = parseNotificationMutationResult("<html><title>Login</title></html>", 200)
        assertNull(html200)
    }

    @Test
    fun parsesRealtimeBroadcastNotificationPayload() {
        val payload = """
            {
              "id": "uuid-999",
              "type": "App\\Notifications\\GradePostedNotification",
              "title": "Final Grade Posted",
              "message": "Your final grade for CS-102 is now available.",
              "status": "success"
            }
        """.trimIndent()

        val item = parseRealtimeBroadcastNotification(payload)
        assertNotNull(item)
        assertEquals("uuid-999", item.id)
        assertEquals("GradePostedNotification", item.type)
        assertEquals("Final Grade Posted", item.title)
        assertTrue(item.isUnread)
        assertFalse(item.isSyntheticRealtimeId)
    }

    @Test
    fun formatsIsoTimestampsRelativelyAndPreservesHumanStrings() {
        // 2026-12-03T15:30:00+08:00 == 2026-12-03T07:30:00Z == 1796283000000 ms
        val nowMs = 1796283000_000L
        assertEquals("Just now", formatIsoNotificationTimestamp("2026-12-03T15:29:30+08:00", nowMs))
        assertEquals("5m ago", formatIsoNotificationTimestamp("2026-12-03T15:25:00+08:00", nowMs))
        assertEquals("2h ago", formatIsoNotificationTimestamp("2026-12-03T13:30:00+08:00", nowMs))
        assertEquals("Yesterday", formatIsoNotificationTimestamp("2026-12-02T10:00:00+08:00", nowMs))
        assertEquals("3d ago", formatIsoNotificationTimestamp("2026-11-30T15:00:00+08:00", nowMs))
        assertEquals("Nov 10", formatIsoNotificationTimestamp("2026-11-10T09:00:00+08:00", nowMs))
        assertEquals("5 minutes ago", formatIsoNotificationTimestamp("5 minutes ago", nowMs))
    }

    @Test
    fun resolvesSafeNotificationActionUrlsOnly() {
        assertEquals(
            "https://portal.school.edu/student/grades",
            resolveNotificationActionUrl("https://portal.school.edu/", "/student/grades"),
        )
        assertEquals(
            "https://docs.school.edu/memo",
            resolveNotificationActionUrl("https://portal.school.edu", "https://docs.school.edu/memo"),
        )
        assertNull(resolveNotificationActionUrl("https://portal.school.edu", "/"))
        assertNull(resolveNotificationActionUrl("https://portal.school.edu", "javascript:alert(1)"))
        assertNull(resolveNotificationActionUrl("https://portal.school.edu", "//evil.example/x"))
    }

    @Test
    fun inboxStateDiscardsStaleFetchAfterMutationAndRollsBackFailures() {
        val state = NotificationInboxState()
        state.ensureInitialized(isLiveSession = true, currentSessionKey = "https://portal.school.edu|1")

        val item1 = KoNotificationItem("u-1", "Notice", "First", "Msg 1", "bell", "info", null, null, "Just now")
        val item2 = KoNotificationItem("u-2", "Notice", "Second", "Msg 2", "bell", "info", null, "Yesterday", "Yesterday")

        // Initial load
        val (fetch1, mutGen1) = state.beginFetch(append = false)
        state.applyFetchResult(
            result = KoApiResult.Success(KoNotificationFeed(listOf(item1, item2), unreadCount = 1, total = 2)),
            requestedFilter = NotificationFilter.All,
            page = 1,
            append = false,
            myFetchGen = fetch1,
            startMutationGen = mutGen1,
        )
        assertEquals(2, state.items.size)
        assertEquals(1, state.unreadCount)
        assertEquals(1, state.readCount)

        // Start a refresh GET while user deletes item1 before GET completes
        val (staleFetch, staleMutGen) = state.beginFetch(append = false)
        val deleteSnap = state.beginDelete(item1)
        assertNotNull(deleteSnap)
        assertEquals(1, state.items.size)
        assertEquals(0, state.unreadCount)

        // Stale GET resolves with old list — must NOT overwrite the delete!
        state.applyFetchResult(
            result = KoApiResult.Success(KoNotificationFeed(listOf(item1, item2), unreadCount = 1, total = 2)),
            requestedFilter = NotificationFilter.All,
            page = 1,
            append = false,
            myFetchGen = staleFetch,
            startMutationGen = staleMutGen,
        )
        assertEquals(1, state.items.size)
        assertEquals(0, state.unreadCount)

        // If delete fails on server, state rolls back cleanly
        state.completeDelete(deleteSnap, KoApiResult.Failure("Server error"))
        assertEquals(2, state.items.size)
        assertEquals("u-1", state.items[0].id)
        assertEquals(1, state.unreadCount)
        assertEquals("Server error", state.errorMessage)

        // Clear read failure rolls back cleanly too
        val clearSnap = state.beginClear(NotificationClearScope.Read)
        assertNotNull(clearSnap)
        assertEquals(1, state.items.size)
        state.completeClear(NotificationClearScope.Read, clearSnap, KoApiResult.Failure("Clear failed"))
        assertEquals(2, state.items.size)
        assertEquals(2, state.totalCount)
        assertEquals("Clear failed", state.errorMessage)

        // Duplicate Pusher event must not double-increment unread count
        state.applyRealtimeIncoming(item1)
        assertEquals(1, state.unreadCount)
    }

    @Test
    fun ensureInitializedPreservesLiveNotificationsAcrossSameSession() {
        val state = NotificationInboxState()
        state.ensureInitialized(isLiveSession = true, currentSessionKey = "https://portal.school.edu|42")
        val item = KoNotificationItem("u-9", "Notice", "Live", "Server row", "bell", "info", null, null, "Just now")
        val (f, m) = state.beginFetch(append = false)
        state.applyFetchResult(
            result = KoApiResult.Success(KoNotificationFeed(listOf(item), unreadCount = 1, total = 1)),
            requestedFilter = NotificationFilter.All,
            page = 1,
            append = false,
            myFetchGen = f,
            startMutationGen = m,
        )

        // Re-entering with same live session key (e.g. toggling offline mode) keeps live rows
        state.ensureInitialized(isLiveSession = true, currentSessionKey = "https://portal.school.edu|42")
        assertEquals(1, state.items.size)
        assertEquals("u-9", state.items[0].id)
    }
}

package com.example.myapplication.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KoNotificationsApiTest {
    @Test
    fun parsesNotificationFeedAndPusherRealtimeConfig() {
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
                }
              ],
              "meta": {
                "unread_count": 1,
                "total": 2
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
        assertTrue(feed.items[0].isUnread)
        assertFalse(feed.items[1].isUnread)
        assertTrue(feed.realtime.isUsable)
        assertEquals("ws-ap1.pusher.com", feed.realtime.wsHost)
        assertEquals("private-App.Models.User.7", feed.realtime.channel)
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
    }
}

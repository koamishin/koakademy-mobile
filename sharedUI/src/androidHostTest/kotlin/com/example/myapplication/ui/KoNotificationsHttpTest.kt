package com.example.myapplication.ui

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class KoNotificationsHttpTest {

    @Test
    fun executesReadUnreadMarkAllDeleteAndClearEndpoints() = runBlocking {
        val requests = mutableListOf<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val key = "${exchange.requestMethod} ${exchange.requestURI.rawPath}" +
                (exchange.requestURI.rawQuery?.let { "?$it" } ?: "")
            requests += key
            val body = when {
                key.startsWith("GET /api/v1/notifications?") -> """
                    {
                      "data": [
                        { "id": "11111111-1111-4111-8111-111111111111", "title": "Hello", "message": "World", "readAt": null, "createdAt": "2026-12-03T15:00:00+08:00" }
                      ],
                      "meta": { "current_page": 2, "last_page": 3, "per_page": 30, "unread_count": 4, "total": 65 }
                    }
                """.trimIndent()
                key == "POST /api/v1/notifications/11111111-1111-4111-8111-111111111111/read" ->
                    """{"message":"Notification marked as read.","unread_count":3,"total":65,"read_at":"2026-12-03T15:05:00+08:00"}"""
                key == "POST /api/v1/notifications/11111111-1111-4111-8111-111111111111/unread" ->
                    """{"message":"Notification marked as unread.","unread_count":4,"total":65,"read_at":null}"""
                key == "POST /api/v1/notifications/read-all" ->
                    """{"message":"All notifications marked as read.","unread_count":0,"total":65}"""
                key == "DELETE /api/v1/notifications/11111111-1111-4111-8111-111111111111" ->
                    """{"message":"Notification removed.","deleted":true,"unread_count":0,"total":64}"""
                key == "DELETE /api/v1/notifications?scope=read" ->
                    """{"message":"Read notifications cleared.","deleted_count":64,"unread_count":0,"total":0}"""
                else -> """{"message":"Not found"}"""
            }
            val code = if (body.contains("Not found")) 404 else 200
            val bytes = body.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val id = "11111111-1111-4111-8111-111111111111"

            val fetched = fetchNotificationInbox(base, "tok", status = "unread", perPage = 30, page = 2)
            assertIs<KoApiResult.Success<KoNotificationFeed>>(fetched)
            assertEquals(2, fetched.value.currentPage)
            assertEquals(3, fetched.value.lastPage)
            assertEquals(4, fetched.value.unreadCount)
            assertEquals(65, fetched.value.total)

            val readRes = markNotificationRead(base, "tok", id)
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(readRes)
            assertEquals(3, readRes.value.unreadCount)
            assertEquals("2026-12-03T15:05:00+08:00", readRes.value.readAt)

            val unreadRes = markNotificationUnread(base, "tok", id)
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(unreadRes)
            assertEquals(4, unreadRes.value.unreadCount)

            val allReadRes = markAllNotificationsRead(base, "tok")
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(allReadRes)
            assertEquals(0, allReadRes.value.unreadCount)

            val delRes = deleteNotificationItem(base, "tok", id)
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(delRes)
            assertEquals(64, delRes.value.total)

            val clearRes = clearNotifications(base, "tok", scope = "read")
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(clearRes)
            assertEquals(64, clearRes.value.deletedCount)
            assertEquals(0, clearRes.value.total)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun clearNotificationsFallsBackToIndividualDeletesOnLegacyServers() = runBlocking {
        val deletedIds = mutableListOf<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.rawPath
            if (exchange.requestMethod == "DELETE" && path.startsWith("/api/v1/notifications/id-")) {
                deletedIds += path.removePrefix("/api/v1/notifications/")
                val body = """{"message":"Notification removed.","unread_count":0}""".toByteArray()
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            } else {
                val body = """{"message":"Route not found"}""".toByteArray()
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(404, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val res = clearNotifications(
                serverUrl = base,
                bearerToken = "tok",
                scope = "all",
                fallbackItemIds = listOf("id-1", "id-2", "rt-synthetic"),
            )
            assertIs<KoApiResult.Success<KoNotificationMutationResult>>(res)
            assertEquals(listOf("id-1", "id-2"), deletedIds)
            assertEquals(2, res.value.deletedCount)
            assertEquals(0, res.value.unreadCount)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun rejectsHtmlResponseOnMutationAndGuardsSyntheticRealtimeIds() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val html = if (exchange.requestURI.rawPath.contains("22222222")) {
                "<html><title>Maintenance Notice</title></html>"
            } else {
                "<html><title>Proxy Login</title></html>"
            }.toByteArray()
            exchange.responseHeaders.add("Content-Type", "text/html")
            exchange.sendResponseHeaders(200, html.size.toLong())
            exchange.responseBody.use { it.write(html) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val synthetic = markNotificationRead(base, "tok", "rt-999111")
            assertIs<KoApiResult.Failure>(synthetic)
            assertTrue(synthetic.message.contains("syncing", ignoreCase = true))

            val loginHtmlRes = markNotificationRead(base, "tok", "11111111-1111-4111-8111-111111111111")
            assertIs<KoApiResult.Failure>(loginHtmlRes)
            assertEquals(KoErrorCategory.Unauthorized, loginHtmlRes.error?.category)

            val genericHtmlRes = markNotificationRead(base, "tok", "22222222-2222-4222-8222-222222222222")
            assertIs<KoApiResult.Failure>(genericHtmlRes)
            assertEquals(KoErrorCategory.DecodeError, genericHtmlRes.error?.category)
        } finally {
            server.stop(0)
        }
    }
}

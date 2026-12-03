package com.example.myapplication.ui

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.Calendar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class ClassReminderSchedulerTest {

    @Test
    fun nextWeeklyTriggerMillisAlwaysSchedulesStrictlyInTheFutureOnMatchingWeekday() {
        val baseCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 3, 8, 50, 0) // Thursday 8:50 AM
            set(Calendar.MILLISECOND, 0)
        }
        val nowMs = baseCal.timeInMillis

        // Same day later (9:45 AM) -> today
        val laterToday = ClassScheduleReminderScheduler.nextWeeklyTriggerMillis(
            calendarDay = Calendar.THURSDAY,
            hour = 9,
            minute = 45,
            nowMs = nowMs,
        )
        val laterCal = Calendar.getInstance().apply { timeInMillis = laterToday }
        assertEquals(Calendar.THURSDAY, laterCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(3, laterCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, laterCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(45, laterCal.get(Calendar.MINUTE))

        // Already passed today (8:45 AM) -> next Thursday (Dec 10)
        val nextWeek = ClassScheduleReminderScheduler.nextWeeklyTriggerMillis(
            calendarDay = Calendar.THURSDAY,
            hour = 8,
            minute = 45,
            nowMs = nowMs,
        )
        val nextCal = Calendar.getInstance().apply { timeInMillis = nextWeek }
        assertEquals(Calendar.THURSDAY, nextCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(10, nextCal.get(Calendar.DAY_OF_MONTH))
        assertTrue(nextWeek > nowMs)
    }

    @Test
    fun registerRawPushDeviceTokenPostsAuthenticatedPayload() = runBlocking {
        var capturedPath = ""
        var capturedAuth = ""
        var capturedBody = ""

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            capturedPath = exchange.requestURI.path
            capturedAuth = exchange.requestHeaders.getFirst("Authorization").orEmpty()
            capturedBody = exchange.requestBody.bufferedReader().use { it.readText() }
            val resp = """{"message":"Push notification device registered."}""".toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, resp.size.toLong())
            exchange.responseBody.use { it.write(resp) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val result = registerRawPushDeviceToken(
                serverUrl = base,
                bearerToken = "koa_test_bearer_token",
                fcmToken = "fcm_device_token_12345678901234567890",
                appId = "ph.edu.mycampus.portal",
                classRemindersEnabled = true,
                reminderMinutesBefore = 15,
            )
            assertIs<KoApiResult.Success<String>>(result)
            assertEquals("/api/v1/notifications/devices", capturedPath)
            assertEquals("Bearer koa_test_bearer_token", capturedAuth)
            assertTrue(capturedBody.contains("fcm_device_token_12345678901234567890"))
            assertTrue(capturedBody.contains("ph.edu.mycampus.portal"))
            assertTrue(capturedBody.contains("\"class_reminders_enabled\":true"))
        } finally {
            server.stop(0)
        }
    }
}

package com.example.myapplication.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KoHelpDeskApiTest {
    @Test
    fun parsesHelpDeskTicketListAndReplies() {
        val json = """
            {
              "data": [
                {
                  "id": "42",
                  "type": "support",
                  "subject": "Registrar: Transcript status",
                  "message": "Checking on my TOR request.",
                  "status": "open",
                  "priority": "high",
                  "created_at": "1 hour ago",
                  "updated_at": "10 minutes ago",
                  "replies": [
                    {
                      "id": "99",
                      "author": "Registrar Staff",
                      "is_staff": true,
                      "is_mine": false,
                      "message": "Your TOR is ready for pickup.",
                      "created_at": "10 minutes ago"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val tickets = parseStudentHelpTicketsList(json)
        assertEquals(1, tickets.size)
        val first = tickets.first()
        assertEquals("42", first.id)
        assertEquals("support", first.type)
        assertEquals("high", first.priority)
        assertEquals("open", first.status)
        assertEquals(1, first.replies.size)
        assertTrue(first.replies.first().isStaff)
        assertFalse(first.replies.first().isMine)
    }

    @Test
    fun parsesSingleTicketResponse() {
        val json = """
            {
              "message": "Reply sent successfully.",
              "data": {
                "id": "42",
                "type": "issue",
                "subject": "Schedule sync",
                "message": "Room missing",
                "status": "open",
                "priority": "medium",
                "created_at": "2 days ago",
                "updated_at": "Just now",
                "replies": []
              }
            }
        """.trimIndent()

        val ticket = parseStudentHelpTicketSingle(json)
        assertNotNull(ticket)
        assertEquals("42", ticket.id)
        assertEquals("issue", ticket.type)
        assertEquals("medium", ticket.priority)
    }
}

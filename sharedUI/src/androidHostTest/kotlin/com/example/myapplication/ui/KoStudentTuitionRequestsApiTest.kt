package com.example.myapplication.ui

import com.example.myapplication.portal.SampleStudentPortal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KoStudentTuitionRequestsApiTest {

    @Test
    fun parsesTuitionUpdateRequestsBoardWithPeriodsReceiptsAndEvents() {
        val json = """
            {
              "data": {
                "currency": "₱",
                "summary": {
                  "total": 1,
                  "open": 1,
                  "pending": 0,
                  "in_review": 1,
                  "resolved": 0,
                  "rejected": 0
                },
                "periods": [
                  {
                    "school_year": "2026-2027",
                    "semester": 1,
                    "label": "2026-2027 · 1st Semester",
                    "tuition_summary": {
                      "overall_tuition": 24000.0,
                      "paid": 12000.0,
                      "total_balance": 12000.0,
                      "discount": 0.0,
                      "status": "Partial"
                    }
                  },
                  {
                    "school_year": "2025-2026",
                    "semester": 3,
                    "label": "2025-2026 · Summer Term",
                    "tuition_summary": null
                  }
                ],
                "requests": [
                  {
                    "id": 42,
                    "school_year": "2026-2027",
                    "semester": 1,
                    "period_label": "2026-2027 · 1st Semester",
                    "concern_type": "missing_payment",
                    "amount": 5500.5,
                    "receipt_number": "OR-226432",
                    "details": "Paid at Window 2 on Monday morning.",
                    "status": "in_review",
                    "can_withdraw": false,
                    "resolution_note": null,
                    "reviewer_name": "Ms. Lorna Perez",
                    "submitted_at_label": "Oct 20, 2026 · 10:14 AM",
                    "receipts": [
                      {
                        "id": 7,
                        "receipt_number": "OR-226432",
                        "amount": 5500.5,
                        "file_name": "or-226432.jpg",
                        "mime_type": "image/jpeg",
                        "file_size": 102400,
                        "has_image": true,
                        "image_url": "https://portal.school.edu/api/v1/student/tuition-update-requests/receipts/7"
                      }
                    ],
                    "events": [
                      {
                        "id": 1,
                        "event": "submitted",
                        "to_status": "pending",
                        "created_at_label": "Oct 20, 2026 · 10:14 AM"
                      },
                      {
                        "id": 2,
                        "event": "claimed",
                        "from_status": "pending",
                        "to_status": "in_review",
                        "actor_name": "Ms. Lorna Perez",
                        "created_at_label": "Oct 20, 2026 · 1:40 PM"
                      }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()

        val board = parseTuitionUpdateRequestsBoard(json)
        assertNotNull(board)
        assertEquals("₱", board.currency)
        assertEquals(2, board.periods.size)
        assertEquals(12000.0, board.periods.first().balance)
        assertEquals(3, board.periods[1].semester)

        assertEquals(1, board.requests.size)
        val req = board.requests.first()
        assertEquals(42L, req.id)
        assertEquals(TuitionUpdateConcernType.MissingPayment, req.concernType)
        assertEquals(TuitionUpdateRequestStatus.InReview, req.status)
        assertEquals(false, req.canWithdraw)
        assertEquals(1, req.receipts.size)
        assertTrue(req.receipts.first().isImage)
        assertEquals(2, req.events.size)
        assertEquals("Claimed for review", req.events[1].displayTitle)

        val duplicate = board.findActiveDuplicate("2026-2027", 1, TuitionUpdateConcernType.MissingPayment)
        assertNotNull(duplicate)
        assertNull(board.findActiveDuplicate("2026-2027", 1, TuitionUpdateConcernType.Discount))
    }

    @Test
    fun supportsDemoBoardLocalCreateWithdrawAndFormatting() {
        val board = sampleStudentTuitionUpdateRequestsBoard(SampleStudentPortal.effectiveBillingTerms)
        assertTrue(board.periods.isNotEmpty())
        assertEquals(1, board.summary.open)
        assertEquals(1, board.summary.resolved)

        val created = StudentTuitionUpdateRequestItem(
            id = 999L,
            schoolYear = "2026-2027",
            semester = 1,
            periodLabel = formatTuitionPeriodLabel("2026-2027", 1),
            concernType = TuitionUpdateConcernType.SubjectChange,
            amount = 2400.0,
            details = "Dropped CS 204 lab section during add/drop week.",
            status = TuitionUpdateRequestStatus.Pending,
            canWithdraw = true,
        )
        val afterCreate = board.withLocalCreated(created)
        assertEquals(2, afterCreate.summary.open)
        assertEquals(3, afterCreate.summary.total)

        val afterWithdraw = afterCreate.withLocalWithdrawn(999L)
        assertEquals(1, afterWithdraw.summary.open)
        assertEquals(2, afterWithdraw.summary.total)

        assertEquals("₱12,500.50", formatTuitionAmount(12500.5, "₱"))
        assertEquals("2025-2026 · Summer Term", formatTuitionPeriodLabel("2025-2026", 3))
    }
}

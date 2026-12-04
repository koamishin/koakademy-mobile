package com.example.myapplication.ui

import com.example.myapplication.portal.AdminTransactionOrigin
import com.example.myapplication.portal.AdminTransactionRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AdminTransactionsParserTest {

    @Test
    fun parsesTransactionsFeedAndOriginAnalyticsPayload() {
        val json = """
            {
              "data": [
                {
                  "id": "44",
                  "student_transaction_id": "88",
                  "transaction_number": "4829104412",
                  "receipt_number": "OR-WEB-1001",
                  "reference_number": "OR-WEB-1001",
                  "student_db_id": "12",
                  "student_id": "2026-1001",
                  "student_name": "Ada Santos",
                  "student_program": "BSCS",
                  "student_program_title": "BS Computer Science",
                  "student_year_level": "2nd Year",
                  "amount": 11500,
                  "payment_method": "GCash",
                  "status": "Paid",
                  "status_key": "paid",
                  "origin_key": "cashier_web",
                  "origin_label": "Cashier Desk",
                  "origin_channel": "web",
                  "origin_detail": "Web Cashier Desk · Maria Reyes",
                  "origin_reference_id": null,
                  "cashier_name": "Maria Reyes",
                  "cashier_role": "Administrator",
                  "primary_category": "tuition_fee",
                  "primary_category_label": "Tuition Fee",
                  "description": "Walk-in midterm settlement",
                  "charge_items": [
                    {"key": "tuition_fee", "label": "Tuition Fee", "target_type": "assessment", "amount": 10000, "notes": "2026-2027 / Semester 1"},
                    {"key": "miscelanous_fee", "label": "Miscellaneous Fee", "target_type": "fee", "amount": 1500, "notes": "Miscellaneous Fee"}
                  ],
                  "academic_period": "2026-2027 · Sem 1",
                  "receipt_email_status": "sent",
                  "official_document_number": "RCPT-2026-0044",
                  "paid_at": "Dec 4, 2026 · 10:15 AM",
                  "paid_at_iso": "2026-12-04T10:15:00+08:00",
                  "relative_time": "2 minutes ago"
                }
              ],
              "analytics": {
                "range": "7d",
                "range_label": "Last 7 Days",
                "total_volume": 37500,
                "transaction_count": 4,
                "average_ticket": 9375,
                "today_volume": 16500,
                "today_count": 2,
                "previous_period_volume": 10000,
                "growth_percent": 275.0,
                "peak_bucket_label": "Fri",
                "peak_bucket_volume": 16500,
                "trend": [
                  {"key": "2026-12-03", "label": "Thu", "volume": 9000, "count": 1},
                  {"key": "2026-12-04", "label": "Fri", "volume": 16500, "count": 2}
                ],
                "by_origin": [
                  {"key": "tuition_request", "label": "Tuition Request", "channel": "student_portal", "volume": 12000, "count": 1, "percent": 32},
                  {"key": "cashier_web", "label": "Cashier Desk", "channel": "web", "volume": 11500, "count": 1, "percent": 31}
                ],
                "by_method": [
                  {"method": "Bank Transfer", "volume": 12000, "count": 1, "percent": 32},
                  {"method": "GCash", "volume": 11500, "count": 1, "percent": 31}
                ],
                "by_category": [
                  {"key": "tuition_fee", "label": "Tuition Fee", "volume": 35000, "count": 4, "percent": 93}
                ],
                "by_program": [
                  {"code": "BSCS", "title": "BS Computer Science", "volume": 20500, "count": 2, "percent": 55}
                ],
                "top_cashiers": [
                  {"name": "Maria Reyes", "role": "Administrator", "volume": 28500, "count": 3, "avg_ticket": 9500, "percent": 76}
                ],
                "available_origins": [
                  {"key": "cashier_web", "label": "Cashier Desk", "channel": "web", "count": 1},
                  {"key": "tuition_request", "label": "Tuition Request", "channel": "student_portal", "count": 1}
                ],
                "available_methods": [
                  {"method": "GCash", "count": 1}
                ]
              },
              "meta": {
                "current_page": 1,
                "per_page": 25,
                "total": 4,
                "last_page": 1,
                "has_more": false,
                "filtered_volume": 37500
              }
            }
        """.trimIndent()

        val feed = parseAdminTransactionsFeedJson(json)
        assertNotNull(feed)
        assertEquals(1, feed.items.size)
        assertEquals(AdminTransactionRange.Week, feed.analytics.range)
        assertEquals(37_500.0, feed.analytics.totalVolume)
        assertEquals(275.0, feed.analytics.growthPercent)
        assertEquals(2, feed.analytics.byOrigin.size)
        assertEquals(AdminTransactionOrigin.TuitionRequest, feed.analytics.byOrigin.first().origin)
        assertEquals(2, feed.items.first().chargeItems.size)
        assertEquals("Cashier Desk", feed.items.first().originLabel)
        assertEquals(2, feed.analytics.availableOrigins.size)
        assertEquals(4, feed.total)
    }

    @Test
    fun parsesSingleTransactionProvenanceDetailPayload() {
        val json = """
            {
              "data": {
                "id": "55",
                "transaction_number": "9911223344",
                "receipt_number": "BPI-88441",
                "student_id": "2026-1002",
                "student_name": "Marco Villanueva",
                "student_program": "BSA",
                "amount": 12000,
                "payment_method": "Bank Transfer",
                "status": "Paid",
                "origin_key": "tuition_request",
                "origin_label": "Tuition Request",
                "origin_channel": "student_portal",
                "origin_detail": "Verified from Student Tuition Request #55",
                "origin_reference_id": "55",
                "cashier_name": "Maria Reyes",
                "cashier_role": "Administrator",
                "primary_category": "tuition_fee",
                "primary_category_label": "Tuition Fee",
                "charge_items": [
                  {"key": "tuition_fee", "label": "Tuition Fee", "target_type": "assessment", "amount": 12000, "notes": ""}
                ],
                "student_email": "marco@school.edu",
                "student_balance": {
                  "overall_tuition": 40000,
                  "total_paid": 12000,
                  "remaining_balance": 28000,
                  "school_year": "2026-2027",
                  "semester": 1
                },
                "linked_tuition_request": {
                  "id": "55",
                  "concern_type": "missing_payment",
                  "receipt_number": "BPI-88441",
                  "reviewer_name": "Maria Reyes",
                  "resolution_note": "Verified with accounting ledger",
                  "submitted_at": "Dec 2, 2026 · 3:00 PM"
                },
                "receipt_delivery": {
                  "status": "sent",
                  "document_number": "RCPT-2026-0055",
                  "recipient": "marco@school.edu",
                  "sent_at": "Dec 2, 2026 · 3:10 PM",
                  "error": ""
                },
                "admin_ledger": {
                  "type": "credit",
                  "description": "Cashier payment",
                  "status": "paid"
                }
              }
            }
        """.trimIndent()

        val detail = parseAdminTransactionDetailJson(json)
        assertNotNull(detail)
        assertEquals(AdminTransactionOrigin.TuitionRequest, detail.item.origin)
        assertEquals("55", detail.item.originReferenceId)
        assertEquals(28_000.0, detail.studentBalance?.remainingBalance)
        assertEquals("BPI-88441", detail.linkedTuitionRequest?.receiptNumber)
        assertEquals("RCPT-2026-0055", detail.receiptDelivery.documentNumber)
        assertTrue(detail.adminLedgerDescription.isNotBlank())
    }
}

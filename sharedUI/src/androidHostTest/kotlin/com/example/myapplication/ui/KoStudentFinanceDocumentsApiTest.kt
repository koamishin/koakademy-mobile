package com.example.myapplication.ui

import com.example.myapplication.ui.student.formatMoney
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KoStudentFinanceDocumentsApiTest {

    @Test
    fun parsesEnrichedStudentFinanceDiscountsCreditsCurrencyAndPayments() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 9,
                  "student_id": "20260088",
                  "full_name": "Villanueva, Maya Cruz",
                  "program": "BS Computer Science",
                  "year_level": "2nd Year",
                  "section": "CS-2A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "term_short": "First Semester",
                "finance_enabled": true,
                "courses": [],
                "announcements": [],
                "finance": {
                  "enabled": true,
                  "currency": "$",
                  "tuition_total": 9500.0,
                  "tuition_paid": 10000.0,
                  "tuition_balance": "$0.00",
                  "tuition_due": "Up to date",
                  "credit_amount": 500.0,
                  "credit": "$500.00",
                  "discount_percent": 20,
                  "discount_amount": 2000.0,
                  "discount_name": "Academic Scholar",
                  "assessment_adjustment": -500.0,
                  "adjustment_note": "Early bird rebate",
                  "enrollment_id": 44,
                  "has_assessment_pdf": true,
                  "fees": [
                    { "label": "Tuition / Lecture fees", "amount": "$10,000.00" },
                    { "label": "Academic Scholar (20%)", "amount": "-$2,000.00" },
                    { "label": "Assessment adjustment · Early bird rebate", "amount": "-$500.00" }
                  ],
                  "payments": [
                    {
                      "id": 301,
                      "transaction_id": 301,
                      "date": "Aug 15, 2026",
                      "method": "Cash",
                      "reference": "OR-2026-9001",
                      "amount": "$10,000.00",
                      "description": "Full tuition settlement",
                      "status": "Verified",
                      "origin_channel": "web",
                      "origin_label": "Cashier Desk",
                      "cashier_name": "Cashier Maria",
                      "official_receipt_available": true,
                      "official_receipt_document_number": "EREC-20260815-0001"
                    }
                  ],
                  "terms": [
                    {
                      "id": "12",
                      "enrollment_id": 44,
                      "has_assessment_pdf": true,
                      "school_year": "2026 - 2027",
                      "semester": 1,
                      "term_label": "1st Sem · 2026 - 2027",
                      "term_full": "First Semester · A.Y. 2026 - 2027",
                      "is_current": true,
                      "status": "Settled",
                      "currency": "$",
                      "tuition_total": 9500.0,
                      "tuition_paid": 10000.0,
                      "tuition_balance_amount": 0.0,
                      "tuition_balance": "$0.00",
                      "tuition_due": "Up to date",
                      "credit_amount": 500.0,
                      "credit": "$500.00",
                      "discount_percent": 20,
                      "discount_amount": 2000.0,
                      "discount_name": "Academic Scholar",
                      "assessment_adjustment": -500.0,
                      "adjustment_note": "Early bird rebate",
                      "fees": [
                        { "label": "Tuition / Lecture fees", "amount": "$10,000.00" },
                        { "label": "Academic Scholar (20%)", "amount": "-$2,000.00" }
                      ],
                      "installments": [],
                      "payments": [
                        {
                          "id": 301,
                          "transaction_id": 301,
                          "date": "Aug 15, 2026",
                          "method": "Cash",
                          "reference": "OR-2026-9001",
                          "amount": "$10,000.00",
                          "description": "Full tuition settlement",
                          "status": "Verified",
                          "origin_channel": "web",
                          "origin_label": "Cashier Desk",
                          "cashier_name": "Cashier Maria",
                          "official_receipt_available": true,
                          "official_receipt_document_number": "EREC-20260815-0001"
                        }
                      ]
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertTrue(parsed.financeEnabled)
        assertEquals("$", parsed.currencySymbol)
        assertEquals(500.0, parsed.creditAmount)
        assertEquals("$500.00", parsed.creditFormatted)
        assertEquals(20, parsed.discountPercent)
        assertEquals(2000.0, parsed.discountAmount)
        assertEquals("Academic Scholar", parsed.discountName)
        assertEquals(-500.0, parsed.assessmentAdjustment)
        assertEquals("Early bird rebate", parsed.adjustmentNote)
        assertEquals(44L, parsed.enrollmentId)
        assertTrue(parsed.hasAssessmentPdf)

        val term = parsed.billingTerms.single()
        assertEquals("$", term.currencySymbol)
        assertEquals(500.0, term.creditAmount)
        assertEquals(20, term.discountPercent)
        assertEquals("Academic Scholar", term.discountName)
        assertTrue(term.hasAssessmentPdf)
        assertEquals(44L, term.enrollmentId)

        val payment = term.payments.single()
        assertEquals(301L, payment.transactionId)
        assertEquals("Full tuition settlement", payment.description)
        assertEquals("Verified", payment.status)
        assertEquals("Cashier Desk", payment.originLabel)
        assertEquals("Cashier Maria", payment.cashierName)
        assertTrue(payment.officialReceiptAvailable)
        assertEquals("EREC-20260815-0001", payment.officialReceiptDocumentNumber)
    }

    @Test
    fun parsesDisabledFinanceToggleStateSafely() {
        val json = """
            {
              "data": {
                "student": { "student_id": "20260002", "full_name": "Test Student" },
                "finance_enabled": false,
                "finance": { "enabled": false, "fees": [], "payments": [], "terms": [] },
                "courses": [],
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertFalse(parsed.financeEnabled)
        assertTrue(parsed.billingTerms.isEmpty())
    }

    @Test
    fun parsesIssuedOfficialSoaMetadataAndFormatsMultiCurrency() {
        val json = """
            {
              "message": "Your official Statement of Account is ready to download.",
              "issuance": {
                "uuid": "c4f1d2e3-1111-4222-8333-444455556666",
                "document_number": "SOA-20261204-ABCDEF1234",
                "status": "ready",
                "issued_at": "December 04, 2026 05:00 PM",
                "verification_code": "C4F1D2E31111",
                "verification_url": "https://portal.test/soa/verify/tok123",
                "download_url": "https://portal.test/api/v1/student/finance/soa/c4f1d2e3-1111-4222-8333-444455556666/download"
              }
            }
        """.trimIndent()

        val meta = parseIssuedOfficialSoaMeta(json)
        assertNotNull(meta)
        assertEquals("c4f1d2e3-1111-4222-8333-444455556666", meta.uuid)
        assertEquals("SOA-20261204-ABCDEF1234", meta.documentNumber)
        assertEquals("ready", meta.status)
        assertEquals("C4F1D2E31111", meta.verificationCode)
        assertEquals(
            "https://portal.test/api/v1/student/finance/soa/c4f1d2e3-1111-4222-8333-444455556666/download",
            meta.downloadUrl,
        )

        assertNull(parseIssuedOfficialSoaMeta("""{"message":"bad"}"""))
        assertEquals("₱12,500.50", formatMoney(12500.5))
        assertEquals("$1,250.00", formatMoney(1250.0, "$"))
        assertEquals("-$500.00", formatMoney(-500.0, "$"))
    }
}

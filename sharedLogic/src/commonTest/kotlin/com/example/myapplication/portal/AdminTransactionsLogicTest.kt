package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdminTransactionsLogicTest {

    private val sample = listOf(
        AdminTransactionItem(
            id = "1",
            transactionNumber = "1000000001",
            receiptNumber = "OR-101",
            studentId = "2026-001",
            studentName = "Ada Santos",
            studentProgram = "BSCS",
            amount = 11_500.0,
            paymentMethod = "GCash",
            originKey = "cashier_web",
            originLabel = "Cashier Desk",
            originDetail = "Web Cashier Desk · Maria Reyes",
            cashierName = "Maria Reyes",
            cashierRole = "Cashier",
            primaryCategory = "tuition_fee",
            primaryCategoryLabel = "Tuition Fee",
            chargeItems = listOf(
                AdminTransactionChargeItem("tuition_fee", "Tuition Fee", "assessment", 10_000.0),
                AdminTransactionChargeItem("miscelanous_fee", "Miscellaneous Fee", "fee", 1_500.0),
            ),
            paidAt = "Today · 10:15 AM",
            relativeTime = "10m ago",
        ),
        AdminTransactionItem(
            id = "2",
            transactionNumber = "1000000002",
            receiptNumber = "OR-102",
            studentId = "2026-002",
            studentName = "Marco Villanueva",
            studentProgram = "BSA",
            amount = 5_000.0,
            paymentMethod = "Maya",
            originKey = "mobile_admin",
            originLabel = "Mobile Cashier",
            originDetail = "Recorded via Mobile Admin",
            cashierName = "Carlo Lim",
            cashierRole = "Accounting Officer",
            primaryCategory = "tuition_fee",
            primaryCategoryLabel = "Tuition Fee",
            chargeItems = listOf(
                AdminTransactionChargeItem("tuition_fee", "Tuition Fee", "assessment", 5_000.0),
            ),
            paidAt = "Yesterday · 3:00 PM",
            relativeTime = "1d ago",
        ),
    )

    @Test
    fun computesOriginAndItemizedCategoryAnalyticsCorrectly() {
        val feed = computeLocalTransactionsFeed(
            allItems = sample,
            range = AdminTransactionRange.Month,
        )

        assertEquals(2, feed.total)
        assertEquals(16_500.0, feed.analytics.totalVolume)
        assertEquals(8_250.0, feed.analytics.averageTicket)
        assertEquals(2, feed.analytics.byOrigin.size)
        assertEquals("cashier_web", feed.analytics.byOrigin.first().key)
        assertEquals(11_500.0, feed.analytics.byOrigin.first().volume)

        val tuitionCat = feed.analytics.byCategory.first { it.key == "tuition_fee" }
        val miscCat = feed.analytics.byCategory.first { it.key == "miscelanous_fee" }
        assertEquals(15_000.0, tuitionCat.volume)
        assertEquals(2, tuitionCat.count)
        assertEquals(1_500.0, miscCat.volume)
        assertEquals(1, miscCat.count)
    }

    @Test
    fun filtersByOriginWhilePreservingAvailableOriginFacets() {
        val feed = computeLocalTransactionsFeed(
            allItems = sample,
            range = AdminTransactionRange.Month,
            originFilter = "mobile_admin",
        )

        assertEquals(1, feed.items.size)
        assertEquals("OR-102", feed.items.first().receiptNumber)
        assertEquals(5_000.0, feed.filteredVolume)
        assertEquals(2, feed.analytics.availableOrigins.size)
    }

    @Test
    fun buildsEscapedCsvWithOriginColumns() {
        val csv = buildTransactionsCsv(sample)
        val lines = csv.trim().lines()
        assertEquals(3, lines.size)
        assertTrue(lines.first().contains("Origin,Origin Detail,Category,Cashier,Status"))
        assertTrue(lines[1].contains("Cashier Desk"))
        assertTrue(lines[2].contains("Mobile Cashier"))
    }
}

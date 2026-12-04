package com.example.myapplication.portal

import kotlin.math.roundToInt

/** Supported timeframe presets for Admin Transactions & Analytics. */
enum class AdminTransactionRange(
    val apiValue: String,
    val chipLabel: String,
    val fullLabel: String,
) {
    Today("today", "Today", "Today"),
    Week("7d", "7D", "Last 7 Days"),
    Month("30d", "30D", "Last 30 Days"),
    Term("term", "Term", "Current Term"),
    All("all", "All", "All Time"),
    ;

    companion object {
        fun fromApi(raw: String): AdminTransactionRange =
            entries.firstOrNull { it.apiValue.equals(raw.trim(), ignoreCase = true) } ?: Month
    }
}

/** Canonical provenance / origin describing where a financial transaction came from. */
enum class AdminTransactionOrigin(
    val key: String,
    val label: String,
    val shortLabel: String,
    val channel: String,
) {
    CashierWeb("cashier_web", "Cashier Desk", "Cashier", "web"),
    Enrollment("enrollment", "Enrollment Counter", "Enrollment", "enrollment"),
    MobileAdmin("mobile_admin", "Mobile Cashier", "Mobile", "mobile"),
    TuitionRequest("tuition_request", "Tuition Request", "Request", "student_portal"),
    CampusStore("campus_store", "Campus Store", "Store", "pos"),
    BatchImport("batch_import", "Batch Import", "Batch", "batch"),
    System("system", "Direct / System", "System", "system"),
    ;

    companion object {
        fun fromKey(raw: String): AdminTransactionOrigin =
            entries.firstOrNull { it.key.equals(raw.trim(), ignoreCase = true) } ?: System
    }
}

/** Individual itemized fee, tuition, or inventory allocation inside a transaction. */
data class AdminTransactionChargeItem(
    val key: String,
    val label: String,
    val targetType: String = "assessment",
    val amount: Double,
    val notes: String = "",
)

/** Rich financial transaction row with full origin provenance and itemized charges. */
data class AdminTransactionItem(
    val id: String,
    val studentTransactionId: String = "",
    val transactionNumber: String,
    val receiptNumber: String,
    val referenceNumber: String = "",
    val studentDbId: String = "",
    val studentId: String,
    val studentName: String,
    val studentProgram: String = "General",
    val studentProgramTitle: String = studentProgram,
    val studentYearLevel: String = "",
    val amount: Double,
    val paymentMethod: String,
    val status: String = "Paid",
    val statusKey: String = status.lowercase(),
    val originKey: String = AdminTransactionOrigin.CashierWeb.key,
    val originLabel: String = AdminTransactionOrigin.fromKey(originKey).label,
    val originChannel: String = AdminTransactionOrigin.fromKey(originKey).channel,
    val originDetail: String = "",
    val originReferenceId: String? = null,
    val cashierName: String = "System",
    val cashierRole: String = "Staff",
    val primaryCategory: String = "tuition_fee",
    val primaryCategoryLabel: String = "Tuition Fee",
    val description: String = "",
    val chargeItems: List<AdminTransactionChargeItem> = emptyList(),
    val academicPeriod: String = "",
    val receiptEmailStatus: String = "",
    val officialDocumentNumber: String = "",
    val paidAt: String = "Today",
    val paidAtIso: String = "",
    val relativeTime: String = "Just now",
) {
    val origin: AdminTransactionOrigin
        get() = AdminTransactionOrigin.fromKey(originKey)
}

/** Trend bucket for interactive collection bar chart. */
data class AdminTransactionTrendPoint(
    val key: String,
    val label: String,
    val volume: Double,
    val count: Int,
)

/** Revenue & count share attributed to a transaction origin (where transactions came from). */
data class AdminTransactionOriginSlice(
    val key: String,
    val label: String,
    val channel: String,
    val volume: Double,
    val count: Int,
    val percent: Int,
) {
    val origin: AdminTransactionOrigin
        get() = AdminTransactionOrigin.fromKey(key)
}

/** Revenue & count share by payment method / rail. */
data class AdminTransactionMethodSlice(
    val method: String,
    val volume: Double,
    val count: Int,
    val percent: Int,
)

/** Revenue & count share by itemized charge / fee category. */
data class AdminTransactionCategorySlice(
    val key: String,
    val label: String,
    val volume: Double,
    val count: Int,
    val percent: Int,
)

/** Revenue & count share by student academic program. */
data class AdminTransactionProgramSlice(
    val code: String,
    val title: String,
    val volume: Double,
    val count: Int,
    val percent: Int,
)

/** Collections processed per staff member / cashier desk. */
data class AdminTransactionCashierSlice(
    val name: String,
    val role: String,
    val volume: Double,
    val count: Int,
    val avgTicket: Double,
    val percent: Int,
)

/** Available facet chip count in the active timeframe. */
data class AdminTransactionFacetOption(
    val key: String,
    val label: String,
    val count: Int,
)

/** Complete transaction analytics snapshot for a timeframe & filter state. */
data class AdminTransactionAnalytics(
    val range: AdminTransactionRange = AdminTransactionRange.Month,
    val rangeLabel: String = range.fullLabel,
    val totalVolume: Double = 0.0,
    val transactionCount: Int = 0,
    val averageTicket: Double = 0.0,
    val todayVolume: Double = 0.0,
    val todayCount: Int = 0,
    val previousPeriodVolume: Double? = null,
    val growthPercent: Double? = null,
    val peakBucketLabel: String = "",
    val peakBucketVolume: Double = 0.0,
    val trend: List<AdminTransactionTrendPoint> = emptyList(),
    val byOrigin: List<AdminTransactionOriginSlice> = emptyList(),
    val byMethod: List<AdminTransactionMethodSlice> = emptyList(),
    val byCategory: List<AdminTransactionCategorySlice> = emptyList(),
    val byProgram: List<AdminTransactionProgramSlice> = emptyList(),
    val topCashiers: List<AdminTransactionCashierSlice> = emptyList(),
    val availableOrigins: List<AdminTransactionFacetOption> = emptyList(),
    val availableMethods: List<AdminTransactionFacetOption> = emptyList(),
)

/** Paginated transactions feed paired with live server analytics. */
data class AdminTransactionsFeed(
    val items: List<AdminTransactionItem> = emptyList(),
    val analytics: AdminTransactionAnalytics = AdminTransactionAnalytics(),
    val currentPage: Int = 1,
    val perPage: Int = 25,
    val total: Int = items.size,
    val lastPage: Int = 1,
    val hasMore: Boolean = false,
    val filteredVolume: Double = items.sumOf { it.amount },
)

data class AdminTransactionStudentBalance(
    val overallTuition: Double,
    val totalPaid: Double,
    val remainingBalance: Double,
    val schoolYear: String = "",
    val semester: Int = 1,
)

data class AdminTransactionLinkedEnrollment(
    val id: String,
    val schoolYear: String,
    val semester: Int,
    val status: String,
)

data class AdminTransactionLinkedRequest(
    val id: String,
    val concernType: String,
    val receiptNumber: String = "",
    val reviewerName: String = "",
    val resolutionNote: String = "",
    val submittedAt: String = "",
)

data class AdminTransactionReceiptDelivery(
    val status: String = "not_sent",
    val documentNumber: String = "",
    val recipient: String = "",
    val sentAt: String = "",
    val error: String = "",
)

/** Deep provenance & receipt dossier for a single transaction. */
data class AdminTransactionDetail(
    val item: AdminTransactionItem,
    val studentEmail: String = "",
    val studentBalance: AdminTransactionStudentBalance? = null,
    val linkedEnrollment: AdminTransactionLinkedEnrollment? = null,
    val linkedTuitionRequest: AdminTransactionLinkedRequest? = null,
    val receiptDelivery: AdminTransactionReceiptDelivery = AdminTransactionReceiptDelivery(),
    val adminLedgerDescription: String = "",
)

private fun csvEscape(raw: String): String {
    val clean = raw.replace("\r\n", " ").replace('\n', ' ')
    return if (clean.any { it == ',' || it == '"' }) {
        "\"${clean.replace("\"", "\"\"")}\""
    } else {
        clean
    }
}

/** Builds a clean RFC-4180 CSV export of transactions including origin provenance and category. */
fun buildTransactionsCsv(items: List<AdminTransactionItem>): String = buildString {
    appendLine("Receipt,Transaction #,Date,Student ID,Student Name,Program,Amount,Method,Origin,Origin Detail,Category,Cashier,Status")
    items.forEach { tx ->
        append(csvEscape(tx.receiptNumber)).append(',')
        append(csvEscape(tx.transactionNumber)).append(',')
        append(csvEscape(tx.paidAt)).append(',')
        append(csvEscape(tx.studentId)).append(',')
        append(csvEscape(tx.studentName)).append(',')
        append(csvEscape(tx.studentProgram)).append(',')
        append(tx.amount).append(',')
        append(csvEscape(tx.paymentMethod)).append(',')
        append(csvEscape(tx.originLabel)).append(',')
        append(csvEscape(tx.originDetail)).append(',')
        append(csvEscape(tx.primaryCategoryLabel)).append(',')
        append(csvEscape(tx.cashierName)).append(',')
        appendLine(csvEscape(tx.status))
    }
}

/**
 * Pure Kotlin analytics & filtering engine used for offline/demo mode and local optimistic previews.
 */
fun computeLocalTransactionsFeed(
    allItems: List<AdminTransactionItem>,
    range: AdminTransactionRange,
    originFilter: String = "all",
    methodFilter: String = "all",
    categoryFilter: String = "all",
    query: String = "",
): AdminTransactionsFeed {
    val rangeScoped = when (range) {
        AdminTransactionRange.Today -> allItems.filter { it.paidAt.startsWith("Today", ignoreCase = true) || it.relativeTime.contains("min") || it.relativeTime.contains("hour") || it.relativeTime.equals("Just now", true) }
        AdminTransactionRange.Week -> allItems.take(allItems.size.coerceAtMost(10))
        AdminTransactionRange.Month, AdminTransactionRange.Term, AdminTransactionRange.All -> allItems
    }

    val availableOrigins = AdminTransactionOrigin.entries.mapNotNull { origin ->
        val count = rangeScoped.count { it.originKey.equals(origin.key, ignoreCase = true) }
        if (count > 0) AdminTransactionFacetOption(origin.key, origin.label, count) else null
    }
    val availableMethods = rangeScoped
        .groupBy { it.paymentMethod }
        .entries
        .sortedByDescending { it.value.size }
        .map { (method, list) -> AdminTransactionFacetOption(method, method, list.size) }

    val needle = query.trim().lowercase()
    val filtered = rangeScoped.filter { tx ->
        val okOrigin = originFilter == "all" || tx.originKey.equals(originFilter, ignoreCase = true)
        val okMethod = methodFilter == "all" || tx.paymentMethod.equals(methodFilter, ignoreCase = true)
        val okCat = categoryFilter == "all" ||
            tx.primaryCategory.equals(categoryFilter, ignoreCase = true) ||
            tx.chargeItems.any { it.key.equals(categoryFilter, ignoreCase = true) }
        val okQuery = needle.isEmpty() || listOf(
            tx.studentName,
            tx.studentId,
            tx.studentProgram,
            tx.receiptNumber,
            tx.transactionNumber,
            tx.cashierName,
            tx.originLabel,
            tx.originDetail,
            tx.paymentMethod,
            tx.primaryCategoryLabel,
            tx.description,
        ).any { it.lowercase().contains(needle) }
        okOrigin && okMethod && okCat && okQuery
    }

    val totalVolume = filtered.sumOf { it.amount }
    val count = filtered.size
    val avgTicket = if (count > 0) totalVolume / count else 0.0
    val denom = totalVolume.coerceAtLeast(0.01)

    val byOrigin = filtered.groupBy { it.originKey }.map { (key, list) ->
        val vol = list.sumOf { it.amount }
        val origin = AdminTransactionOrigin.fromKey(key)
        AdminTransactionOriginSlice(
            key = origin.key,
            label = origin.label,
            channel = origin.channel,
            volume = vol,
            count = list.size,
            percent = if (totalVolume > 0.0) ((vol / denom) * 100.0).roundToInt() else 0,
        )
    }.sortedByDescending { it.volume }

    val byMethod = filtered.groupBy { it.paymentMethod }.map { (method, list) ->
        val vol = list.sumOf { it.amount }
        AdminTransactionMethodSlice(
            method = method,
            volume = vol,
            count = list.size,
            percent = if (totalVolume > 0.0) ((vol / denom) * 100.0).roundToInt() else 0,
        )
    }.sortedByDescending { it.volume }

    val catTotals = linkedMapOf<String, Triple<String, Double, Int>>()
    filtered.forEach { tx ->
        val items = tx.chargeItems.ifEmpty {
            listOf(AdminTransactionChargeItem(tx.primaryCategory, tx.primaryCategoryLabel, "assessment", tx.amount))
        }
        val seen = mutableSetOf<String>()
        items.forEach { ci ->
            val cur = catTotals[ci.key] ?: Triple(ci.label, 0.0, 0)
            val nextCount = if (seen.add(ci.key)) cur.third + 1 else cur.third
            catTotals[ci.key] = Triple(cur.first, cur.second + ci.amount, nextCount)
        }
    }
    val catDenom = catTotals.values.sumOf { it.second }.coerceAtLeast(0.01)
    val byCategory = catTotals.map { (key, triple) ->
        AdminTransactionCategorySlice(
            key = key,
            label = triple.first,
            volume = triple.second,
            count = triple.third,
            percent = if (totalVolume > 0.0) ((triple.second / catDenom) * 100.0).roundToInt() else 0,
        )
    }.sortedByDescending { it.volume }

    val byProgram = filtered.groupBy { it.studentProgram }.map { (code, list) ->
        val vol = list.sumOf { it.amount }
        AdminTransactionProgramSlice(
            code = code,
            title = list.firstOrNull()?.studentProgramTitle ?: code,
            volume = vol,
            count = list.size,
            percent = if (totalVolume > 0.0) ((vol / denom) * 100.0).roundToInt() else 0,
        )
    }.sortedByDescending { it.volume }

    val topCashiers = filtered.groupBy { it.cashierName }.map { (name, list) ->
        val vol = list.sumOf { it.amount }
        AdminTransactionCashierSlice(
            name = name,
            role = list.firstOrNull()?.cashierRole ?: "Staff",
            volume = vol,
            count = list.size,
            avgTicket = if (list.isNotEmpty()) vol / list.size else 0.0,
            percent = if (totalVolume > 0.0) ((vol / denom) * 100.0).roundToInt() else 0,
        )
    }.sortedByDescending { it.volume }

    val todayItems = filtered.filter { it.paidAt.startsWith("Today", ignoreCase = true) || it.relativeTime.equals("Just now", true) }
    val todayVol = todayItems.sumOf { it.amount }

    val bucketLabels = when (range) {
        AdminTransactionRange.Today -> listOf("12AM", "4AM", "8AM", "12PM", "4PM", "8PM")
        AdminTransactionRange.Week -> listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
        AdminTransactionRange.Month -> listOf("Nov 7", "Nov 11", "Nov 15", "Nov 19", "Nov 23", "Nov 27", "Dec 1", "Dec 4")
        AdminTransactionRange.Term, AdminTransactionRange.All -> listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }
    val weights = when (range) {
        AdminTransactionRange.Today -> listOf(0.0, 0.0, 0.34, 0.42, 0.24, 0.0)
        AdminTransactionRange.Week -> listOf(0.10, 0.04, 0.19, 0.16, 0.22, 0.14, 0.15)
        AdminTransactionRange.Month -> listOf(0.09, 0.12, 0.15, 0.11, 0.14, 0.13, 0.12, 0.14)
        AdminTransactionRange.Term, AdminTransactionRange.All -> listOf(0.11, 0.24, 0.17, 0.16, 0.15, 0.17)
    }
    val trend = bucketLabels.mapIndexed { idx, lbl ->
        val w = weights.getOrElse(idx) { 1.0 / bucketLabels.size }
        val vol = (totalVolume * w).let { (it * 100.0).roundToInt() / 100.0 }
        val cnt = if (vol > 0.0) (count * w).roundToInt().coerceAtLeast(1) else 0
        AdminTransactionTrendPoint(key = lbl, label = lbl, volume = vol, count = cnt)
    }
    val peak = trend.maxByOrNull { it.volume }

    val growth = when (range) {
        AdminTransactionRange.Today -> 12.4
        AdminTransactionRange.Week -> 18.6
        AdminTransactionRange.Month -> 14.2
        else -> null
    }

    return AdminTransactionsFeed(
        items = filtered,
        analytics = AdminTransactionAnalytics(
            range = range,
            rangeLabel = range.fullLabel,
            totalVolume = totalVolume,
            transactionCount = count,
            averageTicket = avgTicket,
            todayVolume = todayVol,
            todayCount = todayItems.size,
            previousPeriodVolume = if (growth != null && totalVolume > 0.0) totalVolume / (1.0 + growth / 100.0) else null,
            growthPercent = if (filtered.isNotEmpty()) growth else null,
            peakBucketLabel = peak?.label.orEmpty(),
            peakBucketVolume = peak?.volume ?: 0.0,
            trend = trend,
            byOrigin = byOrigin,
            byMethod = byMethod,
            byCategory = byCategory,
            byProgram = byProgram,
            topCashiers = topCashiers,
            availableOrigins = availableOrigins,
            availableMethods = availableMethods,
        ),
        currentPage = 1,
        perPage = 25,
        total = filtered.size,
        lastPage = 1,
        hasMore = false,
        filteredVolume = totalVolume,
    )
}

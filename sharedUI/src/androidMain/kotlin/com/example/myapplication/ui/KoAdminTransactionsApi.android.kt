package com.example.myapplication.ui

import com.example.myapplication.portal.AdminTransactionAnalytics
import com.example.myapplication.portal.AdminTransactionCashierSlice
import com.example.myapplication.portal.AdminTransactionCategorySlice
import com.example.myapplication.portal.AdminTransactionChargeItem
import com.example.myapplication.portal.AdminTransactionDetail
import com.example.myapplication.portal.AdminTransactionFacetOption
import com.example.myapplication.portal.AdminTransactionItem
import com.example.myapplication.portal.AdminTransactionLinkedEnrollment
import com.example.myapplication.portal.AdminTransactionLinkedRequest
import com.example.myapplication.portal.AdminTransactionMethodSlice
import com.example.myapplication.portal.AdminTransactionOrigin
import com.example.myapplication.portal.AdminTransactionOriginSlice
import com.example.myapplication.portal.AdminTransactionProgramSlice
import com.example.myapplication.portal.AdminTransactionRange
import com.example.myapplication.portal.AdminTransactionReceiptDelivery
import com.example.myapplication.portal.AdminTransactionStudentBalance
import com.example.myapplication.portal.AdminTransactionTrendPoint
import com.example.myapplication.portal.AdminTransactionsFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder

private fun encTx(value: String): String = URLEncoder.encode(value, "UTF-8")

private fun KoJson.Obj.nullableDouble(key: String): Double? {
    val raw = fields[key] ?: return null
    return when (raw) {
        is KoJson.Num -> raw.raw.toDoubleOrNull()
        is KoJson.Str -> raw.value.toDoubleOrNull()
        else -> null
    }
}

private fun parseTransactionRow(obj: KoJson.Obj): AdminTransactionItem {
    val originKey = obj.str("origin_key").orEmpty().ifBlank { AdminTransactionOrigin.CashierWeb.key }
    val originEnum = AdminTransactionOrigin.fromKey(originKey)
    val charges = obj.arr("charge_items").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { c ->
            AdminTransactionChargeItem(
                key = c.str("key").orEmpty().ifBlank { "tuition_fee" },
                label = c.str("label").orEmpty().ifBlank { "Tuition Fee" },
                targetType = c.str("target_type").orEmpty().ifBlank { "assessment" },
                amount = c.double("amount", 0.0),
                notes = c.str("notes").orEmpty(),
            )
        }
    return AdminTransactionItem(
        id = obj.str("id").orEmpty(),
        studentTransactionId = obj.str("student_transaction_id").orEmpty(),
        transactionNumber = obj.str("transaction_number").orEmpty().ifBlank { "TX-${obj.str("id").orEmpty()}" },
        receiptNumber = obj.str("receipt_number").orEmpty().ifBlank { obj.str("transaction_number").orEmpty() },
        referenceNumber = obj.str("reference_number").orEmpty(),
        studentDbId = obj.str("student_db_id").orEmpty(),
        studentId = obj.str("student_id").orEmpty().ifBlank { "—" },
        studentName = obj.str("student_name").orEmpty().ifBlank { "Walk-in / Unlinked" },
        studentProgram = obj.str("student_program").orEmpty().ifBlank { "General" },
        studentProgramTitle = obj.str("student_program_title").orEmpty().ifBlank { obj.str("student_program").orEmpty().ifBlank { "General" } },
        studentYearLevel = obj.str("student_year_level").orEmpty(),
        amount = obj.double("amount", 0.0),
        paymentMethod = obj.str("payment_method").orEmpty().ifBlank { "Cash" },
        status = obj.str("status").orEmpty().ifBlank { "Paid" },
        statusKey = obj.str("status_key").orEmpty().ifBlank { obj.str("status").orEmpty().lowercase().ifBlank { "paid" } },
        originKey = originKey,
        originLabel = obj.str("origin_label").orEmpty().ifBlank { originEnum.label },
        originChannel = obj.str("origin_channel").orEmpty().ifBlank { originEnum.channel },
        originDetail = obj.str("origin_detail").orEmpty(),
        originReferenceId = obj.str("origin_reference_id")?.takeIf { it.isNotBlank() },
        cashierName = obj.str("cashier_name").orEmpty().ifBlank { "System" },
        cashierRole = obj.str("cashier_role").orEmpty().ifBlank { "Staff" },
        primaryCategory = obj.str("primary_category").orEmpty().ifBlank { "tuition_fee" },
        primaryCategoryLabel = obj.str("primary_category_label").orEmpty().ifBlank { "Tuition Fee" },
        description = obj.str("description").orEmpty(),
        chargeItems = charges,
        academicPeriod = obj.str("academic_period").orEmpty(),
        receiptEmailStatus = obj.str("receipt_email_status").orEmpty(),
        officialDocumentNumber = obj.str("official_document_number").orEmpty(),
        paidAt = obj.str("paid_at").orEmpty().ifBlank { "Recent" },
        paidAtIso = obj.str("paid_at_iso").orEmpty(),
        relativeTime = obj.str("relative_time").orEmpty().ifBlank { "Recently" },
    )
}

internal fun parseAdminTransactionsFeedJson(rawBody: String): AdminTransactionsFeed? {
    val root = parseKoJson(rawBody) as? KoJson.Obj ?: return null
    val items = root.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map(::parseTransactionRow)

    val aObj = root.obj("analytics")
    val range = AdminTransactionRange.fromApi(aObj?.str("range").orEmpty())
    val trend = aObj?.arr("trend").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { p ->
            AdminTransactionTrendPoint(
                key = p.str("key").orEmpty(),
                label = p.str("label").orEmpty(),
                volume = p.double("volume", 0.0),
                count = p.int("count", 0),
            )
        }
    val byOrigin = aObj?.arr("by_origin").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { o ->
            val key = o.str("key").orEmpty().ifBlank { "system" }
            val fallback = AdminTransactionOrigin.fromKey(key)
            AdminTransactionOriginSlice(
                key = key,
                label = o.str("label").orEmpty().ifBlank { fallback.label },
                channel = o.str("channel").orEmpty().ifBlank { fallback.channel },
                volume = o.double("volume", 0.0),
                count = o.int("count", 0),
                percent = o.int("percent", 0),
            )
        }
    val byMethod = aObj?.arr("by_method").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { m ->
            AdminTransactionMethodSlice(
                method = m.str("method").orEmpty().ifBlank { "Cash" },
                volume = m.double("volume", 0.0),
                count = m.int("count", 0),
                percent = m.int("percent", 0),
            )
        }
    val byCategory = aObj?.arr("by_category").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { c ->
            AdminTransactionCategorySlice(
                key = c.str("key").orEmpty().ifBlank { "tuition_fee" },
                label = c.str("label").orEmpty().ifBlank { "Tuition Fee" },
                volume = c.double("volume", 0.0),
                count = c.int("count", 0),
                percent = c.int("percent", 0),
            )
        }
    val byProgram = aObj?.arr("by_program").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { p ->
            AdminTransactionProgramSlice(
                code = p.str("code").orEmpty().ifBlank { "General" },
                title = p.str("title").orEmpty().ifBlank { p.str("code").orEmpty().ifBlank { "General" } },
                volume = p.double("volume", 0.0),
                count = p.int("count", 0),
                percent = p.int("percent", 0),
            )
        }
    val topCashiers = aObj?.arr("top_cashiers").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { c ->
            AdminTransactionCashierSlice(
                name = c.str("name").orEmpty().ifBlank { "System" },
                role = c.str("role").orEmpty().ifBlank { "Staff" },
                volume = c.double("volume", 0.0),
                count = c.int("count", 0),
                avgTicket = c.double("avg_ticket", 0.0),
                percent = c.int("percent", 0),
            )
        }
    val availableOrigins = aObj?.arr("available_origins").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { o ->
            val key = o.str("key").orEmpty()
            AdminTransactionFacetOption(
                key = key,
                label = o.str("label").orEmpty().ifBlank { AdminTransactionOrigin.fromKey(key).label },
                count = o.int("count", 0),
            )
        }
    val availableMethods = aObj?.arr("available_methods").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { m ->
            val method = m.str("method").orEmpty().ifBlank { "Cash" }
            AdminTransactionFacetOption(
                key = method,
                label = method,
                count = m.int("count", 0),
            )
        }

    val analytics = AdminTransactionAnalytics(
        range = range,
        rangeLabel = aObj?.str("range_label").orEmpty().ifBlank { range.fullLabel },
        totalVolume = aObj?.double("total_volume", 0.0) ?: items.sumOf { it.amount },
        transactionCount = aObj?.int("transaction_count", items.size) ?: items.size,
        averageTicket = aObj?.double("average_ticket", 0.0) ?: 0.0,
        todayVolume = aObj?.double("today_volume", 0.0) ?: 0.0,
        todayCount = aObj?.int("today_count", 0) ?: 0,
        previousPeriodVolume = aObj?.nullableDouble("previous_period_volume"),
        growthPercent = aObj?.nullableDouble("growth_percent"),
        peakBucketLabel = aObj?.str("peak_bucket_label").orEmpty(),
        peakBucketVolume = aObj?.double("peak_bucket_volume", 0.0) ?: 0.0,
        trend = trend,
        byOrigin = byOrigin,
        byMethod = byMethod,
        byCategory = byCategory,
        byProgram = byProgram,
        topCashiers = topCashiers,
        availableOrigins = availableOrigins,
        availableMethods = availableMethods,
    )

    val meta = root.obj("meta")
    return AdminTransactionsFeed(
        items = items,
        analytics = analytics,
        currentPage = meta?.int("current_page", 1) ?: 1,
        perPage = meta?.int("per_page", 25) ?: 25,
        total = meta?.int("total", items.size) ?: items.size,
        lastPage = meta?.int("last_page", 1) ?: 1,
        hasMore = meta?.bool("has_more", false) ?: false,
        filteredVolume = meta?.double("filtered_volume", analytics.totalVolume) ?: analytics.totalVolume,
    )
}

internal fun parseAdminTransactionDetailJson(rawBody: String): AdminTransactionDetail? {
    val dataObj = (parseKoJson(rawBody) as? KoJson.Obj)?.obj("data") ?: return null
    val item = parseTransactionRow(dataObj)

    val balObj = dataObj.obj("student_balance")
    val balance = balObj?.let {
        AdminTransactionStudentBalance(
            overallTuition = it.double("overall_tuition", 0.0),
            totalPaid = it.double("total_paid", 0.0),
            remainingBalance = it.double("remaining_balance", 0.0),
            schoolYear = it.str("school_year").orEmpty(),
            semester = it.int("semester", 1),
        )
    }

    val enrObj = dataObj.obj("linked_enrollment")
    val enrollment = enrObj?.let {
        AdminTransactionLinkedEnrollment(
            id = it.str("id").orEmpty(),
            schoolYear = it.str("school_year").orEmpty(),
            semester = it.int("semester", 1),
            status = it.str("status").orEmpty(),
        )
    }

    val reqObj = dataObj.obj("linked_tuition_request")
    val tuitionReq = reqObj?.let {
        AdminTransactionLinkedRequest(
            id = it.str("id").orEmpty(),
            concernType = it.str("concern_type").orEmpty(),
            receiptNumber = it.str("receipt_number").orEmpty(),
            reviewerName = it.str("reviewer_name").orEmpty(),
            resolutionNote = it.str("resolution_note").orEmpty(),
            submittedAt = it.str("submitted_at").orEmpty(),
        )
    }

    val delObj = dataObj.obj("receipt_delivery")
    val delivery = AdminTransactionReceiptDelivery(
        status = delObj?.str("status").orEmpty().ifBlank { item.receiptEmailStatus.ifBlank { "not_sent" } },
        documentNumber = delObj?.str("document_number").orEmpty().ifBlank { item.officialDocumentNumber },
        recipient = delObj?.str("recipient").orEmpty(),
        sentAt = delObj?.str("sent_at").orEmpty(),
        error = delObj?.str("error").orEmpty(),
    )

    val ledgerDesc = dataObj.obj("admin_ledger")?.str("description").orEmpty()

    return AdminTransactionDetail(
        item = item,
        studentEmail = dataObj.str("student_email").orEmpty(),
        studentBalance = balance,
        linkedEnrollment = enrollment,
        linkedTuitionRequest = tuitionReq,
        receiptDelivery = delivery,
        adminLedgerDescription = ledgerDesc,
    )
}

actual suspend fun fetchAdminTransactions(
    serverUrl: String,
    token: String,
    range: AdminTransactionRange,
    origin: String,
    method: String,
    category: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminTransactionsFeed> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val url = buildString {
        append("$cleanBase/api/v1/admin/transactions")
        append("?range=${encTx(range.apiValue)}")
        append("&origin=${encTx(origin)}")
        append("&method=${encTx(method)}")
        append("&category=${encTx(category)}")
        append("&q=${encTx(query.trim())}")
        append("&page=$page&per_page=$perPage")
    }
    val res = executeApiRequest(
        endpoint = url,
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load transactions & analytics")
    }
    val parsed = parseAdminTransactionsFeedJson(res.body)
        ?: return@withContext Result.failure(IllegalStateException("Malformed transactions analytics response"))
    Result.success(parsed)
}

actual suspend fun fetchAdminTransactionDetail(
    serverUrl: String,
    token: String,
    transactionId: String,
): Result<AdminTransactionDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/transactions/${encTx(transactionId)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load transaction receipt details")
    }
    val parsed = parseAdminTransactionDetailJson(res.body)
        ?: return@withContext Result.failure(IllegalStateException("Malformed transaction detail response"))
    Result.success(parsed)
}

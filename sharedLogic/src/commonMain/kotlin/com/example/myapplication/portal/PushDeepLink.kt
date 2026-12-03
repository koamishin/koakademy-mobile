package com.example.myapplication.portal

/**
 * Structured in-app navigation target parsed from an incoming FCM push notification payload
 * or local realtime notification tap.
 */
sealed interface PushDeepLinkTarget {
    /** Opens the Notification Center overlay (optionally highlighting a specific notification id). */
    data class NotificationCenter(val notificationId: String? = null) : PushDeepLinkTarget

    /** Opens Student Finance (optionally directly on the Tuition Update Requests tracker). */
    data class StudentFinance(val openRequestsTab: Boolean = false) : PushDeepLinkTarget

    /** Opens Student Grades. */
    data object StudentGrades : PushDeepLinkTarget

    /** Opens Student Schedule. */
    data object StudentSchedule : PushDeepLinkTarget

    /** Opens Admin Unified Inbox, optionally focusing a specific approval (`APR-*`/`TUR-*`) or ticket id. */
    data class AdminInbox(
        val approvalId: String? = null,
        val ticketId: String? = null,
    ) : PushDeepLinkTarget

    /** Opens the dedicated Admin Tuition Update Requests Finance Queue, optionally focusing a request id. */
    data class AdminTuitionQueue(val requestId: Long? = null) : PushDeepLinkTarget
}

/**
 * Resolves an FCM/local notification extras map into an in-app [PushDeepLinkTarget].
 *
 * Understands KoAkademy's backend FCM keys (`channel_id`, `type`, `category`, `ticket_id`,
 * `approval_id`, `tuition_request_id`, `announcement_id`, `notification_id`, `target`, `route`).
 */
fun parsePushDeepLink(extras: Map<String, String>): PushDeepLinkTarget? {
    if (extras.isEmpty()) return null

    fun get(vararg keys: String): String? {
        for (k in keys) {
            val v = extras[k]?.trim()
            if (!v.isNullOrEmpty()) return v
        }
        return null
    }

    val channel = get("channel_id", "ko_channel_id", "channel")?.lowercase().orEmpty()
    val type = get("type", "notification_type", "ko_type")?.lowercase().orEmpty()
    val category = get("category", "ko_category")?.lowercase().orEmpty()
    val explicitTarget = get("target", "screen", "route", "deep_link")?.lowercase().orEmpty()
    val ticketId = get("ticket_id", "help_ticket_id")
    val approvalId = get("approval_id")
    val tuitionRequestId = get("tuition_request_id", "request_id")?.toLongOrNull()
    val notificationId = get("notification_id", "announcement_id", "campaign_id")

    // Ignore plain launcher intents with no KoAkademy push metadata at all.
    val hasPushSignal = channel.isNotEmpty() ||
        type.isNotEmpty() ||
        category.isNotEmpty() ||
        explicitTarget.isNotEmpty() ||
        ticketId != null ||
        approvalId != null ||
        tuitionRequestId != null ||
        notificationId != null ||
        extras.containsKey("google.message_id")
    if (!hasPushSignal) return null

    // 1. Explicit ticket reply / help desk target
    if (ticketId != null || type.contains("ticket") || explicitTarget.contains("ticket")) {
        return PushDeepLinkTarget.AdminInbox(ticketId = ticketId)
    }

    // 2. Explicit approval target
    if (approvalId != null || type.contains("approval") || explicitTarget.contains("inbox")) {
        return if (approvalId?.startsWith("TUR-", ignoreCase = true) == true) {
            PushDeepLinkTarget.AdminTuitionQueue(
                requestId = approvalId.substringAfter("TUR-", "").toLongOrNull(),
            )
        } else {
            PushDeepLinkTarget.AdminInbox(approvalId = approvalId)
        }
    }

    // 3. Tuition update request / finance alerts
    if (
        tuitionRequestId != null ||
        channel == "ko_finance" ||
        type.contains("tuition") ||
        type.contains("payment") ||
        explicitTarget.contains("finance") ||
        explicitTarget.contains("tuition")
    ) {
        if (explicitTarget.contains("admin") || type.contains("admin_tuition") || type == "tuition_request_submitted") {
            return PushDeepLinkTarget.AdminTuitionQueue(requestId = tuitionRequestId)
        }
        return PushDeepLinkTarget.StudentFinance(
            openRequestsTab = tuitionRequestId != null || type.contains("tuition_update") || type.contains("tuition_request") || type.contains("tuition_approv") || type.contains("tuition_reject"),
        )
    }

    // 4. Grade release alerts
    if (
        type.contains("grade") ||
        category == "grades" ||
        explicitTarget.contains("grade") ||
        channel == "ko_academic"
    ) {
        return PushDeepLinkTarget.StudentGrades
    }

    // 5. Class schedule reminders
    if (
        channel == "ko_classes" ||
        type.contains("class_reminder") ||
        type.contains("schedule") ||
        explicitTarget.contains("schedule")
    ) {
        return PushDeepLinkTarget.StudentSchedule
    }

    // 6. Announcements / admin broadcasts (`ko_announcements`) -> Notification Center
    return PushDeepLinkTarget.NotificationCenter(notificationId = notificationId)
}

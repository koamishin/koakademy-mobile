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

    /** Opens Student Schedule focused on a specific [day] and optionally a [courseCode] detail sheet. */
    data class StudentScheduleDay(
        val day: ClassDay? = null,
        val courseCode: String? = null,
    ) : PushDeepLinkTarget

    /** Opens Admin Unified Inbox, optionally focusing a specific approval (`APR-*`/`TUR-*`) or ticket id. */
    data class AdminInbox(
        val approvalId: String? = null,
        val ticketId: String? = null,
    ) : PushDeepLinkTarget

    /** Opens the dedicated Admin Tuition Update Requests Finance Queue, optionally focusing a request id. */
    data class AdminTuitionQueue(val requestId: Long? = null) : PushDeepLinkTarget

    /** Opens the Digital Campus ID sheet for the signed-in student, faculty, or staff member. */
    data object OpenCampusId : PushDeepLinkTarget

    /** Opens Student Classwork (optionally directly to a specific class or assignment/post). */
    data class StudentClasswork(
        val classId: Long? = null,
        val postId: Long? = null,
    ) : PushDeepLinkTarget

    /** Opens Student Enrollment journey / status view. */
    data object StudentEnrollment : PushDeepLinkTarget

    /** Opens Student Documents tab inside Profile. */
    data object StudentDocuments : PushDeepLinkTarget

    /** Opens Faculty Classes (optionally targeting a specific section code such as `CS 201`). */
    data class FacultyClasses(val sectionCode: String? = null) : PushDeepLinkTarget

    /** Opens Faculty Grading queue / gradebook workflow. */
    data object FacultyGrading : PushDeepLinkTarget

    /** Opens Faculty Today / schedule workspace. */
    data object FacultyToday : PushDeepLinkTarget

    /** Opens a specific Admin tool detail page (e.g. `gate_scanner`, `tuition_requests`, `system_operations`). */
    data class AdminTool(
        val pageId: String,
        val requestId: Long? = null,
    ) : PushDeepLinkTarget
}

/**
 * Encodes any [PushDeepLinkTarget] into a unique `koakademy://widget/open?...` URI.
 * Unique URIs prevent Android from collapsing multiple PendingIntents on the same widget.
 */
fun buildWidgetDeepLinkUri(target: PushDeepLinkTarget): String {
    fun enc(value: String): String = buildString(value.length) {
        for (ch in value) {
            if (ch.isLetterOrDigit() || ch == '-' || ch == '_' || ch == '.' || ch == '~') {
                append(ch)
            } else {
                val bytes = ch.toString().encodeToByteArray()
                for (b in bytes) {
                    append('%')
                    append((b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
                }
            }
        }
    }

    val params = mutableListOf<Pair<String, String>>()
    when (target) {
        is PushDeepLinkTarget.NotificationCenter -> {
            params += "target" to "notifications"
            target.notificationId?.takeIf { it.isNotBlank() }?.let { params += "notification_id" to it }
        }
        is PushDeepLinkTarget.StudentFinance -> {
            params += "target" to "student_finance"
            if (target.openRequestsTab) params += "requests" to "1"
        }
        PushDeepLinkTarget.StudentGrades -> {
            params += "target" to "student_grades"
        }
        PushDeepLinkTarget.StudentSchedule -> {
            params += "target" to "student_schedule"
        }
        is PushDeepLinkTarget.StudentScheduleDay -> {
            params += "target" to "student_schedule_day"
            target.day?.let { params += "day" to it.name }
            target.courseCode?.takeIf { it.isNotBlank() }?.let { params += "course" to it }
        }
        is PushDeepLinkTarget.AdminInbox -> {
            params += "target" to "admin_inbox"
            target.approvalId?.takeIf { it.isNotBlank() }?.let { params += "approval_id" to it }
            target.ticketId?.takeIf { it.isNotBlank() }?.let { params += "ticket_id" to it }
        }
        is PushDeepLinkTarget.AdminTuitionQueue -> {
            params += "target" to "admin_tuition"
            target.requestId?.let { params += "request_id" to it.toString() }
        }
        PushDeepLinkTarget.OpenCampusId -> {
            params += "target" to "campus_id"
        }
        is PushDeepLinkTarget.StudentClasswork -> {
            params += "target" to "student_classwork"
            target.classId?.let { params += "class_id" to it.toString() }
            target.postId?.let { params += "post_id" to it.toString() }
        }
        PushDeepLinkTarget.StudentEnrollment -> {
            params += "target" to "student_enrollment"
        }
        PushDeepLinkTarget.StudentDocuments -> {
            params += "target" to "student_documents"
        }
        is PushDeepLinkTarget.FacultyClasses -> {
            params += "target" to "faculty_classes"
            target.sectionCode?.takeIf { it.isNotBlank() }?.let { params += "section" to it }
        }
        PushDeepLinkTarget.FacultyGrading -> {
            params += "target" to "faculty_grading"
        }
        PushDeepLinkTarget.FacultyToday -> {
            params += "target" to "faculty_today"
        }
        is PushDeepLinkTarget.AdminTool -> {
            params += "target" to "admin_tool"
            params += "page" to target.pageId
            target.requestId?.let { params += "request_id" to it.toString() }
        }
    }
    val query = params.joinToString("&") { (k, v) -> "${enc(k)}=${enc(v)}" }
    return "koakademy://widget/open?$query"
}

/**
 * Parses a `koakademy://widget/open?...` URI created by [buildWidgetDeepLinkUri].
 */
fun parseWidgetDeepLink(uri: String): PushDeepLinkTarget? {
    val trimmed = uri.trim()
    if (!trimmed.startsWith("koakademy://widget/open", ignoreCase = true)) return null
    val query = trimmed.substringAfter('?', "")
    if (query.isEmpty()) return null

    fun dec(raw: String): String {
        val bytes = ArrayList<Byte>(raw.length)
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            when {
                ch == '+' -> bytes.add(' '.code.toByte())
                ch == '%' && i + 2 < raw.length -> {
                    val b = raw.substring(i + 1, i + 3).toIntOrNull(16)
                    if (b != null) {
                        bytes.add(b.toByte())
                        i += 2
                    } else {
                        bytes.add(ch.code.toByte())
                    }
                }
                else -> {
                    for (eb in ch.toString().encodeToByteArray()) {
                        bytes.add(eb)
                    }
                }
            }
            i++
        }
        return bytes.toByteArray().decodeToString()
    }

    val params = query.split('&').mapNotNull { pair ->
        val idx = pair.indexOf('=')
        if (idx <= 0) null else dec(pair.substring(0, idx)).lowercase() to dec(pair.substring(idx + 1))
    }.toMap()

    return when (params["target"]?.lowercase()) {
        "notifications" -> PushDeepLinkTarget.NotificationCenter(
            notificationId = params["notification_id"]?.takeIf { it.isNotBlank() },
        )
        "student_finance" -> PushDeepLinkTarget.StudentFinance(
            openRequestsTab = params["requests"] == "1" || params["requests"].equals("true", ignoreCase = true),
        )
        "student_grades" -> PushDeepLinkTarget.StudentGrades
        "student_schedule" -> PushDeepLinkTarget.StudentSchedule
        "student_schedule_day" -> PushDeepLinkTarget.StudentScheduleDay(
            day = params["day"]?.trim()?.takeIf { it.isNotEmpty() }?.let { rawDay ->
                ClassDay.entries.firstOrNull { it.name.equals(rawDay, ignoreCase = true) }
            },
            courseCode = params["course"]?.takeIf { it.isNotBlank() },
        )
        "admin_inbox" -> PushDeepLinkTarget.AdminInbox(
            approvalId = params["approval_id"]?.takeIf { it.isNotBlank() },
            ticketId = params["ticket_id"]?.takeIf { it.isNotBlank() },
        )
        "admin_tuition" -> PushDeepLinkTarget.AdminTuitionQueue(
            requestId = params["request_id"]?.toLongOrNull(),
        )
        "campus_id" -> PushDeepLinkTarget.OpenCampusId
        "student_classwork" -> PushDeepLinkTarget.StudentClasswork(
            classId = params["class_id"]?.toLongOrNull(),
            postId = params["post_id"]?.toLongOrNull(),
        )
        "student_enrollment" -> PushDeepLinkTarget.StudentEnrollment
        "student_documents" -> PushDeepLinkTarget.StudentDocuments
        "faculty_classes" -> PushDeepLinkTarget.FacultyClasses(
            sectionCode = params["section"]?.takeIf { it.isNotBlank() },
        )
        "faculty_grading" -> PushDeepLinkTarget.FacultyGrading
        "faculty_today" -> PushDeepLinkTarget.FacultyToday
        "admin_tool" -> {
            val page = params["page"]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            PushDeepLinkTarget.AdminTool(
                pageId = page,
                requestId = params["request_id"]?.toLongOrNull(),
            )
        }
        else -> null
    }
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

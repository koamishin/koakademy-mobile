package com.example.myapplication.ui

import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.widget.WidgetNoticeItem
import com.example.myapplication.widget.WidgetNoticeSummary
import kotlin.concurrent.Volatile

/**
 * Dependency-inversion bridge so `sharedUI` (`App.kt`, `PortalScreen.kt`, reminder/sync services)
 * can trigger dynamic role-exclusive widget enablement and Glance refreshes implemented in `androidApp`
 * without creating a circular Gradle dependency.
 */
object KoWidgetBridge {
    @Volatile
    var onSyncRole: ((PortalRole?) -> Unit)? = null

    @Volatile
    var onRefreshAll: (() -> Unit)? = null

    @Volatile
    var onReconcileFromDisk: (() -> Unit)? = null

    @Volatile
    var todayIsoDateProvider: (() -> String)? = null

    @Volatile
    var onBackgroundNetworkSync: (suspend () -> Unit)? = null

    @Volatile
    var onMarkNotificationReadFromShade: (suspend (String) -> Unit)? = null

    @Volatile
    var onReplyToLmsPostFromShade: (suspend (classId: Long, postId: Long, body: String, visibility: String, studentId: Long?) -> Unit)? = null

    @Volatile
    var lastSeenNtfyIdProvider: (() -> String?)? = null

    @Volatile
    var onSaveLastSeenNtfyId: ((String) -> Unit)? = null

    fun syncRole(role: PortalRole?) {
        runCatching { onSyncRole?.invoke(role) }
    }

    fun refreshAll() {
        runCatching { onRefreshAll?.invoke() }
    }

    fun reconcileFromDisk() {
        runCatching { onReconcileFromDisk?.invoke() }
    }

    fun todayIsoDate(): String =
        runCatching { todayIsoDateProvider?.invoke()?.takeIf { it.isNotBlank() } }.getOrNull()
            ?: "1970-01-01"

    suspend fun runBackgroundNetworkSync() {
        runCatching { onBackgroundNetworkSync?.invoke() }
    }

    suspend fun markNotificationReadFromShade(notificationId: String) {
        if (notificationId.isNotBlank()) {
            runCatching { onMarkNotificationReadFromShade?.invoke(notificationId) }
        }
    }

    suspend fun replyToLmsPostFromShade(
        classId: Long,
        postId: Long,
        body: String,
        visibility: String = "class",
        studentId: Long? = null,
    ) {
        val clean = body.trim()
        val normalizedVisibility = if (visibility.equals("private", ignoreCase = true)) "private" else "class"
        if (classId > 0L && postId > 0L && clean.isNotEmpty()) {
            runCatching { onReplyToLmsPostFromShade?.invoke(classId, postId, clean, normalizedVisibility, studentId) }
        }
    }

    fun lastSeenNtfyId(): String? = runCatching { lastSeenNtfyIdProvider?.invoke() }.getOrNull()

    fun saveLastSeenNtfyId(id: String) {
        if (id.isNotBlank()) {
            runCatching { onSaveLastSeenNtfyId?.invoke(id) }
        }
    }
}

/** Serializes student LMS due-soon items into compact JSON for home-screen productivity widgets. */
fun serializeStudentDueSoonCache(items: List<StudentDueSoonItem>): String {
    val arr = KoJson.Arr(
        items.take(15).map { item ->
            KoJson.Obj(
                linkedMapOf<String, KoJson>(
                    "post_id" to KoJson.Num(item.postId.toString()),
                    "class_id" to KoJson.Num(item.classId.toString()),
                    "subject_code" to KoJson.Str(item.subjectCode),
                    "section" to KoJson.Str(item.section),
                    "title" to KoJson.Str(item.title),
                    "type" to KoJson.Str(item.type.wireValue),
                    "is_overdue" to KoJson.Bool(item.isOverdue),
                ).apply {
                    item.dueDate?.let { put("due_date", KoJson.Str(it)) }
                    item.dueAt?.let { put("due_at", KoJson.Str(it)) }
                    item.latePolicy?.let { put("late_policy", KoJson.Str(it)) }
                    item.totalPoints?.let { put("total_points", KoJson.Num(it.toString())) }
                },
            )
        },
    )
    return arr.toJsonText()
}

/**
 * Parses cached student LMS due-soon items previously saved by [serializeStudentDueSoonCache].
 * Returns `null` when [json] is absent or malformed, and an empty list when [json] is an explicit
 * empty JSON array (`"[]"`) indicating the student currently has zero pending due-soon items.
 */
fun parseCachedStudentDueSoonOrNull(json: String?): List<StudentDueSoonItem>? {
    if (json.isNullOrBlank()) return null
    val arr = parseKoJson(json) as? KoJson.Arr ?: return null
    return arr.items.filterIsInstance<KoJson.Obj>().mapNotNull { obj ->
        val postId = obj.long("post_id", -1L)
        val classId = obj.long("class_id", -1L)
        val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        if (postId <= 0L || classId <= 0L) return@mapNotNull null
        StudentDueSoonItem(
            postId = postId,
            classId = classId,
            subjectCode = obj.str("subject_code")?.trim().orEmpty().ifEmpty { "CLASS" },
            section = obj.str("section")?.trim().orEmpty(),
            title = title,
            type = ClassPostType.fromWire(obj.str("type")),
            dueDate = obj.str("due_date")?.trim()?.takeIf { it.isNotEmpty() },
            dueAt = obj.str("due_at")?.trim()?.takeIf { it.isNotEmpty() },
            latePolicy = obj.str("late_policy")?.trim()?.takeIf { it.isNotEmpty() },
            totalPoints = obj.int("total_points", -1).takeIf { it >= 0 },
            isOverdue = obj.bool("is_overdue", false),
        )
    }
}

/** Parses cached student LMS due-soon items previously saved by [serializeStudentDueSoonCache]. */
fun parseCachedStudentDueSoon(json: String?): List<StudentDueSoonItem> =
    parseCachedStudentDueSoonOrNull(json).orEmpty()

/** Serializes unread notification summary for widgets. */
fun serializeNotificationSummaryCache(summary: WidgetNoticeSummary): String {
    val obj = KoJson.Obj(
        linkedMapOf(
            "unread_count" to KoJson.Num(summary.unreadCount.coerceAtLeast(0).toString()),
            "items" to KoJson.Arr(
                summary.items.take(8).map { item ->
                    KoJson.Obj(
                        linkedMapOf(
                            "id" to KoJson.Str(item.id),
                            "title" to KoJson.Str(item.title),
                            "subtitle" to KoJson.Str(item.subtitle),
                            "badge" to KoJson.Str(item.badge),
                            "unread" to KoJson.Bool(item.unread),
                        ),
                    )
                },
            ),
        ),
    )
    return obj.toJsonText()
}

/** Parses cached [WidgetNoticeSummary] previously saved by [serializeNotificationSummaryCache]. */
fun parseCachedNotificationSummary(json: String?): WidgetNoticeSummary {
    if (json.isNullOrBlank()) return WidgetNoticeSummary()
    val root = parseKoJson(json) as? KoJson.Obj ?: return WidgetNoticeSummary()
    val unread = root.int("unread_count", 0).coerceAtLeast(0)
    val items = root.arr("items").filterIsInstance<KoJson.Obj>().mapNotNull { obj ->
        val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        WidgetNoticeItem(
            id = id,
            title = title,
            subtitle = obj.str("subtitle")?.trim().orEmpty(),
            badge = obj.str("badge")?.trim().orEmpty(),
            unread = obj.bool("unread", true),
        )
    }
    return WidgetNoticeSummary(unreadCount = unread, items = items)
}

/** Increments the local per-device Gate Scanner counter (`YYYY-MM-DD|count`) for [todayIsoDate]. */
fun incrementLocalGateScanCounter(current: String?, todayIsoDate: String, delta: Int = 1): String {
    val existingCount = readLocalGateScanCountForDate(current, todayIsoDate)
    return "$todayIsoDate|${(existingCount + delta).coerceAtLeast(0)}"
}

/** Reads today's local Gate Scanner scan count from `YYYY-MM-DD|count`. */
fun readLocalGateScanCountForDate(current: String?, todayIsoDate: String): Int {
    if (current.isNullOrBlank() || todayIsoDate.isBlank()) return 0
    val sep = current.indexOf('|')
    if (sep <= 0) return 0
    val storedDate = current.substring(0, sep).trim()
    if (storedDate != todayIsoDate) return 0
    return current.substring(sep + 1).trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
}

package com.example.myapplication.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class KoNotificationAction(
    val name: String = "",
    val label: String,
    val url: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val shouldOpenInNewTab: Boolean = false,
)

data class KoNotificationItem(
    val id: String,
    val type: String,
    val title: String,
    val message: String,
    val icon: String,
    val notificationType: String,
    val actionUrl: String?,
    val readAt: String?,
    val createdAt: String,
    val actions: List<KoNotificationAction> = emptyList(),
) {
    val isUnread: Boolean get() = readAt.isNullOrBlank()
    val isSyntheticRealtimeId: Boolean get() = id.startsWith("rt-")
}

data class KoPusherRealtimeConfig(
    val enabled: Boolean = false,
    val driver: String = "null",
    val key: String = "",
    val cluster: String = "mt1",
    val wsHost: String = "",
    val wsPort: Int = 443,
    val useTls: Boolean = true,
    val channel: String = "",
    val authEndpoint: String = "/api/v1/broadcasting/auth",
) {
    val isUsable: Boolean
        get() = enabled && key.isNotBlank() && wsHost.isNotBlank() && channel.isNotBlank()
}

data class KoNotificationFeed(
    val items: List<KoNotificationItem>,
    val unreadCount: Int,
    val total: Int,
    val realtime: KoPusherRealtimeConfig = KoPusherRealtimeConfig(),
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val perPage: Int = 30,
) {
    val hasMore: Boolean get() = currentPage < lastPage
}

data class KoNotificationMutationResult(
    val unreadCount: Int? = null,
    val total: Int? = null,
    val deletedCount: Int? = null,
    val readAt: String? = null,
    val message: String? = null,
)

enum class PusherConnectionState {
    Disabled,
    Connecting,
    Connected,
    Reconnecting,
}

/**
 * Lightweight in-process signal so background FCM pushes (`KoFirebaseMessagingService`)
 * immediately prompt the active portal to refresh the in-app Notification Center and badge.
 */
object KoNotificationEvents {
    private val _refreshPulse = MutableStateFlow(0)
    val refreshPulse: StateFlow<Int> = _refreshPulse.asStateFlow()

    fun notifyInboxChanged() {
        while (true) {
            val current = _refreshPulse.value
            if (_refreshPulse.compareAndSet(current, current + 1)) break
        }
    }
}

expect fun currentNotificationEpochMillis(): Long

expect suspend fun fetchNotificationInbox(
    serverUrl: String,
    bearerToken: String,
    status: String = "all",
    perPage: Int = 30,
    page: Int = 1,
): KoApiResult<KoNotificationFeed>

expect suspend fun markNotificationRead(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult>

expect suspend fun markNotificationUnread(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult>

expect suspend fun markAllNotificationsRead(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoNotificationMutationResult>

expect suspend fun deleteNotificationItem(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult>

expect suspend fun clearNotifications(
    serverUrl: String,
    bearerToken: String,
    scope: String = "all",
    fallbackItemIds: List<String> = emptyList(),
): KoApiResult<KoNotificationMutationResult>

/**
 * Connects to the KoAkademy server's Pusher / Reverb WebSocket using Sanctum bearer
 * authorization (`POST /api/v1/broadcasting/auth`) and streams live notifications on the
 * user's private channel (`private-App.Models.User.{id}`) until the calling coroutine is cancelled.
 */
expect suspend fun runPusherNotificationStream(
    serverUrl: String,
    bearerToken: String,
    config: KoPusherRealtimeConfig,
    onStateChange: (PusherConnectionState) -> Unit,
    onNotificationEvent: (KoNotificationItem?) -> Unit,
)

private fun KoJson.Obj.optInt(key: String): Int? = when (val v = this[key]) {
    is KoJson.Num -> v.toIntOrNull()
    is KoJson.Str -> v.value.trim().toIntOrNull()
    else -> null
}

private fun KoJson.Obj.optBool(key: String): Boolean? = when (val v = this[key]) {
    is KoJson.Bool -> v.value
    is KoJson.Num -> (v.toIntOrNull() ?: 0) != 0
    else -> null
}

private fun parseNotificationActions(obj: KoJson.Obj): List<KoNotificationAction> =
    obj.arr("actions").mapNotNull { entry ->
        val actionObj = entry as? KoJson.Obj ?: return@mapNotNull null
        val url = actionObj.str("url")?.trim()?.takeIf { it.isNotEmpty() }
        val label = actionObj.str("label")?.trim()?.takeIf { it.isNotEmpty() }
            ?: actionObj.str("name")?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (url != null) "View" else return@mapNotNull null
        KoNotificationAction(
            name = actionObj.str("name")?.trim().orEmpty(),
            label = label,
            url = url,
            color = actionObj.str("color")?.trim()?.takeIf { it.isNotEmpty() },
            icon = actionObj.str("icon")?.trim()?.takeIf { it.isNotEmpty() },
            shouldOpenInNewTab = actionObj.optBool("shouldOpenInNewTab")
                ?: actionObj.optBool("shouldOpenUrlInNewTab")
                ?: actionObj.optBool("openUrlInNewTab")
                ?: false,
        )
    }

internal fun parseNotificationObject(obj: KoJson.Obj): KoNotificationItem? {
    val id = obj.str("id")?.trim().orEmpty()
    if (id.isEmpty()) return null
    val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() } ?: "Notification"
    val message = obj.str("message")?.trim()
        ?: obj.str("body")?.trim()
        ?: ""
    val actions = parseNotificationActions(obj)
    val actionUrl = obj.str("actionUrl")?.trim()?.takeIf { it.isNotEmpty() }
        ?: obj.str("action_url")?.trim()?.takeIf { it.isNotEmpty() }
        ?: obj.str("download_url")?.trim()?.takeIf { it.isNotEmpty() }
        ?: actions.firstOrNull { !it.url.isNullOrBlank() }?.url
    return KoNotificationItem(
        id = id,
        type = obj.str("type")?.trim()?.takeIf { it.isNotEmpty() } ?: "Notification",
        title = title,
        message = message,
        icon = obj.str("icon")?.trim()?.takeIf { it.isNotEmpty() } ?: "heroicon-o-bell",
        notificationType = obj.str("notificationType")?.trim()?.lowercase()
            ?: obj.str("status")?.trim()?.lowercase()
            ?: "info",
        actionUrl = actionUrl,
        readAt = obj.str("readAt")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("read_at")?.trim()?.takeIf { it.isNotEmpty() },
        createdAt = obj.str("createdAt")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() }
            ?: "Just now",
        actions = actions,
    )
}

internal fun parseNotificationFeed(body: String): KoNotificationFeed {
    val root = parseKoJson(body) as? KoJson.Obj
        ?: return KoNotificationFeed(emptyList(), 0, 0)
    val items = root.arr("data")
        .mapNotNull { entry -> (entry as? KoJson.Obj)?.let(::parseNotificationObject) }
        .distinctBy { it.id }
    val meta = root.obj("meta")
    val unread = meta?.optInt("unread_count")
        ?: root.optInt("unread_count")
        ?: items.count { it.isUnread }
    val total = meta?.optInt("total")
        ?: root.optInt("total")
        ?: items.size
    val currentPage = (meta?.optInt("current_page") ?: 1).coerceAtLeast(1)
    val lastPage = (meta?.optInt("last_page") ?: 1).coerceAtLeast(currentPage)
    val perPage = (meta?.optInt("per_page") ?: 30).coerceAtLeast(1)

    val rt = root.obj("realtime")
    val realtime = if (rt != null) {
        KoPusherRealtimeConfig(
            enabled = rt.optBool("enabled") ?: false,
            driver = rt.str("driver")?.trim().orEmpty(),
            key = rt.str("key")?.trim().orEmpty(),
            cluster = rt.str("cluster")?.trim()?.takeIf { it.isNotEmpty() } ?: "mt1",
            wsHost = rt.str("ws_host")?.trim().orEmpty(),
            wsPort = rt.optInt("ws_port") ?: 443,
            useTls = rt.optBool("use_tls") ?: true,
            channel = rt.str("channel")?.trim().orEmpty(),
            authEndpoint = rt.str("auth_endpoint")?.trim()?.takeIf { it.isNotEmpty() }
                ?: "/api/v1/broadcasting/auth",
        )
    } else {
        KoPusherRealtimeConfig()
    }

    return KoNotificationFeed(
        items = items,
        unreadCount = unread.coerceAtLeast(0),
        total = total.coerceAtLeast(items.size),
        realtime = realtime,
        currentPage = currentPage,
        lastPage = lastPage,
        perPage = perPage,
    )
}

/**
 * Parses a mutation response from `/api/v1/notifications/{id}/read`, `/unread`, `/read-all`,
 * `DELETE /{id}`, or `DELETE /`. Returns `null` when a non-empty 2xx body is not valid JSON
 * (for example, an HTML login/proxy page) so callers reject it instead of silently zeroing counts.
 */
internal fun parseNotificationMutationResult(body: String, httpCode: Int = 200): KoNotificationMutationResult? {
    if (httpCode == 204 || body.isBlank()) {
        return KoNotificationMutationResult()
    }
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val dataObj = root.obj("data")
    val unread = root.optInt("unread_count")
        ?: dataObj?.optInt("unread_count")
        ?: root.optInt("unreadCount")
        ?: dataObj?.optInt("unreadCount")
    val total = root.optInt("total") ?: dataObj?.optInt("total")
    val deletedCount = root.optInt("deleted_count") ?: dataObj?.optInt("deleted_count")
    val readAt = root.str("read_at")?.trim()?.takeIf { it.isNotEmpty() }
        ?: root.str("readAt")?.trim()?.takeIf { it.isNotEmpty() }
        ?: dataObj?.str("read_at")?.trim()?.takeIf { it.isNotEmpty() }
    val message = root.str("message")?.trim()?.takeIf { it.isNotEmpty() }
    return KoNotificationMutationResult(
        unreadCount = unread?.coerceAtLeast(0),
        total = total?.coerceAtLeast(0),
        deletedCount = deletedCount?.coerceAtLeast(0),
        readAt = readAt,
        message = message,
    )
}

/**
 * Parses a Pusher `BroadcastNotificationCreated` (or custom notification) event payload
 * into a [KoNotificationItem] so it can be shown immediately in the inbox while refreshing.
 */
internal fun parseRealtimeBroadcastNotification(rawData: String): KoNotificationItem? {
    val obj = parseKoJson(rawData) as? KoJson.Obj ?: return null
    val dataObj = obj.obj("data")
    val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() }
        ?: dataObj?.str("id")?.trim()?.takeIf { it.isNotEmpty() }
        ?: "rt-${rawData.hashCode()}"
    val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() }
        ?: dataObj?.str("title")?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    val message = obj.str("message")?.trim()
        ?: obj.str("body")?.trim()
        ?: dataObj?.str("message")?.trim()
        ?: dataObj?.str("body")?.trim()
        ?: ""
    val rawType = (obj.str("type") ?: dataObj?.str("type"))
        ?.trim()
        ?.substringAfterLast('\\')
        ?.takeIf { it.isNotEmpty() }
        ?: "Notification"
    val actions = parseNotificationActions(dataObj ?: obj)
    val actionUrl = obj.str("actionUrl")?.trim()?.takeIf { it.isNotEmpty() }
        ?: obj.str("action_url")?.trim()?.takeIf { it.isNotEmpty() }
        ?: dataObj?.str("actionUrl")?.trim()?.takeIf { it.isNotEmpty() }
        ?: dataObj?.str("action_url")?.trim()?.takeIf { it.isNotEmpty() }
        ?: actions.firstOrNull { !it.url.isNullOrBlank() }?.url
    return KoNotificationItem(
        id = id,
        type = rawType,
        title = title,
        message = message,
        icon = obj.str("icon")?.trim()?.takeIf { it.isNotEmpty() }
            ?: dataObj?.str("icon")?.trim()?.takeIf { it.isNotEmpty() }
            ?: "heroicon-o-bell",
        notificationType = obj.str("notificationType")?.trim()?.lowercase()
            ?: obj.str("status")?.trim()?.lowercase()
            ?: dataObj?.str("type")?.trim()?.lowercase()
            ?: dataObj?.str("status")?.trim()?.lowercase()
            ?: "info",
        actionUrl = actionUrl,
        readAt = null,
        createdAt = obj.str("createdAt")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() }
            ?: dataObj?.str("created_at")?.trim()?.takeIf { it.isNotEmpty() }
            ?: "Just now",
        actions = actions,
    )
}

private val ISO_TIMESTAMP_REGEX = Regex(
    """^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})(?::(\d{2}))?(?:\.\d+)?(Z|[+-]\d{2}:?\d{2})?$""",
)

private val SHORT_MONTHS = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
    val y = if (month <= 2) year - 1 else year
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = (y - era * 400).toLong()
    val m = month.toLong()
    val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era.toLong() * 146097L + doe - 719468L
}

private fun yearFromEpochMillis(epochMs: Long): Int {
    val z = (epochMs / 86_400_000L) + 719468L
    val era = if (z >= 0) z / 146097L else (z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val m = mp + if (mp < 10L) 3L else -9L
    return (y + if (m <= 2L) 1L else 0L).toInt()
}

/**
 * Formats ISO-8601 server timestamps (e.g. `2026-12-03T15:30:00+08:00`) into concise relative
 * labels while leaving already-humanized strings (e.g. `"5 minutes ago"`, `"Yesterday"`) untouched.
 */
internal fun formatIsoNotificationTimestamp(raw: String, nowMs: Long): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "Just now"
    val match = ISO_TIMESTAMP_REGEX.matchEntire(trimmed) ?: return trimmed

    val year = match.groupValues[1].toIntOrNull() ?: return trimmed
    val month = match.groupValues[2].toIntOrNull()?.takeIf { it in 1..12 } ?: return trimmed
    val day = match.groupValues[3].toIntOrNull()?.takeIf { it in 1..31 } ?: return trimmed
    val hour = match.groupValues[4].toIntOrNull()?.takeIf { it in 0..23 } ?: return trimmed
    val minute = match.groupValues[5].toIntOrNull()?.takeIf { it in 0..59 } ?: return trimmed
    val second = match.groupValues[6].takeIf { it.isNotEmpty() }?.toIntOrNull()?.takeIf { it in 0..59 } ?: 0
    val tz = match.groupValues[7]

    val offsetSeconds = when {
        tz.isEmpty() || tz.equals("Z", ignoreCase = true) -> 0L
        else -> {
            val sign = if (tz.startsWith("-")) -1L else 1L
            val clean = tz.drop(1).replace(":", "")
            val tzH = clean.take(2).toLongOrNull() ?: 0L
            val tzM = clean.drop(2).take(2).toLongOrNull() ?: 0L
            sign * (tzH * 3600L + tzM * 60L)
        }
    }

    val epochSeconds = daysFromCivil(year, month, day) * 86_400L +
        hour * 3600L + minute * 60L + second - offsetSeconds
    val diffSeconds = (nowMs / 1000L) - epochSeconds

    return when {
        diffSeconds < 60L -> "Just now"
        diffSeconds < 3600L -> "${diffSeconds / 60L}m ago"
        diffSeconds < 86_400L -> "${diffSeconds / 3600L}h ago"
        diffSeconds < 172_800L -> "Yesterday"
        diffSeconds < 604_800L -> "${diffSeconds / 86_400L}d ago"
        else -> {
            val monthName = SHORT_MONTHS[month - 1]
            val currentYear = yearFromEpochMillis(nowMs)
            if (year == currentYear) "$monthName $day" else "$monthName $day, $year"
        }
    }
}

fun formatNotificationTimestamp(raw: String): String =
    formatIsoNotificationTimestamp(raw, currentNotificationEpochMillis())

/**
 * Resolves a server notification `actionUrl` (relative path such as `/student/grades` or absolute
 * HTTP(S) URL) into a launchable URL, rejecting unsafe schemes like `javascript:` or `file:`.
 */
fun resolveNotificationActionUrl(serverUrl: String, rawUrl: String?): String? {
    val clean = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (clean == "/" || clean == "#") return null
    val lower = clean.lowercase()
    return when {
        lower.startsWith("https://") || lower.startsWith("http://") -> clean
        clean.startsWith("//") -> null
        clean.startsWith("/") -> {
            val base = serverUrl.trim().trimEnd('/')
            if (base.startsWith("https://", ignoreCase = true) || base.startsWith("http://", ignoreCase = true)) {
                "$base$clean"
            } else {
                null
            }
        }
        else -> null
    }
}

/**
 * Registers or refreshes this device's Firebase Cloud Messaging (FCM) push token with the server
 * so background & automatic class schedule reminders reach the student even when the app is closed.
 */
expect suspend fun registerPushDeviceToken(
    serverUrl: String,
    bearerToken: String,
    classRemindersEnabled: Boolean = true,
    reminderMinutesBefore: Int = 15,
    gradesNotificationsEnabled: Boolean = true,
    announcementsNotificationsEnabled: Boolean = true,
    duesNotificationsEnabled: Boolean = true,
    lmsNotificationsEnabled: Boolean = true,
    quietHoursStart: String? = null,
    quietHoursEnd: String? = null,
): KoApiResult<String>

/** Unregisters this device's FCM push token from the server (called on sign-out). */
expect suspend fun unregisterPushDeviceToken(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<Boolean>

/** Triggers a live test push notification from the server to verify Firebase + Notification Center. */
expect suspend fun sendServerTestPush(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String>

fun sampleNotifications(): KoNotificationFeed = KoNotificationFeed(
    items = listOf(
        KoNotificationItem(
            id = "demo-1",
            type = "GradePostedNotification",
            title = "Midterm Grade Posted",
            message = "Your midterm grade for IT-201 (Data Structures & Algorithms) has been published.",
            icon = "heroicon-o-academic-cap",
            notificationType = "success",
            actionUrl = null,
            readAt = null,
            createdAt = "12 minutes ago",
        ),
        KoNotificationItem(
            id = "demo-2",
            type = "TuitionPaymentApproved",
            title = "Tuition Payment Verified",
            message = "Finance Office verified your receipt #OR-2026-4418. Your balance has been updated.",
            icon = "heroicon-o-banknotes",
            notificationType = "success",
            actionUrl = null,
            readAt = null,
            createdAt = "2 hours ago",
        ),
        KoNotificationItem(
            id = "demo-3",
            type = "EnrollmentStatusNotification",
            title = "Enrollment Clearance Approved",
            message = "All required documents in your Documents Vault have been verified for this semester.",
            icon = "heroicon-o-check-badge",
            notificationType = "info",
            actionUrl = null,
            readAt = "Yesterday",
            createdAt = "Yesterday",
        ),
        KoNotificationItem(
            id = "demo-4",
            type = "SecurityAlertNotification",
            title = "New Sign-In Detected",
            message = "A new session signed in on KoAkademy Android. Review active devices in Profile → Security if this wasn't you.",
            icon = "heroicon-o-shield-exclamation",
            notificationType = "warning",
            actionUrl = null,
            readAt = "2 days ago",
            createdAt = "2 days ago",
        ),
    ),
    unreadCount = 2,
    total = 4,
    realtime = KoPusherRealtimeConfig(enabled = false, driver = "preview"),
)

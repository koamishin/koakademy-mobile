package com.example.myapplication.ui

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
) {
    val isUnread: Boolean get() = readAt.isNullOrBlank()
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
)

enum class PusherConnectionState {
    Disabled,
    Connecting,
    Connected,
    Reconnecting,
}

expect suspend fun fetchNotificationInbox(
    serverUrl: String,
    bearerToken: String,
    status: String = "all",
    perPage: Int = 30,
): KoApiResult<KoNotificationFeed>

expect suspend fun markNotificationRead(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<Int>

expect suspend fun markAllNotificationsRead(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<Int>

expect suspend fun deleteNotificationItem(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<Int>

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

internal fun parseNotificationObject(obj: KoJson.Obj): KoNotificationItem? {
    val id = obj.str("id")?.trim().orEmpty()
    if (id.isEmpty()) return null
    val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() } ?: "Notification"
    val message = obj.str("message")?.trim()
        ?: obj.str("body")?.trim()
        ?: ""
    return KoNotificationItem(
        id = id,
        type = obj.str("type")?.trim()?.takeIf { it.isNotEmpty() } ?: "Notification",
        title = title,
        message = message,
        icon = obj.str("icon")?.trim()?.takeIf { it.isNotEmpty() } ?: "heroicon-o-bell",
        notificationType = obj.str("notificationType")?.trim()?.lowercase()
            ?: obj.str("status")?.trim()?.lowercase()
            ?: "info",
        actionUrl = obj.str("actionUrl")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("action_url")?.trim()?.takeIf { it.isNotEmpty() },
        readAt = obj.str("readAt")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("read_at")?.trim()?.takeIf { it.isNotEmpty() },
        createdAt = obj.str("createdAt")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() }
            ?: "Just now",
    )
}

internal fun parseNotificationFeed(body: String): KoNotificationFeed {
    val root = parseKoJson(body) as? KoJson.Obj
        ?: return KoNotificationFeed(emptyList(), 0, 0)
    val items = root.arr("data").orEmpty().mapNotNull { entry ->
        (entry as? KoJson.Obj)?.let(::parseNotificationObject)
    }
    val meta = root.obj("meta")
    val unread = meta?.int("unread_count") ?: items.count { it.isUnread }
    val total = meta?.int("total") ?: items.size

    val rt = root.obj("realtime")
    val realtime = if (rt != null) {
        KoPusherRealtimeConfig(
            enabled = rt.bool("enabled", false) ?: false,
            driver = rt.str("driver")?.trim().orEmpty(),
            key = rt.str("key")?.trim().orEmpty(),
            cluster = rt.str("cluster")?.trim()?.takeIf { it.isNotEmpty() } ?: "mt1",
            wsHost = rt.str("ws_host")?.trim().orEmpty(),
            wsPort = rt.int("ws_port") ?: 443,
            useTls = rt.bool("use_tls", true) ?: true,
            channel = rt.str("channel")?.trim().orEmpty(),
            authEndpoint = rt.str("auth_endpoint")?.trim()?.takeIf { it.isNotEmpty() }
                ?: "/api/v1/broadcasting/auth",
        )
    } else {
        KoPusherRealtimeConfig()
    }

    return KoNotificationFeed(
        items = items,
        unreadCount = unread,
        total = total,
        realtime = realtime,
    )
}

/**
 * Parses a Pusher `BroadcastNotificationCreated` (or custom notification) event payload
 * into a [KoNotificationItem] so it can be shown immediately in the inbox while refreshing.
 */
internal fun parseRealtimeBroadcastNotification(rawData: String): KoNotificationItem? {
    val obj = parseKoJson(rawData) as? KoJson.Obj ?: return null
    val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() }
        ?: "rt-${rawData.hashCode()}"
    val title = obj.str("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val message = obj.str("message")?.trim()
        ?: obj.str("body")?.trim()
        ?: ""
    val rawType = obj.str("type")?.trim()?.substringAfterLast('\\') ?: "Notification"
    return KoNotificationItem(
        id = id,
        type = rawType,
        title = title,
        message = message,
        icon = obj.str("icon")?.trim()?.takeIf { it.isNotEmpty() } ?: "heroicon-o-bell",
        notificationType = obj.str("notificationType")?.trim()?.lowercase()
            ?: obj.str("status")?.trim()?.lowercase()
            ?: "info",
        actionUrl = obj.str("actionUrl")?.trim()?.takeIf { it.isNotEmpty() }
            ?: obj.str("action_url")?.trim()?.takeIf { it.isNotEmpty() },
        readAt = null,
        createdAt = "Just now",
    )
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

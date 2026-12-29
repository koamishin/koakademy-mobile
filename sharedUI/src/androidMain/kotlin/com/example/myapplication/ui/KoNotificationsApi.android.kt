package com.example.myapplication.ui

import android.os.Build
import com.example.myapplication.server.isLocalDevHost
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.Base64
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

actual fun currentNotificationEpochMillis(): Long = System.currentTimeMillis()

private fun notifBaseUrl(serverUrl: String): String = serverUrl.trim().trimEnd('/')

private fun encodeNotificationId(notificationId: String): String =
    URLEncoder.encode(notificationId.trim(), "UTF-8").replace("+", "%20")

private fun notifFailureFrom(
    res: ApiHttpResponse,
    fallback: String,
    recordUnsupported: Boolean = false,
): KoApiResult.Failure {
    val unsupported = res.code == 404 || res.code == 405 || res.code == 501
    val err = res.toKoApiError(actionLabel = fallback, record = recordUnsupported || !unsupported)
    val msg = if (res.code == 401 || res.code == 422 || res.code == 403) {
        err.detail
    } else {
        err.compactBannerMessage
    }
    return KoApiResult.Failure(message = msg, unsupported = unsupported, error = err)
}

private fun notifDecodeFailureFrom(
    res: ApiHttpResponse,
    fallback: String,
    parseError: String?,
): KoApiResult.Failure {
    val err = res.toDecodeApiError(actionLabel = fallback, parseError = parseError, record = true)
    return KoApiResult.Failure(message = err.compactBannerMessage, unsupported = false, error = err)
}

private suspend fun executeIdempotentNotificationMutation(
    endpoint: String,
    method: String,
    bearerToken: String,
    jsonBody: String? = null,
): ApiHttpResponse {
    val first = executeApiRequest(
        endpoint = endpoint,
        method = method,
        bearerToken = bearerToken,
        jsonBody = jsonBody,
    )
    if (first.code == -1 && first.exceptionClass == "EOFException") {
        delay(180L)
        return executeApiRequest(
            endpoint = endpoint,
            method = method,
            bearerToken = bearerToken,
            jsonBody = jsonBody,
        )
    }
    return first
}

actual suspend fun fetchNotificationInbox(
    serverUrl: String,
    bearerToken: String,
    status: String,
    perPage: Int,
    page: Int,
): KoApiResult<KoNotificationFeed> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val safeStatus = when (status.lowercase()) {
        "unread", "read" -> status.lowercase()
        else -> "all"
    }
    val safePerPage = perPage.coerceIn(5, 50)
    val safePage = page.coerceAtLeast(1)
    val res = executeApiRequest(
        endpoint = "$base/api/v1/notifications?status=$safeStatus&per_page=$safePerPage&page=$safePage",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext notifFailureFrom(res, "Could not load notifications.", recordUnsupported = false)
    }
    val (parsedJson, parseErr) = parseKoJsonWithError(res.body)
    if (parsedJson !is KoJson.Obj) {
        return@withContext notifDecodeFailureFrom(
            res = res,
            fallback = "Could not load notifications.",
            parseError = parseErr ?: "Expected JSON object",
        )
    }
    KoApiResult.Success(parseNotificationFeed(res.body))
}

actual suspend fun markNotificationRead(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val cleanId = notificationId.trim()
    if (cleanId.isEmpty() || cleanId.startsWith("rt-")) {
        return@withContext KoApiResult.Failure("Notification is still syncing. Refresh and try again.")
    }
    val res = executeIdempotentNotificationMutation(
        endpoint = "$base/api/v1/notifications/${encodeNotificationId(cleanId)}/read",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not mark notification as read.", recordUnsupported = true)
    }
    val parsed = parseNotificationMutationResult(res.body, res.code)
        ?: return@withContext notifDecodeFailureFrom(
            res = res,
            fallback = "Could not mark notification as read.",
            parseError = "Unexpected server response body",
        )
    KoApiResult.Success(parsed)
}

actual suspend fun markNotificationUnread(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val cleanId = notificationId.trim()
    if (cleanId.isEmpty() || cleanId.startsWith("rt-")) {
        return@withContext KoApiResult.Failure("Notification is still syncing. Refresh and try again.")
    }
    val res = executeIdempotentNotificationMutation(
        endpoint = "$base/api/v1/notifications/${encodeNotificationId(cleanId)}/unread",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val err = res.toKoApiError(actionLabel = "Could not mark notification as unread.", record = true)
        return@withContext KoApiResult.Failure(
            message = "Mark as unread is not supported by this campus server yet.",
            unsupported = true,
            error = err,
        )
    }
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not mark notification as unread.", recordUnsupported = true)
    }
    val parsed = parseNotificationMutationResult(res.body, res.code)
        ?: return@withContext notifDecodeFailureFrom(
            res = res,
            fallback = "Could not mark notification as unread.",
            parseError = "Unexpected server response body",
        )
    KoApiResult.Success(parsed)
}

actual suspend fun markAllNotificationsRead(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<KoNotificationMutationResult> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val res = executeIdempotentNotificationMutation(
        endpoint = "$base/api/v1/notifications/read-all",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not mark all notifications as read.", recordUnsupported = true)
    }
    val parsed = parseNotificationMutationResult(res.body, res.code)
        ?: return@withContext notifDecodeFailureFrom(
            res = res,
            fallback = "Could not mark all notifications as read.",
            parseError = "Unexpected server response body",
        )
    KoApiResult.Success(parsed.copy(unreadCount = parsed.unreadCount ?: 0))
}

actual suspend fun deleteNotificationItem(
    serverUrl: String,
    bearerToken: String,
    notificationId: String,
): KoApiResult<KoNotificationMutationResult> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val cleanId = notificationId.trim()
    if (cleanId.isEmpty() || cleanId.startsWith("rt-")) {
        return@withContext KoApiResult.Failure("Notification is still syncing. Refresh and try again.")
    }
    val res = executeIdempotentNotificationMutation(
        endpoint = "$base/api/v1/notifications/${encodeNotificationId(cleanId)}",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not remove notification.", recordUnsupported = true)
    }
    val parsed = parseNotificationMutationResult(res.body, res.code)
        ?: return@withContext notifDecodeFailureFrom(
            res = res,
            fallback = "Could not remove notification.",
            parseError = "Unexpected server response body",
        )
    KoApiResult.Success(parsed)
}

actual suspend fun clearNotifications(
    serverUrl: String,
    bearerToken: String,
    scope: String,
    fallbackItemIds: List<String>,
): KoApiResult<KoNotificationMutationResult> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val safeScope = if (scope.equals("read", ignoreCase = true)) "read" else "all"

    var res = executeIdempotentNotificationMutation(
        endpoint = "$base/api/v1/notifications?scope=$safeScope",
        method = "DELETE",
        bearerToken = bearerToken,
    )

    if (res.code == 404 || res.code == 405 || res.code == 501) {
        res = executeIdempotentNotificationMutation(
            endpoint = "$base/api/v1/notifications/clear",
            method = "POST",
            bearerToken = bearerToken,
            jsonBody = KoJson.Obj(mapOf("scope" to KoJson.Str(safeScope))).toJsonText(),
        )
    }

    if (res.code in 200..299) {
        val parsed = parseNotificationMutationResult(res.body, res.code)
            ?: return@withContext notifDecodeFailureFrom(
                res = res,
                fallback = "Could not clear notifications.",
                parseError = "Unexpected server response body",
            )
        return@withContext KoApiResult.Success(parsed)
    }

    // Backwards-compatible fallback for servers that haven't deployed bulk clear yet:
    // delete each loaded notification individually via DELETE /api/v1/notifications/{id}.
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val realIds = fallbackItemIds
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("rt-") }
            .distinct()
        if (realIds.isNotEmpty()) {
            var deletedCount = 0
            var lastUnread: Int? = null
            var lastTotal: Int? = null
            var firstFailure: KoApiResult.Failure? = null

            for (id in realIds) {
                val single = executeIdempotentNotificationMutation(
                    endpoint = "$base/api/v1/notifications/${encodeNotificationId(id)}",
                    method = "DELETE",
                    bearerToken = bearerToken,
                )
                when {
                    single.code in 200..299 -> {
                        val parsed = parseNotificationMutationResult(single.body, single.code)
                        if (parsed != null) {
                            deletedCount++
                            if (parsed.unreadCount != null) lastUnread = parsed.unreadCount
                            if (parsed.total != null) lastTotal = parsed.total
                        } else if (firstFailure == null) {
                            firstFailure = notifDecodeFailureFrom(
                                res = single,
                                fallback = "Could not clear notifications.",
                                parseError = "Unexpected server response body",
                            )
                        }
                    }

                    single.code == 404 -> {
                        // Already deleted on another session; treat as cleared.
                        deletedCount++
                    }

                    else -> {
                        if (firstFailure == null) {
                            firstFailure = notifFailureFrom(
                                res = single,
                                fallback = "Could not clear notifications.",
                                recordUnsupported = true,
                            )
                        }
                    }
                }
            }

            if (deletedCount > 0 && firstFailure == null) {
                return@withContext KoApiResult.Success(
                    KoNotificationMutationResult(
                        unreadCount = lastUnread,
                        total = lastTotal,
                        deletedCount = deletedCount,
                        message = if (safeScope == "read") "Read notifications cleared." else "Notifications cleared.",
                    ),
                )
            }
            if (firstFailure != null) {
                return@withContext firstFailure
            }
        }
    }

    notifFailureFrom(res, "Could not clear notifications.", recordUnsupported = true)
}

actual suspend fun runPusherNotificationStream(
    serverUrl: String,
    bearerToken: String,
    config: KoPusherRealtimeConfig,
    onStateChange: (PusherConnectionState) -> Unit,
    onNotificationEvent: (KoNotificationItem?) -> Unit,
) = withContext(Dispatchers.IO) {
    if (!config.isUsable) {
        onStateChange(PusherConnectionState.Disabled)
        return@withContext
    }

    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) {
        onStateChange(PusherConnectionState.Disabled)
        return@withContext
    }

    var attempt = 0
    while (currentCoroutineContext().isActive) {
        onStateChange(
            if (attempt == 0) PusherConnectionState.Connecting else PusherConnectionState.Reconnecting,
        )
        var socket: Socket? = null
        try {
            socket = openPusherSocket(config)
            val input = BufferedInputStream(socket.getInputStream())
            val output = socket.getOutputStream()
            val writeLock = Any()

            performWebSocketHandshake(
                host = config.wsHost,
                port = config.wsPort,
                useTls = config.useTls,
                path = "/app/${config.key}?protocol=7&client=koakademy-android&version=1.0&flash=false",
                input = input,
                output = output,
            )

            val pingJob = launch {
                while (isActive) {
                    delay(30_000L)
                    synchronized(writeLock) {
                        writeWsFrame(
                            output = output,
                            opcode = 0x1,
                            payload = """{"event":"pusher:ping","data":{}}""".toByteArray(Charsets.UTF_8),
                        )
                    }
                }
            }

            try {
                while (currentCoroutineContext().isActive) {
                    val frame = readWsFrame(input) ?: break
                    when (frame.opcode) {
                        0x8 -> break // Close
                        0x9 -> synchronized(writeLock) {
                            writeWsFrame(output, opcode = 0xA, payload = frame.payload)
                        }

                        0x1 -> {
                            val text = frame.payload.toString(Charsets.UTF_8)
                            val msg = parseKoJson(text) as? KoJson.Obj ?: continue
                            val eventName = msg.str("event").orEmpty()
                            val dataRaw = msg.str("data")
                                ?: msg.obj("data")?.toJsonText()
                                ?: ""

                            when (eventName) {
                                "pusher:connection_established" -> {
                                    val established = parseKoJson(dataRaw) as? KoJson.Obj
                                    val socketId = established?.str("socket_id")?.trim().orEmpty()
                                    if (socketId.isNotEmpty()) {
                                        val authToken = authorizePusherChannel(
                                            baseUrl = base,
                                            bearerToken = bearerToken,
                                            authEndpoint = config.authEndpoint,
                                            socketId = socketId,
                                            channelName = config.channel,
                                        )
                                        if (authToken != null) {
                                            val subscribeJson = KoJson.Obj(
                                                mapOf(
                                                    "event" to KoJson.Str("pusher:subscribe"),
                                                    "data" to KoJson.Obj(
                                                        mapOf(
                                                            "auth" to KoJson.Str(authToken),
                                                            "channel" to KoJson.Str(config.channel),
                                                        ),
                                                    ),
                                                ),
                                            ).toJsonText()
                                            synchronized(writeLock) {
                                                writeWsFrame(output, opcode = 0x1, payload = subscribeJson.toByteArray(Charsets.UTF_8))
                                            }
                                        }
                                    }
                                }

                                "pusher_internal:subscription_succeeded" -> {
                                    attempt = 0
                                    onStateChange(PusherConnectionState.Connected)
                                }

                                "pusher:pong", "pusher:error" -> Unit

                                else -> {
                                    if (!eventName.startsWith("pusher:") && !eventName.startsWith("pusher_internal:")) {
                                        val parsed = parseRealtimeBroadcastNotification(dataRaw)
                                        onNotificationEvent(parsed)
                                    }
                                }
                            }
                        }
                    }
                }
            } finally {
                pingJob.cancel()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            // Reconnect cleanly with exponential backoff below.
        } finally {
            runCatching { socket?.close() }
        }

        if (!currentCoroutineContext().isActive) break
        attempt++
        val backoffMs = when (attempt) {
            1 -> 3_000L
            2 -> 6_000L
            3 -> 12_000L
            else -> 25_000L
        }
        onStateChange(PusherConnectionState.Reconnecting)
        delay(backoffMs)
    }
}

/**
 * Host bridge installed by `androidApp` (`KoFirebaseBootstrap`) so `sharedUI` can request the
 * current Firebase Cloud Messaging token without coupling the shared KMP module to Google Services.
 */
object KoPushBridge {
    @Volatile
    var fcmTokenProvider: (suspend () -> String?)? = null

    @Volatile
    var appPackageIdProvider: (() -> String)? = null

    @Volatile
    var lastKnownFcmToken: String? = null
}

actual suspend fun registerPushDeviceToken(
    serverUrl: String,
    bearerToken: String,
    classRemindersEnabled: Boolean,
    reminderMinutesBefore: Int,
    gradesNotificationsEnabled: Boolean,
    announcementsNotificationsEnabled: Boolean,
    duesNotificationsEnabled: Boolean,
    lmsNotificationsEnabled: Boolean,
    quietHoursStart: String?,
    quietHoursEnd: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val token = runCatching { KoPushBridge.fcmTokenProvider?.invoke() }.getOrNull()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: KoPushBridge.lastKnownFcmToken?.trim()?.takeIf { it.isNotEmpty() }
        ?: return@withContext KoApiResult.Failure(
            message = "Firebase push is not configured for this build.",
            unsupported = true,
        )
    KoPushBridge.lastKnownFcmToken = token
    registerRawPushDeviceToken(
        serverUrl = base,
        bearerToken = bearerToken,
        fcmToken = token,
        appId = KoPushBridge.appPackageIdProvider?.invoke().orEmpty(),
        classRemindersEnabled = classRemindersEnabled,
        reminderMinutesBefore = reminderMinutesBefore,
        gradesNotificationsEnabled = gradesNotificationsEnabled,
        announcementsNotificationsEnabled = announcementsNotificationsEnabled,
        duesNotificationsEnabled = duesNotificationsEnabled,
        lmsNotificationsEnabled = lmsNotificationsEnabled,
        quietHoursStart = quietHoursStart,
        quietHoursEnd = quietHoursEnd,
    )
}

/** Direct token registration helper also callable from `FirebaseMessagingService.onNewToken`. */
suspend fun registerRawPushDeviceToken(
    serverUrl: String,
    bearerToken: String,
    fcmToken: String,
    appId: String = "",
    classRemindersEnabled: Boolean = true,
    reminderMinutesBefore: Int = 15,
    gradesNotificationsEnabled: Boolean = true,
    announcementsNotificationsEnabled: Boolean = true,
    duesNotificationsEnabled: Boolean = true,
    lmsNotificationsEnabled: Boolean = true,
    quietHoursStart: String? = null,
    quietHoursEnd: String? = null,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty() || bearerToken.isBlank() || fcmToken.isBlank()) {
        return@withContext KoApiResult.Failure("Missing server URL, session, or push token.")
    }
    val deviceName = listOfNotNull(
        Build.MANUFACTURER?.trim()?.takeIf { it.isNotEmpty() },
        Build.MODEL?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(" ").ifBlank { "KoAkademy Android" }
    val fields = buildMap<String, KoJson> {
        put("token", KoJson.Str(fcmToken.trim()))
        put("platform", KoJson.Str("android"))
        if (appId.isNotBlank()) put("app_id", KoJson.Str(appId.trim()))
        put("device_name", KoJson.Str(deviceName.take(120)))
        put("timezone", KoJson.Str(TimeZone.getDefault().id))
        put("class_reminders_enabled", KoJson.Bool(classRemindersEnabled))
        put("reminder_minutes_before", KoJson.Num(reminderMinutesBefore.coerceIn(5, 120).toString()))
        put("grades_notifications_enabled", KoJson.Bool(gradesNotificationsEnabled))
        put("announcements_notifications_enabled", KoJson.Bool(announcementsNotificationsEnabled))
        put("dues_notifications_enabled", KoJson.Bool(duesNotificationsEnabled))
        put("lms_notifications_enabled", KoJson.Bool(lmsNotificationsEnabled))
        val validStart = quietHoursStart?.trim()?.takeIf { it.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$")) }
        val validEnd = quietHoursEnd?.trim()?.takeIf { it.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$")) }
        put("quiet_hours_start", if (validStart != null) KoJson.Str(validStart) else KoJson.Null)
        put("quiet_hours_end", if (validEnd != null) KoJson.Str(validEnd) else KoJson.Null)
    }
    val res = executeApiRequest(
        endpoint = "$base/api/v1/notifications/devices",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not register device for push notifications.")
    }
    KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Push notification device registered.")
}

actual suspend fun unregisterPushDeviceToken(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<Boolean> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    val token = KoPushBridge.lastKnownFcmToken?.trim()?.takeIf { it.isNotEmpty() }
        ?: runCatching { KoPushBridge.fcmTokenProvider?.invoke() }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        ?: return@withContext KoApiResult.Success(false)
    if (base.isEmpty() || bearerToken.isBlank()) return@withContext KoApiResult.Success(false)

    val res = executeApiRequest(
        endpoint = "$base/api/v1/notifications/devices",
        method = "DELETE",
        bearerToken = bearerToken,
        jsonBody = KoJson.Obj(mapOf("token" to KoJson.Str(token))).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not unregister device push token.")
    }
    KoApiResult.Success(true)
}

actual suspend fun sendServerTestPush(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val base = notifBaseUrl(serverUrl)
    if (base.isEmpty()) return@withContext KoApiResult.Failure("No KoAkademy server URL is configured.")
    val res = executeApiRequest(
        endpoint = "$base/api/v1/notifications/devices/test",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext notifFailureFrom(res, "Could not send test push notification.")
    }
    KoApiResult.Success(extractApiSuccessMessage(res.body) ?: "Test push notification dispatched.")
}

private fun authorizePusherChannel(
    baseUrl: String,
    bearerToken: String,
    authEndpoint: String,
    socketId: String,
    channelName: String,
): String? {
    val cleanBase = URL(baseUrl)
    val endpoint = if (authEndpoint.startsWith("http://") || authEndpoint.startsWith("https://")) {
        val candidate = runCatching { URL(authEndpoint) }.getOrNull() ?: return null
        val basePort = if (cleanBase.port != -1) cleanBase.port else cleanBase.defaultPort
        val candPort = if (candidate.port != -1) candidate.port else candidate.defaultPort
        val sameOrigin = candidate.protocol.equals(cleanBase.protocol, ignoreCase = true) &&
            candidate.host.equals(cleanBase.host, ignoreCase = true) &&
            candPort == basePort
        if (!sameOrigin) return null
        authEndpoint
    } else {
        "$baseUrl/${authEndpoint.trimStart('/')}"
    }
    val payload = KoJson.Obj(
        mapOf(
            "socket_id" to KoJson.Str(socketId),
            "channel_name" to KoJson.Str(channelName),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = endpoint,
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code !in 200..299 || res.body.isBlank()) return null
    val root = parseKoJson(res.body) as? KoJson.Obj ?: return null
    return root.str("auth")?.trim()?.takeIf { it.isNotEmpty() }
}

private fun openPusherSocket(config: KoPusherRealtimeConfig): Socket {
    if (!config.useTls && !isLocalDevHost(config.wsHost)) {
        throw SecurityException("Refusing unencrypted WebSocket connection to non-local host ${config.wsHost}.")
    }
    val rawSocket = Socket()
    rawSocket.connect(InetSocketAddress(config.wsHost, config.wsPort), 12_000)
    rawSocket.soTimeout = 75_000
    if (!config.useTls) return rawSocket

    val sslFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
    val sslSocket = sslFactory.createSocket(rawSocket, config.wsHost, config.wsPort, true) as SSLSocket
    val params = sslSocket.sslParameters
    params.endpointIdentificationAlgorithm = "HTTPS"
    runCatching {
        params.serverNames = listOf(SNIHostName(config.wsHost))
    }
    sslSocket.sslParameters = params
    sslSocket.startHandshake()
    if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(config.wsHost, sslSocket.session)) {
        runCatching { sslSocket.close() }
        throw SSLPeerUnverifiedException("TLS certificate hostname mismatch for ${config.wsHost}.")
    }
    return sslSocket
}

private fun performWebSocketHandshake(
    host: String,
    port: Int,
    useTls: Boolean,
    path: String,
    input: InputStream,
    output: OutputStream,
) {
    val nonce = ByteArray(16)
    SecureRandom().nextBytes(nonce)
    val wsKey = Base64.getEncoder().encodeToString(nonce)
    val hostHeader = if ((useTls && port == 443) || (!useTls && port == 80)) host else "$host:$port"

    val req = buildString {
        append("GET ").append(path).append(" HTTP/1.1\r\n")
        append("Host: ").append(hostHeader).append("\r\n")
        append("Upgrade: websocket\r\n")
        append("Connection: Upgrade\r\n")
        append("Sec-WebSocket-Key: ").append(wsKey).append("\r\n")
        append("Sec-WebSocket-Version: 13\r\n")
        append("\r\n")
    }
    output.write(req.toByteArray(Charsets.US_ASCII))
    output.flush()

    val statusLine = readAsciiLine(input) ?: throw EOFException("WebSocket closed during handshake")
    if (!statusLine.contains(" 101 ")) {
        throw IllegalStateException("WebSocket handshake rejected: $statusLine")
    }
    while (true) {
        val line = readAsciiLine(input) ?: throw EOFException("Incomplete WebSocket headers")
        if (line.isEmpty()) break
    }
}

private fun readAsciiLine(input: InputStream): String? {
    val buf = ByteArrayOutputStream()
    var prev = -1
    while (true) {
        val b = input.read()
        if (b == -1) return if (buf.size() == 0) null else buf.toString(Charsets.US_ASCII.name())
        if (b == '\n'.code) {
            val bytes = buf.toByteArray()
            val len = if (prev == '\r'.code && bytes.isNotEmpty()) bytes.size - 1 else bytes.size
            return String(bytes, 0, len, Charsets.US_ASCII)
        }
        buf.write(b)
        prev = b
    }
}

private data class WsFrame(val opcode: Int, val payload: ByteArray)

private fun readWsFrame(input: InputStream): WsFrame? {
    val b0 = input.read()
    if (b0 == -1) return null
    val b1 = input.read()
    if (b1 == -1) return null

    val opcode = b0 and 0x0F
    val masked = (b1 and 0x80) != 0
    var length = (b1 and 0x7F).toLong()
    if (length == 126L) {
        val hi = input.read()
        val lo = input.read()
        if (hi == -1 || lo == -1) return null
        length = ((hi shl 8) or lo).toLong()
    } else if (length == 127L) {
        length = 0L
        repeat(8) {
            val next = input.read()
            if (next == -1) return null
            length = (length shl 8) or (next.toLong() and 0xFF)
        }
    }
    if (length < 0 || length > 2_000_000L) return null

    val maskKey = if (masked) ByteArray(4).also { readFully(input, it) } else null
    val payload = ByteArray(length.toInt())
    if (payload.isNotEmpty()) {
        readFully(input, payload)
        if (maskKey != null) {
            for (i in payload.indices) {
                payload[i] = (payload[i].toInt() xor maskKey[i % 4].toInt()).toByte()
            }
        }
    }
    return WsFrame(opcode = opcode, payload = payload)
}

private fun readFully(input: InputStream, dest: ByteArray) {
    var offset = 0
    while (offset < dest.size) {
        val n = input.read(dest, offset, dest.size - offset)
        if (n < 0) throw EOFException("Unexpected EOF in WebSocket frame")
        offset += n
    }
}

private fun writeWsFrame(output: OutputStream, opcode: Int, payload: ByteArray) {
    val maskKey = ByteArray(4)
    SecureRandom().nextBytes(maskKey)

    val out = ByteArrayOutputStream(payload.size + 14)
    out.write(0x80 or (opcode and 0x0F))
    when {
        payload.size < 126 -> out.write(0x80 or payload.size)
        payload.size <= 0xFFFF -> {
            out.write(0x80 or 126)
            out.write((payload.size ushr 8) and 0xFF)
            out.write(payload.size and 0xFF)
        }

        else -> {
            out.write(0x80 or 127)
            val len = payload.size.toLong()
            for (shift in 56 downTo 0 step 8) {
                out.write(((len ushr shift) and 0xFF).toInt())
            }
        }
    }
    out.write(maskKey)
    for (i in payload.indices) {
        out.write(payload[i].toInt() xor maskKey[i % 4].toInt())
    }
    output.write(out.toByteArray())
    output.flush()
}

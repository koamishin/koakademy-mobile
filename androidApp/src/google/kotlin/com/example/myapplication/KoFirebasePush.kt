package com.example.myapplication

import android.content.Context
import android.util.Log
import com.example.myapplication.ui.KoNotificationEvents
import com.example.myapplication.ui.KoPushBridge
import com.example.myapplication.ui.KoWidgetBridge
import com.example.myapplication.ui.ensureKoNotificationChannels
import com.example.myapplication.ui.postKoLocalNotification
import com.example.myapplication.ui.registerRawPushDeviceToken
import com.example.myapplication.ui.shouldAllowIncomingPushNotification
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

private const val FCM_LOG_TAG = "KoAkademyPush"
private val fcmNotificationCounter = AtomicInteger(5000)

/**
 * White-label-safe Firebase initializer.
 *
 * Supports two zero-fork setups for Tier 2 institutions:
 * 1. Drop `google-services.json` (or set `brand.googleServicesJson=...` in `brand.properties`)
 *    so `FirebaseInitProvider` initializes the default app automatically.
 * 2. Or supply `brand.firebaseAppId`, `brand.firebaseApiKey`, `brand.firebaseProjectId`,
 *    and `brand.firebaseSenderId` directly in `brand.properties`.
 *
 * If neither is configured, Firebase safely stays dormant while Pusher realtime and exact
 * on-device class reminders continue working without error.
 */
object KoFirebaseBootstrap {
    @Volatile
    private var initializedAttempted = false

    fun ensureInitialized(context: Context): Boolean {
        val existing = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (existing) return true
        if (initializedAttempted) return false
        initializedAttempted = true

        val appId = BuildConfig.BRAND_FIREBASE_APP_ID.trim()
        val apiKey = BuildConfig.BRAND_FIREBASE_API_KEY.trim()
        val projectId = BuildConfig.BRAND_FIREBASE_PROJECT_ID.trim()
        val senderId = BuildConfig.BRAND_FIREBASE_SENDER_ID.trim()

        if (appId.isEmpty() || apiKey.isEmpty() || projectId.isEmpty()) {
            return false
        }

        return runCatching {
            val options = FirebaseOptions.Builder()
                .setApplicationId(appId)
                .setApiKey(apiKey)
                .setProjectId(projectId)
                .apply {
                    if (senderId.isNotEmpty()) setGcmSenderId(senderId)
                }
                .build()
            FirebaseApp.initializeApp(context.applicationContext, options) != null
        }.onFailure { err ->
            Log.w(FCM_LOG_TAG, "Firebase manual initialization skipped: ${err.message}")
        }.getOrDefault(false)
    }

    fun installPushBridge(context: Context) {
        val appContext = context.applicationContext
        KoPushBridge.appPackageIdProvider = { appContext.packageName }
        KoPushBridge.fcmTokenProvider = {
            if (!ensureInitialized(appContext)) {
                null
            } else {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        FirebaseMessaging.getInstance().token
                            .addOnSuccessListener { token ->
                                if (cont.isActive) cont.resume(token?.trim()?.takeIf { it.isNotEmpty() })
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }
    }
}

/**
 * Receives Firebase Cloud Messaging (FCM) push notifications and token rotations in real time,
 * posting native Android heads-up alerts even when the app is in foreground or background.
 */
class KoFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val clean = token.trim()
        if (clean.isEmpty()) return
        KoPushBridge.lastKnownFcmToken = clean

        val prefs = SharedPreferencesAppPreferences(applicationContext)
        val serverUrl = prefs.serverUrl?.trim().orEmpty()
            .ifBlank { BuildConfig.BRAND_LOCKED_SERVER_URL.trim() }
        val bearer = prefs.authToken?.trim().orEmpty()
        if (serverUrl.isNotBlank() && bearer.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    registerRawPushDeviceToken(
                        serverUrl = serverUrl,
                        bearerToken = bearer,
                        fcmToken = clean,
                        appId = applicationContext.packageName,
                        classRemindersEnabled = prefs.notifyClasses,
                        reminderMinutesBefore = prefs.reminderMinutesBefore,
                        gradesNotificationsEnabled = prefs.notifyGrades,
                        announcementsNotificationsEnabled = prefs.notifyAnnouncements,
                        duesNotificationsEnabled = prefs.notifyDues,
                        lmsNotificationsEnabled = prefs.notifyLms,
                        quietHoursStart = prefs.quietHoursStart,
                        quietHoursEnd = prefs.quietHoursEnd,
                    )
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = data["title"]?.takeIf { it.isNotBlank() }
            ?: message.notification?.title?.takeIf { it.isNotBlank() }
            ?: BuildConfig.BRAND_APP_NAME
        val body = data["body"]?.takeIf { it.isNotBlank() }
            ?: message.notification?.body?.takeIf { it.isNotBlank() }
            ?: "You have a new campus update."
        val channelId = data["channel_id"]?.takeIf { it.isNotBlank() } ?: "ko_announcements"
        val prefs = SharedPreferencesAppPreferences(applicationContext)
        val allowed = shouldAllowIncomingPushNotification(
            notifyClasses = prefs.notifyClasses,
            notifyGrades = prefs.notifyGrades,
            notifyAnnouncements = prefs.notifyAnnouncements,
            notifyDues = prefs.notifyDues,
            notifyLms = prefs.notifyLms,
            quietHoursStart = prefs.quietHoursStart,
            quietHoursEnd = prefs.quietHoursEnd,
            channelId = channelId,
            type = data["type"].orEmpty(),
            priority = data["priority"].orEmpty(),
        )

        if (allowed) {
            ensureKoNotificationChannels(applicationContext)
            postKoLocalNotification(
                context = applicationContext,
                notificationId = fcmNotificationCounter.incrementAndGet(),
                channelId = channelId,
                title = title,
                body = body,
                extras = data + ("channel_id" to channelId),
            )
        }
        KoNotificationEvents.notifyInboxChanged()
        KoWidgetBridge.refreshAll()
    }
}

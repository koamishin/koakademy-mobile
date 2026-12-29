package com.example.myapplication.ui

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.parseClockMinutes
import java.util.Calendar

internal const val CHANNEL_ANNOUNCEMENTS = "ko_announcements"
internal const val CHANNEL_CLASSES = "ko_classes"
internal const val CHANNEL_ACADEMIC = "ko_academic"
internal const val CHANNEL_FINANCE = "ko_finance"

internal const val EXTRA_TITLE = "ko_extra_title"
internal const val EXTRA_BODY = "ko_extra_body"
internal const val EXTRA_CHANNEL_ID = "ko_extra_channel_id"
internal const val EXTRA_NOTIFICATION_ID = "ko_extra_notification_id"
internal const val EXTRA_REPEAT_WEEKLY = "ko_extra_repeat_weekly"
internal const val EXTRA_CALENDAR_DAY = "ko_extra_calendar_day"
internal const val EXTRA_TRIGGER_HOUR = "ko_extra_trigger_hour"
internal const val EXTRA_TRIGGER_MINUTE = "ko_extra_trigger_minute"

private const val CLASS_ALARM_PREFS = "koakademy_class_alarms"
private const val KEY_ALARMS_ENABLED = "alarms_enabled"
private const val KEY_STORED_SESSIONS = "stored_sessions"
private const val KEY_SCHEDULED_IDS = "scheduled_ids"
private const val BASE_MORNING_REQUEST_CODE = 6100
private const val BASE_SESSION_REQUEST_CODE = 6200

/** Public startup helper so [MainActivity] and [KoFirebaseMessagingService] create all channels before any background FCM push arrives. */
fun ensureKoNotificationChannels(context: Context) = ensureNotificationChannels(context)

/** Ensures all KoAkademy notification channels exist on the device. */
internal fun ensureNotificationChannels(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channels = listOf(
        NotificationChannel(
            CHANNEL_ANNOUNCEMENTS,
            "Campus Announcements & Alerts",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "School suspensions, urgent campus advisories, school-wide announcements, and events"
            enableVibration(true)
            setShowBadge(true)
        },
        NotificationChannel(
            CHANNEL_CLASSES,
            "Class Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Daily class schedule briefings and 15-minute pre-class reminders"
            enableVibration(true)
            setShowBadge(true)
        },
        NotificationChannel(
            CHANNEL_ACADEMIC,
            "Grades & Academic Updates",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Grade postings, submissions, and registrar notices"
            enableVibration(true)
            setShowBadge(true)
        },
        NotificationChannel(
            CHANNEL_FINANCE,
            "Tuition & Payments",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Tuition due dates and billing reminders"
        },
    )
    manager.createNotificationChannels(channels)
}

internal fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
}

/** Public helper so `KoFirebaseMessagingService` and local receivers share identical notification formatting. */
fun postKoLocalNotification(
    context: Context,
    notificationId: Int,
    channelId: String,
    title: String,
    body: String,
    extras: Map<String, String> = emptyMap(),
): Boolean = postLocalNotification(context, notificationId, channelId, title, body, extras)

internal fun postLocalNotification(
    context: Context,
    notificationId: Int,
    channelId: String,
    title: String,
    body: String,
    extras: Map<String, String> = emptyMap(),
): Boolean {
    ensureNotificationChannels(context)
    if (!hasNotificationPermission(context)) return false

    val safeChannelId = when (channelId) {
        CHANNEL_ANNOUNCEMENTS, CHANNEL_CLASSES, CHANNEL_ACADEMIC, CHANNEL_FINANCE -> channelId
        else -> CHANNEL_ANNOUNCEMENTS
    }

    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra("channel_id", safeChannelId)
        extras.forEach { (key, value) ->
            if (key.isNotBlank() && value.isNotBlank()) {
                putExtra(key, value)
            }
        }
    }
    val contentIntent = launchIntent?.let {
        PendingIntent.getActivity(
            context,
            notificationId,
            it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    val notification = NotificationCompat.Builder(context, safeChannelId)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .apply {
            if (contentIntent != null) setContentIntent(contentIntent)
        }
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
    return true
}

/**
 * Schedules exact weekly Doze-aware local reminders for every scheduled class session:
 * 1. A 7:00 AM morning briefing on each day the student has classes.
 * 2. A 15-minute countdown reminder before each individual class starts.
 *
 * Persists the schedule in private SharedPreferences so [KoAkademyBootReceiver] restores
 * all reminders automatically after a device reboot or app update.
 */
internal object ClassScheduleReminderScheduler {
    fun sync(
        context: Context,
        enabled: Boolean,
        sessions: List<ScheduledClassReminderSpec>,
        leadMinutes: Int = 15,
        morningHour: Int = 7,
    ) {
        val prefs = context.getSharedPreferences(CLASS_ALARM_PREFS, Context.MODE_PRIVATE)
        cancelPreviouslyScheduled(context, prefs)

        if (!enabled) {
            prefs.edit()
                .putBoolean(KEY_ALARMS_ENABLED, false)
                .remove(KEY_SCHEDULED_IDS)
                .apply()
            return
        }

        val serialized = serializeSessions(sessions)
        prefs.edit()
            .putBoolean(KEY_ALARMS_ENABLED, true)
            .putString(KEY_STORED_SESSIONS, serialized)
            .apply()

        if (sessions.isEmpty()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val scheduledIds = mutableSetOf<String>()
        val nowMs = System.currentTimeMillis()

        // 1. Daily 7:00 AM briefing per active teaching day
        sessions.groupBy { it.day }.forEach { (day, daySlots) ->
            val sorted = daySlots.sortedBy { parseClockMinutes(it.startTime) }
            val first = sorted.first()
            val calDay = day.toCalendarDayOfWeek()
            val reqCode = BASE_MORNING_REQUEST_CODE + day.ordinal
            val title = if (sorted.size == 1) {
                "You have 1 class today (${day.short})"
            } else {
                "You have ${sorted.size} classes today (${day.short})"
            }
            val extra = sorted.drop(1).take(3).joinToString(", ") { it.courseCode }
            val body = buildString {
                append("First up: ${first.courseCode} at ${first.startTime}")
                if (first.room.isNotBlank()) append(" (${first.room})")
                if (extra.isNotBlank()) append(" · Then $extra")
            }
            scheduleWeeklyAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = reqCode,
                calendarDay = calDay,
                hour = morningHour,
                minute = 0,
                title = title,
                body = body,
                nowMs = nowMs,
            )
            scheduledIds += reqCode.toString()
        }

        // 2. Individual pre-class countdown reminders (15 min before start)
        sessions.take(40).forEachIndexed { idx, slot ->
            val startMin = parseClockMinutes(slot.startTime)
            val triggerMin = (startMin - leadMinutes).coerceAtLeast(0)
            val hour = triggerMin / 60
            val minute = triggerMin % 60
            val reqCode = BASE_SESSION_REQUEST_CODE + idx
            val timeWindow = listOf(slot.startTime, slot.endTime)
                .filter { it.isNotBlank() }
                .joinToString(" – ")
            val body = listOf(slot.courseTitle, timeWindow, slot.room)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            scheduleWeeklyAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = reqCode,
                calendarDay = slot.day.toCalendarDayOfWeek(),
                hour = hour,
                minute = minute,
                title = "Class in $leadMinutes min · ${slot.courseCode}",
                body = body.ifBlank { "Scheduled class begins soon." },
                nowMs = nowMs,
            )
            scheduledIds += reqCode.toString()
        }

        prefs.edit().putStringSet(KEY_SCHEDULED_IDS, scheduledIds).apply()
    }

    fun rescheduleFromDisk(context: Context) {
        val prefs = context.getSharedPreferences(CLASS_ALARM_PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ALARMS_ENABLED, false)) return
        val stored = prefs.getString(KEY_STORED_SESSIONS, null).orEmpty()
        val sessions = deserializeSessions(stored)
        if (sessions.isNotEmpty()) {
            sync(context = context, enabled = true, sessions = sessions)
        }
    }

    internal fun scheduleWeeklyAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        calendarDay: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val triggerAtMs = nextWeeklyTriggerMillis(calendarDay, hour, minute, nowMs)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                putExtra(EXTRA_NOTIFICATION_ID, requestCode)
                putExtra(EXTRA_CHANNEL_ID, CHANNEL_CLASSES)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_REPEAT_WEEKLY, true)
                putExtra(EXTRA_CALENDAR_DAY, calendarDay)
                putExtra(EXTRA_TRIGGER_HOUR, hour)
                putExtra(EXTRA_TRIGGER_MINUTE, minute)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
    }

    internal fun nextWeeklyTriggerMillis(
        calendarDay: Int,
        hour: Int,
        minute: Int,
        nowMs: Long = System.currentTimeMillis(),
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.DAY_OF_WEEK, calendarDay)
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMs + 15_000L) {
            cal.add(Calendar.WEEK_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun cancelPreviouslyScheduled(context: Context, prefs: android.content.SharedPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val ids = prefs.getStringSet(KEY_SCHEDULED_IDS, emptySet()).orEmpty()
        ids.forEach { rawId ->
            val code = rawId.toIntOrNull() ?: return@forEach
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                Intent(context, KoAkademyReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun ClassDay.toCalendarDayOfWeek(): Int = when (this) {
        ClassDay.Mon -> Calendar.MONDAY
        ClassDay.Tue -> Calendar.TUESDAY
        ClassDay.Wed -> Calendar.WEDNESDAY
        ClassDay.Thu -> Calendar.THURSDAY
        ClassDay.Fri -> Calendar.FRIDAY
        ClassDay.Sat -> Calendar.SATURDAY
    }

    private fun serializeSessions(sessions: List<ScheduledClassReminderSpec>): String =
        sessions.joinToString("\n") { s ->
            listOf(
                s.day.name,
                s.courseCode.replace("|", " ").replace("\n", " "),
                s.courseTitle.replace("|", " ").replace("\n", " "),
                s.startTime.replace("|", " "),
                s.endTime.replace("|", " "),
                s.room.replace("|", " ").replace("\n", " "),
            ).joinToString("|")
        }

    private fun deserializeSessions(raw: String): List<ScheduledClassReminderSpec> =
        raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size < 6) return@mapNotNull null
                val day = ClassDay.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
                ScheduledClassReminderSpec(
                    day = day,
                    courseCode = parts[1],
                    courseTitle = parts[2],
                    startTime = parts[3],
                    endTime = parts[4],
                    room = parts[5],
                )
            }
            .toList()
}

/** Receives scheduled AlarmManager reminders, posts them to the shade, and reschedules weekly occurrences. */
class KoAkademyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "KoAkademy Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Check your portal schedule and updates."
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: CHANNEL_CLASSES
        val id = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
        postLocalNotification(
            context = context,
            notificationId = id,
            channelId = channelId,
            title = title,
            body = body,
        )
        KoWidgetBridge.refreshAll()

        if (intent.getBooleanExtra(EXTRA_REPEAT_WEEKLY, false)) {
            val calDay = intent.getIntExtra(EXTRA_CALENDAR_DAY, -1)
            val hour = intent.getIntExtra(EXTRA_TRIGGER_HOUR, -1)
            val minute = intent.getIntExtra(EXTRA_TRIGGER_MINUTE, -1)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            if (alarmManager != null && calDay in Calendar.SUNDAY..Calendar.SATURDAY && hour in 0..23 && minute in 0..59) {
                ClassScheduleReminderScheduler.scheduleWeeklyAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = id,
                    calendarDay = calDay,
                    hour = hour,
                    minute = minute,
                    title = title,
                    body = body,
                    nowMs = System.currentTimeMillis() + 60_000L,
                )
            }
        }
    }
}

/** Restores scheduled weekly class reminders automatically after device restart or app update. */
class KoAkademyBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            runCatching { ClassScheduleReminderScheduler.rescheduleFromDisk(context) }
            runCatching { KoWidgetBridge.reconcileFromDisk() }
            runCatching { KoWidgetBridge.refreshAll() }
        }
    }
}

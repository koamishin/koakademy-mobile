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
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.parseClockMinutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime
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
internal const val ACTION_NOTIF_MARK_READ = "com.example.myapplication.ACTION_NOTIF_MARK_READ"
internal const val ACTION_NOTIF_SNOOZE_10M = "com.example.myapplication.ACTION_NOTIF_SNOOZE_10M"
internal const val ACTION_NOTIF_INLINE_REPLY = "com.example.myapplication.ACTION_NOTIF_INLINE_REPLY"
internal const val KEY_INLINE_REPLY_TEXT = "ko_inline_reply_text"
internal const val EXTRA_BACKEND_NOTIFICATION_ID = "ko_extra_backend_notification_id"
internal const val EXTRA_CLASS_ID = "ko_extra_class_id"
internal const val EXTRA_POST_ID = "ko_extra_post_id"
internal const val EXTRA_COMMENT_VISIBILITY = "ko_extra_comment_visibility"
internal const val EXTRA_STUDENT_ID = "ko_extra_student_id"

private const val CLASS_ALARM_PREFS = "koakademy_class_alarms"
private const val KEY_ALARMS_ENABLED = "alarms_enabled"
private const val KEY_STORED_SESSIONS = "stored_sessions"
private const val KEY_STORED_DEADLINES = "stored_deadlines"
private const val KEY_LEAD_MINUTES = "lead_minutes"
private const val KEY_SCHEDULED_IDS = "scheduled_ids"
private const val BASE_MORNING_REQUEST_CODE = 6100
private const val BASE_SESSION_REQUEST_CODE = 6200
private const val BASE_DEADLINE_24H_REQUEST_CODE = 6500
private const val BASE_DEADLINE_2H_REQUEST_CODE = 6600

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

/**
 * Shared preference + quiet-hours gate for incoming FCM and Pusher alerts.
 * Urgent alerts bypass quiet hours; disabled category switches suppress non-urgent alerts.
 */
fun shouldAllowIncomingPushNotification(
    notifyClasses: Boolean,
    notifyGrades: Boolean,
    notifyAnnouncements: Boolean,
    notifyDues: Boolean,
    notifyLms: Boolean = true,
    quietHoursStart: String? = null,
    quietHoursEnd: String? = null,
    channelId: String,
    type: String = "",
    priority: String = "",
    nowCalendar: Calendar = Calendar.getInstance(),
): Boolean {
    val combined = "${channelId.lowercase()} ${type.lowercase()}"
    val categoryAllowed = when {
        channelId == CHANNEL_CLASSES || combined.contains("class_reminder") || combined.contains("upcoming_class") || combined.contains("schedule") -> notifyClasses
        channelId == CHANNEL_FINANCE || combined.contains("tuition") || combined.contains("finance") || combined.contains("due") -> notifyDues
        combined.contains("grade") -> notifyGrades
        combined.contains("lms") || combined.contains("submission") || combined.contains("comment") || combined.contains("assignment") -> notifyLms
        else -> notifyAnnouncements
    }
    if (!categoryAllowed) return false

    val isUrgent = priority.equals("urgent", ignoreCase = true) || type.equals("test_push", ignoreCase = true)
    if (!isUrgent && isWithinQuietHours(quietHoursStart, quietHoursEnd, nowCalendar)) {
        return false
    }
    return true
}

internal fun isWithinQuietHours(
    start: String?,
    end: String?,
    nowCalendar: Calendar = Calendar.getInstance(),
): Boolean {
    val sMin = parseHhMmMinutes(start) ?: return false
    val eMin = parseHhMmMinutes(end) ?: return false
    if (sMin == eMin) return false
    val curMin = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
    return if (sMin < eMin) {
        curMin in sMin until eMin
    } else {
        curMin >= sMin || curMin < eMin
    }
}

private fun parseHhMmMinutes(raw: String?): Int? {
    val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val parts = clean.split(':')
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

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

    val builder = NotificationCompat.Builder(context, safeChannelId)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .apply {
            if (contentIntent != null) setContentIntent(contentIntent)
        }

    // Direct action 1: Snooze 10m for class reminders & deadlines
    val snoozePending = PendingIntent.getBroadcast(
        context,
        notificationId * 10 + 1,
        Intent(context, KoAkademyReminderReceiver::class.java).apply {
            action = ACTION_NOTIF_SNOOZE_10M
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_CHANNEL_ID, safeChannelId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    builder.addAction(0, "Snooze 10m", snoozePending)

    // Direct action 2: Mark read when backed by a database notification ID
    val backendNotifId = extras["notification_id"]?.trim()?.takeIf { it.isNotEmpty() }
    if (backendNotifId != null) {
        val markReadPending = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                action = ACTION_NOTIF_MARK_READ
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_BACKEND_NOTIFICATION_ID, backendNotifId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        builder.addAction(0, "Mark read", markReadPending)
    }

    // Direct action 3: Inline Reply (RemoteInput) when notification references an LMS class post
    val classId = extras["class_id"]?.trim()?.toLongOrNull() ?: 0L
    val postId = extras["post_id"]?.trim()?.toLongOrNull() ?: 0L
    val commentVisibility = if (extras["visibility"]?.trim().equals("private", ignoreCase = true)) "private" else "class"
    val commentStudentId = extras["student_id"]?.trim()?.toLongOrNull()?.takeIf { it > 0L } ?: 0L
    if (classId > 0L && postId > 0L) {
        val remoteInput = RemoteInput.Builder(KEY_INLINE_REPLY_TEXT)
            .setLabel(if (commentVisibility == "private") "Reply privately…" else "Reply to class post…")
            .build()
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val replyPending = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 3,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                action = ACTION_NOTIF_INLINE_REPLY
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_CLASS_ID, classId)
                putExtra(EXTRA_POST_ID, postId)
                putExtra(EXTRA_COMMENT_VISIBILITY, commentVisibility)
                if (commentStudentId > 0L) {
                    putExtra(EXTRA_STUDENT_ID, commentStudentId)
                }
            },
            replyFlags,
        )
        builder.addAction(
            NotificationCompat.Action.Builder(0, if (commentVisibility == "private") "Reply privately" else "Reply", replyPending)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .build(),
        )
    }

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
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
        deadlines: List<CalendarDeadlineEventSpec> = emptyList(),
    ) {
        val prefs = context.getSharedPreferences(CLASS_ALARM_PREFS, Context.MODE_PRIVATE)
        cancelPreviouslyScheduled(context, prefs)
        val clampedLead = leadMinutes.coerceIn(5, 120)

        if (!enabled && deadlines.isEmpty()) {
            prefs.edit()
                .putBoolean(KEY_ALARMS_ENABLED, false)
                .remove(KEY_SCHEDULED_IDS)
                .apply()
            return
        }

        val serialized = serializeSessions(sessions)
        val serializedDeadlines = serializeDeadlines(deadlines)
        prefs.edit()
            .putBoolean(KEY_ALARMS_ENABLED, enabled)
            .putString(KEY_STORED_SESSIONS, serialized)
            .putString(KEY_STORED_DEADLINES, serializedDeadlines)
            .putInt(KEY_LEAD_MINUTES, clampedLead)
            .apply()

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val scheduledIds = mutableSetOf<String>()
        val nowMs = System.currentTimeMillis()

        if (enabled && sessions.isNotEmpty()) {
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

            // 2. Individual pre-class countdown reminders (using user's saved leadMinutes)
            sessions.take(40).forEachIndexed { idx, slot ->
                val startMin = parseClockMinutes(slot.startTime)
                val triggerMin = (startMin - clampedLead).coerceAtLeast(0)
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
                    title = "Class in $clampedLead min · ${slot.courseCode}",
                    body = body.ifBlank { "Scheduled class begins soon." },
                    nowMs = nowMs,
                )
                scheduledIds += reqCode.toString()
            }
        }

        // 3. One-shot 24h & 2h local LMS assignment deadline reminders
        deadlines.take(25).forEachIndexed { idx, dl ->
            val dueMs = parseDeadlineIsoMillis(dl.dueAtIso) ?: return@forEachIndexed
            val trigger24h = dueMs - 24 * 60 * 60_000L
            val trigger2h = dueMs - 2 * 60 * 60_000L
            if (trigger24h > nowMs + 60_000L) {
                val code24 = BASE_DEADLINE_24H_REQUEST_CODE + idx
                scheduleOneShotAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = code24,
                    triggerAtMs = trigger24h,
                    channelId = CHANNEL_ACADEMIC,
                    title = "${dl.courseCode} · Due tomorrow",
                    body = "${dl.title} (${dl.postTypeLabel}) is due in 24 hours.",
                )
                scheduledIds += code24.toString()
            }
            if (trigger2h > nowMs + 60_000L) {
                val code2 = BASE_DEADLINE_2H_REQUEST_CODE + idx
                scheduleOneShotAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = code2,
                    triggerAtMs = trigger2h,
                    channelId = CHANNEL_ACADEMIC,
                    title = "${dl.courseCode} · Due in 2 hours",
                    body = "${dl.title} (${dl.postTypeLabel}) closes in 2 hours.",
                )
                scheduledIds += code2.toString()
            }
        }

        prefs.edit().putStringSet(KEY_SCHEDULED_IDS, scheduledIds).apply()
    }

    fun rescheduleFromDisk(context: Context) {
        val prefs = context.getSharedPreferences(CLASS_ALARM_PREFS, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ALARMS_ENABLED, false)
        val stored = prefs.getString(KEY_STORED_SESSIONS, null).orEmpty()
        val storedDeadlines = prefs.getString(KEY_STORED_DEADLINES, null).orEmpty()
        val leadMinutes = prefs.getInt(KEY_LEAD_MINUTES, 15).coerceIn(5, 120)
        val sessions = deserializeSessions(stored)
        val deadlines = deserializeDeadlines(storedDeadlines)
        if ((enabled && sessions.isNotEmpty()) || deadlines.isNotEmpty()) {
            sync(
                context = context,
                enabled = enabled,
                sessions = sessions,
                leadMinutes = leadMinutes,
                deadlines = deadlines,
            )
        }
    }

    internal fun scheduleOneShotAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMs: Long,
        channelId: String,
        title: String,
        body: String,
    ) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                putExtra(EXTRA_NOTIFICATION_ID, requestCode)
                putExtra(EXTRA_CHANNEL_ID, channelId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_REPEAT_WEEKLY, false)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
    }

    internal fun parseDeadlineIsoMillis(rawIso: String): Long? {
        val clean = rawIso.trim()
        if (clean.length < 10) return null
        // Honor RFC-3339 / ISO-8601 UTC (`Z`) or explicit timezone offsets (`+08:00`) accurately
        runCatching { OffsetDateTime.parse(clean).toInstant().toEpochMilli() }.getOrNull()?.let { return it }
        runCatching { Instant.parse(clean).toEpochMilli() }.getOrNull()?.let { return it }

        val dateParts = clean.substring(0, 10).split('-')
        if (dateParts.size != 3) return null
        val y = dateParts[0].toIntOrNull() ?: return null
        val mo = dateParts[1].toIntOrNull() ?: return null
        val d = dateParts[2].toIntOrNull() ?: return null
        val timePart = clean.drop(10).trimStart('T', ' ')
        val hh = timePart.take(2).toIntOrNull()?.coerceIn(0, 23) ?: 23
        val mm = if (timePart.length >= 5 && timePart[2] == ':') {
            timePart.substring(3, 5).toIntOrNull()?.coerceIn(0, 59) ?: 59
        } else {
            59
        }
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, (mo - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, d.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, hh)
            set(Calendar.MINUTE, mm)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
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
        ClassDay.Sun -> Calendar.SUNDAY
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

    private fun serializeDeadlines(deadlines: List<CalendarDeadlineEventSpec>): String =
        deadlines.take(25).joinToString("\n") { d ->
            listOf(
                d.eventKey.replace("|", " ").replace("\n", " "),
                d.courseCode.replace("|", " ").replace("\n", " "),
                d.title.replace("|", " ").replace("\n", " "),
                d.dueAtIso.replace("|", " ").replace("\n", " "),
                d.postTypeLabel.replace("|", " ").replace("\n", " "),
            ).joinToString("|")
        }

    private fun deserializeDeadlines(raw: String): List<CalendarDeadlineEventSpec> =
        raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size < 5) return@mapNotNull null
                CalendarDeadlineEventSpec(
                    eventKey = parts[0],
                    courseCode = parts[1],
                    title = parts[2],
                    dueAtIso = parts[3],
                    postTypeLabel = parts[4],
                )
            }
            .toList()
}

/** Receives scheduled AlarmManager reminders, posts them to the shade, and reschedules weekly occurrences. */
class KoAkademyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
        when (intent.action) {
            ACTION_NOTIF_MARK_READ -> {
                NotificationManagerCompat.from(context).cancel(id)
                val backendId = intent.getStringExtra(EXTRA_BACKEND_NOTIFICATION_ID).orEmpty()
                if (backendId.isNotBlank()) {
                    val pendingResult = goAsync()
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        try {
                            KoWidgetBridge.markNotificationReadFromShade(backendId)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
                return
            }
            ACTION_NOTIF_SNOOZE_10M -> {
                NotificationManagerCompat.from(context).cancel(id)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "KoAkademy Reminder"
                val body = intent.getStringExtra(EXTRA_BODY) ?: "Snoozed reminder."
                val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: CHANNEL_CLASSES
                ClassScheduleReminderScheduler.scheduleOneShotAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = id,
                    triggerAtMs = System.currentTimeMillis() + 10 * 60_000L,
                    channelId = channelId,
                    title = title,
                    body = body,
                )
                return
            }
            ACTION_NOTIF_INLINE_REPLY -> {
                val replyBundle = RemoteInput.getResultsFromIntent(intent)
                val replyText = replyBundle?.getCharSequence(KEY_INLINE_REPLY_TEXT)?.toString()?.trim().orEmpty()
                val classId = intent.getLongExtra(EXTRA_CLASS_ID, 0L)
                val postId = intent.getLongExtra(EXTRA_POST_ID, 0L)
                val visibility = intent.getStringExtra(EXTRA_COMMENT_VISIBILITY)?.trim()?.lowercase().orEmpty()
                    .ifEmpty { "class" }
                val studentId = intent.getLongExtra(EXTRA_STUDENT_ID, 0L).takeIf { it > 0L }
                NotificationManagerCompat.from(context).cancel(id)
                if (replyText.isNotEmpty() && classId > 0L && postId > 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        try {
                            KoWidgetBridge.replyToLmsPostFromShade(classId, postId, replyText, visibility, studentId)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
                return
            }
        }

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "KoAkademy Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Check your portal schedule and updates."
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: CHANNEL_CLASSES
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

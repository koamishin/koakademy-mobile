package com.example.myapplication.ui

import android.Manifest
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

internal const val CHANNEL_CLASSES = "ko_classes"
internal const val CHANNEL_ACADEMIC = "ko_academic"
internal const val CHANNEL_FINANCE = "ko_finance"

internal const val EXTRA_TITLE = "ko_extra_title"
internal const val EXTRA_BODY = "ko_extra_body"
internal const val EXTRA_CHANNEL_ID = "ko_extra_channel_id"
internal const val EXTRA_NOTIFICATION_ID = "ko_extra_notification_id"

/** Ensures all KoAkademy notification channels exist on the device. */
internal fun ensureNotificationChannels(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channels = listOf(
        NotificationChannel(
            CHANNEL_CLASSES,
            "Class Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "15-minute reminders ahead of scheduled classes"
        },
        NotificationChannel(
            CHANNEL_ACADEMIC,
            "Grades & Announcements",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Grade postings, submissions, and registrar notices"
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

internal fun postLocalNotification(
    context: Context,
    notificationId: Int,
    channelId: String,
    title: String,
    body: String,
): Boolean {
    ensureNotificationChannels(context)
    if (!hasNotificationPermission(context)) return false

    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentIntent = launchIntent?.let {
        PendingIntent.getActivity(
            context,
            notificationId,
            it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    val notification = NotificationCompat.Builder(context, channelId)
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

/** Receives scheduled AlarmManager reminders and posts them to the notification shade. */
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
    }
}

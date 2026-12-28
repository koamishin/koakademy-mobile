package com.example.myapplication.ui

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.DownloadManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.PersistableBundle
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.CreateCredentialNoCreateOptionException
import androidx.credentials.exceptions.CreateCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.credentials.exceptions.publickeycredential.CreatePublicKeyCredentialDomException
import androidx.credentials.exceptions.publickeycredential.GetPublicKeyCredentialDomException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.example.myapplication.auth.classifyPasskeyError
import com.example.myapplication.auth.formatSha256Fingerprint
import com.example.myapplication.portal.ClassDay
import java.security.MessageDigest
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.LauncherIconVariant
import com.example.myapplication.server.buildNtfyPollUrl
import com.example.myapplication.server.matchLauncherIconVariant
import com.example.myapplication.server.parseConnectDeepLink
import com.example.myapplication.ui.portal.RecurringClassSeries
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val notificationCounter = AtomicInteger(2000)

/** Cached runtime Android package identity & signing certificate fingerprint shared with [KoAuthApi]. */
internal object AndroidAppIdentity {
    @Volatile
    var packageName: String = ""
        private set

    @Volatile
    var signingSha256: String = ""
        private set

    @Volatile
    var appLabel: String = ""
        private set

    @Volatile
    var deviceModel: String = ""
        private set

    fun initialize(context: Context) {
        if (packageName.isNotEmpty() && signingSha256.isNotEmpty()) return
        packageName = context.packageName.orEmpty().trim()
        signingSha256 = AndroidUpdateInspector.extractInstalledSigningSha256(context)
        appLabel = runCatching {
            context.packageManager.getApplicationLabel(context.applicationInfo)?.toString()?.trim().orEmpty()
        }.getOrDefault("")
        deviceModel = buildReadableDeviceModel()
    }

    fun resolvedDeviceName(): String {
        val brand = appLabel.ifBlank { "KoAkademy" }
        val model = deviceModel.ifBlank { buildReadableDeviceModel() }
        return if (model.isNotBlank() && !model.equals("Android", ignoreCase = true)) {
            "$model ($brand)"
        } else {
            "$brand Android"
        }
    }

    private fun buildReadableDeviceModel(): String {
        val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
        val model = Build.MODEL?.trim().orEmpty()
        return when {
            model.isEmpty() -> "Android"
            manufacturer.isEmpty() -> model
            model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "${manufacturer.replaceFirstChar { it.uppercase() }} $model"
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun ClassDay.toJavaCalendarDay(): Int = when (this) {
    ClassDay.Mon -> Calendar.MONDAY
    ClassDay.Tue -> Calendar.TUESDAY
    ClassDay.Wed -> Calendar.WEDNESDAY
    ClassDay.Thu -> Calendar.THURSDAY
    ClassDay.Fri -> Calendar.FRIDAY
    ClassDay.Sat -> Calendar.SATURDAY
}

private class AndroidPlatformActions(
    private val context: Context,
    private val onRequestNotificationPermission: ((Boolean) -> Unit) -> Unit,
    private val onRequestCalendarPermission: ((Boolean) -> Unit) -> Unit,
    private val onRequestLocalNetworkPermission: ((Boolean) -> Unit) -> Unit,
    private val onRequestDeviceCredentialConfirm: (Intent, () -> Unit, (String) -> Unit) -> Unit,
    private val onLaunchVoiceInput: (Intent, (String) -> Unit, (String) -> Unit) -> Unit,
    private val onLaunchPhotoCapture: (Uri, String, (String) -> Unit, (String) -> Unit) -> Unit,
    private val onLaunchCameraScanner: (ActiveCameraScanSession) -> Unit,
) : PlatformActions {

    private val activity: Activity? get() = context.findActivity()

    init {
        AndroidAppIdentity.initialize(context)
    }

    override fun hasLocalNetworkPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    override fun requestLocalNetworkPermission(onResult: (Boolean) -> Unit) {
        if (hasLocalNetworkPermission()) {
            onResult(true)
        } else {
            onRequestLocalNetworkPermission(onResult)
        }
    }

    override fun isNetworkAvailable(): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching true
        val net = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(net) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)

    private fun startSafelyWithResult(intent: Intent, withChooserTitle: String? = null): Boolean {
        val target = if (withChooserTitle != null) {
            Intent.createChooser(intent, withChooserTitle)
        } else {
            intent
        }
        val act = activity
        return if (act == null) {
            target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(target) }.isSuccess
        } else {
            runCatching { act.startActivity(target) }.isSuccess
        }
    }

    private fun startSafely(intent: Intent, withChooserTitle: String? = null) {
        startSafelyWithResult(intent, withChooserTitle)
    }

    override fun shareText(title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        startSafely(intent, withChooserTitle = title)
    }

    override fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        runCatching {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        }
    }

    override fun openEmail(email: String, subject: String, body: String) {
        val mailtoUri = Uri.parse("mailto:${Uri.encode(email)}")
        val intent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
            if (subject.isNotBlank()) putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) putExtra(Intent.EXTRA_TEXT, body)
        }
        startSafely(intent)
    }

    override fun openDialer(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        startSafely(intent)
    }

    override fun addCalendarEvent(event: CalendarEventSpec) {
        val startCal = Calendar.getInstance().apply {
            val targetDow = event.day.toJavaCalendarDay()
            var guard = 0
            while (get(Calendar.DAY_OF_WEEK) != targetDow && guard < 7) {
                add(Calendar.DAY_OF_YEAR, 1)
                guard++
            }
            set(Calendar.HOUR_OF_DAY, event.startMinutes / 60)
            set(Calendar.MINUTE, event.startMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endMillis = startCal.timeInMillis + (event.endMinutes - event.startMinutes).coerceAtLeast(30) * 60_000L
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, event.title)
            putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.timeInMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
            if (!event.rrule.isNullOrBlank()) {
                putExtra(CalendarContract.Events.RRULE, event.rrule)
            }
        }
        startSafely(intent)
    }

    private fun shareExportedFile(fileName: String, mimeType: String, shareTitle: String, writer: (File) -> Unit) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            writer(file)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_SUBJECT, shareTitle)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startSafely(intent, withChooserTitle = shareTitle)
        }
    }

    override fun exportIcsCalendar(fileName: String, icsContent: String, shareTitle: String) {
        shareExportedFile(fileName, "text/calendar", shareTitle) { file ->
            file.writeText(icsContent)
        }
    }

    override fun currentClockMinutes(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    override fun hasCalendarPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
            context.checkSelfPermission(Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED

    override fun requestCalendarPermission(onResult: (Boolean) -> Unit) {
        if (hasCalendarPermission()) {
            onResult(true)
        } else {
            onRequestCalendarPermission(onResult)
        }
    }

    override suspend fun listWritableCalendars(): List<DeviceCalendarAccount> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) return@withContext emptyList()
        val discovered = queryWritableCalendars()
        if (discovered.isNotEmpty()) {
            discovered
        } else {
            listOfNotNull(ensureLocalKoAkademyCalendar())
        }
    }

    private fun queryWritableCalendars(): List<DeviceCalendarAccount> = runCatching {
        val resolver = context.contentResolver
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.IS_PRIMARY,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
        )
        val selection = "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val selectionArgs = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())
        val results = mutableListOf<DeviceCalendarAccount>()
        resolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null,
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accNameIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val accTypeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
            val primaryIdx = cursor.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)
            while (cursor.moveToNext()) {
                val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                val displayName = (if (nameIdx >= 0) cursor.getString(nameIdx) else null)?.trim().orEmpty()
                val accountName = (if (accNameIdx >= 0) cursor.getString(accNameIdx) else null)?.trim().orEmpty()
                val accountType = (if (accTypeIdx >= 0) cursor.getString(accTypeIdx) else null)?.trim().orEmpty()
                val isPrimary = primaryIdx >= 0 && cursor.getInt(primaryIdx) == 1
                val isGoogle = accountType.equals("com.google", ignoreCase = true)
                val isLocalFallback = accountType == CalendarContract.ACCOUNT_TYPE_LOCAL &&
                    accountName.equals("KoAkademy", ignoreCase = true)
                // Skip read-only holiday/birthday calendars that happen to expose contributor bits
                if (displayName.contains("Holidays", ignoreCase = true) ||
                    displayName.equals("Birthdays", ignoreCase = true)
                ) {
                    continue
                }
                results += DeviceCalendarAccount(
                    id = id,
                    displayName = displayName.ifBlank { accountName.ifBlank { "Device Calendar" } },
                    accountName = accountName,
                    accountType = accountType,
                    isPrimary = isPrimary,
                    isGoogle = isGoogle,
                    isLocalFallback = isLocalFallback,
                )
            }
        }
        results.sortedWith(
            compareByDescending<DeviceCalendarAccount> { it.isGoogle && it.isPrimary }
                .thenByDescending { it.isGoogle }
                .thenByDescending { it.isPrimary }
                .thenBy { it.isLocalFallback }
                .thenBy { it.displayName.lowercase(Locale.US) },
        )
    }.getOrDefault(emptyList())

    private fun ensureLocalKoAkademyCalendar(): DeviceCalendarAccount? = runCatching {
        val resolver = context.contentResolver
        val syncUri = CalendarContract.Calendars.CONTENT_URI.buildUpon()
            .appendQueryParameter(CalendarContract.CALLER_IS_SYNCADAPTER, "true")
            .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_NAME, "KoAkademy")
            .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_TYPE, CalendarContract.ACCOUNT_TYPE_LOCAL)
            .build()
        val values = ContentValues().apply {
            put(CalendarContract.Calendars.ACCOUNT_NAME, "KoAkademy")
            put(CalendarContract.Calendars.ACCOUNT_TYPE, CalendarContract.ACCOUNT_TYPE_LOCAL)
            put(CalendarContract.Calendars.NAME, "koakademy_schedule")
            put(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME, "KoAkademy Schedule")
            put(CalendarContract.Calendars.CALENDAR_COLOR, 0xFF3B5BDB.toInt())
            put(CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL, CalendarContract.Calendars.CAL_ACCESS_OWNER)
            put(CalendarContract.Calendars.OWNER_ACCOUNT, "KoAkademy")
            put(CalendarContract.Calendars.CALENDAR_TIME_ZONE, TimeZone.getDefault().id)
            put(CalendarContract.Calendars.VISIBLE, 1)
            put(CalendarContract.Calendars.SYNC_EVENTS, 1)
        }
        val insertedUri = resolver.insert(syncUri, values) ?: return@runCatching null
        val calId = ContentUris.parseId(insertedUri)
        if (calId <= 0L) return@runCatching null
        DeviceCalendarAccount(
            id = calId,
            displayName = "KoAkademy Schedule",
            accountName = "KoAkademy",
            accountType = CalendarContract.ACCOUNT_TYPE_LOCAL,
            isPrimary = false,
            isGoogle = false,
            isLocalFallback = true,
        )
    }.getOrNull()

    private fun parseIsoDateToCalendar(isoDate: String?): Calendar? {
        val clean = isoDate?.trim()?.take(10) ?: return null
        val parts = clean.split('-')
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun computeSeriesFirstStartMillis(
        firstDay: ClassDay,
        startMinutes: Int,
        termStartDateIso: String?,
    ): Long {
        val todayWeekStart = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val termStart = parseIsoDateToCalendar(termStartDateIso)
        val anchor = if (termStart != null && termStart.timeInMillis > todayWeekStart.timeInMillis) {
            termStart
        } else {
            todayWeekStart
        }
        val targetDow = firstDay.toJavaCalendarDay()
        var guard = 0
        while (anchor.get(Calendar.DAY_OF_WEEK) != targetDow && guard < 7) {
            anchor.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        anchor.set(Calendar.HOUR_OF_DAY, (startMinutes / 60).coerceIn(0, 23))
        anchor.set(Calendar.MINUTE, (startMinutes % 60).coerceIn(0, 59))
        anchor.set(Calendar.SECOND, 0)
        anchor.set(Calendar.MILLISECOND, 0)
        return anchor.timeInMillis
    }

    private fun replaceEventReminder(eventId: Long, reminderMinutes: Int) {
        val resolver = context.contentResolver
        runCatching {
            resolver.delete(
                CalendarContract.Reminders.CONTENT_URI,
                "${CalendarContract.Reminders.EVENT_ID} = ?",
                arrayOf(eventId.toString()),
            )
            if (reminderMinutes > 0) {
                val reminderValues = ContentValues().apply {
                    put(CalendarContract.Reminders.EVENT_ID, eventId)
                    put(CalendarContract.Reminders.MINUTES, reminderMinutes)
                    put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
                }
                resolver.insert(CalendarContract.Reminders.CONTENT_URI, reminderValues)
            }
        }
    }

    private fun parseDeadlineDueMillis(rawIso: String): Long? {
        val trimmed = rawIso.trim()
        if (trimmed.isEmpty()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }.parse(trimmed)
            }.getOrNull()
            if (parsed != null) return parsed.time
        }
        val dateOnly = parseIsoDateToCalendar(trimmed) ?: return null
        dateOnly.set(Calendar.HOUR_OF_DAY, 23)
        dateOnly.set(Calendar.MINUTE, 59)
        return dateOnly.timeInMillis
    }

    override suspend fun syncSemesterScheduleToCalendar(
        termKey: String,
        termLabel: String,
        series: List<RecurringClassSeries>,
        targetCalendarId: Long?,
        reminderMinutes: Int,
        termStartDateIso: String?,
        deadlines: List<CalendarDeadlineEventSpec>,
    ): Result<CalendarSyncResult> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            return@withContext Result.failure(SecurityException("Calendar permission is required to sync your schedule."))
        }
        if (series.isEmpty() && deadlines.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("No scheduled class sessions or deadlines to sync for this term."))
        }
        runCatching {
            val calendars = listWritableCalendars()
            val target = calendars.firstOrNull { it.id == targetCalendarId }
                ?: calendars.firstOrNull()
                ?: throw IllegalStateException("No writable calendar account was found on this device.")

            val resolver = context.contentResolver
            val schedulePrefix = "koakademy://schedule/$termKey/"
            val deadlinePrefix = "koakademy://deadline/$termKey/"
            val existingByUri = linkedMapOf<String, Pair<Long, Long>>()
            resolver.query(
                CalendarContract.Events.CONTENT_URI,
                arrayOf(
                    CalendarContract.Events._ID,
                    CalendarContract.Events.CALENDAR_ID,
                    CalendarContract.Events.CUSTOM_APP_URI,
                ),
                "${CalendarContract.Events.CUSTOM_APP_PACKAGE} = ? AND (${CalendarContract.Events.CUSTOM_APP_URI} LIKE ? OR ${CalendarContract.Events.CUSTOM_APP_URI} LIKE ?) AND ${CalendarContract.Events.DELETED} = 0",
                arrayOf(context.packageName, "$schedulePrefix%", "$deadlinePrefix%"),
                null,
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Events._ID)
                val calIdx = cursor.getColumnIndex(CalendarContract.Events.CALENDAR_ID)
                val uriIdx = cursor.getColumnIndex(CalendarContract.Events.CUSTOM_APP_URI)
                while (cursor.moveToNext()) {
                    val eventId = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                    val calId = if (calIdx >= 0) cursor.getLong(calIdx) else -1L
                    val uri = (if (uriIdx >= 0) cursor.getString(uriIdx) else null) ?: continue
                    // Deduplicate any stray duplicate rows if they ever existed
                    if (existingByUri.containsKey(uri)) {
                        resolver.delete(ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId), null, null)
                    } else {
                        existingByUri[uri] = eventId to calId
                    }
                }
            }

            val tzId = TimeZone.getDefault().id
            val seenUris = mutableSetOf<String>()
            var inserted = 0
            var updated = 0
            var removed = 0

            series.forEach { item ->
                val firstDay = item.days.firstOrNull() ?: return@forEach
                val customUri = "$schedulePrefix${item.seriesKey}"
                seenUris += customUri
                val dtStartMillis = computeSeriesFirstStartMillis(
                    firstDay = firstDay,
                    startMinutes = item.startMinutes,
                    termStartDateIso = termStartDateIso,
                )
                val durationMinutes = (item.endMinutes - item.startMinutes).coerceAtLeast(30)
                val description = buildString {
                    append("${item.instructor} · ${item.section} (${item.units} units)")
                    if (termLabel.isNotBlank()) {
                        append("\n$termLabel")
                    }
                    append("\nSynced by KoAkademy")
                }
                val values = ContentValues().apply {
                    put(CalendarContract.Events.CALENDAR_ID, target.id)
                    put(CalendarContract.Events.TITLE, "${item.courseCode} — ${item.courseTitle}")
                    put(CalendarContract.Events.EVENT_LOCATION, item.room)
                    put(CalendarContract.Events.DESCRIPTION, description)
                    put(CalendarContract.Events.DTSTART, dtStartMillis)
                    putNull(CalendarContract.Events.DTEND)
                    put(CalendarContract.Events.DURATION, "PT${durationMinutes}M")
                    put(CalendarContract.Events.RRULE, item.rrule)
                    put(CalendarContract.Events.EVENT_TIMEZONE, tzId)
                    put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
                    put(CalendarContract.Events.HAS_ALARM, if (reminderMinutes > 0) 1 else 0)
                    put(CalendarContract.Events.CUSTOM_APP_PACKAGE, context.packageName)
                    put(CalendarContract.Events.CUSTOM_APP_URI, customUri)
                }

                val existing = existingByUri[customUri]
                if (existing != null && existing.second == target.id) {
                    val eventUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, existing.first)
                    resolver.update(eventUri, values, null, null)
                    replaceEventReminder(existing.first, reminderMinutes)
                    updated++
                } else {
                    if (existing != null) {
                        val oldUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, existing.first)
                        resolver.delete(oldUri, null, null)
                    }
                    val createdUri = resolver.insert(CalendarContract.Events.CONTENT_URI, values)
                    val newId = createdUri?.let { ContentUris.parseId(it) } ?: -1L
                    if (newId > 0L) {
                        replaceEventReminder(newId, reminderMinutes)
                        inserted++
                    }
                }
            }

            deadlines.forEach { dl ->
                val dueMillis = parseDeadlineDueMillis(dl.dueAtIso) ?: return@forEach
                val customUri = "$deadlinePrefix${dl.eventKey}"
                seenUris += customUri
                val startMillis = dueMillis - 30 * 60_000L
                val description = buildString {
                    append("${dl.postTypeLabel} due for ${dl.courseCode}")
                    dl.totalPoints?.let { append(" · $it pts") }
                    if (dl.description.isNotBlank()) {
                        append("\n").append(dl.description)
                    }
                    append("\nSynced by KoAkademy")
                }
                val values = ContentValues().apply {
                    put(CalendarContract.Events.CALENDAR_ID, target.id)
                    put(CalendarContract.Events.TITLE, "[${dl.courseCode}] ${dl.title}")
                    putNull(CalendarContract.Events.EVENT_LOCATION)
                    put(CalendarContract.Events.DESCRIPTION, description)
                    put(CalendarContract.Events.DTSTART, startMillis)
                    put(CalendarContract.Events.DTEND, dueMillis)
                    putNull(CalendarContract.Events.DURATION)
                    putNull(CalendarContract.Events.RRULE)
                    put(CalendarContract.Events.EVENT_TIMEZONE, tzId)
                    put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
                    put(CalendarContract.Events.HAS_ALARM, if (reminderMinutes > 0) 1 else 0)
                    put(CalendarContract.Events.CUSTOM_APP_PACKAGE, context.packageName)
                    put(CalendarContract.Events.CUSTOM_APP_URI, customUri)
                }

                val existing = existingByUri[customUri]
                if (existing != null && existing.second == target.id) {
                    val eventUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, existing.first)
                    resolver.update(eventUri, values, null, null)
                    replaceEventReminder(existing.first, reminderMinutes)
                    updated++
                } else {
                    if (existing != null) {
                        val oldUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, existing.first)
                        resolver.delete(oldUri, null, null)
                    }
                    val createdUri = resolver.insert(CalendarContract.Events.CONTENT_URI, values)
                    val newId = createdUri?.let { ContentUris.parseId(it) } ?: -1L
                    if (newId > 0L) {
                        replaceEventReminder(newId, reminderMinutes)
                        inserted++
                    }
                }
            }

            // Delete stale KoAkademy events for this semester (e.g. dropped classes or completed deadlines)
            existingByUri.forEach { (uri, pair) ->
                if (uri !in seenUris) {
                    val staleUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, pair.first)
                    val deletedCount = resolver.delete(staleUri, null, null)
                    if (deletedCount > 0) removed += deletedCount
                }
            }

            val syncedLabel = SimpleDateFormat("MMM d · h:mm a", Locale.US).format(Date())
            CalendarSyncResult(
                calendarId = target.id,
                calendarLabel = target.displayName,
                inserted = inserted,
                updated = updated,
                removed = removed,
                syncedAtLabel = syncedLabel,
            )
        }
    }

    override suspend fun removeSyncedSemesterSchedule(termKey: String): Result<Int> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            return@withContext Result.failure(SecurityException("Calendar permission is required to remove synced events."))
        }
        runCatching {
            val schedulePrefix = "koakademy://schedule/$termKey/"
            val deadlinePrefix = "koakademy://deadline/$termKey/"
            context.contentResolver.delete(
                CalendarContract.Events.CONTENT_URI,
                "${CalendarContract.Events.CUSTOM_APP_PACKAGE} = ? AND (${CalendarContract.Events.CUSTOM_APP_URI} LIKE ? OR ${CalendarContract.Events.CUSTOM_APP_URI} LIKE ?)",
                arrayOf(context.packageName, "$schedulePrefix%", "$deadlinePrefix%"),
            )
        }
    }

    override fun exportCsv(fileName: String, csvContent: String, shareTitle: String) {
        shareExportedFile(fileName, "text/csv", shareTitle) { file ->
            file.writeText(csvContent)
        }
    }

    override fun exportAndSharePdf(spec: PdfDocumentSpec) {
        shareExportedFile(spec.fileName, "application/pdf", spec.shareTitle) { file ->
            renderA4Pdf(spec, file)
        }
    }

    override fun openPdfInViewer(spec: PdfDocumentSpec) {
        val opened = runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, spec.fileName)
            renderA4Pdf(spec, file)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (viewIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(viewIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (!opened) {
            exportAndSharePdf(spec)
        }
    }

    override fun renderPdfPreviewPages(spec: PdfDocumentSpec): List<ImageBitmap> =
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, spec.fileName)
            renderA4Pdf(spec, file)
            renderFilePdfPages(file)
        }.getOrDefault(emptyList())

    override fun renderPdfBytesPreviewPages(fileName: String, bytes: ByteArray): List<ImageBitmap> =
        runCatching {
            val safeName = sanitizeExportFileName(fileName, "document.pdf")
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, safeName)
            file.writeBytes(bytes)
            renderFilePdfPages(file)
        }.getOrDefault(emptyList())

    override fun openPdfBytesInViewer(fileName: String, bytes: ByteArray) {
        val safeName = sanitizeExportFileName(fileName, "document.pdf")
        val opened = runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, safeName)
            file.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (viewIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(viewIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (!opened) {
            sharePdfBytes(safeName, safeName, bytes)
        }
    }

    override fun sharePdfBytes(fileName: String, shareTitle: String, bytes: ByteArray) {
        val safeName = sanitizeExportFileName(fileName, "document.pdf")
        shareExportedFile(safeName, "application/pdf", shareTitle) { file ->
            file.writeBytes(bytes)
        }
    }

    private fun sanitizeExportFileName(raw: String, fallback: String): String =
        raw.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { fallback }

    private fun renderFilePdfPages(file: File): List<ImageBitmap> =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                buildList {
                    for (index in 0 until renderer.pageCount) {
                        renderer.openPage(index).use { page ->
                            val scale = 2
                            val bitmap = Bitmap.createBitmap(
                                page.width * scale,
                                page.height * scale,
                                Bitmap.Config.ARGB_8888,
                            )
                            Canvas(bitmap).drawColor(Color.WHITE)
                            page.render(
                                bitmap,
                                null,
                                null,
                                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY,
                            )
                            add(bitmap.asImageBitmap())
                        }
                    }
                }
            }
        }

    override fun setSecureWindow(enabled: Boolean) {
        val window = activity?.window ?: return
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    override fun clearSensitiveFileCaches() {
        runCatching { RemotePhotoCache.clearMemory() }
        val dirs = listOf("exports", "photo_cache", "document_previews", "uploads", "evidence")
        dirs.forEach { name ->
            runCatching {
                val dir = File(context.cacheDir, name)
                if (dir.exists()) {
                    dir.deleteRecursively()
                }
            }
        }
    }

    override fun setMaxBrightness(enabled: Boolean) {
        val window = activity?.window ?: return
        val params = window.attributes
        params.screenBrightness = if (enabled) {
            1.0f
        } else {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        window.attributes = params
    }

    override fun deviceAuthCapability(): DeviceAuthCapability {
        val biometricManager = context.getSystemService(BiometricManager::class.java)
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val canBiometric = runCatching {
            biometricManager?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        }.getOrNull() == BiometricManager.BIOMETRIC_SUCCESS
        if (canBiometric) return DeviceAuthCapability.BiometricAndDeviceLock

        val canCredential = runCatching {
            biometricManager?.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        }.getOrNull() == BiometricManager.BIOMETRIC_SUCCESS || keyguardManager?.isDeviceSecure == true
        return if (canCredential) {
            DeviceAuthCapability.DeviceLockOnly
        } else {
            DeviceAuthCapability.NotEnrolled
        }
    }

    override fun openDeviceLockSetup() {
        val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
            putExtra(
                Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
        }
        val candidates = listOf(
            enrollIntent,
            Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD),
            Intent(Settings.ACTION_SECURITY_SETTINGS),
        )
        for (intent in candidates) {
            if (activity == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) != null) {
                if (runCatching { context.startActivity(intent) }.isSuccess) return
            }
        }
    }

    override fun authenticateBiometric(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val act = activity
        if (act == null) {
            onError("No active window available for device unlock.")
            return
        }
        runCatching {
            val manager = context.getSystemService(BiometricManager::class.java)
            val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            val combinedAuth = BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            val credentialOnly = BiometricManager.Authenticators.DEVICE_CREDENTIAL

            val combinedStatus = runCatching { manager?.canAuthenticate(combinedAuth) }.getOrNull()
            val credentialStatus = runCatching { manager?.canAuthenticate(credentialOnly) }.getOrNull()

            when {
                combinedStatus == BiometricManager.BIOMETRIC_SUCCESS -> {
                    launchBiometricPrompt(act, title, subtitle, combinedAuth, onSuccess, onError)
                }

                credentialStatus == BiometricManager.BIOMETRIC_SUCCESS -> {
                    launchBiometricPrompt(act, title, subtitle, credentialOnly, onSuccess, onError)
                }

                keyguardManager?.isDeviceSecure == true -> {
                    @Suppress("DEPRECATION")
                    val confirmIntent = keyguardManager.createConfirmDeviceCredentialIntent(title, subtitle)
                    if (confirmIntent != null) {
                        onRequestDeviceCredentialConfirm(confirmIntent, onSuccess, onError)
                    } else {
                        onError("Device screen lock prompt unavailable.")
                    }
                }

                else -> {
                    onError("No fingerprint, passkey, or screen lock is set on this device yet. Tap Set up device lock to add a PIN or fingerprint.")
                }
            }
        }.onFailure { throwable ->
            val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            @Suppress("DEPRECATION")
            val fallbackIntent = if (keyguardManager?.isDeviceSecure == true) {
                keyguardManager.createConfirmDeviceCredentialIntent(title, subtitle)
            } else {
                null
            }
            if (fallbackIntent != null) {
                onRequestDeviceCredentialConfirm(fallbackIntent, onSuccess, onError)
            } else {
                onError(throwable.localizedMessage ?: "Unable to launch device unlock prompt.")
            }
        }
    }

    private fun launchBiometricPrompt(
        act: Activity,
        title: String,
        subtitle: String,
        authenticators: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val prompt = BiometricPrompt.Builder(act)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(
            CancellationSignal(),
            act.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val message = when (errorCode) {
                        BiometricPrompt.BIOMETRIC_ERROR_CANCELED,
                        BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED,
                        -> "Unlock cancelled"

                        else -> errString.toString().ifBlank { "Authentication could not be completed." }
                    }
                    onError(message)
                }
            },
        )
    }

    override fun syncNotifications(
        config: NotificationSyncConfig,
        requestPermissionIfNeeded: Boolean,
        onStatus: (String) -> Unit,
    ) {
        ensureNotificationChannels(context)
        val applySchedules: (Boolean) -> Unit = { granted ->
            if (!granted) {
                onStatus("Notification permission denied — reminders paused.")
            } else {
                scheduleOrCancelReminders(config)
                val activeCount = listOf(
                    config.notifyClasses,
                    config.notifyGrades,
                    config.notifyAnnouncements,
                    config.notifyDues,
                ).count { it }
                onStatus(
                    if (activeCount == 0) {
                        "All reminders paused"
                    } else {
                        "$activeCount reminder channel${if (activeCount == 1) "" else "s"} active"
                    },
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission(context)) {
            if (requestPermissionIfNeeded) {
                onRequestNotificationPermission(applySchedules)
            } else {
                onStatus("Tap a reminder switch or test notification to allow alerts.")
            }
        } else {
            applySchedules(true)
        }
    }

    override fun sendSampleReminder(
        title: String,
        body: String,
        channelId: String,
        onStatus: (String) -> Unit,
    ) {
        val dispatch: (Boolean) -> Unit = { granted ->
            if (!granted) {
                onStatus("Permission required to post notifications.")
            } else {
                val posted = postLocalNotification(
                    context = context,
                    notificationId = notificationCounter.incrementAndGet(),
                    channelId = channelId,
                    title = title,
                    body = body,
                )
                onStatus(if (posted) "Sent to notification shade" else "Unable to post notification")
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission(context)) {
            onRequestNotificationPermission(dispatch)
        } else {
            dispatch(true)
        }
    }

    override fun postRealtimeNotification(
        title: String,
        body: String,
        channelId: String,
        extras: Map<String, String>,
    ) {
        if (!hasNotificationPermission(context)) return
        postLocalNotification(
            context = context,
            notificationId = notificationCounter.incrementAndGet(),
            channelId = channelId,
            title = title,
            body = body,
            extras = extras,
        )
    }

    private fun scheduleOrCancelReminders(config: NotificationSyncConfig) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // Schedule exact per-class weekly reminders + 7:00 AM "Classes Today" briefings when sessions exist.
        ClassScheduleReminderScheduler.sync(
            context = context,
            enabled = config.notifyClasses,
            sessions = config.classSessions,
        )

        val classIntent = PendingIntent.getBroadcast(
            context,
            301,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                putExtra(EXTRA_NOTIFICATION_ID, 301)
                putExtra(EXTRA_CHANNEL_ID, CHANNEL_CLASSES)
                putExtra(
                    EXTRA_TITLE,
                    "Up in 15 min · ${config.nextClassTitle ?: "Next session"}",
                )
                putExtra(
                    EXTRA_BODY,
                    listOfNotNull(config.nextClassStart, config.nextClassRoom)
                        .joinToString(" · ")
                        .ifEmpty { "Scheduled class begins soon." },
                )
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        if (config.notifyClasses && config.classSessions.isEmpty()) {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + AlarmManager.INTERVAL_HALF_DAY,
                AlarmManager.INTERVAL_DAY,
                classIntent,
            )
        } else {
            alarmManager.cancel(classIntent)
        }

        val dueIntent = PendingIntent.getBroadcast(
            context,
            302,
            Intent(context, KoAkademyReminderReceiver::class.java).apply {
                putExtra(EXTRA_NOTIFICATION_ID, 302)
                putExtra(EXTRA_CHANNEL_ID, CHANNEL_FINANCE)
                putExtra(
                    EXTRA_TITLE,
                    if (config.isFaculty) "KoAkademy Inbox Reminder" else "Tuition Due Reminder",
                )
                putExtra(
                    EXTRA_BODY,
                    if (config.isFaculty) {
                        "Check unread student messages and pending encoding deadlines."
                    } else {
                        "Remaining balance ${config.tuitionDue ?: "due soon"} — view Finance tab."
                    },
                )
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        if (config.notifyDues) {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + AlarmManager.INTERVAL_DAY,
                AlarmManager.INTERVAL_DAY,
                dueIntent,
            )
        } else {
            alarmManager.cancel(dueIntent)
        }
    }

    override suspend fun prepareInstitutionBranding(config: InstitutionBrandConfig): InstitutionBrandConfig {
        val logoBitmap = InstitutionIconStore.fetchAndCacheBitmap(context, config.iconUrl)
        val resolvedHex = config.primaryColorHex?.takeIf { it.isNotBlank() }
            ?: logoBitmap?.let { InstitutionIconStore.extractDominantBrandHex(it) }
        return if (resolvedHex != config.primaryColorHex) {
            config.copy(primaryColorHex = resolvedHex)
        } else {
            config
        }
    }

    override fun applyInstitutionAppIdentity(
        config: InstitutionBrandConfig,
        updateLauncherIcon: Boolean,
        onStatus: (String) -> Unit,
    ) {
        val brandColor = parseBrandColorInt(config.primaryColorHex)
        val cachedLogo = InstitutionIconStore.loadCachedBitmap(context, config.iconUrl)
        applyTaskDescriptionBitmap(config, brandColor, cachedLogo)

        if (cachedLogo == null && !config.iconUrl.isNullOrBlank()) {
            CoroutineScope(Dispatchers.Main).launch {
                val downloaded = InstitutionIconStore.fetchAndCacheBitmap(context, config.iconUrl)
                if (downloaded != null) {
                    applyTaskDescriptionBitmap(config, brandColor, downloaded)
                }
            }
        }

        if (!updateLauncherIcon) return

        val variant = switchLauncherIconAlias(config.primaryColorHex)
        broadcastWidgetRefresh()
        if (variant != null) {
            onStatus("Default set · ${variant.label} app icon & \"${config.name}\" title applied")
        } else {
            onStatus("Default set to \"${config.name}\"")
        }
    }

    private fun applyTaskDescriptionBitmap(
        config: InstitutionBrandConfig,
        brandColor: Int,
        logoBitmap: Bitmap?,
    ) {
        val act = activity
        val iconBitmap = renderInstitutionIconBitmap(config, brandColor, logoBitmap)
        if (act != null) {
            runCatching {
                @Suppress("DEPRECATION")
                val taskDescription = ActivityManager.TaskDescription(
                    config.name,
                    iconBitmap,
                    brandColor,
                )
                act.setTaskDescription(taskDescription)
            }.onFailure {
                runCatching {
                    val fallbackDesc = ActivityManager.TaskDescription.Builder()
                        .setLabel(config.name)
                        .setPrimaryColor(brandColor)
                        .build()
                    act.setTaskDescription(fallbackDesc)
                }
            }
        }
        updatePinnedCampusShortcuts(config, iconBitmap)
    }

    override fun pinInstitutionShortcut(
        config: InstitutionBrandConfig,
        onStatus: (String) -> Unit,
    ) {
        val shortcutManager = context.getSystemService(ShortcutManager::class.java)
        if (shortcutManager == null || !shortcutManager.isRequestPinShortcutSupported) {
            onStatus("Your launcher does not support pinned app icons.")
            return
        }

        val cached = InstitutionIconStore.loadCachedBitmap(context, config.iconUrl)
        if (cached != null || config.iconUrl.isNullOrBlank()) {
            dispatchPinShortcut(shortcutManager, config, cached, onStatus)
        } else {
            CoroutineScope(Dispatchers.Main).launch {
                val fetched = withContext(Dispatchers.IO) {
                    InstitutionIconStore.fetchAndCacheBitmap(context, config.iconUrl)
                }
                dispatchPinShortcut(shortcutManager, config, fetched, onStatus)
            }
        }
    }

    private fun dispatchPinShortcut(
        shortcutManager: ShortcutManager,
        config: InstitutionBrandConfig,
        logoBitmap: Bitmap?,
        onStatus: (String) -> Unit,
    ) {
        val brandColor = parseBrandColorInt(config.primaryColorHex)
        val bitmap = renderInstitutionIconBitmap(config, brandColor, logoBitmap)
        val safeId = config.name.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "campus" }
            .take(32)
        val fingerprint = "${config.name}|${config.primaryColorHex.orEmpty()}|${config.iconUrl.orEmpty()}"
            .hashCode()
            .toUInt()
            .toString(16)
            .padStart(8, '0')
        val shortcut = buildCampusShortcutInfo(
            shortcutId = "koakademy_campus_${safeId}_$fingerprint",
            config = config,
            iconBitmap = bitmap,
        )

        runCatching {
            shortcutManager.requestPinShortcut(shortcut, null)
        }.onSuccess { requested ->
            if (requested) {
                updatePinnedCampusShortcuts(config, bitmap)
                onStatus("Pin prompt opened for \"${config.name}\"")
            } else {
                onStatus("Launcher declined pinned icon request.")
            }
        }.onFailure {
            onStatus("Unable to pin Home screen icon on this launcher.")
        }
    }

    private fun updatePinnedCampusShortcuts(
        config: InstitutionBrandConfig,
        iconBitmap: Bitmap,
    ) {
        runCatching {
            val shortcutManager = context.getSystemService(ShortcutManager::class.java) ?: return
            val existingCampusShortcuts = shortcutManager.pinnedShortcuts.filter {
                it.id.startsWith("koakademy_campus_")
            }
            if (existingCampusShortcuts.isEmpty()) return
            val refreshed = existingCampusShortcuts.map { existing ->
                buildCampusShortcutInfo(
                    shortcutId = existing.id,
                    config = config,
                    iconBitmap = iconBitmap,
                )
            }
            shortcutManager.updateShortcuts(refreshed)
        }
    }

    private fun buildCampusShortcutInfo(
        shortcutId: String,
        config: InstitutionBrandConfig,
        iconBitmap: Bitmap,
    ): ShortcutInfo {
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName(context.packageName, "com.example.myapplication.MainActivity")
            addCategory(Intent.CATEGORY_LAUNCHER)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return ShortcutInfo.Builder(context, shortcutId)
            .setShortLabel(shortcutShortLabel(config.name))
            .setLongLabel(config.name)
            .setIcon(Icon.createWithAdaptiveBitmap(iconBitmap))
            .setIntent(launchIntent)
            .build()
    }

    private fun switchLauncherIconAlias(primaryHex: String?): LauncherIconVariant? {
        val pm = context.packageManager
        val targetVariant = matchLauncherIconVariant(primaryHex)
        val aliases = LauncherIconVariant.entries.associateWith { variant ->
            ComponentName(context.packageName, "com.example.myapplication.Launcher${variant.aliasSuffix}")
        }
        val targetComponent = aliases[targetVariant] ?: return null
        val targetRegistered = runCatching {
            @Suppress("DEPRECATION")
            pm.getActivityInfo(targetComponent, PackageManager.MATCH_DISABLED_COMPONENTS)
        }.isSuccess
        if (!targetRegistered) return null

        val alreadyMatched = aliases.all { (variant, component) ->
            val state = pm.getComponentEnabledSetting(component)
            if (variant == targetVariant) {
                state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                    (variant == LauncherIconVariant.Terracotta && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            } else {
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                    (variant != LauncherIconVariant.Terracotta && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            }
        }
        if (alreadyMatched) return targetVariant

        // Enable the new alias first so the app never temporarily disappears from the launcher.
        pm.setComponentEnabledSetting(
            targetComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        aliases.forEach { (variant, component) ->
            if (variant != targetVariant) {
                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
        return targetVariant
    }

    private fun broadcastWidgetRefresh() {
        runCatching {
            val widgetManager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context.packageName, "com.example.myapplication.widget.KoAkademyWidgetReceiver")
            val ids = widgetManager.getAppWidgetIds(provider)
            if (ids.isNotEmpty()) {
                val updateIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                    component = provider
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(updateIntent)
            }
        }
    }

    override fun openQrConnect(
        onLinkFound: (String) -> Unit,
        onInfo: (String) -> Unit,
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
        val parsed = clipText?.let(::parseConnectDeepLink)
        if (parsed != null) {
            onLinkFound(parsed)
            return
        }

        onLaunchCameraScanner(
            ActiveCameraScanSession(
                title = "Scan Portal QR",
                subtitle = "Point camera at your school's KoAkademy Connect QR code",
                onScanned = { result ->
                    val resolved = parseConnectDeepLink(result.rawValue) ?: result.rawValue.trim()
                    if (resolved.isNotEmpty()) {
                        onLinkFound(resolved)
                    } else {
                        onInfo("Unrecognized QR code. Try a KoAkademy Connect link.")
                    }
                },
                onInfo = onInfo,
            ),
        )
    }

    override fun scheduleBackgroundSync(
        enabled: Boolean,
        serverUrl: String?,
        ntfyServerUrl: String?,
        ntfyTopic: String?,
        onStatus: (String) -> Unit,
    ) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (!enabled) {
            scheduler.cancel(SYNC_JOB_ID)
            onStatus("Background portal polling paused")
            return
        }

        val extras = PersistableBundle().apply {
            putString(EXTRA_SYNC_BASE_URL, serverUrl.orEmpty())
            putString(EXTRA_SYNC_NTFY_SERVER, ntfyServerUrl.orEmpty())
            putString(EXTRA_SYNC_NTFY_TOPIC, ntfyTopic.orEmpty())
        }
        val jobInfo = JobInfo.Builder(
            SYNC_JOB_ID,
            ComponentName(context, KoAkademySyncJobService::class.java),
        )
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(30L * 60_000L)
            .setPersisted(true)
            .setExtras(extras)
            .build()

        val result = scheduler.schedule(jobInfo)
        if (result == JobScheduler.RESULT_SUCCESS) {
            val hasNtfy = buildNtfyPollUrl(ntfyServerUrl.orEmpty(), ntfyTopic.orEmpty()) != null
            onStatus(
                if (hasNtfy) {
                    "Stage 1 polling + Stage 2 ntfy sync scheduled (30 min)"
                } else {
                    "Stage 1 background polling scheduled (30 min)"
                },
            )
        } else {
            onStatus("Unable to schedule background sync job.")
        }
    }

    override suspend fun getPasskeyAssertion(requestOptionsJson: String): NativeCredentialResult {
        val act = activity ?: return NativeCredentialResult.Failure("No active window available for passkeys.")
        val pkg = currentAppPackageName()
        val sha = currentAppSigningSha256()
        return try {
            val request = GetCredentialRequest(listOf(GetPublicKeyCredentialOption(requestOptionsJson)))
            val credential = CredentialManager.create(act).getCredential(act, request).credential
            if (credential is PublicKeyCredential) {
                NativeCredentialResult.Success(credential.authenticationResponseJson)
            } else {
                NativeCredentialResult.Failure("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            val msg = e.message.orEmpty()
            val looksLikeSetupError = msg.contains("28436") ||
                msg.contains("28444") ||
                msg.contains("cannot be validated", ignoreCase = true) ||
                msg.contains("assetlinks", ignoreCase = true)
            if (looksLikeSetupError) {
                NativeCredentialResult.Failure(
                    classifyPasskeyError(rawMessage = msg, isCreate = false, appPackage = pkg, appSha256 = sha),
                )
            } else {
                NativeCredentialResult.Cancelled
            }
        } catch (_: NoCredentialException) {
            NativeCredentialResult.Unavailable(
                "No saved passkey was found on this device for this campus. Sign in with your password or add a passkey in Profile → Security → Passkeys.",
            )
        } catch (e: GetCredentialProviderConfigurationException) {
            NativeCredentialResult.Unavailable(
                classifyPasskeyError(rawMessage = e.message ?: "provider unavailable", isCreate = false, appPackage = pkg, appSha256 = sha),
            )
        } catch (e: GetPublicKeyCredentialDomException) {
            NativeCredentialResult.Failure(
                classifyPasskeyError(
                    rawMessage = e.message,
                    domErrorType = e.domError.type,
                    isCreate = false,
                    appPackage = pkg,
                    appSha256 = sha,
                ),
            )
        } catch (e: GetCredentialException) {
            NativeCredentialResult.Failure(
                classifyPasskeyError(rawMessage = e.message, isCreate = false, appPackage = pkg, appSha256 = sha),
            )
        }
    }

    override suspend fun createPasskey(creationOptionsJson: String): NativeCredentialResult {
        val act = activity ?: return NativeCredentialResult.Failure("No active window available for passkeys.")
        val pkg = currentAppPackageName()
        val sha = currentAppSigningSha256()
        return try {
            val request = CreatePublicKeyCredentialRequest(requestJson = creationOptionsJson)
            val response = CredentialManager.create(act).createCredential(act, request)
            if (response is CreatePublicKeyCredentialResponse) {
                NativeCredentialResult.Success(response.registrationResponseJson)
            } else {
                NativeCredentialResult.Failure("Unexpected passkey registration response.")
            }
        } catch (_: CreateCredentialCancellationException) {
            NativeCredentialResult.Cancelled
        } catch (_: CreateCredentialNoCreateOptionException) {
            NativeCredentialResult.Unavailable(
                "No passkey manager is active on this device. Enable Google Password Manager or another passkey provider in Android Settings → Passwords, passkeys & accounts.",
            )
        } catch (e: CreateCredentialProviderConfigurationException) {
            NativeCredentialResult.Unavailable(
                classifyPasskeyError(rawMessage = e.message ?: "provider unavailable", isCreate = true, appPackage = pkg, appSha256 = sha),
            )
        } catch (e: CreatePublicKeyCredentialDomException) {
            NativeCredentialResult.Failure(
                classifyPasskeyError(
                    rawMessage = e.message,
                    domErrorType = e.domError.type,
                    isCreate = true,
                    appPackage = pkg,
                    appSha256 = sha,
                ),
            )
        } catch (e: CreateCredentialException) {
            NativeCredentialResult.Failure(
                classifyPasskeyError(rawMessage = e.message, isCreate = true, appPackage = pkg, appSha256 = sha),
            )
        }
    }

    override fun openExternalAuthUrl(url: String, toolbarColorArgb: Int?) {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return
        val isDark = (context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val extras = android.os.Bundle().apply {
            putBinder("android.support.customtabs.extra.SESSION", null)
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            putExtras(extras)
            putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1)
            putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true)
            putExtra("android.support.customtabs.extra.SHARE_MENU_ITEM", false)
            putExtra("androidx.browser.customtabs.extra.SHARE_STATE", 2) // SHARE_STATE_OFF
            putExtra("androidx.browser.customtabs.extra.COLOR_SCHEME", if (isDark) 2 else 1)
            if (toolbarColorArgb != null) {
                putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", toolbarColorArgb)
                putExtra("androidx.browser.customtabs.extra.NAVIGATION_BAR_COLOR", toolbarColorArgb)
            }
        }
        startSafely(intent)
    }

    override fun openExternalUri(uri: String): Boolean {
        val parsed = runCatching { Uri.parse(uri.trim()) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase().orEmpty()
        if (scheme != "otpauth" && scheme != "https" && scheme != "http") return false
        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
            if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            val act = activity
            if (act != null) {
                act.startActivity(intent)
            } else {
                context.startActivity(intent)
            }
            true
        }.getOrDefault(false)
    }

    override fun decodeBase64Image(dataUri: String): ImageBitmap? = runCatching {
        val cleaned = dataUri.trim()
        val payload = if (cleaned.contains(",")) cleaned.substringAfter(",") else cleaned
        if (payload.isBlank()) return null
        val bytes = Base64.decode(payload, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()

    override suspend fun getGoogleIdToken(
        serverClientId: String,
        nonce: String?,
    ): NativeCredentialResult {
        val act = activity ?: return NativeCredentialResult.Failure("No active window available for Google sign-in.")
        return runCredentialRequest {
            val builder = GetSignInWithGoogleOption.Builder(serverClientId)
            nonce?.trim()?.takeIf { it.isNotEmpty() }?.let { rawNonce ->
                val hashed = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(rawNonce.toByteArray(Charsets.UTF_8))
                    .joinToString("") { b -> "%02x".format(b) }
                builder.setNonce(hashed)
            }
            val request = GetCredentialRequest(listOf(builder.build()))
            val credential = CredentialManager.create(act).getCredential(act, request).credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                NativeCredentialResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                NativeCredentialResult.Failure("Unexpected credential type returned.")
            }
        }
    }

    private suspend fun runCredentialRequest(
        block: suspend () -> NativeCredentialResult,
    ): NativeCredentialResult = try {
        block()
    } catch (e: GetCredentialCancellationException) {
        val msg = e.message.orEmpty()
        val looksLikeSetupError = msg.contains("28444") ||
            msg.contains("developer", ignoreCase = true) ||
            msg.contains("console", ignoreCase = true) ||
            msg.contains("not set up", ignoreCase = true) ||
            msg.contains("reauth", ignoreCase = true) ||
            msg.contains("[16]") ||
            msg.contains("[10]")
        if (looksLikeSetupError) {
            NativeCredentialResult.Failure(msg.ifBlank { "Google Credential Manager is not configured for this app." })
        } else {
            NativeCredentialResult.Cancelled
        }
    } catch (_: NoCredentialException) {
        NativeCredentialResult.Unavailable(
            "No saved credential was found on this device. Add one from your account settings on the web portal first.",
        )
    } catch (e: GetCredentialException) {
        NativeCredentialResult.Failure(e.message?.takeIf { it.isNotBlank() } ?: "Credential request failed.")
    } catch (e: GoogleIdTokenParsingException) {
        NativeCredentialResult.Failure(e.message ?: "Couldn't read the Google credential.")
    }

    override suspend fun httpGetText(url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "KoAkademyMobile-Updater")
            }
            try {
                if (conn.responseCode == 200) conn.inputStream.bufferedReader().use { it.readText() } else null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    override suspend fun downloadUpdateApk(
        url: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): String? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val part = File(dir, "update.apk.part")
        val target = File(dir, "update.apk")
        runCatching {
            var currentUrl = url
            var conn: java.net.HttpURLConnection? = null
            for (hop in 0 until 6) {
                if (!currentUrl.startsWith("https://", ignoreCase = true)) {
                    return@runCatching null
                }
                val c = (java.net.URL(currentUrl).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "KoAkademyMobile-Updater")
                }
                val code = c.responseCode
                if (code in 301..303 || code == 307 || code == 308) {
                    val loc = c.getHeaderField("Location")
                    c.disconnect()
                    if (loc.isNullOrBlank()) return@runCatching null
                    currentUrl = java.net.URL(java.net.URL(currentUrl), loc).toString()
                    continue
                }
                conn = c
                break
            }
            val activeConn = conn ?: return@runCatching null
            try {
                if (activeConn.responseCode != 200) return@runCatching null
                val total = activeConn.contentLengthLong
                var done = 0L
                var lastReport = 0L
                activeConn.inputStream.use { input ->
                    FileOutputStream(part).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            kotlin.coroutines.coroutineContext.ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            done += n
                            if (done - lastReport >= 128 * 1024 || done == total) {
                                lastReport = done
                                onProgress(done, total)
                            }
                        }
                    }
                }
                if (total > 0 && done != total) return@runCatching null
                onProgress(done, if (total > 0) total else done)
                if (!part.renameTo(target)) return@runCatching null
                // Verify the downloaded file is a valid Android APK package.
                // Compatibility (same vs changed applicationId, signing key, versionCode) is classified
                // by inspectDownloadedUpdateApk() so credential changes get a guided migration flow.
                val archive = AndroidUpdateInspector.getArchivePackageInfo(context, target.absolutePath, 0)
                if (archive == null || archive.packageName.isNullOrBlank()) {
                    target.delete()
                    return@runCatching null
                }
                target.absolutePath
            } finally {
                activeConn.disconnect()
            }
        }.getOrElse { error ->
            part.delete()
            if (error is kotlinx.coroutines.CancellationException) throw error
            null
        }
    }

    override fun currentAppPackageName(): String = context.packageName

    override fun currentAppSigningSha256(): String =
        AndroidAppIdentity.signingSha256.ifBlank { AndroidUpdateInspector.extractInstalledSigningSha256(context) }

    override fun currentDeviceModel(): String = AndroidAppIdentity.deviceModel.ifBlank { "Android" }

    override fun inspectDownloadedUpdateApk(path: String): UpdateApkInspection =
        AndroidUpdateInspector.inspectApkFile(context, path)

    override fun installUpdateApk(
        path: String,
        allowDifferentPackage: Boolean,
        onStatus: (String) -> Unit,
    ) {
        when (val inspection = inspectDownloadedUpdateApk(path)) {
            is UpdateApkInspection.Invalid -> {
                onStatus(inspection.reason)
                return
            }

            is UpdateApkInspection.SigningKeyMismatch -> {
                onStatus(
                    "This release is signed with a different publisher key. Save the APK to Downloads, uninstall this build once, then install the saved APK.",
                )
                return
            }

            is UpdateApkInspection.VersionDowngrade -> {
                onStatus(
                    "This release has a lower Android version code (${inspection.newVersionCode}) than the installed build (${inspection.currentVersionCode}). Uninstall this build first, then install the saved APK.",
                )
                return
            }

            is UpdateApkInspection.PackageIdChanged -> {
                if (!allowDifferentPackage) {
                    onStatus(
                        "This release uses a new app ID (${inspection.newPackageName}). Confirm the side-by-side migration step to install it.",
                    )
                    return
                }
            }

            is UpdateApkInspection.Compatible -> Unit
        }

        val file = File(path)
        if (!context.packageManager.canRequestPackageInstalls()) {
            onStatus("Allow \"Install unknown apps\" for this app in Settings, then return and tap Install.")
            startSafely(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
            )
            return
        }
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (!startSafelyWithResult(intent)) {
                onStatus("Could not launch Android's package installer on this device.")
            }
        }.onFailure { onStatus("Could not open the Android package installer: ${it.message}") }
    }

    override suspend fun saveUpdateApkToDownloads(
        path: String,
        suggestedFileName: String,
    ): String? = AndroidUpdateInspector.exportApkToDownloads(context, path, suggestedFileName)

    override fun openDownloadsFolder(): Boolean {
        val primary = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafelyWithResult(primary)) return true

        val fallback = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                Uri.parse("content://com.android.externalstorage.documents/document/primary:Download"),
                "vnd.android.document/directory",
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafelyWithResult(fallback)
    }

    override fun requestUninstallCurrentApp(onStatus: (String) -> Unit) {
        val deleteIntent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${context.packageName}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafelyWithResult(deleteIntent)) {
            onStatus("Confirm uninstall in Android's dialog, then install the update APK from your Downloads folder.")
            return
        }
        val settingsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafelyWithResult(settingsIntent)) {
            onStatus("Opened App Info — tap Uninstall, then open the update APK from your Downloads folder.")
        } else {
            onStatus("Uninstall this app from Android Settings → Apps, then install the update APK from Downloads.")
        }
    }

    override fun isPackageInstalled(packageName: String): Boolean =
        AndroidUpdateInspector.isPackageInstalled(context, packageName)

    override fun launchInstalledPackage(packageName: String): Boolean {
        val clean = packageName.trim()
        if (clean.isEmpty()) return false
        val launchIntent = runCatching {
            context.packageManager.getLaunchIntentForPackage(clean)
        }.getOrNull() ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return startSafelyWithResult(launchIntent)
    }

    override fun performHapticFeedback(pattern: HapticPattern) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            val effect = when (pattern) {
                HapticPattern.Success -> VibrationEffect.createWaveform(longArrayOf(0, 35, 65, 55), intArrayOf(0, 180, 0, 230), -1)
                HapticPattern.Warning -> VibrationEffect.createWaveform(longArrayOf(0, 90, 70, 90), intArrayOf(0, 210, 0, 210), -1)
                HapticPattern.Error -> VibrationEffect.createWaveform(longArrayOf(0, 140, 60, 140, 60, 180), intArrayOf(0, 255, 0, 255, 0, 255), -1)
                HapticPattern.Tick -> VibrationEffect.createOneShot(20, 120)
            }
            vibrator.vibrate(effect)
        }
    }

    override fun toggleFlashlight(enabled: Boolean, onStatus: (String) -> Unit): Boolean {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        if (manager == null) {
            onStatus("Camera flash hardware is unavailable on this device.")
            return false
        }
        return runCatching {
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) {
                onStatus("No flashlight LED detected on this device.")
                return@runCatching false
            }
            manager.setTorchMode(cameraId, enabled)
            onStatus(if (enabled) "Campus flashlight ON" else "Campus flashlight OFF")
            enabled
        }.getOrElse { err ->
            onStatus("Flashlight unavailable: ${err.message ?: "hardware busy"}")
            false
        }
    }

    override fun captureVoiceInput(
        prompt: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        onLaunchVoiceInput(intent, onResult, onError)
    }

    override fun capturePhotoEvidence(
        onCaptured: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        runCatching {
            val dir = File(context.cacheDir, "evidence").apply { mkdirs() }
            val photoFile = File(dir, "incident_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            onLaunchPhotoCapture(uri, photoFile.absolutePath, onCaptured, onError)
        }.onFailure { err ->
            onError("Could not prepare camera file: ${err.message ?: "storage error"}")
        }
    }

    override fun scanStudentCode(
        title: String,
        subtitle: String,
        onScanned: (CameraScanResult) -> Unit,
        onInfo: (String) -> Unit,
    ) {
        onLaunchCameraScanner(
            ActiveCameraScanSession(
                title = title,
                subtitle = subtitle,
                onScanned = { result ->
                    performHapticFeedback(HapticPattern.Tick)
                    onScanned(result)
                },
                onInfo = onInfo,
            ),
        )
    }

    override fun scanStudentQr(
        onScanned: (String) -> Unit,
        onInfo: (String) -> Unit,
    ) {
        scanStudentCode(
            title = "Scan Student ID",
            subtitle = "Align student QR code or ID barcode inside the frame",
            onScanned = { result -> onScanned(result.rawValue) },
            onInfo = onInfo,
        )
    }

    override suspend fun testNtfyPoll(
        ntfyServerUrl: String,
        ntfyTopic: String,
        onStatus: (String) -> Unit,
    ) {
        val pollUrl = buildNtfyPollUrl(ntfyServerUrl, ntfyTopic)
        if (pollUrl == null) {
            onStatus("Enter a valid ntfy server URL and topic name first.")
            return
        }
        val messages = withContext(Dispatchers.IO) { pollNtfyJsonLines(pollUrl) }
        if (messages.isEmpty()) {
            onStatus("Reached $pollUrl — no recent unread notices in topic.")
        } else {
            val latest = messages.last()
            postLocalNotification(
                context = context,
                notificationId = notificationCounter.incrementAndGet(),
                channelId = CHANNEL_ACADEMIC,
                title = latest.title,
                body = latest.body,
            )
            onStatus("Delivered \"${latest.title}\" from self-hosted ntfy topic.")
        }
    }
}

private fun shortcutShortLabel(name: String, maxChars: Int = 24): String {
    val clean = name.trim().ifEmpty { "KoAkademy" }
    if (clean.length <= maxChars) return clean
    val boundary = clean.lastIndexOf(' ', maxChars - 1)
    return if (boundary >= 8) clean.substring(0, boundary).trimEnd(',', '.') else clean.take(maxChars)
}

private fun parseBrandColorInt(hex: String?): Int {
    if (hex.isNullOrBlank()) return Color.rgb(156, 65, 40)
    return runCatching {
        val normalized = if (hex.startsWith("#")) hex else "#$hex"
        Color.parseColor(normalized)
    }.getOrDefault(Color.rgb(156, 65, 40))
}

/**
 * Renders an adaptive-safe school crest bitmap using the downloaded [logoBitmap] when available,
 * or the school's uppercase [InstitutionBrandConfig.shortCode] monogram otherwise.
 */
private fun renderInstitutionIconBitmap(
    config: InstitutionBrandConfig,
    brandColor: Int,
    logoBitmap: Bitmap? = null,
    sizePx: Int = 432,
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fillPaint.color = brandColor
    canvas.drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), fillPaint)

    val center = sizePx / 2f
    if (logoBitmap != null && logoBitmap.width > 0 && logoBitmap.height > 0) {
        // White medallion inside Android's 66/108 adaptive safe zone keeps any transparent crest legible.
        val badgeRadius = sizePx * 0.27f
        fillPaint.color = Color.WHITE
        canvas.drawCircle(center, center, badgeRadius, fillPaint)

        val maxSide = badgeRadius * 1.48f
        val aspect = logoBitmap.width.toFloat() / logoBitmap.height.toFloat()
        val drawW = if (aspect >= 1f) maxSide else maxSide * aspect
        val drawH = if (aspect >= 1f) maxSide / aspect else maxSide
        val dst = RectF(
            center - drawW / 2f,
            center - drawH / 2f,
            center + drawW / 2f,
            center + drawH / 2f,
        )
        canvas.drawBitmap(logoBitmap, null, dst, fillPaint)
        return bitmap
    }

    // Fallback: subtle translucent ring + crisp monogram.
    fillPaint.color = Color.argb(38, 255, 255, 255)
    canvas.drawCircle(center, center, sizePx * 0.255f, fillPaint)

    val label = config.shortCode.ifBlank { "K" }.take(3).uppercase()
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        textSize = when (label.length) {
            1 -> sizePx * 0.28f
            2 -> sizePx * 0.23f
            else -> sizePx * 0.175f
        }
    }
    val baseline = center - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(label, center, baseline, textPaint)
    return bitmap
}

private fun renderA4Pdf(spec: PdfDocumentSpec, outputFile: File) {
    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f
    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
    val page = document.startPage(pageInfo)
    val canvas = page.canvas

    val brandColor = Color.rgb(156, 65, 40)
    val softSurface = Color.rgb(248, 242, 238)
    val inkDark = Color.rgb(32, 26, 24)
    val inkMuted = Color.rgb(104, 92, 88)
    val dividerColor = Color.rgb(220, 210, 206)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Header band
    fillPaint.color = brandColor
    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 124f, fillPaint)

    textPaint.color = Color.WHITE
    textPaint.textSize = 10f
    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    canvas.drawText("KOAKADEMY · ${spec.eyebrow}", margin, 42f, textPaint)

    textPaint.textSize = 22f
    canvas.drawText(spec.title, margin, 74f, textPaint)

    textPaint.textSize = 11f
    textPaint.typeface = Typeface.DEFAULT
    textPaint.alpha = 220
    canvas.drawText(spec.subtitle, margin, 98f, textPaint)
    textPaint.alpha = 255

    // Meta row + highlight summary box
    var y = 156f
    textPaint.color = inkMuted
    textPaint.textSize = 9.5f
    canvas.drawText(spec.metaLeftLabel.uppercase(), margin, y, textPaint)
    canvas.drawText(spec.metaRightLabel.uppercase(), pageWidth / 2f + 10f, y, textPaint)

    y += 16f
    textPaint.color = inkDark
    textPaint.textSize = 11.5f
    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    canvas.drawText(spec.metaLeftValue, margin, y, textPaint)
    canvas.drawText(spec.metaRightValue, pageWidth / 2f + 10f, y, textPaint)

    y += 24f
    fillPaint.color = softSurface
    canvas.drawRoundRect(margin, y, pageWidth - margin, y + 54f, 10f, 10f, fillPaint)

    textPaint.typeface = Typeface.DEFAULT
    textPaint.color = inkMuted
    textPaint.textSize = 9.5f
    canvas.drawText(spec.highlightLabel, margin + 16f, y + 20f, textPaint)

    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textPaint.color = brandColor
    textPaint.textSize = 16f
    canvas.drawText(spec.highlightValue, margin + 16f, y + 41f, textPaint)

    // Table header
    y += 84f
    val col1X = margin
    val col2X = pageWidth - margin - 170f
    val col3X = pageWidth - margin
    textPaint.color = inkMuted
    textPaint.textSize = 9.5f
    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    canvas.drawText(spec.columnLeftTitle.uppercase(), col1X, y, textPaint)
    canvas.drawText(spec.columnMiddleTitle.uppercase(), col2X, y, textPaint)
    textPaint.textAlign = Paint.Align.RIGHT
    canvas.drawText(spec.columnRightTitle.uppercase(), col3X, y, textPaint)
    textPaint.textAlign = Paint.Align.LEFT

    y += 10f
    fillPaint.color = dividerColor
    canvas.drawLine(margin, y, pageWidth - margin, y, fillPaint)

    // Rows
    y += 22f
    spec.rows.forEach { row ->
        if (y > pageHeight - 100f) return@forEach
        textPaint.typeface = Typeface.DEFAULT
        textPaint.color = inkDark
        textPaint.textSize = 10.5f
        val clippedLabel = if (row.label.length > 44) row.label.take(43) + "…" else row.label
        canvas.drawText(clippedLabel, col1X, y, textPaint)

        textPaint.color = inkMuted
        canvas.drawText(row.detail, col2X, y, textPaint)

        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.color = inkDark
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(row.value, col3X, y, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        y += 12f
        fillPaint.color = dividerColor
        fillPaint.alpha = 130
        canvas.drawLine(margin, y, pageWidth - margin, y, fillPaint)
        fillPaint.alpha = 255
        y += 20f
    }

    // Footer
    fillPaint.color = dividerColor
    canvas.drawLine(margin, pageHeight - 64f, pageWidth - margin, pageHeight - 64f, fillPaint)
    textPaint.typeface = Typeface.DEFAULT
    textPaint.color = inkMuted
    textPaint.textSize = 8.5f
    val line1 = spec.footerNote.take(88)
    val line2 = spec.footerNote.drop(88)
    canvas.drawText(line1, margin, pageHeight - 46f, textPaint)
    if (line2.isNotEmpty()) {
        canvas.drawText(line2, margin, pageHeight - 33f, textPaint)
    }

    document.finishPage(page)
    FileOutputStream(outputFile).use { stream ->
        document.writeTo(stream)
    }
    document.close()
}

@Composable
actual fun rememberPlatformActions(): PlatformActions {
    val context = LocalContext.current
    var pendingPermissionCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    var pendingCalendarPermissionCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    var pendingLocalNetworkPermissionCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    var pendingCredentialCallbacks by remember { mutableStateOf<Pair<() -> Unit, (String) -> Unit>?>(null) }
    var pendingVoiceCallbacks by remember { mutableStateOf<Pair<(String) -> Unit, (String) -> Unit>?>(null) }
    var pendingPhotoCallbacks by remember { mutableStateOf<Triple<String, (String) -> Unit, (String) -> Unit>?>(null) }
    var activeScanSession by remember { mutableStateOf<ActiveCameraScanSession?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        pendingPermissionCallback?.invoke(granted)
        pendingPermissionCallback = null
    }

    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        pendingLocalNetworkPermissionCallback?.invoke(granted)
        pendingLocalNetworkPermissionCallback = null
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val allGranted = grants[Manifest.permission.READ_CALENDAR] == true &&
            grants[Manifest.permission.WRITE_CALENDAR] == true
        pendingCalendarPermissionCallback?.invoke(allGranted)
        pendingCalendarPermissionCallback = null
    }

    val credentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val callbacks = pendingCredentialCallbacks
        pendingCredentialCallbacks = null
        if (callbacks != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                callbacks.first.invoke()
            } else {
                callbacks.second.invoke("Unlock cancelled")
            }
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val callbacks = pendingVoiceCallbacks
        pendingVoiceCallbacks = null
        if (callbacks != null) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
            if (result.resultCode == Activity.RESULT_OK && !spoken.isNullOrEmpty()) {
                callbacks.first.invoke(spoken)
            } else {
                callbacks.second.invoke("Voice dictation cancelled.")
            }
        }
    }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val pending = pendingPhotoCallbacks
        pendingPhotoCallbacks = null
        if (pending != null) {
            if (success) {
                pending.second.invoke(pending.first)
            } else {
                pending.third.invoke("Photo capture cancelled.")
            }
        }
    }

    activeScanSession?.let { session ->
        KoCameraBarcodeScannerDialog(
            session = session,
            onDismiss = { activeScanSession = null },
        )
    }

    return remember(context, permissionLauncher, localNetworkPermissionLauncher, calendarPermissionLauncher, credentialLauncher, voiceLauncher, photoLauncher) {
        AndroidPlatformActions(
            context = context,
            onRequestNotificationPermission = { callback ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pendingPermissionCallback = callback
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    callback(true)
                }
            },
            onRequestCalendarPermission = { callback ->
                pendingCalendarPermissionCallback = callback
                calendarPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_CALENDAR,
                        Manifest.permission.WRITE_CALENDAR,
                    ),
                )
            },
            onRequestLocalNetworkPermission = { callback ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
                    pendingLocalNetworkPermissionCallback = callback
                    localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
                } else {
                    callback(true)
                }
            },
            onRequestDeviceCredentialConfirm = { intent, onSuccess, onError ->
                pendingCredentialCallbacks = onSuccess to onError
                runCatching { credentialLauncher.launch(intent) }
                    .onFailure {
                        pendingCredentialCallbacks = null
                        onError("Unable to open device lock screen.")
                    }
            },
            onLaunchVoiceInput = { intent, onResult, onError ->
                pendingVoiceCallbacks = onResult to onError
                runCatching { voiceLauncher.launch(intent) }
                    .onFailure {
                        pendingVoiceCallbacks = null
                        onError("No speech recognition engine found on this device.")
                    }
            },
            onLaunchPhotoCapture = { uri, path, onCaptured, onError ->
                pendingPhotoCallbacks = Triple(path, onCaptured, onError)
                runCatching { photoLauncher.launch(uri) }
                    .onFailure {
                        pendingPhotoCallbacks = null
                        onError("No camera app available to capture evidence.")
                    }
            },
            onLaunchCameraScanner = { session ->
                activeScanSession = session
            },
        )
    }
}

/**
 * Android-native APK inspection, MediaStore Downloads export, and sibling package detection helpers
 * used by [AndroidPlatformActions] and verified directly in Android instrumentation tests.
 */
object AndroidUpdateInspector {
    internal fun getInstalledPackageInfo(context: Context, packageName: String, flags: Int): PackageInfo? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                packageName,
                PackageManager.PackageInfoFlags.of(flags.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, flags)
        }
    }.getOrNull()

    internal fun getArchivePackageInfo(context: Context, path: String, flags: Int): PackageInfo? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageArchiveInfo(
                path,
                PackageManager.PackageInfoFlags.of(flags.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(path, flags)
        }
    }.getOrNull()

    private fun extractSigningFingerprints(info: PackageInfo?): Set<String> {
        val signingInfo = info?.signingInfo ?: return emptySet()
        val signers = buildList {
            signingInfo.apkContentsSigners?.let { addAll(it) }
            if (!signingInfo.hasMultipleSigners()) {
                signingInfo.signingCertificateHistory?.let { addAll(it) }
            }
        }
        return signers.map { it.toCharsString() }.filter { it.isNotBlank() }.toSet()
    }

    fun extractInstalledSigningSha256(context: Context): String = runCatching {
        val info = getInstalledPackageInfo(context, context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: return@runCatching ""
        val signingInfo = info.signingInfo ?: return@runCatching ""
        val signer = signingInfo.apkContentsSigners?.firstOrNull()
            ?: signingInfo.signingCertificateHistory?.firstOrNull()
            ?: return@runCatching ""
        val digest = MessageDigest.getInstance("SHA-256").digest(signer.toByteArray())
        formatSha256Fingerprint(digest)
    }.getOrDefault("")

    fun inspectApkFile(context: Context, path: String): UpdateApkInspection {
        val file = File(path)
        if (!file.exists() || !file.isFile) {
            return UpdateApkInspection.Invalid("The downloaded update file is missing. Please download it again.")
        }
        val archiveInfo = getArchivePackageInfo(context, file.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: getArchivePackageInfo(context, file.absolutePath, 0)
            ?: return UpdateApkInspection.Invalid("The downloaded file isn't a valid Android APK package.")

        val archivePackage = archiveInfo.packageName?.trim().orEmpty()
        if (archivePackage.isEmpty()) {
            return UpdateApkInspection.Invalid("The downloaded APK doesn't declare an Android package ID.")
        }
        val archiveVersionName = archiveInfo.versionName?.trim().orEmpty()
        val archiveVersionCode = archiveInfo.longVersionCode
        val archiveAppLabel = runCatching {
            val appInfo = archiveInfo.applicationInfo ?: return@runCatching ""
            appInfo.sourceDir = file.absolutePath
            appInfo.publicSourceDir = file.absolutePath
            context.packageManager.getApplicationLabel(appInfo)?.toString()?.trim().orEmpty()
        }.getOrDefault("").ifBlank { archivePackage }

        val installedInfo = getInstalledPackageInfo(context, context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: getInstalledPackageInfo(context, context.packageName, 0)
        val installedSigs = extractSigningFingerprints(installedInfo)
        val archiveSigs = extractSigningFingerprints(archiveInfo)
        val keysMismatch = installedSigs.isNotEmpty() &&
            archiveSigs.isNotEmpty() &&
            installedSigs.intersect(archiveSigs).isEmpty()

        if (archivePackage != context.packageName) {
            return UpdateApkInspection.PackageIdChanged(
                path = file.absolutePath,
                currentPackageName = context.packageName,
                newPackageName = archivePackage,
                newAppLabel = archiveAppLabel,
                newVersionName = archiveVersionName,
                sameSigningKey = !keysMismatch,
            )
        }

        if (keysMismatch) {
            return UpdateApkInspection.SigningKeyMismatch(
                path = file.absolutePath,
                packageName = archivePackage,
                newVersionName = archiveVersionName,
            )
        }

        val installedVersionCode = installedInfo?.longVersionCode ?: 0L
        if (installedVersionCode > 0L && archiveVersionCode in 1L until installedVersionCode) {
            return UpdateApkInspection.VersionDowngrade(
                path = file.absolutePath,
                packageName = archivePackage,
                currentVersionCode = installedVersionCode,
                newVersionCode = archiveVersionCode,
                newVersionName = archiveVersionName,
            )
        }

        return UpdateApkInspection.Compatible(
            path = file.absolutePath,
            packageName = archivePackage,
            versionName = archiveVersionName,
            versionCode = archiveVersionCode,
        )
    }

    suspend fun exportApkToDownloads(
        context: Context,
        path: String,
        suggestedFileName: String,
    ): String? = withContext(Dispatchers.IO) {
        val source = File(path)
        if (!source.exists() || !source.isFile) return@withContext null

        val cleanName = suggestedFileName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]+"), "-")
            .trim('-', '.')
            .replace(Regex("-+(\\.apk)$", RegexOption.IGNORE_CASE), "$1")
            .ifBlank { "KoAkademy-update.apk" }
            .let { if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk" }

        runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, cleanName)
                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return@runCatching null
            try {
                resolver.openOutputStream(uri)?.use { output ->
                    FileInputStream(source).use { input ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                } ?: error("Couldn't open Downloads output stream")

                val readyValues = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(uri, readyValues, null, null)

                val actualName = runCatching {
                    resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: cleanName

                "Downloads/$actualName"
            } catch (t: Throwable) {
                runCatching { resolver.delete(uri, null, null) }
                throw t
            }
        }.getOrNull()
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        val clean = packageName.trim()
        if (clean.isEmpty()) return false
        return getInstalledPackageInfo(context, clean, 0) != null ||
            runCatching { context.packageManager.getLaunchIntentForPackage(clean) != null }.getOrDefault(false)
    }
}

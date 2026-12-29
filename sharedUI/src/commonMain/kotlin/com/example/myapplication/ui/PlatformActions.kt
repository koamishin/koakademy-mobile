package com.example.myapplication.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.isLocalNetworkUrl
import com.example.myapplication.ui.portal.RecurringClassSeries
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

data class CalendarEventSpec(
    val title: String,
    val location: String,
    val description: String,
    val day: ClassDay,
    val startMinutes: Int,
    val endMinutes: Int,
    val rrule: String? = null,
)

/** One-shot LMS assignment/activity/quiz deadline event synced into device calendar or `.ics`. */
data class CalendarDeadlineEventSpec(
    val eventKey: String,
    val title: String,
    val courseCode: String,
    val description: String = "",
    val dueAtIso: String,
    val totalPoints: Int? = null,
    val postTypeLabel: String = "Assignment",
)

/** Appends one-shot deadline VEVENT entries to an existing `.ics` calendar string. */
fun appendDeadlineEventsToIcs(
    icsContent: String,
    deadlines: List<CalendarDeadlineEventSpec>,
    reminderMinutes: Int = 15,
): String {
    if (deadlines.isEmpty()) return icsContent
    val extraEvents = buildString {
        deadlines.forEach { dl ->
            val dtCompact = formatIcsDateTimeUtcOrLocal(dl.dueAtIso) ?: return@forEach
            val summary = "[${dl.courseCode}] ${dl.title} (${dl.postTypeLabel} due)"
            val desc = buildString {
                append("${dl.postTypeLabel} due for ${dl.courseCode}")
                dl.totalPoints?.let { append(" · $it pts") }
                if (dl.description.isNotBlank()) {
                    append("\\n").append(dl.description.replace("\n", "\\n"))
                }
            }
            append("BEGIN:VEVENT\r\n")
            append("UID:deadline-${dl.eventKey}@koakademy.local\r\n")
            append("DTSTART:$dtCompact\r\n")
            append("DTEND:$dtCompact\r\n")
            append("SUMMARY:$summary\r\n")
            append("DESCRIPTION:$desc\r\n")
            if (reminderMinutes > 0) {
                append("BEGIN:VALARM\r\n")
                append("TRIGGER:-PT${reminderMinutes}M\r\n")
                append("ACTION:DISPLAY\r\n")
                append("DESCRIPTION:$summary\r\n")
                append("END:VALARM\r\n")
            }
            append("END:VEVENT\r\n")
        }
    }
    if (extraEvents.isEmpty()) return icsContent
    val marker = "END:VCALENDAR"
    val idx = icsContent.lastIndexOf(marker)
    return if (idx >= 0) {
        icsContent.substring(0, idx) + extraEvents + icsContent.substring(idx)
    } else {
        icsContent + extraEvents
    }
}

private fun formatIcsDateTimeUtcOrLocal(rawIso: String): String? {
    val clean = rawIso.trim()
    if (clean.length < 10) return null
    val dateDigits = clean.substring(0, 10).replace("-", "")
    if (dateDigits.length != 8 || !dateDigits.all(Char::isDigit)) return null
    val timePart = clean.drop(10).trimStart('T', ' ')
    val hh = timePart.take(2).toIntOrNull()?.coerceIn(0, 23) ?: 23
    val mm = if (timePart.length >= 5 && timePart[2] == ':') {
        timePart.substring(3, 5).toIntOrNull()?.coerceIn(0, 59) ?: 59
    } else {
        59
    }
    return "${dateDigits}T${hh.toString().padStart(2, '0')}${mm.toString().padStart(2, '0')}00"
}

/** Writable calendar discovered on the device (Google Calendar, Samsung/system primary, or local). */
data class DeviceCalendarAccount(
    val id: Long,
    val displayName: String,
    val accountName: String,
    val accountType: String,
    val isPrimary: Boolean = false,
    val isGoogle: Boolean = false,
    val isLocalFallback: Boolean = false,
) {
    val providerSubtitle: String
        get() = when {
            isGoogle && accountName.isNotBlank() -> "Google Calendar · $accountName"
            isGoogle -> "Google Calendar · Syncs across devices"
            isLocalFallback -> "On-device calendar · KoAkademy"
            isPrimary && accountName.isNotBlank() -> "Default calendar · $accountName"
            isPrimary -> "Default device calendar"
            accountName.isNotBlank() -> accountName
            else -> "Device calendar"
        }
}

/** Summary returned after reconciling a student's semester schedule into a device calendar. */
data class CalendarSyncResult(
    val calendarId: Long,
    val calendarLabel: String,
    val inserted: Int,
    val updated: Int,
    val removed: Int,
    val syncedAtLabel: String,
) {
    val totalSyncedSeries: Int get() = inserted + updated
}

data class PdfTableRow(
    val label: String,
    val detail: String,
    val value: String,
)

data class PdfDocumentSpec(
    val fileName: String,
    val shareTitle: String,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val metaLeftLabel: String,
    val metaLeftValue: String,
    val metaRightLabel: String,
    val metaRightValue: String,
    val highlightLabel: String,
    val highlightValue: String,
    val columnLeftTitle: String,
    val columnMiddleTitle: String,
    val columnRightTitle: String,
    val rows: List<PdfTableRow>,
    val footerNote: String,
)

/** Individual weekly class meeting scheduled for automatic local + morning briefing reminders. */
data class ScheduledClassReminderSpec(
    val day: ClassDay,
    val courseCode: String,
    val courseTitle: String,
    val startTime: String,
    val endTime: String,
    val room: String,
)

data class NotificationSyncConfig(
    val notifyClasses: Boolean,
    val notifyGrades: Boolean,
    val notifyAnnouncements: Boolean,
    val notifyDues: Boolean,
    val isFaculty: Boolean,
    val nextClassTitle: String?,
    val nextClassRoom: String?,
    val nextClassStart: String?,
    val tuitionDue: String? = null,
    val financeEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 15,
    val classSessions: List<ScheduledClassReminderSpec> = emptyList(),
    val deadlineSpecs: List<CalendarDeadlineEventSpec> = emptyList(),
)

enum class DeviceAuthCapability {
    BiometricAndDeviceLock,
    DeviceLockOnly,
    NotEnrolled,
}

/** Result of asking the OS credential service (passkey / Google account) for a credential. */
sealed interface NativeCredentialResult {
    data class Success(val payload: String) : NativeCredentialResult
    data object Cancelled : NativeCredentialResult
    /** No matching credential/provider on the device. */
    data class Unavailable(val message: String) : NativeCredentialResult
    data class Failure(val message: String) : NativeCredentialResult
}

enum class HapticPattern {
    Success,
    Warning,
    Error,
    Tick,
}

/** Result returned by the native in-app camera QR & barcode scanner. */
data class CameraScanResult(
    val rawValue: String,
    val formatLabel: String = "QR / Barcode",
)

/** Compatibility report produced after inspecting a downloaded update APK against the installed app. */
sealed interface UpdateApkInspection {
    /** Same applicationId, compatible signing certificate, and non-downgrade version code. */
    data class Compatible(
        val path: String,
        val packageName: String,
        val versionName: String,
        val versionCode: Long,
    ) : UpdateApkInspection

    /**
     * Downloaded APK has a different Android applicationId (for example, migrating from a legacy ID
     * to a new institutional package ID). Android installs it side-by-side rather than overwriting.
     */
    data class PackageIdChanged(
        val path: String,
        val currentPackageName: String,
        val newPackageName: String,
        val newAppLabel: String,
        val newVersionName: String,
        val sameSigningKey: Boolean,
    ) : UpdateApkInspection

    /**
     * Downloaded APK shares the same applicationId but was signed with a different certificate.
     * Android blocks in-place installation until the currently installed build is uninstalled once.
     */
    data class SigningKeyMismatch(
        val path: String,
        val packageName: String,
        val newVersionName: String,
    ) : UpdateApkInspection

    /**
     * Downloaded APK shares the same applicationId but has a lower versionCode than the installed build.
     */
    data class VersionDowngrade(
        val path: String,
        val packageName: String,
        val currentVersionCode: Long,
        val newVersionCode: Long,
        val newVersionName: String,
    ) : UpdateApkInspection

    /** File is missing, corrupted, or not a valid Android package archive. */
    data class Invalid(val reason: String) : UpdateApkInspection
}

/** Platform-native mobile actions behind a KMP expect/actual boundary. */
interface PlatformActions {
    fun isNetworkAvailable(): Boolean = true

    /** True when local network access (Android 17+ `ACCESS_LOCAL_NETWORK`) is permitted. */
    fun hasLocalNetworkPermission(): Boolean = true

    /** Requests Android 17+ `ACCESS_LOCAL_NETWORK` permission when needed. */
    fun requestLocalNetworkPermission(onResult: (Boolean) -> Unit) {
        onResult(true)
    }

    fun shareText(title: String, body: String)
    fun copyToClipboard(label: String, text: String)
    fun openEmail(email: String, subject: String = "", body: String = "")
    fun openDialer(phone: String)
    fun addCalendarEvent(event: CalendarEventSpec)
    fun exportIcsCalendar(fileName: String, icsContent: String, shareTitle: String)

    /** Local minutes since midnight (`0..1439`), or `-1` when unavailable in headless previews/tests. */
    fun currentClockMinutes(): Int = -1

    /** True when the OS has granted read/write access to device calendars (`CalendarContract`). */
    fun hasCalendarPermission(): Boolean = false

    /** Requests runtime calendar read/write permissions just-in-time before syncing. */
    fun requestCalendarPermission(onResult: (Boolean) -> Unit) {
        onResult(false)
    }

    /** Lists writable calendars on the device, sorted with Google & default primary calendars first. */
    suspend fun listWritableCalendars(): List<DeviceCalendarAccount> = emptyList()

    /**
     * Reconciles all recurring class series (and optional one-shot LMS deadlines) for [termKey] into
     * [targetCalendarId] (or auto-selected Google / primary calendar when null), updating existing
     * KoAkademy events in place and removing stale classes/deadlines without touching personal events.
     */
    suspend fun syncSemesterScheduleToCalendar(
        termKey: String,
        termLabel: String,
        series: List<RecurringClassSeries>,
        targetCalendarId: Long? = null,
        reminderMinutes: Int = 15,
        termStartDateIso: String? = null,
        deadlines: List<CalendarDeadlineEventSpec> = emptyList(),
    ): Result<CalendarSyncResult> = Result.failure(UnsupportedOperationException("Calendar sync is unavailable on this platform."))

    /** Deletes all KoAkademy-synced events for [termKey] from the device calendar. */
    suspend fun removeSyncedSemesterSchedule(termKey: String): Result<Int> =
        Result.failure(UnsupportedOperationException("Calendar sync is unavailable on this platform."))
    fun exportCsv(fileName: String, csvContent: String, shareTitle: String)
    fun exportAndSharePdf(spec: PdfDocumentSpec)
    fun openPdfInViewer(spec: PdfDocumentSpec) = exportAndSharePdf(spec)
    fun renderPdfPreviewPages(spec: PdfDocumentSpec): List<ImageBitmap> = emptyList()
    fun renderPdfBytesPreviewPages(fileName: String, bytes: ByteArray): List<ImageBitmap> = emptyList()
    fun openPdfBytesInViewer(fileName: String, bytes: ByteArray) {}
    fun sharePdfBytes(fileName: String, shareTitle: String, bytes: ByteArray) {}
    fun setSecureWindow(enabled: Boolean)
    fun clearSensitiveFileCaches() {}
    fun setMaxBrightness(enabled: Boolean)
    fun deviceAuthCapability(): DeviceAuthCapability
    fun openDeviceLockSetup()
    fun authenticateBiometric(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )
    fun authenticateWithPasskeyOrDeviceLock(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) = authenticateBiometric(title, subtitle, onSuccess, onError)
    fun syncNotifications(
        config: NotificationSyncConfig,
        requestPermissionIfNeeded: Boolean = false,
        onStatus: (String) -> Unit = {},
    )
    fun sendSampleReminder(
        title: String,
        body: String,
        channelId: String = "ko_classes",
        onStatus: (String) -> Unit = {},
    )
    /** Posts an immediate OS notification when a realtime Pusher/push alert arrives. */
    fun postRealtimeNotification(
        title: String,
        body: String,
        channelId: String = "ko_classes",
        extras: Map<String, String> = emptyMap(),
    ) {}
    suspend fun prepareInstitutionBranding(config: InstitutionBrandConfig): InstitutionBrandConfig = config
    fun applyInstitutionAppIdentity(
        config: InstitutionBrandConfig,
        updateLauncherIcon: Boolean = false,
        onStatus: (String) -> Unit = {},
    ) {}
    fun pinInstitutionShortcut(
        config: InstitutionBrandConfig,
        onStatus: (String) -> Unit = {},
    ) {}
    fun openQrConnect(
        onLinkFound: (String) -> Unit,
        onInfo: (String) -> Unit = {},
    ) {
        onInfo("Paste or enter a koakademy://connect link from your campus portal.")
    }
    fun scheduleBackgroundSync(
        enabled: Boolean,
        serverUrl: String?,
        ntfyServerUrl: String?,
        ntfyTopic: String?,
        onStatus: (String) -> Unit = {},
    ) {}
    suspend fun testNtfyPoll(
        ntfyServerUrl: String,
        ntfyTopic: String,
        onStatus: (String) -> Unit = {},
    ) {}

    /**
     * Shows the system passkey sheet for a WebAuthn `PublicKeyCredentialRequestOptions` JSON and
     * returns the `AuthenticationResponseJSON` the server must verify.
     */
    suspend fun getPasskeyAssertion(requestOptionsJson: String): NativeCredentialResult =
        NativeCredentialResult.Unavailable("Passkeys aren't supported on this platform.")

    /**
     * Shows the system passkey creation sheet for a WebAuthn `PublicKeyCredentialCreationOptions`
     * JSON and returns the `RegistrationResponseJSON` to persist on the server.
     */
    suspend fun createPasskey(creationOptionsJson: String): NativeCredentialResult =
        NativeCredentialResult.Unavailable("Passkey creation isn't supported on this platform.")

    /** Shows the system "Sign in with Google" sheet and returns a Google ID token. */
    suspend fun getGoogleIdToken(
        serverClientId: String,
        nonce: String? = null,
    ): NativeCredentialResult =
        NativeCredentialResult.Unavailable("Google sign-in isn't supported on this platform.")

    /** Opens an OAuth sign-in URL in the platform's native browser / themed Custom Tab. */
    fun openExternalAuthUrl(url: String, toolbarColorArgb: Int? = null) {}

    /** Launches an external URI such as an `otpauth://` authenticator setup link. Returns true if handled. */
    fun openExternalUri(uri: String): Boolean = false

    /** Decodes a `data:image/...;base64,...` URI into a Compose [ImageBitmap], or null if invalid. */
    fun decodeBase64Image(dataUri: String): ImageBitmap? = null

    /** Plain HTTPS GET used by the self-update checker. Returns null on any failure. */
    suspend fun httpGetText(url: String): String? = null

    /** Downloads an update APK into app storage; returns the local file path or null on failure. */
    suspend fun downloadUpdateApk(
        url: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): String? = null

    /** Inspects a downloaded APK against this installed build for package ID, signing key, and version compatibility. */
    fun inspectDownloadedUpdateApk(path: String): UpdateApkInspection =
        UpdateApkInspection.Compatible(path = path, packageName = "", versionName = "", versionCode = 0L)

    /** Hands a downloaded APK to the system package installer. */
    fun installUpdateApk(
        path: String,
        allowDifferentPackage: Boolean = false,
        onStatus: (String) -> Unit = {},
    ) {}

    /**
     * Copies a downloaded APK into the device's public Downloads folder so it survives uninstalling
     * the current app during a signing-key or package-ID migration. Returns a user-facing location label or null.
     */
    suspend fun saveUpdateApkToDownloads(path: String, suggestedFileName: String): String? = null

    /** Opens the system Downloads / Files viewer so the user can tap a saved update APK. */
    fun openDownloadsFolder(): Boolean = false

    /** Opens Android's uninstall confirmation dialog (or App Info) for the currently running app. */
    fun requestUninstallCurrentApp(onStatus: (String) -> Unit = {}) {}

    /** Returns true when another package (such as a newly migrated applicationId) is installed on this device. */
    fun isPackageInstalled(packageName: String): Boolean = false

    /** Launches an installed package by its Android applicationId. Returns true if launched. */
    fun launchInstalledPackage(packageName: String): Boolean = false

    /** Returns this installed app's Android applicationId (empty on non-Android targets). */
    fun currentAppPackageName(): String = ""

    /** Returns this installed app's uppercase colon-separated SHA-256 signing certificate fingerprint. */
    fun currentAppSigningSha256(): String = ""

    /** Returns a clean human-readable device model label (e.g. "Google Pixel 9"). */
    fun currentDeviceModel(): String = "Android"

    /** Plays a tactile haptic waveform (eyes-free confirmation for gate scans and approvals). */
    fun performHapticFeedback(pattern: HapticPattern) {}

    /** Toggles the device camera torch/flashlight for low-light campus gate checks and inspections. */
    fun toggleFlashlight(enabled: Boolean, onStatus: (String) -> Unit = {}): Boolean = false

    /** Launches native OS speech-to-text so admins can dictate broadcasts, notes, or field reports. */
    fun captureVoiceInput(
        prompt: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit = {},
    ) {
        onError("Voice dictation is unavailable on this device.")
    }

    /** Captures a timestamped facility/campus photo using the native camera and returns its local file path. */
    fun capturePhotoEvidence(
        onCaptured: (String) -> Unit,
        onError: (String) -> Unit = {},
    ) {
        onError("Camera capture is unavailable on this device.")
    }

    /** Launches the native in-app camera scanner supporting both QR codes and 1D/2D student ID barcodes. */
    fun scanStudentCode(
        title: String = "Scan Student ID",
        subtitle: String = "Point camera at a student QR code or ID barcode",
        onScanned: (CameraScanResult) -> Unit,
        onInfo: (String) -> Unit = {},
    ) {
        onInfo("Enter a Student ID or email, or paste a Digital Campus ID payload.")
    }

    /** Convenience wrapper for launching the camera QR & barcode scanner and receiving the raw scanned string. */
    fun scanStudentQr(
        onScanned: (String) -> Unit,
        onInfo: (String) -> Unit = {},
    ) {
        scanStudentCode(
            onScanned = { result -> onScanned(result.rawValue) },
            onInfo = onInfo,
        )
    }
}

@Composable
expect fun rememberPlatformActions(): PlatformActions

/** Returns true if local device wall-clock time currently falls inside the user's quiet hours (`HH:mm`). */
expect fun isWithinQuietHoursNow(start: String?, end: String?): Boolean

/**
 * Ensures local network access permission (Android 17+ `ACCESS_LOCAL_NETWORK`) is granted when
 * [rawUrl] targets `10.0.2.2`, a private LAN IP, or `.local` host. Public internet hosts return
 * `true` immediately without prompting.
 */
suspend fun PlatformActions.ensureLocalNetworkAccess(rawUrl: String): Boolean {
    if (!isLocalNetworkUrl(rawUrl) || hasLocalNetworkPermission()) return true
    return suspendCancellableCoroutine { cont ->
        requestLocalNetworkPermission { granted ->
            if (cont.isActive) cont.resume(granted)
        }
    }
}

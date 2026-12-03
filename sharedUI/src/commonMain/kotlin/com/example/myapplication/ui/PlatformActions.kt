package com.example.myapplication.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.server.InstitutionBrandConfig

data class CalendarEventSpec(
    val title: String,
    val location: String,
    val description: String,
    val day: ClassDay,
    val startMinutes: Int,
    val endMinutes: Int,
    val rrule: String? = null,
)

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
    val classSessions: List<ScheduledClassReminderSpec> = emptyList(),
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

/** Platform-native mobile actions behind a KMP expect/actual boundary. */
interface PlatformActions {
    fun isNetworkAvailable(): Boolean = true

    fun shareText(title: String, body: String)
    fun copyToClipboard(label: String, text: String)
    fun openEmail(email: String, subject: String = "", body: String = "")
    fun openDialer(phone: String)
    fun addCalendarEvent(event: CalendarEventSpec)
    fun exportIcsCalendar(fileName: String, icsContent: String, shareTitle: String)
    fun exportCsv(fileName: String, csvContent: String, shareTitle: String)
    fun exportAndSharePdf(spec: PdfDocumentSpec)
    fun openPdfInViewer(spec: PdfDocumentSpec) = exportAndSharePdf(spec)
    fun renderPdfPreviewPages(spec: PdfDocumentSpec): List<ImageBitmap> = emptyList()
    fun setSecureWindow(enabled: Boolean)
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

    /** Hands a downloaded APK to the system package installer. */
    fun installUpdateApk(path: String, onStatus: (String) -> Unit = {}) {}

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

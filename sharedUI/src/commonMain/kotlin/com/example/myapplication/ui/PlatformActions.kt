package com.example.myapplication.ui

import androidx.compose.runtime.Composable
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
)

enum class DeviceAuthCapability {
    BiometricAndDeviceLock,
    DeviceLockOnly,
    NotEnrolled,
}

/** Platform-native mobile actions behind a KMP expect/actual boundary. */
interface PlatformActions {
    fun shareText(title: String, body: String)
    fun copyToClipboard(label: String, text: String)
    fun openEmail(email: String, subject: String = "", body: String = "")
    fun openDialer(phone: String)
    fun addCalendarEvent(event: CalendarEventSpec)
    fun exportIcsCalendar(fileName: String, icsContent: String, shareTitle: String)
    fun exportCsv(fileName: String, csvContent: String, shareTitle: String)
    fun exportAndSharePdf(spec: PdfDocumentSpec)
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

    /** Plain HTTPS GET used by the self-update checker. Returns null on any failure. */
    suspend fun httpGetText(url: String): String? = null

    /** Downloads an update APK into app storage; returns the local file path or null on failure. */
    suspend fun downloadUpdateApk(
        url: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): String? = null

    /** Hands a downloaded APK to the system package installer. */
    fun installUpdateApk(path: String, onStatus: (String) -> Unit = {}) {}
}

@Composable
expect fun rememberPlatformActions(): PlatformActions

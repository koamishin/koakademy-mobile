package com.example.myapplication.auth

/** How the app should resolve its light or dark appearance. */
enum class ThemePreference(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

/**
 * Material 3 colour themes offered by the appearance settings. Each one is a seed palette
 * rendered into the standard Material colour roles, in light and dark.
 */
enum class AppTheme(val label: String, val description: String) {
    Material("Material", "Google's baseline Material 3 palette"),
    KoAkademy("KoAkademy", "Material 3 Expressive"),
    Ocean("Ocean", "Cool blue palette"),
    Forest("Forest", "Calm green palette"),
    Sunset("Sunset", "Warm amber palette"),
    Dynamic("Dynamic", "Wallpaper Material You"),
}

/**
 * Small key/value contract the UI uses to remember where the user left off and which
 * settings they chose.
 *
 * Implementations live in the platform modules, which keeps the shared UI free of
 * platform APIs while still letting the first-start onboarding appear only once.
 */
interface AppPreferences {

    /** True once the intro carousel has been completed or skipped. */
    var hasCompletedOnboarding: Boolean

    /** Student ID or institutional email of the signed-in user, or null when signed out. */
    var signedInAccount: String?

    /** Follow the device, or force light/dark. */
    var themePreference: ThemePreference

    /** Which Material colour theme the app is painted with. */
    var appTheme: AppTheme

    /** Notify when new grades are posted. */
    var notifyGrades: Boolean

    /** Notify for registrar and college announcements. */
    var notifyAnnouncements: Boolean

    /** Notify ahead of tuition due dates. */
    var notifyDues: Boolean

    /** Notify 15 minutes ahead of scheduled classes. */
    var notifyClasses: Boolean

    /** Notify for LMS classroom activity (assignments, comments, deadlines). */
    var notifyLms: Boolean

    /** Lead time in minutes (5..120) before class reminders fire. */
    var reminderMinutesBefore: Int

    /** Optional quiet hours start in HH:mm (24h, e.g. "22:00"), or null when disabled. */
    var quietHoursStart: String?

    /** Optional quiet hours end in HH:mm (24h, e.g. "07:00"), or null when disabled. */
    var quietHoursEnd: String?

    /** Last processed ntfy message ID to prevent duplicate background notification replays. */
    var lastSeenNtfyId: String?

    /** Require biometric or device PIN unlock before viewing sensitive academic/finance tabs. */
    var biometricLockEnabled: Boolean

    /** Connected KoAkademy server URL (empty/null for built-in preview mode). */
    var serverUrl: String?

    /** Display name of the connected institution. */
    var institutionName: String?

    /** Seed primary hex color reported by the connected institution. */
    var institutionPrimaryHex: String?

    /** Resolved icon/logo URL for the connected institution. */
    var institutionIconUrl: String?

    /** Support email reported by the connected institution. */
    var institutionSupportEmail: String?

    /** Support phone reported by the connected institution. */
    var institutionSupportPhone: String?

    /** Comma-separated server capabilities advertised by the institution. */
    var institutionCapabilitiesCsv: String?

    /** Server version reported by `/api/v1/public/mobile-config` (e.g. `1.32.0`). */
    var institutionServerVersion: String?

    /** API protocol version reported by `/api/v1/public/mobile-config`. */
    var institutionApiVersion: Int

    /** Enable periodic Stage 1 / Stage 2 background notification polling via Android JobScheduler. */
    var backgroundPollingEnabled: Boolean

    /** Optional self-hosted ntfy / UnifiedPush server base URL for Stage 2 alerts. */
    var ntfyServerUrl: String?

    /** Optional self-hosted ntfy topic subscribed by this student/faculty device. */
    var ntfyTopic: String?

    /** Sanctum bearer token returned by `/api/v1/auth/login` when connected to a live server. */
    var authToken: String?

    /** Serialized [com.example.myapplication.portal.PortalAccount] JSON for offline startup hydration. */
    var cachedAccountJson: String?

    /** Serialized `/api/v1/student/portal` JSON snapshot for offline viewing. */
    var cachedStudentPortalJson: String?

    /** Serialized faculty portal JSON snapshot for offline viewing. */
    var cachedFacultyPortalJson: String?

    /** Serialized admin portal JSON snapshot for offline viewing. */
    var cachedAdminPortalJson: String?

    /** Serialized student LMS due-soon JSON snapshot for home-screen productivity widgets. */
    var cachedStudentDueSoonJson: String?

    /** Serialized unread notification & alert summary JSON snapshot for widgets. */
    var cachedNotificationSummaryJson: String?

    /** Local per-device daily Gate Scanner check-in counter (`YYYY-MM-DD|count`). */
    var localGateScanCounter: String?

    /** ISO-8601 timestamp or display label of the most recent successful portal sync. */
    var lastSyncedAt: String?

    /** When true, keep using saved offline data and only hit the server on explicit manual refresh. */
    var offlineOnlyMode: Boolean

    /** Cached HTTP ETag from the most recent portal fetch for lightweight If-None-Match checks. */
    var cachedPortalEtag: String?

    /** App update versionName the user chose to skip (so the prompt does not repeat). */
    var skippedUpdateVersion: String?

    /** Serialized JSON array of pending offline mutations queued for automatic retry on reconnect. */
    var pendingMutationsJson: String?

    /** When true, silently reconcile synced device calendar events whenever the student schedule changes. */
    var calendarAutoSyncEnabled: Boolean

    /** Selected Android CalendarContract calendar ID (`-1L` = auto-select Google / primary device calendar). */
    var calendarTargetId: Long

    /** Reminder lead time in minutes before each synced class (`0` = off, `10`, `15`, `30`). */
    var calendarReminderMinutes: Int

    /** Term key (`schoolYear-S#`) last synced to the device calendar. */
    var calendarSyncedTermKey: String?

    /** Deterministic schedule hash last synced to the device calendar. */
    var calendarSyncedHash: String?

    /** Friendly timestamp label for the most recent successful device calendar sync. */
    var calendarLastSyncedLabel: String?

    /** Serialized JSON map of offline student submission drafts keyed by `classId:postId`. */
    var submissionDraftsJson: String?

    /** Serialized JSON list of locally pinned class attachments for offline reference. */
    var pinnedAttachmentsJson: String?

    /** Serialized compact Admin delta sync mirror for instant offline global search. */
    var cachedAdminDeltaJson: String?

    /** Serialized JSON list of reusable faculty custom grading comment snippets. */
    var customCommentBankJson: String?
}

/** Volatile implementation used by previews and tests. */
class InMemoryAppPreferences(
    override var hasCompletedOnboarding: Boolean = false,
    override var signedInAccount: String? = null,
    override var themePreference: ThemePreference = ThemePreference.System,
    override var appTheme: AppTheme = AppTheme.KoAkademy,
    override var notifyGrades: Boolean = true,
    override var notifyAnnouncements: Boolean = true,
    override var notifyDues: Boolean = true,
    override var notifyClasses: Boolean = true,
    override var notifyLms: Boolean = true,
    override var reminderMinutesBefore: Int = 15,
    override var quietHoursStart: String? = null,
    override var quietHoursEnd: String? = null,
    override var lastSeenNtfyId: String? = null,
    override var biometricLockEnabled: Boolean = false,
    override var serverUrl: String? = null,
    override var institutionName: String? = null,
    override var institutionPrimaryHex: String? = null,
    override var institutionIconUrl: String? = null,
    override var institutionSupportEmail: String? = null,
    override var institutionSupportPhone: String? = null,
    override var institutionCapabilitiesCsv: String? = null,
    override var institutionServerVersion: String? = null,
    override var institutionApiVersion: Int = 1,
    override var backgroundPollingEnabled: Boolean = false,
    override var ntfyServerUrl: String? = null,
    override var ntfyTopic: String? = null,
    override var authToken: String? = null,
    override var cachedAccountJson: String? = null,
    override var cachedStudentPortalJson: String? = null,
    override var cachedFacultyPortalJson: String? = null,
    override var cachedAdminPortalJson: String? = null,
    override var cachedStudentDueSoonJson: String? = null,
    override var cachedNotificationSummaryJson: String? = null,
    override var localGateScanCounter: String? = null,
    override var lastSyncedAt: String? = null,
    override var offlineOnlyMode: Boolean = false,
    override var cachedPortalEtag: String? = null,
    override var skippedUpdateVersion: String? = null,
    override var pendingMutationsJson: String? = null,
    override var calendarAutoSyncEnabled: Boolean = false,
    override var calendarTargetId: Long = -1L,
    override var calendarReminderMinutes: Int = 15,
    override var calendarSyncedTermKey: String? = null,
    override var calendarSyncedHash: String? = null,
    override var calendarLastSyncedLabel: String? = null,
    override var submissionDraftsJson: String? = null,
    override var pinnedAttachmentsJson: String? = null,
    override var cachedAdminDeltaJson: String? = null,
    override var customCommentBankJson: String? = null,
) : AppPreferences

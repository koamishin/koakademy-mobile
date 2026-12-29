package com.example.myapplication

import android.content.Context
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.ThemePreference
import java.util.concurrent.ConcurrentHashMap

/**
 * Persists the onboarding flag, the signed-in user and the profile settings so they
 * survive app restarts. That is what makes the intro carousel appear only on the first start.
 */
class SharedPreferencesAppPreferences(context: Context) : AppPreferences {

    private val storage = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val secureStorage = context.getSharedPreferences(SECURE_FILE_NAME, Context.MODE_PRIVATE)

    private fun readProtected(key: String): String? {
        memorySecretCache[key]?.let { return it }
        if (key in missingSecretKeys) return null

        val current = secureStorage.getString(key, null)
        if (current != null) {
            return if (SecureTokenCipher.isEncrypted(current)) {
                val decrypted = SecureTokenCipher.decrypt(current)
                if (decrypted != null) {
                    memorySecretCache[key] = decrypted
                }
                // Never delete persisted ciphertext on a single transient Keystore failure;
                // returning null lets the caller retry or re-sync without destroying stored data.
                decrypted
            } else {
                // Migrate legacy plaintext value inside secureStorage into Keystore-encrypted ciphertext.
                writeProtected(key, current)
                current
            }
        }
        // One-time transparent migration from legacy app_preferences.xml -> encrypted koakademy_secure_prefs.xml.
        val legacy = storage.getString(key, null)
        if (legacy == null) {
            missingSecretKeys.add(key)
            return null
        }
        writeProtected(key, legacy)
        storage.edit().remove(key).apply()
        return legacy
    }

    private fun writeProtected(key: String, value: String?) {
        if (value == null) {
            memorySecretCache.remove(key)
            missingSecretKeys.add(key)
            secureStorage.edit().remove(key).apply()
            storage.edit().remove(key).apply()
            return
        }
        memorySecretCache[key] = value
        missingSecretKeys.remove(key)
        val encrypted = SecureTokenCipher.encrypt(value)
        if (encrypted != null) {
            secureStorage.edit().putString(key, encrypted).apply()
            storage.edit().remove(key).apply()
        } else {
            // Never persist plaintext secrets/PII to disk if Android Keystore is unavailable;
            // retain in process memory only for the active session.
            secureStorage.edit().remove(key).apply()
            storage.edit().remove(key).apply()
        }
    }

    override var hasCompletedOnboarding: Boolean
        get() = storage.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) {
            storage.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()
        }

    override var signedInAccount: String?
        get() = storage.getString(KEY_SIGNED_IN_USER, null)
        set(value) {
            storage.edit().putString(KEY_SIGNED_IN_USER, value).apply()
        }

    override var themePreference: ThemePreference
        get() = storage.getString(KEY_THEME, null)
            ?.let { stored -> ThemePreference.entries.firstOrNull { it.name == stored } }
            ?: ThemePreference.System
        set(value) {
            storage.edit().putString(KEY_THEME, value.name).apply()
        }

    override var appTheme: AppTheme
        get() = storage.getString(KEY_APP_THEME, null)
            ?.let { stored -> AppTheme.entries.firstOrNull { it.name == stored } }
            ?: AppTheme.KoAkademy
        set(value) {
            storage.edit().putString(KEY_APP_THEME, value.name).apply()
        }

    override var notifyGrades: Boolean
        get() = storage.getBoolean(KEY_NOTIFY_GRADES, true)
        set(value) {
            storage.edit().putBoolean(KEY_NOTIFY_GRADES, value).apply()
        }

    override var notifyAnnouncements: Boolean
        get() = storage.getBoolean(KEY_NOTIFY_ANNOUNCEMENTS, true)
        set(value) {
            storage.edit().putBoolean(KEY_NOTIFY_ANNOUNCEMENTS, value).apply()
        }

    override var notifyDues: Boolean
        get() = storage.getBoolean(KEY_NOTIFY_DUES, true)
        set(value) {
            storage.edit().putBoolean(KEY_NOTIFY_DUES, value).apply()
        }

    override var notifyClasses: Boolean
        get() = storage.getBoolean(KEY_NOTIFY_CLASSES, true)
        set(value) {
            storage.edit().putBoolean(KEY_NOTIFY_CLASSES, value).apply()
        }

    override var notifyLms: Boolean
        get() = storage.getBoolean(KEY_NOTIFY_LMS, true)
        set(value) {
            storage.edit().putBoolean(KEY_NOTIFY_LMS, value).apply()
        }

    override var reminderMinutesBefore: Int
        get() = storage.getInt(KEY_REMINDER_MINUTES_BEFORE, 15).coerceIn(5, 120)
        set(value) {
            storage.edit().putInt(KEY_REMINDER_MINUTES_BEFORE, value.coerceIn(5, 120)).apply()
        }

    override var quietHoursStart: String?
        get() = storage.getString(KEY_QUIET_HOURS_START, null)
        set(value) {
            storage.edit().putString(KEY_QUIET_HOURS_START, value).apply()
        }

    override var quietHoursEnd: String?
        get() = storage.getString(KEY_QUIET_HOURS_END, null)
        set(value) {
            storage.edit().putString(KEY_QUIET_HOURS_END, value).apply()
        }

    override var lastSeenNtfyId: String?
        get() = storage.getString(KEY_LAST_SEEN_NTFY_ID, null)
        set(value) {
            storage.edit().putString(KEY_LAST_SEEN_NTFY_ID, value).apply()
        }

    override var biometricLockEnabled: Boolean
        get() = storage.getBoolean(KEY_BIOMETRIC_LOCK, false)
        set(value) {
            storage.edit().putBoolean(KEY_BIOMETRIC_LOCK, value).apply()
        }

    override var serverUrl: String?
        get() = storage.getString(KEY_SERVER_URL, null)
        set(value) {
            storage.edit().putString(KEY_SERVER_URL, value).apply()
        }

    override var institutionName: String?
        get() = storage.getString(KEY_INSTITUTION_NAME, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_NAME, value).apply()
        }

    override var institutionPrimaryHex: String?
        get() = storage.getString(KEY_INSTITUTION_PRIMARY_HEX, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_PRIMARY_HEX, value).apply()
        }

    override var institutionIconUrl: String?
        get() = storage.getString(KEY_INSTITUTION_ICON_URL, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_ICON_URL, value).apply()
        }

    override var institutionSupportEmail: String?
        get() = storage.getString(KEY_INSTITUTION_SUPPORT_EMAIL, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_SUPPORT_EMAIL, value).apply()
        }

    override var institutionSupportPhone: String?
        get() = storage.getString(KEY_INSTITUTION_SUPPORT_PHONE, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_SUPPORT_PHONE, value).apply()
        }

    override var institutionCapabilitiesCsv: String?
        get() = storage.getString(KEY_INSTITUTION_CAPABILITIES, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_CAPABILITIES, value).apply()
        }

    override var institutionServerVersion: String?
        get() = storage.getString(KEY_INSTITUTION_SERVER_VERSION, null)
        set(value) {
            storage.edit().putString(KEY_INSTITUTION_SERVER_VERSION, value).apply()
        }

    override var institutionApiVersion: Int
        get() = storage.getInt(KEY_INSTITUTION_API_VERSION, 1)
        set(value) {
            storage.edit().putInt(KEY_INSTITUTION_API_VERSION, value).apply()
        }

    override var backgroundPollingEnabled: Boolean
        get() = storage.getBoolean(KEY_BACKGROUND_POLLING, false)
        set(value) {
            storage.edit().putBoolean(KEY_BACKGROUND_POLLING, value).apply()
        }

    override var ntfyServerUrl: String?
        get() = storage.getString(KEY_NTFY_SERVER_URL, null)
        set(value) {
            storage.edit().putString(KEY_NTFY_SERVER_URL, value).apply()
        }

    override var ntfyTopic: String?
        get() = storage.getString(KEY_NTFY_TOPIC, null)
        set(value) {
            storage.edit().putString(KEY_NTFY_TOPIC, value).apply()
        }

    override var authToken: String?
        get() = readProtected(KEY_AUTH_TOKEN)
        set(value) {
            writeProtected(KEY_AUTH_TOKEN, value)
        }

    override var cachedAccountJson: String?
        get() = readProtected(KEY_CACHED_ACCOUNT_JSON)
        set(value) {
            writeProtected(KEY_CACHED_ACCOUNT_JSON, value)
        }

    override var cachedStudentPortalJson: String?
        get() = readProtected(KEY_CACHED_STUDENT_PORTAL_JSON)
        set(value) {
            writeProtected(KEY_CACHED_STUDENT_PORTAL_JSON, value)
        }

    override var cachedFacultyPortalJson: String?
        get() = readProtected(KEY_CACHED_FACULTY_PORTAL_JSON)
        set(value) {
            writeProtected(KEY_CACHED_FACULTY_PORTAL_JSON, value)
        }

    override var cachedAdminPortalJson: String?
        get() = readProtected(KEY_CACHED_ADMIN_PORTAL_JSON)
        set(value) {
            writeProtected(KEY_CACHED_ADMIN_PORTAL_JSON, value)
        }

    override var cachedStudentDueSoonJson: String?
        get() = readProtected(KEY_CACHED_STUDENT_DUE_SOON_JSON)
        set(value) {
            writeProtected(KEY_CACHED_STUDENT_DUE_SOON_JSON, value)
        }

    override var cachedNotificationSummaryJson: String?
        get() = readProtected(KEY_CACHED_NOTIFICATION_SUMMARY_JSON)
        set(value) {
            writeProtected(KEY_CACHED_NOTIFICATION_SUMMARY_JSON, value)
        }

    override var localGateScanCounter: String?
        get() = storage.getString(KEY_LOCAL_GATE_SCAN_COUNTER, null)
        set(value) {
            storage.edit().putString(KEY_LOCAL_GATE_SCAN_COUNTER, value).apply()
        }

    override var skippedUpdateVersion: String?
        get() = storage.getString(KEY_SKIPPED_UPDATE_VERSION, null)
        set(value) {
            storage.edit().putString(KEY_SKIPPED_UPDATE_VERSION, value).apply()
        }

    override var lastSyncedAt: String?
        get() = storage.getString(KEY_LAST_SYNCED_AT, null)
        set(value) {
            storage.edit().putString(KEY_LAST_SYNCED_AT, value).apply()
        }

    override var offlineOnlyMode: Boolean
        get() = storage.getBoolean(KEY_OFFLINE_ONLY_MODE, false)
        set(value) {
            storage.edit().putBoolean(KEY_OFFLINE_ONLY_MODE, value).apply()
        }

    override var cachedPortalEtag: String?
        get() = storage.getString(KEY_CACHED_PORTAL_ETAG, null)
        set(value) {
            storage.edit().putString(KEY_CACHED_PORTAL_ETAG, value).apply()
        }

    override var pendingMutationsJson: String?
        get() = readProtected(KEY_PENDING_MUTATIONS_JSON)
        set(value) {
            writeProtected(KEY_PENDING_MUTATIONS_JSON, value)
        }

    override var calendarAutoSyncEnabled: Boolean
        get() = storage.getBoolean(KEY_CALENDAR_AUTO_SYNC, false)
        set(value) {
            storage.edit().putBoolean(KEY_CALENDAR_AUTO_SYNC, value).apply()
        }

    override var calendarTargetId: Long
        get() = storage.getLong(KEY_CALENDAR_TARGET_ID, -1L)
        set(value) {
            storage.edit().putLong(KEY_CALENDAR_TARGET_ID, value).apply()
        }

    override var calendarReminderMinutes: Int
        get() = storage.getInt(KEY_CALENDAR_REMINDER_MINUTES, 15)
        set(value) {
            storage.edit().putInt(KEY_CALENDAR_REMINDER_MINUTES, value).apply()
        }

    override var calendarSyncedTermKey: String?
        get() = storage.getString(KEY_CALENDAR_SYNCED_TERM_KEY, null)
        set(value) {
            storage.edit().putString(KEY_CALENDAR_SYNCED_TERM_KEY, value).apply()
        }

    override var calendarSyncedHash: String?
        get() = storage.getString(KEY_CALENDAR_SYNCED_HASH, null)
        set(value) {
            storage.edit().putString(KEY_CALENDAR_SYNCED_HASH, value).apply()
        }

    override var calendarLastSyncedLabel: String?
        get() = storage.getString(KEY_CALENDAR_LAST_SYNCED_LABEL, null)
        set(value) {
            storage.edit().putString(KEY_CALENDAR_LAST_SYNCED_LABEL, value).apply()
        }

    override var submissionDraftsJson: String?
        get() = readProtected(KEY_SUBMISSION_DRAFTS_JSON)
        set(value) {
            writeProtected(KEY_SUBMISSION_DRAFTS_JSON, value)
        }

    override var pinnedAttachmentsJson: String?
        get() = storage.getString(KEY_PINNED_ATTACHMENTS_JSON, null)
        set(value) {
            storage.edit().putString(KEY_PINNED_ATTACHMENTS_JSON, value).apply()
        }

    override var cachedAdminDeltaJson: String?
        get() = readProtected(KEY_CACHED_ADMIN_DELTA_JSON)
        set(value) {
            writeProtected(KEY_CACHED_ADMIN_DELTA_JSON, value)
        }

    override var customCommentBankJson: String?
        get() = storage.getString(KEY_CUSTOM_COMMENT_BANK_JSON, null)
        set(value) {
            storage.edit().putString(KEY_CUSTOM_COMMENT_BANK_JSON, value).apply()
        }

    private companion object {
        // Process-wide secret caches shared across MainActivity, Glance widgets, and FCM services.
        val memorySecretCache = ConcurrentHashMap<String, String>()
        val missingSecretKeys = ConcurrentHashMap.newKeySet<String>()

        const val FILE_NAME = "app_preferences"
        const val SECURE_FILE_NAME = "koakademy_secure_prefs"
        const val KEY_PENDING_MUTATIONS_JSON = "pending_mutations_json"
        const val KEY_CACHED_STUDENT_DUE_SOON_JSON = "cached_student_due_soon_json"
        const val KEY_CACHED_NOTIFICATION_SUMMARY_JSON = "cached_notification_summary_json"
        const val KEY_LOCAL_GATE_SCAN_COUNTER = "local_gate_scan_counter"
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        const val KEY_SIGNED_IN_USER = "signed_in_user_email"
        const val KEY_THEME = "theme_preference"
        const val KEY_APP_THEME = "app_theme"
        const val KEY_NOTIFY_GRADES = "notify_grades"
        const val KEY_NOTIFY_ANNOUNCEMENTS = "notify_announcements"
        const val KEY_NOTIFY_DUES = "notify_dues"
        const val KEY_NOTIFY_CLASSES = "notify_classes"
        const val KEY_NOTIFY_LMS = "notify_lms"
        const val KEY_REMINDER_MINUTES_BEFORE = "reminder_minutes_before"
        const val KEY_QUIET_HOURS_START = "quiet_hours_start"
        const val KEY_QUIET_HOURS_END = "quiet_hours_end"
        const val KEY_LAST_SEEN_NTFY_ID = "last_seen_ntfy_id"
        const val KEY_BIOMETRIC_LOCK = "biometric_lock_enabled"
        const val KEY_SERVER_URL = "server_url"
        const val KEY_INSTITUTION_NAME = "institution_name"
        const val KEY_INSTITUTION_PRIMARY_HEX = "institution_primary_hex"
        const val KEY_INSTITUTION_ICON_URL = "institution_icon_url"
        const val KEY_INSTITUTION_SUPPORT_EMAIL = "institution_support_email"
        const val KEY_INSTITUTION_SUPPORT_PHONE = "institution_support_phone"
        const val KEY_INSTITUTION_CAPABILITIES = "institution_capabilities_csv"
        const val KEY_INSTITUTION_SERVER_VERSION = "institution_server_version"
        const val KEY_INSTITUTION_API_VERSION = "institution_api_version"
        const val KEY_BACKGROUND_POLLING = "background_polling_enabled"
        const val KEY_NTFY_SERVER_URL = "ntfy_server_url"
        const val KEY_NTFY_TOPIC = "ntfy_topic"
        const val KEY_AUTH_TOKEN = "auth_token"
        const val KEY_CACHED_ACCOUNT_JSON = "cached_account_json"
        const val KEY_CACHED_STUDENT_PORTAL_JSON = "cached_student_portal_json"
        const val KEY_CACHED_FACULTY_PORTAL_JSON = "cached_faculty_portal_json"
        const val KEY_CACHED_ADMIN_PORTAL_JSON = "cached_admin_portal_json"
        const val KEY_LAST_SYNCED_AT = "last_synced_at"
        const val KEY_OFFLINE_ONLY_MODE = "offline_only_mode"
        const val KEY_CACHED_PORTAL_ETAG = "cached_portal_etag"
        const val KEY_SKIPPED_UPDATE_VERSION = "skipped_update_version"
        const val KEY_CALENDAR_AUTO_SYNC = "calendar_auto_sync_enabled"
        const val KEY_CALENDAR_TARGET_ID = "calendar_target_id"
        const val KEY_CALENDAR_REMINDER_MINUTES = "calendar_reminder_minutes"
        const val KEY_CALENDAR_SYNCED_TERM_KEY = "calendar_synced_term_key"
        const val KEY_CALENDAR_SYNCED_HASH = "calendar_synced_hash"
        const val KEY_CALENDAR_LAST_SYNCED_LABEL = "calendar_last_synced_label"
        const val KEY_SUBMISSION_DRAFTS_JSON = "submission_drafts_json"
        const val KEY_PINNED_ATTACHMENTS_JSON = "pinned_attachments_json"
        const val KEY_CACHED_ADMIN_DELTA_JSON = "cached_admin_delta_json"
        const val KEY_CUSTOM_COMMENT_BANK_JSON = "custom_comment_bank_json"
    }
}

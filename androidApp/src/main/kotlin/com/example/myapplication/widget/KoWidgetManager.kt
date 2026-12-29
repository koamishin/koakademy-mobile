package com.example.myapplication.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.SharedPreferencesAppPreferences
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.buildConfigWhiteLabelBrand
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.buildWidgetDeepLinkUri
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.server.isLocalNetworkUrl
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.ui.InstitutionIconStore
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoNotificationEvents
import com.example.myapplication.ui.KoPortalSyncResult
import com.example.myapplication.ui.KoWidgetBridge
import com.example.myapplication.ui.OfflineMutationQueueController
import com.example.myapplication.ui.fetchAdminPortalFromServer
import com.example.myapplication.ui.fetchFacultyPortalFromServer
import com.example.myapplication.ui.fetchNotificationInbox
import com.example.myapplication.ui.fetchStudentClassesOverview
import com.example.myapplication.ui.fetchStudentPortalFromServer
import com.example.myapplication.ui.markNotificationRead
import com.example.myapplication.ui.postComment
import com.example.myapplication.ui.postFacultyComment
import com.example.myapplication.ui.parseCachedAccount
import com.example.myapplication.ui.parseCachedAdminPortal
import com.example.myapplication.ui.parseCachedFacultyPortal
import com.example.myapplication.ui.parseCachedNotificationSummary
import com.example.myapplication.ui.parseCachedStudentDueSoonOrNull
import com.example.myapplication.ui.parseCachedStudentPortal
import com.example.myapplication.ui.readLocalGateScanCountForDate
import com.example.myapplication.ui.serializeAccountCache
import com.example.myapplication.ui.serializeNotificationSummaryCache
import com.example.myapplication.ui.serializeStudentDueSoonCache
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val WIDGET_LOG_TAG = "KoWidgetManager"
private const val BOUNDARY_ALARM_REQUEST_CODE = 7801
private const val MAX_WIDGET_LOGO_PX = 96

data class WidgetContextBundle(
    val snapshot: WidgetInputSnapshot,
    val institution: InstitutionBrandConfig,
    val appTheme: AppTheme,
    val themePreference: ThemePreference,
    val logoBitmap: Bitmap?,
)

/**
 * Coordinates dynamic role-exclusive Android widget picker visibility, dynamic launcher shortcuts,
 * Glance state updates, class-boundary refreshes, and safe background network refreshes.
 */
object KoWidgetManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    internal val receiverBySlot: Map<WidgetSlot, Class<out BroadcastReceiver>> = mapOf(
        WidgetSlot.Today to KoAkademyWidgetReceiver::class.java,
        WidgetSlot.StudentStudy to StudentStudyWidgetReceiver::class.java,
        WidgetSlot.StudentQuickDock to StudentQuickDockWidgetReceiver::class.java,
        WidgetSlot.StudentTuition to StudentTuitionWidgetReceiver::class.java,
        WidgetSlot.StudentWeeklySchedule to StudentWeeklyScheduleWidgetReceiver::class.java,
        WidgetSlot.FacultyProductivity to FacultyProductivityWidgetReceiver::class.java,
        WidgetSlot.FacultyQuickDock to FacultyQuickDockWidgetReceiver::class.java,
        WidgetSlot.FacultyScheduleQueue to FacultyScheduleQueueWidgetReceiver::class.java,
        WidgetSlot.AdminOperations to AdminOperationsWidgetReceiver::class.java,
        WidgetSlot.AdminQuickDock to AdminQuickDockWidgetReceiver::class.java,
        WidgetSlot.AdminCampusSummary to AdminCampusSummaryWidgetReceiver::class.java,
    )

    fun installBridge(context: Context) {
        val appContext = context.applicationContext
        KoWidgetBridge.onSyncRole = { role ->
            syncRoleWidgetsAndShortcuts(appContext, role)
        }
        KoWidgetBridge.onRefreshAll = {
            updateAllActiveWidgetsAsync(appContext)
        }
        KoWidgetBridge.onReconcileFromDisk = {
            syncFromPreferences(appContext)
        }
        KoWidgetBridge.todayIsoDateProvider = { currentIsoDate() }
        KoWidgetBridge.onBackgroundNetworkSync = {
            refreshFromNetworkIfEligible(appContext)
            updateAllActiveWidgets(appContext)
        }
        KoWidgetBridge.lastSeenNtfyIdProvider = {
            SharedPreferencesAppPreferences(appContext).lastSeenNtfyId
        }
        KoWidgetBridge.onSaveLastSeenNtfyId = { id ->
            SharedPreferencesAppPreferences(appContext).lastSeenNtfyId = id
        }
        KoWidgetBridge.onMarkNotificationReadFromShade = { notificationId ->
            val prefs = SharedPreferencesAppPreferences(appContext)
            val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
            val token = prefs.authToken?.trim().orEmpty()
            if (!institution.isDemo && institution.serverUrl.isNotBlank() && token.isNotBlank()) {
                runCatching {
                    markNotificationRead(institution.serverUrl, token, notificationId)
                    KoNotificationEvents.notifyInboxChanged()
                    refreshNotificationSummaryCache(prefs, institution.serverUrl, token)
                    updateAllActiveWidgets(appContext)
                }
            }
        }
        KoWidgetBridge.onReplyToLmsPostFromShade = { classId, postId, replyText, visibility, studentId ->
            val prefs = SharedPreferencesAppPreferences(appContext)
            val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
            val token = prefs.authToken?.trim().orEmpty()
            val account = resolvePersistedAccount(prefs)
            val useFacultyEndpoint = account?.role == PortalRole.Faculty || account?.canSwitchToFaculty == true
            val safeVisibility = if (visibility.equals("private", ignoreCase = true)) "private" else "class"
            if (!institution.isDemo && institution.serverUrl.isNotBlank() && token.isNotBlank()) {
                runCatching {
                    if (useFacultyEndpoint) {
                        // Never downgrade a private student comment reply to public class visibility.
                        if (safeVisibility == "private" && (studentId == null || studentId <= 0L)) {
                            Log.w(WIDGET_LOG_TAG, "Skipped inline reply for private comment without target student_id.")
                        } else {
                            postFacultyComment(
                                serverUrl = institution.serverUrl,
                                bearerToken = token,
                                classId = classId,
                                postId = postId,
                                body = replyText,
                                visibility = safeVisibility,
                                studentId = if (safeVisibility == "private") studentId else null,
                            )
                        }
                    } else {
                        postComment(institution.serverUrl, token, classId, postId, replyText, safeVisibility)
                    }
                }
            }
        }
    }

    /** Re-reconciles widget receivers & dynamic shortcuts directly from persisted preferences. */
    fun syncFromPreferences(context: Context) {
        val appContext = context.applicationContext
        val prefs = SharedPreferencesAppPreferences(appContext)
        val role = resolvePersistedAccount(prefs)?.role
        syncRoleWidgetsAndShortcuts(appContext, role)
    }

    /**
     * Dynamically enables ONLY the widget receivers allowed for [role] and disables all other
     * role-exclusive receivers via `PackageManager.setComponentEnabledSetting(..., DONT_KILL_APP)`.
     * Also updates dynamic launcher long-press shortcuts to match the active role & permissions.
     */
    fun syncRoleWidgetsAndShortcuts(context: Context, role: PortalRole?) {
        val appContext = context.applicationContext
        val pm = appContext.packageManager
        val allowed = WidgetRoleRegistry.enabledWidgetsForRole(role)

        for ((slot, receiverClass) in receiverBySlot) {
            val component = ComponentName(appContext, receiverClass)
            val desiredState = if (slot in allowed) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            val currentState = runCatching { pm.getComponentEnabledSetting(component) }
                .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            val effectivelyMatches = when {
                currentState == desiredState -> true
                slot == WidgetSlot.Today &&
                    desiredState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED &&
                    currentState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> true
                slot != WidgetSlot.Today &&
                    desiredState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED &&
                    currentState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> true
                else -> false
            }
            if (!effectivelyMatches) {
                runCatching {
                    pm.setComponentEnabledSetting(
                        component,
                        desiredState,
                        PackageManager.DONT_KILL_APP,
                    )
                }.onFailure { err ->
                    Log.w(WIDGET_LOG_TAG, "Failed toggling ${receiverClass.simpleName}: ${err.message}")
                }
            }
        }

        syncDynamicLauncherShortcuts(appContext, role)
    }

    private fun syncDynamicLauncherShortcuts(context: Context, role: PortalRole?) {
        if (role == null) {
            runCatching { ShortcutManagerCompat.removeAllDynamicShortcuts(context) }
            return
        }
        val prefs = SharedPreferencesAppPreferences(context)
        val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
        val isLive = isLiveSession(prefs, institution)
        val studentFinanceEnabled = if (role == PortalRole.Student) {
            val parsed = parseCachedStudentPortal(prefs.cachedStudentPortalJson)
            parsed?.financeEnabled ?: if (isLive) true else SampleStudentPortal.financeEnabled
        } else {
            true
        }
        val adminPermissions = if (role == PortalRole.Admin) {
            val parsed = parseCachedAdminPortal(prefs.cachedAdminPortalJson)
            parsed?.permissions ?: if (isLive) emptySet() else AdminPermission.ALL
        } else {
            emptySet()
        }

        val specs = WidgetRoleRegistry.launcherShortcutsForRole(
            role = role,
            capabilities = institution.capabilities,
            financeEnabled = studentFinanceEnabled,
            adminPermissions = adminPermissions,
        )
        val shortcuts = specs.mapIndexed { idx, spec ->
            val launchIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(buildWidgetDeepLinkUri(spec.target)),
                context,
                MainActivity::class.java,
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val shortcutIconRes = shortcutIconForKey(spec.iconKey)
            ShortcutInfoCompat.Builder(context, spec.id)
                .setShortLabel(spec.shortLabel)
                .setLongLabel(spec.longLabel)
                .setIcon(IconCompat.createWithResource(context, shortcutIconRes))
                .setIntent(launchIntent)
                .setRank(idx)
                .build()
        }
        runCatching {
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }.onFailure { err ->
            Log.w(WIDGET_LOG_TAG, "Failed updating dynamic shortcuts: ${err.message}")
        }
    }

    fun updateAllActiveWidgetsAsync(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            updateAllActiveWidgets(appContext)
        }
    }

    suspend fun updateAllActiveWidgets(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val rev = System.currentTimeMillis()
        // Bump each active widget's Preferences revision BEFORE update() so live Glance sessions
        // immediately recompose inside provideContent() on sign-in, sign-out, role switch, or theme change.
        refreshWidgetInstances(appContext, KoAkademyWidget(), rev)
        refreshWidgetInstances(appContext, StudentStudyWidget(), rev)
        refreshWidgetInstances(appContext, StudentQuickDockWidget(), rev)
        refreshWidgetInstances(appContext, StudentTuitionWidget(), rev)
        refreshWidgetInstances(appContext, StudentWeeklyScheduleWidget(), rev)
        refreshWidgetInstances(appContext, FacultyProductivityWidget(), rev)
        refreshWidgetInstances(appContext, FacultyQuickDockWidget(), rev)
        refreshWidgetInstances(appContext, FacultyScheduleQueueWidget(), rev)
        refreshWidgetInstances(appContext, AdminOperationsWidget(), rev)
        refreshWidgetInstances(appContext, AdminQuickDockWidget(), rev)
        refreshWidgetInstances(appContext, AdminCampusSummaryWidget(), rev)
        runCatching { scheduleNextClassBoundaryRefresh(appContext) }
    }

    private suspend fun refreshWidgetInstances(
        appContext: Context,
        widget: GlanceAppWidget,
        rev: Long,
    ) {
        runCatching {
            val ids = GlanceAppWidgetManager(appContext).getGlanceIds(widget.javaClass)
            for (id in ids) {
                runCatching {
                    updateAppWidgetState(appContext, id) { prefs ->
                        prefs[KEY_WIDGET_REFRESH_REV] = rev
                    }
                    widget.update(appContext, id)
                }.onFailure { err ->
                    Log.w(WIDGET_LOG_TAG, "Failed updating ${widget.javaClass.simpleName}: ${err.message}")
                }
            }
        }
    }

    fun loadWidgetContextSnapshot(context: Context): WidgetContextBundle {
        val appContext = context.applicationContext
        val prefs = SharedPreferencesAppPreferences(appContext)
        val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
        val account = resolvePersistedAccount(prefs)
        val live = isLiveSession(prefs, institution)

        val cal = Calendar.getInstance()
        val isoDay = calendarDayToIsoDayOfWeek(cal.get(Calendar.DAY_OF_WEEK))
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val todayIso = currentIsoDate(cal.time)

        val rawStudentData = when {
            account?.role != PortalRole.Student -> null
            live -> parseCachedStudentPortal(prefs.cachedStudentPortalJson)
            else -> parseCachedStudentPortal(prefs.cachedStudentPortalJson) ?: SampleStudentPortal
        }
        val (studentDueSoon, hasAuthoritativeDueSoonCache) = if (account?.role != PortalRole.Student) {
            emptyList<StudentDueSoonItem>() to false
        } else {
            resolveWidgetStudentDueSoon(
                cachedDueSoonJson = prefs.cachedStudentDueSoonJson,
                portalDueSoon = rawStudentData?.dueSoon.orEmpty(),
                isLive = live,
                demoFallback = {
                    SampleStudentClasswork.sampleOverview(rawStudentData ?: SampleStudentPortal).dueSoon
                },
            )
        }
        val studentData = if (hasAuthoritativeDueSoonCache) {
            rawStudentData?.copy(dueSoon = studentDueSoon)
        } else {
            rawStudentData
        }
        val facultyData = when {
            account?.role != PortalRole.Faculty -> null
            live -> parseCachedFacultyPortal(prefs.cachedFacultyPortalJson)
            else -> parseCachedFacultyPortal(prefs.cachedFacultyPortalJson) ?: SampleFacultyPortal
        }
        val adminData = when {
            account?.role != PortalRole.Admin -> null
            live -> parseCachedAdminPortal(prefs.cachedAdminPortalJson)
            else -> parseCachedAdminPortal(prefs.cachedAdminPortalJson) ?: SampleAdminPortal
        }
        val notices = parseCachedNotificationSummary(prefs.cachedNotificationSummaryJson)
        val localGateScansToday = readLocalGateScanCountForDate(prefs.localGateScanCounter, todayIso)

        val rawLogo = InstitutionIconStore.loadCachedBitmap(appContext, institution.iconUrl)
        val boundedLogo = rawLogo?.let(::downscaleLogoIfNeeded)

        val snapshot = WidgetInputSnapshot(
            institutionName = institution.name,
            institutionShortCode = institution.shortCode,
            account = account,
            isLiveSession = live,
            biometricLockEnabled = prefs.biometricLockEnabled,
            capabilities = institution.capabilities,
            lastSyncedLabel = prefs.lastSyncedAt,
            isoDayOfWeek = isoDay,
            nowMinutes = nowMin,
            localGateScansToday = localGateScansToday,
            studentData = studentData,
            studentDueSoon = studentDueSoon,
            facultyData = facultyData,
            adminData = adminData,
            notices = notices,
        )
        return WidgetContextBundle(
            snapshot = snapshot,
            institution = institution,
            appTheme = prefs.appTheme,
            themePreference = prefs.themePreference,
            logoBitmap = boundedLogo,
        )
    }

    /**
     * Performs a safe, bounded background sync when the user taps a widget's ↻ refresh button.
     * Respects `offlineOnlyMode` and Android 17+ `ACCESS_LOCAL_NETWORK` permission checks.
     */
    suspend fun refreshFromNetworkIfEligible(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val prefs = SharedPreferencesAppPreferences(appContext)
        if (prefs.offlineOnlyMode) return@withContext

        val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
        val token = prefs.authToken?.trim().orEmpty()
        val account = resolvePersistedAccount(prefs) ?: return@withContext
        if (institution.isDemo || institution.serverUrl.isBlank() || token.isBlank()) {
            return@withContext
        }
        if (isLocalNetworkUrl(institution.serverUrl) && !hasLocalNetworkPermission(appContext)) {
            return@withContext
        }

        when (account.role) {
            PortalRole.Student -> {
                when (
                    val res = fetchStudentPortalFromServer(
                        serverUrl = institution.serverUrl,
                        token = token,
                        fallbackAccount = account,
                        ifNoneMatch = prefs.cachedPortalEtag,
                    )
                ) {
                    is KoPortalSyncResult.Success -> {
                        prefs.cachedStudentPortalJson = res.rawJson
                        prefs.cachedAccountJson = serializeAccountCache(res.account)
                        prefs.cachedPortalEtag = res.etag
                        prefs.lastSyncedAt = res.syncedAt
                        if (res.data.dueSoon.isNotEmpty() || !institution.supports(KoCapabilities.LMS_CLASSROOM)) {
                            prefs.cachedStudentDueSoonJson = serializeStudentDueSoonCache(res.data.dueSoon)
                        }
                    }
                    is KoPortalSyncResult.NotModified -> {
                        prefs.lastSyncedAt = res.syncedAt
                    }
                    is KoPortalSyncResult.Failure -> Unit
                }
                if (institution.supports(KoCapabilities.LMS_CLASSROOM)) {
                    when (val clsRes = fetchStudentClassesOverview(institution.serverUrl, token)) {
                        is KoApiResult.Success -> {
                            prefs.cachedStudentDueSoonJson = serializeStudentDueSoonCache(clsRes.value.dueSoon)
                        }
                        is KoApiResult.Failure -> Unit
                    }
                }
            }

            PortalRole.Faculty -> {
                when (
                    val res = fetchFacultyPortalFromServer(
                        serverUrl = institution.serverUrl,
                        token = token,
                        fallbackAccount = account,
                        ifNoneMatch = prefs.cachedPortalEtag,
                    )
                ) {
                    is KoPortalSyncResult.Success -> {
                        prefs.cachedFacultyPortalJson = res.rawJson
                        prefs.cachedAccountJson = serializeAccountCache(res.account)
                        prefs.cachedPortalEtag = res.etag
                        prefs.lastSyncedAt = res.syncedAt
                    }
                    is KoPortalSyncResult.NotModified -> {
                        prefs.lastSyncedAt = res.syncedAt
                    }
                    is KoPortalSyncResult.Failure -> Unit
                }
            }

            PortalRole.Admin -> {
                when (
                    val res = fetchAdminPortalFromServer(
                        serverUrl = institution.serverUrl,
                        token = token,
                        fallbackAccount = account,
                        ifNoneMatch = prefs.cachedPortalEtag,
                    )
                ) {
                    is KoPortalSyncResult.Success -> {
                        prefs.cachedAdminPortalJson = res.rawJson
                        prefs.cachedAccountJson = serializeAccountCache(res.account)
                        prefs.cachedPortalEtag = res.etag
                        prefs.lastSyncedAt = res.syncedAt
                    }
                    is KoPortalSyncResult.NotModified -> {
                        prefs.lastSyncedAt = res.syncedAt
                    }
                    is KoPortalSyncResult.Failure -> Unit
                }
            }
        }

        // Auto-flush persisted offline mutations and refresh widget notification badges in the background.
        runCatching {
            val queue = OfflineMutationQueueController(prefs)
            if (queue.pending.isNotEmpty()) {
                queue.flush(
                    serverUrl = institution.serverUrl,
                    token = token,
                    isNetworkAvailable = { true },
                )
            }
        }
        runCatching {
            refreshNotificationSummaryCache(prefs, institution.serverUrl, token)
        }
    }

    private suspend fun refreshNotificationSummaryCache(
        prefs: SharedPreferencesAppPreferences,
        serverUrl: String,
        token: String,
    ) {
        when (val res = fetchNotificationInbox(serverUrl, token, status = "all", perPage = 10, page = 1)) {
            is KoApiResult.Success -> {
                val summary = WidgetNoticeSummary(
                    unreadCount = res.value.unreadCount,
                    items = res.value.items.take(6).map { item ->
                        WidgetNoticeItem(
                            id = item.id,
                            title = item.title,
                            subtitle = item.message.ifBlank { item.createdAt },
                            badge = if (item.isUnread) "New" else "",
                            unread = item.isUnread,
                        )
                    },
                )
                prefs.cachedNotificationSummaryJson = serializeNotificationSummaryCache(summary)
            }
            is KoApiResult.Failure -> Unit
        }
    }

    internal fun shortcutIconForKey(iconKey: String): Int = when (iconKey.trim().lowercase(Locale.US)) {
        "schedule" -> R.drawable.ic_widget_schedule
        "grades" -> R.drawable.ic_widget_grades
        "finance" -> R.drawable.ic_widget_finance
        "campus_id" -> R.drawable.ic_widget_badge
        "classwork" -> R.drawable.ic_widget_assignment
        "grading" -> R.drawable.ic_widget_grading
        "inbox" -> R.drawable.ic_widget_inbox
        "scanner" -> R.drawable.ic_widget_scanner
        "alerts" -> R.drawable.ic_widget_alerts
        "sysops" -> R.drawable.ic_widget_sysops
        "classes" -> R.drawable.ic_widget_classes
        else -> R.mipmap.ic_launcher_round
    }

    /**
     * Schedules a single lightweight alarm at the next class start/end boundary today so live
     * Student and Faculty countdown widgets roll over promptly without heavy background polling.
     */
    fun scheduleNextClassBoundaryRefresh(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val bundle = loadWidgetContextSnapshot(appContext)
        val snap = bundle.snapshot
        val role = snap.account?.role

        val (nextMinute, hasAnySessions) = when (role) {
            PortalRole.Student -> {
                val sessions = snap.studentData?.courses.orEmpty().flatMap { c ->
                    c.sessions.mapNotNull { WidgetClockResolver.toTimedSession(it, c.code) }
                }
                WidgetClockResolver.nextBoundaryMinutesToday(snap.isoDayOfWeek, snap.nowMinutes, sessions) to
                    sessions.isNotEmpty()
            }
            PortalRole.Faculty -> {
                val sessions = snap.facultyData?.sections.orEmpty().flatMap { s ->
                    s.sessions.mapNotNull { WidgetClockResolver.toTimedSession(it, s.code) }
                }
                WidgetClockResolver.nextBoundaryMinutesToday(snap.isoDayOfWeek, snap.nowMinutes, sessions) to
                    sessions.isNotEmpty()
            }
            else -> null to false
        }

        val pending = PendingIntent.getBroadcast(
            appContext,
            BOUNDARY_ALARM_REQUEST_CODE,
            Intent(appContext, KoWidgetBoundaryReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val nowMillis = System.currentTimeMillis()
        val triggerAt = computeNextBoundaryTriggerAtMillis(
            nowCalendar = Calendar.getInstance().apply { timeInMillis = nowMillis },
            nextBoundaryMinuteToday = nextMinute,
            hasAnyScheduledSessions = hasAnySessions,
        )
        if (triggerAt == null) {
            alarmManager.cancel(pending)
            return
        }
        if (triggerAt <= nowMillis + 5_000L) return

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pending)
    }

    /**
     * Resolves student due-soon items for widget rendering, distinguishing an authoritative empty
     * JSON cache (`"[]"`, written after all assignments are submitted) from a missing cache (`null`).
     */
    internal fun resolveWidgetStudentDueSoon(
        cachedDueSoonJson: String?,
        portalDueSoon: List<StudentDueSoonItem>,
        isLive: Boolean,
        demoFallback: () -> List<StudentDueSoonItem>,
    ): Pair<List<StudentDueSoonItem>, Boolean> {
        val parsedCache = parseCachedStudentDueSoonOrNull(cachedDueSoonJson)
        if (parsedCache != null) {
            return parsedCache to true
        }
        val resolved = when {
            portalDueSoon.isNotEmpty() -> portalDueSoon
            !isLive -> demoFallback()
            else -> emptyList()
        }
        return resolved to false
    }

    /**
     * Computes the epoch millis for the next class-boundary or midnight rollover alarm.
     * Returns `null` when there are no scheduled sessions to track.
     */
    internal fun computeNextBoundaryTriggerAtMillis(
        nowCalendar: Calendar,
        nextBoundaryMinuteToday: Int?,
        hasAnyScheduledSessions: Boolean,
    ): Long? {
        if (!hasAnyScheduledSessions && nextBoundaryMinuteToday == null) return null
        val triggerCal = (nowCalendar.clone() as Calendar)
        if (nextBoundaryMinuteToday != null) {
            triggerCal.set(Calendar.HOUR_OF_DAY, nextBoundaryMinuteToday / 60)
            triggerCal.set(Calendar.MINUTE, nextBoundaryMinuteToday % 60)
            triggerCal.set(Calendar.SECOND, 5)
            triggerCal.set(Calendar.MILLISECOND, 0)
        } else {
            // Roll over promptly after midnight so 7-day schedule highlights & morning classes update on time.
            triggerCal.add(Calendar.DAY_OF_YEAR, 1)
            triggerCal.set(Calendar.HOUR_OF_DAY, 0)
            triggerCal.set(Calendar.MINUTE, 0)
            triggerCal.set(Calendar.SECOND, 10)
            triggerCal.set(Calendar.MILLISECOND, 0)
        }
        return triggerCal.timeInMillis
    }

    private fun resolvePersistedAccount(prefs: SharedPreferencesAppPreferences): PortalAccount? {
        val accountId = prefs.signedInAccount?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return parseCachedAccount(prefs.cachedAccountJson) ?: PortalDirectory.resolve(accountId)
    }

    private fun isLiveSession(
        prefs: SharedPreferencesAppPreferences,
        institution: InstitutionBrandConfig,
    ): Boolean = !institution.isDemo && institution.serverUrl.isNotBlank() && !prefs.authToken.isNullOrBlank()

    private fun hasLocalNetworkPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 37) return true
        return ContextCompat.checkSelfPermission(
            context,
            "android.permission.ACCESS_LOCAL_NETWORK",
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun calendarDayToIsoDayOfWeek(calendarDay: Int): Int = when (calendarDay) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        else -> 7
    }

    private fun currentIsoDate(date: Date = Date()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    private fun downscaleLogoIfNeeded(bitmap: Bitmap): Bitmap {
        if (bitmap.width <= MAX_WIDGET_LOGO_PX && bitmap.height <= MAX_WIDGET_LOGO_PX) return bitmap
        val scale = MAX_WIDGET_LOGO_PX.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
        val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}

/** Triggers a lightweight widget refresh at the exact start/end of a scheduled class session. */
class KoWidgetBoundaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                KoWidgetManager.installBridge(context)
                KoWidgetManager.updateAllActiveWidgets(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/** Re-reconciles dynamic role-exclusive widget receivers after device reboot or app update. */
class KoWidgetBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    KoWidgetManager.installBridge(context)
                    KoWidgetManager.syncFromPreferences(context)
                    KoWidgetManager.updateAllActiveWidgets(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

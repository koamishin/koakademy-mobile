package com.example.myapplication

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.isLocalNetworkUrl
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.server.saveInstitutionConfig
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.KoPortalSyncResult
import com.example.myapplication.ui.KoWidgetBridge
import com.example.myapplication.ui.OfflineMutationQueueController
import com.example.myapplication.ui.PlatformBackgroundRelockEffect
import com.example.myapplication.ui.PortalSyncState
import com.example.myapplication.ui.ensureLocalNetworkAccess
import com.example.myapplication.ui.fetchAdminPortalFromServer
import com.example.myapplication.ui.fetchFacultyPortalFromServer
import com.example.myapplication.ui.configureKoClientIdentity
import com.example.myapplication.ui.fetchStudentPortalFromServer
import com.example.myapplication.ui.fetchUserProfile
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.logoutFromKoAkademy
import com.example.myapplication.ui.unregisterPushDeviceToken
import com.example.myapplication.ui.parseCachedAccount
import com.example.myapplication.ui.parseCachedAdminPortal
import com.example.myapplication.ui.parseCachedFacultyPortal
import com.example.myapplication.ui.parseCachedStudentPortal
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sendPresenceHeartbeat
import com.example.myapplication.ui.serializeAccountCache
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.onboarding.FindSchoolScreen
import com.example.myapplication.ui.onboarding.OnboardingScreen
import com.example.myapplication.ui.portal.IncomingSharePayload
import com.example.myapplication.ui.portal.PortalScreen
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.ServerConnectSheet
import com.example.myapplication.ui.profile.ProfileScreen
import com.example.myapplication.ui.profile.ProfileTab
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.update.AppUpdateHost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface Destination {
    data object Onboarding : Destination
    data object FindSchool : Destination
    data object Login : Destination
    data class Home(val account: String) : Destination
    data class Profile(
        val account: String,
        val initialTab: ProfileTab = ProfileTab.Personal,
    ) : Destination
}

/**
 * Holds the current screen and mirrors session changes into [AppPreferences] so the
 * onboarding tour only appears on the first start and the signed-in account survives restarts.
 */
private class AppSession(
    private val preferences: AppPreferences,
    private val brand: WhiteLabelBrand,
) {

    var destination by mutableStateOf(initialDestination(preferences))
        private set

    fun completeOnboarding() {
        preferences.hasCompletedOnboarding = true
        destination = Destination.Login
    }

    fun completeSchoolDiscovery() {
        destination = Destination.Login
    }

    fun signIn(account: String) {
        preferences.signedInAccount = account
        destination = Destination.Home(account)
    }

    fun signOut() {
        preferences.signedInAccount = null
        destination = Destination.Login
    }

    fun openProfile(account: String, initialTab: ProfileTab = ProfileTab.Personal) {
        destination = Destination.Profile(account, initialTab)
    }

    fun closeProfile(account: String) {
        destination = Destination.Home(account)
    }
}

private fun initialDestination(preferences: AppPreferences): Destination {
    val account = preferences.signedInAccount
    return when {
        account != null -> Destination.Home(account)
        !preferences.hasCompletedOnboarding -> Destination.Onboarding
        else -> Destination.Login
    }
}

@Composable
fun App(
    preferences: AppPreferences,
    brand: WhiteLabelBrand = WhiteLabelBrand(),
    pendingConnectUrl: String? = null,
    onConsumeConnectUrl: () -> Unit = {},
    pendingMagicLink: MagicLinkTarget? = null,
    onConsumeMagicLink: () -> Unit = {},
    pendingSocialCallback: SocialCallbackTarget? = null,
    onConsumeSocialCallback: () -> Unit = {},
    pendingPushTarget: PushDeepLinkTarget? = null,
    onConsumePushTarget: () -> Unit = {},
    pendingIncomingShare: IncomingSharePayload? = null,
    onConsumeIncomingShare: () -> Unit = {},
    onDarkThemeChange: (Boolean) -> Unit = {},
    onInstitutionChanged: (InstitutionBrandConfig) -> Unit = {},
) {
    val platformActions = rememberPlatformActions()
    val mutationQueue = remember(preferences) { OfflineMutationQueueController(preferences) }
    var updateCheckNonce by remember { mutableIntStateOf(0) }
    var themePreference by remember { mutableStateOf(preferences.themePreference) }
    var appTheme by remember { mutableStateOf(preferences.appTheme) }
    var biometricLockEnabled by remember { mutableStateOf(preferences.biometricLockEnabled) }
    var defaultInstitution by remember(preferences, brand) {
        mutableStateOf(preferences.loadInstitutionConfig(brand))
    }
    var institution by remember(preferences, brand) {
        mutableStateOf(defaultInstitution)
    }
    var authToken by remember(preferences) { mutableStateOf(preferences.authToken) }
    var liveAccount by remember(preferences) {
        mutableStateOf(parseCachedAccount(preferences.cachedAccountJson))
    }
    var liveStudentData by remember(preferences) { mutableStateOf<StudentPortalData?>(null) }
    var liveFacultyData by remember(preferences) { mutableStateOf<FacultyPortalData?>(null) }
    var liveAdminData by remember(preferences) { mutableStateOf<AdminPortalData?>(null) }
    var offlineOnlyMode by remember(preferences) {
        mutableStateOf(preferences.offlineOnlyMode)
    }
    var lastSyncedAt by remember(preferences) {
        mutableStateOf(preferences.lastSyncedAt)
    }
    var liveAvatarUrl by remember { mutableStateOf<String?>(null) }
    var localDemoAvatarBytes by remember { mutableStateOf<ByteArray?>(null) }
    var manualSyncNonce by remember { mutableIntStateOf(0) }
    var silentSyncNonce by remember { mutableIntStateOf(0) }
    var syncState by remember {
        mutableStateOf<PortalSyncState>(
            when {
                defaultInstitution.isDemo || defaultInstitution.serverUrl.isBlank() -> PortalSyncState.Demo
                preferences.offlineOnlyMode -> PortalSyncState.OfflineCached(
                    syncedAt = preferences.lastSyncedAt,
                    reason = "Offline mode · Tap Fetch latest when online",
                )
                !platformActions.isNetworkAvailable() -> PortalSyncState.OfflineCached(
                    syncedAt = preferences.lastSyncedAt,
                    reason = "Offline · Showing saved campus data",
                )
                else -> PortalSyncState.Syncing
            },
        )
    }
    var showServerConnect by remember { mutableStateOf(false) }
    val appScope = rememberCoroutineScope()
    val darkTheme = when (themePreference) {
        ThemePreference.System -> isSystemInDarkTheme()
        ThemePreference.Light -> false
        ThemePreference.Dark -> true
    }

    // Configure client identity synchronously during composition so no early API call
    // can ever race ahead and report fallback CURRENT_MOBILE_VERSION ("1.0.0").
    remember(brand.appVersionName, brand.isLocked) {
        configureKoClientIdentity(
            appVersion = brand.appVersionName,
            isWhitelabel = brand.isLocked,
        )
    }

    LaunchedEffect(institution.serverUrl, institution.isDemo, authToken, brand.appVersionName, brand.isLocked) {
        configureKoClientIdentity(
            appVersion = brand.appVersionName,
            isWhitelabel = brand.isLocked,
        )
        val token = authToken?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        if (institution.isDemo || institution.serverUrl.isBlank()) return@LaunchedEffect
        while (true) {
            delay(2 * 60_000L)
            if (!preferences.offlineOnlyMode && platformActions.isNetworkAvailable()) {
                sendPresenceHeartbeat(institution.serverUrl, token)
            }
        }
    }

    LaunchedEffect(institution) {
        platformActions.applyInstitutionAppIdentity(institution, updateLauncherIcon = false)
        if (!institution.isDemo && isLocalNetworkUrl(institution.serverUrl) && !platformActions.hasLocalNetworkPermission()) {
            if (platformActions.ensureLocalNetworkAccess(institution.serverUrl)) {
                manualSyncNonce++
            }
        }
    }

    LaunchedEffect(pendingConnectUrl) {
        if (pendingConnectUrl != null && !brand.isLocked) {
            showServerConnect = true
        }
    }

    LaunchedEffect(authToken, institution.serverUrl, institution.isDemo, liveAccount?.role, liveStudentData?.avatarUrl) {
        val token = authToken
        if (institution.isDemo || institution.serverUrl.isBlank() || token.isNullOrBlank()) {
            liveAvatarUrl = null
            return@LaunchedEffect
        }
        val portalAvatar = liveStudentData?.avatarUrl?.takeIf { it.isNotBlank() }
        if (portalAvatar != null) {
            liveAvatarUrl = portalAvatar
            return@LaunchedEffect
        }
        if (liveAccount?.role == PortalRole.Student && liveStudentData == null) {
            return@LaunchedEffect
        }
        when (val res = fetchUserProfile(institution.serverUrl, token)) {
            is KoApiResult.Success -> liveAvatarUrl = res.value.avatarUrl
            is KoApiResult.Failure -> Unit
        }
    }

    fun applyInstitution(
        selected: InstitutionBrandConfig,
        setAsDefault: Boolean,
        onStatus: (String) -> Unit = {},
    ) {
        val serverChanged = institution.serverUrl != selected.serverUrl
        institution = selected
        if (serverChanged) {
            preferences.authToken = null
            preferences.cachedAccountJson = null
            preferences.cachedStudentPortalJson = null
            preferences.cachedFacultyPortalJson = null
            preferences.cachedAdminPortalJson = null
            preferences.cachedStudentDueSoonJson = null
            preferences.cachedNotificationSummaryJson = null
            preferences.cachedPortalEtag = null
            preferences.lastSyncedAt = null
            preferences.calendarSyncedTermKey = null
            preferences.calendarSyncedHash = null
            preferences.calendarLastSyncedLabel = null
            preferences.localGateScanCounter = null
            preferences.submissionDraftsJson = null
            preferences.pinnedAttachmentsJson = null
            preferences.cachedAdminDeltaJson = null
            preferences.customCommentBankJson = null
            mutationQueue.clearAll()
            platformActions.clearSensitiveFileCaches()
            authToken = null
            liveAccount = null
            liveStudentData = null
            liveFacultyData = null
            liveAdminData = null
            liveAvatarUrl = null
            localDemoAvatarBytes = null
            lastSyncedAt = null
            syncState = if (selected.isDemo || selected.serverUrl.isBlank()) {
                PortalSyncState.Demo
            } else {
                PortalSyncState.Syncing
            }
        }
        if (appTheme != AppTheme.KoAkademy) {
            preferences.appTheme = AppTheme.KoAkademy
            appTheme = AppTheme.KoAkademy
        }
        if (setAsDefault && !brand.isLocked) {
            preferences.saveInstitutionConfig(selected)
            defaultInstitution = selected
            platformActions.applyInstitutionAppIdentity(
                config = selected,
                updateLauncherIcon = true,
                onStatus = onStatus,
            )
            onInstitutionChanged(selected)
        } else {
            platformActions.applyInstitutionAppIdentity(
                config = selected,
                updateLauncherIcon = false,
            )
            onStatus("Previewing \"${selected.name}\" for this session")
        }
        KoWidgetBridge.refreshAll()
    }

    SideEffect {
        onDarkThemeChange(darkTheme)
    }

    AppTheme(
        theme = appTheme,
        darkTheme = darkTheme,
        schoolBrandHex = institution.primaryColorHex,
    ) {
        if (brand.allowSelfUpdate) {
            AppUpdateHost(
                platformActions = platformActions,
                preferences = preferences,
                updateRepo = brand.updateRepo,
                currentVersion = brand.appVersionName,
                manualCheckNonce = updateCheckNonce,
            )
        }
        val session = remember(preferences, brand) { AppSession(preferences, brand) }
        val activeAccountId = when (val d = session.destination) {
            is Destination.Home -> d.account
            is Destination.Profile -> d.account
            else -> null
        }
        val activeResolvedRole: PortalRole? = remember(activeAccountId, liveAccount, institution.isDemo, authToken) {
            val signedIn = activeAccountId ?: return@remember null
            val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
            if (isLive) {
                (liveAccount ?: PortalDirectory.resolve(signedIn)).role
            } else {
                PortalDirectory.resolve(signedIn).role
            }
        }
        LaunchedEffect(activeResolvedRole) {
            KoWidgetBridge.syncRole(activeResolvedRole)
            KoWidgetBridge.refreshAll()
        }
        val portalState = remember(activeAccountId) { PortalSessionState() }

        LaunchedEffect(biometricLockEnabled, activeAccountId) {
            platformActions.setSecureWindow(biometricLockEnabled && activeAccountId != null)
        }

        PlatformBackgroundRelockEffect(
            enabled = biometricLockEnabled && activeAccountId != null,
            onRelock = { portalState.sensitiveAreaUnlocked = false },
        )

        fun hasCachedDataForRole(role: PortalRole): Boolean = when (role) {
            PortalRole.Student -> liveStudentData != null
            PortalRole.Faculty -> liveFacultyData != null
            PortalRole.Admin -> liveAdminData != null
        }

        LaunchedEffect(activeAccountId, institution.serverUrl, institution.isDemo, authToken, manualSyncNonce, offlineOnlyMode) {
            val currentServer = institution.serverUrl
            val token = authToken
            val signedIn = activeAccountId
            if (signedIn == null) return@LaunchedEffect
            if (institution.isDemo || currentServer.isBlank() || token.isNullOrBlank()) {
                syncState = PortalSyncState.Demo
                return@LaunchedEffect
            }

            val fallback = liveAccount ?: PortalDirectory.resolve(signedIn)

            // Hydrate only the active role's cached portal JSON off the main UI thread before sync.
            when (fallback.role) {
                PortalRole.Student -> if (liveStudentData == null) {
                    val cached = withContext(Dispatchers.Default) {
                        parseCachedStudentPortal(preferences.cachedStudentPortalJson)
                    }
                    if (cached != null) {
                        liveStudentData = cached
                        cached.avatarUrl?.takeIf { it.isNotBlank() }?.let { liveAvatarUrl = it }
                    }
                }
                PortalRole.Faculty -> if (liveFacultyData == null) {
                    val cached = withContext(Dispatchers.Default) {
                        parseCachedFacultyPortal(preferences.cachedFacultyPortalJson)
                    }
                    if (cached != null) {
                        liveFacultyData = cached
                    }
                }
                PortalRole.Admin -> if (liveAdminData == null) {
                    val cached = withContext(Dispatchers.Default) {
                        parseCachedAdminPortal(preferences.cachedAdminPortalJson)
                    }
                    if (cached != null) {
                        liveAdminData = cached
                    }
                }
            }

            val hasCache = hasCachedDataForRole(fallback.role)
            val isManualSync = manualSyncNonce > 0

            if (offlineOnlyMode && hasCache && !isManualSync) {
                syncState = PortalSyncState.OfflineCached(
                    syncedAt = lastSyncedAt,
                    reason = "Offline mode · Tap Fetch latest when online",
                )
                return@LaunchedEffect
            }

            if (!platformActions.isNetworkAvailable()) {
                syncState = if (hasCache) {
                    PortalSyncState.OfflineCached(
                        syncedAt = lastSyncedAt,
                        reason = "Offline · Showing saved campus data",
                    )
                } else {
                    val offlineErr = com.example.myapplication.ui.KoApiError(
                        category = com.example.myapplication.ui.KoErrorCategory.NoInternet,
                        headline = "No internet connection",
                        detail = "You're offline. Connect to the internet once to download your campus data.",
                        suggestion = "Turn on Wi-Fi or mobile data, then tap Retry.",
                    )
                    PortalSyncState.Error(offlineErr.detail, error = offlineErr)
                }
                return@LaunchedEffect
            }

            syncState = PortalSyncState.Syncing
            val etagHeader = if (hasCache) preferences.cachedPortalEtag else null
            when (fallback.role) {
                PortalRole.Student -> {
                    when (val res = fetchStudentPortalFromServer(currentServer, token, fallback, ifNoneMatch = etagHeader)) {
                        is KoPortalSyncResult.Success -> {
                            liveStudentData = res.data
                            liveAccount = res.account
                            res.data.avatarUrl?.takeIf { it.isNotBlank() }?.let { liveAvatarUrl = it }
                            preferences.cachedStudentPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.syncRole(res.account.role)
                            KoWidgetBridge.refreshAll()
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Updated · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.NotModified -> {
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Up to date · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveStudentData != null) {
                                PortalSyncState.OfflineCached(lastSyncedAt, res.message, error = res.error)
                            } else {
                                PortalSyncState.Error(res.message, error = res.error)
                            }
                        }
                    }
                }
                PortalRole.Faculty -> {
                    when (val res = fetchFacultyPortalFromServer(currentServer, token, fallback, ifNoneMatch = etagHeader)) {
                        is KoPortalSyncResult.Success -> {
                            liveFacultyData = res.data
                            liveAccount = res.account
                            preferences.cachedFacultyPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.syncRole(res.account.role)
                            KoWidgetBridge.refreshAll()
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Updated · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.NotModified -> {
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Up to date · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveFacultyData != null) {
                                PortalSyncState.OfflineCached(lastSyncedAt, res.message, error = res.error)
                            } else {
                                PortalSyncState.Error(res.message, error = res.error)
                            }
                        }
                    }
                }
                PortalRole.Admin -> {
                    when (val res = fetchAdminPortalFromServer(currentServer, token, fallback, ifNoneMatch = etagHeader)) {
                        is KoPortalSyncResult.Success -> {
                            liveAdminData = res.data
                            liveAccount = res.account
                            preferences.cachedAdminPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.syncRole(res.account.role)
                            KoWidgetBridge.refreshAll()
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Updated · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.NotModified -> {
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            syncState = if (offlineOnlyMode) {
                                PortalSyncState.OfflineCached(res.syncedAt, "Up to date · Offline mode active")
                            } else {
                                PortalSyncState.Synced(res.syncedAt)
                            }
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveAdminData != null) {
                                PortalSyncState.OfflineCached(lastSyncedAt, res.message, error = res.error)
                            } else {
                                PortalSyncState.Error(res.message, error = res.error)
                            }
                        }
                    }
                }
            }
        }

        // Silent post-mutation background portal refresh so Pulse KPIs and tab badges stay synced
        // without flashing a loading banner or requiring manual pull-to-refresh.
        LaunchedEffect(silentSyncNonce) {
            if (silentSyncNonce <= 0) return@LaunchedEffect
            val currentServer = institution.serverUrl
            val token = authToken
            val signedIn = activeAccountId
            if (signedIn == null || institution.isDemo || currentServer.isBlank() || token.isNullOrBlank()) return@LaunchedEffect
            if (offlineOnlyMode || !platformActions.isNetworkAvailable()) return@LaunchedEffect

            val fallback = liveAccount ?: PortalDirectory.resolve(signedIn)
            when (fallback.role) {
                PortalRole.Admin -> {
                    when (val res = fetchAdminPortalFromServer(currentServer, token, fallback, ifNoneMatch = null)) {
                        is KoPortalSyncResult.Success -> {
                            liveAdminData = res.data
                            liveAccount = res.account
                            preferences.cachedAdminPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.refreshAll()
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        else -> Unit
                    }
                }
                PortalRole.Student -> {
                    when (val res = fetchStudentPortalFromServer(currentServer, token, fallback, ifNoneMatch = null)) {
                        is KoPortalSyncResult.Success -> {
                            liveStudentData = res.data
                            liveAccount = res.account
                            res.data.avatarUrl?.takeIf { it.isNotBlank() }?.let { liveAvatarUrl = it }
                            preferences.cachedStudentPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.refreshAll()
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        else -> Unit
                    }
                }
                PortalRole.Faculty -> {
                    when (val res = fetchFacultyPortalFromServer(currentServer, token, fallback, ifNoneMatch = null)) {
                        is KoPortalSyncResult.Success -> {
                            liveFacultyData = res.data
                            liveAccount = res.account
                            preferences.cachedFacultyPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.cachedPortalEtag = res.etag
                            preferences.lastSyncedAt = res.syncedAt
                            lastSyncedAt = res.syncedAt
                            KoWidgetBridge.refreshAll()
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Auto-drain persisted offline mutation queue when campus connectivity returns.
        LaunchedEffect(
            mutationQueue.pending.size,
            institution.serverUrl,
            institution.isDemo,
            authToken,
            offlineOnlyMode,
            manualSyncNonce,
        ) {
            val currentServer = institution.serverUrl
            val token = authToken
            if (mutationQueue.pending.isEmpty()) return@LaunchedEffect
            if (institution.isDemo || currentServer.isBlank() || token.isNullOrBlank() || offlineOnlyMode) {
                return@LaunchedEffect
            }
            while (mutationQueue.pending.isNotEmpty() && !offlineOnlyMode) {
                if (platformActions.isNetworkAvailable()) {
                    val synced = mutationQueue.flush(
                        serverUrl = currentServer,
                        token = token,
                        isNetworkAvailable = { platformActions.isNetworkAvailable() },
                        onAnySynced = { silentSyncNonce++ },
                    )
                    if (synced > 0 && mutationQueue.pending.isEmpty()) break
                }
                delay(12_000L)
            }
        }

        fun signOutCleanly() {
            val tokenToRevoke = authToken
            val serverToRevoke = institution.serverUrl
            if (!tokenToRevoke.isNullOrBlank() && serverToRevoke.isNotBlank()) {
                appScope.launch {
                    runCatching { unregisterPushDeviceToken(serverToRevoke, tokenToRevoke) }
                    logoutFromKoAkademy(serverToRevoke, tokenToRevoke)
                }
            }
            platformActions.syncNotifications(
                config = NotificationSyncConfig(
                    notifyClasses = false,
                    notifyGrades = false,
                    notifyAnnouncements = false,
                    notifyDues = false,
                    isFaculty = false,
                    nextClassTitle = null,
                    nextClassRoom = null,
                    nextClassStart = null,
                ),
                requestPermissionIfNeeded = false,
            )
            preferences.authToken = null
            preferences.cachedAccountJson = null
            preferences.cachedStudentPortalJson = null
            preferences.cachedFacultyPortalJson = null
            preferences.cachedAdminPortalJson = null
            preferences.cachedStudentDueSoonJson = null
            preferences.cachedNotificationSummaryJson = null
            preferences.cachedPortalEtag = null
            preferences.lastSyncedAt = null
            preferences.calendarSyncedTermKey = null
            preferences.calendarSyncedHash = null
            preferences.calendarLastSyncedLabel = null
            preferences.localGateScanCounter = null
            preferences.submissionDraftsJson = null
            preferences.pinnedAttachmentsJson = null
            preferences.cachedAdminDeltaJson = null
            preferences.customCommentBankJson = null
            mutationQueue.clearAll()
            platformActions.clearSensitiveFileCaches()
            platformActions.setSecureWindow(false)
            portalState.sensitiveAreaUnlocked = false
            authToken = null
            liveAccount = null
            liveStudentData = null
            liveFacultyData = null
            liveAdminData = null
            liveAvatarUrl = null
            localDemoAvatarBytes = null
            lastSyncedAt = null
            manualSyncNonce = 0
            syncState = PortalSyncState.Demo
            session.signOut()
            KoWidgetBridge.syncRole(null)
            KoWidgetBridge.refreshAll()
        }

        // A magic link or social callback opened while already signed in is stale; drop it.
        LaunchedEffect(pendingMagicLink, pendingSocialCallback, session.destination) {
            if (session.destination is Destination.Home) {
                if (pendingMagicLink != null) onConsumeMagicLink()
                if (pendingSocialCallback != null) onConsumeSocialCallback()
            }
        }

        AnimatedContent(
            targetState = session.destination,
            transitionSpec = {
                if (targetState is Destination.Profile) {
                    (slideInHorizontally(tween(260)) { width -> width / 8 } + fadeIn(tween(200)))
                        .togetherWith(fadeOut(tween(140)))
                } else {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                }
            },
            label = "appScreen",
        ) { destination ->
            when (destination) {
                Destination.Onboarding -> OnboardingScreen(
                    fallbackBrand = brand,
                    onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
                    onPreviewInstitution = { preview ->
                        applyInstitution(preview, setAsDefault = false)
                    },
                    onSelectInstitution = { chosen ->
                        applyInstitution(chosen, setAsDefault = true)
                        session.completeOnboarding()
                    },
                    onFinished = session::completeOnboarding,
                )
                Destination.FindSchool -> FindSchoolScreen(
                    fallbackBrand = brand,
                    onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
                    onPreviewInstitution = { preview ->
                        applyInstitution(preview, setAsDefault = false)
                    },
                    onSelectInstitution = { chosen ->
                        applyInstitution(chosen, setAsDefault = true)
                        session.completeSchoolDiscovery()
                    },
                )
                Destination.Login -> LoginScreen(
                    institution = institution,
                    canChangeServer = !brand.isLocked,
                    onChangeServer = { showServerConnect = true },
                    pendingMagicLink = pendingMagicLink,
                    onConsumeMagicLink = onConsumeMagicLink,
                    pendingSocialCallback = pendingSocialCallback,
                    onConsumeSocialCallback = onConsumeSocialCallback,
                    onSignIn = { accountId ->
                        preferences.authToken = null
                        preferences.cachedAccountJson = null
                        preferences.cachedStudentPortalJson = null
                        preferences.cachedFacultyPortalJson = null
                        preferences.cachedAdminPortalJson = null
                        preferences.cachedStudentDueSoonJson = null
                        preferences.cachedNotificationSummaryJson = null
                        authToken = null
                        liveAccount = null
                        liveStudentData = null
                        liveFacultyData = null
                        liveAdminData = null
                        syncState = PortalSyncState.Demo
                        session.signIn(accountId)
                        KoWidgetBridge.syncRole(PortalDirectory.resolve(accountId).role)
                        KoWidgetBridge.refreshAll()
                    },
                    onLiveSignIn = { result ->
                        val previousAccount = preferences.signedInAccount
                            ?: parseCachedAccount(preferences.cachedAccountJson)?.id
                        val sameAccount = previousAccount != null &&
                            previousAccount.equals(result.account.id, ignoreCase = true)
                        preferences.authToken = result.token
                        preferences.cachedAccountJson = result.accountJson
                        if (!sameAccount) {
                            preferences.cachedStudentPortalJson = null
                            preferences.cachedFacultyPortalJson = null
                            preferences.cachedAdminPortalJson = null
                            preferences.cachedStudentDueSoonJson = null
                            preferences.cachedNotificationSummaryJson = null
                            preferences.cachedPortalEtag = null
                            preferences.lastSyncedAt = null
                            preferences.calendarSyncedTermKey = null
                            preferences.calendarSyncedHash = null
                            preferences.calendarLastSyncedLabel = null
                            preferences.localGateScanCounter = null
                            preferences.submissionDraftsJson = null
                            preferences.pinnedAttachmentsJson = null
                            preferences.cachedAdminDeltaJson = null
                            preferences.customCommentBankJson = null
                            mutationQueue.clearAll()
                            platformActions.clearSensitiveFileCaches()
                            liveStudentData = null
                            liveFacultyData = null
                            liveAdminData = null
                            lastSyncedAt = null
                        }
                        authToken = result.token
                        liveAccount = result.account
                        syncState = PortalSyncState.Syncing
                        manualSyncNonce++
                        session.signIn(result.account.id)
                        KoWidgetBridge.syncRole(result.account.role)
                        KoWidgetBridge.refreshAll()
                    },
                )

                is Destination.Home -> {
                    val isLiveSession = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
                    val resolvedAccount = remember(destination.account, liveAccount, isLiveSession) {
                        if (isLiveSession) {
                            liveAccount ?: PortalDirectory.resolve(destination.account)
                        } else {
                            PortalDirectory.resolve(destination.account)
                        }
                    }
                    val activeStudentData = when {
                        liveStudentData != null -> liveStudentData!!
                        isLiveSession -> emptyLoadingStudentPortal(institution.name)
                        else -> SampleStudentPortal
                    }
                    val activeFacultyOverride: FacultyPortalData? = when {
                        liveFacultyData != null -> liveFacultyData
                        isLiveSession -> emptyLoadingFacultyPortal(institution.name)
                        else -> null
                    }
                    val activeAdminOverride: AdminPortalData? = when {
                        liveAdminData != null -> liveAdminData
                        isLiveSession -> emptyLoadingAdminPortal(institution.name)
                        else -> null
                    }
                    PortalScreen(
                        account = resolvedAccount,
                        portalState = portalState,
                        institution = institution,
                        preferences = preferences,
                        biometricLockEnabled = biometricLockEnabled,
                        notifyClassesEnabled = preferences.notifyClasses,
                        onBiometricLockChange = { enabled ->
                            preferences.biometricLockEnabled = enabled
                            biometricLockEnabled = enabled
                            if (!enabled) portalState.sensitiveAreaUnlocked = false
                            KoWidgetBridge.refreshAll()
                        },
                        studentData = activeStudentData,
                        facultyDataOverride = activeFacultyOverride,
                        adminDataOverride = activeAdminOverride,
                        authToken = authToken,
                        syncState = if (isLiveSession) syncState else PortalSyncState.Demo,
                        offlineOnlyMode = offlineOnlyMode,
                        onToggleOfflineMode = { enabled ->
                            preferences.offlineOnlyMode = enabled
                            offlineOnlyMode = enabled
                            if (enabled && hasCachedDataForRole(resolvedAccount.role)) {
                                manualSyncNonce = 0
                                syncState = PortalSyncState.OfflineCached(
                                    syncedAt = lastSyncedAt,
                                    reason = "Offline mode · Tap Fetch latest when online",
                                )
                            } else if (!enabled) {
                                manualSyncNonce++
                            }
                        },
                        lastSyncedAt = lastSyncedAt,
                        onRetrySync = { manualSyncNonce++ },
                        onSilentPortalRefresh = { silentSyncNonce++ },
                        mutationQueue = mutationQueue,
                        pendingPushTarget = pendingPushTarget,
                        onConsumePushTarget = onConsumePushTarget,
                        onSignInAgain = ::signOutCleanly,
                        mutationScope = appScope,
                        userAvatarUrl = liveAvatarUrl,
                        localAvatarBytes = localDemoAvatarBytes,
                        pendingIncomingShare = pendingIncomingShare,
                        onConsumeIncomingShare = onConsumeIncomingShare,
                        onSwitchWorkspaceRole = if (resolvedAccount.canSwitchToFaculty || resolvedAccount.canSwitchToAdmin) {
                            { targetRole ->
                                val switched = resolvedAccount.copy(
                                    role = targetRole,
                                    canSwitchToFaculty = resolvedAccount.canSwitchToFaculty ||
                                        resolvedAccount.role == PortalRole.Faculty ||
                                        targetRole == PortalRole.Faculty,
                                    canSwitchToAdmin = resolvedAccount.canSwitchToAdmin ||
                                        resolvedAccount.role == PortalRole.Admin ||
                                        targetRole == PortalRole.Admin,
                                )
                                liveAccount = switched
                                preferences.cachedAccountJson = serializeAccountCache(switched)
                                preferences.cachedPortalEtag = null
                                syncState = PortalSyncState.Syncing
                                manualSyncNonce++
                                KoWidgetBridge.syncRole(targetRole)
                                KoWidgetBridge.refreshAll()
                            }
                        } else {
                            null
                        },
                        onOpenProfile = { session.openProfile(destination.account) },
                        onOpenDocuments = if (resolvedAccount.role == PortalRole.Student) {
                            { session.openProfile(destination.account, ProfileTab.Documents) }
                        } else {
                            null
                        },
                    )
                }

                is Destination.Profile -> {
                    LaunchedEffect(pendingPushTarget) {
                        if (pendingPushTarget != null) {
                            session.closeProfile(destination.account)
                        }
                    }
                    val isLiveSession = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
                    val resolvedAccount = remember(destination.account, liveAccount, isLiveSession) {
                        if (isLiveSession) {
                            liveAccount ?: PortalDirectory.resolve(destination.account)
                        } else {
                            PortalDirectory.resolve(destination.account)
                        }
                    }
                    ProfileScreen(
                        account = resolvedAccount,
                        preferences = preferences,
                        institution = institution,
                        canChangeServer = !brand.isLocked,
                        onOpenServerConnect = { showServerConnect = true },
                        themePreference = themePreference,
                        onThemePreferenceChange = { chosen ->
                            preferences.themePreference = chosen
                            themePreference = chosen
                            KoWidgetBridge.refreshAll()
                        },
                        appTheme = appTheme,
                        onAppThemeChange = { chosen ->
                            preferences.appTheme = chosen
                            appTheme = chosen
                            KoWidgetBridge.refreshAll()
                        },
                        biometricLockEnabled = biometricLockEnabled,
                        sensitiveAreaUnlocked = portalState.sensitiveAreaUnlocked,
                        onSensitiveAreaUnlocked = { portalState.sensitiveAreaUnlocked = true },
                        onBiometricLockChange = { enabled ->
                            preferences.biometricLockEnabled = enabled
                            biometricLockEnabled = enabled
                            if (!enabled) portalState.sensitiveAreaUnlocked = false
                            KoWidgetBridge.refreshAll()
                        },
                        offlineOnlyMode = offlineOnlyMode,
                        onOfflineModeChange = { enabled ->
                            preferences.offlineOnlyMode = enabled
                            offlineOnlyMode = enabled
                            if (enabled) {
                                manualSyncNonce = 0
                            }
                            KoWidgetBridge.refreshAll()
                        },
                        lastSyncedAt = lastSyncedAt,
                        onSyncNow = { manualSyncNonce++ },
                        studentData = liveStudentData,
                        facultyData = liveFacultyData,
                        onBack = { session.closeProfile(destination.account) },
                        onSignOut = ::signOutCleanly,
                        appVersionName = brand.appVersionName,
                        updateRepo = brand.updateRepo,
                        onCheckForUpdates = if (brand.allowSelfUpdate) {
                            { updateCheckNonce++ }
                        } else {
                            null
                        },
                        initialTab = destination.initialTab,
                        localDemoAvatarBytes = localDemoAvatarBytes,
                        onAvatarUpdated = { avatarUrl, localBytes ->
                            liveAvatarUrl = avatarUrl
                            localDemoAvatarBytes = localBytes
                        },
                    )
                }
            }
        }

        val activeConnectPrompt = showServerConnect || (pendingConnectUrl != null && !brand.isLocked)
    if (activeConnectPrompt && !brand.isLocked) {
        ServerConnectSheet(
            currentInstitution = institution,
            defaultInstitution = defaultInstitution,
            fallbackBrand = brand,
            initialServerInput = pendingConnectUrl ?: institution.serverUrl,
            onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
            onSelectInstitution = { chosen, setAsDefault, onStatus ->
                val changed = institution.serverUrl != chosen.serverUrl
                applyInstitution(chosen, setAsDefault, onStatus)
                if (changed && activeAccountId != null) {
                    session.signOut()
                }
                onConsumeConnectUrl()
            },
            onPinInstitutionIcon = { chosen, onStatus ->
                platformActions.pinInstitutionShortcut(chosen, onStatus)
            },
            onDismiss = {
                showServerConnect = false
                onConsumeConnectUrl()
            },
        )
    }
}
}

private fun emptyLoadingStudentPortal(institutionName: String): StudentPortalData = StudentPortalData(
    term = "Syncing campus term…",
    program = institutionName,
    yearLevel = "Connected student",
    section = "Syncing",
    today = ClassDay.Mon,
    courses = emptyList(),
    tuitionTotal = 0.0,
    tuitionPaid = 0.0,
    tuitionBalance = "—",
    tuitionDue = "Syncing…",
    fees = emptyList(),
    payments = emptyList(),
    announcements = emptyList(),
)

private fun emptyLoadingFacultyPortal(institutionName: String): FacultyPortalData = FacultyPortalData(
    term = "Syncing campus term…",
    department = institutionName,
    today = ClassDay.Mon,
    sections = emptyList(),
    gradingQueue = emptyList(),
    messages = emptyList(),
    deadlines = emptyList(),
)

private fun emptyLoadingAdminPortal(institutionName: String): AdminPortalData = AdminPortalData(
    term = "Syncing campus term…",
    office = institutionName,
    activeStudents = 0,
    activeFaculty = 0,
    activeClasses = 0,
    gateCheckInsToday = 0,
    collectionRatePercent = 0,
    serverHealthLabel = "Syncing campus data…",
    approvals = emptyList(),
    recentBroadcasts = emptyList(),
    keyContacts = emptyList(),
    staffRole = "staff",
    permissions = emptySet(),
)

@Preview(name = "First start")
@Composable
private fun OnboardingPreview() {
    val preferences = remember { InMemoryAppPreferences() }
    App(preferences)
}

@Preview(name = "Login")
@Composable
private fun LoginPreview() {
    val preferences = remember { InMemoryAppPreferences(hasCompletedOnboarding = true) }
    App(preferences)
}

@Preview(name = "Student portal")
@Composable
private fun StudentPortalPreview() {
    val preferences = remember {
        InMemoryAppPreferences(
            hasCompletedOnboarding = true,
            signedInAccount = "2024-00123",
        )
    }
    App(preferences)
}

@Preview(name = "Faculty portal")
@Composable
private fun FacultyPortalPreview() {
    val preferences = remember {
        InMemoryAppPreferences(
            hasCompletedOnboarding = true,
            signedInAccount = "F-2019-004",
        )
    }
    App(preferences)
}

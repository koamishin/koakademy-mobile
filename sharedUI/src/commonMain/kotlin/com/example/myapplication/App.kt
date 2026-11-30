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
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.server.saveInstitutionConfig
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.KoPortalSyncResult
import com.example.myapplication.ui.PortalSyncState
import com.example.myapplication.ui.fetchAdminPortalFromServer
import com.example.myapplication.ui.fetchFacultyPortalFromServer
import com.example.myapplication.ui.fetchStudentPortalFromServer
import com.example.myapplication.ui.logoutFromKoAkademy
import com.example.myapplication.ui.parseCachedAccount
import com.example.myapplication.ui.parseCachedAdminPortal
import com.example.myapplication.ui.parseCachedFacultyPortal
import com.example.myapplication.ui.parseCachedStudentPortal
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.serializeAccountCache
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.onboarding.FindSchoolScreen
import com.example.myapplication.ui.onboarding.OnboardingScreen
import com.example.myapplication.ui.portal.PortalScreen
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.ServerConnectSheet
import com.example.myapplication.ui.profile.ProfileScreen
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.update.AppUpdateHost
import kotlinx.coroutines.launch

private sealed interface Destination {
    data object Onboarding : Destination
    data object FindSchool : Destination
    data object Login : Destination
    data class Home(val account: String) : Destination
    data class Profile(val account: String) : Destination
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
        destination = if (!brand.isLocked && preferences.serverUrl == null && preferences.institutionName == null) {
            Destination.FindSchool
        } else {
            Destination.Login
        }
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

    fun openProfile(account: String) {
        destination = Destination.Profile(account)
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
    onDarkThemeChange: (Boolean) -> Unit = {},
    onInstitutionChanged: (InstitutionBrandConfig) -> Unit = {},
) {
    val platformActions = rememberPlatformActions()
    AppUpdateHost(
        platformActions = platformActions,
        preferences = preferences,
        updateRepo = brand.updateRepo,
        currentVersion = brand.appVersionName,
    )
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
    var liveStudentData by remember(preferences) {
        mutableStateOf(parseCachedStudentPortal(preferences.cachedStudentPortalJson))
    }
    var liveFacultyData by remember(preferences) {
        mutableStateOf(parseCachedFacultyPortal(preferences.cachedFacultyPortalJson))
    }
    var liveAdminData by remember(preferences) {
        mutableStateOf(parseCachedAdminPortal(preferences.cachedAdminPortalJson))
    }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var syncState by remember {
        mutableStateOf<PortalSyncState>(
            if (defaultInstitution.isDemo || defaultInstitution.serverUrl.isBlank()) {
                PortalSyncState.Demo
            } else {
                PortalSyncState.Syncing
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

    LaunchedEffect(institution) {
        platformActions.applyInstitutionAppIdentity(institution, updateLauncherIcon = false)
    }

    LaunchedEffect(pendingConnectUrl) {
        if (pendingConnectUrl != null && !brand.isLocked) {
            showServerConnect = true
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
            preferences.lastSyncedAt = null
            authToken = null
            liveAccount = null
            liveStudentData = null
            liveFacultyData = null
            liveAdminData = null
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
    }

    SideEffect {
        onDarkThemeChange(darkTheme)
    }

    AppTheme(
        theme = appTheme,
        darkTheme = darkTheme,
        schoolBrandHex = institution.primaryColorHex,
    ) {
        val session = remember(preferences, brand) { AppSession(preferences, brand) }
        val activeAccountId = when (val d = session.destination) {
            is Destination.Home -> d.account
            is Destination.Profile -> d.account
            else -> null
        }
        val portalState = remember(activeAccountId) { PortalSessionState() }

        LaunchedEffect(activeAccountId, institution.serverUrl, institution.isDemo, authToken, refreshNonce) {
            val currentServer = institution.serverUrl
            val token = authToken
            val signedIn = activeAccountId
            if (signedIn == null) return@LaunchedEffect
            if (institution.isDemo || currentServer.isBlank() || token.isNullOrBlank()) {
                syncState = PortalSyncState.Demo
                return@LaunchedEffect
            }

            syncState = PortalSyncState.Syncing
            val fallback = liveAccount ?: PortalDirectory.resolve(signedIn)
            when (fallback.role) {
                PortalRole.Student -> {
                    when (val res = fetchStudentPortalFromServer(currentServer, token, fallback)) {
                        is KoPortalSyncResult.Success -> {
                            liveStudentData = res.data
                            liveAccount = res.account
                            preferences.cachedStudentPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.lastSyncedAt = res.syncedAt
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveStudentData != null) {
                                PortalSyncState.OfflineCached(preferences.lastSyncedAt, res.message)
                            } else {
                                PortalSyncState.Error(res.message)
                            }
                        }
                    }
                }
                PortalRole.Faculty -> {
                    when (val res = fetchFacultyPortalFromServer(currentServer, token, fallback)) {
                        is KoPortalSyncResult.Success -> {
                            liveFacultyData = res.data
                            liveAccount = res.account
                            preferences.cachedFacultyPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.lastSyncedAt = res.syncedAt
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveFacultyData != null) {
                                PortalSyncState.OfflineCached(preferences.lastSyncedAt, res.message)
                            } else {
                                PortalSyncState.Error(res.message)
                            }
                        }
                    }
                }
                PortalRole.Admin -> {
                    when (val res = fetchAdminPortalFromServer(currentServer, token, fallback)) {
                        is KoPortalSyncResult.Success -> {
                            liveAdminData = res.data
                            liveAccount = res.account
                            preferences.cachedAdminPortalJson = res.rawJson
                            preferences.cachedAccountJson = serializeAccountCache(res.account)
                            preferences.lastSyncedAt = res.syncedAt
                            syncState = PortalSyncState.Synced(res.syncedAt)
                        }
                        is KoPortalSyncResult.Failure -> {
                            syncState = if (liveAdminData != null) {
                                PortalSyncState.OfflineCached(preferences.lastSyncedAt, res.message)
                            } else {
                                PortalSyncState.Error(res.message)
                            }
                        }
                    }
                }
            }
        }

        fun signOutCleanly() {
            val tokenToRevoke = authToken
            val serverToRevoke = institution.serverUrl
            if (!tokenToRevoke.isNullOrBlank() && serverToRevoke.isNotBlank()) {
                appScope.launch { logoutFromKoAkademy(serverToRevoke, tokenToRevoke) }
            }
            preferences.authToken = null
            preferences.cachedAccountJson = null
            preferences.cachedStudentPortalJson = null
            preferences.cachedFacultyPortalJson = null
            preferences.cachedAdminPortalJson = null
            preferences.lastSyncedAt = null
            authToken = null
            liveAccount = null
            liveStudentData = null
            liveFacultyData = null
            liveAdminData = null
            syncState = PortalSyncState.Demo
            session.signOut()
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
                Destination.Onboarding -> OnboardingScreen(onFinished = session::completeOnboarding)
                Destination.FindSchool -> FindSchoolScreen(
                    fallbackBrand = brand,
                    onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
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
                        authToken = null
                        liveAccount = null
                        liveStudentData = null
                        liveFacultyData = null
                        syncState = PortalSyncState.Demo
                        session.signIn(accountId)
                    },
                    onLiveSignIn = { result ->
                        preferences.authToken = result.token
                        preferences.cachedAccountJson = result.accountJson
                        preferences.cachedStudentPortalJson = null
                        preferences.cachedFacultyPortalJson = null
                        preferences.lastSyncedAt = null
                        authToken = result.token
                        liveAccount = result.account
                        liveStudentData = null
                        liveFacultyData = null
                        syncState = PortalSyncState.Syncing
                        refreshNonce++
                        session.signIn(result.account.id)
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
                        isLiveSession -> SampleAdminPortal.copy(
                            office = institution.name,
                            serverHealthLabel = "Syncing campus data…",
                            approvals = emptyList(),
                        )
                        else -> null
                    }
                    PortalScreen(
                        account = resolvedAccount,
                        portalState = portalState,
                        institution = institution,
                        biometricLockEnabled = biometricLockEnabled,
                        onBiometricLockChange = { enabled ->
                            preferences.biometricLockEnabled = enabled
                            biometricLockEnabled = enabled
                            if (!enabled) portalState.sensitiveAreaUnlocked = false
                        },
                        studentData = activeStudentData,
                        facultyDataOverride = activeFacultyOverride,
                        adminDataOverride = activeAdminOverride,
                        authToken = authToken,
                        syncState = if (isLiveSession) syncState else PortalSyncState.Demo,
                        onRetrySync = { refreshNonce++ },
                        onOpenProfile = { session.openProfile(destination.account) },
                    )
                }

                is Destination.Profile -> {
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
                        },
                        appTheme = appTheme,
                        onAppThemeChange = { chosen ->
                            preferences.appTheme = chosen
                            appTheme = chosen
                        },
                        biometricLockEnabled = biometricLockEnabled,
                        onBiometricLockChange = { enabled ->
                            preferences.biometricLockEnabled = enabled
                            biometricLockEnabled = enabled
                            if (!enabled) portalState.sensitiveAreaUnlocked = false
                        },
                        onBack = { session.closeProfile(destination.account) },
                        onSignOut = ::signOutCleanly,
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

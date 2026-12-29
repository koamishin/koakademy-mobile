package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContactEmergency
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.avatarLabel
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.ActiveDeviceToken
import com.example.myapplication.ui.CalendarFeedInfo
import com.example.myapplication.ui.DeviceAuthCapability
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoErrorDiagnosticsStore
import com.example.myapplication.ui.KoMfaStatus
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.ScheduledClassReminderSpec
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.StudentDocumentVault
import com.example.myapplication.ui.UserProfileSnapshot
import com.example.myapplication.ui.UserTermPreferences
import com.example.myapplication.ui.registerPushDeviceToken
import com.example.myapplication.ui.auth.AuthenticatorAppSheet
import com.example.myapplication.ui.auth.ChangePasswordSheet
import com.example.myapplication.ui.auth.MfaPasswordConfirmModal
import com.example.myapplication.ui.auth.PasskeyManagementSheet
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.components.KoErrorLogSheet
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.fetchActiveDeviceTokens
import com.example.myapplication.ui.fetchCalendarFeedUrls
import com.example.myapplication.ui.fetchMfaStatus
import com.example.myapplication.ui.fetchStudentDocuments
import com.example.myapplication.ui.fetchUserProfile
import com.example.myapplication.ui.fetchUserTermPreferences
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.regenerateCalendarFeedUrls
import com.example.myapplication.ui.portal.DigitalCampusIdSheet
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.rememberDeviceAuthCapability
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sampleActiveDeviceTokens
import com.example.myapplication.ui.sampleStudentDocumentVault
import com.example.myapplication.ui.sampleUserProfileFor
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.theme.themePalette
import com.example.myapplication.ui.updateMfaEmailAuth
import com.example.myapplication.ui.updateMfaProtection
import kotlinx.coroutines.launch
import com.example.myapplication.auth.AppTheme as AppColorTheme

enum class ProfileTab(val label: String, val icon: ImageVector) {
    Personal("Personal", Icons.Outlined.Person),
    Documents("Documents", Icons.Outlined.FolderShared),
    Security("Security", Icons.Outlined.Security),
    Settings("Settings", Icons.Outlined.Settings),
}

private enum class PendingMfaConfirmAction {
    PauseProtection,
    DisableEmail,
}

private enum class SettingsSubpage(val title: String) {
    Overview("Settings"),
    Security("Security & sign-in"),
    Appearance("Appearance"),
    Notifications("Notifications"),
    Connection("Campus & sync"),
}

/**
 * Pure Material 3 Expressive Universal Profile Page for all KoAkademy users (Students, Faculty,
 * and Administrators), centered on user-friendly readability and direct self-service editing:
 * - **Editorial Portrait Stage**: Organic `MaterialShapes` avatar with floating edit badge,
 *   centered identity typography, role & ID chips, expressive morphing `Edit profile` & `Campus ID`
 *   actions, and a gentle `LinearWavyProgressIndicator` completeness strip when fields are missing.
 * - **Personal**: Segmented M3 Expressive tiles for Account & Contact (editable for all roles),
 *   role-tailored dossiers (Student personal/emergency/education with dedicated tabbed editor,
 *   Faculty dossier with `PUT /api/faculty/profile` editor, Admin office scope), and Academic Term.
 * - **Security**: Active Devices & Sanctum Tokens, Change Password, Passkeys, Biometric Lock,
 *   and Campus Server / Offline Sync controls.
 * - **Preferences**: Theme Mode, Colour Theme palettes, Notifications & Self-hosted Push,
 *   Support, Privacy, App Updates, About, and Sign Out.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProfileScreen(
    account: PortalAccount,
    preferences: AppPreferences,
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    appTheme: AppColorTheme,
    onAppThemeChange: (AppColorTheme) -> Unit,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    canChangeServer: Boolean = true,
    onOpenServerConnect: () -> Unit = {},
    biometricLockEnabled: Boolean = preferences.biometricLockEnabled,
    sensitiveAreaUnlocked: Boolean = false,
    onSensitiveAreaUnlocked: () -> Unit = {},
    onBiometricLockChange: (Boolean) -> Unit = { preferences.biometricLockEnabled = it },
    offlineOnlyMode: Boolean = preferences.offlineOnlyMode,
    onOfflineModeChange: (Boolean) -> Unit = { preferences.offlineOnlyMode = it },
    lastSyncedAt: String? = preferences.lastSyncedAt,
    onSyncNow: () -> Unit = {},
    studentData: StudentPortalData? = null,
    facultyData: FacultyPortalData? = null,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    appVersionName: String = "",
    updateRepo: String = "",
    onCheckForUpdates: (() -> Unit)? = null,
    initialTab: ProfileTab = ProfileTab.Personal,
    localDemoAvatarBytes: ByteArray? = null,
    onAvatarUpdated: (avatarUrl: String?, localBytes: ByteArray?) -> Unit = { _, _ -> },
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val liveToken = preferences.authToken?.takeIf {
        !institution.isDemo && institution.serverUrl.isNotBlank() && it.isNotBlank()
    }
    val isLive = liveToken != null
    val isFaculty = account.role == PortalRole.Faculty
    val isStudent = account.role == PortalRole.Student
    val profileTabs = remember(isStudent) {
        if (isStudent) listOf(ProfileTab.Personal, ProfileTab.Documents) else emptyList()
    }
    val openedDirectlyInSettings = initialTab == ProfileTab.Settings || initialTab == ProfileTab.Security
    var showSettings by rememberSaveable(initialTab) { mutableStateOf(openedDirectlyInSettings) }
    var settingsSubpage by rememberSaveable(initialTab) {
        mutableStateOf(
            if (initialTab == ProfileTab.Security) SettingsSubpage.Security else SettingsSubpage.Overview,
        )
    }
    var selectedTab by rememberSaveable(initialTab, isStudent) {
        mutableStateOf(
            if (isStudent && initialTab == ProfileTab.Documents) ProfileTab.Documents else ProfileTab.Personal,
        )
    }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var profile by remember(account.id, isLive) {
        mutableStateOf(
            if (isLive) {
                UserProfileSnapshot(
                    name = account.name ?: "Institutional account",
                    role = account.role.name.lowercase(),
                )
            } else {
                sampleUserProfileFor(account)
            },
        )
    }
    var localAvatarPreview by remember(account.id, localDemoAvatarBytes) {
        mutableStateOf(localDemoAvatarBytes)
    }
    var profileLoading by remember { mutableStateOf(isLive) }
    var profileError by remember { mutableStateOf<String?>(null) }
    var profileApiError by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedError by remember { mutableStateOf<KoApiError?>(null) }
    var showErrorLogSheet by rememberSaveable { mutableStateOf(false) }
    var saveBanner by remember { mutableStateOf<String?>(null) }
    val recordedErrorEntries by KoErrorDiagnosticsStore.entries.collectAsState()

    var documentVault by remember(account.id, isLive, isStudent) {
        mutableStateOf(
            when {
                !isStudent -> null
                isLive -> null
                else -> sampleStudentDocumentVault(account)
            },
        )
    }
    var documentsLoading by remember(isStudent, isLive) { mutableStateOf(isStudent && isLive) }
    var documentsError by remember { mutableStateOf<String?>(null) }
    var documentsApiError by remember { mutableStateOf<KoApiError?>(null) }
    var selectedDocumentKey by rememberSaveable { mutableStateOf<String?>(null) }

    var termPrefs by remember { mutableStateOf(UserTermPreferences()) }
    var deviceTokens by remember(isLive) {
        mutableStateOf(if (isLive) emptyList() else sampleActiveDeviceTokens())
    }
    var tokensLoading by remember { mutableStateOf(false) }

    var notifyClasses by rememberSaveable { mutableStateOf(preferences.notifyClasses) }
    var notifyGrades by rememberSaveable { mutableStateOf(preferences.notifyGrades) }
    var notifyAnnouncements by rememberSaveable { mutableStateOf(preferences.notifyAnnouncements) }
    var notifyDues by rememberSaveable { mutableStateOf(preferences.notifyDues) }
    var notifyLms by rememberSaveable { mutableStateOf(preferences.notifyLms) }
    var reminderMinutesBefore by rememberSaveable { mutableIntStateOf(preferences.reminderMinutesBefore) }
    var quietHoursEnabled by rememberSaveable {
        mutableStateOf(!preferences.quietHoursStart.isNullOrBlank() && !preferences.quietHoursEnd.isNullOrBlank())
    }
    var calendarFeedUrls by remember { mutableStateOf<CalendarFeedInfo?>(null) }
    var calendarFeedBusy by remember { mutableStateOf(false) }
    var reminderStatus by remember { mutableStateOf<String?>(null) }

    var showCampusId by rememberSaveable { mutableStateOf(false) }
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var showEditAccountSheet by rememberSaveable { mutableStateOf(false) }
    var studentPersonalEditSection by rememberSaveable { mutableStateOf<StudentPersonalEditSection?>(null) }
    var showEditFacultySheet by rememberSaveable { mutableStateOf(false) }
    var showActiveDevicesSheet by rememberSaveable { mutableStateOf(false) }
    var showHelpDeskSheet by rememberSaveable { mutableStateOf(false) }
    var showPushSheet by rememberSaveable { mutableStateOf(false) }
    var showPasskeySheet by rememberSaveable { mutableStateOf(false) }
    var showAuthenticatorSheet by rememberSaveable { mutableStateOf(false) }
    var showChangePasswordSheet by rememberSaveable { mutableStateOf(false) }
    var pendingMfaConfirm by remember { mutableStateOf<PendingMfaConfirmAction?>(null) }
    val mfaScope = rememberCoroutineScope()
    var mfaStatus by remember(account.id, isLive) {
        mutableStateOf(
            if (isLive) {
                KoMfaStatus(
                    emailAddress = profile.email.takeIf { it.isNotBlank() },
                    passkeysSupported = institution.supports(KoCapabilities.AUTH_PASSKEYS),
                )
            } else {
                KoMfaStatus(
                    securityTwoFactorEnabled = true,
                    requiresTwoFactorChallenge = true,
                    hasPassword = true,
                    authenticatorAppEnabled = false,
                    recoveryCodesCount = 0,
                    emailAuthEnabled = true,
                    emailAddress = profile.email.takeIf { it.isNotBlank() } ?: "admin@koakademy.edu.ph",
                    passkeysSupported = true,
                    passkeysCount = 1,
                    configuredMethodsCount = 2,
                )
            },
        )
    }
    var mfaLoading by remember(isLive) { mutableStateOf(isLive) }
    var mfaUnsupported by remember(isLive) { mutableStateOf(false) }
    var mfaBusy by remember { mutableStateOf(false) }
    var mfaFeedback by remember { mutableStateOf<String?>(null) }
    var mfaFeedbackIsError by remember { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf<ProfileDialog?>(null) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    var resolvedServerVersion by remember(institution.serverUrl, institution.serverVersion) {
        mutableStateOf(
            institution.serverVersion.takeIf {
                !institution.isDemo &&
                    it.isNotBlank() &&
                    !it.equals("1.0.0-preview", ignoreCase = true) &&
                    !it.equals("Unknown", ignoreCase = true)
            } ?: preferences.institutionServerVersion?.takeIf { !institution.isDemo && it.isNotBlank() },
        )
    }

    LaunchedEffect(institution.serverUrl, institution.isDemo, refreshNonce) {
        if (institution.isDemo || institution.serverUrl.isBlank()) return@LaunchedEffect
        when (val probe = probeKoAkademyServer(institution.serverUrl)) {
            is ServerProbeResult.Success -> {
                val ver = probe.config.serverVersion.trim().takeIf { it.isNotBlank() && it != "Unknown" }
                if (ver != null) {
                    resolvedServerVersion = ver
                    preferences.institutionServerVersion = ver
                    preferences.institutionApiVersion = probe.config.apiVersion.coerceAtLeast(1)
                }
            }
            is ServerProbeResult.Failure -> Unit
        }
    }

    var documentsUnlockedLocally by remember(account.id, biometricLockEnabled, sensitiveAreaUnlocked) {
        mutableStateOf(!biometricLockEnabled || sensitiveAreaUnlocked)
    }
    var documentsLockError by remember { mutableStateOf<String?>(null) }
    val documentsPrivacyLocked = isStudent && biometricLockEnabled && !sensitiveAreaUnlocked && !documentsUnlockedLocally

    LaunchedEffect(liveToken, institution.serverUrl, refreshNonce, isStudent, documentsPrivacyLocked) {
        if (liveToken == null) {
            profileLoading = false
            documentsLoading = false
            return@LaunchedEffect
        }
        profileLoading = true
        profileError = null
        profileApiError = null
        when (val res = fetchUserProfile(institution.serverUrl, liveToken)) {
            is KoApiResult.Success -> {
                profile = res.value
                onAvatarUpdated(res.value.avatarUrl, null)
            }
            is KoApiResult.Failure -> if (!res.unsupported) {
                profileError = res.message
                profileApiError = res.error
            }
        }
        if (isStudent && !documentsPrivacyLocked) {
            documentsLoading = true
            documentsError = null
            documentsApiError = null
            when (val docsRes = fetchStudentDocuments(institution.serverUrl, liveToken)) {
                is KoApiResult.Success -> documentVault = docsRes.value
                is KoApiResult.Failure -> {
                    documentsError = docsRes.message
                    documentsApiError = docsRes.error
                }
            }
            documentsLoading = false
        }
        when (val termRes = fetchUserTermPreferences(institution.serverUrl, liveToken)) {
            is KoApiResult.Success -> termPrefs = termRes.value
            is KoApiResult.Failure -> Unit
        }
        tokensLoading = true
        when (val tokRes = fetchActiveDeviceTokens(institution.serverUrl, liveToken)) {
            is KoApiResult.Success -> deviceTokens = tokRes.value
            is KoApiResult.Failure -> Unit
        }
        tokensLoading = false
        mfaLoading = true
        when (val mfaRes = fetchMfaStatus(institution.serverUrl, liveToken)) {
            is KoApiResult.Success -> {
                mfaStatus = mfaRes.value
                mfaUnsupported = false
            }
            is KoApiResult.Failure -> {
                if (mfaRes.unsupported) {
                    mfaUnsupported = true
                }
            }
        }
        mfaLoading = false
        profileLoading = false
    }

    fun syncAllNotifications(requestPermission: Boolean = true) {
        val activeStudent = studentData ?: SampleStudentPortal
        val activeFaculty = facultyData ?: SampleFacultyPortal
        val nextStudent = activeStudent.sessionsFor(activeStudent.today).firstOrNull()
        val nextFaculty = activeFaculty.sessionsFor(activeFaculty.today).firstOrNull()
        val scheduledSessions = if (isFaculty) {
            activeFaculty.sections.flatMap { section ->
                section.sessions.map { session ->
                    ScheduledClassReminderSpec(
                        day = session.day,
                        courseCode = section.code,
                        courseTitle = section.title,
                        startTime = session.start,
                        endTime = session.end,
                        room = session.room,
                    )
                }
            }
        } else {
            activeStudent.courses.flatMap { course ->
                course.sessions.map { session ->
                    ScheduledClassReminderSpec(
                        day = session.day,
                        courseCode = course.code,
                        courseTitle = course.title,
                        startTime = session.start,
                        endTime = session.end,
                        room = session.room,
                    )
                }
            }
        }
        platformActions.syncNotifications(
            config = NotificationSyncConfig(
                notifyClasses = notifyClasses,
                notifyGrades = notifyGrades,
                notifyAnnouncements = notifyAnnouncements,
                notifyDues = notifyDues,
                isFaculty = isFaculty,
                nextClassTitle = if (isFaculty) {
                    nextFaculty?.first?.let { "${it.code} · ${it.title}" }
                } else {
                    nextStudent?.first?.let { "${it.code} · ${it.title}" }
                },
                nextClassRoom = if (isFaculty) nextFaculty?.second?.room else nextStudent?.second?.room,
                nextClassStart = if (isFaculty) nextFaculty?.second?.start else nextStudent?.second?.start,
                tuitionDue = activeStudent.tuitionBalance,
                financeEnabled = activeStudent.financeEnabled,
                reminderMinutesBefore = reminderMinutesBefore,
                classSessions = scheduledSessions,
            ),
            requestPermissionIfNeeded = requestPermission,
            onStatus = { status -> reminderStatus = status },
        )
        if (liveToken != null) {
            mfaScope.launch {
                registerPushDeviceToken(
                    serverUrl = institution.serverUrl,
                    bearerToken = liveToken,
                    classRemindersEnabled = notifyClasses,
                    reminderMinutesBefore = reminderMinutesBefore,
                    gradesNotificationsEnabled = notifyGrades,
                    announcementsNotificationsEnabled = notifyAnnouncements,
                    duesNotificationsEnabled = notifyDues,
                    lmsNotificationsEnabled = notifyLms,
                    quietHoursStart = if (quietHoursEnabled) preferences.quietHoursStart ?: "22:00" else null,
                    quietHoursEnd = if (quietHoursEnabled) preferences.quietHoursEnd ?: "07:00" else null,
                )
            }
        }
    }

    fun handleBack() {
        when {
            showSettings && settingsSubpage != SettingsSubpage.Overview -> {
                settingsSubpage = SettingsSubpage.Overview
            }
            showSettings && !openedDirectlyInSettings -> {
                showSettings = false
            }
            else -> onBack()
        }
    }

    PlatformBackHandler(onBack = ::handleBack)

    Scaffold(
        containerColor = colors.surface,
        topBar = {
            if (showSettings) {
                SettingsExpressiveTopBar(
                    title = settingsSubpage.title,
                    subtitle = if (settingsSubpage == SettingsSubpage.Overview) {
                        profile.email.takeIf { it.isNotBlank() } ?: account.id
                    } else {
                        "Settings · ${institution.name}"
                    },
                    onBack = ::handleBack,
                )
            } else {
                ProfileExpressiveTopBar(
                    campusName = institution.name,
                    isLive = isLive,
                    loading = profileLoading,
                    onBack = ::handleBack,
                    onRefresh = { refreshNonce++ },
                    onOpenSettings = {
                        settingsSubpage = SettingsSubpage.Overview
                        showSettings = true
                    },
                )
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = showSettings to settingsSubpage,
            transitionSpec = {
                val initialDepth = when {
                    !initialState.first -> 0
                    initialState.second == SettingsSubpage.Overview -> 1
                    else -> 2
                }
                val targetDepth = when {
                    !targetState.first -> 0
                    targetState.second == SettingsSubpage.Overview -> 1
                    else -> 2
                }
                val forward = targetDepth >= initialDepth
                val dir = if (forward) 1 else -1
                (slideInHorizontally { width -> (width / 6) * dir } + fadeIn()) togetherWith
                    (slideOutHorizontally { width -> -(width / 10) * dir } + fadeOut())
            },
            label = "profileVsSettingsRoute",
        ) { (inSettings, activeSubpage) ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (!inSettings) {
                    if (profileLoading) {
                        LinearWavyProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.primary,
                            trackColor = colors.surfaceContainerHighest,
                        )
                    }

                    if (!profileError.isNullOrBlank()) {
                        KoErrorBanner(
                            message = profileError!!,
                            apiError = profileApiError,
                            onInspectDetails = profileApiError?.let { err -> { inspectedError = err } },
                            onRetry = { refreshNonce++ },
                            onSignInAgain = onSignOut,
                        )
                    }

                    // Dedicated Identity Portrait Stage (compacts on Documents tab)
                    ProfileEditorialHeader(
                        account = account,
                        profile = profile,
                        localAvatarBytes = localAvatarPreview,
                        compact = isStudent && selectedTab == ProfileTab.Documents,
                        onEditPhoto = { showPhotoSheet = true },
                        onEditAccount = { showEditAccountSheet = true },
                        onOpenCampusId = { showCampusId = true },
                    )

                    // Calm Confirmation Banner when account or personal info was just updated
                    AnimatedVisibility(
                        visible = !saveBanner.isNullOrBlank(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        saveBanner?.let { bannerText ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.tertiaryContainer,
                                contentColor = colors.onTertiaryContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = bannerText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { saveBanner = null },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Dismiss",
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Gentle Completeness Cue (only on Personal when fields are missing)
                    val (completenessPct, missingFields) = remember(profile) { profile.completeness() }
                    if ((!isStudent || selectedTab == ProfileTab.Personal) && completenessPct < 100 && missingFields.isNotEmpty()) {
                        ProfileCompletenessBanner(
                            percentage = completenessPct,
                            missingFields = missingFields,
                            onCompleteClick = { showEditAccountSheet = true },
                        )
                    }

                    // Students get a focused 2-tab switch (Personal | Documents); Faculty/Admin go straight to their dossier
                    if (profileTabs.size > 1) {
                        ProfileExpressiveTabBar(
                            tabs = profileTabs,
                            selected = selectedTab,
                            documentsAttentionCount = documentVault?.summary?.actionNeededCount ?: 0,
                            onSelect = { selectedTab = it },
                        )
                    }

                    AnimatedContent(
                        targetState = if (isStudent) selectedTab else ProfileTab.Personal,
                        transitionSpec = {
                            val forward = profileTabs.indexOf(targetState) >= profileTabs.indexOf(initialState)
                            val offset = if (forward) 1 else -1
                            (slideInHorizontally { width -> (width / 10) * offset } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> -(width / 14) * offset } + fadeOut())
                        },
                        label = "profileExpressiveTabContent",
                    ) { tab ->
                        Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                            when (tab) {
                                ProfileTab.Documents -> if (documentsPrivacyLocked) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(24.dp),
                                        color = colors.surfaceContainerLow,
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Security,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(36.dp),
                                            )
                                            Text(
                                                text = "Documents Vault locked",
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = "Verify with biometrics or your device screen lock to view registrar identity documents.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                            documentsLockError?.let { err ->
                                                Text(
                                                    text = err,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.error,
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    documentsLockError = null
                                                    platformActions.authenticateBiometric(
                                                        title = "Unlock Documents Vault",
                                                        subtitle = "Confirm with biometrics or device screen lock",
                                                        onSuccess = {
                                                            documentsUnlockedLocally = true
                                                            onSensitiveAreaUnlocked()
                                                        },
                                                        onError = { msg -> documentsLockError = msg },
                                                    )
                                                },
                                            ) {
                                                Text("Unlock documents")
                                            }
                                        }
                                    }
                                } else {
                                    StudentDocumentsTabContent(
                                        vault = documentVault,
                                        loading = documentsLoading,
                                        errorMessage = documentsError,
                                        apiError = documentsApiError,
                                        liveToken = liveToken,
                                        onRetry = { refreshNonce++ },
                                        onInspectError = { err -> inspectedError = err },
                                        onSelectSlot = { slot -> selectedDocumentKey = slot.key },
                                    )
                                }

                                else -> PersonalTabContent(
                                    account = account,
                                    profile = profile,
                                    institution = institution,
                                    termPrefs = termPrefs,
                                    liveToken = liveToken,
                                    platformActions = platformActions,
                                    onEditAccount = { showEditAccountSheet = true },
                                    onEditStudentPersonal = { section -> studentPersonalEditSection = section },
                                    onEditFaculty = { showEditFacultySheet = true },
                                    onTermUpdated = { termPrefs = it },
                                    onSyncNow = onSyncNow,
                                )
                            }
                        }
                    }
                } else {
                    // Dedicated Settings Screen (Overview Hub + Focused Subpages)
                    when (activeSubpage) {
                        SettingsSubpage.Overview -> SettingsOverviewContent(
                            isFaculty = isFaculty,
                            institution = institution,
                            mfaStatus = mfaStatus,
                            activeDeviceCount = deviceTokens.size,
                            themePreference = themePreference,
                            appTheme = appTheme,
                            notifyClasses = notifyClasses,
                            notifyGrades = notifyGrades,
                            notifyAnnouncements = notifyAnnouncements,
                            notifyDues = notifyDues,
                            offlineOnlyMode = offlineOnlyMode,
                            appVersionName = appVersionName,
                            serverVersionName = resolvedServerVersion,
                            updateRepo = updateRepo,
                            onCheckForUpdates = onCheckForUpdates,
                            recentErrorCount = recordedErrorEntries.size,
                            onOpenSubpage = { settingsSubpage = it },
                            onOpenHelpDesk = { showHelpDeskSheet = true },
                            onOpenErrorLog = { showErrorLogSheet = true },
                            onOpenDialog = { dialog = it },
                            onSignOutRequest = { confirmSignOut = true },
                        )

                        SettingsSubpage.Security -> SecurityTabContent(
                            account = account,
                            profileEmail = profile.email.takeIf { it.isNotBlank() } ?: mfaStatus.emailAddress,
                            institution = institution,
                            isLive = isLive,
                            mfaStatus = mfaStatus,
                            mfaLoading = mfaLoading,
                            mfaUnsupported = mfaUnsupported,
                            mfaBusy = mfaBusy,
                            mfaFeedback = mfaFeedback,
                            mfaFeedbackIsError = mfaFeedbackIsError,
                            onDismissMfaFeedback = { mfaFeedback = null },
                            onToggleMfaProtection = { desiredEnabled ->
                                if (mfaBusy) return@SecurityTabContent
                                mfaFeedback = null
                                if (!desiredEnabled) {
                                    pendingMfaConfirm = PendingMfaConfirmAction.PauseProtection
                                } else if (liveToken == null) {
                                    mfaStatus = mfaStatus.copy(
                                        securityTwoFactorEnabled = true,
                                        requiresTwoFactorChallenge = mfaStatus.hasAnyMethodConfigured,
                                    )
                                    mfaFeedback = "Preview: Two-factor login protection is now on."
                                    mfaFeedbackIsError = false
                                } else {
                                    mfaBusy = true
                                    mfaScope.launch {
                                        when (val res = updateMfaProtection(institution.serverUrl, liveToken, enabled = true)) {
                                            is KoApiResult.Success -> {
                                                mfaStatus = res.value.status
                                                mfaFeedback = res.value.message
                                                mfaFeedbackIsError = false
                                            }
                                            is KoApiResult.Failure -> {
                                                mfaFeedback = res.message
                                                mfaFeedbackIsError = true
                                            }
                                        }
                                        mfaBusy = false
                                    }
                                }
                            },
                            onToggleMfaEmail = { desiredEnabled ->
                                if (mfaBusy) return@SecurityTabContent
                                mfaFeedback = null
                                if (!desiredEnabled) {
                                    pendingMfaConfirm = PendingMfaConfirmAction.DisableEmail
                                } else if (liveToken == null) {
                                    val count = (if (mfaStatus.authenticatorAppEnabled) 1 else 0) +
                                        (if (mfaStatus.passkeysCount > 0) 1 else 0) + 1
                                    mfaStatus = mfaStatus.copy(
                                        emailAuthEnabled = true,
                                        configuredMethodsCount = count,
                                        requiresTwoFactorChallenge = mfaStatus.securityTwoFactorEnabled,
                                    )
                                    mfaFeedback = "Preview: Email verification codes enabled."
                                    mfaFeedbackIsError = false
                                } else {
                                    mfaBusy = true
                                    mfaScope.launch {
                                        when (val res = updateMfaEmailAuth(institution.serverUrl, liveToken, enabled = true)) {
                                            is KoApiResult.Success -> {
                                                mfaStatus = res.value.status
                                                mfaFeedback = res.value.message
                                                mfaFeedbackIsError = false
                                            }
                                            is KoApiResult.Failure -> {
                                                mfaFeedback = res.message
                                                mfaFeedbackIsError = true
                                            }
                                        }
                                        mfaBusy = false
                                    }
                                }
                            },
                            onOpenAuthenticatorApp = { showAuthenticatorSheet = true },
                            activeDeviceCount = deviceTokens.size,
                            biometricLockEnabled = biometricLockEnabled,
                            onBiometricLockChange = onBiometricLockChange,
                            platformActions = platformActions,
                            onOpenDevices = { showActiveDevicesSheet = true },
                            onOpenChangePassword = {
                                if (isLive) showChangePasswordSheet = true else dialog = ProfileDialog.Password
                            },
                            onOpenPasskeys = {
                                if (liveToken != null) {
                                    showPasskeySheet = true
                                } else {
                                    mfaFeedback = "Connect to your live campus portal to register hardware or biometric passkeys."
                                    mfaFeedbackIsError = false
                                }
                            },
                        )

                        SettingsSubpage.Appearance -> SettingsAppearanceContent(
                            institution = institution,
                            themePreference = themePreference,
                            onThemePreferenceChange = onThemePreferenceChange,
                            appTheme = appTheme,
                            onAppThemeChange = onAppThemeChange,
                        )

                        SettingsSubpage.Notifications -> SettingsNotificationsContent(
                            isFaculty = isFaculty,
                            notifyClasses = notifyClasses,
                            onNotifyClassesChange = {
                                notifyClasses = it
                                preferences.notifyClasses = it
                                syncAllNotifications()
                            },
                            notifyGrades = notifyGrades,
                            onNotifyGradesChange = {
                                notifyGrades = it
                                preferences.notifyGrades = it
                                syncAllNotifications()
                            },
                            notifyAnnouncements = notifyAnnouncements,
                            onNotifyAnnouncementsChange = {
                                notifyAnnouncements = it
                                preferences.notifyAnnouncements = it
                                syncAllNotifications()
                            },
                            notifyDues = notifyDues,
                            onNotifyDuesChange = {
                                notifyDues = it
                                preferences.notifyDues = it
                                syncAllNotifications()
                            },
                            notifyLms = notifyLms,
                            onNotifyLmsChange = {
                                notifyLms = it
                                preferences.notifyLms = it
                                syncAllNotifications()
                            },
                            reminderMinutesBefore = reminderMinutesBefore,
                            onReminderMinutesChange = { mins ->
                                reminderMinutesBefore = mins
                                preferences.reminderMinutesBefore = mins
                                syncAllNotifications(requestPermission = false)
                            },
                            quietHoursEnabled = quietHoursEnabled,
                            onQuietHoursChange = { enabled ->
                                quietHoursEnabled = enabled
                                preferences.quietHoursStart = if (enabled) "22:00" else null
                                preferences.quietHoursEnd = if (enabled) "07:00" else null
                                syncAllNotifications(requestPermission = false)
                            },
                            isLive = isLive && liveToken != null,
                            calendarFeedUrls = calendarFeedUrls,
                            calendarFeedBusy = calendarFeedBusy,
                            onFetchCalendarFeed = {
                                val token = liveToken ?: return@SettingsNotificationsContent
                                mfaScope.launch {
                                    calendarFeedBusy = true
                                    when (val res = fetchCalendarFeedUrls(institution.serverUrl, token)) {
                                        is KoApiResult.Success -> {
                                            calendarFeedUrls = res.value
                                            reminderStatus = "Calendar feed ready — tap Subscribe or Copy URL."
                                        }
                                        is KoApiResult.Failure -> reminderStatus = res.message
                                    }
                                    calendarFeedBusy = false
                                }
                            },
                            onRegenerateCalendarFeed = {
                                val token = liveToken ?: return@SettingsNotificationsContent
                                mfaScope.launch {
                                    calendarFeedBusy = true
                                    when (val res = regenerateCalendarFeedUrls(institution.serverUrl, token)) {
                                        is KoApiResult.Success -> {
                                            calendarFeedUrls = res.value
                                            reminderStatus = "Calendar feed token rotated."
                                        }
                                        is KoApiResult.Failure -> reminderStatus = res.message
                                    }
                                    calendarFeedBusy = false
                                }
                            },
                            onOpenCalendarFeed = { url ->
                                if (!platformActions.openExternalUri(url)) {
                                    platformActions.copyToClipboard("KoAkademy Calendar Feed", url)
                                    reminderStatus = "Copied calendar subscription URL to clipboard."
                                }
                            },
                            onCopyCalendarFeed = { url ->
                                platformActions.copyToClipboard("KoAkademy Calendar Feed", url)
                                reminderStatus = "Copied calendar subscription URL."
                            },
                            reminderStatus = reminderStatus,
                            preferences = preferences,
                            onOpenPush = { showPushSheet = true },
                        )

                        SettingsSubpage.Connection -> SettingsConnectionContent(
                            institution = institution,
                            canChangeServer = canChangeServer,
                            offlineOnlyMode = offlineOnlyMode,
                            onOfflineModeChange = onOfflineModeChange,
                            lastSyncedAt = lastSyncedAt,
                            onOpenServerConnect = onOpenServerConnect,
                            onSyncNow = onSyncNow,
                        )
                    }
                }
            }
        }
    }

    // ── Bottom Sheets & Modals ────────────────────────────────────────────────
    if (showCampusId) {
        DigitalCampusIdSheet(
            account = account.copy(name = profile.name.ifBlank { account.name }),
            institution = institution,
            avatarUrl = profile.avatarUrl,
            localAvatarBytes = localAvatarPreview,
            onDismiss = { showCampusId = false },
        )
    }

    if (showPhotoSheet) {
        ProfilePhotoSheet(
            account = account,
            profile = profile,
            localDemoAvatarBytes = localAvatarPreview,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onAvatarSaved = { updatedProfile, localBytes, message ->
                profile = updatedProfile
                localAvatarPreview = localBytes
                onAvatarUpdated(updatedProfile.avatarUrl, localBytes)
                saveBanner = message
            },
            onDismiss = { showPhotoSheet = false },
        )
    }

    val activeDocSlot = selectedDocumentKey?.let { key ->
        documentVault?.documents?.firstOrNull { it.key == key }
    }
    if (activeDocSlot != null) {
        StudentDocumentDetailSheet(
            slot = activeDocSlot,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onVaultUpdated = { updatedVault, localUpload, localRemoved, message ->
                when {
                    updatedVault != null -> documentVault = updatedVault
                    localUpload != null -> documentVault = documentVault?.withLocalUpload(activeDocSlot.key, localUpload)
                    localRemoved -> documentVault = documentVault?.withLocalRemoval(activeDocSlot.key)
                }
                saveBanner = message
            },
            onDismiss = { selectedDocumentKey = null },
        )
    }

    if (showEditAccountSheet) {
        EditAccountProfileSheet(
            profile = profile,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onSaved = { updated, message ->
                profile = updated
                saveBanner = message
            },
            onDismiss = { showEditAccountSheet = false },
        )
    }

    val activeStudentSection = studentPersonalEditSection
    if (activeStudentSection != null && profile.student != null) {
        EditStudentPersonalSheet(
            profile = profile,
            student = profile.student!!,
            initialSection = activeStudentSection,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onSaved = { updated, message ->
                profile = updated
                saveBanner = message
            },
            onDismiss = { studentPersonalEditSection = null },
        )
    }

    if (showEditFacultySheet && profile.faculty != null) {
        EditFacultyProfileSheet(
            faculty = profile.faculty!!,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onSaved = { updatedPhone, updatedHours, updatedBio ->
                profile = profile.copy(
                    phone = updatedPhone ?: profile.phone,
                    faculty = profile.faculty?.copy(
                        phoneNumber = updatedPhone,
                        officeHours = updatedHours,
                        biography = updatedBio,
                    ),
                )
                saveBanner = "Faculty dossier updated."
            },
            onDismiss = { showEditFacultySheet = false },
        )
    }

    if (showActiveDevicesSheet) {
        ActiveDevicesSheet(
            tokens = deviceTokens,
            loading = tokensLoading,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onTokensChanged = { deviceTokens = it },
            onSignedOutAll = onSignOut,
            onDismiss = { showActiveDevicesSheet = false },
        )
    }

    if (dialog == ProfileDialog.About) {
        AboutAppSheet(
            institution = institution,
            preferences = preferences,
            platformActions = platformActions,
            appVersionName = appVersionName,
            updateRepo = updateRepo,
            onCheckForUpdates = onCheckForUpdates,
            onServerVersionResolved = { ver, _ ->
                if (ver.isNotBlank() && !ver.equals("Unknown", ignoreCase = true)) {
                    resolvedServerVersion = ver
                }
            },
            onClose = { dialog = null },
        )
    } else {
        ProfileInfoSheet(
            dialog = dialog,
            account = account,
            institution = institution,
            platformActions = platformActions,
            appVersionName = appVersionName,
            onClose = { dialog = null },
        )
    }

    if (showPushSheet) {
        SelfHostedPushSheet(
            preferences = preferences,
            institution = institution,
            platformActions = platformActions,
            onDismiss = { showPushSheet = false },
        )
    }

    if (showPasskeySheet && liveToken != null) {
        PasskeyManagementSheet(
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            institutionName = institution.name,
            passkeysSupported = mfaStatus.passkeysSupported,
            passkeyAppVerified = mfaStatus.passkeyAppVerified,
            passkeyRpId = mfaStatus.passkeyRpId,
            onDismiss = {
                showPasskeySheet = false
                mfaScope.launch {
                    when (val res = fetchMfaStatus(institution.serverUrl, liveToken)) {
                        is KoApiResult.Success -> mfaStatus = res.value
                        is KoApiResult.Failure -> Unit
                    }
                }
            },
        )
    }

    if (showAuthenticatorSheet) {
        AuthenticatorAppSheet(
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            institutionName = institution.name,
            accountEmail = profile.email.takeIf { it.isNotBlank() } ?: mfaStatus.emailAddress ?: account.id,
            status = mfaStatus,
            onStatusUpdated = { updated, message ->
                mfaStatus = updated
                mfaFeedback = message
                mfaFeedbackIsError = false
            },
            onDismiss = { showAuthenticatorSheet = false },
        )
    }

    pendingMfaConfirm?.let { action ->
        val isPause = action == PendingMfaConfirmAction.PauseProtection
        MfaPasswordConfirmModal(
            eyebrow = if (isPause) "Login protection" else "Email verification codes",
            title = if (isPause) "Pause two-factor login protection?" else "Disable email codes?",
            body = if (isPause) {
                "You will sign in with your password only. Your saved passkeys, email option, and authenticator app remain stored."
            } else {
                "You will stop receiving 6-digit login verification codes by email."
            },
            confirmText = if (isPause) "Pause protection" else "Disable",
            isDanger = !isPause,
            requirePassword = mfaStatus.hasPassword,
            icon = if (isPause) Icons.Outlined.Shield else Icons.Outlined.MailOutline,
            onDismiss = { pendingMfaConfirm = null },
            onConfirm = { password ->
                if (liveToken == null) {
                    if (isPause) {
                        mfaStatus = mfaStatus.copy(
                            securityTwoFactorEnabled = false,
                            requiresTwoFactorChallenge = false,
                        )
                        mfaFeedback = "Preview: Two-factor login protection paused."
                    } else {
                        val count = (if (mfaStatus.authenticatorAppEnabled) 1 else 0) +
                            (if (mfaStatus.passkeysCount > 0) 1 else 0)
                        mfaStatus = mfaStatus.copy(
                            emailAuthEnabled = false,
                            configuredMethodsCount = count,
                            requiresTwoFactorChallenge = mfaStatus.securityTwoFactorEnabled && count > 0,
                        )
                        mfaFeedback = "Preview: Email verification codes disabled."
                    }
                    mfaFeedbackIsError = false
                    pendingMfaConfirm = null
                    null
                } else {
                    val res = if (isPause) {
                        updateMfaProtection(institution.serverUrl, liveToken, enabled = false, currentPassword = password)
                    } else {
                        updateMfaEmailAuth(institution.serverUrl, liveToken, enabled = false, currentPassword = password)
                    }
                    when (res) {
                        is KoApiResult.Success -> {
                            mfaStatus = res.value.status
                            mfaFeedback = res.value.message
                            mfaFeedbackIsError = false
                            pendingMfaConfirm = null
                            null
                        }

                        is KoApiResult.Failure -> res.message
                    }
                }
            },
        )
    }

    if (showChangePasswordSheet && liveToken != null) {
        ChangePasswordSheet(
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onDismiss = { showChangePasswordSheet = false },
        )
    }

    inspectedError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedError = null },
            onRetry = { refreshNonce++ },
            onSignInAgain = onSignOut,
        )
    }

    if (showHelpDeskSheet) {
        StudentHelpDeskSheet(
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            institutionName = institution.name,
            supportEmail = institution.supportEmail.takeIf { it.isNotBlank() },
            onEmailSupport = {
                platformActions.openEmail(
                    email = institution.supportEmail,
                    subject = "Campus Support Inquiry (${account.id})",
                    body = "Institution: ${institution.name}\nAccount ID: ${account.id}\n\n",
                )
            },
            onDismiss = { showHelpDeskSheet = false },
        )
    }

    if (showErrorLogSheet) {
        KoErrorLogSheet(
            onDismiss = { showErrorLogSheet = false },
        )
    }

    if (confirmSignOut) {
        SignOutConfirmSheet(
            onCancel = { confirmSignOut = false },
            onConfirm = {
                confirmSignOut = false
                onSignOut()
            },
        )
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileExpressiveTopBar(
    campusName: String,
    isLive: Boolean,
    loading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onBack,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
            ),
            modifier = Modifier.size(42.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = campusName,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isLive) {
            FilledTonalIconButton(
                onClick = onRefresh,
                enabled = !loading,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                ),
                modifier = Modifier.size(42.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh profile",
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        FilledTonalIconButton(
            onClick = onOpenSettings,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
            ),
            modifier = Modifier.size(42.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Open settings",
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsExpressiveTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onBack,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
            ),
            modifier = Modifier.size(42.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ── Editorial Portrait Stage ──────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileEditorialHeader(
    account: PortalAccount,
    profile: UserProfileSnapshot,
    localAvatarBytes: ByteArray?,
    compact: Boolean = false,
    onEditPhoto: () -> Unit,
    onEditAccount: () -> Unit,
    onOpenCampusId: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val avatarShape = expressiveAvatarShapeFor(account.role)
    val avatarInteraction = remember { MutableInteractionSource() }
    val avatarScale = pressScale(avatarInteraction, pressedScale = 0.94f)
    val displayName = profile.name.ifBlank { account.name ?: "Institutional account" }
    val primarySubtitle = when (account.role) {
        PortalRole.Student -> listOfNotNull(
            profile.student?.courseTitle?.takeIf { it.isNotBlank() },
            profile.student?.academicYear?.takeIf { it.isNotBlank() },
        ).joinToString(" · ").ifEmpty { profile.department?.takeIf { it.isNotBlank() } ?: account.affiliation ?: "Student" }

        PortalRole.Faculty -> listOfNotNull(
            profile.position?.takeIf { it.isNotBlank() },
            profile.faculty?.department?.takeIf { it.isNotBlank() } ?: profile.department?.takeIf { it.isNotBlank() },
        ).joinToString(" · ").ifEmpty { account.affiliation ?: "Faculty member" }

        PortalRole.Admin -> listOfNotNull(
            profile.position?.takeIf { it.isNotBlank() },
            profile.department?.takeIf { it.isNotBlank() },
        ).joinToString(" · ").ifEmpty { account.affiliation ?: "Campus administrator" }
    }
    val roleLabel = when (account.role) {
        PortalRole.Student -> "Student"
        PortalRole.Faculty -> "Faculty"
        PortalRole.Admin -> "Administrator"
    }
    val idLabel = profile.student?.studentId?.takeIf { it.isNotBlank() }
        ?: profile.faculty?.facultyIdNumber?.takeIf { it.isNotBlank() }
        ?: account.id
    val initials = account.copy(name = displayName).avatarLabel()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 24.dp else 30.dp),
        color = colors.surfaceContainerLow,
    ) {
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .graphicsLayer {
                            scaleX = avatarScale
                            scaleY = avatarScale
                        }
                        .clickable(
                            interactionSource = avatarInteraction,
                            indication = null,
                            onClick = onEditPhoto,
                        ),
                    shape = avatarShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    when {
                        localAvatarBytes != null -> {
                            KoPickedImagePreview(
                                bytes = localAvatarBytes,
                                contentDescription = "$displayName profile photo",
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        !profile.avatarUrl.isNullOrBlank() -> {
                            KoRemotePhoto(
                                url = profile.avatarUrl,
                                contentDescription = "$displayName profile photo",
                                modifier = Modifier.fillMaxSize(),
                                fallback = {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                            )
                        }

                        else -> {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$roleLabel · $idLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalIconButton(
                    onClick = onEditAccount,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                    ),
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit profile",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            return@Surface
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Sculptural M3 Expressive Organic Avatar with floating camera badge
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        scaleX = avatarScale
                        scaleY = avatarScale
                    }
                    .clickable(
                        interactionSource = avatarInteraction,
                        indication = null,
                        onClick = onEditPhoto,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(90.dp),
                    shape = avatarShape,
                    color = colors.primaryContainer.copy(alpha = 0.35f),
                ) {}
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = avatarShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    when {
                        localAvatarBytes != null -> {
                            KoPickedImagePreview(
                                bytes = localAvatarBytes,
                                contentDescription = "$displayName profile photo",
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        !profile.avatarUrl.isNullOrBlank() -> {
                            KoRemotePhoto(
                                url = profile.avatarUrl,
                                contentDescription = "$displayName profile photo",
                                modifier = Modifier.fillMaxSize(),
                                fallback = {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                            )
                        }

                        else -> {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .border(2.dp, colors.surfaceContainerLow, CircleShape),
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Change profile photo",
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = primarySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Text(
                        text = roleLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                ) {
                    Text(
                        text = idLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            profile.bio?.takeIf { it.isNotBlank() }?.let { bio ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            // Expressive Morphing Primary Action Pair
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onEditAccount,
                    shapes = ButtonDefaults.shapesFor(44.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1.15f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Edit profile", style = MaterialTheme.typography.labelLarge)
                }
                FilledTonalButton(
                    onClick = onOpenCampusId,
                    shapes = ButtonDefaults.shapesFor(44.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Campus ID", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileCompletenessBanner(
    percentage: Int,
    missingFields: List<String>,
    onCompleteClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCompleteClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.secondaryContainer.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Complete your profile",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSecondaryContainer,
                    )
                    Text(
                        text = "Missing: ${missingFields.take(2).joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSecondaryContainer.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            LinearWavyProgressIndicator(
                progress = { (percentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.surfaceContainerHighest,
            )
        }
    }
}

// ── Genuine Material 3 Expressive Connected Toggle Button Group ──────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileExpressiveTabBar(
    tabs: List<ProfileTab>,
    selected: ProfileTab,
    documentsAttentionCount: Int,
    onSelect: (ProfileTab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val compactStacked = tabs.size >= 4
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        tabs.forEachIndexed { idx, tab ->
            val checked = tab == selected
            val shapes = when (idx) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                tabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            TonalToggleButton(
                checked = checked,
                onCheckedChange = { if (it) onSelect(tab) },
                shapes = shapes,
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary,
                ),
                contentPadding = if (compactStacked) {
                    PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                } else {
                    PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                },
                modifier = Modifier.weight(1f),
            ) {
                if (compactStacked) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            if (tab == ProfileTab.Documents && documentsAttentionCount > 0 && !checked) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(colors.error),
                                )
                            }
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ── Personal Tab ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PersonalTabContent(
    account: PortalAccount,
    profile: UserProfileSnapshot,
    institution: InstitutionBrandConfig,
    termPrefs: UserTermPreferences,
    liveToken: String?,
    platformActions: PlatformActions,
    onEditAccount: () -> Unit,
    onEditStudentPersonal: (StudentPersonalEditSection) -> Unit,
    onEditFaculty: () -> Unit,
    onTermUpdated: (UserTermPreferences) -> Unit,
    onSyncNow: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    // 1. Account & Contact — Editable for every user role
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(
            title = "Account & contact",
            actionLabel = "Edit",
            onAction = onEditAccount,
        )

        val email = profile.email.ifBlank { "${account.id}@${institution.subtitle}" }
        val phone = profile.phone?.takeIf { it.isNotBlank() }
            ?: profile.student?.phone?.takeIf { it.isNotBlank() }
            ?: profile.faculty?.phoneNumber?.takeIf { it.isNotBlank() }
        val location = profile.fullLocation
            ?: profile.student?.address?.takeIf { it.isNotBlank() }
            ?: profile.faculty?.addressLine1?.takeIf { it.isNotBlank() }
        val website = profile.website?.takeIf { it.isNotBlank() }

        val contactItems = buildList {
            add("email")
            add("phone")
            add("address")
            if (website != null) add("website")
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            contactItems.forEachIndexed { idx, key ->
                val tileShape = expressiveSegmentedShape(idx, contactItems.size)
                when (key) {
                    "email" -> ExpressiveInfoTile(
                        shape = tileShape,
                        icon = Icons.Outlined.MailOutline,
                        iconContainer = colors.primaryContainer,
                        iconTint = colors.onPrimaryContainer,
                        caption = "Email address",
                        value = email,
                        onClick = { platformActions.openEmail(email = email, subject = "") },
                        trailing = {
                            ExpressiveMiniActionPill(
                                text = "Email",
                                containerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                                onClick = { platformActions.openEmail(email = email, subject = "") },
                            )
                        },
                    )

                    "phone" -> ExpressiveInfoTile(
                        shape = tileShape,
                        icon = Icons.Outlined.Phone,
                        iconContainer = colors.secondaryContainer,
                        iconTint = colors.onSecondaryContainer,
                        caption = "Phone number",
                        value = phone ?: "Not added yet · Tap to add",
                        mutedValue = phone == null,
                        onClick = {
                            if (phone != null) platformActions.openDialer(phone) else onEditAccount()
                        },
                        trailing = if (phone != null) {
                            {
                                ExpressiveMiniActionPill(
                                    text = "Call",
                                    containerColor = colors.tertiaryContainer,
                                    contentColor = colors.onTertiaryContainer,
                                    onClick = { platformActions.openDialer(phone) },
                                )
                            }
                        } else {
                            null
                        },
                    )

                    "address" -> ExpressiveInfoTile(
                        shape = tileShape,
                        icon = Icons.Outlined.LocationOn,
                        iconContainer = colors.surfaceContainerHigh,
                        iconTint = colors.onSurfaceVariant,
                        caption = "Home / campus address",
                        value = location ?: "Add your address",
                        mutedValue = location == null,
                        onClick = onEditAccount,
                    )

                    "website" -> ExpressiveInfoTile(
                        shape = tileShape,
                        icon = Icons.Outlined.Language,
                        iconContainer = colors.surfaceContainerHigh,
                        iconTint = colors.onSurfaceVariant,
                        caption = "Website / portfolio",
                        value = website!!,
                        onClick = onEditAccount,
                    )
                }
            }
        }
    }

    // 2. Role-Specific Personal Dossier
    profile.student?.let { student ->
        // Student Personal Details — clean 2-column expressive mini-cards for instant scannability!
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveSectionHeader(
                title = "Personal details",
                actionLabel = "Edit",
                onAction = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                // Academic Program Highlight Tile (Top)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(expressiveSegmentedShape(0, 3))
                        .clickable { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                    shape = expressiveSegmentedShape(0, 3),
                    color = colors.primaryContainer.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = MaterialShapes.Cookie7Sided.toShape(),
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROGRAM & STANDING",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                            Text(
                                text = student.courseTitle ?: "Enrolled student",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = listOfNotNull(
                                    student.studentId.takeIf { it.isNotBlank() }?.let { "ID $it" },
                                    student.academicYear?.takeIf { it.isNotBlank() },
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                // 2-Column Personal Attributes Grid (Middle + Bottom)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    ExpressiveMetricTile(
                        caption = "Birth date",
                        value = student.birthDate ?: "Not set",
                        muted = student.birthDate.isNullOrBlank(),
                        shape = RoundedCornerShape(6.dp),
                        onClick = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveMetricTile(
                        caption = "Gender",
                        value = student.gender ?: "Not set",
                        muted = student.gender.isNullOrBlank(),
                        shape = RoundedCornerShape(6.dp),
                        onClick = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                        modifier = Modifier.weight(1f),
                    )
                }

                val hasReligion = !student.religion.isNullOrBlank()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    ExpressiveMetricTile(
                        caption = "Civil status",
                        value = student.civilStatus ?: "Not set",
                        muted = student.civilStatus.isNullOrBlank(),
                        shape = if (hasReligion) {
                            RoundedCornerShape(6.dp)
                        } else {
                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 6.dp)
                        },
                        onClick = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveMetricTile(
                        caption = "Nationality",
                        value = student.nationality ?: "Not set",
                        muted = student.nationality.isNullOrBlank(),
                        shape = if (hasReligion) {
                            RoundedCornerShape(6.dp)
                        } else {
                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 24.dp)
                        },
                        onClick = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (hasReligion) {
                    ExpressiveMetricTile(
                        caption = "Religion",
                        value = student.religion.orEmpty(),
                        muted = false,
                        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                        onClick = { onEditStudentPersonal(StudentPersonalEditSection.Details) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Emergency & Family — Prominent 1-tap Call card + Family tiles
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveSectionHeader(
                title = "Emergency & family",
                actionLabel = "Edit",
                onAction = { onEditStudentPersonal(StudentPersonalEditSection.Emergency) },
            )

            val hasParents = !student.fatherName.isNullOrBlank() || !student.motherName.isNullOrBlank()
            val hasEmergency = !student.emergencyContactName.isNullOrBlank() || !student.emergencyContactPhone.isNullOrBlank()
            val topShape = if (hasParents) {
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
            } else {
                RoundedCornerShape(24.dp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                ExpressiveInfoTile(
                    shape = topShape,
                    icon = Icons.Outlined.ContactEmergency,
                    iconContainer = if (hasEmergency) colors.tertiaryContainer else colors.surfaceContainerHigh,
                    iconTint = if (hasEmergency) colors.onTertiaryContainer else colors.onSurfaceVariant,
                    caption = student.emergencyContactRelationship?.let { "Emergency · $it" } ?: "Emergency contact",
                    value = if (hasEmergency) {
                        listOfNotNull(
                            student.emergencyContactName?.takeIf { it.isNotBlank() },
                            student.emergencyContactPhone?.takeIf { it.isNotBlank() },
                        ).joinToString("\n")
                    } else {
                        "Add an emergency contact"
                    },
                    mutedValue = !hasEmergency,
                    onClick = {
                        student.emergencyContactPhone?.takeIf { it.isNotBlank() }?.let { phone ->
                            platformActions.openDialer(phone)
                        } ?: onEditStudentPersonal(StudentPersonalEditSection.Emergency)
                    },
                    trailing = student.emergencyContactPhone?.takeIf { it.isNotBlank() }?.let { phone ->
                        {
                            FilledTonalButton(
                                onClick = { platformActions.openDialer(phone) },
                                shapes = ButtonDefaults.shapesFor(36.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Call", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    },
                )

                if (hasParents) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        ExpressiveMetricTile(
                            caption = "Father",
                            value = student.fatherName ?: "Not set",
                            muted = student.fatherName.isNullOrBlank(),
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 6.dp),
                            onClick = { onEditStudentPersonal(StudentPersonalEditSection.Emergency) },
                            modifier = Modifier.weight(1f),
                        )
                        ExpressiveMetricTile(
                            caption = "Mother",
                            value = student.motherName ?: "Not set",
                            muted = student.motherName.isNullOrBlank(),
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 24.dp),
                            onClick = { onEditStudentPersonal(StudentPersonalEditSection.Emergency) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Educational Background — Clean Timeline Cards with Year Pills (never crushes labels!)
        val eduItems = buildList {
            student.seniorHighSchool?.takeIf { it.isNotBlank() }?.let {
                add(Triple("Senior High School", it, student.seniorHighYear))
            }
            student.highSchool?.takeIf { it.isNotBlank() }?.let {
                add(Triple("Junior High School", it, student.highSchoolYear))
            }
            student.elementarySchool?.takeIf { it.isNotBlank() }?.let {
                add(Triple("Elementary School", it, student.elementaryYear))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveSectionHeader(
                title = "Educational background",
                actionLabel = "Edit",
                onAction = { onEditStudentPersonal(StudentPersonalEditSection.Education) },
            )
            if (eduItems.isEmpty()) {
                ExpressiveInfoTile(
                    shape = RoundedCornerShape(24.dp),
                    icon = Icons.Outlined.School,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    caption = "School history",
                    value = "Add your previous schools",
                    mutedValue = true,
                    onClick = { onEditStudentPersonal(StudentPersonalEditSection.Education) },
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    eduItems.forEachIndexed { idx, (level, school, year) ->
                        ExpressiveInfoTile(
                            shape = expressiveSegmentedShape(idx, eduItems.size),
                            icon = Icons.Outlined.School,
                            iconContainer = if (idx == 0) colors.primaryContainer else colors.surfaceContainerHigh,
                            iconTint = if (idx == 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            caption = level,
                            value = school,
                            onClick = { onEditStudentPersonal(StudentPersonalEditSection.Education) },
                            trailing = year?.takeIf { it.isNotBlank() }?.let { y ->
                                {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer,
                                    ) {
                                        Text(
                                            text = y,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    profile.faculty?.let { faculty ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveSectionHeader(
                title = "Faculty dossier",
                actionLabel = "Edit",
                onAction = onEditFaculty,
            )

            val facRows = buildList {
                add("officeHours")
                if (!faculty.department.isNullOrBlank()) add("department")
                if (!faculty.education.isNullOrBlank()) add("education")
                if (!faculty.biography.isNullOrBlank()) add("biography")
                if (faculty.coursesTaught.isNotEmpty()) add("courses")
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                facRows.forEachIndexed { idx, key ->
                    val shape = expressiveSegmentedShape(idx, facRows.size)
                    when (key) {
                        "officeHours" -> ExpressiveInfoTile(
                            shape = shape,
                            icon = Icons.Outlined.Schedule,
                            iconContainer = colors.primaryContainer,
                            iconTint = colors.onPrimaryContainer,
                            caption = "Consultation & office hours",
                            value = faculty.officeHours ?: "Add your office hours",
                            mutedValue = faculty.officeHours.isNullOrBlank(),
                            onClick = onEditFaculty,
                        )

                        "department" -> ExpressiveInfoTile(
                            shape = shape,
                            icon = Icons.Outlined.School,
                            iconContainer = colors.secondaryContainer,
                            iconTint = colors.onSecondaryContainer,
                            caption = "Department · ID ${faculty.facultyIdNumber.ifBlank { account.id }}",
                            value = faculty.department!!,
                            onClick = onEditFaculty,
                        )

                        "education" -> ExpressiveInfoTile(
                            shape = shape,
                            icon = Icons.Outlined.Badge,
                            iconContainer = colors.surfaceContainerHigh,
                            iconTint = colors.onSurfaceVariant,
                            caption = "Academic credentials",
                            value = faculty.education!!,
                            onClick = onEditFaculty,
                        )

                        "biography" -> ExpressiveInfoTile(
                            shape = shape,
                            icon = Icons.Outlined.Person,
                            iconContainer = colors.surfaceContainerHigh,
                            iconTint = colors.onSurfaceVariant,
                            caption = "Biography",
                            value = faculty.biography!!,
                            onClick = onEditFaculty,
                        )

                        "courses" -> Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = shape,
                            color = colors.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "COURSES TAUGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    faculty.coursesTaught.forEach { course ->
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.secondaryContainer,
                                            contentColor = colors.onSecondaryContainer,
                                        ) {
                                            Text(
                                                text = course,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (account.role == PortalRole.Admin && profile.student == null && profile.faculty == null) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveSectionHeader(title = "Administrative office")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                ExpressiveInfoTile(
                    shape = expressiveSegmentedShape(0, 3),
                    icon = Icons.Outlined.AdminPanelSettings,
                    iconContainer = colors.primaryContainer,
                    iconTint = colors.onPrimaryContainer,
                    caption = "Position & office",
                    value = listOfNotNull(
                        profile.position?.takeIf { it.isNotBlank() },
                        profile.department?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ").ifEmpty { "Portal Administrator" },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    ExpressiveMetricTile(
                        caption = "Account ID",
                        value = account.id,
                        muted = false,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveMetricTile(
                        caption = "Role scope",
                        value = profile.role.ifBlank { "Administrator" }
                            .replace('_', ' ')
                            .replaceFirstChar { it.uppercase() },
                        muted = false,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
                ExpressiveInfoTile(
                    shape = expressiveSegmentedShape(2, 3),
                    icon = Icons.Outlined.Dns,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    caption = "Campus server",
                    value = "${institution.subtitle} · ${institution.capabilities.size} enabled modules",
                )
            }
        }
    }

    // 3. Academic Term & School Year Preferences
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Academic period")
        AcademicTermPreferencesCard(
            termPrefs = termPrefs,
            serverUrl = institution.serverUrl.takeIf { !institution.isDemo },
            bearerToken = liveToken,
            onUpdated = onTermUpdated,
            onSyncPortal = onSyncNow,
        )
    }
}

// ── Security Tab ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SecurityTabContent(
    account: PortalAccount,
    profileEmail: String?,
    institution: InstitutionBrandConfig,
    isLive: Boolean,
    mfaStatus: KoMfaStatus,
    mfaLoading: Boolean,
    mfaUnsupported: Boolean,
    mfaBusy: Boolean,
    mfaFeedback: String?,
    mfaFeedbackIsError: Boolean,
    onDismissMfaFeedback: () -> Unit,
    onToggleMfaProtection: (Boolean) -> Unit,
    onToggleMfaEmail: (Boolean) -> Unit,
    onOpenAuthenticatorApp: () -> Unit,
    activeDeviceCount: Int,
    biometricLockEnabled: Boolean,
    onBiometricLockChange: (Boolean) -> Unit,
    platformActions: PlatformActions,
    onOpenDevices: () -> Unit,
    onOpenChangePassword: () -> Unit,
    onOpenPasskeys: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val authCap = rememberDeviceAuthCapability(platformActions)
    var lockTestMessage by remember { mutableStateOf<String?>(null) }
    val showPasskeys = true

    // 1. Unified Multi-Factor Authentication Hub (mirrors KoAkademy Web & Filament MFA)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Multi-factor authentication")

        // Dynamic M3 Expressive Protection Status Strip
        val protectionActive = mfaStatus.securityTwoFactorEnabled && mfaStatus.hasAnyMethodConfigured
        val protectionPaused = !mfaStatus.securityTwoFactorEnabled
        val bannerBg = when {
            protectionPaused -> colors.secondaryContainer.copy(alpha = 0.65f)
            protectionActive -> colors.primaryContainer.copy(alpha = 0.58f)
            else -> colors.surfaceContainerLow
        }
        val bannerFg = when {
            protectionPaused -> colors.onSecondaryContainer
            protectionActive -> colors.onPrimaryContainer
            else -> colors.onSurface
        }
        val badgeShape = when {
            protectionPaused -> MaterialShapes.Burst.toShape()
            protectionActive -> MaterialShapes.SoftBurst.toShape()
            else -> MaterialShapes.Arch.toShape()
        }

        val mfaRowCount = if (mfaUnsupported) 1 else if (showPasskeys) 5 else 4
        var mfaIdx = 0

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(mfaIdx++, mfaRowCount),
                color = bannerBg,
                contentColor = bannerFg,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = badgeShape,
                        color = when {
                            protectionPaused -> colors.secondary.copy(alpha = 0.22f)
                            protectionActive -> colors.primary
                            else -> colors.surfaceContainerHigh
                        },
                        contentColor = when {
                            protectionPaused -> colors.onSecondaryContainer
                            protectionActive -> colors.onPrimary
                            else -> colors.onSurfaceVariant
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (protectionActive) Icons.Outlined.VerifiedUser else Icons.Outlined.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = when {
                                mfaUnsupported -> "Managed on web portal"
                                mfaLoading -> "Checking MFA status…"
                                protectionPaused -> "Login protection is paused"
                                protectionActive -> "Login protection is on"
                                else -> "Add a verification method"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bannerFg,
                        )
                        Text(
                            text = when {
                                mfaUnsupported -> "Update your campus server to manage MFA directly from mobile."
                                protectionPaused -> "You'll sign in with password only. Saved methods remain stored."
                                protectionActive -> "${mfaStatus.configuredMethodsCount} saved ${if (mfaStatus.configuredMethodsCount == 1) "method" else "methods"} active after password sign-in."
                                else -> "Set up an authenticator app, email codes, or a passkey below."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = bannerFg.copy(alpha = 0.82f),
                        )
                    }
                    if (!mfaUnsupported && !mfaLoading) {
                        StatusPill(
                            text = when {
                                protectionPaused -> "Paused"
                                protectionActive -> "On"
                                else -> "Off"
                            },
                            tone = when {
                                protectionPaused -> StatusTone.Warning
                                protectionActive -> StatusTone.Success
                                else -> StatusTone.Neutral
                            },
                        )
                    }
                }
            }

            if (!mfaUnsupported) {
                // Master toggle: Require security check after password
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveSegmentedShape(mfaIdx++, mfaRowCount),
                    color = colors.surfaceContainerLow,
                ) {
                    KoSwitchRow(
                        icon = Icons.Outlined.Shield,
                        title = "Require security check after password",
                        subtitle = "Controls whether sign-in asks for your saved MFA methods",
                        checked = mfaStatus.securityTwoFactorEnabled,
                        onCheckedChange = { if (!mfaBusy) onToggleMfaProtection(it) },
                    )
                }

                // Method 1: Authenticator App (TOTP) + Recovery Codes
                ExpressiveActionTile(
                    shape = expressiveSegmentedShape(mfaIdx++, mfaRowCount),
                    icon = Icons.Outlined.PhonelinkLock,
                    iconContainer = if (mfaStatus.authenticatorAppEnabled) colors.tertiaryContainer else colors.surfaceContainerHigh,
                    iconTint = if (mfaStatus.authenticatorAppEnabled) colors.onTertiaryContainer else colors.onSurfaceVariant,
                    title = "Authenticator app",
                    subtitle = if (mfaStatus.authenticatorAppEnabled) {
                        "Active · ${mfaStatus.recoveryCodesCount} recovery ${if (mfaStatus.recoveryCodesCount == 1) "code" else "codes"} left"
                    } else {
                        "Google Authenticator, Authy, 1Password, or any TOTP app"
                    },
                    onClick = onOpenAuthenticatorApp,
                    trailing = {
                        StatusPill(
                            text = if (mfaStatus.authenticatorAppEnabled) "Saved" else "Set up",
                            tone = if (mfaStatus.authenticatorAppEnabled) StatusTone.Success else StatusTone.Primary,
                        )
                    },
                )

                // Method 2: Email Verification Codes
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveSegmentedShape(mfaIdx++, mfaRowCount),
                    color = colors.surfaceContainerLow,
                ) {
                    val targetEmail = profileEmail ?: mfaStatus.emailAddress ?: account.id
                    KoSwitchRow(
                        icon = Icons.Outlined.MailOutline,
                        title = "Email verification codes",
                        subtitle = if (mfaStatus.emailAuthEnabled) {
                            "Active · sends 6-digit code to $targetEmail"
                        } else {
                            "Receive a 6-digit code by email on sign-in"
                        },
                        checked = mfaStatus.emailAuthEnabled,
                        onCheckedChange = { if (!mfaBusy) onToggleMfaEmail(it) },
                    )
                }

                // Method 3: Passkeys (WebAuthn / Credential Manager)
                if (showPasskeys) {
                    val passkeyNeedsServerSetup = isLive &&
                        (!mfaStatus.passkeysSupported || mfaStatus.passkeyAppVerified == false)
                    ExpressiveActionTile(
                        shape = expressiveSegmentedShape(mfaIdx, mfaRowCount),
                        icon = Icons.Outlined.Key,
                        iconContainer = when {
                            mfaStatus.passkeysCount > 0 -> colors.primaryContainer
                            passkeyNeedsServerSetup -> colors.secondaryContainer
                            else -> colors.surfaceContainerHigh
                        },
                        iconTint = when {
                            mfaStatus.passkeysCount > 0 -> colors.onPrimaryContainer
                            passkeyNeedsServerSetup -> colors.onSecondaryContainer
                            else -> colors.onSurfaceVariant
                        },
                        title = "Passkeys",
                        subtitle = when {
                            passkeyNeedsServerSetup && mfaStatus.passkeysCount > 0 ->
                                "${mfaStatus.passkeysCount} saved · tap for server app signing setup"
                            passkeyNeedsServerSetup ->
                                "Server app setup needed · tap for Package ID & SHA-256"
                            mfaStatus.passkeysCount > 0 ->
                                "${mfaStatus.passkeysCount} saved · works for passwordless sign-in & 2FA"
                            else ->
                                "Fingerprint, face, or security key for instant sign-in"
                        },
                        onClick = onOpenPasskeys,
                        trailing = {
                            StatusPill(
                                text = when {
                                    mfaStatus.passkeysCount > 0 -> "${mfaStatus.passkeysCount} saved"
                                    passkeyNeedsServerSetup -> "Setup"
                                    else -> "Set up"
                                },
                                tone = when {
                                    passkeyNeedsServerSetup && mfaStatus.passkeysCount == 0 -> StatusTone.Warning
                                    mfaStatus.passkeysCount > 0 -> StatusTone.Success
                                    else -> StatusTone.Primary
                                },
                            )
                        },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !mfaFeedback.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            mfaFeedback?.let { note ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onDismissMfaFeedback),
                    shape = RoundedCornerShape(16.dp),
                    color = if (mfaFeedbackIsError) colors.errorContainer else colors.tertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (mfaFeedbackIsError) colors.onErrorContainer else colors.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss message",
                            tint = (if (mfaFeedbackIsError) colors.onErrorContainer else colors.onTertiaryContainer).copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }

    // 2. Sessions & Credentials
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Sessions & credentials")
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(0, 2),
                icon = Icons.Outlined.Devices,
                iconContainer = colors.primaryContainer,
                iconTint = colors.onPrimaryContainer,
                title = "Active devices & sessions",
                subtitle = if (activeDeviceCount > 0) {
                    "$activeDeviceCount active session(s) · inspect or revoke tokens"
                } else {
                    "Review mobile & API tokens signed in to your account"
                },
                onClick = onOpenDevices,
                trailing = {
                    Surface(
                        shape = CircleShape,
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Text(
                            text = activeDeviceCount.toString(),
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                },
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(1, 2),
                icon = Icons.Outlined.Lock,
                iconContainer = colors.surfaceContainerHigh,
                iconTint = colors.onSurfaceVariant,
                title = "Change password",
                subtitle = if (isLive) {
                    "Update your ${institution.name} password"
                } else {
                    "Managed by your registrar or IT office"
                },
                onClick = onOpenChangePassword,
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Device protection")
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(0, 2),
                color = colors.surfaceContainerLow,
            ) {
                KoSwitchRow(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Biometric & device lock",
                    subtitle = when (authCap) {
                        DeviceAuthCapability.BiometricAndDeviceLock ->
                            "Fingerprint, face, or device screen lock · hides Recents"
                        DeviceAuthCapability.DeviceLockOnly ->
                            "Built-in device screen lock (PIN/pattern) · hides Recents"
                        DeviceAuthCapability.NotEnrolled ->
                            "No screen lock set on this device yet — set up below"
                    },
                    checked = biometricLockEnabled,
                    onCheckedChange = onBiometricLockChange,
                )
            }
            if (authCap == DeviceAuthCapability.NotEnrolled) {
                ExpressiveActionTile(
                    shape = expressiveSegmentedShape(1, 2),
                    icon = Icons.Outlined.Lock,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    title = "Set up biometrics or screen lock",
                    subtitle = "Open Android security settings to add a PIN or fingerprint",
                    onClick = { platformActions.openDeviceLockSetup() },
                )
            } else {
                ExpressiveActionTile(
                    shape = expressiveSegmentedShape(1, 2),
                    icon = Icons.Outlined.Security,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    title = "Test device unlock",
                    subtitle = lockTestMessage ?: "Verify biometric or device screen lock now",
                    onClick = {
                        platformActions.authenticateWithPasskeyOrDeviceLock(
                            title = "Test KoAkademy unlock",
                            subtitle = "Confirm with biometrics or device screen lock",
                            onSuccess = { lockTestMessage = "Device unlock verified" },
                            onError = { msg -> lockTestMessage = msg },
                        )
                    },
                )
            }
        }
    }
}

// ── Dedicated Settings Hub & Focused Subpages ────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsOverviewContent(
    isFaculty: Boolean,
    institution: InstitutionBrandConfig,
    mfaStatus: KoMfaStatus,
    activeDeviceCount: Int,
    themePreference: ThemePreference,
    appTheme: AppColorTheme,
    notifyClasses: Boolean,
    notifyGrades: Boolean,
    notifyAnnouncements: Boolean,
    notifyDues: Boolean,
    offlineOnlyMode: Boolean,
    appVersionName: String,
    serverVersionName: String?,
    updateRepo: String,
    onCheckForUpdates: (() -> Unit)?,
    recentErrorCount: Int,
    onOpenSubpage: (SettingsSubpage) -> Unit,
    onOpenHelpDesk: () -> Unit,
    onOpenErrorLog: () -> Unit,
    onOpenDialog: (ProfileDialog) -> Unit,
    onSignOutRequest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val paletteName = if (appTheme == AppColorTheme.KoAkademy && !institution.isDemo) {
        institution.name
    } else {
        appTheme.label
    }
    val enabledNotifs = listOfNotNull(
        notifyClasses,
        notifyGrades,
        notifyAnnouncements,
        if (!isFaculty) notifyDues else null,
    )
    val enabledCount = enabledNotifs.count { it }

    // 1. Account & Security
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Account & security")
        ExpressiveActionTile(
            shape = expressiveSegmentedShape(0, 1),
            icon = Icons.Outlined.Shield,
            iconContainer = colors.primaryContainer,
            iconTint = colors.onPrimaryContainer,
            title = "Security & sign-in",
            subtitle = if (mfaStatus.requiresTwoFactorChallenge) {
                "2FA active · $activeDeviceCount active session(s) · Biometric lock"
            } else {
                "Password, 2FA, passkeys & $activeDeviceCount session(s)"
            },
            onClick = { onOpenSubpage(SettingsSubpage.Security) },
        )
    }

    // 2. App Preferences
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "App preferences")
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(0, 3),
                icon = Icons.Outlined.Palette,
                iconContainer = colors.secondaryContainer,
                iconTint = colors.onSecondaryContainer,
                title = "Appearance",
                subtitle = "${themePreference.label} mode · $paletteName",
                onClick = { onOpenSubpage(SettingsSubpage.Appearance) },
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(1, 3),
                icon = Icons.Outlined.Notifications,
                iconContainer = colors.tertiaryContainer,
                iconTint = colors.onTertiaryContainer,
                title = "Notifications",
                subtitle = "$enabledCount of ${enabledNotifs.size} alert categories enabled",
                onClick = { onOpenSubpage(SettingsSubpage.Notifications) },
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(2, 3),
                icon = Icons.Outlined.Dns,
                iconContainer = colors.surfaceContainerHigh,
                iconTint = colors.onSurfaceVariant,
                title = "Campus & offline sync",
                subtitle = when {
                    offlineOnlyMode -> "${institution.name} · Offline-only mode"
                    institution.isDemo -> "${institution.name} · Preview mode"
                    else -> "${institution.name} · Live sync"
                },
                onClick = { onOpenSubpage(SettingsSubpage.Connection) },
            )
        }
    }

    // 3. Support & About
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Support & about")
        val hasUpdates = onCheckForUpdates != null && updateRepo.isNotBlank()
        val supportCount = if (hasUpdates) 6 else 5
        var idx = 0
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(idx++, supportCount),
                icon = Icons.Outlined.SupportAgent,
                iconContainer = colors.primaryContainer,
                iconTint = colors.onPrimaryContainer,
                title = "Help Desk & support tickets",
                subtitle = "Submit tickets & reply to Registrar, Finance, IT, or Academic",
                onClick = onOpenHelpDesk,
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(idx++, supportCount),
                icon = Icons.Outlined.BugReport,
                iconContainer = if (recentErrorCount > 0) colors.errorContainer else colors.surfaceContainerHigh,
                iconTint = if (recentErrorCount > 0) colors.onErrorContainer else colors.onSurfaceVariant,
                title = "Connection & error log",
                subtitle = if (recentErrorCount > 0) {
                    "$recentErrorCount recent ${if (recentErrorCount == 1) "error" else "errors"} · Inspect server details"
                } else {
                    "Inspect recent server responses & diagnostics"
                },
                onClick = onOpenErrorLog,
                trailing = if (recentErrorCount > 0) {
                    {
                        StatusPill(
                            text = recentErrorCount.toString(),
                            tone = StatusTone.Error,
                        )
                    }
                } else {
                    null
                },
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(idx++, supportCount),
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                iconContainer = colors.surfaceContainerHigh,
                iconTint = colors.onSurfaceVariant,
                title = "Campus contacts",
                subtitle = "Registrar & IT helpdesk email and phone",
                onClick = { onOpenDialog(ProfileDialog.Support) },
            )
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(idx++, supportCount),
                icon = Icons.Outlined.PrivacyTip,
                iconContainer = colors.surfaceContainerHigh,
                iconTint = colors.onSurfaceVariant,
                title = "Privacy",
                subtitle = "What stays on this device",
                onClick = { onOpenDialog(ProfileDialog.Privacy) },
            )
            if (hasUpdates) {
                ExpressiveActionTile(
                    shape = expressiveSegmentedShape(idx++, supportCount),
                    icon = Icons.Outlined.SystemUpdate,
                    iconContainer = colors.primaryContainer,
                    iconTint = colors.onPrimaryContainer,
                    title = "App updates",
                    subtitle = "v${appVersionName.ifBlank { "1.0" }} · Check GitHub releases",
                    onClick = onCheckForUpdates,
                )
            }
            val cleanAppVer = appVersionName.trim().trimStart('v', 'V').ifBlank { "1.0" }
            val cleanServerVer = serverVersionName?.trim()?.trimStart('v', 'V')?.takeIf { it.isNotEmpty() }
            val aboutSubtitle = if (!institution.isDemo && cleanServerVer != null) {
                "App v$cleanAppVer · Server v$cleanServerVer · Release notes"
            } else {
                "App v$cleanAppVer · Server info & release notes"
            }
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(idx, supportCount),
                icon = Icons.Outlined.Info,
                iconContainer = colors.surfaceContainerHigh,
                iconTint = colors.onSurfaceVariant,
                title = "About ${institution.name}",
                subtitle = aboutSubtitle,
                onClick = { onOpenDialog(ProfileDialog.About) },
            )
        }
    }

    Button(
        onClick = onSignOutRequest,
        shapes = ButtonDefaults.shapesFor(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        ),
        contentPadding = PaddingValues(vertical = 15.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text("Sign out", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsAppearanceContent(
    institution: InstitutionBrandConfig,
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    appTheme: AppColorTheme,
    onAppThemeChange: (AppColorTheme) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.SettingsBrightness,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Theme mode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                KoSegmentedTrack(
                    items = ThemePreference.entries,
                    selected = themePreference,
                    onSelect = onThemePreferenceChange,
                    label = { it.label },
                    icon = {
                        when (it) {
                            ThemePreference.System -> Icons.Outlined.SettingsBrightness
                            ThemePreference.Light -> Icons.Outlined.LightMode
                            ThemePreference.Dark -> Icons.Outlined.DarkMode
                        }
                    },
                )
                Text(
                    text = when (themePreference) {
                        ThemePreference.System -> "Following your device setting."
                        ThemePreference.Light -> "Always light."
                        ThemePreference.Dark -> "Always dark."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Colour palette",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (appTheme == AppColorTheme.KoAkademy && !institution.isDemo) {
                            institution.name
                        } else {
                            appTheme.label
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                AppColorTheme.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { option ->
                            ThemeSwatchCard(
                                theme = option,
                                selected = appTheme == option,
                                schoolBrandName = if (option == AppColorTheme.KoAkademy && !institution.isDemo) {
                                    institution.name
                                } else {
                                    null
                                },
                                schoolBrandHex = institution.primaryColorHex,
                                onSelect = { onAppThemeChange(option) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsNotificationsContent(
    isFaculty: Boolean,
    notifyClasses: Boolean,
    onNotifyClassesChange: (Boolean) -> Unit,
    notifyGrades: Boolean,
    onNotifyGradesChange: (Boolean) -> Unit,
    notifyAnnouncements: Boolean,
    onNotifyAnnouncementsChange: (Boolean) -> Unit,
    notifyDues: Boolean,
    onNotifyDuesChange: (Boolean) -> Unit,
    notifyLms: Boolean,
    onNotifyLmsChange: (Boolean) -> Unit,
    reminderMinutesBefore: Int,
    onReminderMinutesChange: (Int) -> Unit,
    quietHoursEnabled: Boolean,
    onQuietHoursChange: (Boolean) -> Unit,
    isLive: Boolean,
    calendarFeedUrls: CalendarFeedInfo?,
    calendarFeedBusy: Boolean,
    onFetchCalendarFeed: () -> Unit,
    onRegenerateCalendarFeed: () -> Unit,
    onOpenCalendarFeed: (String) -> Unit,
    onCopyCalendarFeed: (String) -> Unit,
    reminderStatus: String?,
    preferences: AppPreferences,
    onOpenPush: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Alerts & reminders")
        val notifRows = if (isFaculty) 6 else 7
        var rowIdx = 0
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(rowIdx++, notifRows),
                color = colors.surfaceContainerLow,
            ) {
                Column {
                    KoSwitchRow(
                        icon = Icons.Outlined.Notifications,
                        title = if (isFaculty) "Teaching schedule reminders" else "Class reminders",
                        subtitle = "$reminderMinutesBefore minutes before each session",
                        checked = notifyClasses,
                        onCheckedChange = onNotifyClassesChange,
                    )
                    if (notifyClasses) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(5, 10, 15, 30, 60).forEach { mins ->
                                FilterChip(
                                    selected = reminderMinutesBefore == mins,
                                    onClick = { onReminderMinutesChange(mins) },
                                    label = { Text("${mins}m before") },
                                )
                            }
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(rowIdx++, notifRows),
                color = colors.surfaceContainerLow,
            ) {
                KoSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = if (isFaculty) "Grade submission reminders" else "Grade releases",
                    subtitle = if (isFaculty) "Deadlines and pending class rosters" else "Alert as soon as grades are posted",
                    checked = notifyGrades,
                    onCheckedChange = onNotifyGradesChange,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(rowIdx++, notifRows),
                color = colors.surfaceContainerLow,
            ) {
                KoSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Classwork & LMS activity",
                    subtitle = if (isFaculty) "Student submissions & comments" else "New assignments, 24h/2h deadlines & feedback",
                    checked = notifyLms,
                    onCheckedChange = onNotifyLmsChange,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(rowIdx++, notifRows),
                color = colors.surfaceContainerLow,
            ) {
                KoSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Campus announcements",
                    subtitle = "Registrar and department bulletins",
                    checked = notifyAnnouncements,
                    onCheckedChange = onNotifyAnnouncementsChange,
                )
            }
            if (!isFaculty) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveSegmentedShape(rowIdx++, notifRows),
                    color = colors.surfaceContainerLow,
                ) {
                    KoSwitchRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Tuition due alerts",
                        subtitle = "Reminders before payment deadlines (only when balance > 0)",
                        checked = notifyDues,
                        onCheckedChange = onNotifyDuesChange,
                    )
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(rowIdx++, notifRows),
                color = colors.surfaceContainerLow,
            ) {
                KoSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Quiet hours (10:00 PM – 7:00 AM)",
                    subtitle = "Silence non-urgent push alerts overnight; urgent alerts still break through",
                    checked = quietHoursEnabled,
                    onCheckedChange = onQuietHoursChange,
                )
            }
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(rowIdx, notifRows),
                icon = Icons.Outlined.NotificationsActive,
                iconContainer = colors.tertiaryContainer,
                iconTint = colors.onTertiaryContainer,
                title = "Self-hosted push & sync",
                subtitle = when {
                    !preferences.ntfyServerUrl.isNullOrBlank() && !preferences.ntfyTopic.isNullOrBlank() ->
                        "ntfy connected · ${preferences.ntfyTopic}"
                    preferences.backgroundPollingEnabled -> "Background sync active (every 30 min)"
                    else -> "Optional background polling & ntfy / UnifiedPush"
                },
                onClick = onOpenPush,
            )
        }
        if (isLive) {
            Spacer(Modifier.height(6.dp))
            ExpressiveSectionHeader(title = "Live calendar subscription")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Personal webcal:// feed",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Subscribe in Google Calendar, Apple Calendar, or Outlook for live classes, campus events, and LMS deadlines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (calendarFeedUrls == null) {
                        FilledTonalButton(
                            onClick = onFetchCalendarFeed,
                            enabled = !calendarFeedBusy,
                        ) {
                            Text(if (calendarFeedBusy) "Loading link…" else "Get live calendar link")
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val subscribeUrl = calendarFeedUrls.webcalUrl ?: calendarFeedUrls.feedUrl
                            if (!subscribeUrl.isNullOrBlank()) {
                                Button(
                                    onClick = { onOpenCalendarFeed(subscribeUrl) },
                                    enabled = !calendarFeedBusy,
                                ) {
                                    Text("Subscribe (webcal)")
                                }
                            }
                            val copyUrl = calendarFeedUrls.feedUrl ?: calendarFeedUrls.webcalUrl
                            if (!copyUrl.isNullOrBlank()) {
                                FilledTonalButton(
                                    onClick = { onCopyCalendarFeed(copyUrl) },
                                    enabled = !calendarFeedBusy,
                                ) {
                                    Text("Copy HTTPS URL")
                                }
                            }
                            TextButton(
                                onClick = onRegenerateCalendarFeed,
                                enabled = !calendarFeedBusy,
                            ) {
                                Text("Rotate token")
                            }
                        }
                    }
                }
            }
        }
        reminderStatus?.let { status ->
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun SettingsConnectionContent(
    institution: InstitutionBrandConfig,
    canChangeServer: Boolean,
    offlineOnlyMode: Boolean,
    onOfflineModeChange: (Boolean) -> Unit,
    lastSyncedAt: String?,
    onOpenServerConnect: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveSectionHeader(title = "Campus server & offline sync")
        val showSyncRows = !institution.isDemo
        val serverCount = if (showSyncRows) 3 else 1
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ExpressiveActionTile(
                shape = expressiveSegmentedShape(0, serverCount),
                icon = Icons.Outlined.Dns,
                iconContainer = colors.secondaryContainer,
                iconTint = colors.onSecondaryContainer,
                title = institution.name,
                subtitle = if (institution.isDemo) {
                    "Built-in preview campus · ${institution.capabilities.size} capabilities"
                } else {
                    "${institution.subtitle} · ${institution.capabilities.size} capabilities"
                },
                onClick = if (canChangeServer) onOpenServerConnect else null,
                trailing = if (canChangeServer) {
                    {
                        ExpressiveMiniActionPill(
                            text = "Switch",
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                            onClick = onOpenServerConnect,
                        )
                    }
                } else {
                    null
                },
            )
            if (showSyncRows) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveSegmentedShape(1, serverCount),
                    color = colors.surfaceContainerLow,
                ) {
                    KoSwitchRow(
                        icon = Icons.Outlined.CloudOff,
                        title = "Offline-only mode",
                        subtitle = if (offlineOnlyMode) {
                            "Serving cached records only — network calls paused"
                        } else {
                            "Use cached data without contacting ${institution.subtitle}"
                        },
                        checked = offlineOnlyMode,
                        onCheckedChange = onOfflineModeChange,
                    )
                }
                ExpressiveActionTile(
                    shape = expressiveSegmentedShape(2, serverCount),
                    icon = Icons.Outlined.Sync,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    title = "Sync campus data now",
                    subtitle = lastSyncedAt?.let { "Last synced: $it" } ?: "Tap to refresh records for offline use",
                    onClick = if (!offlineOnlyMode) onSyncNow else null,
                )
            }
        }
    }
}

// ── Reusable Material 3 Expressive Profile Building Blocks ───────────────────

@Composable
private fun ExpressiveSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAction),
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveInfoTile(
    shape: Shape,
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    caption: String,
    value: String,
    mutedValue: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = iconContainer,
                contentColor = iconTint,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (mutedValue) FontWeight.Normal else FontWeight.Medium,
                    color = if (mutedValue) colors.onSurfaceVariant.copy(alpha = 0.7f) else colors.onSurface,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(10.dp))
                trailing()
            }
        }
    }
}

@Composable
private fun ExpressiveMetricTile(
    caption: String,
    value: String,
    muted: Boolean,
    shape: Shape,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = if (muted) FontWeight.Normal else FontWeight.SemiBold,
                color = if (muted) colors.onSurfaceVariant.copy(alpha = 0.65f) else colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExpressiveActionTile(
    shape: Shape,
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = iconContainer,
                contentColor = iconTint,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.outline,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveMiniActionPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ThemeSwatchCard(
    theme: AppColorTheme,
    selected: Boolean,
    schoolBrandName: String? = null,
    schoolBrandHex: String? = null,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val palette = themePalette(theme, schoolBrandHex = schoolBrandHex)
    val customBrandActive = theme == AppColorTheme.KoAkademy &&
        !schoolBrandName.isNullOrBlank() &&
        !schoolBrandHex.isNullOrBlank() &&
        !schoolBrandHex.equals("#9C4128", ignoreCase = true) &&
        !schoolBrandHex.equals("#3B5BDB", ignoreCase = true)
    val labelText = if (customBrandActive) schoolBrandName else theme.label
    val descriptionText = if (customBrandActive) "Connected school brand palette" else theme.description
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = modifier.clip(shape).clickable(onClick = onSelect),
        shape = shape,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        border = if (selected) BorderStroke(2.dp, colors.primary) else null,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                palette.take(4).forEach { color ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(color),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = descriptionText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            colors.onPrimaryContainer.copy(alpha = 0.75f)
                        } else {
                            colors.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(
            icon = icon,
            size = 40.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Preview(name = "Student Profile")
@Composable
private fun ProfilePreview() {
    AppTheme {
        ProfileScreen(
            account = PortalDirectory.resolve("2024-00123"),
            preferences = InMemoryAppPreferences(),
            themePreference = ThemePreference.System,
            onThemePreferenceChange = {},
            appTheme = AppColorTheme.KoAkademy,
            onAppThemeChange = {},
            onBack = {},
            onSignOut = {},
        )
    }
}

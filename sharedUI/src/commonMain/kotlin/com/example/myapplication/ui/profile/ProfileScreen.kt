package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContactEmergency
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fingerprint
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
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
import com.example.myapplication.ui.DeviceAuthCapability
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.UserProfileSnapshot
import com.example.myapplication.ui.UserTermPreferences
import com.example.myapplication.ui.auth.ChangePasswordSheet
import com.example.myapplication.ui.auth.PasskeyManagementSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSubScreenHeader
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.fetchActiveDeviceTokens
import com.example.myapplication.ui.fetchUserProfile
import com.example.myapplication.ui.fetchUserTermPreferences
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.DigitalCampusIdSheet
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.SectionTitle
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.TicketHeroCard
import com.example.myapplication.ui.portal.rememberDeviceAuthCapability
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sampleActiveDeviceTokens
import com.example.myapplication.ui.sampleUserProfileFor
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.themePalette
import com.example.myapplication.auth.AppTheme as AppColorTheme

private enum class ProfileTab(val label: String, val icon: ImageVector) {
    Overview("Overview", Icons.Outlined.Person),
    Security("Security", Icons.Outlined.Security),
    Settings("Settings", Icons.Outlined.Settings),
}

/**
 * Pure Material 3 Expressive Universal Profile Page for all KoAkademy users (Students, Faculty,
 * and Administrators):
 * - **Overview**: Live identity & role-specific dossier from `GET /api/v1/profile/me` (Student
 *   academic/personal/emergency contacts/education, Faculty office hours/bio/courses + live edit
 *   via `PUT /api/faculty/profile`, Admin office & governance details) + Academic Term switcher
 *   (`GET`/`PATCH /api/settings/user/preferences`).
 * - **Security**: Active Devices & Sanctum Token manager (`GET /api/v1/auth/tokens`, individual
 *   revoke, `logout-all`), Change Password, Passkeys, Biometric & Device Lock, and Campus Server /
 *   Offline Sync controls.
 * - **Settings**: Appearance (Theme mode & school palette), Notifications & Self-hosted Push,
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
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val liveToken = preferences.authToken?.takeIf {
        !institution.isDemo && institution.serverUrl.isNotBlank() && it.isNotBlank()
    }
    val isLive = liveToken != null
    val isFaculty = account.role == PortalRole.Faculty

    var selectedTab by rememberSaveable { mutableStateOf(ProfileTab.Overview) }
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
    var profileLoading by remember { mutableStateOf(isLive) }
    var profileError by remember { mutableStateOf<String?>(null) }

    var termPrefs by remember { mutableStateOf(UserTermPreferences()) }
    var deviceTokens by remember(isLive) {
        mutableStateOf(if (isLive) emptyList() else sampleActiveDeviceTokens())
    }
    var tokensLoading by remember { mutableStateOf(false) }

    var notifyClasses by rememberSaveable { mutableStateOf(preferences.notifyClasses) }
    var notifyGrades by rememberSaveable { mutableStateOf(preferences.notifyGrades) }
    var notifyAnnouncements by rememberSaveable { mutableStateOf(preferences.notifyAnnouncements) }
    var notifyDues by rememberSaveable { mutableStateOf(preferences.notifyDues) }
    var reminderStatus by remember { mutableStateOf<String?>(null) }

    var showCampusId by rememberSaveable { mutableStateOf(false) }
    var showEditFacultySheet by rememberSaveable { mutableStateOf(false) }
    var showActiveDevicesSheet by rememberSaveable { mutableStateOf(false) }
    var showPushSheet by rememberSaveable { mutableStateOf(false) }
    var showPasskeySheet by rememberSaveable { mutableStateOf(false) }
    var showChangePasswordSheet by rememberSaveable { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf<ProfileDialog?>(null) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(liveToken, institution.serverUrl, refreshNonce) {
        if (liveToken == null) {
            profileLoading = false
            return@LaunchedEffect
        }
        profileLoading = true
        profileError = null
        when (val res = fetchUserProfile(institution.serverUrl, liveToken)) {
            is KoApiResult.Success -> profile = res.value
            is KoApiResult.Failure -> if (!res.unsupported) profileError = res.message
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
        profileLoading = false
    }

    fun syncAllNotifications(requestPermission: Boolean = true) {
        val activeStudent = studentData ?: SampleStudentPortal
        val activeFaculty = facultyData ?: SampleFacultyPortal
        val nextStudent = activeStudent.sessionsFor(activeStudent.today).firstOrNull()
        val nextFaculty = activeFaculty.sessionsFor(activeFaculty.today).firstOrNull()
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
                tuitionDue = activeStudent.tuitionDue,
            ),
            requestPermissionIfNeeded = requestPermission,
            onStatus = { status -> reminderStatus = status },
        )
    }

    PlatformBackHandler(onBack = onBack)

    Scaffold(
        containerColor = colors.surface,
        topBar = {
            KoSubScreenHeader(
                title = "Profile",
                subtitle = "${account.role.portalName} · ${institution.name}",
                onBack = onBack,
                trailing = if (isLive) {
                    {
                        IconButton(
                            onClick = { refreshNonce++ },
                            enabled = !profileLoading,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh profile",
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    null
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (profileLoading) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }

            ProfileIdentityHero(
                account = account,
                profile = profile,
                canEditFaculty = profile.faculty != null || account.role == PortalRole.Faculty,
                onOpenDigitalId = { showCampusId = true },
                onEditProfile = { showEditFacultySheet = true },
            )

            KoSegmentedTrack(
                items = ProfileTab.entries,
                selected = selectedTab,
                onSelect = { selectedTab = it },
                label = { it.label },
                icon = { it.icon },
            )

            AnimatedContent(
                targetState = selectedTab,
                label = "profileTabSwitch",
            ) { tab ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    when (tab) {
                        ProfileTab.Overview -> ProfileOverviewSection(
                            account = account,
                            profile = profile,
                            profileError = profileError,
                            institution = institution,
                            termPrefs = termPrefs,
                            liveToken = liveToken,
                            platformActions = platformActions,
                            onEditFaculty = { showEditFacultySheet = true },
                            onTermPrefsUpdated = { termPrefs = it },
                            onSyncPortal = onSyncNow,
                        )

                        ProfileTab.Security -> ProfileSecuritySection(
                            account = account,
                            institution = institution,
                            canChangeServer = canChangeServer,
                            liveToken = liveToken,
                            deviceTokenCount = deviceTokens.size,
                            biometricLockEnabled = biometricLockEnabled,
                            onBiometricLockChange = onBiometricLockChange,
                            offlineOnlyMode = offlineOnlyMode,
                            onOfflineModeChange = onOfflineModeChange,
                            lastSyncedAt = lastSyncedAt,
                            platformActions = platformActions,
                            onOpenActiveDevices = { showActiveDevicesSheet = true },
                            onOpenChangePassword = {
                                if (liveToken != null) showChangePasswordSheet = true else dialog = ProfileDialog.Password
                            },
                            onOpenPasskeys = { showPasskeySheet = true },
                            onOpenServerConnect = onOpenServerConnect,
                            onSyncNow = onSyncNow,
                        )

                        ProfileTab.Settings -> ProfileSettingsSection(
                            account = account,
                            preferences = preferences,
                            themePreference = themePreference,
                            onThemePreferenceChange = onThemePreferenceChange,
                            appTheme = appTheme,
                            onAppThemeChange = onAppThemeChange,
                            institution = institution,
                            isFaculty = isFaculty,
                            notifyClasses = notifyClasses,
                            onNotifyClassesChange = {
                                notifyClasses = it
                                preferences.notifyClasses = it
                                syncAllNotifications(requestPermission = it)
                            },
                            notifyGrades = notifyGrades,
                            onNotifyGradesChange = {
                                notifyGrades = it
                                preferences.notifyGrades = it
                                syncAllNotifications(requestPermission = it)
                            },
                            notifyAnnouncements = notifyAnnouncements,
                            onNotifyAnnouncementsChange = {
                                notifyAnnouncements = it
                                preferences.notifyAnnouncements = it
                                syncAllNotifications(requestPermission = it)
                            },
                            notifyDues = notifyDues,
                            onNotifyDuesChange = {
                                notifyDues = it
                                preferences.notifyDues = it
                                syncAllNotifications(requestPermission = it)
                            },
                            reminderStatus = reminderStatus,
                            onSendTestReminder = {
                                val title = if (isFaculty) {
                                    "Next class in 15 min · CS 201"
                                } else {
                                    "Next class in 15 min · MATH 102"
                                }
                                val body = if (isFaculty) {
                                    "Data Structures starts at 10:00 AM in Room 304."
                                } else {
                                    "Discrete Mathematics starts at 8:00 AM in Room 201."
                                }
                                platformActions.sendSampleReminder(
                                    title = title,
                                    body = body,
                                    onStatus = { status -> reminderStatus = status },
                                )
                            },
                            onOpenPushSheet = { showPushSheet = true },
                            onOpenDialog = { dialog = it },
                            appVersionName = appVersionName,
                            onCheckForUpdates = onCheckForUpdates,
                            onRequestSignOut = { confirmSignOut = true },
                        )
                    }
                }
            }
        }
    }

    ProfileInfoSheet(
        dialog = dialog,
        account = account,
        institution = institution,
        platformActions = platformActions,
        appVersionName = appVersionName,
        onClose = { dialog = null },
    )

    if (showCampusId) {
        DigitalCampusIdSheet(
            account = account,
            institutionName = institution.name,
            institution = institution,
            onDismiss = { showCampusId = false },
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

    if (showEditFacultySheet) {
        val currentFaculty = profile.faculty ?: sampleUserProfileFor(account.copy(role = PortalRole.Faculty)).faculty!!
        EditFacultyProfileSheet(
            faculty = currentFaculty,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onSaved = { phone, hours, bio ->
                profile = profile.copy(
                    phone = phone ?: profile.phone,
                    bio = bio ?: profile.bio,
                    faculty = currentFaculty.copy(
                        phoneNumber = phone,
                        officeHours = hours,
                        biography = bio,
                    ),
                )
            },
            onDismiss = { showEditFacultySheet = false },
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
            onDismiss = { showPasskeySheet = false },
        )
    }

    if (showChangePasswordSheet && liveToken != null) {
        ChangePasswordSheet(
            serverUrl = institution.serverUrl,
            bearerToken = liveToken,
            onDismiss = { showChangePasswordSheet = false },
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProfileIdentityHero(
    account: PortalAccount,
    profile: UserProfileSnapshot,
    canEditFaculty: Boolean,
    onOpenDigitalId: () -> Unit,
    onEditProfile: () -> Unit,
) {
    val onHero = MaterialTheme.colorScheme.onHero()
    val avatarShape = when (account.role) {
        PortalRole.Student -> MaterialShapes.Cookie9Sided.toShape()
        PortalRole.Faculty -> MaterialShapes.Clover4Leaf.toShape()
        PortalRole.Admin -> MaterialShapes.SoftBurst.toShape()
    }
    val displayName = profile.name.ifBlank { account.name ?: "Institutional account" }
    val subtitleLine = listOfNotNull(
        profile.position?.takeIf { it.isNotBlank() } ?: profile.student?.courseTitle,
        profile.department?.takeIf { it.isNotBlank() } ?: profile.student?.academicYear,
    ).joinToString(" · ").ifEmpty { account.affiliation }

    TicketHeroCard(
        onClick = onOpenDigitalId,
        topContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = avatarShape,
                    color = onHero.copy(alpha = 0.16f),
                    contentColor = onHero,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = account.avatarLabel(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = onHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitleLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = onHero.copy(alpha = 0.84f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (profile.email.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = onHero.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        bottomContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(text = account.role.portalName, tone = StatusTone.OnHero)
                Text(
                    text = profile.student?.studentId?.ifBlank { null }
                        ?: profile.faculty?.facultyIdNumber?.ifBlank { null }
                        ?: account.id,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = onHero.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (canEditFaculty) {
                    Surface(
                        onClick = onEditProfile,
                        shape = CircleShape,
                        color = onHero.copy(alpha = 0.18f),
                        contentColor = onHero,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Surface(
                    onClick = onOpenDigitalId,
                    shape = CircleShape,
                    color = onHero.copy(alpha = 0.18f),
                    contentColor = onHero,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Badge, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Campus ID", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileOverviewSection(
    account: PortalAccount,
    profile: UserProfileSnapshot,
    profileError: String?,
    institution: InstitutionBrandConfig,
    termPrefs: UserTermPreferences,
    liveToken: String?,
    platformActions: PlatformActions,
    onEditFaculty: () -> Unit,
    onTermPrefsUpdated: (UserTermPreferences) -> Unit,
    onSyncPortal: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    if (!profileError.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Showing saved account summary ($profileError)",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }

    // 1. Contact & Personal Summary (All Roles)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Contact & identity")
        GroupedCard {
            val email = profile.email.ifBlank { "${account.id}@${institution.subtitle}" }
            ProfileActionRow(
                icon = Icons.Outlined.MailOutline,
                title = "Institutional email",
                subtitle = email,
                onClick = {
                    platformActions.openEmail(email = email, subject = "")
                },
            )
            profile.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ProfileActionRow(
                    icon = Icons.Outlined.Phone,
                    title = "Phone",
                    subtitle = phone,
                    onClick = { platformActions.openDialer(phone) },
                )
            }
            profile.fullLocation?.let { loc ->
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ProfileActionRow(
                    icon = Icons.Outlined.LocationOn,
                    title = "Address",
                    subtitle = loc,
                )
            }
            profile.website?.takeIf { it.isNotBlank() }?.let { site ->
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ProfileActionRow(
                    icon = Icons.Outlined.Language,
                    title = "Portal / website",
                    subtitle = site,
                )
            }
            profile.bio?.takeIf { it.isNotBlank() }?.let { bio ->
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = "Bio",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }
        }
    }

    // 2. Role-Specific KoAkademy Dossier
    profile.student?.let { student ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(text = "Student record")
            GroupedCard {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    DetailRow("Student ID", student.studentId.ifBlank { account.id }, emphasize = true)
                    student.courseTitle?.let { DetailRow("Program", it) }
                    student.academicYear?.let { DetailRow("Year level", it) }
                    student.birthDate?.let { DetailRow("Birth date", it) }
                    student.gender?.let { DetailRow("Gender", it) }
                    student.civilStatus?.let { DetailRow("Civil status", it) }
                    student.nationality?.let { DetailRow("Nationality", it) }
                    student.religion?.let { DetailRow("Religion", it) }
                }
            }
        }

        val hasEmergency = !student.emergencyContactName.isNullOrBlank() ||
            !student.emergencyContactPhone.isNullOrBlank() ||
            !student.fatherName.isNullOrBlank() ||
            !student.motherName.isNullOrBlank()
        if (hasEmergency) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(text = "Emergency & family")
                GroupedCard {
                    if (!student.emergencyContactName.isNullOrBlank() || !student.emergencyContactPhone.isNullOrBlank()) {
                        val rel = student.emergencyContactRelationship?.let { " ($it)" }.orEmpty()
                        ProfileActionRow(
                            icon = Icons.Outlined.ContactEmergency,
                            title = "${student.emergencyContactName ?: "Emergency contact"}$rel",
                            subtitle = student.emergencyContactPhone ?: "No phone recorded",
                            onClick = student.emergencyContactPhone?.let { phone ->
                                { platformActions.openDialer(phone) }
                            },
                            trailing = if (!student.emergencyContactPhone.isNullOrBlank()) {
                                { StatusPill(text = "Call", tone = StatusTone.Success) }
                            } else {
                                null
                            },
                        )
                    }
                    if (!student.fatherName.isNullOrBlank() || !student.motherName.isNullOrBlank()) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                            student.fatherName?.let { DetailRow("Father", it) }
                            student.motherName?.let { DetailRow("Mother", it) }
                        }
                    }
                }
            }
        }

        val hasEdu = !student.seniorHighSchool.isNullOrBlank() ||
            !student.highSchool.isNullOrBlank() ||
            !student.elementarySchool.isNullOrBlank()
        if (hasEdu) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(text = "Educational background")
                GroupedCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        student.seniorHighSchool?.let {
                            DetailRow("Senior High", listOfNotNull(it, student.seniorHighYear).joinToString(" · "))
                        }
                        student.highSchool?.let {
                            DetailRow("High School", listOfNotNull(it, student.highSchoolYear).joinToString(" · "))
                        }
                        student.elementarySchool?.let {
                            DetailRow("Elementary", listOfNotNull(it, student.elementaryYear).joinToString(" · "))
                        }
                    }
                }
            }
        }
    }

    profile.faculty?.let { faculty ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(text = "Faculty dossier")
            GroupedCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DetailRow("Faculty ID", faculty.facultyIdNumber.ifBlank { account.id }, emphasize = true)
                    faculty.department?.let { DetailRow("Department", it) }
                    faculty.education?.let { DetailRow("Education", it) }
                    faculty.officeHours?.let { hours ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.tertiaryContainer,
                            contentColor = colors.onTertiaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Consultation & office hours", style = MaterialTheme.typography.labelSmall)
                                    Text(hours, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                    if (faculty.coursesTaught.isNotEmpty()) {
                        Text(
                            text = "Courses taught",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            faculty.coursesTaught.forEach { courseCode ->
                                StatusPill(text = courseCode, tone = StatusTone.Primary)
                            }
                        }
                    }
                    KoButton(
                        text = "Edit phone, hours & bio",
                        onClick = onEditFaculty,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.Edit,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (account.role == PortalRole.Admin && profile.student == null && profile.faculty == null) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(text = "Administration profile")
            GroupedCard {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    DetailRow("Account ID", account.id, emphasize = true)
                    profile.position?.let { DetailRow("Position", it) }
                    profile.department?.let { DetailRow("Office", it) }
                    DetailRow("Role scope", profile.role.ifBlank { "Administrator" }.replace('_', ' ').replaceFirstChar { it.uppercase() })
                    DetailRow("Campus server", institution.subtitle)
                    DetailRow("Enabled modules", "${institution.capabilities.size} capabilities")
                }
            }
        }
    }

    // 3. Academic Term & School Year Switcher (All Roles)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Academic period")
        AcademicTermPreferencesCard(
            termPrefs = termPrefs,
            serverUrl = institution.serverUrl.takeIf { !institution.isDemo },
            bearerToken = liveToken,
            onUpdated = onTermPrefsUpdated,
            onSyncPortal = onSyncPortal,
        )
    }
}

@Composable
private fun ProfileSecuritySection(
    account: PortalAccount,
    institution: InstitutionBrandConfig,
    canChangeServer: Boolean,
    liveToken: String?,
    deviceTokenCount: Int,
    biometricLockEnabled: Boolean,
    onBiometricLockChange: (Boolean) -> Unit,
    offlineOnlyMode: Boolean,
    onOfflineModeChange: (Boolean) -> Unit,
    lastSyncedAt: String?,
    platformActions: PlatformActions,
    onOpenActiveDevices: () -> Unit,
    onOpenChangePassword: () -> Unit,
    onOpenPasskeys: () -> Unit,
    onOpenServerConnect: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val authCapability = rememberDeviceAuthCapability(platformActions)
    var lockTestMessage by remember { mutableStateOf<String?>(null) }

    val lockSubtitle = when (authCapability) {
        DeviceAuthCapability.BiometricAndDeviceLock ->
            "Fingerprint, face, or device screen lock · hides Recents"
        DeviceAuthCapability.DeviceLockOnly ->
            "Built-in device screen lock (PIN/pattern) · hides Recents"
        DeviceAuthCapability.NotEnrolled ->
            "No screen lock set on this device yet — set up below"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Sessions & credentials")
        GroupedCard {
            ProfileActionRow(
                icon = Icons.Outlined.Devices,
                title = "Active devices & sessions",
                subtitle = if (deviceTokenCount > 0) {
                    "$deviceTokenCount active session(s) · inspect or revoke tokens"
                } else {
                    "Manage signed-in mobile devices for ${account.id}"
                },
                onClick = onOpenActiveDevices,
                trailing = {
                    StatusPill(
                        text = if (deviceTokenCount > 0) "$deviceTokenCount" else "Manage",
                        tone = StatusTone.Primary,
                    )
                },
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            ProfileActionRow(
                icon = Icons.Outlined.Lock,
                title = "Change password",
                subtitle = if (liveToken != null) {
                    "Update your password and revoke other sessions"
                } else {
                    "Managed by your registrar or IT office"
                },
                onClick = onOpenChangePassword,
            )
            if (liveToken != null && institution.supports(KoCapabilities.AUTH_PASSKEYS)) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ProfileActionRow(
                    icon = Icons.Outlined.Key,
                    title = "Passkeys",
                    subtitle = "Add or remove passkeys for passwordless sign-in",
                    onClick = onOpenPasskeys,
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Device protection")
        GroupedCard {
            KoSwitchRow(
                icon = Icons.Outlined.Fingerprint,
                title = "Biometric & device lock",
                subtitle = lockSubtitle,
                checked = biometricLockEnabled,
                onCheckedChange = onBiometricLockChange,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            if (authCapability == DeviceAuthCapability.NotEnrolled) {
                ProfileActionRow(
                    icon = Icons.Outlined.Lock,
                    title = "Set up biometrics or screen lock",
                    subtitle = "Open Android security settings to add a PIN or fingerprint",
                    onClick = { platformActions.openDeviceLockSetup() },
                )
            } else {
                ProfileActionRow(
                    icon = Icons.Outlined.Fingerprint,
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Campus server & offline sync")
        GroupedCard {
            ProfileActionRow(
                icon = Icons.Outlined.Dns,
                title = institution.name,
                subtitle = if (canChangeServer) {
                    "${institution.subtitle} · ${institution.capabilities.size} capabilities"
                } else {
                    "${institution.subtitle} · White-label build"
                },
                onClick = if (canChangeServer) onOpenServerConnect else null,
                trailing = {
                    StatusPill(
                        text = if (canChangeServer) "Switch" else "Locked",
                        tone = if (canChangeServer) StatusTone.Primary else StatusTone.Neutral,
                    )
                },
            )
            if (!institution.isDemo && institution.serverUrl.isNotBlank()) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                KoSwitchRow(
                    icon = Icons.Outlined.CloudOff,
                    title = "Work offline (manual sync only)",
                    subtitle = "Use saved schedule, grades & tuition offline until you tap Sync",
                    checked = offlineOnlyMode,
                    onCheckedChange = onOfflineModeChange,
                )
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ProfileActionRow(
                    icon = Icons.Outlined.Sync,
                    title = "Fetch latest changes",
                    subtitle = if (!lastSyncedAt.isNullOrBlank()) {
                        "Last synced: $lastSyncedAt"
                    } else {
                        "Tap while online to refresh your campus records"
                    },
                    onClick = onSyncNow,
                    trailing = { StatusPill(text = "Sync", tone = StatusTone.Primary) },
                )
            }
        }
    }
}

@Composable
private fun ProfileSettingsSection(
    account: PortalAccount,
    preferences: AppPreferences,
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    appTheme: AppColorTheme,
    onAppThemeChange: (AppColorTheme) -> Unit,
    institution: InstitutionBrandConfig,
    isFaculty: Boolean,
    notifyClasses: Boolean,
    onNotifyClassesChange: (Boolean) -> Unit,
    notifyGrades: Boolean,
    onNotifyGradesChange: (Boolean) -> Unit,
    notifyAnnouncements: Boolean,
    onNotifyAnnouncementsChange: (Boolean) -> Unit,
    notifyDues: Boolean,
    onNotifyDuesChange: (Boolean) -> Unit,
    reminderStatus: String?,
    onSendTestReminder: () -> Unit,
    onOpenPushSheet: () -> Unit,
    onOpenDialog: (ProfileDialog) -> Unit,
    appVersionName: String,
    onCheckForUpdates: (() -> Unit)?,
    onRequestSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Appearance")
        AppearanceCard(
            themePreference = themePreference,
            onThemePreferenceChange = onThemePreferenceChange,
            appTheme = appTheme,
            onAppThemeChange = onAppThemeChange,
            schoolBrandName = institution.name,
            schoolBrandHex = institution.primaryColorHex,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Notifications")
        GroupedCard {
            KoSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = "Class reminders (15 min)",
                subtitle = "Alert before scheduled sessions start",
                checked = notifyClasses,
                onCheckedChange = onNotifyClassesChange,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            KoSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = if (isFaculty) "Submissions & grading" else "Grades posted",
                subtitle = if (isFaculty) {
                    "New student work and encoding deadlines"
                } else {
                    "When an instructor releases a rating"
                },
                checked = notifyGrades,
                onCheckedChange = onNotifyGradesChange,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            KoSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = if (isFaculty) "Dean & registrar memos" else "Announcements",
                subtitle = if (isFaculty) {
                    "Department meetings and calendar updates"
                } else {
                    "Registrar and college notices"
                },
                checked = notifyAnnouncements,
                onCheckedChange = onNotifyAnnouncementsChange,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            KoSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = if (isFaculty) "Inbox messages" else "Payment reminders",
                subtitle = if (isFaculty) {
                    "Student requests and office correspondence"
                } else {
                    "Tuition due dates and balances"
                },
                checked = notifyDues,
                onCheckedChange = onNotifyDuesChange,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            ProfileActionRow(
                icon = Icons.Outlined.NotificationsActive,
                title = "Send test reminder",
                subtitle = reminderStatus ?: "Preview a live Android notification now",
                onClick = onSendTestReminder,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            ProfileActionRow(
                icon = Icons.Outlined.Sync,
                title = "Self-hosted push & sync",
                subtitle = if (preferences.backgroundPollingEnabled) {
                    if (!preferences.ntfyServerUrl.isNullOrBlank()) "Stage 1 polling + Stage 2 ntfy active"
                    else "Stage 1 periodic background sync active"
                } else {
                    "Stage 1 polling · Stage 2 ntfy · zero Google dependency"
                },
                onClick = onOpenPushSheet,
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = "Support & app")
        GroupedCard {
            ProfileActionRow(
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                title = "Help and support",
                subtitle = "Registrar, IT helpdesk and enrollment",
                onClick = { onOpenDialog(ProfileDialog.Support) },
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            ProfileActionRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "Privacy",
                subtitle = "What this build stores on your device",
                onClick = { onOpenDialog(ProfileDialog.Privacy) },
            )
            if (onCheckForUpdates != null) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                val versionLabel = appVersionName.takeIf { it.isNotBlank() }?.let { "v$it" } ?: "Installed"
                ProfileActionRow(
                    icon = Icons.Outlined.SystemUpdate,
                    title = "App updates",
                    subtitle = "$versionLabel · Check GitHub Releases",
                    onClick = onCheckForUpdates,
                )
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            ProfileActionRow(
                icon = Icons.Outlined.Info,
                title = "About ${institution.name}",
                subtitle = "Version ${appVersionName.ifBlank { "1.0" }} · self-hosted by your institution",
                onClick = { onOpenDialog(ProfileDialog.About) },
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KoButton(
            text = "Sign out",
            onClick = onRequestSignOut,
            variant = KoButtonVariant.Danger,
            size = KoButtonSize.Large,
            leadingIcon = Icons.AutoMirrored.Outlined.Logout,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Signed in as ${account.id} · ${account.role.portalName}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppearanceCard(
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    appTheme: AppColorTheme,
    onAppThemeChange: (AppColorTheme) -> Unit,
    schoolBrandName: String?,
    schoolBrandHex: String?,
) {
    val colors = MaterialTheme.colorScheme
    GroupedCard {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.SettingsBrightness,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = "Theme mode", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(10.dp))
            KoSegmentedTrack(
                items = ThemePreference.entries,
                selected = themePreference,
                onSelect = onThemePreferenceChange,
                label = { it.label },
                icon = { option ->
                    when (option) {
                        ThemePreference.System -> Icons.Outlined.SettingsBrightness
                        ThemePreference.Light -> Icons.Outlined.LightMode
                        ThemePreference.Dark -> Icons.Outlined.DarkMode
                    }
                },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (themePreference) {
                    ThemePreference.System -> "Following your device setting."
                    ThemePreference.Light -> "Always light, regardless of your device setting."
                    ThemePreference.Dark -> "Always dark, regardless of your device setting."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = null,
                    tint = colors.tertiary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Colour theme",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = appTheme.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            val themes = AppColorTheme.entries
            themes.chunked(2).forEachIndexed { rowIndex, row ->
                if (rowIndex > 0) Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { option ->
                        ThemeCard(
                            theme = option,
                            selected = option == appTheme,
                            schoolBrandName = schoolBrandName,
                            schoolBrandHex = schoolBrandHex,
                            onSelect = { onAppThemeChange(option) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: AppColorTheme,
    selected: Boolean,
    schoolBrandName: String?,
    schoolBrandHex: String?,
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
    val shape = MaterialTheme.shapes.large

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

package com.example.myapplication.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.server.PushDeliveryStage
import kotlinx.coroutines.launch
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
import com.example.myapplication.ui.auth.ChangePasswordSheet
import com.example.myapplication.ui.auth.PasskeyManagementSheet
import com.example.myapplication.ui.DeviceAuthCapability
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.portal.AppAvatar
import com.example.myapplication.ui.portal.DigitalCampusIdSheet
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.SUPPORT_HELPDESK_EMAIL
import com.example.myapplication.ui.portal.SectionTitle
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.TicketHeroCard
import com.example.myapplication.ui.portal.rememberDeviceAuthCapability
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.themePalette
import com.example.myapplication.auth.AppTheme as AppColorTheme

private enum class ProfileDialog { Password, Sessions, Support, Privacy, About }

/**
 * Settings: an account hero, the theme switcher (mode and palette), notification switches,
 * security, support and sign out.
 */
@OptIn(ExperimentalMaterial3Api::class)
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
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    var notifyClasses by rememberSaveable { mutableStateOf(preferences.notifyClasses) }
    var notifyGrades by rememberSaveable { mutableStateOf(preferences.notifyGrades) }
    var notifyAnnouncements by rememberSaveable { mutableStateOf(preferences.notifyAnnouncements) }
    var notifyDues by rememberSaveable { mutableStateOf(preferences.notifyDues) }
    var reminderStatus by remember { mutableStateOf<String?>(null) }
    var showCampusId by rememberSaveable { mutableStateOf(false) }
    var showPushSheet by rememberSaveable { mutableStateOf(false) }
    var showPasskeySheet by rememberSaveable { mutableStateOf(false) }
    var showChangePasswordSheet by rememberSaveable { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf<ProfileDialog?>(null) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    val liveToken = preferences.authToken?.takeIf {
        !institution.isDemo && institution.serverUrl.isNotBlank() && it.isNotBlank()
    }

    val isFaculty = account.role == PortalRole.Faculty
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
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Appearance, alerts and account",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 28.dp),
        ) {
            AccountHero(
                account = account,
                onOpenDigitalId = { showCampusId = true },
            )

            Spacer(Modifier.height(24.dp))
            SectionTitle(text = "Institution server")
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                SettingsRow(
                    icon = Icons.Outlined.Dns,
                    title = institution.name,
                    subtitle = if (canChangeServer) {
                        "${institution.subtitle} · ${institution.capabilities.size} capabilities"
                    } else {
                        "${institution.subtitle} · White-label build"
                    },
                    onClick = if (canChangeServer) onOpenServerConnect else null,
                    trailing = if (canChangeServer) {
                        {
                            StatusPill(text = "Switch", tone = StatusTone.Primary)
                        }
                    } else {
                        {
                            StatusPill(text = "Locked", tone = StatusTone.Neutral)
                        }
                    },
                )
                if (!institution.isDemo && institution.serverUrl.isNotBlank()) {
                    HorizontalDivider(color = colors.outlineVariant)
                    SettingsRow(
                        icon = Icons.Outlined.CloudOff,
                        title = "Work offline (manual sync only)",
                        subtitle = "Keep using saved schedule, grades and tuition offline; only connect when you tap Fetch latest",
                    ) {
                        Switch(
                            checked = offlineOnlyMode,
                            onCheckedChange = onOfflineModeChange,
                        )
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                    SettingsRow(
                        icon = Icons.Outlined.Sync,
                        title = "Fetch latest changes",
                        subtitle = if (!lastSyncedAt.isNullOrBlank()) {
                            "Last synced: $lastSyncedAt"
                        } else {
                            "Tap while online to save your campus records for offline use"
                        },
                        onClick = onSyncNow,
                        trailing = {
                            StatusPill(text = "Sync", tone = StatusTone.Primary)
                        },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(text = "Appearance")
            Spacer(Modifier.height(10.dp))
            AppearanceCard(
                themePreference = themePreference,
                onThemePreferenceChange = onThemePreferenceChange,
                appTheme = appTheme,
                onAppThemeChange = onAppThemeChange,
                schoolBrandName = institution.name,
                schoolBrandHex = institution.primaryColorHex,
            )

            Spacer(Modifier.height(24.dp))
            SectionTitle(text = "Notifications")
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Class reminders (15 min)",
                    subtitle = "Alert before scheduled sessions start",
                ) {
                    Switch(
                        checked = notifyClasses,
                        onCheckedChange = {
                            notifyClasses = it
                            preferences.notifyClasses = it
                            syncAllNotifications(requestPermission = it)
                        },
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = if (isFaculty) "Submissions & grading" else "Grades posted",
                    subtitle = if (isFaculty) {
                        "New student work and encoding deadlines"
                    } else {
                        "When an instructor releases a rating"
                    },
                ) {
                    Switch(
                        checked = notifyGrades,
                        onCheckedChange = {
                            notifyGrades = it
                            preferences.notifyGrades = it
                            syncAllNotifications(requestPermission = it)
                        },
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = if (isFaculty) "Dean & registrar memos" else "Announcements",
                    subtitle = if (isFaculty) {
                        "Department meetings and calendar updates"
                    } else {
                        "Registrar and college notices"
                    },
                ) {
                    Switch(
                        checked = notifyAnnouncements,
                        onCheckedChange = {
                            notifyAnnouncements = it
                            preferences.notifyAnnouncements = it
                            syncAllNotifications(requestPermission = it)
                        },
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = if (isFaculty) "Inbox messages" else "Payment reminders",
                    subtitle = if (isFaculty) {
                        "Student requests and office correspondence"
                    } else {
                        "Tuition due dates and balances"
                    },
                ) {
                    Switch(
                        checked = notifyDues,
                        onCheckedChange = {
                            notifyDues = it
                            preferences.notifyDues = it
                            syncAllNotifications(requestPermission = it)
                        },
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Send test reminder",
                    subtitle = reminderStatus ?: "Preview a live Android notification now",
                    onClick = {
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
                )
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Sync,
                    title = "Self-hosted push & sync",
                    subtitle = if (preferences.backgroundPollingEnabled) {
                        if (!preferences.ntfyServerUrl.isNullOrBlank()) "Stage 1 polling + Stage 2 ntfy active"
                        else "Stage 1 periodic background sync active"
                    } else {
                        "Stage 1 polling · Stage 2 ntfy · zero Google dependency"
                    },
                    onClick = { showPushSheet = true },
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(text = "Security")
            Spacer(Modifier.height(10.dp))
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
            SettingsGroup {
                SettingsRow(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Biometric & device lock",
                    subtitle = lockSubtitle,
                ) {
                    Switch(
                        checked = biometricLockEnabled,
                        onCheckedChange = onBiometricLockChange,
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                if (authCapability == DeviceAuthCapability.NotEnrolled) {
                    SettingsRow(
                        icon = Icons.Outlined.Lock,
                        title = "Set up biometrics or screen lock",
                        subtitle = "Open Android security settings to add a PIN or fingerprint",
                        onClick = { platformActions.openDeviceLockSetup() },
                    )
                } else {
                    SettingsRow(
                        icon = Icons.Outlined.Fingerprint,
                        title = "Test device unlock",
                        subtitle = lockTestMessage ?: "Verify biometric or Google/device screen lock now",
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
                if (liveToken != null && institution.supports(KoCapabilities.AUTH_PASSKEYS)) {
                    HorizontalDivider(color = colors.outlineVariant)
                    SettingsRow(
                        icon = Icons.Outlined.Key,
                        title = "Passkeys",
                        subtitle = "Add or manage passkeys for passwordless sign-in",
                        onClick = { showPasskeySheet = true },
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Lock,
                    title = "Password",
                    subtitle = if (liveToken != null) {
                        "Update your account password"
                    } else {
                        "Resets come from your registrar or IT office"
                    },
                    onClick = {
                        if (liveToken != null) {
                            showChangePasswordSheet = true
                        } else {
                            dialog = ProfileDialog.Password
                        }
                    },
                )
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Devices,
                    title = "Active sessions",
                    subtitle = "Signed in on this device",
                    onClick = { dialog = ProfileDialog.Sessions },
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(text = "Support")
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                SettingsRow(
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    title = "Help and support",
                    subtitle = "Registrar, IT helpdesk and enrollment",
                    onClick = { dialog = ProfileDialog.Support },
                )
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy",
                    subtitle = "What this build stores on your device",
                    onClick = { dialog = ProfileDialog.Privacy },
                )
                HorizontalDivider(color = colors.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Info,
                    title = "About KoAkademy",
                    subtitle = "Version 1.0 · self-hosted by your institution",
                    onClick = { dialog = ProfileDialog.About },
                )
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = { confirmSignOut = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Sign out", style = MaterialTheme.typography.titleSmall)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "You'll need your institutional account to sign back in.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "KoAkademy Mobile · 1.0 · self-hosted by your institution",
                style = MaterialTheme.typography.labelSmall,
                color = colors.outline,
            )
        }
    }

    ProfileInfoSheet(
        dialog = dialog,
        account = account,
        institution = institution,
        platformActions = platformActions,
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

@Composable
private fun AccountHero(
    account: PortalAccount,
    onOpenDigitalId: () -> Unit,
) {
    val onHero = MaterialTheme.colorScheme.onHero()
    TicketHeroCard(
        onClick = onOpenDigitalId,
        topContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppAvatar(
                    label = account.avatarLabel(),
                    size = 58.dp,
                    containerColor = onHero.copy(alpha = 0.16f),
                    contentColor = onHero,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.name ?: "Institutional account",
                        style = MaterialTheme.typography.headlineSmall,
                        color = onHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = account.affiliation,
                        style = MaterialTheme.typography.bodySmall,
                        color = onHero.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        bottomContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = account.role.portalName, tone = StatusTone.OnHero)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = account.id,
                    style = MaterialTheme.typography.labelLarge,
                    color = onHero.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = CircleShape,
                    color = onHero.copy(alpha = 0.18f),
                    contentColor = onHero,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Badge,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Campus ID",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        },
    )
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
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
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemePreference.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = option == themePreference,
                        onClick = { onThemePreferenceChange(option) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ThemePreference.entries.size,
                        ),
                        icon = {
                            Icon(
                                imageVector = when (option) {
                                    ThemePreference.System -> Icons.Outlined.SettingsBrightness
                                    ThemePreference.Light -> Icons.Outlined.LightMode
                                    ThemePreference.Dark -> Icons.Outlined.DarkMode
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        label = { Text(option.label) },
                    )
                }
            }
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
                    if (row.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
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
        !schoolBrandHex.equals("#9C4128", ignoreCase = true)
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
private fun SettingsGroup(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsRow(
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileInfoSheet(
    dialog: ProfileDialog?,
    account: PortalAccount,
    institution: InstitutionBrandConfig,
    platformActions: PlatformActions,
    onClose: () -> Unit,
) {
    if (dialog == null) return
    val colors = MaterialTheme.colorScheme
    val (icon, title, body) = when (dialog) {
        ProfileDialog.Password -> Triple(
            Icons.Outlined.Lock,
            "Password",
            "Your KoAkademy password is managed by your institution. Resets are issued by the registrar or IT office via the web panel.",
        )

        ProfileDialog.Sessions -> Triple(
            Icons.Outlined.Devices,
            "Active sessions",
            "This phone is the only active session for ${account.id}. Signing out clears your local session immediately.",
        )

        ProfileDialog.Support -> Triple(
            Icons.AutoMirrored.Outlined.HelpOutline,
            "Help & support",
            "Reach the registrar or IT helpdesk directly below. Your ID (${account.id}) is attached automatically.",
        )

        ProfileDialog.Privacy -> Triple(
            Icons.Outlined.PrivacyTip,
            "Privacy",
            "Only your account ID and device preferences are stored locally. Sensitive tabs stay hidden in Recents when lock is enabled.",
        )

        ProfileDialog.About -> Triple(
            Icons.Outlined.Info,
            "About KoAkademy",
            "KoAkademy Mobile · v1.0 — Material 3 Expressive companion portal built for students and faculty.",
        )
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = SquircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainer,
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }

            if (dialog == ProfileDialog.Support) {
                GroupedCard {
                    SettingsRow(
                        icon = Icons.Outlined.MailOutline,
                        title = "Email registrar",
                        subtitle = institution.supportEmail,
                        onClick = {
                            platformActions.openEmail(
                                email = institution.supportEmail,
                                subject = "Registrar Inquiry (${account.id})",
                                body = "Institution: ${institution.name}\nStudent/Faculty ID: ${account.id}\n\n",
                            )
                        },
                    )
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                    SettingsRow(
                        icon = Icons.Outlined.Phone,
                        title = "Call registrar",
                        subtitle = institution.supportPhone,
                        onClick = { platformActions.openDialer(institution.supportPhone) },
                    )
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                    SettingsRow(
                        icon = Icons.Outlined.MailOutline,
                        title = "Email IT helpdesk",
                        subtitle = SUPPORT_HELPDESK_EMAIL,
                        onClick = {
                            platformActions.openEmail(
                                email = SUPPORT_HELPDESK_EMAIL,
                                subject = "IT Helpdesk Support (${account.id})",
                                body = "Institution: ${institution.name}\nAccount ID: ${account.id}\n\n",
                            )
                        },
                    )
                }
            }

            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = CircleShape,
            ) {
                Text("Done")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignOutConfirmSheet(
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onCancel,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = SquircleShape,
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Sign out of KoAkademy?", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "You'll need your institutional ID to sign back in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).height(50.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError,
                    ),
                ) {
                    Text("Sign out")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelfHostedPushSheet(
    preferences: AppPreferences,
    institution: InstitutionBrandConfig,
    platformActions: PlatformActions,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var pollingEnabled by remember { mutableStateOf(preferences.backgroundPollingEnabled) }
    var ntfyUrl by remember { mutableStateOf(preferences.ntfyServerUrl.orEmpty()) }
    var ntfyTopic by remember { mutableStateOf(preferences.ntfyTopic.orEmpty()) }
    var status by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Outlined.Sync, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Self-hosted push & sync", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Deliver campus alerts without central vendor lock-in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            SettingsGroup {
                SettingsRow(
                    icon = Icons.Outlined.Sync,
                    title = "Background portal sync",
                    subtitle = "30-min JobScheduler check (Play-free & F-Droid ready)",
                ) {
                    Switch(
                        checked = pollingEnabled,
                        onCheckedChange = { enabled ->
                            pollingEnabled = enabled
                            preferences.backgroundPollingEnabled = enabled
                            platformActions.scheduleBackgroundSync(
                                enabled = enabled,
                                serverUrl = institution.serverUrl,
                                ntfyServerUrl = ntfyUrl.trim(),
                                ntfyTopic = ntfyTopic.trim(),
                                onStatus = { msg -> status = msg },
                            )
                        },
                    )
                }
            }

            Text(
                text = "STAGE 2 · SELF-HOSTED NTFY / UNIFIEDPUSH",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )

            OutlinedTextField(
                value = ntfyUrl,
                onValueChange = { ntfyUrl = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("ntfy server URL") },
                placeholder = { Text("https://ntfy.myschool.edu.ph") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            OutlinedTextField(
                value = ntfyTopic,
                onValueChange = { ntfyTopic = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("Topic name") },
                placeholder = { Text("koakademy-2024-00123") },
            )

            if (!status.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Text(
                        text = status!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        preferences.ntfyServerUrl = ntfyUrl.trim().ifBlank { null }
                        preferences.ntfyTopic = ntfyTopic.trim().ifBlank { null }
                        scope.launch {
                            platformActions.testNtfyPoll(
                                ntfyServerUrl = ntfyUrl.trim(),
                                ntfyTopic = ntfyTopic.trim(),
                                onStatus = { msg -> status = msg },
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Test ntfy", maxLines = 1)
                }
                Button(
                    onClick = {
                        preferences.backgroundPollingEnabled = pollingEnabled
                        preferences.ntfyServerUrl = ntfyUrl.trim().ifBlank { null }
                        preferences.ntfyTopic = ntfyTopic.trim().ifBlank { null }
                        platformActions.scheduleBackgroundSync(
                            enabled = pollingEnabled,
                            serverUrl = institution.serverUrl,
                            ntfyServerUrl = ntfyUrl.trim(),
                            ntfyTopic = ntfyTopic.trim(),
                            onStatus = { msg -> status = msg },
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = CircleShape,
                ) {
                    Text("Save & done")
                }
            }

            PushDeliveryStage.entries.forEach { stage ->
                Text(
                    text = "${stage.title} — ${stage.summary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(name = "Profile")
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

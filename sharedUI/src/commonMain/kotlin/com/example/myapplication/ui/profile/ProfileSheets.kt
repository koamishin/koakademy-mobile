package com.example.myapplication.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.PushDeliveryStage
import com.example.myapplication.ui.ActiveDeviceToken
import com.example.myapplication.ui.FacultyProfileDetails
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.UserTermPreferences
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoModalSheet
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.logoutAllDevices
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.SUPPORT_HELPDESK_EMAIL
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.revokeDeviceToken
import com.example.myapplication.ui.updateFacultyProfile
import com.example.myapplication.ui.updateUserTermPreferences
import kotlinx.coroutines.launch

internal enum class ProfileDialog { Password, Support, Privacy, About }

/**
 * Pure Material 3 Expressive Academic Term & School Year Preferences card wired to
 * `GET`/`PATCH /api/settings/user/preferences`. Works for Students, Faculty, and Administrators.
 */
@Composable
internal fun AcademicTermPreferencesCard(
    termPrefs: UserTermPreferences,
    serverUrl: String?,
    bearerToken: String?,
    onUpdated: (UserTermPreferences) -> Unit,
    onSyncPortal: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var semester by remember(termPrefs.currentSemester) { mutableIntStateOf(termPrefs.currentSemester) }
    var yearStart by remember(termPrefs.schoolYearStart) { mutableIntStateOf(termPrefs.schoolYearStart) }
    var saving by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val dirty = semester != termPrefs.currentSemester || yearStart != termPrefs.schoolYearStart

    GroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Outlined.CalendarMonth,
                    size = 40.dp,
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Academic term & school year",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Controls which semester's classes, grades & records appear",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            KoSegmentedTrack(
                items = listOf(1, 2),
                selected = semester,
                onSelect = {
                    semester = it
                    feedback = null
                },
                label = { if (it == 1) "1st Semester" else "2nd Semester" },
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "SCHOOL YEAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = "A.Y. $yearStart–${yearStart + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurface,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerLowest,
                        ) {
                            IconButton(
                                onClick = {
                                    yearStart = (yearStart - 1).coerceAtLeast(2020)
                                    feedback = null
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Previous year", modifier = Modifier.size(18.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerLowest,
                        ) {
                            IconButton(
                                onClick = {
                                    yearStart = (yearStart + 1).coerceAtMost(2035)
                                    feedback = null
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Next year", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (!feedback.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isError) colors.errorContainer else colors.tertiaryContainer,
                    contentColor = if (isError) colors.onErrorContainer else colors.onTertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = feedback!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            if (dirty) {
                KoButton(
                    text = "Apply term & refresh",
                    onClick = {
                        if (serverUrl.isNullOrBlank() || bearerToken.isNullOrBlank()) {
                            val updated = UserTermPreferences(
                                currentSemester = semester,
                                schoolYearStart = yearStart,
                                schoolYearLabel = "$yearStart–${yearStart + 1}",
                            )
                            onUpdated(updated)
                            feedback = "Preview term updated to ${if (semester == 1) "1st" else "2nd"} Sem · A.Y. $yearStart–${yearStart + 1}."
                            isError = false
                        } else {
                            saving = true
                            feedback = null
                            isError = false
                            scope.launch {
                                when (val result = updateUserTermPreferences(serverUrl, bearerToken, semester, yearStart)) {
                                    is KoApiResult.Success -> {
                                        onUpdated(result.value)
                                        feedback = "Academic term saved. Syncing latest campus data…"
                                        isError = false
                                        onSyncPortal()
                                    }
                                    is KoApiResult.Failure -> {
                                        feedback = result.message
                                        isError = true
                                    }
                                }
                                saving = false
                            }
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    loading = saving,
                    loadingText = "Saving…",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Live Active Devices & API Sessions sheet wired to `GET /api/v1/auth/tokens`,
 * `DELETE /api/v1/auth/tokens/{id}`, and `POST /api/v1/auth/logout-all`.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ActiveDevicesSheet(
    tokens: List<ActiveDeviceToken>,
    loading: Boolean,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onTokensChanged: (List<ActiveDeviceToken>) -> Unit,
    onSignedOutAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var revokingId by remember { mutableStateOf<Int?>(null) }
    var revokingAll by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = onDismiss) {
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
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialShapes.Cookie7Sided.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Devices, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active devices & sessions", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (isLive) {
                            "Signed-in Sanctum tokens linked to your KoAkademy account."
                        } else {
                            "Preview of active devices connected to your campus account."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (loading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(color = colors.primary)
                }
            } else if (tokens.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No active mobile tokens reported for this account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                GroupedCard {
                    tokens.forEachIndexed { idx, device ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.Devices,
                                size = 40.dp,
                                containerColor = if (idx == 0) colors.primaryContainer else colors.surfaceContainerHigh,
                                contentColor = if (idx == 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (idx == 0) {
                                        StatusPill(text = "Latest", tone = StatusTone.Success)
                                    }
                                }
                                val metaParts = listOfNotNull(
                                    device.lastUsedAt?.let { "Used $it" },
                                    device.createdAt?.let { "Added $it" },
                                )
                                Text(
                                    text = metaParts.joinToString(" · ").ifEmpty { "Active mobile token" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (revokingId == device.id) {
                                LoadingIndicator(modifier = Modifier.size(24.dp), color = colors.error)
                            } else {
                                IconButton(
                                    onClick = {
                                        if (!isLive || bearerToken.isNullOrBlank()) {
                                            onTokensChanged(tokens.filterNot { it.id == device.id })
                                            feedback = "Removed ${device.name} (preview)."
                                            isError = false
                                        } else {
                                            revokingId = device.id
                                            feedback = null
                                            scope.launch {
                                                when (val res = revokeDeviceToken(serverUrl, bearerToken, device.id)) {
                                                    is KoApiResult.Success -> {
                                                        onTokensChanged(tokens.filterNot { it.id == device.id })
                                                        feedback = res.value
                                                        isError = false
                                                    }
                                                    is KoApiResult.Failure -> {
                                                        feedback = res.message
                                                        isError = true
                                                    }
                                                }
                                                revokingId = null
                                            }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Revoke device",
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!feedback.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isError) colors.errorContainer else colors.tertiaryContainer,
                    contentColor = if (isError) colors.onErrorContainer else colors.onTertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = feedback!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (tokens.isNotEmpty()) {
                    KoButton(
                        text = "Sign out all",
                        onClick = {
                            if (!isLive || bearerToken.isNullOrBlank()) {
                                onTokensChanged(emptyList())
                                feedback = "Signed out all preview devices."
                                isError = false
                            } else {
                                revokingAll = true
                                feedback = null
                                scope.launch {
                                    when (val res = logoutAllDevices(serverUrl, bearerToken)) {
                                        is KoApiResult.Success -> {
                                            onTokensChanged(emptyList())
                                            onDismiss()
                                            onSignedOutAll()
                                        }
                                        is KoApiResult.Failure -> {
                                            feedback = res.message
                                            isError = true
                                        }
                                    }
                                    revokingAll = false
                                }
                            }
                        },
                        variant = KoButtonVariant.Danger,
                        size = KoButtonSize.Medium,
                        loading = revokingAll,
                        loadingText = "Signing out…",
                        modifier = Modifier.weight(1f),
                    )
                }
                KoButton(
                    text = "Done",
                    onClick = onDismiss,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Editable Faculty Profile sheet wired directly to KoAkademy's `PUT /api/faculty/profile`
 * (`phone_number`, `office_hours`, `biography`).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditFacultyProfileSheet(
    faculty: FacultyProfileDetails,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onSaved: (phoneNumber: String?, officeHours: String?, biography: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var phone by remember(faculty.phoneNumber) { mutableStateOf(faculty.phoneNumber.orEmpty()) }
    var officeHours by remember(faculty.officeHours) { mutableStateOf(faculty.officeHours.orEmpty()) }
    var bio by remember(faculty.biography) { mutableStateOf(faculty.biography.orEmpty()) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = onDismiss) {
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
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialShapes.Clover4Leaf.toShape(),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Edit faculty profile", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Visible to students and department staff on your campus portal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            KoTextField(
                value = phone,
                onValueChange = { phone = it; error = null },
                label = "Phone number",
                placeholder = "+63 918 320 4419",
                leadingIcon = Icons.Outlined.Phone,
                singleLine = true,
                cornerRadius = 16.dp,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )

            KoTextField(
                value = officeHours,
                onValueChange = { officeHours = it; error = null },
                label = "Consultation & office hours",
                placeholder = "Mon & Wed 1:00 PM – 4:00 PM · Rm 304",
                singleLine = false,
                minLines = 2,
                maxLines = 3,
                cornerRadius = 16.dp,
            )

            KoTextField(
                value = bio,
                onValueChange = { bio = it; error = null },
                label = "Faculty biography",
                placeholder = "Research focus, academic background, or advising note…",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                cornerRadius = 16.dp,
            )

            if (!error.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    variant = KoButtonVariant.Subtle,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Save changes",
                    onClick = {
                        val cleanPhone = phone.trim().ifEmpty { null }
                        val cleanHours = officeHours.trim().ifEmpty { null }
                        val cleanBio = bio.trim().ifEmpty { null }
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onSaved(cleanPhone, cleanHours, cleanBio)
                            onDismiss()
                        } else {
                            saving = true
                            error = null
                            scope.launch {
                                when (val res = updateFacultyProfile(serverUrl, bearerToken, cleanPhone, cleanHours, cleanBio)) {
                                    is KoApiResult.Success -> {
                                        onSaved(cleanPhone, cleanHours, cleanBio)
                                        onDismiss()
                                    }
                                    is KoApiResult.Failure -> {
                                        error = res.message
                                    }
                                }
                                saving = false
                            }
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    loading = saving,
                    loadingText = "Saving…",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProfileInfoSheet(
    dialog: ProfileDialog?,
    account: PortalAccount,
    institution: InstitutionBrandConfig,
    platformActions: PlatformActions,
    appVersionName: String,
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

        ProfileDialog.Support -> Triple(
            Icons.AutoMirrored.Outlined.HelpOutline,
            "Help & support",
            "Reach the registrar or IT helpdesk directly below. Your ID (${account.id}) is attached automatically.",
        )

        ProfileDialog.Privacy -> Triple(
            Icons.Outlined.PrivacyTip,
            "Privacy",
            "Only your account ID, cached offline records, and device preferences are stored locally. Sensitive tabs stay hidden in Recents when lock is enabled.",
        )

        ProfileDialog.About -> Triple(
            Icons.Outlined.Info,
            "About ${institution.name}",
            "KoAkademy Mobile · v${appVersionName.ifBlank { "1.0" }} — Material 3 Expressive companion portal for students, faculty, and administrators.",
        )
    }

    KoBottomSheet(onDismissRequest = onClose) {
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
                    shape = MaterialShapes.Cookie7Sided.toShape(),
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
                    ProfileActionRow(
                        icon = Icons.Outlined.MailOutline,
                        title = "Email registrar",
                        subtitle = institution.supportEmail,
                        onClick = {
                            platformActions.openEmail(
                                email = institution.supportEmail,
                                subject = "Registrar Inquiry (${account.id})",
                                body = "Institution: ${institution.name}\nAccount ID: ${account.id}\n\n",
                            )
                        },
                    )
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                    ProfileActionRow(
                        icon = Icons.Outlined.Phone,
                        title = "Call registrar",
                        subtitle = institution.supportPhone,
                        onClick = { platformActions.openDialer(institution.supportPhone) },
                    )
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                    ProfileActionRow(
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

            KoButton(
                text = "Done",
                onClick = onClose,
                size = KoButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun SignOutConfirmSheet(
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    KoModalSheet(
        onDismissRequest = onCancel,
        eyebrow = "Session",
        title = "Sign out of KoAkademy?",
        body = "You'll need your institutional ID or email to sign back in.",
        icon = Icons.AutoMirrored.Outlined.Logout,
        iconContainerColor = colors.errorContainer,
        iconContentColor = colors.onErrorContainer,
        dismissText = "Cancel",
        onDismissClick = onCancel,
        confirmText = "Sign out",
        confirmVariant = KoButtonVariant.Danger,
        onConfirm = onConfirm,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelfHostedPushSheet(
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

    KoBottomSheet(onDismissRequest = onDismiss) {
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

            GroupedCard {
                KoSwitchRow(
                    icon = Icons.Outlined.Sync,
                    title = "Background portal sync",
                    subtitle = "30-min JobScheduler check (Play-free & F-Droid ready)",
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

            Text(
                text = "STAGE 2 · SELF-HOSTED NTFY / UNIFIEDPUSH",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )

            KoTextField(
                value = ntfyUrl,
                onValueChange = { ntfyUrl = it },
                label = "ntfy server URL",
                placeholder = "https://ntfy.myschool.edu.ph",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            KoTextField(
                value = ntfyTopic,
                onValueChange = { ntfyTopic = it },
                label = "Topic name",
                placeholder = "koakademy-2024-00123",
                singleLine = true,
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
                KoButton(
                    text = "Test ntfy",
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
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Save & done",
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
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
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

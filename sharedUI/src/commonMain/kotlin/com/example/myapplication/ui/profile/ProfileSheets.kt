package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContactEmergency
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import com.example.myapplication.ui.StudentPersonalUpdatePayload
import com.example.myapplication.ui.StudentProfileDetails
import com.example.myapplication.ui.UserProfileSnapshot
import com.example.myapplication.ui.UserProfileUpdatePayload
import com.example.myapplication.ui.UserTermPreferences
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoModalSheet
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.cancelPendingEmailChange
import com.example.myapplication.ui.logoutAllDevices
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.SUPPORT_HELPDESK_EMAIL
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.revokeDeviceToken
import com.example.myapplication.ui.sendEmailChangeReauthCode
import com.example.myapplication.ui.updateFacultyProfile
import com.example.myapplication.ui.updateStudentProfile
import com.example.myapplication.ui.updateUserProfile
import com.example.myapplication.ui.updateUserTermPreferences
import kotlinx.coroutines.launch

internal enum class ProfileDialog { Password, Support, Privacy, About }

internal enum class StudentPersonalEditSection(val label: String) {
    Details("Details"),
    Emergency("Emergency"),
    Education("Education"),
}

/**
 * Computes Material 3 Expressive segmented list item shape (Android 16 expressive card rhythm):
 * large 24.dp outer corners and subtle 6.dp inner joints separated by surface breathing gaps.
 */
internal fun expressiveSegmentedShape(index: Int, count: Int): Shape = when {
    count <= 1 -> RoundedCornerShape(24.dp)
    index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    else -> RoundedCornerShape(6.dp)
}

/**
 * Pure Material 3 Expressive Universal Account & Contact editor for all KoAkademy users
 * (Students, Faculty, and Administrators).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditAccountProfileSheet(
    profile: UserProfileSnapshot,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onSaved: (updated: UserProfileSnapshot, message: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var phone by remember(profile.phone, profile.student?.phone, profile.faculty?.phoneNumber) {
        mutableStateOf(profile.phone ?: profile.student?.phone ?: profile.faculty?.phoneNumber.orEmpty())
    }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio.orEmpty()) }
    var address by remember(profile.address, profile.student?.address, profile.faculty?.addressLine1) {
        mutableStateOf(profile.address ?: profile.student?.address ?: profile.faculty?.addressLine1.orEmpty())
    }
    var city by remember(profile.city) { mutableStateOf(profile.city.orEmpty()) }
    var state by remember(profile.state) { mutableStateOf(profile.state.orEmpty()) }
    var country by remember(profile.country) { mutableStateOf(profile.country.orEmpty()) }
    var postalCode by remember(profile.postalCode) { mutableStateOf(profile.postalCode.orEmpty()) }
    var website by remember(profile.website) { mutableStateOf(profile.website.orEmpty()) }

    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var currentPassword by remember { mutableStateOf("") }
    var reauthCode by remember { mutableStateOf("") }
    var reauthSending by remember { mutableStateOf(false) }
    var reauthMessage by remember { mutableStateOf<String?>(null) }
    var cancelPendingBusy by remember { mutableStateOf(false) }
    val emailChanged = isLive &&
        email.trim().isNotEmpty() &&
        !email.trim().equals(profile.email.trim(), ignoreCase = true)

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Edit account & contact",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Keep your display name, contact details, and bio up to date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            SheetSubheading("IDENTITY")
            KoTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = "Full name",
                placeholder = "Ada Santos",
                leadingIcon = Icons.Outlined.Person,
                singleLine = true,
                cornerRadius = 18.dp,
            )
            KoTextField(
                value = email,
                onValueChange = { email = it; error = null },
                label = "Email address",
                placeholder = "name@school.edu.ph",
                leadingIcon = Icons.Outlined.MailOutline,
                singleLine = true,
                cornerRadius = 18.dp,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            if (!profile.pendingEmailChange.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Pending email change: ${profile.pendingEmailChange}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = profile.pendingEmailChangeExpiresAt?.takeIf { it.isNotBlank() }?.let {
                                "Check that inbox to verify before $it."
                            } ?: "Check that inbox for your verification link to complete the email switch.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (isLive && !bearerToken.isNullOrBlank()) {
                            FilledTonalButton(
                                onClick = {
                                    scope.launch {
                                        cancelPendingBusy = true
                                        error = null
                                        when (val res = cancelPendingEmailChange(serverUrl, bearerToken)) {
                                            is KoApiResult.Success -> {
                                                onSaved(
                                                    profile.copy(
                                                        pendingEmailChange = null,
                                                        pendingEmailChangeExpiresAt = null,
                                                    ),
                                                    res.value,
                                                )
                                            }
                                            is KoApiResult.Failure -> error = res.message
                                        }
                                        cancelPendingBusy = false
                                    }
                                },
                                enabled = !cancelPendingBusy && !saving,
                            ) {
                                Text(if (cancelPendingBusy) "Cancelling…" else "Cancel pending email change")
                            }
                        }
                    }
                }
            }
            if (emailChanged) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.tertiaryContainer.copy(alpha = 0.55f),
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Verify it's you to change email",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Enter your current password or request a 6-digit verification code sent to ${profile.email.ifBlank { "your current email" }}.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        KoTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it; error = null },
                            label = "Current password",
                            placeholder = "Required unless using a 6-digit code",
                            leadingIcon = Icons.Outlined.Lock,
                            singleLine = true,
                            cornerRadius = 16.dp,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KoTextField(
                                value = reauthCode,
                                onValueChange = { reauthCode = it.filter(Char::isDigit).take(6); error = null },
                                label = "Or 6-digit email code",
                                placeholder = "123456",
                                singleLine = true,
                                cornerRadius = 16.dp,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            FilledTonalButton(
                                onClick = {
                                    val token = bearerToken?.takeIf { it.isNotBlank() } ?: return@FilledTonalButton
                                    scope.launch {
                                        reauthSending = true
                                        error = null
                                        reauthMessage = null
                                        when (val res = sendEmailChangeReauthCode(serverUrl, token)) {
                                            is KoApiResult.Success -> reauthMessage = res.value
                                            is KoApiResult.Failure -> error = res.message
                                        }
                                        reauthSending = false
                                    }
                                },
                                enabled = !reauthSending && !saving && !bearerToken.isNullOrBlank(),
                            ) {
                                Text(if (reauthSending) "Sending…" else "Send code")
                            }
                        }
                        reauthMessage?.let { msg ->
                            Text(text = msg, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            KoTextField(
                value = bio,
                onValueChange = { bio = it; error = null },
                label = "Short bio",
                placeholder = "A sentence about your focus, program, or office…",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                cornerRadius = 18.dp,
            )

            SheetSubheading("CONTACT & LOCATION")
            KoTextField(
                value = phone,
                onValueChange = { phone = it; error = null },
                label = "Phone number",
                placeholder = "+63 917 482 1034",
                leadingIcon = Icons.Outlined.Phone,
                singleLine = true,
                cornerRadius = 18.dp,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
            KoTextField(
                value = address,
                onValueChange = { address = it; error = null },
                label = "Street address",
                placeholder = "42 Katipunan Ave",
                leadingIcon = Icons.Outlined.LocationOn,
                singleLine = true,
                cornerRadius = 18.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoTextField(
                    value = city,
                    onValueChange = { city = it; error = null },
                    label = "City",
                    placeholder = "Quezon City",
                    singleLine = true,
                    cornerRadius = 18.dp,
                    modifier = Modifier.weight(1f),
                )
                KoTextField(
                    value = state,
                    onValueChange = { state = it; error = null },
                    label = "State / Province",
                    placeholder = "Metro Manila",
                    singleLine = true,
                    cornerRadius = 18.dp,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoTextField(
                    value = country,
                    onValueChange = { country = it; error = null },
                    label = "Country",
                    placeholder = "Philippines",
                    singleLine = true,
                    cornerRadius = 18.dp,
                    modifier = Modifier.weight(1.3f),
                )
                KoTextField(
                    value = postalCode,
                    onValueChange = { postalCode = it; error = null },
                    label = "Postal code",
                    placeholder = "1108",
                    singleLine = true,
                    cornerRadius = 18.dp,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f),
                )
            }
            KoTextField(
                value = website,
                onValueChange = { website = it; error = null },
                label = "Website or portfolio (optional)",
                placeholder = "https://portal.koakademy.edu.ph",
                leadingIcon = Icons.Outlined.Language,
                singleLine = true,
                cornerRadius = 18.dp,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )

            if (!error.isNullOrBlank()) {
                SheetFeedbackBanner(text = error!!, isError = true)
            }
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val trimmedEmail = email.trim()
                        if (trimmedName.isEmpty()) {
                            error = "Please enter your full name."
                            return@Button
                        }
                        if (trimmedEmail.isEmpty() || !trimmedEmail.contains("@")) {
                            error = "Please enter a valid email address."
                            return@Button
                        }
                        if (emailChanged && currentPassword.isBlank() && reauthCode.trim().length < 6) {
                            error = "Enter your current password or a 6-digit email verification code to change your email."
                            return@Button
                        }
                        val payload = UserProfileUpdatePayload(
                            name = trimmedName,
                            email = trimmedEmail,
                            phone = phone,
                            address = address,
                            city = city,
                            state = state,
                            country = country,
                            postalCode = postalCode,
                            bio = bio,
                            website = website,
                            currentPassword = currentPassword.takeIf { emailChanged && it.isNotBlank() },
                            reauthCode = reauthCode.trim().takeIf { emailChanged && it.length >= 6 },
                        )
                        val locallyUpdated = profile.withAccountUpdate(payload)
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onSaved(locallyUpdated, "Account & contact details updated.")
                            onDismiss()
                        } else {
                            saving = true
                            error = null
                            scope.launch {
                                when (val res = updateUserProfile(serverUrl, bearerToken, payload)) {
                                    is KoApiResult.Success -> {
                                        val savedSnap = res.value ?: locallyUpdated
                                        val msg = if (!savedSnap.pendingEmailChange.isNullOrBlank()) {
                                            "Verification link sent to ${savedSnap.pendingEmailChange}. Confirm it to finish updating your email."
                                        } else {
                                            "Saved to your KoAkademy account."
                                        }
                                        onSaved(savedSnap, msg)
                                        onDismiss()
                                    }
                                    is KoApiResult.Failure -> {
                                        if (res.unsupported) {
                                            onSaved(
                                                locallyUpdated,
                                                "Updated on this device · Server profile sync activates when your campus enables PUT /api/v1/profile/me.",
                                            )
                                            onDismiss()
                                        } else {
                                            error = res.message
                                        }
                                    }
                                }
                                saving = false
                            }
                        }
                    },
                    enabled = !saving,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1.35f),
                ) {
                    if (saving) {
                        LoadingIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Saving…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save changes", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

/**
 * Pure Material 3 Expressive Student Personal, Emergency & Family, and Education editor with an
 * expressive connected 3-section switcher so forms stay focused and uncluttered.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
internal fun EditStudentPersonalSheet(
    profile: UserProfileSnapshot,
    student: StudentProfileDetails,
    initialSection: StudentPersonalEditSection = StudentPersonalEditSection.Details,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onSaved: (updated: UserProfileSnapshot, message: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var section by remember(initialSection) { mutableStateOf(initialSection) }

    var birthDate by remember(student.birthDate) { mutableStateOf(student.birthDate.orEmpty()) }
    var gender by remember(student.gender) { mutableStateOf(student.gender.orEmpty()) }
    var civilStatus by remember(student.civilStatus) { mutableStateOf(student.civilStatus.orEmpty()) }
    var nationality by remember(student.nationality) { mutableStateOf(student.nationality.orEmpty()) }
    var religion by remember(student.religion) { mutableStateOf(student.religion.orEmpty()) }

    var emergencyName by remember(student.emergencyContactName) { mutableStateOf(student.emergencyContactName.orEmpty()) }
    var emergencyRel by remember(student.emergencyContactRelationship) { mutableStateOf(student.emergencyContactRelationship.orEmpty()) }
    var emergencyPhone by remember(student.emergencyContactPhone) { mutableStateOf(student.emergencyContactPhone.orEmpty()) }
    var fatherName by remember(student.fatherName) { mutableStateOf(student.fatherName.orEmpty()) }
    var motherName by remember(student.motherName) { mutableStateOf(student.motherName.orEmpty()) }
    var personalContact by remember(student.personalContact) { mutableStateOf(student.personalContact.orEmpty()) }
    var facebook by remember(student.facebook) { mutableStateOf(student.facebook.orEmpty()) }

    var shsSchool by remember(student.seniorHighSchool) { mutableStateOf(student.seniorHighSchool.orEmpty()) }
    var shsYear by remember(student.seniorHighYear) { mutableStateOf(student.seniorHighYear.orEmpty()) }
    var hsSchool by remember(student.highSchool) { mutableStateOf(student.highSchool.orEmpty()) }
    var hsYear by remember(student.highSchoolYear) { mutableStateOf(student.highSchoolYear.orEmpty()) }
    var elemSchool by remember(student.elementarySchool) { mutableStateOf(student.elementarySchool.orEmpty()) }
    var elemYear by remember(student.elementaryYear) { mutableStateOf(student.elementaryYear.orEmpty()) }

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
                    modifier = Modifier.size(50.dp),
                    shape = MaterialShapes.Clover4Leaf.toShape(),
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val headerIcon = when (section) {
                            StudentPersonalEditSection.Details -> Icons.Outlined.Person
                            StudentPersonalEditSection.Emergency -> Icons.Outlined.ContactEmergency
                            StudentPersonalEditSection.Education -> Icons.Outlined.School
                        }
                        Icon(headerIcon, contentDescription = null, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personal information",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Update personal details, emergency contacts, and school history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            KoSegmentedTrack(
                items = StudentPersonalEditSection.entries,
                selected = section,
                onSelect = { section = it },
                label = { it.label },
            )

            AnimatedContent(targetState = section, label = "studentPersonalEditSection") { current ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (current) {
                        StudentPersonalEditSection.Details -> {
                            KoTextField(
                                value = birthDate,
                                onValueChange = { birthDate = it; error = null },
                                label = "Birth date",
                                placeholder = "YYYY-MM-DD (e.g. 2005-08-14)",
                                leadingIcon = Icons.Outlined.CalendarMonth,
                                singleLine = true,
                                cornerRadius = 18.dp,
                            )

                            SheetSubheading("GENDER")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf("Female", "Male", "Non-binary", "Prefer not to say").forEach { option ->
                                    val selected = gender.equals(option, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { gender = option },
                                        label = { Text(option) },
                                        shape = CircleShape,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.primaryContainer,
                                            selectedLabelColor = colors.onPrimaryContainer,
                                        ),
                                    )
                                }
                            }

                            SheetSubheading("CIVIL STATUS")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf("Single", "Married", "Widowed", "Separated").forEach { option ->
                                    val selected = civilStatus.equals(option, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { civilStatus = option },
                                        label = { Text(option) },
                                        shape = CircleShape,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.secondaryContainer,
                                            selectedLabelColor = colors.onSecondaryContainer,
                                        ),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = nationality,
                                    onValueChange = { nationality = it; error = null },
                                    label = "Nationality",
                                    placeholder = "Filipino",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                KoTextField(
                                    value = religion,
                                    onValueChange = { religion = it; error = null },
                                    label = "Religion",
                                    placeholder = "Optional",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        StudentPersonalEditSection.Emergency -> {
                            SheetSubheading("EMERGENCY CONTACT")
                            KoTextField(
                                value = emergencyName,
                                onValueChange = { emergencyName = it; error = null },
                                label = "Contact name",
                                placeholder = "Elena Santos",
                                leadingIcon = Icons.Outlined.ContactEmergency,
                                singleLine = true,
                                cornerRadius = 18.dp,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf("Mother", "Father", "Guardian", "Sibling", "Spouse").forEach { rel ->
                                    val selected = emergencyRel.equals(rel, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { emergencyRel = rel },
                                        label = { Text(rel) },
                                        shape = CircleShape,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = emergencyRel,
                                    onValueChange = { emergencyRel = it; error = null },
                                    label = "Relationship",
                                    placeholder = "Mother",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(0.95f),
                                )
                                KoTextField(
                                    value = emergencyPhone,
                                    onValueChange = { emergencyPhone = it; error = null },
                                    label = "Emergency phone",
                                    placeholder = "+63 917 555 0198",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.weight(1.25f),
                                )
                            }

                            SheetSubheading("FAMILY & PERSONAL CONTACTS")
                            KoTextField(
                                value = fatherName,
                                onValueChange = { fatherName = it; error = null },
                                label = "Father's full name",
                                placeholder = "Roberto Santos",
                                singleLine = true,
                                cornerRadius = 18.dp,
                            )
                            KoTextField(
                                value = motherName,
                                onValueChange = { motherName = it; error = null },
                                label = "Mother's full name",
                                placeholder = "Elena Santos",
                                singleLine = true,
                                cornerRadius = 18.dp,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = personalContact,
                                    onValueChange = { personalContact = it; error = null },
                                    label = "Alternate phone",
                                    placeholder = "Optional",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.weight(1f),
                                )
                                KoTextField(
                                    value = facebook,
                                    onValueChange = { facebook = it; error = null },
                                    label = "Messenger / FB",
                                    placeholder = "Optional",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        StudentPersonalEditSection.Education -> {
                            SheetSubheading("SENIOR HIGH SCHOOL")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = shsSchool,
                                    onValueChange = { shsSchool = it; error = null },
                                    label = "School & strand",
                                    placeholder = "QC Science High — STEM",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1.6f),
                                )
                                KoTextField(
                                    value = shsYear,
                                    onValueChange = { shsYear = it; error = null },
                                    label = "Year",
                                    placeholder = "2024",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.75f),
                                )
                            }

                            SheetSubheading("JUNIOR HIGH SCHOOL")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = hsSchool,
                                    onValueChange = { hsSchool = it; error = null },
                                    label = "High school",
                                    placeholder = "QC Science High School",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1.6f),
                                )
                                KoTextField(
                                    value = hsYear,
                                    onValueChange = { hsYear = it; error = null },
                                    label = "Year",
                                    placeholder = "2022",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.75f),
                                )
                            }

                            SheetSubheading("ELEMENTARY SCHOOL")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoTextField(
                                    value = elemSchool,
                                    onValueChange = { elemSchool = it; error = null },
                                    label = "Elementary school",
                                    placeholder = "Ateneo Grade School",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.weight(1.6f),
                                )
                                KoTextField(
                                    value = elemYear,
                                    onValueChange = { elemYear = it; error = null },
                                    label = "Year",
                                    placeholder = "2018",
                                    singleLine = true,
                                    cornerRadius = 18.dp,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.75f),
                                )
                            }
                        }
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                SheetFeedbackBanner(text = error!!, isError = true)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = {
                        val payload = StudentPersonalUpdatePayload(
                            birthDate = birthDate,
                            gender = gender,
                            civilStatus = civilStatus,
                            nationality = nationality,
                            religion = religion,
                            emergencyContactName = emergencyName,
                            emergencyContactPhone = emergencyPhone,
                            emergencyContactRelationship = emergencyRel,
                            personalContact = personalContact,
                            facebook = facebook,
                            fatherName = fatherName,
                            motherName = motherName,
                            seniorHighSchool = shsSchool,
                            seniorHighYear = shsYear,
                            highSchool = hsSchool,
                            highSchoolYear = hsYear,
                            elementarySchool = elemSchool,
                            elementaryYear = elemYear,
                        )
                        val locallyUpdated = profile.withStudentPersonalUpdate(payload)
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onSaved(locallyUpdated, "Personal information updated.")
                            onDismiss()
                        } else {
                            saving = true
                            error = null
                            scope.launch {
                                when (val res = updateStudentProfile(serverUrl, bearerToken, payload)) {
                                    is KoApiResult.Success -> {
                                        onSaved(
                                            res.value ?: locallyUpdated,
                                            "Personal details saved to KoAkademy.",
                                        )
                                        onDismiss()
                                    }
                                    is KoApiResult.Failure -> {
                                        if (res.unsupported) {
                                            onSaved(
                                                locallyUpdated,
                                                "Updated on this device · Server sync activates when your campus enables student profile updates via API.",
                                            )
                                            onDismiss()
                                        } else {
                                            error = res.message
                                        }
                                    }
                                }
                                saving = false
                            }
                        }
                    },
                    enabled = !saving,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1.35f),
                ) {
                    if (saving) {
                        LoadingIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Saving…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save details", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetSubheading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 2.dp),
    )
}

@Composable
private fun SheetFeedbackBanner(text: String, isError: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isError) colors.errorContainer else colors.tertiaryContainer,
        contentColor = if (isError) colors.onErrorContainer else colors.onTertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

/**
 * Pure Material 3 Expressive Academic Term & School Year Preferences card wired to
 * `GET`/`PATCH /api/settings/user/preferences`. Works for Students, Faculty, and Administrators.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = MaterialShapes.SoftBurst.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Academic term & school year",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Chooses which semester's classes, grades & records appear",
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
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = {
                                yearStart = (yearStart - 1).coerceAtLeast(2020)
                                feedback = null
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.surfaceContainerLowest,
                                contentColor = colors.onSurface,
                            ),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Previous year", modifier = Modifier.size(18.dp))
                        }
                        FilledTonalIconButton(
                            onClick = {
                                yearStart = (yearStart + 1).coerceAtMost(2035)
                                feedback = null
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.surfaceContainerLowest,
                                contentColor = colors.onSurface,
                            ),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Next year", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (!feedback.isNullOrBlank()) {
                SheetFeedbackBanner(text = feedback!!, isError = isError)
            }

            if (dirty) {
                Button(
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
                    enabled = !saving,
                    shapes = ButtonDefaults.shapesFor(46.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (saving) {
                        LoadingIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Saving…")
                    } else {
                        Text("Apply term & refresh")
                    }
                }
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
                    modifier = Modifier.size(50.dp),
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
                    Text(
                        text = "Active devices & sessions",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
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
                    shape = RoundedCornerShape(22.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    tokens.forEachIndexed { idx, device ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = expressiveSegmentedShape(idx, tokens.size),
                            color = colors.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = if (idx == 0) colors.primaryContainer else colors.surfaceContainerHigh,
                                    contentColor = if (idx == 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Devices, contentDescription = null, modifier = Modifier.size(20.dp))
                                    }
                                }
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
            }

            if (!feedback.isNullOrBlank()) {
                SheetFeedbackBanner(text = feedback!!, isError = isError)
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
                Button(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapesFor(46.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Done")
                }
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
                    modifier = Modifier.size(50.dp),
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
                    Text(
                        text = "Edit faculty dossier",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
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
                cornerRadius = 18.dp,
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
                cornerRadius = 18.dp,
            )

            KoTextField(
                value = bio,
                onValueChange = { bio = it; error = null },
                label = "Faculty biography",
                placeholder = "Research focus, academic background, or advising note…",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                cornerRadius = 18.dp,
            )

            if (!error.isNullOrBlank()) {
                SheetFeedbackBanner(text = error!!, isError = true)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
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
                    enabled = !saving,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1.35f),
                ) {
                    if (saving) {
                        LoadingIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Saving…")
                    } else {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save changes")
                    }
                }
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
                Text(text = title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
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

            Button(
                onClick = onClose,
                shapes = ButtonDefaults.shapesFor(46.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Done")
            }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialShapes.SoftBurst.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Self-hosted push & sync",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Deliver campus alerts without central vendor lock-in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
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

            SheetSubheading("STAGE 2 · SELF-HOSTED NTFY / UNIFIEDPUSH")

            KoTextField(
                value = ntfyUrl,
                onValueChange = { ntfyUrl = it },
                label = "ntfy server URL",
                placeholder = "https://ntfy.myschool.edu.ph",
                singleLine = true,
                cornerRadius = 18.dp,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            KoTextField(
                value = ntfyTopic,
                onValueChange = { ntfyTopic = it },
                label = "Topic name",
                placeholder = "koakademy-2024-00123",
                singleLine = true,
                cornerRadius = 18.dp,
            )

            if (!status.isNullOrBlank()) {
                SheetFeedbackBanner(text = status!!, isError = false)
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
                    shapes = ButtonDefaults.shapesFor(46.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Test ntfy")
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
                    shapes = ButtonDefaults.shapesFor(46.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1.2f),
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

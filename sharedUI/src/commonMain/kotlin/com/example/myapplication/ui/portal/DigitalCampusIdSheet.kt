package com.example.myapplication.ui.portal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import com.example.myapplication.ui.components.KoBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.avatarLabel
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.DeviceAuthCapability
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.onHero

/**
 * Digital Campus ID Pass sheet: boosts screen brightness while open for physical campus
 * library/gate scanners and renders a live ISO-128B barcode encoding [account.id].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalCampusIdSheet(
    account: PortalAccount,
    institutionName: String = "KoAkademy",
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview().copy(name = institutionName),
    avatarUrl: String? = null,
    localAvatarBytes: ByteArray? = null,
    studentData: StudentPortalData? = null,
    facultyData: FacultyPortalData? = null,
    adminData: AdminPortalData? = null,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val onHero = colors.onHero()
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()
    var copied by remember { mutableStateOf(false) }

    DisposableEffect(platformActions) {
        platformActions.setMaxBrightness(true)
        onDispose { platformActions.setMaxBrightness(false) }
    }

    val isStudentPassValid = account.role != PortalRole.Student ||
        studentData == null ||
        studentData.enrollmentStatus.digitalIdValid
    val studentEnrollmentState = studentData?.enrollmentStatus?.state ?: StudentEnrollmentState.Enrolled
    val isGraduatedAlumni = account.role == PortalRole.Student && studentEnrollmentState == StudentEnrollmentState.Graduated
    val alumniProfile = studentData?.effectiveAlumniProfile
    val affiliation = when (account.role) {
        PortalRole.Faculty -> {
            val dept = facultyData?.department?.takeIf { it.isNotBlank() }
                ?: account.affiliation.takeIf { it.isNotBlank() }
                ?: institutionName
            "${account.role.portalName} · $dept"
        }
        PortalRole.Admin -> {
            val office = adminData?.office?.takeIf { it.isNotBlank() }
                ?: account.affiliation.takeIf { it.isNotBlank() }
                ?: institutionName
            "${account.role.portalName} · $office"
        }
        PortalRole.Student -> {
            val program = studentData?.program?.takeIf { it.isNotBlank() } ?: SampleStudentPortal.program
            val section = studentData?.section?.takeIf { it.isNotBlank() }
            when {
                isGraduatedAlumni -> program
                studentData?.isEnrolledCurrentTerm == true && !section.isNullOrBlank() -> "$program · $section"
                else -> program
            }
        }
    }
    val passBadgeText = when {
        account.role == PortalRole.Faculty -> {
            val suffix = facultyData?.term?.substringAfter("·", "")?.trim()?.takeIf { it.isNotBlank() }
                ?: facultyData?.term?.takeIf { it.isNotBlank() }
            if (suffix != null) "Active · $suffix" else "Active Faculty"
        }
        account.role == PortalRole.Admin -> {
            val suffix = adminData?.term?.substringAfter("·", "")?.trim()?.takeIf { it.isNotBlank() }
                ?: adminData?.termContext?.schoolYear?.takeIf { it.isNotBlank() }?.let { "A.Y. $it" }
            if (suffix != null) "Active · $suffix" else "Active Staff"
        }
        studentData == null -> "Active Pass"
        isStudentPassValid -> {
            val termSuffix = studentData.term.substringAfter("·", "").trim().ifBlank { studentData.termShort }
            "Active · $termSuffix"
        }
        isGraduatedAlumni -> alumniProfile?.classLabel ?: "Alumni"
        studentEnrollmentState == StudentEnrollmentState.InProgress -> "In Progress"
        studentEnrollmentState == StudentEnrollmentState.OnLeave -> "On Leave"
        studentEnrollmentState == StudentEnrollmentState.Former ->
            studentData.enrollmentStatus.studentStatusLabel.ifBlank { "Former Student" }
        else -> "Not Enrolled"
    }
    val passBadgeBg = when {
        isStudentPassValid -> onHero.copy(alpha = 0.16f)
        isGraduatedAlumni -> onHero.copy(alpha = 0.22f)
        studentEnrollmentState == StudentEnrollmentState.Former ||
            studentEnrollmentState == StudentEnrollmentState.OnLeave -> onHero.copy(alpha = 0.14f)
        else -> if (dark) Color(0xFF4A3106).copy(alpha = 0.85f) else Color(0xFFFFF1D0).copy(alpha = 0.94f)
    }
    val passBadgeFg = when {
        isStudentPassValid || isGraduatedAlumni -> onHero
        studentEnrollmentState == StudentEnrollmentState.Former ||
            studentEnrollmentState == StudentEnrollmentState.OnLeave -> onHero.copy(alpha = 0.86f)
        else -> if (dark) Color(0xFFFFD584) else Color(0xFF6B4100)
    }

    KoBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TicketCutoutShape(cutoutFraction = 0.56f),
                color = colors.surfaceContainer,
                border = colors.heroBorder(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.heroGradient()),
                    ) {
                        HeroOrbits(
                            modifier = Modifier.matchParentSize(),
                            color = onHero,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!institution.iconUrl.isNullOrBlank()) {
                                    InstitutionLogoBadge(institution = institution, size = 24.dp)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (isGraduatedAlumni) {
                                        "${institutionName.uppercase()} ALUMNI PASS"
                                    } else {
                                        "${institutionName.uppercase()} CAMPUS ID"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                    color = onHero.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = passBadgeBg,
                                    contentColor = passBadgeFg,
                                ) {
                                    Text(
                                        text = passBadgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(56.dp),
                                    shape = SquircleShape,
                                    color = onHero.copy(alpha = 0.18f),
                                    contentColor = onHero,
                                ) {
                                    when {
                                        localAvatarBytes != null -> {
                                            KoPickedImagePreview(
                                                bytes = localAvatarBytes,
                                                contentDescription = "Campus ID photo",
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }

                                        !avatarUrl.isNullOrBlank() -> {
                                            KoRemotePhoto(
                                                url = avatarUrl,
                                                contentDescription = "Campus ID photo",
                                                modifier = Modifier.fillMaxSize(),
                                                fallback = {
                                                    Text(
                                                        text = account.avatarLabel(),
                                                        style = MaterialTheme.typography.titleLarge,
                                                    )
                                                },
                                            )
                                        }

                                        else -> {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = account.avatarLabel(),
                                                    style = MaterialTheme.typography.titleLarge,
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = account.name ?: "Institutional account",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = onHero,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = affiliation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = onHero.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = account.id,
                                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
                                        color = onHero,
                                    )
                                }
                            }
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(1.dp),
                    ) {
                        drawLine(
                            color = colors.outlineVariant,
                            start = Offset.Zero,
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Code128Barcode(
                                    value = account.id,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = account.id,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        letterSpacing = 2.6.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color.Black,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (!isStudentPassValid) {
                            val inactiveStatusLabel = studentData?.enrollmentStatus?.studentStatusLabel?.lowercase() ?: "former"
                            val inactiveTermLabel = studentData?.term ?: "the current term"
                            Text(
                                text = when (studentEnrollmentState) {
                                    StudentEnrollmentState.Graduated ->
                                        "Alumni ID · Present for Registrar, Library & Campus Events (non-student gate pass)."
                                    StudentEnrollmentState.Former ->
                                        "Archive ID · Campus gate pass is inactive for $inactiveStatusLabel records."
                                    StudentEnrollmentState.OnLeave ->
                                        "Pass inactive while on leave of absence for $inactiveTermLabel."
                                    StudentEnrollmentState.InProgress ->
                                        "Enrollment in progress · Gate pass activates automatically once Cashier confirms enrollment."
                                    else ->
                                        "Not enrolled for $inactiveTermLabel · Gate pass activates once enrolled."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BrightnessHigh,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isStudentPassValid -> "Brightness boosted for gate & library scanners"
                                    isGraduatedAlumni -> "Brightness boosted for Registrar & alumni check-in"
                                    else -> "Present ID number at Registrar or Cashier counter"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        platformActions.copyToClipboard("KoAkademy ID", account.id)
                        copied = true
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (copied) "Copied ID" else "Copy ID")
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
fun Code128Barcode(
    value: String,
    modifier: Modifier = Modifier,
) {
    val modules = remember(value) { encodeCode128B(value) }
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Scannable campus barcode for $value"
        },
    ) {
        if (modules.isEmpty()) return@Canvas
        val moduleWidth = size.width / modules.size
        var idx = 0
        while (idx < modules.size) {
            if (modules[idx]) {
                val startIdx = idx
                while (idx < modules.size && modules[idx]) idx++
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(startIdx * moduleWidth, 0f),
                    size = Size((idx - startIdx) * moduleWidth, size.height),
                )
            } else {
                idx++
            }
        }
    }
}

@Composable
fun rememberDeviceAuthCapability(platformActions: PlatformActions): DeviceAuthCapability {
    var capability by remember(platformActions) { mutableStateOf(platformActions.deviceAuthCapability()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, platformActions) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                capability = platformActions.deviceAuthCapability()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return capability
}

/**
 * Privacy Gate overlay shown over sensitive tabs (Grades, Tuition & Finance, Faculty Grading)
 * when the optional Biometric & device lock toggle is enabled in Security settings.
 */
@Composable
fun PrivacyGateView(
    sectionName: String,
    capability: DeviceAuthCapability,
    statusMessage: String?,
    onUnlock: () -> Unit,
    onOpenDeviceSetup: () -> Unit,
    onDisableLock: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val description = when (capability) {
        DeviceAuthCapability.BiometricAndDeviceLock ->
            "Verify with fingerprint, face unlock, or your device screen lock. Passkey & banking-style device credentials are supported."

        DeviceAuthCapability.DeviceLockOnly ->
            "Biometrics aren't set up on this device — KoAkademy will unlock using your built-in Android screen lock (PIN, pattern, or password)."

        DeviceAuthCapability.NotEnrolled ->
            "No fingerprint, passkey lock, or screen PIN is configured on this device yet. Set a device lock or turn this gate off below."
    }
    val actionLabel = when (capability) {
        DeviceAuthCapability.BiometricAndDeviceLock -> "Unlock with biometrics or PIN"
        DeviceAuthCapability.DeviceLockOnly -> "Unlock with device screen lock"
        DeviceAuthCapability.NotEnrolled -> "Set up device lock / biometrics"
    }

    Box(
        modifier = modifier.padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = SquircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (capability == DeviceAuthCapability.BiometricAndDeviceLock) {
                                Icons.Outlined.Fingerprint
                            } else {
                                Icons.Outlined.Lock
                            },
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "$sectionName is protected",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (!statusMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = if (capability == DeviceAuthCapability.NotEnrolled) onOpenDeviceSetup else onUnlock,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = if (capability == DeviceAuthCapability.BiometricAndDeviceLock) {
                            Icons.Outlined.Fingerprint
                        } else {
                            Icons.Outlined.Lock
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel, maxLines = 1)
                }
                if (onDisableLock != null) {
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onDisableLock) {
                        Text("Turn off privacy lock")
                    }
                }
            }
        }
    }
}

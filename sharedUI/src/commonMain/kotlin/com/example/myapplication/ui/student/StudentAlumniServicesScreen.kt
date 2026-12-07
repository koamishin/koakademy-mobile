package com.example.myapplication.ui.student

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.CampusEventItem
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.StudentAlumniProfile
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.AlumniEmploymentOption
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.OfficialRegistrarCredentialPresets
import com.example.myapplication.ui.RegistrarCredentialPreset
import com.example.myapplication.ui.StudentCredentialRequestItem
import com.example.myapplication.ui.StudentHelpTicket
import com.example.myapplication.ui.buildCredentialRequestTicketPayload
import com.example.myapplication.ui.cancelStudentCredentialRequest
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.createStudentHelpTicket
import com.example.myapplication.ui.fetchStudentCredentialRequests
import com.example.myapplication.ui.fetchStudentHelpTickets
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.releaseMethodApiValue
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.rsvpCampusEvent
import com.example.myapplication.ui.submitStudentCredentialRequest
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.updateStudentAlumniCareer
import kotlinx.coroutines.launch

private val CREDENTIAL_PURPOSES = listOf(
    "Employment",
    "Board Exam / Licensure",
    "Graduate Study",
    "Abroad / CHED CAV",
    "Personal Copy",
)

private val CREDENTIAL_RELEASE_METHODS = listOf(
    "Campus Pickup",
    "Authorized Representative",
    "Courier / Mail",
)

private val CREDENTIAL_COPY_OPTIONS = listOf(1, 2, 3, 5)

/**
 * Minimalist Material 3 Expressive Alumni Services hub:
 * - Official Registrar Credential Requests (routed cleanly through HelpTicket) + active request tracker
 * - Graduate Career & Tracer Profile self-update (live PATCH persistence)
 * - Campus & Alumni Events with 1-tap RSVP
 * - Registrar Documents Vault, Help Desk, and optional second-program web application link
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAlumniServicesScreen(
    account: PortalAccount,
    data: StudentPortalData,
    innerPadding: PaddingValues,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onOpenFinance: () -> Unit,
    onOpenDocuments: (() -> Unit)? = null,
    onOpenHelpDesk: (() -> Unit)? = null,
    onSilentPortalRefresh: () -> Unit = {},
    onShowSnackbar: (String) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var careerOverride by remember(data.effectiveAlumniProfile) { mutableStateOf<StudentAlumniProfile?>(null) }
    val alumni = careerOverride ?: data.effectiveAlumniProfile ?: StudentAlumniProfile()

    var activePresetId by rememberSaveable { mutableStateOf<String?>(null) }
    val activePreset = activePresetId?.let { id ->
        OfficialRegistrarCredentialPresets.firstOrNull { it.id == id }
    }
    var showCareerSheet by rememberSaveable { mutableStateOf(false) }

    var credentialRequests by remember { mutableStateOf<List<StudentCredentialRequestItem>>(emptyList()) }
    var credentialApiSupported by remember { mutableStateOf(true) }
    var detailCredentialRequest by remember { mutableStateOf<StudentCredentialRequestItem?>(null) }

    var recentTickets by remember { mutableStateOf<List<StudentHelpTicket>>(emptyList()) }
    var ticketsLoaded by remember { mutableStateOf(false) }

    // Optimistic / live RSVP overrides per event ID
    var eventRsvpOverrides by remember(data.events) { mutableStateOf<Map<Long, Pair<Boolean, Int>>>(emptyMap()) }
    var busyEventIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    LaunchedEffect(isLive, institution.serverUrl, authToken) {
        if (!isLive || authToken.isNullOrBlank()) return@LaunchedEffect
        when (val credRes = fetchStudentCredentialRequests(institution.serverUrl, authToken)) {
            is KoApiResult.Success -> {
                credentialRequests = credRes.value
                credentialApiSupported = true
            }
            is KoApiResult.Failure -> {
                if (credRes.unsupported) {
                    credentialApiSupported = false
                }
            }
        }
        when (val res = fetchStudentHelpTickets(institution.serverUrl, authToken)) {
            is KoApiResult.Success -> {
                recentTickets = res.value
                ticketsLoaded = true
            }
            is KoApiResult.Failure -> {
                ticketsLoaded = true
            }
        }
    }

    val registrarRequests = remember(recentTickets) {
        recentTickets.filter { t ->
            t.subject.contains("Registrar", ignoreCase = true) ||
                t.subject.contains("TOR", ignoreCase = true) ||
                t.subject.contains("Transcript", ignoreCase = true) ||
                t.subject.contains("Diploma", ignoreCase = true) ||
                t.subject.contains("Certificate", ignoreCase = true) ||
                t.subject.contains("Good Moral", ignoreCase = true) ||
                t.subject.contains("CAV", ignoreCase = true) ||
                t.subject.contains("Dismissal", ignoreCase = true)
        }.take(4)
    }

    val hasClearanceWarning = alumni.hasUnpaidBalance || alumni.hasActiveHolds || data.activeHolds.isNotEmpty()
    val webEnrollmentUrl = data.enrollmentStatus.period.webEnrollmentUrl?.takeIf {
        data.enrollmentStatus.period.onlineEnrollmentEnabled && it.isNotBlank()
    }

    PortalPage(innerPadding) {
        // 1. Editorial Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = alumni.yearGraduated?.let { "ALUMNI · CLASS OF $it" } ?: "ALUMNI SERVICES",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.primary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Services",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground,
            )
            Text(
                text = "Official Registrar credentials, career tracer & campus events",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        // Upfront financial / hold clearance pre-check
        if (hasClearanceWarning) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.errorContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = colors.error,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (alumni.hasUnpaidBalance) {
                                "Unpaid balance · ${alumni.unpaidBalanceFormatted ?: data.tuitionBalance}"
                            } else {
                                "Active clearance hold on record"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onSurface,
                        )
                        Text(
                            text = "Settle pending obligations in Finance so the Registrar can release official credentials.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    KoButton(
                        text = "Finance",
                        onClick = onOpenFinance,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Small,
                    )
                }
            }
        }

        // 2. Official Registrar Credentials (active requests surfaced on top when present)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (credentialRequests.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "MY CREDENTIAL REQUESTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = "${credentialRequests.size} total",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        credentialRequests.take(5).forEachIndexed { index, req ->
                            if (index > 0) {
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        detailCredentialRequest = req
                                    }
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${req.credentialShortLabel} (${req.copies} ${if (req.copies == 1) "copy" else "copies"})",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${req.referenceNumber} · ${req.createdAtLabel.substringBefore(" · ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!req.pickupInstructions.isNullOrBlank()) {
                                        Text(
                                            text = req.pickupInstructions,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                StatusPill(
                                    text = compactCredentialStatusLabel(req.status, req.statusLabel),
                                    tone = credentialStatusTone(req.status),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "OFFICIAL CREDENTIALS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.onSurfaceVariant,
                )
                if (onOpenHelpDesk != null && !credentialApiSupported && registrarRequests.isNotEmpty()) {
                    TextButton(onClick = onOpenHelpDesk) {
                        Text("Track (${registrarRequests.size})")
                    }
                }
            }

            GroupedCard {
                OfficialRegistrarCredentialPresets.forEachIndexed { idx, preset ->
                    if (idx > 0) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activePresetId = preset.id
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.primaryContainer.copy(alpha = 0.6f),
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = credentialIconFor(preset.id),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.rowTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = preset.rowSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Request ${preset.shortTitle}",
                            tint = colors.outline,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            if (credentialRequests.isEmpty() && !credentialApiSupported && registrarRequests.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "RECENT REGISTRAR REQUESTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.onSurfaceVariant,
                            )
                            if (onOpenHelpDesk != null) {
                                Text(
                                    text = "View thread",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.primary,
                                    modifier = Modifier.clickable(onClick = onOpenHelpDesk),
                                )
                            }
                        }
                        registrarRequests.forEachIndexed { index, ticket ->
                            if (index > 0) {
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = onOpenHelpDesk != null) { onOpenHelpDesk?.invoke() }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ticket.subject.removePrefix("Registrar: ").trim(),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "#${ticket.id} · ${ticket.updatedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                StatusPill(
                                    text = when (ticket.status.lowercase()) {
                                        "in_progress" -> "Processing"
                                        "resolved", "closed" -> "Ready"
                                        else -> "Submitted"
                                    },
                                    tone = when (ticket.status.lowercase()) {
                                        "resolved", "closed" -> StatusTone.Success
                                        else -> StatusTone.Primary
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Graduate Career & Tracer Card
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "CAREER & GRADUATE TRACER",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alumni.employmentStatusLabel ?: "Career status not set",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    !alumni.employerName.isNullOrBlank() && !alumni.employmentDate.isNullOrBlank() ->
                                        "${alumni.employerName} · Since ${alumni.employmentDate}"
                                    !alumni.employerName.isNullOrBlank() -> alumni.employerName.orEmpty()
                                    alumni.careerProfileComplete -> "Recorded for CHED & institutional alumni tracer"
                                    else -> "Share your post-graduation path in 30 seconds"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        KoButton(
                            text = if (alumni.careerProfileComplete) "Edit" else "Update",
                            onClick = { showCareerSheet = true },
                            variant = if (alumni.careerProfileComplete) KoButtonVariant.Tonal else KoButtonVariant.Primary,
                            size = KoButtonSize.Small,
                            leadingIcon = if (alumni.careerProfileComplete) Icons.Outlined.Edit else null,
                        )
                    }
                    if (alumni.employedByInstitution) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryContainer.copy(alpha = 0.6f),
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Text(
                                text = "Employed at ${institution.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // 4. Campus & Alumni Events
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "CAMPUS & ALUMNI EVENTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
            )
            if (data.events.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Event,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "No upcoming campus or alumni events scheduled right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    data.events.forEach { event ->
                        val override = eventRsvpOverrides[event.id]
                        val isAttending = override?.first ?: event.isAttending
                        val attendeesCount = override?.second ?: event.attendeesCount
                        val busy = event.id in busyEventIds

                        AlumniEventCard(
                            event = event,
                            isAttending = isAttending,
                            attendeesCount = attendeesCount,
                            busy = busy,
                            onToggleRsvp = {
                                if (busy) return@AlumniEventCard
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val nextAttending = !isAttending
                                val nextResponse = if (nextAttending) "attending" else "not_attending"
                                if (!isLive || authToken.isNullOrBlank()) {
                                    val delta = if (nextAttending) 1 else -1
                                    eventRsvpOverrides = eventRsvpOverrides + (event.id to (nextAttending to (attendeesCount + delta).coerceAtLeast(0)))
                                    onShowSnackbar(if (nextAttending) "RSVP saved for ${event.title}" else "RSVP removed for ${event.title}")
                                    return@AlumniEventCard
                                }
                                busyEventIds = busyEventIds + event.id
                                scope.launch {
                                    when (val res = rsvpCampusEvent(institution.serverUrl, authToken, event.id, nextResponse)) {
                                        is KoApiResult.Success -> {
                                            eventRsvpOverrides = eventRsvpOverrides + (event.id to (res.value.isAttending to res.value.attendeesCount))
                                            onShowSnackbar(res.value.message)
                                            onSilentPortalRefresh()
                                        }
                                        is KoApiResult.Failure -> {
                                            onShowSnackbar(res.message)
                                        }
                                    }
                                    busyEventIds = busyEventIds - event.id
                                }
                            },
                        )
                    }
                }
            }
        }

        // 5. Campus Offices & Secondary Links
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "MORE SERVICES",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            if (onOpenDocuments != null) {
                ServiceOfficeRow(
                    icon = Icons.Outlined.FolderShared,
                    title = "Registrar Documents Vault",
                    subtitle = "Upload valid ID, authorization letters & records",
                    onClick = onOpenDocuments,
                )
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            }
            if (onOpenHelpDesk != null) {
                ServiceOfficeRow(
                    icon = Icons.Outlined.SupportAgent,
                    title = "Student Help Desk",
                    subtitle = if (ticketsLoaded && recentTickets.isNotEmpty()) {
                        "${recentTickets.size} support ticket${if (recentTickets.size == 1) "" else "s"} · Message Registrar or Finance"
                    } else {
                        "Message Registrar, Finance, or Alumni Relations"
                    },
                    onClick = onOpenHelpDesk,
                )
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            }
            ServiceOfficeRow(
                icon = Icons.Outlined.AccountBalanceWallet,
                title = "Financial Clearance & SOAs",
                subtitle = if (alumni.hasUnpaidBalance) {
                    "Settle ${alumni.unpaidBalanceFormatted ?: data.tuitionBalance} remaining balance"
                } else {
                    "Download archived Statements of Account & eReceipts"
                },
                onClick = onOpenFinance,
            )
            if (webEnrollmentUrl != null) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                ServiceOfficeRow(
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    title = "Applying for another program?",
                    subtitle = "Start a second degree or graduate application on web",
                    onClick = {
                        if (!platformActions.openExternalUri(webEnrollmentUrl)) {
                            platformActions.openExternalAuthUrl(webEnrollmentUrl)
                        }
                    },
                )
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
        }
    }

    activePreset?.let { preset ->
        CredentialRequestComposerSheet(
            preset = preset,
            account = account,
            data = data,
            alumni = alumni,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = authToken,
            onOpenFinance = {
                activePresetId = null
                onOpenFinance()
            },
            onCredentialSubmitted = { created ->
                activePresetId = null
                credentialApiSupported = true
                credentialRequests = listOf(created) + credentialRequests.filterNot { it.id == created.id }
                onShowSnackbar("Submitted ${created.referenceNumber} · ${preset.shortTitle} sent to Registrar")
            },
            onFallbackTicketSubmitted = { ticket ->
                activePresetId = null
                credentialApiSupported = false
                recentTickets = listOf(ticket) + recentTickets.filterNot { it.id == ticket.id }
                onShowSnackbar("Submitted #${ticket.id} · ${preset.shortTitle} sent to Registrar")
            },
            onDismiss = { activePresetId = null },
        )
    }

    detailCredentialRequest?.let { selectedReq ->
        CredentialRequestDetailSheet(
            request = selectedReq,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = authToken,
            onCancelled = { cancelled ->
                credentialRequests = credentialRequests.map { item ->
                    if (item.id == cancelled.id) cancelled else item
                }
                detailCredentialRequest = null
                onShowSnackbar("Cancelled ${cancelled.referenceNumber}")
            },
            onError = { msg -> onShowSnackbar(msg) },
            onDismiss = { detailCredentialRequest = null },
        )
    }

    if (showCareerSheet) {
        AlumniCareerEditorSheet(
            alumni = alumni,
            institutionName = institution.name,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            bearerToken = authToken,
            onSaved = { updated ->
                careerOverride = updated
                showCareerSheet = false
                onShowSnackbar("Career profile saved · ${updated.employmentStatusLabel ?: "Updated"}")
                onSilentPortalRefresh()
            },
            onDismiss = { showCareerSheet = false },
        )
    }
}

private fun compactCredentialStatusLabel(status: String, fallback: String): String = when (status.lowercase()) {
    "pending" -> "Pending"
    "in_review" -> "In Review"
    "processing" -> "Processing"
    "ready_for_pickup" -> "Ready"
    "released" -> "Released"
    "rejected" -> "Declined"
    "cancelled" -> "Cancelled"
    else -> fallback
}

private fun credentialStatusTone(status: String): StatusTone = when (status.lowercase()) {
    "ready_for_pickup", "released" -> StatusTone.Success
    "rejected" -> StatusTone.Error
    "cancelled" -> StatusTone.Neutral
    "pending" -> StatusTone.Warning
    else -> StatusTone.Primary
}

private fun credentialIconFor(presetId: String): ImageVector = when (presetId) {
    "tor" -> Icons.Outlined.Description
    "diploma" -> Icons.Outlined.WorkspacePremium
    "cog" -> Icons.Outlined.School
    "good_moral" -> Icons.Outlined.VerifiedUser
    "honorable_dismissal" -> Icons.Outlined.SwapHoriz
    "cav" -> Icons.Outlined.Public
    else -> Icons.Outlined.CardMembership
}

@Composable
private fun AlumniEventCard(
    event: CampusEventItem,
    isAttending: Boolean,
    attendeesCount: Int,
    busy: Boolean,
    onToggleRsvp: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isAttending) colors.primary.copy(alpha = 0.35f) else colors.outlineVariant.copy(alpha = 0.45f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = event.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val attendeeSummary = event.maxAttendees?.let { "$attendeesCount / $it going" }
                    ?: if (attendeesCount > 0) "$attendeesCount going" else "Open"
                Text(
                    text = attendeeSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = listOf(event.dateLabel, event.timeLabel)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                KoButton(
                    text = if (busy) "Saving…" else if (isAttending) "Going" else "RSVP",
                    onClick = onToggleRsvp,
                    enabled = !busy,
                    variant = if (isAttending) KoButtonVariant.Tonal else KoButtonVariant.Primary,
                    size = KoButtonSize.Small,
                    leadingIcon = if (isAttending && !busy) Icons.Outlined.Check else null,
                )
            }
        }
    }
}

@Composable
private fun ServiceOfficeRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.outline,
            modifier = Modifier.size(18.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CredentialRequestComposerSheet(
    preset: RegistrarCredentialPreset,
    account: PortalAccount,
    data: StudentPortalData,
    alumni: StudentAlumniProfile,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onOpenFinance: () -> Unit,
    onCredentialSubmitted: (StudentCredentialRequestItem) -> Unit,
    onFallbackTicketSubmitted: (StudentHelpTicket) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var copies by remember(preset.id) { mutableIntStateOf(1) }
    var purpose by remember(preset.id) { mutableStateOf(preset.defaultPurpose) }
    var releaseMethod by remember(preset.id) { mutableStateOf(CREDENTIAL_RELEASE_METHODS.first()) }
    var notes by remember(preset.id) { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = { if (!submitting) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "OFFICIAL REGISTRAR REQUEST · ${preset.estimatedDays.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Text(
                    text = preset.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            if (alumni.hasUnpaidBalance || alumni.hasActiveHolds || data.activeHolds.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer.copy(alpha = 0.48f),
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = colors.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (alumni.hasUnpaidBalance) {
                                "Remaining balance (${alumni.unpaidBalanceFormatted ?: data.tuitionBalance}) may be required before Registrar release."
                            } else {
                                "An active hold is on your account. Coordinate with the Registrar if you already cleared it."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onOpenFinance) {
                            Text("Finance")
                        }
                    }
                }
            }

            // Copies selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Number of copies",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CREDENTIAL_COPY_OPTIONS.forEach { count ->
                        val selected = copies == count
                        SelectableChipPill(
                            label = "$count ${if (count == 1) "copy" else "copies"}",
                            selected = selected,
                            enabled = !submitting,
                            onClick = { copies = count },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Purpose selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Purpose",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CREDENTIAL_PURPOSES.forEach { option ->
                        SelectableChipPill(
                            label = option,
                            selected = purpose == option,
                            enabled = !submitting,
                            onClick = { purpose = option },
                        )
                    }
                }
            }

            // Release preference
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Release preference",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CREDENTIAL_RELEASE_METHODS.forEach { method ->
                        SelectableChipPill(
                            label = method,
                            selected = releaseMethod == method,
                            enabled = !submitting,
                            onClick = { releaseMethod = method },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = {
                    notes = it.take(500)
                    errorMessage = null
                },
                label = { Text("Notes for Registrar (optional)") },
                placeholder = { Text("e.g., Mailing address, representative name, or special seal instructions") },
                minLines = 2,
                maxLines = 4,
                enabled = !submitting,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !submitting,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = if (submitting) "Submitting…" else "Submit request",
                    onClick = {
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onCredentialSubmitted(
                                StudentCredentialRequestItem(
                                    id = (copies * 100 + preset.id.length).toLong(),
                                    referenceNumber = "CR-DEMO-000$copies",
                                    credentialType = preset.apiCredentialType,
                                    credentialLabel = preset.title,
                                    credentialShortLabel = preset.shortTitle,
                                    copies = copies,
                                    purpose = purpose.trim().ifEmpty { preset.defaultPurpose },
                                    releaseMethod = releaseMethodApiValue(releaseMethod),
                                    releaseMethodLabel = releaseMethod,
                                    status = "pending",
                                    statusLabel = "Pending Review",
                                    isOpen = true,
                                    canCancel = true,
                                    createdAtLabel = "Just now",
                                ),
                            )
                            return@KoButton
                        }
                        submitting = true
                        errorMessage = null
                        scope.launch {
                            val primary = submitStudentCredentialRequest(
                                serverUrl = serverUrl,
                                bearerToken = bearerToken,
                                credentialType = preset.apiCredentialType,
                                copies = copies,
                                purpose = purpose.trim().ifEmpty { preset.defaultPurpose },
                                releaseMethod = releaseMethodApiValue(releaseMethod),
                                studentNotes = notes.trim().takeIf { it.isNotEmpty() },
                            )
                            when (primary) {
                                is KoApiResult.Success -> onCredentialSubmitted(primary.value)
                                is KoApiResult.Failure -> {
                                    if (primary.unsupported) {
                                        val (subject, body) = buildCredentialRequestTicketPayload(
                                            preset = preset,
                                            copies = copies,
                                            purpose = purpose,
                                            releaseMethod = releaseMethod,
                                            notes = notes,
                                            studentId = account.id,
                                            program = data.program,
                                            yearGraduated = alumni.yearGraduated,
                                            hasUnpaidBalance = alumni.hasUnpaidBalance,
                                            unpaidBalanceFormatted = alumni.unpaidBalanceFormatted,
                                        )
                                        when (
                                            val fallback = createStudentHelpTicket(
                                                serverUrl = serverUrl,
                                                bearerToken = bearerToken,
                                                type = "support",
                                                priority = "medium",
                                                subject = subject,
                                                message = body,
                                            )
                                        ) {
                                            is KoApiResult.Success -> onFallbackTicketSubmitted(fallback.value)
                                            is KoApiResult.Failure -> {
                                                errorMessage = fallback.message
                                                submitting = false
                                            }
                                        }
                                    } else {
                                        errorMessage = primary.message
                                        submitting = false
                                    }
                                }
                            }
                        }
                    },
                    enabled = !submitting,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlumniCareerEditorSheet(
    alumni: StudentAlumniProfile,
    institutionName: String,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onSaved: (StudentAlumniProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var selectedOption by remember(alumni) {
        mutableStateOf(AlumniEmploymentOption.fromApiValue(alumni.employmentStatus))
    }
    var employerName by remember(alumni) { mutableStateOf(alumni.employerName.orEmpty()) }
    var employmentDate by remember(alumni) { mutableStateOf(alumni.employmentDate.orEmpty()) }
    var employedByInstitution by remember(alumni) { mutableStateOf(alumni.employedByInstitution) }
    var saving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = { if (!saving) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "GRADUATE TRACER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Career & Employment Profile",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Text(
                    text = "Keep your alma mater updated on your career milestone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Current status",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AlumniEmploymentOption.entries.forEach { option ->
                        SelectableChipPill(
                            label = option.label,
                            selected = selectedOption == option,
                            enabled = !saving,
                            onClick = {
                                selectedOption = option
                                errorMessage = null
                                if (!option.allowsInstitutionFlag) {
                                    employedByInstitution = false
                                }
                            },
                        )
                    }
                }
            }

            if (selectedOption.showsEmployer) {
                val employerLabel = when (selectedOption) {
                    AlumniEmploymentOption.FurtherStudy -> "University / Graduate School"
                    AlumniEmploymentOption.SelfEmployed -> "Business / Practice Name"
                    else -> "Employer / Organization"
                }
                OutlinedTextField(
                    value = employerName,
                    onValueChange = {
                        employerName = it.take(180)
                        errorMessage = null
                    },
                    label = { Text(employerLabel) },
                    placeholder = {
                        Text(
                            when (selectedOption) {
                                AlumniEmploymentOption.FurtherStudy -> "e.g., University of the Philippines"
                                AlumniEmploymentOption.SelfEmployed -> "e.g., Independent Software Studio"
                                else -> "e.g., Accenture Philippines"
                            },
                        )
                    },
                    singleLine = true,
                    enabled = !saving,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = employmentDate,
                    onValueChange = {
                        employmentDate = it.take(10)
                        errorMessage = null
                    },
                    label = { Text("Start date (YYYY-MM-DD, optional)") },
                    placeholder = { Text("e.g., 2025-07-01") },
                    singleLine = true,
                    enabled = !saving,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (selectedOption.allowsInstitutionFlag) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerHigh.copy(alpha = 0.6f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Employed by $institutionName",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.onSurface,
                            )
                            Text(
                                text = "Check if you currently work on campus or teach here",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = employedByInstitution,
                            onCheckedChange = { employedByInstitution = it },
                            enabled = !saving,
                        )
                    }
                }
            }

            errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !saving,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = if (saving) "Saving…" else "Save profile",
                    onClick = {
                        val cleanDate = employmentDate.trim().takeIf { it.isNotEmpty() && selectedOption.showsEmployer }
                        if (cleanDate != null && !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleanDate)) {
                            errorMessage = "Use YYYY-MM-DD format for the start date (e.g., 2025-07-01)."
                            return@KoButton
                        }
                        val cleanEmployer = employerName.trim().takeIf { it.isNotEmpty() && selectedOption.showsEmployer }
                        val instFlag = selectedOption.allowsInstitutionFlag && employedByInstitution
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onSaved(
                                alumni.copy(
                                    employmentStatus = selectedOption.apiValue,
                                    employmentStatusLabel = selectedOption.label,
                                    employerName = cleanEmployer,
                                    employmentDate = cleanDate,
                                    employedByInstitution = instFlag,
                                    careerProfileComplete = true,
                                ),
                            )
                            return@KoButton
                        }
                        saving = true
                        errorMessage = null
                        scope.launch {
                            when (
                                val res = updateStudentAlumniCareer(
                                    serverUrl = serverUrl,
                                    bearerToken = bearerToken,
                                    employmentStatus = selectedOption.apiValue,
                                    employerName = cleanEmployer,
                                    employmentDate = cleanDate,
                                    employedByInstitution = instFlag,
                                )
                            ) {
                                is KoApiResult.Success -> onSaved(res.value)
                                is KoApiResult.Failure -> {
                                    errorMessage = res.message
                                    saving = false
                                }
                            }
                        }
                    },
                    enabled = !saving,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

@Composable
private fun SelectableChipPill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        animationSpec = KoMotion.color,
        label = "alumniChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "alumniChipFg",
    )
    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = modifier
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CredentialRequestDetailSheet(
    request: StudentCredentialRequestItem,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onCancelled: (StudentCredentialRequestItem) -> Unit,
    onError: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var cancelling by remember { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = { if (!cancelling) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = request.referenceNumber,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                    ),
                    color = colors.primary,
                )
                StatusPill(
                    text = request.statusLabel,
                    tone = credentialStatusTone(request.status),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = request.credentialLabel,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Text(
                    text = "${request.copies} ${if (request.copies == 1) "copy" else "copies"} · ${request.releaseMethodLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Purpose: ${request.purpose}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Submitted: ${request.createdAtLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    request.expectedReleaseLabel?.let { release ->
                        Text(
                            text = "Expected release: $release",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.primary,
                        )
                    }
                    request.feeAmountFormatted?.let { fee ->
                        val orSuffix = request.orNumber?.let { " · OR #$it" }.orEmpty()
                        Text(
                            text = "Assessed fee: $fee$orSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = colors.onSurface,
                        )
                    }
                }
            }

            request.pickupInstructions?.let { instructions ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "PICKUP INSTRUCTIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.primary,
                        )
                        Text(
                            text = instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            request.registrarNotes?.let { notes ->
                Text(
                    text = "Registrar note: $notes",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (request.canCancel) {
                    KoButton(
                        text = if (cancelling) "Cancelling…" else "Cancel request",
                        onClick = {
                            if (!isLive || bearerToken.isNullOrBlank()) {
                                onCancelled(
                                    request.copy(
                                        status = "cancelled",
                                        statusLabel = "Cancelled",
                                        isOpen = false,
                                        canCancel = false,
                                    ),
                                )
                                return@KoButton
                            }
                            cancelling = true
                            scope.launch {
                                when (val res = cancelStudentCredentialRequest(serverUrl, bearerToken, request.id)) {
                                    is KoApiResult.Success -> onCancelled(res.value)
                                    is KoApiResult.Failure -> {
                                        cancelling = false
                                        onError(res.message)
                                    }
                                }
                            }
                        },
                        enabled = !cancelling,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                }
                KoButton(
                    text = "Close",
                    onClick = onDismiss,
                    enabled = !cancelling,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

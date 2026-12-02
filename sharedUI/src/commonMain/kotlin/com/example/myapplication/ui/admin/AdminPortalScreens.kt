package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminApprovalCategory
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.portal.AdminChartPoint
import com.example.myapplication.portal.AdminHelpTicket
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminScanTransactionType
import com.example.myapplication.portal.AdminTicketPriority
import com.example.myapplication.portal.AdminTicketReply
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanRecord
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.buildApprovalAuditCsv
import com.example.myapplication.portal.buildGateScanLogCsv
import com.example.myapplication.portal.greetingName
import com.example.myapplication.portal.parseCampusQrScan
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.PdfTableRow
import com.example.myapplication.ui.decideAdminApproval
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.replyAdminTicket
import com.example.myapplication.ui.retryAdminFailedJobs
import com.example.myapplication.ui.sendAdminBroadcast
import com.example.myapplication.ui.submitAdminIncidentReport
import com.example.myapplication.ui.toggleAdminMaintenanceMode
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.TimelineCardShape
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.updateAdminTicketStatus
import com.example.myapplication.ui.verifyStudentOnServer
import kotlinx.coroutines.launch

/**
 * TAB 1 — PULSE: Cardless, Asymmetric Editorial Material 3 Expressive Campus Command.
 * - Full-bleed sculpted tonal top stage (`bottomStart = 40.dp, bottomEnd = 14.dp`) with subtle
 *   upper-right architectural contour rings, live-morphing [MaterialShapes] status mark, bold
 *   editorial live-presence display readout, open wavy tuition gauge, and hairline-ruled KPI ledger
 * - Open-canvas morphing M3 Expressive primary action pair + edge-to-edge quick workflow ribbon
 * - Cardless 4-view Campus Analytics chapter ([AdminPulseAnalyticsDeck]) + editorial alert dispatch
 * - Deep server telemetry, user lookup, finance ledger, term switch, rooms, and voice broadcast
 *   open in focused progressive-disclosure bottom sheets
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdminOverviewScreen(
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val approvals = portalState.applyAdminApprovals(data.approvals)
    val tickets = portalState.applyAdminTicketOverrides(data.tickets)
    val pendingApprovals = approvals.count { it.status == AdminApprovalStatus.Pending }
    val openTickets = tickets.count { it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress }
    val inboxTotal = pendingApprovals + openTickets
    val urgentCount = approvals.count { it.status == AdminApprovalStatus.Pending && it.urgent } +
        tickets.count {
            (it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress) &&
                (it.priority == AdminTicketPriority.Urgent || it.priority == AdminTicketPriority.High)
        }
    val allBroadcasts = portalState.adminBroadcasts + data.recentBroadcasts

    var showServerSheet by remember { mutableStateOf(false) }
    var showUsersSheet by remember { mutableStateOf(false) }
    var usersInitialQuery by remember { mutableStateOf("") }
    var showDirectorySheet by remember { mutableStateOf(false) }
    var directoryInitialQuery by remember { mutableStateOf("") }
    var showAiSheet by remember { mutableStateOf(false) }
    var aiInitialPrompt by remember { mutableStateOf("") }
    var scannedHubTarget by remember { mutableStateOf<ResolvedScannedStudent?>(null) }
    var showBroadcastSheet by remember { mutableStateOf(false) }
    var showFinanceSheet by remember { mutableStateOf(false) }
    var showTermSheet by remember { mutableStateOf(false) }
    var showCampusSheet by remember { mutableStateOf(false) }
    var activeTermContext by remember(data.termContext) { mutableStateOf(data.termContext) }
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastBody by remember { mutableStateOf("") }
    var broadcastAudience by remember { mutableStateOf("All Students & Faculty") }
    var broadcastUrgent by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    fun launchUniversalStudentScan() {
        platformActions.scanStudentCode(
            title = "Scan Student QR / Barcode",
            subtitle = "Scan any student ID for gate, approvals, dossier, holds, or account actions",
            onScanned = { result ->
                scope.launch {
                    val resolved = resolveScannedStudent(
                        rawValue = result.rawValue,
                        formatLabel = result.formatLabel,
                        data = data,
                        institution = institution,
                        authToken = authToken,
                    )
                    if (resolved != null) {
                        scannedHubTarget = resolved
                        platformActions.performHapticFeedback(
                            when (resolved.status) {
                                GateScanStatus.Verified -> HapticPattern.Success
                                GateScanStatus.FinancialHold -> HapticPattern.Warning
                                GateScanStatus.NotFound -> HapticPattern.Error
                            },
                        )
                    } else {
                        statusBanner = "Could not extract a student ID from scanned ${result.formatLabel}."
                    }
                }
            },
            onInfo = { statusBanner = it },
        )
    }

    val effectiveFinance = data.financeSummary.copy(
        totalCollected = data.financeSummary.totalCollected + portalState.adminDeductedTotal,
        totalOutstanding = (data.financeSummary.totalOutstanding - portalState.adminDeductedTotal).coerceAtLeast(0.0),
    )
    val animatedCollectionRate by animateFloatAsState(
        targetValue = (effectiveFinance.collectionRatePercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 220f),
        label = "pulseHeroTuitionWave",
    )
    var latestAlertExpanded by remember { mutableStateOf(false) }
    var stageEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { stageEntered = true }
    val entrance by animateFloatAsState(
        targetValue = if (stageEntered) 1f else 0f,
        animationSpec = KoMotion.gentle,
        label = "pulseEditorialEntrance",
    )

    PortalPage(
        innerPadding = innerPadding,
        horizontalPadding = 0.dp,
        topPadding = 0.dp,
        verticalSpacing = 22.dp,
    ) {
        // 1. Full-Bleed Sculpted Editorial Campus Pulse Stage (cardless, asymmetric M3 Expressive)
        EditorialPulseStage(
            deskTitle = data.desk.title,
            greetingName = account.greetingName() ?: "Admin",
            failedJobs = data.serverMetrics.failedJobs,
            semesterLabel = activeTermContext.semesterLabel,
            onlineTotal = data.serverMetrics.onlineTotal,
            onlineStudents = data.serverMetrics.onlineStudents,
            onlineFaculty = data.serverMetrics.onlineFaculty,
            onlineAdmins = data.serverMetrics.onlineAdmins,
            collectionRatePercent = effectiveFinance.collectionRatePercent,
            totalCollected = effectiveFinance.totalCollected,
            animatedCollectionRate = animatedCollectionRate,
            activeStudents = data.activeStudents,
            activeClasses = data.activeClasses,
            inboxTotal = inboxTotal,
            urgentCount = urgentCount,
            entranceProgress = entrance,
            onOpenServer = { showServerSheet = true },
            onOpenTerm = { showTermSheet = true },
            onOpenFinance = { showFinanceSheet = true },
            onOpenStudents = {
                portalState.adminSelectedRecordCategory = AdminRecordCategory.Students
                onOpenTab(PortalTab.AdminRecords)
            },
            onOpenClasses = {
                portalState.adminSelectedRecordCategory = AdminRecordCategory.Classes
                onOpenTab(PortalTab.AdminRecords)
            },
            onOpenInbox = { onOpenTab(PortalTab.AdminApprovals) },
        )

        AnimatedVisibility(
            visible = statusBanner != null,
            enter = fadeIn() + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
            exit = fadeOut() + shrinkVertically(),
        ) {
            statusBanner?.let { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryContainer.copy(alpha = 0.65f))
                        .clickable { statusBanner = null }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Text(
                        text = note,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Dismiss status",
                        tint = colors.onPrimaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // 2. Open-Canvas Executive Actions (morphing M3 Expressive buttons + edge-to-edge workflow ribbon)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = entrance
                    translationY = (1f - entrance) * 14f
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Scan ID",
                    leadingIcon = Icons.Outlined.QrCodeScanner,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                    onClick = ::launchUniversalStudentScan,
                )
                KoButton(
                    text = "Find Records",
                    leadingIcon = Icons.Outlined.Search,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        portalState.adminSelectedRecordCategory = AdminRecordCategory.Students
                        onOpenTab(PortalTab.AdminRecords)
                    },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoMorphChip(
                    label = "Timetable",
                    icon = Icons.Outlined.Schedule,
                    selected = false,
                    onClick = {
                        portalState.adminScheduleDayFilter = "All"
                        onOpenTab(PortalTab.AdminSchedules)
                    },
                )
                KoMorphChip(
                    label = "Finance",
                    icon = Icons.Outlined.Payments,
                    count = effectiveFinance.openTuitionRequests.takeIf { it > 0 },
                    selected = false,
                    onClick = { showFinanceSheet = true },
                )
                KoMorphChip(
                    label = "Broadcast",
                    icon = Icons.Outlined.Campaign,
                    selected = false,
                    onClick = { showBroadcastSheet = true },
                )
                KoMorphChip(
                    label = "Campus AI",
                    icon = Icons.Outlined.AutoAwesome,
                    selected = false,
                    onClick = {
                        aiInitialPrompt = ""
                        showAiSheet = true
                    },
                )
                KoMorphChip(
                    label = "Classes",
                    icon = Icons.Outlined.Class,
                    selected = false,
                    onClick = {
                        portalState.adminSelectedRecordCategory = AdminRecordCategory.Classes
                        onOpenTab(PortalTab.AdminRecords)
                    },
                )
                KoMorphChip(
                    label = "Rooms",
                    icon = Icons.Outlined.MeetingRoom,
                    selected = false,
                    onClick = { showCampusSheet = true },
                )
            }
        }

        // 3. Cardless Open-Canvas Campus Analytics Chapter (Finance · Programs · Campus · Traffic)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            AdminPulseAnalyticsDeck(
                analytics = data.analytics,
                finance = effectiveFinance,
                activitySeries = data.activitySeries,
                activeStudents = data.activeStudents,
                onOpenFinance = { showFinanceSheet = true },
                onOpenServerDetails = { showServerSheet = true },
                onOpenRecordCategory = { category ->
                    portalState.adminSelectedRecordCategory = category
                    onOpenTab(PortalTab.AdminRecords)
                },
                onOpenScheduleDay = { day ->
                    portalState.adminScheduleDayFilter = day
                    onOpenTab(PortalTab.AdminSchedules)
                },
            )
        }

        // 3. Platform Popularity & Live Presence (Mobile vs. Web)
        AdminPlatformAdoptionCard(
            metrics = data.serverMetrics,
            usage7d = data.platformUsage7d,
            usage30d = data.platformUsage30d,
        )

        // 4. Cardless Editorial Latest Campus Alert (left accent rule + spring expand)
        allBroadcasts.firstOrNull()?.let { latest ->
            EditorialLatestAlertStrip(
                alert = latest,
                expanded = latestAlertExpanded,
                onToggleExpand = { latestAlertExpanded = !latestAlertExpanded },
                onComposeBroadcast = { showBroadcastSheet = true },
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }

    // Progressive Disclosure Sheet 1: Full Server Stats & 7-Day Interactive Bar Chart
    if (showServerSheet) {
        KoBottomSheet(
            onDismissRequest = { showServerSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Server & Campus Activity",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminActivityBarChartCard(series = data.activitySeries)
                AdminServerTelemetryCard(
                    metrics = data.serverMetrics,
                    suspendedUsers = data.suspendedUsers,
                    onRetryFailedJobs = if (isLive) {
                        {
                            scope.launch {
                                retryAdminFailedJobs(institution.serverUrl, authToken.orEmpty())
                                    .onSuccess { msg -> statusBanner = msg; showServerSheet = false }
                                    .onFailure { err -> statusBanner = "Retry failed: ${err.message}"; showServerSheet = false }
                            }
                        }
                    } else {
                        null
                    },
                )
                AdminAuditLogCard(logs = data.auditLogs)
            }
        }
    }

    // Progressive Disclosure Sheet 2: Instant People Search & User Management
    if (showUsersSheet) {
        KoBottomSheet(
            onDismissRequest = { showUsersSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "People & Accounts",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminUsersSection(
                    users = data.managedUsers,
                    institution = institution,
                    authToken = authToken,
                    portalState = portalState,
                    offlineRoster = data.offlineRoster,
                    initialQuery = usersInitialQuery,
                )
            }
        }
    }

    // Progressive Disclosure Sheet 2b: Student Dossier & Holds (launched from Universal Camera Scan)
    if (showDirectorySheet) {
        KoBottomSheet(
            onDismissRequest = { showDirectorySheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Students & Classes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminStudentsAndClassesSection(
                    offlineRoster = data.offlineRoster,
                    institution = institution,
                    authToken = authToken,
                    initialStudentQuery = directoryInitialQuery,
                )
            }
        }
    }

    // Progressive Disclosure Sheet 2c: Campus AI Assistant (launched from Universal Camera Scan)
    if (showAiSheet) {
        KoBottomSheet(
            onDismissRequest = { showAiSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Campus AI Assistant",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminAiAssistantSection(
                    data = data,
                    institution = institution,
                    authToken = authToken,
                    initialPrompt = aiInitialPrompt,
                )
            }
        }
    }

    // Universal Camera QR / Barcode Scan Transaction Router Sheet
    scannedHubTarget?.let { scanned ->
        val pendingMatches = approvals.count { it.status == AdminApprovalStatus.Pending && scanned.matchesApproval(it) } +
            tickets.count { (it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress) && scanned.matchesTicket(it) }
        AdminUniversalScanHubSheet(
            scanned = scanned,
            selectedCheckpoint = portalState.adminActiveCheckpoint,
            pendingInboxMatches = pendingMatches,
            onSelectCheckpoint = { portalState.adminActiveCheckpoint = it },
            onLogCheckpointScan = { checkpoint ->
                val record = GateScanRecord(
                    id = "SCAN-${100 + portalState.adminGateScans.size}",
                    studentId = scanned.studentId,
                    studentName = scanned.fullName,
                    program = scanned.program,
                    gateLabel = checkpoint.gateLabel,
                    status = scanned.status,
                    note = "${scanned.note} (${scanned.formatLabel})",
                    timestamp = "Just now",
                    syncedToServer = scanned.syncedToServer,
                )
                portalState.addGateScan(record)
                platformActions.performHapticFeedback(HapticPattern.Success)
                statusBanner = "Logged ${scanned.fullName} at ${checkpoint.gateLabel}."
            },
            onOpenInbox = {
                portalState.adminScannedStudentFilter = scanned
                scannedHubTarget = null
                onOpenTab(PortalTab.AdminApprovals)
            },
            onOpenDossier = {
                directoryInitialQuery = scanned.dossierQuery
                scannedHubTarget = null
                showDirectorySheet = true
            },
            onOpenAccount = {
                usersInitialQuery = scanned.userSearchQuery
                scannedHubTarget = null
                showUsersSheet = true
            },
            onOpenAi = {
                aiInitialPrompt = "Check tuition, clearance, and holds for ${scanned.badgeTitle}"
                scannedHubTarget = null
                showAiSheet = true
            },
            onScanNext = {
                scannedHubTarget = null
                launchUniversalStudentScan()
            },
            onDismiss = { scannedHubTarget = null },
        )
    }

    // Progressive Disclosure Sheet 3: 1-Tap Voice Broadcast
    if (showBroadcastSheet) {
        KoBottomSheet(
            onDismissRequest = { showBroadcastSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Send Campus Alert", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(44.dp)) {
                        IconButton(
                            onClick = {
                                platformActions.captureVoiceInput(
                                    prompt = "Speak your campus alert",
                                    onResult = { spoken ->
                                        broadcastBody = if (broadcastBody.isBlank()) spoken else "$broadcastBody $spoken"
                                        if (broadcastTitle.isBlank()) broadcastTitle = spoken.split(' ').take(5).joinToString(" ")
                                        platformActions.performHapticFeedback(HapticPattern.Tick)
                                    },
                                    onError = { msg -> statusBanner = msg },
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Dictate alert", tint = colors.onPrimaryContainer)
                        }
                    }
                }
                val audiences = listOf("All Students & Faculty", "Students Only", "Faculty Only")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(audiences) { aud ->
                        KoMorphChip(
                            label = aud,
                            selected = broadcastAudience == aud,
                            onClick = { broadcastAudience = aud },
                        )
                    }
                }
                KoTextField(
                    value = broadcastTitle,
                    onValueChange = { broadcastTitle = it },
                    label = "Headline",
                    placeholder = "Campus Advisory",
                    singleLine = true,
                )
                KoTextField(
                    value = broadcastBody,
                    onValueChange = { broadcastBody = it },
                    label = "Message (or tap Mic to speak)",
                    placeholder = "Type or dictate announcement…",
                    singleLine = false,
                    minLines = 3,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mark as urgent", style = MaterialTheme.typography.bodyMedium)
                    KoSwitch(checked = broadcastUrgent, onCheckedChange = { broadcastUrgent = it })
                }
                KoButton(
                    text = "Send Alert Now",
                    onClick = {
                        val title = broadcastTitle.trim().ifEmpty { "Campus Advisory" }
                        val body = broadcastBody.trim()
                        if (body.isEmpty()) return@KoButton
                        val audience = broadcastAudience
                        val urgent = broadcastUrgent
                        val localFallback = AdminBroadcastItem(
                            id = "BC-${910 + portalState.adminBroadcasts.size}",
                            title = title,
                            message = body,
                            audience = audience,
                            urgent = urgent,
                            sentAt = "Just now",
                        )
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        broadcastTitle = ""
                        broadcastBody = ""
                        broadcastUrgent = false
                        showBroadcastSheet = false

                        if (isLive) {
                            scope.launch {
                                sendAdminBroadcast(institution.serverUrl, authToken.orEmpty(), title, body, audience, urgent)
                                    .onSuccess { created ->
                                        portalState.addAdminBroadcast(created)
                                        statusBanner = "Published campus alert: ${created.title}"
                                    }
                                    .onFailure { err ->
                                        portalState.addAdminBroadcast(localFallback)
                                        statusBanner = "Saved locally (server: ${err.message})"
                                    }
                            }
                        } else {
                            portalState.addAdminBroadcast(localFallback)
                            platformActions.sendSampleReminder(
                                title = "${if (urgent) "[URGENT] " else ""}$title",
                                body = "$audience: $body",
                                channelId = "ko_announcements",
                                onStatus = { statusBanner = it },
                            )
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Send,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Progressive Disclosure Sheet 4: Expressive Finance Pulse
    if (showFinanceSheet) {
        val pendingTuitionApprovals = approvals.filter {
            it.status == AdminApprovalStatus.Pending && it.tuitionRequest != null
        }
        val deducted = portalState.adminDeductedTotal
        val adjustedFinance = data.financeSummary.copy(
            totalCollected = data.financeSummary.totalCollected + deducted,
            totalOutstanding = (data.financeSummary.totalOutstanding - deducted).coerceAtLeast(0.0),
            openTuitionRequests = pendingTuitionApprovals.size.takeIf { it > 0 } ?: data.financeSummary.openTuitionRequests,
        )
        KoBottomSheet(
            onDismissRequest = { showFinanceSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Finance Pulse",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminFinanceExpressiveSection(
                    finance = adjustedFinance,
                    pendingTuitionRequests = pendingTuitionApprovals,
                    onReviewTuitionRequest = {
                        showFinanceSheet = false
                        onOpenTab(PortalTab.AdminApprovals)
                    },
                )
            }
        }
    }

    // Progressive Disclosure Sheet 5: Expressive Academic Term Switcher
    if (showTermSheet) {
        KoBottomSheet(
            onDismissRequest = { showTermSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Active Academic Term",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminTermSwitcherSection(
                    currentTerm = activeTermContext,
                    institution = institution,
                    authToken = authToken,
                    onTermSwitched = { sem, label ->
                        activeTermContext = activeTermContext.copy(semester = sem, semesterLabel = label)
                        statusBanner = "Active term switched to $label."
                    },
                )
            }
        }
    }

    // Progressive Disclosure Sheet 6: Expressive Campus Rooms & Upcoming Events
    if (showCampusSheet) {
        KoBottomSheet(
            onDismissRequest = { showCampusSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Campus Rooms & Events",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminRoomsAndEventsSection(
                    rooms = data.rooms,
                    events = data.upcomingEvents,
                    institution = institution,
                    authToken = authToken,
                )
            }
        }
    }
}

@Composable
private fun HeroSimpleStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun SimpleActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.96f)
    Surface(
        modifier = modifier
            .height(126.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(28.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = if (highlighted) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (highlighted) colors.onPrimaryContainer else colors.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = SquircleShape,
                color = if (highlighted) colors.primary.copy(alpha = 0.16f) else colors.surfaceContainerHigh,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (highlighted) colors.onPrimaryContainer else colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlighted) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SimpleSparklineCard(
    series: List<AdminChartPoint>,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val peak = series.maxByOrNull { it.value } ?: series.first()
    val maxVal = (series.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "THIS WEEK'S ACTIVITY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${peak.value} peak active on ${peak.label}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = "Details →",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            val lineColor = colors.primary
            val fillTop = colors.primary.copy(alpha = 0.22f)
            val fillBottom = colors.primary.copy(alpha = 0.0f)

            Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                if (series.size < 2) return@Canvas
                val stepX = size.width / (series.size - 1)
                val linePath = Path()
                val fillPath = Path()
                series.forEachIndexed { idx, p ->
                    val x = idx * stepX
                    val y = size.height - (p.value.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f) * (size.height - 10.dp.toPx()) - 4.dp.toPx()
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (idx == series.lastIndex) {
                        fillPath.lineTo(x, size.height)
                        fillPath.close()
                    }
                }
                drawPath(fillPath, Brush.verticalGradient(listOf(fillTop, fillBottom)))
                drawPath(linePath, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

private sealed interface UnifiedInboxItem {
    val key: String
    val urgent: Boolean
    val tag: String
    val title: String
    val who: String
    val summary: String
    val time: String

    data class Approval(val item: AdminApprovalItem) : UnifiedInboxItem {
        override val key: String = "A:${item.id}"
        override val urgent: Boolean = item.urgent
        override val tag: String = item.category.label.uppercase()
        override val title: String = item.title
        override val who: String = "${item.studentName} · ${item.studentId}"
        override val summary: String = item.detail
        override val time: String = item.submittedAt
    }

    data class Ticket(val item: AdminHelpTicket) : UnifiedInboxItem {
        override val key: String = "T:${item.id}"
        override val urgent: Boolean = item.priority == AdminTicketPriority.Urgent || item.priority == AdminTicketPriority.High
        override val tag: String = "TICKET #${item.id}"
        override val title: String = item.subject
        override val who: String = item.reporterName
        override val summary: String = item.message
        override val time: String = item.createdAt
    }
}

/**
 * TAB 2 — UNIFIED DECISION INBOX:
 * Zero sub-tabs, zero filter walls! Merges Approvals and Help Tickets into ONE calm,
 * priority-sorted queue. Shows ONE featured "Up Next" focus card with 2 unmistakable buttons,
 * plus a compact "Coming Up" list below.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminApprovalsScreen(
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val approvals = portalState.applyAdminApprovals(data.approvals)
    val tickets = portalState.applyAdminTicketOverrides(data.tickets)
    val scannedFilter = portalState.adminScannedStudentFilter

    val allPendingItems: List<UnifiedInboxItem> = (
        approvals.filter { it.status == AdminApprovalStatus.Pending }.map { UnifiedInboxItem.Approval(it) } +
            tickets.filter { it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress }.map { UnifiedInboxItem.Ticket(it) }
        ).sortedByDescending { it.urgent }

    var inboxFilter by remember { mutableStateOf("all") }

    val categoryFilteredItems: List<UnifiedInboxItem> = when (inboxFilter) {
        "finance" -> allPendingItems.filter { it is UnifiedInboxItem.Approval && it.item.category == AdminApprovalCategory.Finance }
        "docs" -> allPendingItems.filter { it is UnifiedInboxItem.Approval && it.item.category == AdminApprovalCategory.Document }
        "admissions" -> allPendingItems.filter {
            it is UnifiedInboxItem.Approval &&
                (it.item.category == AdminApprovalCategory.Enrollment || it.item.category == AdminApprovalCategory.Clearance)
        }
        "tickets" -> allPendingItems.filterIsInstance<UnifiedInboxItem.Ticket>()
        else -> allPendingItems
    }

    val pendingItems: List<UnifiedInboxItem> = if (scannedFilter == null) {
        categoryFilteredItems
    } else {
        categoryFilteredItems.filter { entry ->
            when (entry) {
                is UnifiedInboxItem.Approval -> scannedFilter.matchesApproval(entry.item)
                is UnifiedInboxItem.Ticket -> scannedFilter.matchesTicket(entry.item)
            }
        }
    }

    val totalItems = (approvals.size + tickets.size).coerceAtLeast(1)
    val handledCount = (totalItems - allPendingItems.size).coerceAtLeast(0)

    var focusedKey by remember { mutableStateOf<String?>(null) }
    var requireBiometric by remember { mutableStateOf(true) }
    var feedback by remember { mutableStateOf<String?>(null) }

    fun scanStudentForInbox() {
        platformActions.scanStudentCode(
            title = "Scan Student for Inbox",
            subtitle = "Pull up a student's pending approvals, holds, or support tickets",
            onScanned = { result ->
                scope.launch {
                    val resolved = resolveScannedStudent(
                        rawValue = result.rawValue,
                        formatLabel = result.formatLabel,
                        data = data,
                        institution = institution,
                        authToken = authToken,
                    )
                    if (resolved != null) {
                        portalState.adminScannedStudentFilter = resolved
                        focusedKey = null
                        val matches = allPendingItems.count { entry ->
                            when (entry) {
                                is UnifiedInboxItem.Approval -> resolved.matchesApproval(entry.item)
                                is UnifiedInboxItem.Ticket -> resolved.matchesTicket(entry.item)
                            }
                        }
                        platformActions.performHapticFeedback(
                            if (matches > 0) HapticPattern.Success else HapticPattern.Tick,
                        )
                        feedback = if (matches > 0) {
                            "Showing $matches pending item${if (matches == 1) "" else "s"} for ${resolved.badgeTitle} (${result.formatLabel})."
                        } else {
                            "No pending approvals or tickets for ${resolved.badgeTitle} (${result.formatLabel})."
                        }
                    } else {
                        feedback = "Could not parse student ID from scanned ${result.formatLabel}."
                    }
                }
            },
            onInfo = { feedback = it },
        )
    }

    var returnTarget by remember { mutableStateOf<AdminApprovalItem?>(null) }
    var returnNote by remember { mutableStateOf("") }
    var tuitionReviewTarget by remember { mutableStateOf<AdminApprovalItem?>(null) }
    var replyTargetId by remember { mutableStateOf<String?>(null) }
    var replyDraft by remember { mutableStateOf("") }
    var showAllTicketsSheet by remember { mutableStateOf(false) }

    fun submitApprovalDecision(
        item: AdminApprovalItem,
        status: AdminApprovalStatus,
        biometric: Boolean,
        note: String?,
        approvedAmount: Double? = null,
        paymentMethod: String? = null,
        referenceNumber: String? = null,
    ) {
        portalState.updateAdminApproval(item.id, status, biometric, note)
        if (status == AdminApprovalStatus.Approved && approvedAmount != null && approvedAmount > 0.0) {
            portalState.adminDeductedTotal += approvedAmount
        }
        platformActions.performHapticFeedback(
            if (status == AdminApprovalStatus.Approved) HapticPattern.Success else HapticPattern.Tick,
        )
        focusedKey = null
        val apiDecision = if (status == AdminApprovalStatus.Approved) "approved" else "returned"
        if (isLive) {
            scope.launch {
                decideAdminApproval(
                    serverUrl = institution.serverUrl,
                    token = authToken.orEmpty(),
                    approvalId = item.id,
                    decision = apiDecision,
                    note = note,
                    approvedAmount = approvedAmount,
                    paymentMethod = paymentMethod,
                    referenceNumber = referenceNumber,
                )
                    .onSuccess { msg -> feedback = msg }
                    .onFailure { err -> feedback = "Saved locally (server: ${err.message})" }
            }
        } else {
            feedback = if (status == AdminApprovalStatus.Approved && approvedAmount != null && approvedAmount > 0.0) {
                val meta = item.tuitionRequest
                val newBal = meta?.balanceBefore?.let { (it - approvedAmount).coerceAtLeast(0.0) }
                if (newBal != null) {
                    "Approved & deducted ${formatTuitionAmount(approvedAmount)} from ${item.studentName}'s tuition. New balance: ${formatTuitionAmount(newBal)}."
                } else {
                    "Approved & deducted ${formatTuitionAmount(approvedAmount)} for ${item.studentName}."
                }
            } else if (status == AdminApprovalStatus.Approved) {
                "Approved ${item.studentName}'s request."
            } else {
                "Returned ${item.id}."
            }
        }
    }

    val activeItem = pendingItems.firstOrNull { it.key == focusedKey } ?: pendingItems.firstOrNull()
    val remainingItems = pendingItems.filter { it.key != activeItem?.key }

    PortalPage(innerPadding = innerPadding) {
        // 1. Calm Progress Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (pendingItems.isEmpty()) "All caught up!" else "${pendingItems.size} to handle",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$handledCount of $totalItems completed today",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (scannedFilter != null) colors.secondaryContainer else colors.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { scanStudentForInbox() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = "Scan student QR or barcode",
                            modifier = Modifier.size(16.dp),
                            tint = if (scannedFilter != null) colors.onSecondaryContainer else colors.primary,
                        )
                        Text(
                            text = "Scan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (scannedFilter != null) colors.onSecondaryContainer else colors.onSurface,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (requireBiometric) colors.primaryContainer else colors.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { requireBiometric = !requireBiometric },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (requireBiometric) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        )
                        Text(
                            text = if (requireBiometric) "Bio ON" else "Bio OFF",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (requireBiometric) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        KoProgressTrack(
            progress = (handledCount.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f),
            height = 8.dp,
            trackColor = colors.surfaceContainerHighest,
        )

        // Morphing Queue Category Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val financeCnt = allPendingItems.count { it is UnifiedInboxItem.Approval && it.item.category == AdminApprovalCategory.Finance }
            val docsCnt = allPendingItems.count { it is UnifiedInboxItem.Approval && it.item.category == AdminApprovalCategory.Document }
            val admCnt = allPendingItems.count {
                it is UnifiedInboxItem.Approval &&
                    (it.item.category == AdminApprovalCategory.Enrollment || it.item.category == AdminApprovalCategory.Clearance)
            }
            val ticketCnt = allPendingItems.count { it is UnifiedInboxItem.Ticket }
            listOf(
                Triple("all", "All", allPendingItems.size),
                Triple("finance", "Finance", financeCnt),
                Triple("docs", "Docs", docsCnt),
                Triple("admissions", "Admissions", admCnt),
                Triple("tickets", "Tickets", ticketCnt),
            ).forEach { (key, label, count) ->
                KoMorphChip(
                    label = if (count > 0) "$label · $count" else label,
                    selected = inboxFilter == key,
                    onClick = {
                        inboxFilter = key
                        focusedKey = null
                    },
                )
            }
        }

        scannedFilter?.let { scanned ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Column {
                            Text(
                                text = "FILTERED BY SCANNED STUDENT · ${scanned.formatLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = scanned.badgeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            portalState.adminScannedStudentFilter = null
                            focusedKey = null
                        },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear student filter", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        feedback?.let { msg ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.primaryContainer,
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        // 2. Featured "UP NEXT" Focus Card (or Celebratory Empty State)
        if (activeItem == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = SoftStarburstShape(lobes = 10),
                        color = colors.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(32.dp))
                        }
                    }
                    Text(
                        text = if (scannedFilter != null) "All Clear for ${scannedFilter.fullName}" else "Inbox Zero!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (scannedFilter != null) {
                            "No pending approvals or open support tickets matched ${scannedFilter.badgeTitle}."
                        } else {
                            "Every approval and campus support ticket has been handled."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (scannedFilter != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { scanStudentForInbox() },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scan Next")
                            }
                            OutlinedButton(
                                onClick = {
                                    portalState.adminScannedStudentFilter = null
                                    focusedKey = null
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Show All")
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                shape = NotchShape,
                color = colors.surfaceContainerLow,
                border = if (activeItem.urgent) BorderStroke(1.5.dp, colors.error.copy(alpha = 0.4f)) else null,
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (activeItem.urgent) colors.errorContainer else colors.primaryContainer,
                        ) {
                            Text(
                                text = "${if (activeItem.urgent) "URGENT · " else "UP NEXT · "}${activeItem.tag}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (activeItem.urgent) colors.onErrorContainer else colors.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Text(
                            text = activeItem.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = activeItem.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = activeItem.who,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.primary,
                    )
                    if (activeItem.summary.isNotBlank()) {
                        Text(
                            text = activeItem.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    when (activeItem) {
                        is UnifiedInboxItem.Approval -> {
                            val tuitionMeta = activeItem.item.tuitionRequest
                            if (tuitionMeta != null) {
                                AdminTuitionDeductionPreviewStrip(meta = tuitionMeta)
                                Spacer(Modifier.height(2.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        val item = activeItem.item
                                        if (item.tuitionRequest != null) {
                                            tuitionReviewTarget = item
                                        } else if (requireBiometric) {
                                            platformActions.authenticateWithPasskeyOrDeviceLock(
                                                title = "Approve ${item.id}",
                                                subtitle = "${item.title} · ${item.studentName}",
                                                onSuccess = {
                                                    submitApprovalDecision(item, AdminApprovalStatus.Approved, true, null)
                                                },
                                                onError = { err -> feedback = err },
                                            )
                                        } else {
                                            submitApprovalDecision(item, AdminApprovalStatus.Approved, false, null)
                                        }
                                    },
                                    modifier = Modifier.weight(1.35f).height(48.dp),
                                ) {
                                    Icon(
                                        imageVector = when {
                                            tuitionMeta != null -> Icons.Outlined.Payments
                                            requireBiometric -> Icons.Outlined.Fingerprint
                                            else -> Icons.Outlined.CheckCircle
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (tuitionMeta != null) "Review & Deduct" else "Approve")
                                }
                                OutlinedButton(
                                    onClick = {
                                        returnTarget = activeItem.item
                                        returnNote = ""
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                                    modifier = Modifier.weight(0.95f).height(48.dp),
                                ) {
                                    Text("Return")
                                }
                            }
                        }
                        is UnifiedInboxItem.Ticket -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        replyTargetId = activeItem.item.id
                                        replyDraft = ""
                                    },
                                    modifier = Modifier.weight(1.3f).height(48.dp),
                                ) {
                                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Quick Reply")
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val t = activeItem.item
                                        portalState.setAdminTicketStatus(t.id, AdminTicketStatus.Resolved)
                                        platformActions.performHapticFeedback(HapticPattern.Success)
                                        focusedKey = null
                                        if (isLive) {
                                            scope.launch {
                                                updateAdminTicketStatus(institution.serverUrl, authToken.orEmpty(), t.id, AdminTicketStatus.Resolved.apiValue)
                                                    .onSuccess { feedback = "Ticket #${t.id} resolved." }
                                                    .onFailure { feedback = "Resolved locally." }
                                            }
                                        } else {
                                            feedback = "Ticket #${t.id} resolved."
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Text("Resolve")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Compact "Coming Up" List — tap any item to pull it into focus
        if (remainingItems.isNotEmpty()) {
            Text(
                text = "COMING UP (${remainingItems.size})",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                color = colors.primary,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column {
                    remainingItems.forEachIndexed { idx, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { focusedKey = entry.key }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.urgent) colors.error else colors.primary.copy(alpha = 0.45f)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${entry.who} · ${entry.tag}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val tuitionAmt = (entry as? UnifiedInboxItem.Approval)?.item?.tuitionRequest?.amount
                            Column(horizontalAlignment = Alignment.End) {
                                if (tuitionAmt != null) {
                                    Text(
                                        text = "−${formatTuitionAmount(tuitionAmt)}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.primary,
                                    )
                                }
                                Text(
                                    text = entry.time,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        if (idx < remainingItems.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = { showAllTicketsSheet = true },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("All Tickets (${tickets.size})")
            }
            OutlinedButton(
                onClick = {
                    platformActions.exportCsv(
                        fileName = "koakademy-approval-audit.csv",
                        csvContent = buildApprovalAuditCsv(approvals),
                        shareTitle = "${institution.name} Admin Audit Log",
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Audit CSV")
            }
        }
    }

    tuitionReviewTarget?.let { target ->
        val meta = target.tuitionRequest
        if (meta != null) {
            AdminTuitionDeductionSheet(
                item = target,
                meta = meta,
                requireBiometric = requireBiometric,
                onApproveAndDeduct = { approvedAmount, paymentMethod, referenceNumber, note ->
                    if (requireBiometric) {
                        platformActions.authenticateWithPasskeyOrDeviceLock(
                            title = "Approve & Deduct ${formatTuitionAmount(approvedAmount)}",
                            subtitle = "${target.studentName} · ${target.id}",
                            onSuccess = {
                                tuitionReviewTarget = null
                                submitApprovalDecision(
                                    item = target,
                                    status = AdminApprovalStatus.Approved,
                                    biometric = true,
                                    note = note,
                                    approvedAmount = approvedAmount,
                                    paymentMethod = paymentMethod,
                                    referenceNumber = referenceNumber,
                                )
                            },
                            onError = { err -> feedback = err },
                        )
                    } else {
                        tuitionReviewTarget = null
                        submitApprovalDecision(
                            item = target,
                            status = AdminApprovalStatus.Approved,
                            biometric = false,
                            note = note,
                            approvedAmount = approvedAmount,
                            paymentMethod = paymentMethod,
                            referenceNumber = referenceNumber,
                        )
                    }
                },
                onReturn = { reason ->
                    tuitionReviewTarget = null
                    submitApprovalDecision(
                        item = target,
                        status = AdminApprovalStatus.Returned,
                        biometric = false,
                        note = reason,
                    )
                },
                onDismiss = { tuitionReviewTarget = null },
            )
        }
    }

    if (showAllTicketsSheet) {
        KoBottomSheet(
            onDismissRequest = { showAllTicketsSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Help Desk Tickets",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminTicketsSection(
                    account = account,
                    tickets = data.tickets,
                    institution = institution,
                    authToken = authToken,
                    portalState = portalState,
                    offlineRoster = data.offlineRoster,
                    initialQuery = scannedFilter?.userSearchQuery.orEmpty(),
                )
            }
        }
    }

    // Bottom Sheet — Return Approval with Optional Voice Note
    returnTarget?.let { item ->
        KoBottomSheet(
            onDismissRequest = { returnTarget = null },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Return ${item.studentName}'s request", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoTextField(
                        value = returnNote,
                        onValueChange = { returnNote = it },
                        label = "Reason (or tap Mic)",
                        placeholder = "Explain what needs revision…",
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(48.dp)) {
                        IconButton(
                            onClick = {
                                platformActions.captureVoiceInput(
                                    prompt = "Speak return reason",
                                    onResult = { returnNote = it },
                                    onError = { feedback = it },
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Dictate reason", tint = colors.onPrimaryContainer)
                        }
                    }
                }
                KoButton(
                    text = "Confirm Return",
                    onClick = {
                        submitApprovalDecision(item, AdminApprovalStatus.Returned, false, returnNote.trim().ifEmpty { null })
                        returnTarget = null
                    },
                    variant = KoButtonVariant.Danger,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Bottom Sheet — Quick Voice Reply for Support Ticket
    val replyTicket = replyTargetId?.let { id -> tickets.firstOrNull { it.id == id } }
    if (replyTicket != null) {
        KoBottomSheet(
            onDismissRequest = { replyTargetId = null },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Reply to ${replyTicket.reporterName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(replyTicket.subject, style = MaterialTheme.typography.titleSmall, color = colors.primary)
                Text(replyTicket.message, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                if (replyTicket.replies.isNotEmpty()) {
                    HorizontalDivider()
                    replyTicket.replies.forEach { r ->
                        Text("${r.author}: ${r.message}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        label = "Your reply (or tap Mic)",
                        placeholder = "Write a response…",
                        singleLine = false,
                        maxLines = 4,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(48.dp)) {
                        IconButton(
                            onClick = {
                                platformActions.captureVoiceInput(
                                    prompt = "Speak your reply",
                                    onResult = { spoken -> replyDraft = if (replyDraft.isBlank()) spoken else "$replyDraft $spoken" },
                                    onError = { feedback = it },
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Dictate reply", tint = colors.onPrimaryContainer)
                        }
                    }
                }
                KoButton(
                    text = "Send Reply",
                    onClick = {
                        val clean = replyDraft.trim()
                        if (clean.isEmpty()) return@KoButton
                        portalState.addAdminTicketReply(
                            replyTicket.id,
                            AdminTicketReply("R-${replyTicket.replies.size + 10}", account.name ?: "Admin", clean, "Just now"),
                        )
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        replyDraft = ""
                        replyTargetId = null
                        if (isLive) {
                            scope.launch {
                                replyAdminTicket(institution.serverUrl, authToken.orEmpty(), replyTicket.id, clean)
                                    .onSuccess { feedback = "Reply sent to ${replyTicket.reporterName}." }
                                    .onFailure { feedback = "Saved reply locally." }
                            }
                        } else {
                            feedback = "Reply sent to ${replyTicket.reporterName}."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Send,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * TAB 3 — TOOLS: 4 simple mobile-only tools with zero inline form clutter:
 * 1) Gate ID Scanner + Flashlight + Perforated Pass
 * 2) 4 Campus Feature Switches
 * 3) Snap Photo Inspection / Daily PDF / Share School QR
 * 4) One-Tap Office Calls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOpsScreen(
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val heroFg = colors.onHero()
    val connectLink = "koakademy://connect?server=${institution.serverUrl.ifBlank { "https://portal.school.edu" }}"

    val activeCheckpoint = portalState.adminActiveCheckpoint
    var torchEnabled by remember { mutableStateOf(false) }
    var latestScan by remember { mutableStateOf(portalState.adminGateScans.firstOrNull()) }
    var latestResolved by remember { mutableStateOf<ResolvedScannedStudent?>(null) }
    var scannedHubTarget by remember { mutableStateOf<ResolvedScannedStudent?>(null) }
    var showManualScanSheet by remember { mutableStateOf(false) }
    var scanIdInput by remember { mutableStateOf("") }
    var scanEmailInput by remember { mutableStateOf("") }
    var showIncidentSheet by remember { mutableStateOf(false) }
    var showDirectorySheet by remember { mutableStateOf(false) }
    var directoryInitialQuery by remember { mutableStateOf("") }
    var showUsersSheet by remember { mutableStateOf(false) }
    var usersInitialQuery by remember { mutableStateOf("") }
    var showAiSheet by remember { mutableStateOf(false) }
    var aiInitialPrompt by remember { mutableStateOf("") }
    var showGradeReleaseSheet by remember { mutableStateOf(false) }
    var incidentLoc by remember { mutableStateOf("") }
    var incidentStudentTag by remember { mutableStateOf<String?>(null) }
    var incidentNotes by remember { mutableStateOf("") }
    var incidentPhoto by remember { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf<String?>(null) }

    DisposableEffect(platformActions) {
        onDispose { if (torchEnabled) platformActions.toggleFlashlight(false) }
    }

    fun runVerify(
        rawId: String,
        explicitEmail: String = "",
        formatLabel: String = "QR / Barcode",
        checkpoint: AdminScanTransactionType = portalState.adminActiveCheckpoint,
    ) {
        scope.launch {
            val resolved = resolveScannedStudent(
                rawValue = rawId,
                formatLabel = formatLabel,
                explicitEmail = explicitEmail,
                data = data,
                institution = institution,
                authToken = authToken,
            ) ?: return@launch

            val record = GateScanRecord(
                id = "SCAN-${100 + portalState.adminGateScans.size}",
                studentId = resolved.studentId,
                studentName = resolved.fullName,
                program = resolved.program,
                gateLabel = checkpoint.gateLabel,
                status = resolved.status,
                note = "${resolved.note} · $formatLabel",
                timestamp = "Just now",
                syncedToServer = resolved.syncedToServer,
            )
            portalState.addGateScan(record)
            latestScan = record
            latestResolved = resolved
            platformActions.performHapticFeedback(
                when (record.status) {
                    GateScanStatus.Verified -> HapticPattern.Success
                    GateScanStatus.FinancialHold -> HapticPattern.Warning
                    GateScanStatus.NotFound -> HapticPattern.Error
                },
            )
        }
    }

    fun launchCameraScanForCheckpoint() {
        val cp = portalState.adminActiveCheckpoint
        platformActions.scanStudentCode(
            title = "Scan ID · ${cp.shortLabel}",
            subtitle = cp.scanSubtitle,
            onScanned = { result -> runVerify(result.rawValue, formatLabel = result.formatLabel, checkpoint = cp) },
            onInfo = { statusNote = it },
        )
    }

    PortalPage(innerPadding = innerPadding) {
        // 1. Simple Gate ID Scanner Hero
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(36.dp),
            color = Color.Transparent,
            border = colors.heroBorder(),
        ) {
            Box(modifier = Modifier.fillMaxWidth().background(colors.heroGradient())) {
                HeroOrbits(modifier = Modifier.matchParentSize(), color = heroFg)
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("CAMPUS CAMERA SCANNER", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp), color = heroFg.copy(alpha = 0.85f))
                            Text("Scan Student ID", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = heroFg)
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (torchEnabled) Color(0xFFFDE68A) else heroFg.copy(alpha = 0.18f),
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable {
                                torchEnabled = platformActions.toggleFlashlight(!torchEnabled) { statusNote = it }
                            },
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                                    contentDescription = "Flashlight",
                                    tint = if (torchEnabled) Color(0xFF1C1917) else heroFg,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(if (torchEnabled) "ON" else "Light", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (torchEnabled) Color(0xFF1C1917) else heroFg)
                            }
                        }
                    }

                    // Selectable Campus Transaction / Checkpoint Mode
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AdminScanTransactionType.entries) { checkpoint ->
                            val selected = activeCheckpoint == checkpoint
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) heroFg else heroFg.copy(alpha = 0.16f),
                                contentColor = if (selected) colors.primary else heroFg,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        portalState.adminActiveCheckpoint = checkpoint
                                        platformActions.performHapticFeedback(HapticPattern.Tick)
                                    },
                            ) {
                                Text(
                                    text = checkpoint.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Button(
                        onClick = ::launchCameraScanForCheckpoint,
                        colors = ButtonDefaults.buttonColors(containerColor = heroFg, contentColor = colors.primary),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Scan QR / Barcode · ${activeCheckpoint.shortLabel}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = heroFg.copy(alpha = 0.18f),
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).clickable { showManualScanSheet = true },
                        ) {
                            Row(modifier = Modifier.padding(vertical = 9.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Keyboard, contentDescription = null, tint = heroFg, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Type ID", style = MaterialTheme.typography.labelMedium, color = heroFg)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = heroFg.copy(alpha = 0.18f),
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).clickable { runVerify("2024-00123", "ada.santos@school.edu") },
                        ) {
                            Row(modifier = Modifier.padding(vertical = 9.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = heroFg, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Sample Scan", style = MaterialTheme.typography.labelMedium, color = heroFg)
                            }
                        }
                    }
                }
            }
        }

        // Perforated Verification Pass (appears right after a scan!)
        latestScan?.let { scan ->
            val (bg, fg, icon) = when (scan.status) {
                GateScanStatus.Verified -> Triple(colors.primaryContainer, colors.onPrimaryContainer, Icons.Outlined.VerifiedUser)
                GateScanStatus.FinancialHold -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, Icons.Outlined.WarningAmber)
                GateScanStatus.NotFound -> Triple(colors.errorContainer, colors.onErrorContainer, Icons.Outlined.ErrorOutline)
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TicketCutoutShape(cutoutFraction = 0.66f, cornerRadius = 26.dp, notchRadius = 9.dp),
                color = bg,
                contentColor = fg,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${scan.status.label.uppercase()} · ${scan.gateLabel.uppercase()}",
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(scan.studentName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text("${scan.studentId} · ${scan.program}", style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(shape = SoftStarburstShape(10), color = fg.copy(alpha = 0.14f), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = fg) }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                        drawLine(fg.copy(alpha = 0.25f), Offset.Zero, Offset(size.width, 0f), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(scan.note, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                        if (portalState.adminGateScans.isNotEmpty()) {
                            Text(
                                text = "Export CSV (${portalState.adminGateScans.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    platformActions.exportCsv("koakademy-gate-scans.csv", buildGateScanLogCsv(portalState.adminGateScans), "${institution.name} Gate Log")
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val effectiveResolved = latestResolved?.takeIf { it.studentId == scan.studentId }
                        ?: ResolvedScannedStudent(
                            studentId = scan.studentId,
                            fullName = scan.studentName,
                            email = data.offlineRoster.firstOrNull { it.studentId.equals(scan.studentId, true) }?.email.orEmpty(),
                            program = scan.program,
                            status = scan.status,
                            note = scan.note,
                            syncedToServer = scan.syncedToServer,
                        )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = fg.copy(alpha = 0.14f),
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable {
                                    directoryInitialQuery = effectiveResolved.dossierQuery
                                    showDirectorySheet = true
                                },
                            ) {
                                Text("Dossier & Hold", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = fg.copy(alpha = 0.14f),
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable {
                                    portalState.adminScannedStudentFilter = effectiveResolved
                                    onOpenTab(PortalTab.AdminApprovals)
                                },
                            ) {
                                Text("Inbox", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = fg.copy(alpha = 0.14f),
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable {
                                    usersInitialQuery = effectiveResolved.userSearchQuery
                                    showUsersSheet = true
                                },
                            ) {
                                Text("Account", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = fg.copy(alpha = 0.14f),
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable {
                                    scannedHubTarget = effectiveResolved
                                },
                            ) {
                                Text("All Actions", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }
        }

        statusNote?.let { msg ->
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = colors.primaryContainer) {
                Text(msg, style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer, modifier = Modifier.padding(14.dp))
            }
        }

        // 2. Quick Maintenance Switch + Campus Feature Toggles
        var maintenanceEnabled by remember(data.termContext.maintenanceMode) { mutableStateOf(data.termContext.maintenanceMode) }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = if (maintenanceEnabled) colors.errorContainer else colors.surfaceContainerLow,
            contentColor = if (maintenanceEnabled) colors.onErrorContainer else colors.onSurface,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Portal Maintenance Mode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (maintenanceEnabled) "Student & Faculty portal access paused" else "All campus portals accepting logins",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (maintenanceEnabled) colors.onErrorContainer.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(10.dp))
                KoSwitch(
                    checked = maintenanceEnabled,
                    onCheckedChange = { enabled ->
                        maintenanceEnabled = enabled
                        platformActions.performHapticFeedback(HapticPattern.Tick)
                        if (!authToken.isNullOrBlank()) {
                            scope.launch {
                                toggleAdminMaintenanceMode(institution.serverUrl, authToken, enabled)
                                    .onSuccess { statusNote = if (it) "Portal maintenance mode enabled." else "Portal maintenance mode disabled." }
                                    .onFailure {
                                        maintenanceEnabled = !enabled
                                        statusNote = it.message
                                    }
                            }
                        } else {
                            statusNote = if (enabled) "Portal maintenance mode enabled (preview)." else "Portal maintenance mode disabled."
                        }
                    },
                )
            }
        }

        AdminFeatureTogglesCard(
            toggles = data.featureToggles,
            institution = institution,
            authToken = authToken,
            portalState = portalState,
        )

        // 3. Field Camera, Daily PDF & Share Onboarding Link (3 crisp 1-tap rows)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainerLow,
        ) {
            Column {
                SimpleToolRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Ask Campus AI Assistant",
                    subtitle = "Voice, camera scan, or text briefing",
                    onClick = {
                        aiInitialPrompt = ""
                        showAiSheet = true
                    },
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SimpleToolRow(
                    icon = Icons.Outlined.Grading,
                    title = "Grade Release Publishing",
                    subtitle = "Check class grade readiness & publish with biometrics",
                    onClick = { showGradeReleaseSheet = true },
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SimpleToolRow(
                    icon = Icons.Outlined.School,
                    title = "Students & Classes Directory",
                    subtitle = "Scan or search dossiers, place holds & check capacity",
                    onClick = {
                        directoryInitialQuery = ""
                        showDirectorySheet = true
                    },
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SimpleToolRow(
                    icon = Icons.Outlined.PhotoCamera,
                    title = "Snap & Report Issue",
                    subtitle = if (portalState.adminIncidents.isEmpty()) "Camera photo + voice note" else "${portalState.adminIncidents.size} logged today",
                    onClick = { showIncidentSheet = true },
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SimpleToolRow(
                    icon = Icons.Outlined.PictureAsPdf,
                    title = "Export Daily Briefing PDF",
                    subtitle = "Share campus summary to Viber or Email",
                    onClick = {
                        platformActions.exportAndSharePdf(
                            PdfDocumentSpec(
                                fileName = "koakademy-campus-briefing.pdf",
                                shareTitle = "${institution.name} Daily Briefing",
                                eyebrow = "${institution.name.uppercase()} · DAILY BRIEFING",
                                title = "Campus Operations Snapshot",
                                subtitle = "${data.office} · ${data.term}",
                                metaLeftLabel = "Administrator",
                                metaLeftValue = account.name ?: account.id,
                                metaRightLabel = "Online Now",
                                metaRightValue = "${data.serverMetrics.onlineTotal} active",
                                highlightLabel = "Tuition Collected",
                                highlightValue = "${data.collectionRatePercent}%",
                                columnLeftTitle = "Metric",
                                columnMiddleTitle = "Detail",
                                columnRightTitle = "Value",
                                rows = listOf(
                                    PdfTableRow("Active Students", "${data.activeClasses} classes", "${data.activeStudents}"),
                                    PdfTableRow("Online Now", "Students · Faculty · Admins", "${data.serverMetrics.onlineTotal}"),
                                    PdfTableRow("Gate Scans Today", "${portalState.adminGateScans.size} on this phone", "${data.gateCheckInsToday + portalState.adminGateScans.size}"),
                                ),
                                footerNote = "Generated on mobile via KoAkademy Admin.",
                            ),
                        )
                        platformActions.performHapticFeedback(HapticPattern.Success)
                    },
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SimpleToolRow(
                    icon = Icons.Outlined.Share,
                    title = "Share School QR Connect Link",
                    subtitle = "Help students connect to ${institution.name}",
                    onClick = {
                        platformActions.shareText(
                            title = "Connect to ${institution.name}",
                            body = "Open KoAkademy Mobile and tap this link to connect:\n$connectLink",
                        )
                    },
                )
            }
        }

        // 4. Call Key Offices
        Text(
            text = "CALL KEY OFFICES",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
            color = colors.primary,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainerLow,
        ) {
            Column {
                data.keyContacts.forEachIndexed { idx, contact ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(contact.role, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (contact.phone.isNotBlank()) {
                                Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(38.dp)) {
                                    IconButton(onClick = { platformActions.openDialer(contact.phone) }) {
                                        Icon(Icons.Outlined.Phone, contentDescription = "Call ${contact.name}", tint = colors.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (contact.email.isNotBlank()) {
                                Surface(shape = SquircleShape, color = colors.surfaceContainerHigh, modifier = Modifier.size(38.dp)) {
                                    IconButton(onClick = { platformActions.openEmail(contact.email, subject = "[${institution.shortCode} Admin]") }) {
                                        Icon(Icons.Outlined.Email, contentDescription = "Email ${contact.name}", tint = colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    if (idx < data.keyContacts.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }

    if (showManualScanSheet) {
        KoBottomSheet(onDismissRequest = { showManualScanSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Verify Student by ID", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                KoTextField(
                    value = scanIdInput,
                    onValueChange = { scanIdInput = it },
                    label = "Student ID",
                    placeholder = "2024-00123",
                    singleLine = true,
                    tabularFigures = true,
                )
                KoTextField(
                    value = scanEmailInput,
                    onValueChange = { scanEmailInput = it },
                    label = "Email (optional)",
                    placeholder = "student@school.edu.ph",
                    singleLine = true,
                )
                KoButton(
                    text = "Verify Now",
                    onClick = {
                        runVerify(scanIdInput, scanEmailInput)
                        showManualScanSheet = false
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Search,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showIncidentSheet) {
        KoBottomSheet(onDismissRequest = { showIncidentSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Report Campus Issue", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    AdminScanIconButton(
                        contentDescription = "Scan student QR or barcode to tag incident report",
                        onClick = {
                            platformActions.scanStudentCode(
                                title = "Tag Student to Incident",
                                subtitle = "Scan student QR or barcode to attach their ID to this report",
                                onScanned = { result ->
                                    scope.launch {
                                        val resolved = resolveScannedStudent(
                                            rawValue = result.rawValue,
                                            formatLabel = result.formatLabel,
                                            data = data,
                                            institution = institution,
                                            authToken = authToken,
                                        )
                                        val tag = resolved?.badgeTitle ?: result.rawValue.trim()
                                        incidentStudentTag = tag
                                        platformActions.performHapticFeedback(HapticPattern.Success)
                                    }
                                },
                                onInfo = { statusNote = it },
                            )
                        },
                    )
                }
                incidentStudentTag?.let { tagged ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Tagged student: $tagged",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            IconButton(
                                onClick = { incidentStudentTag = null },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove student tag", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                KoTextField(
                    value = incidentLoc,
                    onValueChange = { incidentLoc = it },
                    label = "Where?",
                    placeholder = "Science Wing 302",
                    singleLine = true,
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(
                        value = incidentNotes,
                        onValueChange = { incidentNotes = it },
                        label = "What happened? (or tap Mic)",
                        placeholder = "Describe the issue…",
                        singleLine = false,
                        minLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(48.dp)) {
                        IconButton(onClick = {
                            platformActions.captureVoiceInput("Describe the issue", { spoken -> incidentNotes = if (incidentNotes.isBlank()) spoken else "$incidentNotes $spoken" }, { statusNote = it })
                        }) { Icon(Icons.Outlined.Mic, contentDescription = "Dictate", tint = colors.onPrimaryContainer) }
                    }
                }
                incidentPhoto?.let { Text("Photo attached: ${it.substringAfterLast('/').substringAfterLast('\\')}", style = MaterialTheme.typography.labelSmall, color = colors.primary) }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KoButton(
                        text = if (incidentPhoto != null) "Retake" else "Snap Photo",
                        onClick = {
                            platformActions.capturePhotoEvidence(
                                onCaptured = { path -> incidentPhoto = path; platformActions.performHapticFeedback(HapticPattern.Success) },
                                onError = { statusNote = it },
                            )
                        },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.PhotoCamera,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Save Report",
                        onClick = {
                            if (incidentNotes.isBlank()) return@KoButton
                            val loc = incidentLoc.trim().ifEmpty { "Campus" }
                            val notesClean = buildString {
                                incidentStudentTag?.takeIf { it.isNotBlank() }?.let { append("[Student: $it] ") }
                                append(incidentNotes.trim())
                            }
                            val photoCopy = incidentPhoto
                            val localFallback = FieldIncidentReport("INC-${200 + portalState.adminIncidents.size}", loc, "Field", notesClean, photoCopy, "Just now")
                            platformActions.performHapticFeedback(HapticPattern.Success)
                            incidentLoc = ""
                            incidentStudentTag = null
                            incidentNotes = ""
                            incidentPhoto = null
                            showIncidentSheet = false

                            val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
                            if (isLive) {
                                scope.launch {
                                    submitAdminIncidentReport(institution.serverUrl, authToken.orEmpty(), loc, notesClean, "Field Inspection")
                                        .onSuccess { saved ->
                                            portalState.addAdminIncident(saved.copy(photoPath = photoCopy))
                                            statusNote = "Synced report ${saved.id} to Help Desk."
                                        }
                                        .onFailure { err ->
                                            portalState.addAdminIncident(localFallback)
                                            statusNote = "Saved locally (server: ${err.message})"
                                        }
                                }
                            } else {
                                portalState.addAdminIncident(localFallback)
                                statusNote = "Logged report at $loc"
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (portalState.adminIncidents.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "LOGGED TODAY (${portalState.adminIncidents.size})",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    portalState.adminIncidents.take(5).forEach { inc ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerHigh,
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(inc.location, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(inc.timestamp, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                                Text(inc.notes, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDirectorySheet) {
        KoBottomSheet(onDismissRequest = { showDirectorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Students & Classes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminStudentsAndClassesSection(
                    offlineRoster = data.offlineRoster,
                    institution = institution,
                    authToken = authToken,
                    initialStudentQuery = directoryInitialQuery,
                )
            }
        }
    }

    if (showUsersSheet) {
        KoBottomSheet(onDismissRequest = { showUsersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "People & Accounts",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminUsersSection(
                    users = data.managedUsers,
                    institution = institution,
                    authToken = authToken,
                    portalState = portalState,
                    offlineRoster = data.offlineRoster,
                    initialQuery = usersInitialQuery,
                )
            }
        }
    }

    if (showAiSheet) {
        KoBottomSheet(onDismissRequest = { showAiSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Campus AI Assistant",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminAiAssistantSection(
                    data = data,
                    institution = institution,
                    authToken = authToken,
                    initialPrompt = aiInitialPrompt,
                )
            }
        }
    }

    scannedHubTarget?.let { scanned ->
        val pendingMatches = portalState.applyAdminApprovals(data.approvals)
            .count { it.status == AdminApprovalStatus.Pending && scanned.matchesApproval(it) } +
            portalState.applyAdminTicketOverrides(data.tickets)
                .count { (it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress) && scanned.matchesTicket(it) }
        AdminUniversalScanHubSheet(
            scanned = scanned,
            selectedCheckpoint = portalState.adminActiveCheckpoint,
            pendingInboxMatches = pendingMatches,
            onSelectCheckpoint = { portalState.adminActiveCheckpoint = it },
            onLogCheckpointScan = { checkpoint ->
                val record = GateScanRecord(
                    id = "SCAN-${100 + portalState.adminGateScans.size}",
                    studentId = scanned.studentId,
                    studentName = scanned.fullName,
                    program = scanned.program,
                    gateLabel = checkpoint.gateLabel,
                    status = scanned.status,
                    note = "${scanned.note} · ${scanned.formatLabel}",
                    timestamp = "Just now",
                    syncedToServer = scanned.syncedToServer,
                )
                portalState.addGateScan(record)
                latestScan = record
                platformActions.performHapticFeedback(HapticPattern.Success)
                statusNote = "Logged ${scanned.fullName} at ${checkpoint.gateLabel}."
            },
            onOpenInbox = {
                portalState.adminScannedStudentFilter = scanned
                scannedHubTarget = null
                onOpenTab(PortalTab.AdminApprovals)
            },
            onOpenDossier = {
                directoryInitialQuery = scanned.dossierQuery
                scannedHubTarget = null
                showDirectorySheet = true
            },
            onOpenAccount = {
                usersInitialQuery = scanned.userSearchQuery
                scannedHubTarget = null
                showUsersSheet = true
            },
            onOpenIncident = {
                incidentStudentTag = scanned.badgeTitle
                scannedHubTarget = null
                showIncidentSheet = true
            },
            onScanNext = {
                scannedHubTarget = null
                launchCameraScanForCheckpoint()
            },
            onDismiss = { scannedHubTarget = null },
        )
    }

    if (showGradeReleaseSheet) {
        KoBottomSheet(onDismissRequest = { showGradeReleaseSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Grade Releases",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AdminGradeReleasesSection(
                    institution = institution,
                    authToken = authToken,
                )
            }
        }
    }
}

@Composable
private fun SimpleToolRow(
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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant)
    }
}

/**
 * Full-bleed asymmetric Material 3 Expressive editorial stage for the Admin Pulse screen.
 * Mirrors the Login Screen's sculpted tonal contour (`bottomStart = 40.dp, bottomEnd = 14.dp`),
 * upper-right architectural rings, live-morphing [MaterialShapes] status mark, editorial display
 * readout, open wavy tuition gauge, and hairline-ruled KPI ledger.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialPulseStage(
    deskTitle: String,
    greetingName: String,
    failedJobs: Int,
    semesterLabel: String,
    onlineTotal: Int,
    onlineStudents: Int,
    onlineFaculty: Int,
    onlineAdmins: Int,
    collectionRatePercent: Int,
    totalCollected: Double,
    animatedCollectionRate: Float,
    activeStudents: Int,
    activeClasses: Int,
    inboxTotal: Int,
    urgentCount: Int,
    entranceProgress: Float,
    onOpenServer: () -> Unit,
    onOpenTerm: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenInbox: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val hasAlerts = failedJobs > 0

    val statusBg by animateColorAsState(
        targetValue = if (hasAlerts) colors.errorContainer else colors.primaryContainer,
        animationSpec = KoMotion.color,
        label = "pulseStatusBg",
    )
    val statusFg by animateColorAsState(
        targetValue = if (hasAlerts) colors.onErrorContainer else colors.onPrimaryContainer,
        animationSpec = KoMotion.color,
        label = "pulseStatusFg",
    )
    val statusAccent by animateColorAsState(
        targetValue = if (hasAlerts) colors.error else colors.primary,
        animationSpec = KoMotion.color,
        label = "pulseStatusAccent",
    )

    val statusInteraction = remember { MutableInteractionSource() }
    val statusScale = pressScale(statusInteraction, 0.96f)
    val termInteraction = remember { MutableInteractionSource() }
    val termScale = pressScale(termInteraction, 0.95f)
    val financeInteraction = remember { MutableInteractionSource() }
    val financeScale = pressScale(financeInteraction, 0.985f)

    val stageShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 40.dp,
        bottomEnd = 14.dp,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = stageShape,
        color = colors.surfaceContainerLow,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle architectural contour geometry anchored to the upper-right corner
            Canvas(modifier = Modifier.matchParentSize()) {
                val dark = colors.isDarkSurface()
                val ringColor = colors.outlineVariant.copy(alpha = if (dark) 0.16f else 0.34f)
                val accentColor = colors.primary.copy(alpha = if (dark) 0.08f else 0.055f)
                val anchor = Offset(size.width * 0.94f, size.height * 0.22f)
                drawCircle(
                    color = accentColor,
                    radius = size.width * 0.36f,
                    center = anchor,
                )
                drawCircle(
                    color = ringColor,
                    radius = size.width * 0.44f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = ringColor.copy(alpha = ringColor.alpha * 0.65f),
                    radius = size.width * 0.24f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.16f else 0.28f),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 18.dp, bottom = 22.dp)
                        .graphicsLayer {
                            alpha = entranceProgress
                            translationY = (1f - entranceProgress) * 14f
                        },
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // Row 1: Inline MaterialShapes status token + eyebrow (left) & Term switcher pill (right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = statusScale
                                    scaleY = statusScale
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = statusInteraction,
                                    indication = null,
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenServer()
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AnimatedContent(
                                targetState = hasAlerts,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(initialScale = 0.82f)) togetherWith
                                        (fadeOut() + scaleOut(targetScale = 0.82f))
                                },
                                label = "pulseStatusToken",
                            ) { alerting ->
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = if (alerting) {
                                        MaterialShapes.Burst.toShape()
                                    } else {
                                        MaterialShapes.SoftBurst.toShape()
                                    },
                                    color = statusBg,
                                    contentColor = statusFg,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (alerting) {
                                                Icons.Outlined.WarningAmber
                                            } else {
                                                Icons.Outlined.VerifiedUser
                                            },
                                            contentDescription = "Server health details",
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = if (hasAlerts) "$failedJobs ALERTS" else "CAMPUS HEALTHY",
                                transitionSpec = {
                                    (fadeIn() + slideInVertically { it / 3 }) togetherWith
                                        (fadeOut() + slideOutVertically { -it / 3 })
                                },
                                label = "pulseStatusEyebrow",
                            ) { label ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 1.4.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = statusAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = statusAccent.copy(alpha = 0.72f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Surface(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = termScale
                                    scaleY = termScale
                                }
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = termInteraction,
                                    indication = null,
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenTerm()
                                },
                            shape = CircleShape,
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = "Switch academic term",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = semesterLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Row 2: Editorial Live-Presence Display Readout
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "$deskTitle · Hi, $greetingName",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = formatEditorialCount(onlineTotal),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                            Row(
                                modifier = Modifier.padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (hasAlerts) colors.error else Color(0xFF16A34A)),
                                )
                                Text(
                                    text = "online now",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        Text(
                            text = "${formatEditorialCount(onlineStudents)} students · ${formatEditorialCount(onlineFaculty)} faculty · ${formatEditorialCount(onlineAdmins)} staff",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                        )
                    }

                    // Row 3: Open-Canvas M3 Expressive Wavy Term Collection Bar (no nested card)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = financeScale
                                scaleY = financeScale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = financeInteraction,
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenFinance()
                            }
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TERM TUITION COLLECTED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "$collectionRatePercent% · ${formatCompactCurrency(totalCollected)}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.primary,
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = "Open Finance Pulse",
                                    tint = colors.primary.copy(alpha = 0.72f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        LinearWavyProgressIndicator(
                            progress = { animatedCollectionRate },
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.primary,
                            trackColor = colors.surfaceContainerHighest,
                        )
                    }

                    // Row 4: Hairline-Ruled 3-Column Editorial KPI Ledger (zero nested boxes)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EditorialPulseKpiColumn(
                                value = formatEditorialCount(activeStudents),
                                label = "STUDENTS",
                                onClick = onOpenStudents,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(colors.outlineVariant.copy(alpha = 0.5f)),
                            )
                            EditorialPulseKpiColumn(
                                value = formatEditorialCount(activeClasses),
                                label = "CLASSES",
                                onClick = onOpenClasses,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(colors.outlineVariant.copy(alpha = 0.5f)),
                            )
                            EditorialPulseKpiColumn(
                                value = formatEditorialCount(inboxTotal),
                                label = if (urgentCount > 0) "INBOX · $urgentCount!" else "INBOX",
                                accent = urgentCount > 0,
                                onClick = onOpenInbox,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialPulseKpiColumn(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.95f)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (accent) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (accent) colors.primary else colors.onSurface,
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (accent) colors.primary.copy(alpha = 0.88f) else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EditorialLatestAlertStrip(
    alert: AdminBroadcastItem,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onComposeBroadcast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val accentColor = if (alert.urgent) colors.error else colors.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f))
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleExpand()
                }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(accentColor),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (alert.urgent) "URGENT CAMPUS ALERT" else "LATEST CAMPUS ALERT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = accentColor,
                    )
                    Text(
                        text = alert.sentAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )

                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = if (expanded) 8 else 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (expanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Audience · ${alert.audience}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "New alert →",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onComposeBroadcast()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun formatEditorialCount(value: Int): String {
    val neg = value < 0
    val digits = kotlin.math.abs(value).toString()
    if (digits.length <= 3) return value.toString()
    val grouped = buildString {
        digits.forEachIndexed { idx, ch ->
            if (idx > 0 && (digits.length - idx) % 3 == 0) append(',')
            append(ch)
        }
    }
    return if (neg) "-$grouped" else grouped
}

/** Kept for backwards-compatibility if referenced directly by PortalTab.AdminScanner. */
@Composable
fun AdminScannerScreen(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
) {
    AdminOpsScreen(
        account = PortalAccount("admin", "Admin", com.example.myapplication.portal.PortalRole.Admin, data.office),
        data = data,
        institution = institution,
        authToken = authToken,
        portalState = portalState,
        innerPadding = innerPadding,
    )
}

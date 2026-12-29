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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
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
import androidx.compose.material.icons.outlined.NotificationsActive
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
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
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
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminPresenceRefreshPayload
import com.example.myapplication.portal.AdminScanTransactionType
import com.example.myapplication.portal.AdminTicketPriority
import com.example.myapplication.portal.AdminTicketReply
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanRecord
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.buildApprovalAuditCsv
import com.example.myapplication.portal.buildGateScanLogCsv
import com.example.myapplication.portal.greetingName
import com.example.myapplication.portal.parseCampusQrScan
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.PdfTableRow
import com.example.myapplication.ui.batchDecideAdminApprovals
import com.example.myapplication.ui.currentIsoUtcTimestamp
import com.example.myapplication.ui.decideAdminApproval
import com.example.myapplication.ui.fetchAdminApprovalsPage
import com.example.myapplication.ui.fetchAdminPresence
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.generateKoClientUuid
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.recordGateScanOnServer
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
import kotlinx.coroutines.delay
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
    onOpenPushStudio: (initialCategory: String?) -> Unit = {},
    onOpenTuitionQueue: () -> Unit = {},
    onOpenTransactions: (initialMode: String?) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val canScanGate = data.hasPermission(AdminPermission.GATE_VERIFICATION)
    val canSchedules = data.hasAnyPermission(AdminPermission.MANAGE_SCHEDULES, AdminPermission.MANAGE_CLASSES)
    val canTuitionQueue = data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)
    val canFinance = data.hasAnyPermission(AdminPermission.VIEW_FINANCE, AdminPermission.MANAGE_TUITION_REQUESTS, AdminPermission.RECORD_PAYMENTS)
    val canPush = data.hasPermission(AdminPermission.SEND_PUSH_NOTIFICATIONS)
    val canCampusAi = data.hasPermission(AdminPermission.USE_CAMPUS_AI)
    val canClasses = data.hasPermission(AdminPermission.MANAGE_CLASSES)
    val canRooms = data.hasAnyPermission(AdminPermission.MANAGE_ROOMS, AdminPermission.MANAGE_EVENTS)
    val canTerm = data.hasPermission(AdminPermission.MANAGE_ACADEMIC_TERM)
    val canServer = data.hasAnyPermission(
        AdminPermission.MANAGE_SYSTEM_OPERATIONS,
        AdminPermission.VIEW_AUDIT_LOGS,
        AdminPermission.RETRY_FAILED_JOBS,
    )
    val canRetryJobs = data.hasPermission(AdminPermission.RETRY_FAILED_JOBS)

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
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var presenceOverride by remember(data) { mutableStateOf<AdminPresenceRefreshPayload?>(null) }
    var refreshingPresence by remember { mutableStateOf(false) }
    var presenceFreshness by remember(data) { mutableStateOf("Live") }

    val activeLivePresence = presenceOverride?.livePresence ?: data.livePresence
    val activeUsage7d = presenceOverride?.platformUsage7d ?: data.platformUsage7d
    val activeUsage30d = presenceOverride?.platformUsage30d ?: data.platformUsage30d
    val activeServerMetrics = remember(data.serverMetrics, presenceOverride) {
        val lp = presenceOverride?.livePresence ?: return@remember data.serverMetrics
        data.serverMetrics.copy(
            onlineTotal = lp.onlineTotal,
            onlineWeb = lp.onlineWeb,
            onlineMobile = lp.onlineMobile,
            onlineBoth = lp.onlineBoth,
            onlineStudents = lp.onlineStudents,
            onlineFaculty = lp.onlineFaculty,
            onlineAdmins = lp.onlineAdmins,
        )
    }

    fun refreshLivePresence(silent: Boolean = false) {
        if (!isLive) {
            if (!silent) {
                presenceFreshness = "Updated just now"
            }
            return
        }
        val token = authToken?.takeIf { it.isNotBlank() } ?: return
        if (refreshingPresence) return
        scope.launch {
            if (!silent) refreshingPresence = true
            fetchAdminPresence(institution.serverUrl, token)
                .onSuccess { fresh ->
                    presenceOverride = fresh
                    presenceFreshness = "Updated just now"
                }
                .onFailure {
                    if (!silent) {
                        silentPortalRefresh()
                        presenceFreshness = "Synced via portal"
                    }
                }
            if (!silent) refreshingPresence = false
        }
    }

    // Keep online user counts and active Mobile/Web versions quietly fresh while Admin Pulse is visible
    LaunchedEffect(isLive, institution.serverUrl, authToken) {
        if (!isLive) return@LaunchedEffect
        while (true) {
            delay(45_000L)
            if (platformActions.isNetworkAvailable()) {
                refreshLivePresence(silent = true)
            }
        }
    }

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
            failedJobs = activeServerMetrics.failedJobs,
            semesterLabel = activeTermContext.semesterLabel,
            onlineTotal = activeServerMetrics.onlineTotal,
            onlineStudents = activeServerMetrics.onlineStudents,
            onlineFaculty = activeServerMetrics.onlineFaculty,
            onlineAdmins = activeServerMetrics.onlineAdmins,
            collectionRatePercent = effectiveFinance.collectionRatePercent,
            totalCollected = effectiveFinance.totalCollected,
            animatedCollectionRate = animatedCollectionRate,
            activeStudents = data.activeStudents,
            activeClasses = data.activeClasses,
            inboxTotal = inboxTotal,
            urgentCount = urgentCount,
            entranceProgress = entrance,
            onOpenServer = { if (canServer) showServerSheet = true },
            onOpenTerm = { if (canTerm) showTermSheet = true },
            onOpenFinance = {
                when {
                    canTuitionQueue -> onOpenTuitionQueue()
                    canFinance -> showFinanceSheet = true
                }
            },
            onOpenStudents = {
                portalState.adminSelectedRecordCategory = AdminRecordCategory.Students
                onOpenTab(PortalTab.AdminRecords)
            },
            onOpenClasses = {
                if (canClasses) {
                    portalState.adminSelectedRecordCategory = AdminRecordCategory.Classes
                    onOpenTab(PortalTab.AdminRecords)
                }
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
                if (canScanGate) {
                    KoButton(
                        text = "Scan ID",
                        leadingIcon = Icons.Outlined.QrCodeScanner,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                        onClick = ::launchUniversalStudentScan,
                    )
                }
                KoButton(
                    text = "Find Records",
                    leadingIcon = Icons.Outlined.Search,
                    variant = if (canScanGate) KoButtonVariant.Tonal else KoButtonVariant.Primary,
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
                if (canTuitionQueue) {
                    KoMorphChip(
                        label = "Tuition Queue",
                        icon = Icons.Outlined.Payments,
                        count = effectiveFinance.openTuitionRequests.takeIf { it > 0 },
                        selected = false,
                        onClick = onOpenTuitionQueue,
                    )
                }
                if (canFinance) {
                    KoMorphChip(
                        label = "Transactions",
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        selected = false,
                        onClick = { onOpenTransactions("analytics") },
                    )
                }
                if (canSchedules) {
                    KoMorphChip(
                        label = "Timetable",
                        icon = Icons.Outlined.Schedule,
                        selected = false,
                        onClick = {
                            portalState.adminScheduleDayFilter = "All"
                            onOpenTab(PortalTab.AdminSchedules)
                        },
                    )
                }
                if (canFinance) {
                    KoMorphChip(
                        label = "Finance",
                        icon = Icons.Outlined.Payments,
                        selected = false,
                        onClick = { showFinanceSheet = true },
                    )
                }
                if (canPush) {
                    KoMorphChip(
                        label = "Push Alerts",
                        icon = Icons.Outlined.Campaign,
                        selected = false,
                        onClick = { onOpenPushStudio(null) },
                    )
                }
                if (canCampusAi) {
                    KoMorphChip(
                        label = "Campus AI",
                        icon = Icons.Outlined.AutoAwesome,
                        selected = false,
                        onClick = {
                            aiInitialPrompt = ""
                            showAiSheet = true
                        },
                    )
                }
                if (canClasses) {
                    KoMorphChip(
                        label = "Classes",
                        icon = Icons.Outlined.Class,
                        selected = false,
                        onClick = {
                            portalState.adminSelectedRecordCategory = AdminRecordCategory.Classes
                            onOpenTab(PortalTab.AdminRecords)
                        },
                    )
                }
                if (canRooms) {
                    KoMorphChip(
                        label = "Rooms",
                        icon = Icons.Outlined.MeetingRoom,
                        selected = false,
                        onClick = { showCampusSheet = true },
                    )
                }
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
                onOpenFinance = { onOpenTransactions("analytics") },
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

        // 3. Revamped Material 3 Expressive Active Users (Mobile & Web) & Live Versions Chapter
        AdminPlatformAdoptionCard(
            metrics = activeServerMetrics,
            livePresence = activeLivePresence,
            usage7d = activeUsage7d,
            usage30d = activeUsage30d,
            isRefreshing = refreshingPresence,
            freshnessLabel = presenceFreshness,
            onRefreshPresence = { refreshLivePresence(silent = false) },
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        // 4. Cardless Editorial Latest Campus Alert (left accent rule + spring expand)
        allBroadcasts.firstOrNull()?.let { latest ->
            EditorialLatestAlertStrip(
                alert = latest,
                expanded = latestAlertExpanded,
                onToggleExpand = { latestAlertExpanded = !latestAlertExpanded },
                onComposeBroadcast = { onOpenPushStudio(null) },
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
                    onRetryFailedJobs = if (isLive && canRetryJobs) {
                        {
                            scope.launch {
                                retryAdminFailedJobs(institution.serverUrl, authToken.orEmpty())
                                    .onSuccess { msg ->
                                        statusBanner = msg
                                        showServerSheet = false
                                        silentPortalRefresh()
                                    }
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
                val scannedAtIso = currentIsoUtcTimestamp()
                val clientScanId = generateKoClientUuid()
                scope.launch {
                    val serverLogged = if (isLive && platformActions.isNetworkAvailable()) {
                        recordGateScanOnServer(
                            serverUrl = institution.serverUrl,
                            token = authToken.orEmpty(),
                            studentId = scanned.studentId,
                            email = scanned.email,
                            direction = "entry",
                            gateLabel = checkpoint.gateLabel,
                            checkpointType = checkpoint.name.lowercase(),
                            scannedAtIso = scannedAtIso,
                            clientScanId = clientScanId,
                        )
                    } else {
                        null
                    }
                    val record = GateScanRecord(
                        id = clientScanId,
                        studentId = serverLogged?.studentId?.ifBlank { scanned.studentId } ?: scanned.studentId,
                        studentName = serverLogged?.fullName?.ifBlank { scanned.fullName } ?: scanned.fullName,
                        program = scanned.program,
                        gateLabel = checkpoint.gateLabel,
                        status = serverLogged?.status ?: scanned.status,
                        note = serverLogged?.note?.ifBlank { "${scanned.note} (${scanned.formatLabel})" } ?: "${scanned.note} (${scanned.formatLabel})",
                        timestamp = "Just now",
                        syncedToServer = serverLogged?.syncedToServer == true,
                        direction = "entry",
                        clientScanId = clientScanId,
                        scannedAtIso = scannedAtIso,
                    )
                    portalState.addGateScan(record)
                    if (isLive && !record.syncedToServer && mutationQueue != null) {
                        mutationQueue.enqueue(
                            kind = OfflineMutationKind.GateScan,
                            summary = "Gate entry: ${scanned.fullName} (${scanned.studentId}) · ${checkpoint.shortLabel}",
                            payload = mapOf(
                                "student_id" to scanned.studentId,
                                "email" to scanned.email,
                                "direction" to "entry",
                                "gate_label" to checkpoint.gateLabel,
                                "checkpoint_type" to checkpoint.name.lowercase(),
                                "scanned_at" to scannedAtIso,
                                "client_scan_id" to clientScanId,
                            ),
                            dedupeKey = "gate:$clientScanId",
                        )
                        statusBanner = "Logged offline & queued ${scanned.fullName} at ${checkpoint.gateLabel}."
                    } else {
                        statusBanner = "Logged ${scanned.fullName} at ${checkpoint.gateLabel}."
                        if (record.syncedToServer) silentPortalRefresh()
                    }
                    platformActions.performHapticFeedback(HapticPattern.Success)
                }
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

    // Progressive Disclosure Sheet 3: Admin Push Notification Studio & Templates
    if (showBroadcastSheet) {
        AdminPushStudioSheet(
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = { showBroadcastSheet = false },
            onBroadcastDispatched = { created, summary ->
                portalState.addAdminBroadcast(created)
                statusBanner = summary
                silentPortalRefresh()
            },
        )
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
                if (canTuitionQueue) {
                    KoButton(
                        text = "Open Tuition Update Requests Queue",
                        leadingIcon = Icons.Outlined.Payments,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showFinanceSheet = false
                            onOpenTuitionQueue()
                        },
                    )
                }
                AdminFinanceExpressiveSection(
                    finance = adjustedFinance,
                    pendingTuitionRequests = pendingTuitionApprovals,
                    onReviewTuitionRequest = {
                        showFinanceSheet = false
                        if (canTuitionQueue) {
                            onOpenTuitionQueue()
                        } else {
                            onOpenTab(PortalTab.AdminApprovals)
                        }
                    },
                )
                KoButton(
                    text = "Transactions & Origin Analytics",
                    leadingIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        showFinanceSheet = false
                        onOpenTransactions("analytics")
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
                        silentPortalRefresh()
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

internal fun isBatchApprovalEligible(item: AdminApprovalItem): Boolean =
    item.tuitionRequest == null &&
        item.category != AdminApprovalCategory.Finance &&
        !item.id.startsWith("TUR-", ignoreCase = true)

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
    onOpenTuitionQueue: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    val canTuitionQueue = data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)

    var extraPagedApprovals by remember(isLive) { mutableStateOf<List<AdminApprovalItem>>(emptyList()) }
    var approvalsPage by remember(isLive) { mutableIntStateOf(1) }
    var approvalsHasMore by remember(isLive) { mutableStateOf(false) }
    var approvalsLoadingMore by remember { mutableStateOf(false) }
    var batchBusy by remember { mutableStateOf(false) }

    LaunchedEffect(isLive, institution.serverUrl, authToken) {
        if (!isLive || authToken.isNullOrBlank()) return@LaunchedEffect
        fetchAdminApprovalsPage(institution.serverUrl, authToken, category = "all", page = 1, perPage = 30)
            .onSuccess { paged ->
                extraPagedApprovals = paged.items
                approvalsPage = 1
                approvalsHasMore = paged.meta.hasMore
            }
    }

    val mergedApprovals = remember(data.approvals, extraPagedApprovals) {
        if (extraPagedApprovals.isEmpty()) data.approvals
        else (data.approvals + extraPagedApprovals).distinctBy { it.id }
    }
    val approvals = portalState.applyAdminApprovals(mergedApprovals)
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
    LaunchedEffect(portalState.adminFocusedInboxKey) {
        val targetKey = portalState.adminFocusedInboxKey
        if (!targetKey.isNullOrBlank()) {
            inboxFilter = "all"
            focusedKey = targetKey
            portalState.adminFocusedInboxKey = null
        }
    }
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
            fun enqueueApprovalOffline(reason: String) {
                if (mutationQueue != null) {
                    val payload = buildMap {
                        put("approval_id", item.id)
                        put("decision", apiDecision)
                        if (!note.isNullOrBlank()) put("note", note)
                        if (approvedAmount != null) put("approved_amount", approvedAmount.toString())
                        if (!paymentMethod.isNullOrBlank()) put("payment_method", paymentMethod)
                        if (!referenceNumber.isNullOrBlank()) put("reference_number", referenceNumber)
                    }
                    mutationQueue.enqueue(
                        kind = OfflineMutationKind.ApprovalDecision,
                        summary = "${if (status == AdminApprovalStatus.Approved) "Approve" else "Return"} ${item.id} (${item.studentName})",
                        payload = payload,
                        dedupeKey = "approval:${item.id}",
                    )
                    feedback = "Saved offline & queued for sync ($reason)."
                } else {
                    feedback = "Saved locally ($reason)"
                }
            }
            if (!platformActions.isNetworkAvailable()) {
                enqueueApprovalOffline("offline")
            } else {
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
                        .onSuccess { msg ->
                            feedback = msg
                            silentPortalRefresh()
                        }
                        .onFailure { err ->
                            enqueueApprovalOffline(err.message ?: "network error")
                        }
                }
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
                        .semantics(mergeDescendants = true) {
                            role = Role.Switch
                            toggleableState = ToggleableState(requireBiometric)
                            contentDescription = "Biometric confirmation for approvals"
                            stateDescription = if (requireBiometric) "On" else "Off"
                        }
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

        val batchEligible = pendingItems.filterIsInstance<UnifiedInboxItem.Approval>()
            .map { it.item }
            .filter(::isBatchApprovalEligible)
        if (batchEligible.size >= 2 || (isLive && approvalsHasMore)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (batchEligible.size >= 2) {
                    FilledTonalButton(
                        onClick = {
                            val selectedBatch = batchEligible.take(20)
                            val ids = selectedBatch.map { it.id }
                            fun executeBatch() {
                                if (isLive && !authToken.isNullOrBlank()) {
                                    scope.launch {
                                        batchBusy = true
                                        batchDecideAdminApprovals(institution.serverUrl, authToken, ids, decision = "approved")
                                            .onSuccess { result ->
                                                val succeededSet = result.succeededIds.toSet()
                                                selectedBatch.forEach { ap ->
                                                    if (ap.id in succeededSet) {
                                                        portalState.updateAdminApproval(ap.id, AdminApprovalStatus.Approved, requireBiometric, "Batch approved")
                                                    }
                                                }
                                                if (succeededSet.isNotEmpty() && extraPagedApprovals.isNotEmpty()) {
                                                    extraPagedApprovals = extraPagedApprovals.map { ap ->
                                                        if (ap.id in succeededSet) ap.copy(status = AdminApprovalStatus.Approved) else ap
                                                    }
                                                }
                                                feedback = if (result.failedItems.isNotEmpty()) {
                                                    val details = result.failedItems.take(3).joinToString("; ") { (id, err) -> "$id: $err" }
                                                    "${result.message} ($details)"
                                                } else {
                                                    result.message
                                                }
                                                if (succeededSet.isNotEmpty()) {
                                                    silentPortalRefresh()
                                                }
                                            }
                                            .onFailure { err -> feedback = "Batch approve error: ${err.message}" }
                                        batchBusy = false
                                    }
                                } else {
                                    selectedBatch.forEach { ap ->
                                        portalState.updateAdminApproval(ap.id, AdminApprovalStatus.Approved, requireBiometric, "Batch approved")
                                    }
                                    feedback = "Batch approved ${ids.size} items."
                                }
                            }
                            if (requireBiometric) {
                                platformActions.authenticateWithPasskeyOrDeviceLock(
                                    title = "Batch approve ${ids.size} requests",
                                    subtitle = "Confirm approving ${ids.size} non-tuition inbox items",
                                    onSuccess = { executeBatch() },
                                    onError = { err -> feedback = err },
                                )
                            } else {
                                executeBatch()
                            }
                        },
                        enabled = !batchBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (batchBusy) "Approving…" else "Batch Approve (${batchEligible.take(20).size})")
                    }
                }
                if (isLive && approvalsHasMore && !authToken.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            if (approvalsLoadingMore) return@OutlinedButton
                            scope.launch {
                                approvalsLoadingMore = true
                                val nextPage = approvalsPage + 1
                                fetchAdminApprovalsPage(institution.serverUrl, authToken, category = "all", page = nextPage, perPage = 30)
                                    .onSuccess { paged ->
                                        extraPagedApprovals = (extraPagedApprovals + paged.items).distinctBy { it.id }
                                        approvalsPage = nextPage
                                        approvalsHasMore = paged.meta.hasMore
                                    }
                                    .onFailure { err -> feedback = err.message }
                                approvalsLoadingMore = false
                            }
                        },
                        enabled = !approvalsLoadingMore,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (approvalsLoadingMore) "Loading…" else "Load more")
                    }
                }
            }
        }

        if (canTuitionQueue) {
            val openTuitionCount = data.financeSummary.openTuitionRequests
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenTuitionQueue),
                shape = RoundedCornerShape(20.dp),
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dedicated Tuition Update Requests Queue",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (openTuitionCount > 0) {
                                "$openTuitionCount open · Zoom receipts & deduct balances"
                            } else {
                                "Inspect proof-of-payment photos/PDFs & manage finance requests"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onTertiaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Open tuition queue", modifier = Modifier.size(20.dp))
                }
            }
        }

        // 2 & 3. Adaptive Single-Pane (Phone) or Two-Pane List-Detail (Tablet / Landscape)
        @Composable
        fun InboxFocusPane(modifier: Modifier = Modifier) {
            Box(modifier = modifier) {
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
                                                            .onSuccess {
                                                                feedback = "Ticket #${t.id} resolved."
                                                                silentPortalRefresh()
                                                            }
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
            }
        }

        @Composable
        fun InboxQueueListPane(
            entries: List<UnifiedInboxItem>,
            headerLabel: String,
            modifier: Modifier = Modifier,
        ) {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$headerLabel (${entries.size})",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                    color = colors.primary,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Column {
                        entries.forEachIndexed { idx, entry ->
                            val isSelectedEntry = entry.key == activeItem?.key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelectedEntry) colors.secondaryContainer.copy(alpha = 0.55f) else Color.Transparent)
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
                            if (idx < entries.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 760.dp && pendingItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    InboxQueueListPane(
                        entries = pendingItems,
                        headerLabel = "PENDING QUEUE",
                        modifier = Modifier.weight(0.95f),
                    )
                    InboxFocusPane(modifier = Modifier.weight(1.15f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    InboxFocusPane(modifier = Modifier.fillMaxWidth())
                    if (remainingItems.isNotEmpty()) {
                        InboxQueueListPane(
                            entries = remainingItems,
                            headerLabel = "COMING UP",
                            modifier = Modifier.fillMaxWidth(),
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
                serverUrl = institution.serverUrl,
                authToken = authToken,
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
                                    .onSuccess {
                                        feedback = "Reply sent to ${replyTicket.reporterName}."
                                        silentPortalRefresh()
                                    }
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
 * TAB 3 — TOOLS & SYSTEM SETTINGS HUB:
 * Minimal, cardless Material 3 Expressive Settings-style hub (separate from personal Account Settings).
 * Each row opens its own dedicated full-screen management page via [AdminToolDetailPageHost].
 */
@Composable
fun AdminOpsScreen(
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit = {},
    onOpenPushStudio: (initialCategory: String?) -> Unit = {},
    onOpenToolPage: (AdminToolRouteRequest) -> Unit = { request ->
        if (request.page == AdminToolPageId.PushStudio) onOpenPushStudio(request.initialCategory)
    },
    onBroadcastDispatched: (AdminBroadcastItem, String) -> Unit = { created, _ ->
        portalState.addAdminBroadcast(created)
    },
) {
    val openRecordsCategory: (AdminRecordCategory, String) -> Unit = { category, query ->
        portalState.adminSelectedRecordCategory = category
        if (query.isNotBlank()) portalState.adminRecordInitialQuery = query
        onOpenTab(PortalTab.AdminRecords)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 760.dp
        if (isTwoPane) {
            var paneRoute by remember(data.permissions) {
                mutableStateOf(AdminToolRouteRequest(defaultPermittedToolPage(data)))
            }
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.width(352.dp).fillMaxHeight()) {
                    AdminToolsSettingsHubScreen(
                        data = data,
                        institution = institution,
                        portalState = portalState,
                        innerPadding = innerPadding,
                        authToken = authToken,
                        selectedPage = paneRoute.page,
                        onOpenToolPage = { req -> paneRoute = req },
                        onOpenRecordsCategory = openRecordsCategory,
                    )
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding()),
                ) {
                    AdminToolDetailPageHost(
                        route = paneRoute,
                        account = account,
                        data = data,
                        institution = institution,
                        authToken = authToken,
                        portalState = portalState,
                        embeddedInPane = true,
                        onBack = {},
                        onNavigateToTool = { req -> paneRoute = req },
                        onOpenTab = onOpenTab,
                        onBroadcastDispatched = onBroadcastDispatched,
                    )
                }
            }
        } else {
            AdminToolsSettingsHubScreen(
                data = data,
                institution = institution,
                portalState = portalState,
                innerPadding = innerPadding,
                authToken = authToken,
                onOpenToolPage = onOpenToolPage,
                onOpenRecordsCategory = openRecordsCategory,
            )
        }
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

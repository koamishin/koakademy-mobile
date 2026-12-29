package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminScanTransactionType
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanRecord
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.buildGateScanLogCsv
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalAppPreferences
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.fetchAdminDeltaSnapshot
import com.example.myapplication.ui.portal.AdminEnrollmentPipelineSheet
import com.example.myapplication.ui.portal.AdminExportJobsAndDuplicatesSheet
import com.example.myapplication.ui.portal.AdminRoleDesksSheet
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.PdfTableRow
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoDestructiveConfirmDialog
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.currentIsoUtcTimestamp
import com.example.myapplication.ui.generateKoClientUuid
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.recordGateScanOnServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.retryAdminFailedJobs
import com.example.myapplication.ui.submitAdminIncidentReport
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.toggleAdminMaintenanceMode
import kotlinx.coroutines.launch

/**
 * Dedicated full-screen destinations launched from the Admin **Tools & System** settings page.
 * Separate from personal Account Settings (`ProfileScreen`).
 */
enum class AdminToolPageId {
    TuitionQueue,
    Transactions,
    PushStudio,
    GateScanner,
    GradeReleases,
    FieldIssues,
    CampusAi,
    SystemOperations,
    ReportsAndSharing,
    OfficesAndDirectory,
}

data class AdminToolRouteRequest(
    val page: AdminToolPageId,
    val initialCategory: String? = null,
    val initialQuery: String = "",
    val initialRequestId: Long? = null,
)

/** Returns the default first permitted tool page for Tablet/Landscape two-pane layout. */
internal fun defaultPermittedToolPage(data: AdminPortalData): AdminToolPageId = when {
    data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS) -> AdminToolPageId.TuitionQueue
    data.hasPermission(AdminPermission.GATE_VERIFICATION) -> AdminToolPageId.GateScanner
    data.hasPermission(AdminPermission.SEND_PUSH_NOTIFICATIONS) -> AdminToolPageId.PushStudio
    data.hasAnyPermission(
        AdminPermission.MANAGE_SYSTEM_OPERATIONS,
        AdminPermission.MANAGE_MAINTENANCE_MODE,
        AdminPermission.MANAGE_FEATURE_TOGGLES,
        AdminPermission.RETRY_FAILED_JOBS,
    ) -> AdminToolPageId.SystemOperations
    data.hasPermission(AdminPermission.REPORT_FIELD_ISSUES) -> AdminToolPageId.FieldIssues
    data.hasPermission(AdminPermission.PUBLISH_GRADE_RELEASES) -> AdminToolPageId.GradeReleases
    data.hasPermission(AdminPermission.USE_CAMPUS_AI) -> AdminToolPageId.CampusAi
    data.hasPermission(AdminPermission.VIEW_REPORTS) -> AdminToolPageId.ReportsAndSharing
    else -> AdminToolPageId.OfficesAndDirectory
}

/**
 * Minimal, cardless Material 3 Expressive **Tools & System Settings** Hub for Administrators.
 *
 * Permission-filtered based on `data.permissions` so Cashiers never see Maintenance Mode and
 * IT Support never sees Grade Release Publishing. Deduplicates Students & Users by deep-linking
 * straight to the **Records** tab while keeping **Key Offices & Audit Logs** focused here.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdminToolsSettingsHubScreen(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenToolPage: (AdminToolRouteRequest) -> Unit,
    authToken: String? = null,
    selectedPage: AdminToolPageId? = null,
    onOpenRecordsCategory: ((AdminRecordCategory, String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val preferences = LocalAppPreferences.current
    val scope = rememberCoroutineScope()
    var showCredentialRequestsSheet by remember { mutableStateOf(false) }
    var showRoleDesksSheet by remember { mutableStateOf(false) }
    var showEnrollmentPipelineSheet by remember { mutableStateOf(false) }
    var showExportJobsAndDuplicatesSheet by remember { mutableStateOf(false) }
    var deltaSyncStatus by remember { mutableStateOf<String?>(null) }
    var deltaSyncBusy by remember { mutableStateOf(false) }

    val maintenanceOn = portalState.adminMaintenanceModeOverride ?: data.termContext.maintenanceMode
    val activeFeaturesCount = data.featureToggles.count { toggle ->
        portalState.adminFeatureToggleOverrides[toggle.key] ?: toggle.enabled
    }
    val scansCount = portalState.adminGateScans.size
    val incidentsCount = portalState.adminIncidents.size
    val failedJobs = portalState.adminFailedJobsOverride ?: data.serverMetrics.failedJobs
    val openTuitionRequests = data.financeSummary.openTuitionRequests

    val canScanGate = data.hasPermission(AdminPermission.GATE_VERIFICATION)
    val canPushStudio = data.hasPermission(AdminPermission.SEND_PUSH_NOTIFICATIONS)
    val canReports = data.hasPermission(AdminPermission.VIEW_REPORTS)
    val canTuitionQueue = data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)
    val canViewTransactions = data.hasAnyPermission(
        AdminPermission.VIEW_FINANCE,
        AdminPermission.RECORD_PAYMENTS,
    )
    val canGradeReleases = data.hasPermission(AdminPermission.PUBLISH_GRADE_RELEASES)
    val canFieldIssues = data.hasPermission(AdminPermission.REPORT_FIELD_ISSUES)
    val canCampusAi = data.hasPermission(AdminPermission.USE_CAMPUS_AI)
    val canSystemOps = data.hasAnyPermission(
        AdminPermission.MANAGE_SYSTEM_OPERATIONS,
        AdminPermission.MANAGE_MAINTENANCE_MODE,
        AdminPermission.MANAGE_FEATURE_TOGGLES,
        AdminPermission.RETRY_FAILED_JOBS,
    )
    val canAuditLogs = data.hasPermission(AdminPermission.VIEW_AUDIT_LOGS)
    val canStudentsOrClasses = data.hasAnyPermission(
        AdminPermission.MANAGE_STUDENTS,
        AdminPermission.MANAGE_CLASSES,
    )
    val canUsers = data.hasPermission(AdminPermission.MANAGE_USERS)

    val squircleGlyph = SquircleShape
    val cookieGlyph = MaterialShapes.Cookie7Sided.toShape()
    val cloverGlyph = MaterialShapes.Clover4Leaf.toShape()
    val pillGlyph = CircleShape
    val archGlyph = MaterialShapes.Arch.toShape()

    PortalPage(innerPadding = innerPadding, horizontalPadding = 20.dp) {
        // Editorial open-canvas header (no giant hero card)
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Tools & System",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (maintenanceOn) colors.error else Color(0xFF22C55E)),
                )
                Text(
                    text = buildString {
                        append(institution.name)
                        append(" · ")
                        append(if (maintenanceOn) "Maintenance mode active" else "Portals online")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (maintenanceOn) colors.error else colors.onSurfaceVariant,
                    fontWeight = if (maintenanceOn) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }

        // Compact Material 3 Expressive Connected Split Action Bar (permission-filtered)
        if (canScanGate || canPushStudio) {
            val bothQuick = canScanGate && canPushStudio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (canScanGate) {
                    Surface(
                        onClick = {
                            platformActions.performHapticFeedback(HapticPattern.Tick)
                            onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.GateScanner))
                        },
                        shape = if (bothQuick) {
                            RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 10.dp, bottomEnd = 10.dp)
                        } else {
                            RoundedCornerShape(24.dp)
                        },
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Scan ID",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = portalState.adminActiveCheckpoint.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onPrimary.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (canPushStudio) {
                    Surface(
                        onClick = {
                            platformActions.performHapticFeedback(HapticPattern.Tick)
                            onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.PushStudio))
                        },
                        shape = if (bothQuick) {
                            RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 24.dp, bottomEnd = 24.dp)
                        } else {
                            RoundedCornerShape(24.dp)
                        },
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Push Studio",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Alerts & templates",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Multi-Campus Switcher (shown when admin has access to 2+ organizations)
        AdminOrganizationSwitcherCard(
            institution = institution,
            authToken = authToken,
        )

        // Built KoAkademy Admin REST engines: Credentials, Role Desks, Enrollment Pipeline & Waitlists, Export Jobs & Duplicates
        SettingsSectionEyebrow("Operations & Workflow Engines")
        Column(modifier = Modifier.fillMaxWidth()) {
            var needsWorkflowDivider = false
            if (data.hasAnyPermission(AdminPermission.MANAGE_DOCUMENTS, AdminPermission.MANAGE_STUDENTS)) {
                EditorialSettingsMenuRow(
                    icon = Icons.Outlined.VerifiedUser,
                    glyphShape = squircleGlyph,
                    glyphContainer = colors.primaryContainer,
                    glyphTint = colors.onPrimaryContainer,
                    title = "Credential Requests Queue",
                    subtitle = "Process TOR, Diploma & Good Moral requests",
                    onClick = { showCredentialRequestsSheet = true },
                )
                needsWorkflowDivider = true
            }
            if (needsWorkflowDivider) EditorialInsetDivider()
            EditorialSettingsMenuRow(
                icon = Icons.Outlined.Dashboard,
                glyphShape = cookieGlyph,
                glyphContainer = colors.tertiaryContainer,
                glyphTint = colors.onTertiaryContainer,
                title = "Role-Specific Operations Desks",
                subtitle = "Switch Executive, Registrar, Finance, Academic & IT desks",
                onClick = { showRoleDesksSheet = true },
            )
            if (data.hasAnyPermission(AdminPermission.MANAGE_STUDENTS, AdminPermission.MANAGE_CLASSES)) {
                EditorialInsetDivider()
                EditorialSettingsMenuRow(
                    icon = Icons.Outlined.School,
                    glyphShape = cloverGlyph,
                    glyphContainer = colors.secondaryContainer,
                    glyphTint = colors.onSecondaryContainer,
                    title = "Enrollments, Waitlists & Load Changes",
                    subtitle = "Transition enrollments, auto-assign waitlists & review Add/Drop",
                    onClick = { showEnrollmentPipelineSheet = true },
                )
            }
            EditorialInsetDivider()
            EditorialSettingsMenuRow(
                icon = Icons.Outlined.Build,
                glyphShape = archGlyph,
                glyphContainer = colors.primaryContainer,
                glyphTint = colors.onPrimaryContainer,
                title = "Export Jobs & Duplicate Student Merge",
                subtitle = "Retry/cancel background exports & merge duplicate profiles",
                onClick = { showExportJobsAndDuplicatesSheet = true },
            )
        }

        if (!institution.isDemo && !authToken.isNullOrBlank()) {
            Surface(
                onClick = {
                    if (deltaSyncBusy) return@Surface
                    deltaSyncBusy = true
                    scope.launch {
                        fetchAdminDeltaSnapshot(institution.serverUrl, authToken)
                            .onSuccess { rawJson ->
                                preferences?.cachedAdminDeltaJson = rawJson
                                deltaSyncStatus = "Offline delta mirror updated (${rawJson.length / 1024} KB cached for offline search)."
                            }
                            .onFailure { err -> deltaSyncStatus = err.message ?: "Delta sync failed." }
                        deltaSyncBusy = false
                    }
                },
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Outlined.Sync, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (deltaSyncBusy) "Syncing Offline Delta Mirror…" else "Sync Offline Delta Search Cache", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            deltaSyncStatus ?: "Cache students, classes, faculty, holds & gate logs for offline search",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Section 1 — Finance & Communications
        if (canViewTransactions || canTuitionQueue || canPushStudio || canReports) {
            SettingsSectionEyebrow("Finance & Communications")
            Column(modifier = Modifier.fillMaxWidth()) {
                var needsDivider = false
                if (canViewTransactions) {
                    val todayCollected = data.analytics.collectedToday + portalState.adminDeductedTotal
                    EditorialSettingsMenuRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        glyphShape = squircleGlyph,
                        glyphContainer = colors.primaryContainer,
                        glyphTint = colors.onPrimaryContainer,
                        title = "Transactions & Analytics",
                        subtitle = "Trace payment origins, channels, receipts & trends",
                        badge = todayCollected.takeIf { it > 0.0 }?.let { formatCompactCurrency(it) },
                        selected = selectedPage == AdminToolPageId.Transactions,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.Transactions)) },
                    )
                    needsDivider = true
                }
                if (canTuitionQueue) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.Payments,
                        glyphShape = cloverGlyph,
                        glyphContainer = colors.tertiaryContainer,
                        glyphTint = colors.onTertiaryContainer,
                        title = "Tuition Update Requests Queue",
                        subtitle = "Verify proof-of-payment receipts, zoom & deduct balances",
                        badge = openTuitionRequests.takeIf { it > 0 }?.let { "$it open" },
                        selected = selectedPage == AdminToolPageId.TuitionQueue,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.TuitionQueue)) },
                    )
                    needsDivider = true
                }
                if (canPushStudio) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.NotificationsActive,
                        glyphShape = cookieGlyph,
                        glyphContainer = colors.primaryContainer,
                        glyphTint = colors.onPrimaryContainer,
                        title = "Push Notifications & Templates",
                        subtitle = "Suspensions, announcements, events & reminders",
                        selected = selectedPage == AdminToolPageId.PushStudio,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.PushStudio)) },
                    )
                    needsDivider = true
                }
                if (canReports) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.Share,
                        glyphShape = pillGlyph,
                        glyphContainer = colors.secondaryContainer,
                        glyphTint = colors.onSecondaryContainer,
                        title = "Reports & Campus Sharing",
                        subtitle = "Daily briefing PDF & student QR connect link",
                        selected = selectedPage == AdminToolPageId.ReportsAndSharing,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.ReportsAndSharing)) },
                    )
                }
            }
        }

        // Section 2 — Campus Operations
        if (canScanGate || canGradeReleases || canFieldIssues || canCampusAi) {
            SettingsSectionEyebrow("Campus Operations")
            Column(modifier = Modifier.fillMaxWidth()) {
                var needsDivider = false
                if (canScanGate) {
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.QrCodeScanner,
                        glyphShape = squircleGlyph,
                        glyphContainer = colors.primaryContainer,
                        glyphTint = colors.onPrimaryContainer,
                        title = "Gate & ID Verification",
                        subtitle = "Checkpoint: ${portalState.adminActiveCheckpoint.shortLabel} · Manual lookup & scan log",
                        badge = scansCount.takeIf { it > 0 }?.let { "$it today" },
                        selected = selectedPage == AdminToolPageId.GateScanner,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.GateScanner)) },
                    )
                    needsDivider = true
                }
                if (canGradeReleases) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.Grading,
                        glyphShape = cloverGlyph,
                        glyphContainer = colors.tertiaryContainer,
                        glyphTint = colors.onTertiaryContainer,
                        title = "Grade Release Publishing",
                        subtitle = "Review class readiness & publish with biometrics",
                        selected = selectedPage == AdminToolPageId.GradeReleases,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.GradeReleases)) },
                    )
                    needsDivider = true
                }
                if (canFieldIssues) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.PhotoCamera,
                        glyphShape = archGlyph,
                        glyphContainer = colors.secondaryContainer,
                        glyphTint = colors.onSecondaryContainer,
                        title = "Field Issue Reporter",
                        subtitle = "Snap photo evidence, voice notes & offline-ready log",
                        badge = incidentsCount.takeIf { it > 0 }?.let { "$it logged" },
                        selected = selectedPage == AdminToolPageId.FieldIssues,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.FieldIssues)) },
                    )
                    needsDivider = true
                }
                if (canCampusAi) {
                    if (needsDivider) EditorialInsetDivider()
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.AutoAwesome,
                        glyphShape = cookieGlyph,
                        glyphContainer = colors.primaryContainer,
                        glyphTint = colors.onPrimaryContainer,
                        title = "Campus AI Assistant",
                        subtitle = "Voice, scan, or text operations briefing",
                        selected = selectedPage == AdminToolPageId.CampusAi,
                        onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.CampusAi)) },
                    )
                }
            }
        }

        // Section 3 — System Settings (focused on System Operations, Key Offices & Audit Logs)
        SettingsSectionEyebrow("System Settings")
        Column(modifier = Modifier.fillMaxWidth()) {
            var needsDivider = false
            if (canSystemOps) {
                EditorialSettingsMenuRow(
                    icon = Icons.Outlined.Tune,
                    glyphShape = squircleGlyph,
                    glyphContainer = if (maintenanceOn || failedJobs > 0) colors.errorContainer else colors.surfaceContainerHigh,
                    glyphTint = if (maintenanceOn || failedJobs > 0) colors.onErrorContainer else colors.primary,
                    title = "System Operations",
                    subtitle = "Maintenance mode, campus feature toggles & queue jobs",
                    badge = when {
                        maintenanceOn -> "Maintenance"
                        failedJobs > 0 -> "$failedJobs failed"
                        else -> "$activeFeaturesCount active"
                    },
                    badgeIsError = maintenanceOn || failedJobs > 0,
                    selected = selectedPage == AdminToolPageId.SystemOperations,
                    onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.SystemOperations)) },
                )
                needsDivider = true
            }
            if (needsDivider) EditorialInsetDivider()
            EditorialSettingsMenuRow(
                icon = Icons.Outlined.Contacts,
                glyphShape = pillGlyph,
                glyphContainer = colors.surfaceContainerHigh,
                glyphTint = colors.primary,
                title = if (canAuditLogs) "Key Offices & Audit Logs" else "Key Offices",
                subtitle = if (canAuditLogs) {
                    "Direct campus office contacts & recent administrative audit trail"
                } else {
                    "Direct phone & email contacts for campus offices"
                },
                selected = selectedPage == AdminToolPageId.OfficesAndDirectory,
                onClick = { onOpenToolPage(AdminToolRouteRequest(AdminToolPageId.OfficesAndDirectory)) },
            )
            if (onOpenRecordsCategory != null && canStudentsOrClasses) {
                EditorialInsetDivider()
                EditorialSettingsMenuRow(
                    icon = Icons.Outlined.School,
                    glyphShape = squircleGlyph,
                    glyphContainer = colors.surfaceContainerHigh,
                    glyphTint = colors.primary,
                    title = "Manage Students & Classes",
                    subtitle = "Open in Records tab · Search, dossiers, holds & rosters",
                    badge = "Records",
                    onClick = { onOpenRecordsCategory(AdminRecordCategory.Students, "") },
                )
            }
            if (onOpenRecordsCategory != null && canUsers) {
                EditorialInsetDivider()
                EditorialSettingsMenuRow(
                    icon = Icons.Outlined.People,
                    glyphShape = archGlyph,
                    glyphContainer = colors.surfaceContainerHigh,
                    glyphTint = colors.primary,
                    title = "Manage User Accounts",
                    subtitle = "Open in Records tab · Roles, suspension & active sessions",
                    badge = "Records",
                    onClick = { onOpenRecordsCategory(AdminRecordCategory.Users, "") },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    if (showCredentialRequestsSheet) {
        AdminCredentialRequestsSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showCredentialRequestsSheet = false },
        )
    }

    if (showRoleDesksSheet) {
        AdminRoleDesksSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showRoleDesksSheet = false },
        )
    }

    if (showEnrollmentPipelineSheet) {
        AdminEnrollmentPipelineSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showEnrollmentPipelineSheet = false },
        )
    }

    if (showExportJobsAndDuplicatesSheet) {
        AdminExportJobsAndDuplicatesSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showExportJobsAndDuplicatesSheet = false },
        )
    }
}

/**
 * Full-screen (or embedded tablet right-pane) host rendering whichever dedicated Tool / System Settings page was opened.
 */
@Composable
fun AdminToolDetailPageHost(
    route: AdminToolRouteRequest,
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    onBack: () -> Unit,
    onNavigateToTool: (AdminToolRouteRequest) -> Unit,
    onOpenTab: (PortalTab) -> Unit,
    onBroadcastDispatched: (AdminBroadcastItem, String) -> Unit,
    embeddedInPane: Boolean = false,
) {
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    fun openRecordsShortcut(category: AdminRecordCategory, query: String = "") {
        portalState.adminSelectedRecordCategory = category
        if (query.isNotBlank()) portalState.adminRecordInitialQuery = query
        if (!embeddedInPane) onBack()
        onOpenTab(PortalTab.AdminRecords)
    }

    when (route.page) {
        AdminToolPageId.TuitionQueue -> AdminTuitionQueueScreen(
            institution = institution,
            authToken = authToken,
            portalState = portalState,
            initialQuery = route.initialQuery,
            initialRequestId = route.initialRequestId ?: route.initialQuery.toLongOrNull(),
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        )

        AdminToolPageId.Transactions -> AdminTransactionsScreen(
            data = data,
            institution = institution,
            authToken = authToken,
            portalState = portalState,
            initialMode = route.initialCategory,
            initialQuery = route.initialQuery,
            onBack = onBack,
        )

        AdminToolPageId.PushStudio -> AdminPushNotificationsScreen(
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            initialCategory = route.initialCategory,
            onBack = onBack,
            onBroadcastDispatched = onBroadcastDispatched,
        )

        AdminToolPageId.GateScanner -> AdminGateScannerPage(
            data = data,
            institution = institution,
            authToken = authToken,
            portalState = portalState,
            embeddedInPane = embeddedInPane,
            onBack = onBack,
            onOpenTab = onOpenTab,
            onNavigateToTool = onNavigateToTool,
            onOpenRecordsShortcut = ::openRecordsShortcut,
        )

        AdminToolPageId.GradeReleases -> AdminSettingsSubPageScaffold(
            title = "Grade Release Publishing",
            subtitle = "${institution.name} · Biometric-gated release",
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        ) {
            AdminGradeReleasesSection(
                institution = institution,
                authToken = authToken,
            )
        }

        AdminToolPageId.FieldIssues -> AdminFieldIssuePage(
            data = data,
            institution = institution,
            authToken = authToken,
            portalState = portalState,
            initialStudentTag = route.initialQuery.takeIf { it.isNotBlank() },
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        )

        AdminToolPageId.CampusAi -> AdminSettingsSubPageScaffold(
            title = "Campus AI Assistant",
            subtitle = "Operations insights, voice & scan briefing",
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        ) {
            AdminAiAssistantSection(
                data = data,
                institution = institution,
                authToken = authToken,
                initialPrompt = route.initialQuery,
            )
        }

        AdminToolPageId.SystemOperations -> AdminSystemOperationsPage(
            data = data,
            institution = institution,
            authToken = authToken,
            portalState = portalState,
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        )

        AdminToolPageId.ReportsAndSharing -> AdminReportsAndSharingPage(
            account = account,
            data = data,
            institution = institution,
            portalState = portalState,
            embeddedInPane = embeddedInPane,
            onBack = onBack,
        )

        AdminToolPageId.OfficesAndDirectory -> AdminOfficesAndDirectoryPage(
            data = data,
            institution = institution,
            embeddedInPane = embeddedInPane,
            onOpenRecordsShortcut = ::openRecordsShortcut,
            onBack = onBack,
        )
    }
}

// ── Shared Minimal Editorial Settings Primitives ───────────────────────────

@Composable
private fun SettingsSectionEyebrow(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun EditorialInsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    )
}

@Composable
private fun EditorialSettingsMenuRow(
    icon: ImageVector,
    glyphShape: Shape,
    glyphContainer: Color,
    glyphTint: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    badgeIsError: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val rowDescription = buildString {
        append(title)
        if (subtitle.isNotBlank()) append(". $subtitle")
        if (!badge.isNullOrBlank()) append(". $badge")
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.secondaryContainer.copy(alpha = 0.55f) else Color.Transparent)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = rowDescription
                if (selected) this.selected = true
            }
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = if (selected) 10.dp else 2.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = glyphShape,
            color = glyphContainer,
            contentColor = glyphTint,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (badge != null) {
            Surface(
                shape = CircleShape,
                color = if (badgeIsError) colors.errorContainer else colors.surfaceContainerHigh,
                contentColor = if (badgeIsError) colors.onErrorContainer else colors.onSurfaceVariant,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSettingsSubPageScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    embeddedInPane: Boolean = false,
    actions: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (embeddedInPane) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    actions()
                }
            }
            content()
        }
        return
    }

    PlatformBackHandler(enabled = true, onBack = onBack)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Tools")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = { actions() },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

// ── Dedicated Sub-Page 1: System Operations & Controls ─────────────────────

@Composable
private fun AdminSystemOperationsPage(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    embeddedInPane: Boolean = false,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val canMaintenance = data.hasPermission(AdminPermission.MANAGE_MAINTENANCE_MODE)
    val canFeatureToggles = data.hasPermission(AdminPermission.MANAGE_FEATURE_TOGGLES)
    val canRetryJobs = data.hasPermission(AdminPermission.RETRY_FAILED_JOBS)

    val maintenanceEnabled = portalState.adminMaintenanceModeOverride ?: data.termContext.maintenanceMode
    val failedJobsCount = portalState.adminFailedJobsOverride ?: data.serverMetrics.failedJobs
    var retryingJobs by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingMaintenanceTarget by remember { mutableStateOf<Boolean?>(null) }
    var maintenanceRequireBiometric by remember { mutableStateOf(true) }
    var maintenanceSubmitting by remember { mutableStateOf(false) }

    fun applyMaintenanceToggle(enabled: Boolean) {
        val previous = portalState.adminMaintenanceModeOverride
        portalState.adminMaintenanceModeOverride = enabled
        platformActions.performHapticFeedback(HapticPattern.Tick)
        if (isLive) {
            maintenanceSubmitting = true
            scope.launch {
                toggleAdminMaintenanceMode(institution.serverUrl, authToken.orEmpty(), enabled)
                    .onSuccess { confirmed ->
                        portalState.adminMaintenanceModeOverride = confirmed
                        statusMessage = if (confirmed) "Portal maintenance mode enabled." else "Portal maintenance mode disabled."
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        silentPortalRefresh()
                    }
                    .onFailure {
                        portalState.adminMaintenanceModeOverride = previous
                        statusMessage = it.message ?: "Could not update maintenance mode."
                    }
                maintenanceSubmitting = false
                pendingMaintenanceTarget = null
            }
        } else {
            statusMessage = if (enabled) "Portal maintenance mode enabled (preview)." else "Portal maintenance mode disabled."
            pendingMaintenanceTarget = null
        }
    }

    AdminSettingsSubPageScaffold(
        title = "System Operations",
        subtitle = "Institution-wide switches & server controls",
        embeddedInPane = embeddedInPane,
        onBack = onBack,
    ) {
        statusMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(msg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.padding(14.dp))
            }
        }

        // Portal Access & Maintenance (guarded by confirmation dialog + optional biometrics)
        if (canMaintenance) {
            SettingsSectionEyebrow("Portal Access")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (maintenanceEnabled) colors.errorContainer else Color.Transparent,
                contentColor = if (maintenanceEnabled) colors.onErrorContainer else colors.onSurface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (maintenanceEnabled) 16.dp else 2.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Portal Maintenance Mode",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (maintenanceEnabled) {
                                "Student & Faculty portal logins are paused"
                            } else {
                                "All campus portals are online and accepting logins"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (maintenanceEnabled) colors.onErrorContainer.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    KoSwitch(
                        checked = maintenanceEnabled,
                        contentDescription = "Portal Maintenance Mode",
                        onCheckedChange = { requestedState ->
                            pendingMaintenanceTarget = requestedState
                        },
                    )
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
        }

        // Campus Feature Switches
        if (canFeatureToggles) {
            SettingsSectionEyebrow("Campus Feature Switches")
            AdminFeatureTogglesCard(
                toggles = data.featureToggles,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
        }

        // Server & Background Queue Health
        SettingsSectionEyebrow("Server & Queue Health")
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(shape = SquircleShape, color = colors.surfaceContainerHigh, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Dns, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text(data.serverHealthLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${data.term} · ${data.serverMetrics.onlineTotal} online · $failedJobsCount failed job${if (failedJobsCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            if (failedJobsCount > 0 && canRetryJobs) {
                KoButton(
                    text = if (retryingJobs) "Retrying Failed Jobs…" else "Retry $failedJobsCount Failed Queue Jobs",
                    onClick = {
                        retryingJobs = true
                        if (isLive) {
                            scope.launch {
                                retryAdminFailedJobs(institution.serverUrl, authToken.orEmpty())
                                    .onSuccess { msg ->
                                        retryingJobs = false
                                        portalState.adminFailedJobsOverride = 0
                                        statusMessage = msg
                                        platformActions.performHapticFeedback(HapticPattern.Success)
                                        silentPortalRefresh()
                                    }
                                    .onFailure { err ->
                                        retryingJobs = false
                                        statusMessage = err.message ?: "Retry failed."
                                    }
                            }
                        } else {
                            retryingJobs = false
                            portalState.adminFailedJobsOverride = 0
                            statusMessage = "Queued all failed jobs for retry (preview)."
                        }
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Refresh,
                    enabled = !retryingJobs,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    pendingMaintenanceTarget?.let { targetEnabled ->
        KoDestructiveConfirmDialog(
            eyebrow = if (targetEnabled) "High-Impact Lockout" else "Reopen Campus Portals",
            title = if (targetEnabled) "Enable Maintenance Mode?" else "Disable Maintenance Mode?",
            body = if (targetEnabled) {
                "Enabling Portal Maintenance Mode immediately locks out all Student and Faculty logins across web and mobile until you turn it back off."
            } else {
                "Disabling Maintenance Mode immediately restores Student and Faculty portal logins across web and mobile."
            },
            confirmText = if (targetEnabled) "Enable Maintenance" else "Restore Portals",
            confirmLoading = maintenanceSubmitting,
            requireBiometricOption = true,
            biometricEnabled = maintenanceRequireBiometric,
            onBiometricEnabledChange = { maintenanceRequireBiometric = it },
            onConfirm = {
                if (maintenanceRequireBiometric) {
                    platformActions.authenticateWithPasskeyOrDeviceLock(
                        title = if (targetEnabled) "Enable Maintenance Mode" else "Disable Maintenance Mode",
                        subtitle = "Confirm institution-wide portal access change",
                        onSuccess = { applyMaintenanceToggle(targetEnabled) },
                        onError = { err -> statusMessage = err },
                    )
                } else {
                    applyMaintenanceToggle(targetEnabled)
                }
            },
            onDismiss = { if (!maintenanceSubmitting) pendingMaintenanceTarget = null },
        )
    }
}

// ── Dedicated Sub-Page 2: Gate & ID Verification Scanner ───────────────────

@Composable
private fun AdminGateScannerPage(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    embeddedInPane: Boolean = false,
    onBack: () -> Unit,
    onOpenTab: (PortalTab) -> Unit,
    onNavigateToTool: (AdminToolRouteRequest) -> Unit,
    onOpenRecordsShortcut: (AdminRecordCategory, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val activeCheckpoint = portalState.adminActiveCheckpoint
    var scanDirection by remember { mutableStateOf("entry") }
    var torchEnabled by remember { mutableStateOf(false) }
    var latestScan by remember { mutableStateOf(portalState.adminGateScans.firstOrNull()) }
    var latestResolved by remember { mutableStateOf<ResolvedScannedStudent?>(null) }
    var scannedHubTarget by remember { mutableStateOf<ResolvedScannedStudent?>(null) }
    var scanIdInput by remember { mutableStateOf("") }
    var scanEmailInput by remember { mutableStateOf("") }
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
        if (rawId.isBlank() && explicitEmail.isBlank()) return
        scope.launch {
            val scannedAtIso = currentIsoUtcTimestamp()
            val clientScanId = generateKoClientUuid()
            val resolved = resolveScannedStudent(
                rawValue = rawId,
                formatLabel = formatLabel,
                explicitEmail = explicitEmail,
                data = data,
                institution = institution,
                authToken = authToken,
            ) ?: return@launch

            val serverLogged = if (isLive && platformActions.isNetworkAvailable()) {
                recordGateScanOnServer(
                    serverUrl = institution.serverUrl,
                    token = authToken.orEmpty(),
                    studentId = resolved.studentId,
                    email = resolved.email,
                    direction = scanDirection,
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
                studentId = serverLogged?.studentId?.ifBlank { resolved.studentId } ?: resolved.studentId,
                studentName = serverLogged?.fullName?.ifBlank { resolved.fullName } ?: resolved.fullName,
                program = resolved.program,
                gateLabel = checkpoint.gateLabel,
                status = serverLogged?.status ?: resolved.status,
                note = serverLogged?.note?.ifBlank { "${resolved.note} · $formatLabel" } ?: "${resolved.note} · $formatLabel",
                timestamp = "Just now",
                syncedToServer = serverLogged?.syncedToServer == true,
                direction = scanDirection,
                clientScanId = clientScanId,
                scannedAtIso = scannedAtIso,
            )
            portalState.addGateScan(record)
            latestScan = record
            latestResolved = resolved
            if (isLive && !record.syncedToServer && mutationQueue != null) {
                mutationQueue.enqueue(
                    kind = OfflineMutationKind.GateScan,
                    summary = "Gate ${scanDirection}: ${resolved.fullName} (${resolved.studentId}) · ${checkpoint.shortLabel}",
                    payload = mapOf(
                        "student_id" to resolved.studentId,
                        "email" to resolved.email,
                        "direction" to scanDirection,
                        "gate_label" to checkpoint.gateLabel,
                        "checkpoint_type" to checkpoint.name.lowercase(),
                        "scanned_at" to scannedAtIso,
                        "client_scan_id" to clientScanId,
                    ),
                    dedupeKey = "gate:$clientScanId",
                )
                statusNote = "Offline — queued ${scanDirection} log for ${resolved.fullName} (captured $scannedAtIso)."
            } else if (record.syncedToServer) {
                statusNote = "Recorded ${scanDirection.uppercase()} for ${record.studentName} at ${checkpoint.gateLabel}."
                silentPortalRefresh()
            }
            platformActions.performHapticFeedback(
                when (record.status) {
                    GateScanStatus.Verified -> HapticPattern.Success
                    GateScanStatus.FinancialHold -> HapticPattern.Warning
                    GateScanStatus.NotFound -> HapticPattern.Error
                },
            )
        }
    }

    fun launchCameraScan() {
        val cp = portalState.adminActiveCheckpoint
        platformActions.scanStudentCode(
            title = "Scan ID · ${cp.shortLabel}",
            subtitle = cp.scanSubtitle,
            onScanned = { result -> runVerify(result.rawValue, formatLabel = result.formatLabel, checkpoint = cp) },
            onInfo = { statusNote = it },
        )
    }

    AdminSettingsSubPageScaffold(
        title = "Gate & ID Verification",
        subtitle = "Checkpoint: ${activeCheckpoint.gateLabel}",
        embeddedInPane = embeddedInPane,
        onBack = onBack,
        actions = {
            IconButton(
                onClick = {
                    torchEnabled = platformActions.toggleFlashlight(!torchEnabled) { statusNote = it }
                },
            ) {
                Icon(
                    imageVector = if (torchEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                    contentDescription = "Toggle flashlight",
                    tint = if (torchEnabled) colors.primary else colors.onSurfaceVariant,
                )
            }
        },
    ) {
        statusNote?.let { msg ->
            Surface(shape = RoundedCornerShape(16.dp), color = colors.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(msg, style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer, modifier = Modifier.padding(14.dp))
            }
        }

        // Direction + Checkpoint selector
        SettingsSectionEyebrow("Direction")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("entry" to "Gate Entry", "exit" to "Gate Exit").forEach { (dirKey, label) ->
                KoMorphChip(
                    label = label,
                    selected = scanDirection == dirKey,
                    onClick = { scanDirection = dirKey },
                )
            }
        }
        SettingsSectionEyebrow("Active Checkpoint")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminScanTransactionType.entries) { checkpoint ->
                KoMorphChip(
                    label = checkpoint.shortLabel,
                    selected = activeCheckpoint == checkpoint,
                    onClick = {
                        portalState.adminActiveCheckpoint = checkpoint
                        platformActions.performHapticFeedback(HapticPattern.Tick)
                    },
                )
            }
        }

        // Primary Scan CTA
        KoButton(
            text = "Open Camera · ${activeCheckpoint.shortLabel}",
            onClick = ::launchCameraScan,
            variant = KoButtonVariant.Primary,
            size = KoButtonSize.Large,
            leadingIcon = Icons.Outlined.QrCodeScanner,
            modifier = Modifier.fillMaxWidth(),
        )

        // Perforated Verification Pass when a scan exists
        AnimatedVisibility(visible = latestScan != null) {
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
                            Surface(shape = SoftStarburstShape(10), color = fg.copy(alpha = 0.14f), modifier = Modifier.size(46.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = fg) }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                            drawLine(fg.copy(alpha = 0.25f), Offset.Zero, Offset(size.width, 0f), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(scan.note, style = MaterialTheme.typography.labelMedium)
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
                                KoMorphChip(
                                    label = "Dossier",
                                    selected = false,
                                    onClick = {
                                        onOpenRecordsShortcut(AdminRecordCategory.Students, effectiveResolved.dossierQuery)
                                    },
                                )
                            }
                            item {
                                KoMorphChip(
                                    label = "Inbox",
                                    selected = false,
                                    onClick = {
                                        portalState.adminScannedStudentFilter = effectiveResolved
                                        if (!embeddedInPane) onBack()
                                        onOpenTab(PortalTab.AdminApprovals)
                                    },
                                )
                            }
                            item {
                                KoMorphChip(
                                    label = "All Actions",
                                    selected = false,
                                    onClick = { scannedHubTarget = effectiveResolved },
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))

        // Manual ID Lookup
        SettingsSectionEyebrow("Manual Lookup")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KoButton(
                    text = "Verify ID",
                    onClick = { runVerify(scanIdInput, scanEmailInput) },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Search,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Sample Scan",
                    onClick = { runVerify("2024-00123", "ada.santos@school.edu") },
                    variant = KoButtonVariant.Subtle,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Keyboard,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (portalState.adminGateScans.isNotEmpty()) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsSectionEyebrow("Scan Log (${portalState.adminGateScans.size})")
                KoButton(
                    text = "Export CSV",
                    onClick = {
                        platformActions.exportCsv(
                            "koakademy-gate-scans.csv",
                            buildGateScanLogCsv(portalState.adminGateScans),
                            "${institution.name} Gate Log",
                        )
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.Outlined.Download,
                )
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                portalState.adminGateScans.take(10).forEachIndexed { idx, rec ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${rec.studentId} · ${rec.gateLabel} · ${rec.status.label}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Text(rec.timestamp, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    if (idx < portalState.adminGateScans.take(10).lastIndex) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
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
                if (!embeddedInPane) onBack()
                onOpenTab(PortalTab.AdminApprovals)
            },
            onOpenDossier = {
                scannedHubTarget = null
                onOpenRecordsShortcut(AdminRecordCategory.Students, scanned.dossierQuery)
            },
            onOpenAccount = {
                scannedHubTarget = null
                onOpenRecordsShortcut(AdminRecordCategory.Users, scanned.userSearchQuery)
            },
            onOpenIncident = {
                scannedHubTarget = null
                onNavigateToTool(AdminToolRouteRequest(AdminToolPageId.FieldIssues, initialQuery = scanned.badgeTitle))
            },
            onScanNext = {
                scannedHubTarget = null
                launchCameraScan()
            },
            onDismiss = { scannedHubTarget = null },
        )
    }
}

// ── Dedicated Sub-Page 3: Field Issue Reporter ─────────────────────────────

@Composable
private fun AdminFieldIssuePage(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    initialStudentTag: String? = null,
    embeddedInPane: Boolean = false,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()

    var incidentLoc by remember { mutableStateOf("") }
    var incidentStudentTag by remember(initialStudentTag) { mutableStateOf(initialStudentTag) }
    var incidentNotes by remember { mutableStateOf("") }
    var incidentPhoto by remember { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf<String?>(null) }

    AdminSettingsSubPageScaffold(
        title = "Field Issue Reporter",
        subtitle = "Photo evidence, voice notes & Help Desk sync",
        embeddedInPane = embeddedInPane,
        onBack = onBack,
        actions = {
            IconButton(
                onClick = {
                    platformActions.scanStudentCode(
                        title = "Tag Student to Incident",
                        subtitle = "Scan student QR or barcode to attach their ID",
                        onScanned = { result ->
                            scope.launch {
                                val resolved = resolveScannedStudent(
                                    rawValue = result.rawValue,
                                    formatLabel = result.formatLabel,
                                    data = data,
                                    institution = institution,
                                    authToken = authToken,
                                )
                                incidentStudentTag = resolved?.badgeTitle ?: result.rawValue.trim()
                                platformActions.performHapticFeedback(HapticPattern.Success)
                            }
                        },
                        onInfo = { statusNote = it },
                    )
                },
            ) {
                Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Tag student via QR")
            }
        },
    ) {
        statusNote?.let { msg ->
            Surface(shape = RoundedCornerShape(16.dp), color = colors.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(msg, style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer, modifier = Modifier.padding(14.dp))
            }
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
                    IconButton(onClick = { incidentStudentTag = null }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Remove tag", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        KoTextField(
            value = incidentLoc,
            onValueChange = { incidentLoc = it },
            label = "Location",
            placeholder = "e.g. Science Wing Room 302",
            singleLine = true,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KoTextField(
                value = incidentNotes,
                onValueChange = { incidentNotes = it },
                label = "What happened? (or tap Mic)",
                placeholder = "Describe the campus facility or field issue…",
                singleLine = false,
                minLines = 3,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(48.dp)) {
                IconButton(
                    onClick = {
                        platformActions.captureVoiceInput(
                            "Describe the issue",
                            { spoken -> incidentNotes = if (incidentNotes.isBlank()) spoken else "$incidentNotes $spoken" },
                            { statusNote = it },
                        )
                    },
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Dictate issue", tint = colors.onPrimaryContainer)
                }
            }
        }

        incidentPhoto?.let {
            Text(
                text = "Photo attached: ${it.substringAfterLast('/').substringAfterLast('\\')}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KoButton(
                text = if (incidentPhoto != null) "Retake Photo" else "Snap Photo",
                onClick = {
                    platformActions.capturePhotoEvidence(
                        onCaptured = { path ->
                            incidentPhoto = path
                            platformActions.performHapticFeedback(HapticPattern.Success)
                        },
                        onError = { statusNote = it },
                    )
                },
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Medium,
                leadingIcon = Icons.Outlined.PhotoCamera,
                modifier = Modifier.weight(1f),
            )
            KoButton(
                text = "Submit Report",
                onClick = {
                    if (incidentNotes.isBlank()) {
                        statusNote = "Enter or dictate a description before saving."
                        return@KoButton
                    }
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

                    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
                    if (isLive) {
                        if (!platformActions.isNetworkAvailable() && mutationQueue != null) {
                            portalState.addAdminIncident(localFallback)
                            mutationQueue.enqueue(
                                kind = OfflineMutationKind.FieldIncident,
                                summary = "Field report at $loc",
                                payload = mapOf(
                                    "location" to loc,
                                    "notes" to notesClean,
                                    "category" to "Field Inspection",
                                ),
                            )
                            statusNote = "Offline — queued field report at $loc to sync automatically when connected."
                        } else {
                            scope.launch {
                                submitAdminIncidentReport(institution.serverUrl, authToken.orEmpty(), loc, notesClean, "Field Inspection")
                                    .onSuccess { saved ->
                                        portalState.addAdminIncident(saved.copy(photoPath = photoCopy))
                                        statusNote = "Synced report ${saved.id} to Help Desk."
                                        silentPortalRefresh()
                                    }
                                    .onFailure { err ->
                                        portalState.addAdminIncident(localFallback)
                                        if (mutationQueue != null) {
                                            mutationQueue.enqueue(
                                                kind = OfflineMutationKind.FieldIncident,
                                                summary = "Field report at $loc",
                                                payload = mapOf(
                                                    "location" to loc,
                                                    "notes" to notesClean,
                                                    "category" to "Field Inspection",
                                                ),
                                            )
                                            statusNote = "Saved & queued for auto-sync (${err.message ?: "offline"})"
                                        } else {
                                            statusNote = "Saved locally (server: ${err.message})"
                                        }
                                    }
                            }
                        }
                    } else {
                        portalState.addAdminIncident(localFallback)
                        statusNote = "Logged report at $loc."
                    }
                },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Medium,
                modifier = Modifier.weight(1f),
            )
        }

        if (portalState.adminIncidents.isNotEmpty()) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
            SettingsSectionEyebrow("Logged Today (${portalState.adminIncidents.size})")
            Column(modifier = Modifier.fillMaxWidth()) {
                portalState.adminIncidents.forEachIndexed { idx, inc ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(inc.location, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(inc.timestamp, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        }
                        Text(inc.notes, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    if (idx < portalState.adminIncidents.lastIndex) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ── Dedicated Sub-Page 4: Reports & Campus Sharing ─────────────────────────

@Composable
private fun AdminReportsAndSharingPage(
    account: PortalAccount,
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    portalState: PortalSessionState,
    embeddedInPane: Boolean = false,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val connectLink = "koakademy://connect?server=${institution.serverUrl.ifBlank { "https://portal.school.edu" }}"
    var statusMessage by remember { mutableStateOf<String?>(null) }

    AdminSettingsSubPageScaffold(
        title = "Reports & Sharing",
        subtitle = "Briefing exports & campus onboarding",
        embeddedInPane = embeddedInPane,
        onBack = onBack,
    ) {
        statusMessage?.let { msg ->
            Surface(shape = RoundedCornerShape(16.dp), color = colors.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(msg, style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer, modifier = Modifier.padding(14.dp))
            }
        }

        SettingsSectionEyebrow("Executive Exports")
        EditorialSettingsMenuRow(
            icon = Icons.Outlined.PictureAsPdf,
            glyphShape = SquircleShape,
            glyphContainer = colors.primaryContainer,
            glyphTint = colors.onPrimaryContainer,
            title = "Export Daily Briefing PDF",
            subtitle = "Share campus operations snapshot via Viber, Email, or Drive",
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
                statusMessage = "Prepared daily briefing PDF."
            },
        )

        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
        SettingsSectionEyebrow("Student & Faculty Onboarding")
        Column(modifier = Modifier.fillMaxWidth()) {
            EditorialSettingsMenuRow(
                icon = Icons.Outlined.Share,
                glyphShape = CircleShape,
                glyphContainer = colors.secondaryContainer,
                glyphTint = colors.onSecondaryContainer,
                title = "Share School Connect Link",
                subtitle = "Send deep link so students connect to ${institution.name}",
                onClick = {
                    platformActions.shareText(
                        title = "Connect to ${institution.name}",
                        body = "Open KoAkademy Mobile and tap this link to connect:\n$connectLink",
                    )
                },
            )
            EditorialInsetDivider()
            EditorialSettingsMenuRow(
                icon = Icons.Outlined.ContentCopy,
                glyphShape = SquircleShape,
                glyphContainer = colors.surfaceContainerHigh,
                glyphTint = colors.primary,
                title = "Copy Campus Deep Link",
                subtitle = connectLink,
                onClick = {
                    platformActions.copyToClipboard("Campus connect link", connectLink)
                    platformActions.performHapticFeedback(HapticPattern.Tick)
                    statusMessage = "Copied connect link to clipboard."
                },
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ── Dedicated Sub-Page 5: Key Offices & Audit Logs (deduplicated from Records) ─

@Composable
private fun AdminOfficesAndDirectoryPage(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    embeddedInPane: Boolean = false,
    onOpenRecordsShortcut: (AdminRecordCategory, String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val canAuditLogs = data.hasPermission(AdminPermission.VIEW_AUDIT_LOGS)
    val canStudents = data.hasAnyPermission(AdminPermission.MANAGE_STUDENTS, AdminPermission.MANAGE_CLASSES)
    val canUsers = data.hasPermission(AdminPermission.MANAGE_USERS)

    AdminSettingsSubPageScaffold(
        title = if (canAuditLogs) "Key Offices & Audit Logs" else "Key Offices",
        subtitle = "${institution.name} direct contacts & administrative activity",
        embeddedInPane = embeddedInPane,
        onBack = onBack,
    ) {
        SettingsSectionEyebrow("Direct Campus Contacts")
        Column(modifier = Modifier.fillMaxWidth()) {
            data.keyContacts.forEachIndexed { idx, contact ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${contact.role} · ${contact.office}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (contact.phone.isNotBlank()) {
                            Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(40.dp)) {
                                IconButton(onClick = { platformActions.openDialer(contact.phone) }) {
                                    Icon(Icons.Outlined.Phone, contentDescription = "Call ${contact.name}", tint = colors.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (contact.email.isNotBlank()) {
                            Surface(shape = SquircleShape, color = colors.surfaceContainerHigh, modifier = Modifier.size(40.dp)) {
                                IconButton(onClick = { platformActions.openEmail(contact.email, subject = "[${institution.shortCode} Admin]") }) {
                                    Icon(Icons.Outlined.Email, contentDescription = "Email ${contact.name}", tint = colors.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                if (idx < data.keyContacts.lastIndex) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }

        if (canStudents || canUsers) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
            SettingsSectionEyebrow("Campus Records")
            Column(modifier = Modifier.fillMaxWidth()) {
                if (canStudents) {
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.School,
                        glyphShape = SquircleShape,
                        glyphContainer = colors.primaryContainer,
                        glyphTint = colors.onPrimaryContainer,
                        title = "Manage Students & Classes",
                        subtitle = "Jump directly to Records tab for dossiers, holds & rosters",
                        badge = "Records",
                        onClick = { onOpenRecordsShortcut(AdminRecordCategory.Students, "") },
                    )
                }
                if (canStudents && canUsers) {
                    EditorialInsetDivider()
                }
                if (canUsers) {
                    EditorialSettingsMenuRow(
                        icon = Icons.Outlined.People,
                        glyphShape = CircleShape,
                        glyphContainer = colors.secondaryContainer,
                        glyphTint = colors.onSecondaryContainer,
                        title = "Manage User Accounts",
                        subtitle = "Jump directly to Records tab for roles, suspension & tokens",
                        badge = "Records",
                        onClick = { onOpenRecordsShortcut(AdminRecordCategory.Users, "") },
                    )
                }
            }
        }

        if (canAuditLogs) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
            SettingsSectionEyebrow("Recent Audit Trail")
            AdminAuditLogCard(logs = data.auditLogs)
        }
        Spacer(Modifier.height(16.dp))
    }
}

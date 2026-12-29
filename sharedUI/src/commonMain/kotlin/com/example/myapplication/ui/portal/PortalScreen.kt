package com.example.myapplication.ui.portal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.example.myapplication.ui.components.KoPortalHeader
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.portal.AdminFeatureToggle
import com.example.myapplication.portal.AdminHelpTicket
import com.example.myapplication.portal.AdminManagedUser
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminScanTransactionType
import com.example.myapplication.portal.AdminTicketReply
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanRecord
import com.example.myapplication.portal.GradingItem
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentClassesOverview
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.avatarLabel
import com.example.myapplication.portal.facultyGradeMutationPayload
import com.example.myapplication.portal.facultySubmissionGradeMutationPayload
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.CalendarDeadlineEventSpec
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoErrorCategory
import com.example.myapplication.ui.KoJson
import com.example.myapplication.ui.toJsonText
import com.example.myapplication.ui.KoNotificationEvents
import com.example.myapplication.ui.KoPusherRealtimeConfig
import com.example.myapplication.ui.KoWidgetBridge
import com.example.myapplication.ui.incrementLocalGateScanCounter
import com.example.myapplication.ui.serializeNotificationSummaryCache
import com.example.myapplication.ui.serializeStudentDueSoonCache
import com.example.myapplication.widget.WidgetNoticeItem
import com.example.myapplication.widget.WidgetNoticeSummary
import com.example.myapplication.ui.LocalAppPreferences
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.LocalOpenGuardianCompanion
import com.example.myapplication.ui.LocalOpenRoleAiCopilot
import com.example.myapplication.ui.LocalOpenStudentLoadChanges
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.LocalSyncFacultyCalendar
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.OfflineMutationQueueController
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.PortalSyncState
import com.example.myapplication.ui.PusherConnectionState
import com.example.myapplication.ui.ScheduledClassReminderSpec
import com.example.myapplication.ui.clearNotifications
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.deleteNotificationItem
import com.example.myapplication.ui.fetchNotificationInbox
import com.example.myapplication.ui.fetchStudentClassesOverview
import com.example.myapplication.ui.gradeFacultySubmission
import com.example.myapplication.ui.hasSyncFailure
import com.example.myapplication.ui.isWithinQuietHoursNow
import com.example.myapplication.ui.markAllNotificationsRead
import com.example.myapplication.ui.markNotificationRead
import com.example.myapplication.ui.markNotificationUnread
import com.example.myapplication.ui.notifications.NotificationCenterSheet
import com.example.myapplication.ui.notifications.NotificationClearScope
import com.example.myapplication.ui.notifications.NotificationFilter
import com.example.myapplication.ui.notifications.NotificationInboxState
import com.example.myapplication.ui.registerPushDeviceToken
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.resolveNotificationActionUrl
import com.example.myapplication.ui.runPusherNotificationStream
import com.example.myapplication.ui.saveFacultyEnrollmentGrade
import com.example.myapplication.ui.submitFacultyClassGrades
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.example.myapplication.ui.admin.AdminApprovalsScreen
import com.example.myapplication.ui.admin.AdminGlobalSearchSheet
import com.example.myapplication.ui.admin.AdminOpsScreen
import com.example.myapplication.ui.admin.AdminOverviewScreen
import com.example.myapplication.ui.admin.AdminRecordCategory
import com.example.myapplication.ui.admin.AdminRecordsScreen
import com.example.myapplication.ui.admin.AdminSchedulePlannerScreen
import com.example.myapplication.ui.admin.AdminScannerScreen
import com.example.myapplication.ui.admin.AdminToolDetailPageHost
import com.example.myapplication.ui.admin.AdminToolPageId
import com.example.myapplication.ui.admin.AdminToolRouteRequest
import com.example.myapplication.ui.admin.ResolvedScannedStudent
import com.example.myapplication.ui.faculty.FacultyClassWorkspaceScreen
import com.example.myapplication.ui.faculty.FacultyClassesScreen
import com.example.myapplication.ui.faculty.FacultyGlobalSearchSheet
import com.example.myapplication.ui.faculty.FacultyGradingScreen
import com.example.myapplication.ui.faculty.FacultyHomeScreen
import com.example.myapplication.ui.faculty.FacultyInboxScreen
import com.example.myapplication.ui.profile.StudentHelpDeskSheet
import com.example.myapplication.ui.student.StudentAlumniServicesScreen
import com.example.myapplication.ui.student.StudentClassWorkspaceScreen
import com.example.myapplication.ui.student.StudentContinuingEnrollmentSheet
import com.example.myapplication.ui.student.StudentFinanceScreen
import com.example.myapplication.ui.student.StudentGlobalSearchSheet
import com.example.myapplication.ui.student.StudentGradesScreen
import com.example.myapplication.ui.student.StudentHomeScreen
import com.example.myapplication.ui.student.StudentScheduleScreen
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape

/**
 * Lightweight session state hoisted above the Portal/Profile destination switch so opening
 * settings and pressing Back returns the user to the exact tab, section, and edits in progress.
 */
class PortalSessionState {
    var selectedTabIndex by mutableIntStateOf(0)
    var selectedFacultySectionCode by mutableStateOf<String?>(null)
    var selectedFacultyClassId by mutableStateOf<Long?>(null)
    var selectedFacultyPostId by mutableStateOf<Long?>(null)
    var selectedStudentClassId by mutableStateOf<Long?>(null)
    var selectedStudentPostId by mutableStateOf<Long?>(null)
    var studentClassworkRefreshNonce by mutableIntStateOf(0)
    var readMessageSubjects by mutableStateOf<Set<String>>(emptySet())
    var unreadOverrideSubjects by mutableStateOf<Set<String>>(emptySet())
    var gradingOverrides by mutableStateOf<Map<String, Pair<GradingStatus, String?>>>(emptyMap())
    var attendanceMarks by mutableStateOf<Map<String, String>>(emptyMap())
    var completedDeadlines by mutableStateOf<Set<String>>(emptySet())
    var contactedStudents by mutableStateOf<Set<String>>(emptySet())
    var sensitiveAreaUnlocked by mutableStateOf(false)
    var sentReplies by mutableStateOf<Map<String, List<String>>>(emptyMap())
    var adminApprovalDecisions by mutableStateOf<Map<String, Triple<AdminApprovalStatus, Boolean, String?>>>(emptyMap())
    var adminGateScans by mutableStateOf<List<GateScanRecord>>(emptyList())
    var adminBroadcasts by mutableStateOf<List<AdminBroadcastItem>>(emptyList())
    var adminIncidents by mutableStateOf<List<FieldIncidentReport>>(emptyList())
    var adminUserSuspensionOverrides by mutableStateOf<Map<String, Boolean>>(emptyMap())
    var adminRevokedTokenUsers by mutableStateOf<Set<String>>(emptySet())
    var adminTicketStatusOverrides by mutableStateOf<Map<String, AdminTicketStatus>>(emptyMap())
    var adminTicketAddedReplies by mutableStateOf<Map<String, List<AdminTicketReply>>>(emptyMap())
    var adminFeatureToggleOverrides by mutableStateOf<Map<String, Boolean>>(emptyMap())
    var adminMaintenanceModeOverride by mutableStateOf<Boolean?>(null)
    var adminFailedJobsOverride by mutableStateOf<Int?>(null)
    var adminScannedStudentFilter by mutableStateOf<ResolvedScannedStudent?>(null)
    var adminActiveCheckpoint by mutableStateOf(AdminScanTransactionType.GateEntry)
    var adminDeductedTotal by mutableStateOf(0.0)
    var adminSelectedRecordCategory by mutableStateOf(AdminRecordCategory.Students)
    var adminScheduleDayFilter by mutableStateOf("All")
    var adminRecordInitialQuery by mutableStateOf("")
    val notifications = NotificationInboxState()
    var adminFocusedInboxKey by mutableStateOf<String?>(null)
    var studentFinanceOpenRequests by mutableStateOf(false)
    var selectedScheduleDayOverride by mutableStateOf<ClassDay?>(null)
    var selectedScheduleCourseCode by mutableStateOf<String?>(null)

    fun applyScheduleDeepLink(day: ClassDay?, courseCode: String?) {
        selectedScheduleDayOverride = day
        selectedScheduleCourseCode = courseCode?.takeIf { it.isNotBlank() }
    }

    fun consumeScheduleDeepLinkOverride() {
        selectedScheduleDayOverride = null
        selectedScheduleCourseCode = null
    }

    fun setUserSuspended(userId: String, suspended: Boolean) {
        adminUserSuspensionOverrides = adminUserSuspensionOverrides + (userId to suspended)
        if (suspended) adminRevokedTokenUsers = adminRevokedTokenUsers + userId
    }

    fun markUserTokensRevoked(userId: String) {
        adminRevokedTokenUsers = adminRevokedTokenUsers + userId
    }

    fun applyAdminUserOverrides(users: List<AdminManagedUser>): List<AdminManagedUser> = users.map { u ->
        val suspended = adminUserSuspensionOverrides[u.id] ?: u.isSuspended
        val tokens = if (u.id in adminRevokedTokenUsers) 0 else u.activeTokens
        u.copy(
            isSuspended = suspended,
            isOnline = if (suspended || u.id in adminRevokedTokenUsers) false else u.isOnline,
            activeTokens = tokens,
        )
    }

    fun setAdminTicketStatus(ticketId: String, status: AdminTicketStatus) {
        adminTicketStatusOverrides = adminTicketStatusOverrides + (ticketId to status)
    }

    fun addAdminTicketReply(ticketId: String, reply: AdminTicketReply) {
        val current = adminTicketAddedReplies[ticketId].orEmpty()
        adminTicketAddedReplies = adminTicketAddedReplies + (ticketId to (current + reply))
    }

    fun applyAdminTicketOverrides(tickets: List<AdminHelpTicket>): List<AdminHelpTicket> = tickets.map { t ->
        val status = adminTicketStatusOverrides[t.id] ?: t.status
        val extraReplies = adminTicketAddedReplies[t.id].orEmpty()
        t.copy(status = status, replies = t.replies + extraReplies)
    }

    fun setFeatureToggle(key: String, enabled: Boolean) {
        adminFeatureToggleOverrides = adminFeatureToggleOverrides + (key to enabled)
    }

    fun applyFeatureToggleOverrides(toggles: List<AdminFeatureToggle>): List<AdminFeatureToggle> = toggles.map { t ->
        val override = adminFeatureToggleOverrides[t.key] ?: return@map t
        t.copy(enabled = override)
    }

    fun updateAdminApproval(
        id: String,
        status: AdminApprovalStatus,
        signedByBiometric: Boolean,
        note: String?,
    ) {
        adminApprovalDecisions = adminApprovalDecisions + (id to Triple(status, signedByBiometric, note))
    }

    fun applyAdminApprovals(items: List<AdminApprovalItem>): List<AdminApprovalItem> = items.map { item ->
        val decision = adminApprovalDecisions[item.id] ?: return@map item
        item.copy(
            status = decision.first,
            signedByBiometric = decision.second,
            decisionNote = decision.third ?: item.decisionNote,
        )
    }

    fun addGateScan(record: GateScanRecord) {
        adminGateScans = listOf(record) + adminGateScans
    }

    fun addAdminBroadcast(item: AdminBroadcastItem) {
        adminBroadcasts = listOf(item) + adminBroadcasts
    }

    fun addAdminIncident(report: FieldIncidentReport) {
        adminIncidents = listOf(report) + adminIncidents
    }

    fun addReply(subject: String, reply: String) {
        val clean = reply.trim()
        if (clean.isEmpty()) return
        val existing = sentReplies[subject].orEmpty()
        sentReplies = sentReplies + (subject to (existing + clean))
        markRead(subject)
    }

    fun isUnread(subject: String, defaultUnread: Boolean): Boolean = when {
        subject in unreadOverrideSubjects -> true
        subject in readMessageSubjects -> false
        else -> defaultUnread
    }

    fun markRead(subject: String) {
        unreadOverrideSubjects = unreadOverrideSubjects - subject
        readMessageSubjects = readMessageSubjects + subject
    }

    fun markUnread(subject: String) {
        readMessageSubjects = readMessageSubjects - subject
        unreadOverrideSubjects = unreadOverrideSubjects + subject
    }

    fun gradingKey(item: GradingItem): String = "${item.sectionCode}|${item.activity}|${item.student}"

    fun updateGrade(item: GradingItem, status: GradingStatus, note: String?) {
        gradingOverrides = gradingOverrides + (gradingKey(item) to (status to note))
    }

    private fun attendanceKey(sectionCode: String, studentId: String): String = "$sectionCode|$studentId"

    fun attendanceFor(sectionCode: String, studentId: String): String =
        attendanceMarks[attendanceKey(sectionCode, studentId)] ?: "Unmarked"

    fun cycleAttendance(
        sectionCode: String,
        studentId: String,
        includeExcused: Boolean = false,
    ) {
        val key = attendanceKey(sectionCode, studentId)
        val next = when (attendanceMarks[key]) {
            null -> "Present"
            "Present" -> "Late"
            "Late" -> "Absent"
            "Absent" -> if (includeExcused) "Excused" else "Present"
            else -> "Present"
        }
        attendanceMarks = attendanceMarks + (key to next)
    }

    fun setAttendance(sectionCode: String, studentId: String, status: String) {
        attendanceMarks = attendanceMarks + (attendanceKey(sectionCode, studentId) to status)
    }

    fun hydrateAttendance(sectionCode: String, marksByStudentId: Map<String, String>) {
        if (marksByStudentId.isEmpty()) return
        attendanceMarks = attendanceMarks + marksByStudentId.mapKeys { (studentId, _) ->
            attendanceKey(sectionCode, studentId)
        }
    }

    fun markAllPresent(section: FacultySection) {
        attendanceMarks = attendanceMarks + section.roster.associate {
            attendanceKey(section.code, it.id) to "Present"
        }
    }

    fun toggleDeadline(label: String) {
        completedDeadlines = if (label in completedDeadlines) {
            completedDeadlines - label
        } else {
            completedDeadlines + label
        }
    }

    fun toggleStudentContacted(studentId: String) {
        contactedStudents = if (studentId in contactedStudents) {
            contactedStudents - studentId
        } else {
            contactedStudents + studentId
        }
    }

    fun applyTo(data: FacultyPortalData): FacultyPortalData = data.copy(
        gradingQueue = data.gradingQueue.map { item ->
            val override = gradingOverrides[gradingKey(item)] ?: return@map item
            item.copy(
                status = override.first,
                note = override.second?.takeIf { it.isNotBlank() } ?: item.note,
            )
        },
        messages = data.messages.map { msg ->
            msg.copy(unread = isUnread(msg.subject, msg.unread))
        },
    )
}

fun tabsFor(
    role: PortalRole,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    isGraduatedStudent: Boolean = false,
): List<PortalTab> = when (role) {
    PortalRole.Student -> if (isGraduatedStudent) {
        buildList {
            add(PortalTab.StudentHome)
            if (institution.supports(KoCapabilities.STUDENT_GRADES)) add(PortalTab.StudentRecords)
            add(PortalTab.StudentServices)
            if (institution.supports(KoCapabilities.STUDENT_FINANCE)) add(PortalTab.StudentFinance)
        }
    } else {
        buildList {
            add(PortalTab.StudentHome)
            if (institution.supports(KoCapabilities.STUDENT_SCHEDULE)) add(PortalTab.StudentSchedule)
            if (institution.supports(KoCapabilities.STUDENT_GRADES)) add(PortalTab.StudentGrades)
            if (institution.supports(KoCapabilities.STUDENT_FINANCE)) add(PortalTab.StudentFinance)
        }
    }

    PortalRole.Faculty -> buildList {
        add(PortalTab.FacultyHome)
        add(PortalTab.FacultyClasses)
        if (institution.supports(KoCapabilities.FACULTY_GRADING)) add(PortalTab.FacultyGrading)
        add(PortalTab.FacultyInbox)
    }

    PortalRole.Admin -> listOf(
        PortalTab.AdminOverview,
        PortalTab.AdminApprovals,
        PortalTab.AdminSchedules,
        PortalTab.AdminRecords,
        PortalTab.AdminOps,
    )
}

/**
 * The signed-in portal. The app bar carries the brand and the avatar shortcut to settings, the
 * content fades and rises between sections, and the floating dock keeps the four destinations
 * within thumb reach.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalScreen(
    account: PortalAccount,
    onOpenProfile: () -> Unit,
    onOpenDocuments: (() -> Unit)? = null,
    userAvatarUrl: String? = null,
    localAvatarBytes: ByteArray? = null,
    portalState: PortalSessionState = remember(account.id) { PortalSessionState() },
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    preferences: AppPreferences = remember { InMemoryAppPreferences() },
    biometricLockEnabled: Boolean = false,
    notifyClassesEnabled: Boolean = true,
    onBiometricLockChange: (Boolean) -> Unit = {},
    studentData: StudentPortalData = SampleStudentPortal,
    facultyDataOverride: FacultyPortalData? = null,
    adminDataOverride: AdminPortalData? = null,
    authToken: String? = null,
    syncState: PortalSyncState = PortalSyncState.Demo,
    offlineOnlyMode: Boolean = false,
    onToggleOfflineMode: (Boolean) -> Unit = {},
    lastSyncedAt: String? = null,
    onRetrySync: () -> Unit = {},
    onSilentPortalRefresh: () -> Unit = {},
    mutationQueue: OfflineMutationQueueController? = null,
    pendingPushTarget: PushDeepLinkTarget? = null,
    onConsumePushTarget: () -> Unit = {},
    pendingIncomingShare: IncomingSharePayload? = null,
    onConsumeIncomingShare: () -> Unit = {},
    onSwitchWorkspaceRole: ((PortalRole) -> Unit)? = null,
    onSignInAgain: (() -> Unit)? = null,
    mutationScope: CoroutineScope? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val facultyData = portalState.applyTo(facultyDataOverride ?: SampleFacultyPortal)
    val adminData = adminDataOverride ?: SampleAdminPortal
    val isGraduatedStudent = account.role == PortalRole.Student && studentData.isGraduated
    val tabs = remember(account.role, institution.capabilities, adminData.permissions, isGraduatedStudent) {
        val base = tabsFor(account.role, institution, isGraduatedStudent = isGraduatedStudent)
        if (account.role != PortalRole.Admin) {
            base
        } else {
            base.filter { tab ->
                when (tab) {
                    PortalTab.AdminOverview -> true
                    PortalTab.AdminApprovals -> adminData.hasAnyPermission(
                        AdminPermission.MANAGE_APPROVALS,
                        AdminPermission.MANAGE_TICKETS,
                        AdminPermission.MANAGE_TUITION_REQUESTS,
                    )
                    PortalTab.AdminSchedules -> adminData.hasAnyPermission(
                        AdminPermission.MANAGE_SCHEDULES,
                        AdminPermission.MANAGE_CLASSES,
                    )
                    PortalTab.AdminRecords -> adminData.hasAnyPermission(
                        AdminPermission.MANAGE_STUDENTS,
                        AdminPermission.MANAGE_CLASSES,
                        AdminPermission.MANAGE_SCHEDULES,
                        AdminPermission.MANAGE_DOCUMENTS,
                        AdminPermission.MANAGE_HOLDS,
                        AdminPermission.VIEW_FINANCE,
                        AdminPermission.RECORD_PAYMENTS,
                        AdminPermission.MANAGE_FACULTY,
                        AdminPermission.MANAGE_DEPARTMENTS,
                        AdminPermission.MANAGE_ROOMS,
                        AdminPermission.MANAGE_EVENTS,
                        AdminPermission.MANAGE_USERS,
                    )
                    PortalTab.AdminOps -> true
                    else -> true
                }
            }.ifEmpty { listOf(PortalTab.AdminOverview) }
        }
    }
    val selectedTab = tabs[portalState.selectedTabIndex.coerceIn(0, tabs.lastIndex)]
    val isSensitiveTab = selectedTab == PortalTab.StudentGrades ||
        selectedTab == PortalTab.StudentRecords ||
        selectedTab == PortalTab.StudentFinance ||
        selectedTab == PortalTab.FacultyGrading ||
        selectedTab == PortalTab.AdminApprovals
    var showCampusId by rememberSaveable { mutableStateOf(false) }
    var showNotificationsSheet by rememberSaveable { mutableStateOf(false) }
    var showStudentGlobalSearch by rememberSaveable { mutableStateOf(false) }
    var showFacultyGlobalSearch by rememberSaveable { mutableStateOf(false) }
    var showAdminGlobalSearch by rememberSaveable { mutableStateOf(false) }
    var biometricStatus by remember { mutableStateOf<String?>(null) }
    var inspectedSyncError by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedErrorRetry by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showStudentHelpDesk by rememberSaveable { mutableStateOf(false) }
    var showContinuingEnrollmentSheet by rememberSaveable { mutableStateOf(false) }
    var showRoleAiCopilot by rememberSaveable { mutableStateOf(false) }
    var showStudentLoadChanges by rememberSaveable { mutableStateOf(false) }
    var showGuardianCompanion by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val actionScope = mutationScope ?: scope
    val snackbarHostState = remember { SnackbarHostState() }
    val notifState = portalState.notifications
    val isLiveSession = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    val isLiveNotifications = isLiveSession && !offlineOnlyMode
    val notifSessionKey = if (isLiveSession) "${institution.serverUrl.trim().trimEnd('/')}|${authToken.hashCode()}" else null
    notifState.ensureInitialized(isLiveSession = isLiveSession, currentSessionKey = notifSessionKey)

    var studentClassesOverview by remember(account.id, institution.serverUrl, authToken, institution.isDemo) {
        mutableStateOf<StudentClassesOverview?>(
            if (account.role == PortalRole.Student && institution.isDemo && institution.supports(KoCapabilities.LMS_CLASSROOM)) {
                SampleStudentClasswork.sampleOverview(studentData)
            } else {
                null
            },
        )
    }

    LaunchedEffect(
        account.role,
        isLiveSession,
        offlineOnlyMode,
        institution.isDemo,
        institution.serverUrl,
        authToken,
        portalState.studentClassworkRefreshNonce,
        studentData.dueSoon,
    ) {
        if (account.role != PortalRole.Student || !institution.supports(KoCapabilities.LMS_CLASSROOM)) return@LaunchedEffect
        if (institution.isDemo) {
            studentClassesOverview = SampleStudentClasswork.sampleOverview(studentData)
            return@LaunchedEffect
        }
        if (isLiveSession && !offlineOnlyMode && (studentData.dueSoon.isEmpty() || portalState.studentClassworkRefreshNonce > 0)) {
            when (val res = fetchStudentClassesOverview(institution.serverUrl, authToken!!)) {
                is KoApiResult.Success -> studentClassesOverview = res.value
                is KoApiResult.Failure -> Unit
            }
        }
    }

    val effectiveStudentData = remember(studentData, studentClassesOverview) {
        if (studentClassesOverview != null) {
            studentData.copy(dueSoon = studentClassesOverview!!.dueSoon)
        } else {
            studentData
        }
    }

    // Mirror student due-soon LMS items into preferences so home-screen Study Planner widgets stay fresh.
    // Once studentClassesOverview has loaded, even an empty list is authoritative (clears submitted items).
    LaunchedEffect(account.role, effectiveStudentData.dueSoon, studentClassesOverview, isLiveSession) {
        if (account.role != PortalRole.Student) return@LaunchedEffect
        if (studentClassesOverview != null || effectiveStudentData.dueSoon.isNotEmpty() || !isLiveSession) {
            preferences.cachedStudentDueSoonJson = serializeStudentDueSoonCache(effectiveStudentData.dueSoon)
            KoWidgetBridge.refreshAll()
        }
    }

    // Mirror Notification Center unread count & top items into preferences for widget alert badges.
    LaunchedEffect(notifState.unreadCount, notifState.items) {
        val summary = WidgetNoticeSummary(
            unreadCount = notifState.unreadCount,
            items = notifState.items.take(6).map { item ->
                WidgetNoticeItem(
                    id = item.id,
                    title = item.title,
                    subtitle = item.message.ifBlank { item.createdAt },
                    badge = if (item.isUnread) "New" else "",
                    unread = item.isUnread,
                )
            },
        )
        preferences.cachedNotificationSummaryJson = serializeNotificationSummaryCache(summary)
        KoWidgetBridge.refreshAll()
    }

    // Track local per-device daily Gate Scanner check-in count for Admin widgets (server field is 0).
    var lastRecordedGateScanCount by remember(account.id) { mutableIntStateOf(portalState.adminGateScans.size) }
    LaunchedEffect(account.role, portalState.adminGateScans.size) {
        if (account.role != PortalRole.Admin) return@LaunchedEffect
        val delta = portalState.adminGateScans.size - lastRecordedGateScanCount
        if (delta > 0) {
            lastRecordedGateScanCount = portalState.adminGateScans.size
            preferences.localGateScanCounter = incrementLocalGateScanCounter(
                current = preferences.localGateScanCounter,
                todayIsoDate = KoWidgetBridge.todayIsoDate(),
                delta = delta,
            )
            KoWidgetBridge.refreshAll()
        }
    }

    var notifRefreshNonce by remember { mutableIntStateOf(0) }
    val fcmRefreshPulse by KoNotificationEvents.refreshPulse.collectAsState()

    fun fetchNotificationsPage(
        page: Int = 1,
        append: Boolean = false,
        targetFilter: NotificationFilter = notifState.filter,
    ) {
        val token = authToken?.takeIf { it.isNotBlank() } ?: return
        if (!isLiveNotifications) return
        val (myFetchGen, startMutationGen) = notifState.beginFetch(append = append)
        actionScope.launch {
            val res = fetchNotificationInbox(
                serverUrl = institution.serverUrl,
                bearerToken = token,
                status = targetFilter.apiStatus,
                perPage = 30,
                page = page,
            )
            notifState.applyFetchResult(
                result = res,
                requestedFilter = targetFilter,
                page = page,
                append = append,
                myFetchGen = myFetchGen,
                startMutationGen = startMutationGen,
            )
        }
    }

    LaunchedEffect(isLiveNotifications, authToken, institution.serverUrl, notifRefreshNonce) {
        if (!isLiveNotifications || authToken.isNullOrBlank()) return@LaunchedEffect
        fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
    }

    LaunchedEffect(fcmRefreshPulse, isLiveNotifications) {
        if (fcmRefreshPulse > 0 && isLiveNotifications) {
            notifRefreshNonce++
        }
    }

    // Automatically register this device's Firebase push token + notification preferences when signed in to a live campus
    LaunchedEffect(
        isLiveNotifications,
        authToken,
        institution.serverUrl,
        notifyClassesEnabled,
        preferences.notifyGrades,
        preferences.notifyAnnouncements,
        preferences.notifyDues,
        preferences.notifyLms,
        preferences.reminderMinutesBefore,
        preferences.quietHoursStart,
        preferences.quietHoursEnd,
    ) {
        if (!isLiveNotifications || authToken.isNullOrBlank()) return@LaunchedEffect
        if (account.role == PortalRole.Admin) {
            platformActions.syncNotifications(
                config = NotificationSyncConfig(
                    notifyClasses = false,
                    notifyGrades = preferences.notifyGrades,
                    notifyAnnouncements = preferences.notifyAnnouncements,
                    notifyDues = false,
                    isFaculty = false,
                    nextClassTitle = null,
                    nextClassRoom = null,
                    nextClassStart = null,
                    tuitionDue = null,
                    financeEnabled = false,
                    reminderMinutesBefore = preferences.reminderMinutesBefore,
                ),
                requestPermissionIfNeeded = true,
            )
        }
        registerPushDeviceToken(
            serverUrl = institution.serverUrl,
            bearerToken = authToken,
            classRemindersEnabled = notifyClassesEnabled,
            reminderMinutesBefore = preferences.reminderMinutesBefore,
            gradesNotificationsEnabled = preferences.notifyGrades,
            announcementsNotificationsEnabled = preferences.notifyAnnouncements,
            duesNotificationsEnabled = preferences.notifyDues,
            lmsNotificationsEnabled = preferences.notifyLms,
            quietHoursStart = preferences.quietHoursStart,
            quietHoursEnd = preferences.quietHoursEnd,
        )
    }

    // Automatically schedule exact weekly on-device class reminders + 7:00 AM "Classes Today" briefings + LMS 24h/2h alarms.
    // Safety guard: never schedule class alarms when the student is not officially enrolled this term.
    LaunchedEffect(
        account.role,
        effectiveStudentData.courses,
        effectiveStudentData.dueSoon,
        effectiveStudentData.isEnrolledCurrentTerm,
        effectiveStudentData.financeEnabled,
        effectiveStudentData.tuitionBalance,
        facultyData.sections,
        notifyClassesEnabled,
        preferences.notifyGrades,
        preferences.notifyAnnouncements,
        preferences.notifyDues,
        preferences.notifyLms,
        preferences.reminderMinutesBefore,
    ) {
        when (account.role) {
            PortalRole.Student -> {
                val allSessions = if (effectiveStudentData.isEnrolledCurrentTerm) {
                    effectiveStudentData.courses.flatMap { course ->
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
                } else {
                    emptyList()
                }
                val deadlineSpecs = if (preferences.notifyLms && effectiveStudentData.isEnrolledCurrentTerm) {
                    effectiveStudentData.dueSoon.mapNotNull { item ->
                        val iso = item.dueAt?.takeIf { it.isNotBlank() }
                            ?: item.dueDate?.takeIf { it.isNotBlank() }
                            ?: return@mapNotNull null
                        CalendarDeadlineEventSpec(
                            eventKey = "${item.classId}-${item.postId}",
                            title = item.title,
                            courseCode = item.subjectCode,
                            description = if (item.section.isNotBlank()) "Section ${item.section}" else "",
                            dueAtIso = iso,
                            totalPoints = item.totalPoints,
                            postTypeLabel = item.type.label,
                        )
                    }
                } else {
                    emptyList()
                }
                val firstSession = allSessions.firstOrNull()
                val effectiveNotifyClasses = notifyClassesEnabled && effectiveStudentData.isEnrolledCurrentTerm
                platformActions.syncNotifications(
                    config = NotificationSyncConfig(
                        notifyClasses = effectiveNotifyClasses,
                        notifyGrades = preferences.notifyGrades,
                        notifyAnnouncements = preferences.notifyAnnouncements,
                        notifyDues = preferences.notifyDues,
                        isFaculty = false,
                        nextClassTitle = firstSession?.let { "${it.courseCode} ${it.courseTitle}" },
                        nextClassRoom = firstSession?.room,
                        nextClassStart = firstSession?.startTime,
                        tuitionDue = effectiveStudentData.tuitionBalance,
                        financeEnabled = effectiveStudentData.financeEnabled,
                        reminderMinutesBefore = preferences.reminderMinutesBefore,
                        classSessions = allSessions,
                        deadlineSpecs = deadlineSpecs,
                    ),
                    requestPermissionIfNeeded = (allSessions.isNotEmpty() && effectiveNotifyClasses) || deadlineSpecs.isNotEmpty(),
                )
            }

            PortalRole.Faculty -> {
                val facultySessions = facultyData.sections.flatMap { section ->
                    section.sessions.map { session ->
                        ScheduledClassReminderSpec(
                            day = session.day,
                            courseCode = section.code,
                            courseTitle = section.title,
                            startTime = session.start,
                            endTime = session.end,
                            room = session.room.ifBlank { section.room },
                        )
                    }
                }
                val firstSession = facultySessions.firstOrNull()
                platformActions.syncNotifications(
                    config = NotificationSyncConfig(
                        notifyClasses = notifyClassesEnabled && facultySessions.isNotEmpty(),
                        notifyGrades = preferences.notifyGrades,
                        notifyAnnouncements = preferences.notifyAnnouncements,
                        notifyDues = preferences.notifyDues,
                        isFaculty = true,
                        nextClassTitle = firstSession?.let { "${it.courseCode} ${it.courseTitle}" },
                        nextClassRoom = firstSession?.room,
                        nextClassStart = firstSession?.startTime,
                        tuitionDue = null,
                        financeEnabled = false,
                        reminderMinutesBefore = preferences.reminderMinutesBefore,
                        classSessions = facultySessions,
                    ),
                    requestPermissionIfNeeded = notifyClassesEnabled && facultySessions.isNotEmpty(),
                )
            }

            PortalRole.Admin -> Unit
        }
    }

    // Automatically reconcile synced device calendar events whenever the student schedule changes
    LaunchedEffect(account.role, effectiveStudentData, preferences.calendarAutoSyncEnabled) {
        if (account.role != PortalRole.Student || !effectiveStudentData.isEnrolledCurrentTerm) return@LaunchedEffect
        if (!preferences.calendarAutoSyncEnabled || !platformActions.hasCalendarPermission()) return@LaunchedEffect
        val series = buildStudentRecurringSeries(effectiveStudentData)
        val deadlineSpecs = effectiveStudentData.dueSoon.mapNotNull { item ->
            val iso = item.dueAt?.takeIf { it.isNotBlank() }
                ?: item.dueDate?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            CalendarDeadlineEventSpec(
                eventKey = "${item.classId}-${item.postId}",
                title = item.title,
                courseCode = item.subjectCode,
                description = if (item.section.isNotBlank()) "Section ${item.section}" else "",
                dueAtIso = iso,
                totalPoints = item.totalPoints,
                postTypeLabel = item.type.label,
            )
        }
        if (series.isEmpty() && deadlineSpecs.isEmpty()) return@LaunchedEffect
        val termKey = studentScheduleTermKey(effectiveStudentData)
        val scheduleHash = computeStudentScheduleSyncHash(effectiveStudentData)
        if (preferences.calendarSyncedTermKey == termKey && preferences.calendarSyncedHash == scheduleHash) {
            return@LaunchedEffect
        }
        platformActions.syncSemesterScheduleToCalendar(
            termKey = termKey,
            termLabel = effectiveStudentData.term,
            series = series,
            targetCalendarId = preferences.calendarTargetId.takeIf { it > 0L },
            reminderMinutes = preferences.calendarReminderMinutes,
            termStartDateIso = effectiveStudentData.termStartDate,
            deadlines = deadlineSpecs,
        ).onSuccess { summary ->
            preferences.calendarTargetId = summary.calendarId
            preferences.calendarSyncedTermKey = termKey
            preferences.calendarSyncedHash = scheduleHash
            preferences.calendarLastSyncedLabel = summary.syncedAtLabel
        }
    }

    LaunchedEffect(isLiveNotifications, authToken, institution.serverUrl, notifState.pusherConfig) {
        if (!isLiveNotifications || authToken.isNullOrBlank() || !notifState.pusherConfig.isUsable) {
            notifState.pusherState = PusherConnectionState.Disabled
            return@LaunchedEffect
        }
        runPusherNotificationStream(
            serverUrl = institution.serverUrl,
            bearerToken = authToken,
            config = notifState.pusherConfig,
            onStateChange = { state -> notifState.pusherState = state },
            onNotificationEvent = { incoming ->
                if (incoming != null) {
                    notifState.applyRealtimeIncoming(incoming)
                    val combinedType = "${incoming.type.lowercase()} ${incoming.notificationType.lowercase()}"
                    val channel = when {
                        combinedType.contains("classreminder") ||
                            combinedType.contains("class_reminder") ||
                            combinedType.contains("schedule") -> "ko_classes"
                        combinedType.contains("tuition") || combinedType.contains("finance") -> "ko_finance"
                        else -> "ko_academic"
                    }
                    val categoryAllowed = when {
                        channel == "ko_classes" -> preferences.notifyClasses
                        channel == "ko_finance" -> preferences.notifyDues
                        combinedType.contains("grade") -> preferences.notifyGrades
                        combinedType.contains("lms") || combinedType.contains("submission") || combinedType.contains("comment") -> preferences.notifyLms
                        else -> preferences.notifyAnnouncements
                    }
                    val allowAlert = categoryAllowed &&
                        !isWithinQuietHoursNow(preferences.quietHoursStart, preferences.quietHoursEnd)
                    if (allowAlert) {
                        platformActions.postRealtimeNotification(
                            title = incoming.title,
                            body = incoming.message.ifBlank { "Open KoAkademy to view details." },
                            channelId = channel,
                            extras = buildMap {
                                put("channel_id", channel)
                                val nType = incoming.notificationType.ifBlank { incoming.type }
                                if (nType.isNotBlank()) put("type", nType)
                                if (incoming.id.isNotBlank()) put("notification_id", incoming.id)
                            },
                        )
                    }
                    if (!showNotificationsSheet && allowAlert) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = if (incoming.message.isNotBlank()) {
                                    "${incoming.title} · ${incoming.message}"
                                } else {
                                    incoming.title
                                },
                            )
                        }
                    }
                }
                notifRefreshNonce++
            },
        )
    }

    val privacyLocked = biometricLockEnabled && !portalState.sensitiveAreaUnlocked
    val pendingAdminApprovals = portalState.applyAdminApprovals(adminData.approvals)
        .count { it.status == AdminApprovalStatus.Pending }
    val openAdminTickets = portalState.applyAdminTicketOverrides(adminData.tickets)
        .count { it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress }
    val badges = when (account.role) {
        PortalRole.Faculty -> mapOf(
            PortalTab.FacultyGrading to facultyData.pendingGrading,
            PortalTab.FacultyInbox to facultyData.unreadMessages,
        )
        PortalRole.Admin -> mapOf(
            PortalTab.AdminApprovals to (pendingAdminApprovals + openAdminTickets),
        )
        PortalRole.Student -> emptyMap()
    }

    fun openTab(tab: PortalTab) {
        val resolvedTab = if (isGraduatedStudent && (tab == PortalTab.StudentGrades || tab == PortalTab.StudentSchedule)) {
            PortalTab.StudentRecords
        } else {
            tab
        }
        val index = tabs.indexOf(resolvedTab)
        if (index >= 0) {
            if (resolvedTab != PortalTab.FacultyClasses) {
                portalState.selectedFacultySectionCode = null
            }
            portalState.selectedTabIndex = index
        }
    }

    fun openFacultySection(code: String) {
        portalState.selectedFacultySectionCode = code
        openTab(PortalTab.FacultyClasses)
    }

    var activeAdminToolPageName by rememberSaveable { mutableStateOf<String?>(null) }
    var adminToolInitialCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var adminToolInitialQuery by rememberSaveable { mutableStateOf("") }
    var adminToolInitialRequestId by rememberSaveable { mutableStateOf<Long?>(null) }

    fun openAdminToolPage(request: AdminToolRouteRequest) {
        activeAdminToolPageName = request.page.name
        adminToolInitialCategory = request.initialCategory
        adminToolInitialQuery = request.initialQuery
        adminToolInitialRequestId = request.initialRequestId
    }

    fun openAdminPushStudio(initialCategory: String? = null) {
        openAdminToolPage(
            AdminToolRouteRequest(
                page = AdminToolPageId.PushStudio,
                initialCategory = initialCategory,
            ),
        )
    }

    fun openAdminTuitionQueue(requestId: Long? = null) {
        openAdminToolPage(
            AdminToolRouteRequest(
                page = AdminToolPageId.TuitionQueue,
                initialRequestId = requestId,
            ),
        )
    }

    // Push Notification Deep Linking: route directly to Inbox item, Tuition Queue, Finance, or Notification Center
    LaunchedEffect(pendingPushTarget, account.role, tabs) {
        val target = pendingPushTarget ?: return@LaunchedEffect

        fun dismissOverlays() {
            showCampusId = false
            showNotificationsSheet = false
            showStudentGlobalSearch = false
            showContinuingEnrollmentSheet = false
        }

        fun clearWorkspaces() {
            portalState.selectedStudentClassId = null
            portalState.selectedStudentPostId = null
            portalState.selectedFacultyClassId = null
            portalState.selectedFacultyPostId = null
        }

        dismissOverlays()
        if (target !is PushDeepLinkTarget.StudentClasswork) {
            clearWorkspaces()
        }
        if (target !is PushDeepLinkTarget.AdminTool && target !is PushDeepLinkTarget.AdminTuitionQueue) {
            activeAdminToolPageName = null
        }

        when (target) {
            is PushDeepLinkTarget.NotificationCenter -> {
                notifState.dismissStatus()
                showNotificationsSheet = true
                if (isLiveNotifications) notifRefreshNonce++
            }
            is PushDeepLinkTarget.StudentFinance -> {
                if (account.role == PortalRole.Student) {
                    portalState.studentFinanceOpenRequests = target.openRequestsTab
                    openTab(PortalTab.StudentFinance)
                } else if (account.role == PortalRole.Admin && adminData.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                    openAdminTuitionQueue()
                } else {
                    showNotificationsSheet = true
                }
            }
            PushDeepLinkTarget.StudentGrades -> {
                if (account.role == PortalRole.Student) {
                    openTab(PortalTab.StudentGrades)
                } else {
                    showNotificationsSheet = true
                }
            }
            PushDeepLinkTarget.StudentSchedule -> {
                when (account.role) {
                    PortalRole.Student -> {
                        portalState.consumeScheduleDeepLinkOverride()
                        openTab(PortalTab.StudentSchedule)
                    }
                    PortalRole.Faculty -> openTab(PortalTab.FacultyClasses)
                    PortalRole.Admin -> openTab(PortalTab.AdminSchedules)
                }
            }
            is PushDeepLinkTarget.StudentScheduleDay -> {
                when (account.role) {
                    PortalRole.Student -> {
                        portalState.applyScheduleDeepLink(target.day, target.courseCode)
                        openTab(PortalTab.StudentSchedule)
                    }
                    PortalRole.Faculty -> openTab(PortalTab.FacultyClasses)
                    PortalRole.Admin -> openTab(PortalTab.AdminSchedules)
                }
            }
            is PushDeepLinkTarget.AdminInbox -> {
                if (account.role == PortalRole.Admin) {
                    activeAdminToolPageName = null
                    portalState.adminFocusedInboxKey = target.approvalId?.let { "A:$it" }
                        ?: target.ticketId?.let { "T:$it" }
                    openTab(PortalTab.AdminApprovals)
                } else {
                    showNotificationsSheet = true
                }
            }
            is PushDeepLinkTarget.AdminTuitionQueue -> {
                if (account.role == PortalRole.Admin && adminData.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                    openAdminTuitionQueue(target.requestId)
                } else if (account.role == PortalRole.Student) {
                    activeAdminToolPageName = null
                    portalState.studentFinanceOpenRequests = true
                    openTab(PortalTab.StudentFinance)
                } else {
                    activeAdminToolPageName = null
                    showNotificationsSheet = true
                }
            }
            PushDeepLinkTarget.OpenCampusId -> {
                showCampusId = true
            }
            is PushDeepLinkTarget.StudentClasswork -> {
                if (account.role == PortalRole.Student) {
                    if (target.classId != null && institution.supports(KoCapabilities.LMS_CLASSROOM)) {
                        portalState.selectedFacultyClassId = null
                        portalState.selectedFacultyPostId = null
                        portalState.selectedStudentClassId = target.classId
                        portalState.selectedStudentPostId = target.postId
                    } else {
                        clearWorkspaces()
                        openTab(PortalTab.StudentHome)
                    }
                } else if (account.role == PortalRole.Faculty) {
                    clearWorkspaces()
                    openTab(PortalTab.FacultyClasses)
                } else {
                    clearWorkspaces()
                    openTab(PortalTab.AdminOverview)
                }
            }
            PushDeepLinkTarget.StudentEnrollment -> {
                if (account.role == PortalRole.Student) {
                    openTab(PortalTab.StudentHome)
                    if (!studentData.isEnrolledCurrentTerm && !studentData.isGraduated) {
                        showContinuingEnrollmentSheet = true
                    }
                } else {
                    openTab(tabs.first())
                }
            }
            PushDeepLinkTarget.StudentDocuments -> {
                if (account.role == PortalRole.Student && onOpenDocuments != null) {
                    onOpenDocuments()
                } else {
                    openTab(tabs.first())
                }
            }
            is PushDeepLinkTarget.FacultyClasses -> {
                if (account.role == PortalRole.Faculty) {
                    val sectionCode = target.sectionCode
                    if (!sectionCode.isNullOrBlank()) {
                        openFacultySection(sectionCode)
                    } else {
                        openTab(PortalTab.FacultyClasses)
                    }
                } else if (account.role == PortalRole.Student) {
                    openTab(PortalTab.StudentSchedule)
                } else {
                    openTab(PortalTab.AdminSchedules)
                }
            }
            PushDeepLinkTarget.FacultyGrading -> {
                if (account.role == PortalRole.Faculty) {
                    openTab(PortalTab.FacultyGrading)
                } else if (account.role == PortalRole.Student) {
                    openTab(PortalTab.StudentGrades)
                } else {
                    openTab(PortalTab.AdminOverview)
                }
            }
            PushDeepLinkTarget.FacultyToday -> {
                if (account.role == PortalRole.Faculty) {
                    openTab(PortalTab.FacultyHome)
                } else {
                    openTab(tabs.first())
                }
            }
            is PushDeepLinkTarget.AdminTool -> {
                if (account.role == PortalRole.Admin) {
                    when (target.pageId.lowercase()) {
                        "gate_scanner" -> if (adminData.hasPermission(AdminPermission.GATE_VERIFICATION)) {
                            openAdminToolPage(AdminToolRouteRequest(AdminToolPageId.GateScanner))
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "tuition_requests" -> if (adminData.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                            openAdminTuitionQueue(target.requestId)
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "transactions" -> if (adminData.hasAnyPermission(AdminPermission.VIEW_FINANCE, AdminPermission.RECORD_PAYMENTS)) {
                            openAdminToolPage(AdminToolRouteRequest(AdminToolPageId.Transactions))
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "system_operations" -> if (adminData.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS)) {
                            openAdminToolPage(AdminToolRouteRequest(AdminToolPageId.SystemOperations))
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "push_studio" -> if (adminData.hasPermission(AdminPermission.SEND_PUSH_NOTIFICATIONS)) {
                            openAdminPushStudio()
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "grade_releases" -> if (adminData.hasPermission(AdminPermission.PUBLISH_GRADE_RELEASES)) {
                            openAdminToolPage(AdminToolRouteRequest(AdminToolPageId.GradeReleases))
                        } else {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                        "events" -> {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminRecords)
                        }
                        "rooms" -> {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminRecords)
                        }
                        else -> {
                            activeAdminToolPageName = null
                            openTab(PortalTab.AdminOverview)
                        }
                    }
                } else {
                    activeAdminToolPageName = null
                    openTab(tabs.first())
                }
            }
        }
        onConsumePushTarget()
    }

    val activeAdminToolPage = activeAdminToolPageName?.let { name ->
        AdminToolPageId.entries.firstOrNull { it.name == name }
    }
    if (activeAdminToolPage != null && account.role == PortalRole.Admin) {
        val sensitiveAdminTool = activeAdminToolPage == AdminToolPageId.TuitionQueue ||
            activeAdminToolPage == AdminToolPageId.Transactions ||
            activeAdminToolPage == AdminToolPageId.SystemOperations
        if (sensitiveAdminTool && privacyLocked) {
            val authCapability = rememberDeviceAuthCapability(platformActions)
            val exitGatedAdminTool = {
                activeAdminToolPageName = null
                adminToolInitialCategory = null
                adminToolInitialQuery = ""
                adminToolInitialRequestId = null
            }
            PlatformBackHandler(enabled = true) { exitGatedAdminTool() }
            Scaffold(containerColor = colors.background) { pad ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(pad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PrivacyGateView(
                        sectionName = when (activeAdminToolPage) {
                            AdminToolPageId.TuitionQueue -> "Tuition Queue"
                            AdminToolPageId.Transactions -> "Finance & Transactions"
                            AdminToolPageId.SystemOperations -> "System Operations"
                            else -> "Admin Tool"
                        },
                        capability = authCapability,
                        statusMessage = biometricStatus,
                        onUnlock = {
                            biometricStatus = null
                            platformActions.authenticateWithPasskeyOrDeviceLock(
                                title = "Unlock Admin Tool",
                                subtitle = "Confirm with biometrics or device screen lock",
                                onSuccess = { portalState.sensitiveAreaUnlocked = true },
                                onError = { message -> biometricStatus = message },
                            )
                        },
                        onOpenDeviceSetup = { platformActions.openDeviceLockSetup() },
                        onDisableLock = { onBiometricLockChange(false) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = exitGatedAdminTool) {
                        Text("Go back")
                    }
                }
            }
            return
        }
        CompositionLocalProvider(
            LocalOfflineMutationQueue provides mutationQueue,
            LocalSilentPortalRefresh provides onSilentPortalRefresh,
        ) {
            AdminToolDetailPageHost(
                route = AdminToolRouteRequest(
                    page = activeAdminToolPage,
                    initialCategory = adminToolInitialCategory,
                    initialQuery = adminToolInitialQuery,
                    initialRequestId = adminToolInitialRequestId,
                ),
                account = account,
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                onBack = {
                    activeAdminToolPageName = null
                    adminToolInitialCategory = null
                    adminToolInitialQuery = ""
                    adminToolInitialRequestId = null
                },
                onNavigateToTool = ::openAdminToolPage,
                onOpenTab = { targetTab ->
                    activeAdminToolPageName = null
                    adminToolInitialCategory = null
                    adminToolInitialQuery = ""
                    adminToolInitialRequestId = null
                    openTab(targetTab)
                },
                onBroadcastDispatched = { created, summary ->
                    portalState.addAdminBroadcast(created)
                    onSilentPortalRefresh()
                    scope.launch { snackbarHostState.showSnackbar(summary) }
                },
            )
        }
        return
    }

    fun isPermanentGradeError(err: KoApiError?, message: String): Boolean {
        if (err != null) {
            if (err.httpStatus == 403 || err.httpStatus == 422) return true
            if (err.category == KoErrorCategory.Forbidden || err.category == KoErrorCategory.Validation) return true
            val snippet = err.rawSnippet.orEmpty()
            if (snippet.contains("GRADES_FINALIZED", ignoreCase = true) ||
                snippet.contains("GRADES_VERIFIED", ignoreCase = true) ||
                snippet.contains("LIS_MANAGED", ignoreCase = true)
            ) {
                return true
            }
        }
        return message.contains("GRADES_FINALIZED", ignoreCase = true) ||
            message.contains("GRADES_VERIFIED", ignoreCase = true) ||
            message.contains("LIS_MANAGED", ignoreCase = true)
    }

    fun isTransientNetworkError(err: KoApiError?): Boolean =
        !platformActions.isNetworkAvailable() ||
            err?.category in setOf(
                KoErrorCategory.NoInternet,
                KoErrorCategory.Timeout,
                KoErrorCategory.ConnectionRefused,
                KoErrorCategory.DnsError,
            )

    fun saveFacultyEnrollmentGradeAction(
        section: FacultySection,
        student: RosterStudent,
        components: Map<String, Double?>,
        average: Double?,
        gradeSymbol: String?,
        remarks: String?,
        onResult: (Result<String>) -> Unit,
    ) {
        val classId = section.classId
        val enrollmentId = student.enrollmentId
        if (!isLiveSession || classId == null || enrollmentId == null) {
            val msg = "Updated ${student.name} grade (demo)."
            scope.launch { snackbarHostState.showSnackbar(msg) }
            onResult(Result.success(msg))
            return
        }
        actionScope.launch {
            val res = saveFacultyEnrollmentGrade(
                serverUrl = institution.serverUrl,
                bearerToken = authToken!!,
                classId = classId,
                enrollmentId = enrollmentId,
                components = components,
                average = average,
                gradeSymbol = gradeSymbol,
                remarks = remarks,
            )
            when (res) {
                is KoApiResult.Success -> {
                    onSilentPortalRefresh()
                    snackbarHostState.showSnackbar(res.value.message)
                    onResult(Result.success(res.value.message))
                }
                is KoApiResult.Failure -> {
                    val permanent = isPermanentGradeError(res.error, res.message)
                    if (!permanent && isTransientNetworkError(res.error) && mutationQueue != null) {
                        val compJson = if (components.isNotEmpty()) {
                            KoJson.Obj(
                                components.mapValues { (_, v) ->
                                    if (v != null) KoJson.Num(v.toString())
                                    else KoJson.Null
                                },
                            ).toJsonText()
                        } else {
                            null
                        }
                        mutationQueue.enqueue(
                            kind = OfflineMutationKind.FacultyGrade,
                            summary = "${section.code} · ${student.name} grade",
                            payload = facultyGradeMutationPayload(
                                classId = classId,
                                enrollmentId = enrollmentId,
                                componentsJson = compJson,
                                average = average,
                                gradeSymbol = gradeSymbol,
                                remarks = remarks,
                            ),
                            dedupeKey = "fg|$classId|$enrollmentId",
                        )
                        val msg = "Offline — queued ${student.name}'s grade for sync."
                        snackbarHostState.showSnackbar(msg)
                        onResult(Result.success(msg))
                    } else {
                        snackbarHostState.showSnackbar(res.message)
                        onResult(Result.failure(IllegalStateException(res.message)))
                    }
                }
            }
        }
    }

    fun saveFacultySubmissionGradeAction(
        item: GradingItem,
        points: Double?,
        feedback: String?,
        isExcused: Boolean,
        status: GradingStatus,
        onResult: (Result<String>) -> Unit,
    ) {
        val optimisticNote = buildString {
            if (isExcused) append("Marked excused")
            else if (points != null) append("${if (status == GradingStatus.Draft) "Draft saved" else "Returned"} ($points)")
            if (!feedback.isNullOrBlank()) {
                if (isNotEmpty()) append(" — ")
                append(feedback)
            }
        }.ifBlank { item.note }

        val classId = item.classId
        val postId = item.postId
        if (!isLiveSession || classId == null || postId == null || (item.submissionId == null && item.studentDbId == null)) {
            portalState.updateGrade(item, status, optimisticNote)
            val msg = "Updated ${item.student} (${status.label})."
            scope.launch { snackbarHostState.showSnackbar(msg) }
            onResult(Result.success(msg))
            return
        }
        actionScope.launch {
            val res = gradeFacultySubmission(
                serverUrl = institution.serverUrl,
                bearerToken = authToken!!,
                classId = classId,
                postId = postId,
                submissionId = item.submissionId,
                studentId = item.studentDbId,
                points = points,
                feedback = feedback,
                isExcused = isExcused,
            )
            when (res) {
                is KoApiResult.Success -> {
                    portalState.updateGrade(item, status, optimisticNote)
                    onSilentPortalRefresh()
                    val msg = "Saved submission grade for ${item.student}."
                    snackbarHostState.showSnackbar(msg)
                    onResult(Result.success(msg))
                }
                is KoApiResult.Failure -> {
                    val permanent = isPermanentGradeError(res.error, res.message)
                    if (!permanent && isTransientNetworkError(res.error) && mutationQueue != null) {
                        portalState.updateGrade(item, status, optimisticNote)
                        mutationQueue.enqueue(
                            kind = OfflineMutationKind.FacultySubmissionGrade,
                            summary = "${item.sectionCode} · ${item.student}",
                            payload = facultySubmissionGradeMutationPayload(
                                classId = classId,
                                postId = postId,
                                submissionId = item.submissionId,
                                studentId = item.studentDbId,
                                points = points,
                                feedback = feedback,
                                isExcused = isExcused,
                            ),
                            dedupeKey = "fsg|$classId|$postId|${item.submissionId ?: item.studentDbId}",
                        )
                        val msg = "Offline — queued submission grade for ${item.student}."
                        snackbarHostState.showSnackbar(msg)
                        onResult(Result.success(msg))
                    } else {
                        snackbarHostState.showSnackbar(res.message)
                        onResult(Result.failure(IllegalStateException(res.message)))
                    }
                }
            }
        }
    }

    fun submitFacultyClassGradesAction(
        section: FacultySection,
        onResult: (Result<String>) -> Unit,
    ) {
        val classId = section.classId
        if (!isLiveSession || classId == null) {
            onResult(Result.success("Grades finalized (demo)."))
            return
        }
        actionScope.launch {
            when (val res = submitFacultyClassGrades(institution.serverUrl, authToken!!, classId)) {
                is KoApiResult.Success -> {
                    onSilentPortalRefresh()
                    snackbarHostState.showSnackbar(res.value)
                    onResult(Result.success(res.value))
                }
                is KoApiResult.Failure -> {
                    snackbarHostState.showSnackbar(res.message)
                    onResult(Result.failure(IllegalStateException(res.message)))
                }
            }
        }
    }

    val selectedStudentClassId = portalState.selectedStudentClassId
    if (account.role == PortalRole.Student &&
        selectedStudentClassId != null &&
        institution.supports(KoCapabilities.LMS_CLASSROOM)
    ) {
        CompositionLocalProvider(
            LocalAppPreferences provides preferences,
            LocalOfflineMutationQueue provides mutationQueue,
            LocalSilentPortalRefresh provides onSilentPortalRefresh,
        ) {
            StudentClassWorkspaceScreen(
                classId = selectedStudentClassId,
                institution = institution,
                authToken = authToken,
                studentData = effectiveStudentData,
                initialPostId = portalState.selectedStudentPostId,
                onConsumeInitialPostId = { portalState.selectedStudentPostId = null },
                onSubmissionSuccess = {
                    portalState.studentClassworkRefreshNonce++
                    onSilentPortalRefresh()
                },
                onBack = {
                    portalState.selectedStudentPostId = null
                    portalState.selectedStudentClassId = null
                },
            )
        }
        return
    }

    val selectedFacultyClassId = portalState.selectedFacultyClassId
    val selectedFacultySection = selectedFacultyClassId?.let { cid ->
        facultyData.sections.firstOrNull { it.classId == cid }
    }
    if (account.role == PortalRole.Faculty && selectedFacultySection != null) {
        if (privacyLocked) {
            val authCapability = rememberDeviceAuthCapability(platformActions)
            val exitGatedFacultyWorkspace = {
                portalState.selectedFacultyPostId = null
                portalState.selectedFacultyClassId = null
            }
            PlatformBackHandler(enabled = true) { exitGatedFacultyWorkspace() }
            Scaffold(containerColor = colors.background) { pad ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(pad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PrivacyGateView(
                        sectionName = "${selectedFacultySection.code} Class Workspace",
                        capability = authCapability,
                        statusMessage = biometricStatus,
                        onUnlock = {
                            biometricStatus = null
                            platformActions.authenticateWithPasskeyOrDeviceLock(
                                title = "Unlock Class Workspace",
                                subtitle = "Confirm with biometrics or device screen lock",
                                onSuccess = { portalState.sensitiveAreaUnlocked = true },
                                onError = { message -> biometricStatus = message },
                            )
                        },
                        onOpenDeviceSetup = { platformActions.openDeviceLockSetup() },
                        onDisableLock = { onBiometricLockChange(false) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = exitGatedFacultyWorkspace) {
                        Text("Go back")
                    }
                }
            }
            return
        }
        CompositionLocalProvider(
            LocalAppPreferences provides preferences,
            LocalOfflineMutationQueue provides mutationQueue,
            LocalSilentPortalRefresh provides onSilentPortalRefresh,
        ) {
            FacultyClassWorkspaceScreen(
                section = selectedFacultySection,
                siblingSections = facultyData.sections.filter { it.classId != selectedFacultySection.classId },
                institution = institution,
                authToken = authToken,
                initialPostId = portalState.selectedFacultyPostId,
                onConsumeInitialPostId = { portalState.selectedFacultyPostId = null },
                onSaveEnrollmentGrade = ::saveFacultyEnrollmentGradeAction,
                onPortalDataChanged = onSilentPortalRefresh,
                onBack = {
                    portalState.selectedFacultyPostId = null
                    portalState.selectedFacultyClassId = null
                },
            )
        }
        return
    }

    PlatformBackHandler(
        enabled = portalState.selectedStudentClassId != null ||
            portalState.selectedFacultyClassId != null ||
            (portalState.selectedTabIndex != 0 && portalState.selectedFacultySectionCode == null),
    ) {
        when {
            portalState.selectedStudentClassId != null -> {
                portalState.selectedStudentPostId = null
                portalState.selectedStudentClassId = null
            }
            portalState.selectedFacultyClassId != null -> {
                portalState.selectedFacultyPostId = null
                portalState.selectedFacultyClassId = null
            }
            else -> portalState.selectedTabIndex = 0
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                PortalNavigationRail(
                    tabs = tabs,
                    selected = selectedTab,
                    onSelect = ::openTab,
                    badges = badges,
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = colors.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    val subtitle = when {
                        !institution.isDemo && institution.serverUrl.isNotBlank() -> when (account.role) {
                            PortalRole.Student -> if (studentData.isGraduated) {
                                "Alumni · ${studentData.effectiveAlumniProfile?.classLabel ?: studentData.section}"
                            } else {
                                "${studentData.program} · ${studentData.section}"
                            }
                            PortalRole.Faculty -> "Faculty · ${facultyData.department}"
                            PortalRole.Admin -> "Admin · ${adminData.office}"
                        }

                        account.role == PortalRole.Student -> if (account.id == "2024-00123" ||
                            account.id.equals("ada.santos@school.edu", ignoreCase = true)
                        ) {
                            "Student · ${studentData.section}"
                        } else {
                            account.role.portalName
                        }

                        account.role == PortalRole.Admin -> "Admin · ${adminData.office}"

                        else -> if (account.id.equals("F-2019-004", ignoreCase = true) ||
                            account.id.equals("m.cruz@school.edu", ignoreCase = true)
                        ) {
                            "Faculty · ${facultyData.department}"
                        } else {
                            account.role.portalName
                        }
                    }
                    KoPortalHeader(
                        institution = institution,
                        subtitle = subtitle,
                        avatarLabel = account.avatarLabel(),
                        avatarUrl = userAvatarUrl,
                        localAvatarBytes = localAvatarBytes,
                        onOpenProfile = onOpenProfile,
                        syncState = syncState,
                        offlineOnlyMode = offlineOnlyMode,
                        onToggleOfflineMode = onToggleOfflineMode,
                        onRetrySync = onRetrySync,
                        onOpenCampusId = if (account.role == PortalRole.Student) null else ({ showCampusId = true }),
                        onOpenSearch = {
                            when (account.role) {
                                PortalRole.Student -> showStudentGlobalSearch = true
                                PortalRole.Faculty -> showFacultyGlobalSearch = true
                                PortalRole.Admin -> showAdminGlobalSearch = true
                            }
                        },
                        unreadNotificationCount = notifState.unreadCount,
                        onOpenNotifications = {
                            notifState.dismissStatus()
                            showNotificationsSheet = true
                            if (isLiveNotifications) notifRefreshNonce++
                        },
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        FloatingDock(
                            tabs = tabs,
                            selected = selectedTab,
                            onSelect = ::openTab,
                            badges = badges,
                        )
                    }
                },
            ) { innerPadding ->
                val showSyncBanner = syncState is PortalSyncState.OfflineCached ||
                    syncState is PortalSyncState.Error ||
                    syncState is PortalSyncState.Syncing
                val pendingMutationsCount = mutationQueue?.pending?.size ?: 0
                val mutationSummary = mutationQueue?.lastFlushSummary
                val permanentMutationError = mutationQueue?.lastPermanentError
                val showPendingMutationBanner = pendingMutationsCount > 0 || !mutationSummary.isNullOrBlank()
                val showRoleSwitcherBanner = onSwitchWorkspaceRole != null && (account.role == PortalRole.Admin || account.role == PortalRole.Faculty)
                val hasTopBanner = showSyncBanner || showPendingMutationBanner || !permanentMutationError.isNullOrBlank() || showRoleSwitcherBanner
                val contentPadding = if (hasTopBanner) {
                    PaddingValues(bottom = innerPadding.calculateBottomPadding())
                } else {
                    innerPadding
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    if (showRoleSwitcherBanner && onSwitchWorkspaceRole != null) {
                        val targetRole = if (account.role == PortalRole.Admin) PortalRole.Faculty else PortalRole.Admin
                        val targetLabel = if (targetRole == PortalRole.Faculty) "Switch to Faculty Teaching" else "Switch to Admin Operations"
                        androidx.compose.material3.Surface(
                            color = colors.secondaryContainer.copy(alpha = 0.55f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = innerPadding.calculateTopPadding() + 4.dp,
                                    start = 20.dp,
                                    end = 20.dp,
                                    bottom = 4.dp,
                                ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Hybrid mode · ${account.role.portalName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                )
                                TextButton(onClick = {
                                    portalState.selectedTabIndex = 0
                                    onSwitchWorkspaceRole(targetRole)
                                }) {
                                    Text(targetLabel)
                                }
                            }
                        }
                    }
                    if (!permanentMutationError.isNullOrBlank() && mutationQueue != null) {
                        KoErrorBanner(
                            message = permanentMutationError,
                            onDismiss = { mutationQueue.dismissPermanentError() },
                            modifier = Modifier.padding(
                                top = if (showRoleSwitcherBanner) 4.dp else innerPadding.calculateTopPadding() + 4.dp,
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 4.dp,
                            ),
                        )
                    }
                    if (showSyncBanner) {
                        SyncStatusBanner(
                            syncState = syncState,
                            offlineOnlyMode = offlineOnlyMode,
                            fallbackSyncedAt = lastSyncedAt,
                            onRetry = onRetrySync,
                            onInspectError = {
                                inspectedErrorRetry = onRetrySync
                                inspectedSyncError = it
                            },
                            onSignInAgain = onSignInAgain,
                            modifier = Modifier.padding(
                                top = innerPadding.calculateTopPadding() + 4.dp,
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 4.dp,
                            ),
                        )
                    }
                    if (showPendingMutationBanner && mutationQueue != null) {
                        PendingOfflineSyncBanner(
                            pendingCount = pendingMutationsCount,
                            isFlushing = mutationQueue.isFlushing,
                            lastSummary = mutationSummary,
                            canSyncNow = isLiveSession && !offlineOnlyMode,
                            onSyncNow = {
                                if (isLiveSession && !authToken.isNullOrBlank()) {
                                    scope.launch {
                                        mutationQueue.flush(
                                            serverUrl = institution.serverUrl,
                                            token = authToken,
                                            isNetworkAvailable = { platformActions.isNetworkAvailable() },
                                            onAnySynced = onSilentPortalRefresh,
                                        )
                                    }
                                }
                            },
                            onDismissSummary = { mutationQueue.dismissSummary() },
                            modifier = Modifier.padding(
                                top = if (showSyncBanner) 4.dp else innerPadding.calculateTopPadding() + 4.dp,
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 4.dp,
                            ),
                        )
                    }
                    AnimatedContent(
                        targetState = selectedTab,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            (
                                fadeIn(tween(durationMillis = 260)) +
                                    slideInVertically(animationSpec = KoMotion.offset) { height -> height / 24 }
                                ) togetherWith fadeOut(tween(durationMillis = 140))
                        },
                        label = "portalSection",
                    ) { tab ->
                        val tabLocked = biometricLockEnabled &&
                            !portalState.sensitiveAreaUnlocked &&
                            (
                                tab == PortalTab.StudentGrades ||
                                    tab == PortalTab.StudentRecords ||
                                    tab == PortalTab.StudentFinance ||
                                    tab == PortalTab.FacultyGrading ||
                                    tab == PortalTab.AdminApprovals
                                )

                        if (tabLocked) {
                            val authCapability = rememberDeviceAuthCapability(platformActions)
                            PrivacyGateView(
                                sectionName = tab.label,
                                capability = authCapability,
                                statusMessage = biometricStatus,
                                onUnlock = {
                                    biometricStatus = null
                                    platformActions.authenticateWithPasskeyOrDeviceLock(
                                        title = "Unlock ${tab.label}",
                                        subtitle = "Confirm with biometrics or device screen lock",
                                        onSuccess = { portalState.sensitiveAreaUnlocked = true },
                                        onError = { message -> biometricStatus = message },
                                    )
                                },
                                onOpenDeviceSetup = { platformActions.openDeviceLockSetup() },
                                onDisableLock = { onBiometricLockChange(false) },
                                modifier = Modifier.fillMaxSize().padding(contentPadding),
                            )
                        } else {
                            CompositionLocalProvider(
                                LocalAppPreferences provides preferences,
                                LocalPortalRefreshHandler provides onRetrySync,
                                LocalPortalSyncing provides (syncState is PortalSyncState.Syncing),
                                LocalPortalSyncFailed provides syncState.hasSyncFailure,
                                LocalOfflineMutationQueue provides mutationQueue,
                                LocalSilentPortalRefresh provides onSilentPortalRefresh,
                                LocalOpenRoleAiCopilot provides { showRoleAiCopilot = true },
                                LocalOpenStudentLoadChanges provides { showStudentLoadChanges = true },
                                LocalOpenGuardianCompanion provides { showGuardianCompanion = true },
                                LocalSyncFacultyCalendar provides {
                                    val series = buildFacultyRecurringSeries(facultyData, instructorName = account.name ?: facultyData.department)
                                    if (series.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("No scheduled teaching sessions to sync.") }
                                    } else {
                                        scope.launch {
                                            val result = platformActions.syncSemesterScheduleToCalendar(
                                                termKey = "FAC-${facultyData.term.hashCode()}",
                                                termLabel = facultyData.term,
                                                series = series,
                                                targetCalendarId = preferences.calendarTargetId.takeIf { it > 0L },
                                                reminderMinutes = preferences.calendarReminderMinutes,
                                            )
                                            result.onSuccess { syncRes ->
                                                snackbarHostState.showSnackbar(
                                                    "Synced ${syncRes.totalSyncedSeries} teaching session(s) to ${syncRes.calendarLabel}.",
                                                )
                                            }.onFailure { err ->
                                                snackbarHostState.showSnackbar(err.message ?: "Calendar sync unavailable.")
                                            }
                                        }
                                    }
                                },
                            ) {
                                PortalSection(
                                    tab = tab,
                                    account = account,
                                    studentData = effectiveStudentData,
                                    facultyData = facultyData,
                                    adminData = adminData,
                                    authToken = authToken,
                                    institution = institution,
                                    preferences = preferences,
                                    isLiveSession = isLiveSession,
                                    portalState = portalState,
                                    privacyLocked = privacyLocked,
                                    innerPadding = contentPadding,
                                    onOpenTab = ::openTab,
                                    onOpenFacultySection = ::openFacultySection,
                                    onSaveEnrollmentGrade = ::saveFacultyEnrollmentGradeAction,
                                    onSaveSubmissionGrade = ::saveFacultySubmissionGradeAction,
                                    onSubmitClassGrades = ::submitFacultyClassGradesAction,
                                    onOpenDocuments = onOpenDocuments,
                                    onOpenStudentHelpDesk = { showStudentHelpDesk = true },
                                    onStartStudentEnrollment = { showContinuingEnrollmentSheet = true },
                                    onOpenStudentFinanceRequests = {
                                        portalState.studentFinanceOpenRequests = true
                                        openTab(PortalTab.StudentFinance)
                                    },
                                    onOpenCampusId = { showCampusId = true },
                                    onSilentPortalRefresh = onSilentPortalRefresh,
                                    onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    onOpenAdminPushStudio = ::openAdminPushStudio,
                                    onOpenAdminToolPage = ::openAdminToolPage,
                                    onOpenAdminTuitionQueue = { openAdminTuitionQueue() },
                                    onBroadcastDispatched = { created, summary ->
                                        portalState.addAdminBroadcast(created)
                                        onSilentPortalRefresh()
                                        scope.launch { snackbarHostState.showSnackbar(summary) }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        fun requireOnlineForMutation(): Boolean {
            if (isLiveSession && offlineOnlyMode) {
                notifState.errorMessage = "Offline mode is enabled. Go online to update server notifications."
                notifState.errorApiDetail = null
                return false
            }
            return true
        }

        fun handleMarkRead(item: com.example.myapplication.ui.KoNotificationItem) {
            if (!requireOnlineForMutation()) return
            if (isLiveNotifications && item.isSyntheticRealtimeId) {
                notifState.statusMessage = "Syncing latest notification from server…"
                fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
                return
            }
            val snap = notifState.beginMarkRead(item) ?: return
            val token = authToken?.takeIf { it.isNotBlank() }
            if (isLiveNotifications && token != null) {
                actionScope.launch {
                    val res = markNotificationRead(institution.serverUrl, token, item.id)
                    notifState.completeMarkRead(snap, res)
                }
            } else {
                notifState.finishLocalMutation(clearItemId = item.id)
            }
        }

        fun handleMarkUnread(item: com.example.myapplication.ui.KoNotificationItem) {
            if (!requireOnlineForMutation()) return
            if (isLiveNotifications && item.isSyntheticRealtimeId) {
                notifState.statusMessage = "Syncing latest notification from server…"
                fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
                return
            }
            val snap = notifState.beginMarkUnread(item) ?: return
            val token = authToken?.takeIf { it.isNotBlank() }
            if (isLiveNotifications && token != null) {
                actionScope.launch {
                    val res = markNotificationUnread(institution.serverUrl, token, item.id)
                    notifState.completeMarkUnread(snap, res)
                }
            } else {
                notifState.finishLocalMutation(message = "Marked as unread", clearItemId = item.id)
            }
        }

        NotificationCenterSheet(
            items = notifState.visibleItems,
            unreadCount = notifState.unreadCount,
            totalCount = notifState.totalCount,
            selectedFilter = notifState.filter,
            hasMore = isLiveNotifications && notifState.hasMore,
            loading = notifState.loading,
            loadingMore = notifState.loadingMore,
            bulkActionInProgress = notifState.bulkActionInProgress,
            busyItemIds = notifState.busyItemIds,
            errorMessage = notifState.errorMessage,
            errorApiDetail = notifState.errorApiDetail,
            statusMessage = notifState.statusMessage,
            isLiveSession = isLiveSession,
            isOfflineMode = isLiveSession && offlineOnlyMode,
            pusherState = notifState.pusherState,
            serverUrl = institution.serverUrl,
            onSelectFilter = { nextFilter ->
                if (notifState.selectFilter(nextFilter) && isLiveNotifications) {
                    fetchNotificationsPage(page = 1, append = false, targetFilter = nextFilter)
                }
            },
            onRefresh = {
                if (isLiveNotifications) {
                    fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
                }
            },
            onLoadMore = {
                if (isLiveNotifications && notifState.hasMore && !notifState.loadingMore && !notifState.loading) {
                    fetchNotificationsPage(
                        page = notifState.currentPage + 1,
                        append = true,
                        targetFilter = notifState.filter,
                    )
                }
            },
            onMarkRead = ::handleMarkRead,
            onMarkUnread = ::handleMarkUnread,
            onMarkAllRead = {
                if (!requireOnlineForMutation()) return@NotificationCenterSheet
                val snap = notifState.beginMarkAllRead() ?: return@NotificationCenterSheet
                val token = authToken?.takeIf { it.isNotBlank() }
                if (isLiveNotifications && token != null) {
                    actionScope.launch {
                        val res = markAllNotificationsRead(institution.serverUrl, token)
                        notifState.completeMarkAllRead(snap, res)
                    }
                } else {
                    notifState.finishLocalMutation(message = "All notifications marked as read", clearBulk = true)
                }
            },
            onDelete = { item ->
                if (!requireOnlineForMutation()) return@NotificationCenterSheet
                if (isLiveNotifications && item.isSyntheticRealtimeId) {
                    notifState.statusMessage = "Syncing latest notification from server…"
                    fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
                    return@NotificationCenterSheet
                }
                val snap = notifState.beginDelete(item) ?: return@NotificationCenterSheet
                val token = authToken?.takeIf { it.isNotBlank() }
                if (isLiveNotifications && token != null) {
                    actionScope.launch {
                        val res = deleteNotificationItem(institution.serverUrl, token, item.id)
                        notifState.completeDelete(snap, res)
                    }
                } else {
                    notifState.finishLocalMutation(message = "Notification removed", clearItemId = item.id)
                }
            },
            onClear = { clearScope ->
                if (!requireOnlineForMutation()) return@NotificationCenterSheet
                val snap = notifState.beginClear(clearScope) ?: return@NotificationCenterSheet
                val token = authToken?.takeIf { it.isNotBlank() }
                if (isLiveNotifications && token != null) {
                    val fallbackIds = when (clearScope) {
                        NotificationClearScope.Read -> snap.items.filter { !it.isUnread }.map { it.id }
                        NotificationClearScope.All -> snap.items.map { it.id }
                    }
                    actionScope.launch {
                        val res = clearNotifications(
                            serverUrl = institution.serverUrl,
                            bearerToken = token,
                            scope = clearScope.apiValue,
                            fallbackItemIds = fallbackIds,
                        )
                        notifState.completeClear(clearScope, snap, res)
                    }
                } else {
                    notifState.finishLocalMutation(
                        message = if (clearScope == NotificationClearScope.Read) {
                            "Read notifications cleared"
                        } else {
                            "All notifications cleared"
                        },
                        clearBulk = true,
                    )
                }
            },
            onOpenAction = { item, rawUrl ->
                if (item.isUnread) {
                    handleMarkRead(item)
                }
                val lower = rawUrl.lowercase()
                val handledInApp = when (account.role) {
                    PortalRole.Student -> when {
                        "/grades" in lower || "grade" in lower -> {
                            openTab(PortalTab.StudentGrades)
                            true
                        }
                        "/schedule" in lower || "timetable" in lower -> {
                            openTab(PortalTab.StudentSchedule)
                            true
                        }
                        "/finance" in lower || "/tuition" in lower || "/billing" in lower || "/assessment" in lower -> {
                            openTab(PortalTab.StudentFinance)
                            true
                        }
                        "/services" in lower || "credential" in lower || "/alumni" in lower || "/events" in lower -> {
                            if (isGraduatedStudent) {
                                openTab(PortalTab.StudentServices)
                                true
                            } else {
                                false
                            }
                        }
                        "/document" in lower && onOpenDocuments != null -> {
                            onOpenDocuments()
                            true
                        }
                        else -> false
                    }

                    PortalRole.Faculty -> when {
                        "/grad" in lower -> {
                            openTab(PortalTab.FacultyGrading)
                            true
                        }
                        "/class" in lower || "/schedule" in lower -> {
                            openTab(PortalTab.FacultyClasses)
                            true
                        }
                        else -> false
                    }

                    PortalRole.Admin -> when {
                        "/finance" in lower || "/payment" in lower || "/transaction" in lower -> {
                            openAdminToolPage(AdminToolRouteRequest(AdminToolPageId.Transactions))
                            true
                        }
                        "/approval" in lower || "/tuition" in lower || "/ticket" in lower || "/help" in lower -> {
                            openTab(PortalTab.AdminApprovals)
                            true
                        }
                        "/schedule" in lower -> {
                            openTab(PortalTab.AdminSchedules)
                            true
                        }
                        "/record" in lower || "/student" in lower || "/enrollment" in lower -> {
                            openTab(PortalTab.AdminRecords)
                            true
                        }
                        else -> false
                    }
                }
                if (handledInApp) {
                    showNotificationsSheet = false
                } else {
                    val resolved = resolveNotificationActionUrl(institution.serverUrl, rawUrl)
                    if (resolved != null) {
                        if (!platformActions.openExternalUri(resolved)) {
                            platformActions.openExternalAuthUrl(resolved)
                        }
                    }
                }
            },
            onInspectError = { err ->
                inspectedErrorRetry = {
                    if (isLiveNotifications) {
                        fetchNotificationsPage(page = 1, append = false, targetFilter = notifState.filter)
                    }
                }
                inspectedSyncError = err
            },
            onDismissError = notifState::dismissError,
            onDismissStatus = notifState::dismissStatus,
            onSignInAgain = onSignInAgain,
            onDismiss = { showNotificationsSheet = false },
        )
    }

    if (showStudentGlobalSearch && account.role == PortalRole.Student) {
        StudentGlobalSearchSheet(
            data = effectiveStudentData,
            maskSensitiveGrades = privacyLocked,
            onOpenTab = { tab ->
                showStudentGlobalSearch = false
                openTab(tab)
            },
            onOpenClasswork = { classId, postId ->
                showStudentGlobalSearch = false
                portalState.selectedStudentClassId = classId
                portalState.selectedStudentPostId = postId
            },
            onOpenDocuments = onOpenDocuments?.let { openDocs ->
                {
                    showStudentGlobalSearch = false
                    openDocs()
                }
            },
            onDismiss = { showStudentGlobalSearch = false },
        )
    }

    if (showFacultyGlobalSearch && account.role == PortalRole.Faculty) {
        FacultyGlobalSearchSheet(
            data = facultyData,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            isLive = isLiveSession && !offlineOnlyMode,
            onOpenSection = { sectionCode ->
                showFacultyGlobalSearch = false
                openFacultySection(sectionCode)
            },
            onOpenClassWorkspace = { classId, postId ->
                showFacultyGlobalSearch = false
                portalState.selectedFacultyClassId = classId
                portalState.selectedFacultyPostId = postId
            },
            onDismiss = { showFacultyGlobalSearch = false },
        )
    }

    if (showAdminGlobalSearch && account.role == PortalRole.Admin) {
        AdminGlobalSearchSheet(
            data = adminData,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            isLive = isLiveSession && !offlineOnlyMode,
            cachedDeltaJson = preferences.cachedAdminDeltaJson,
            onOpenRecords = { category, query ->
                showAdminGlobalSearch = false
                portalState.adminSelectedRecordCategory = category
                portalState.adminRecordInitialQuery = query
                openTab(PortalTab.AdminRecords)
            },
            onOpenTab = { tab ->
                showAdminGlobalSearch = false
                openTab(tab)
            },
            onDismiss = { showAdminGlobalSearch = false },
        )
    }

    if (showRoleAiCopilot) {
        RoleAiCopilotSheet(
            role = account.role,
            institution = institution,
            authToken = authToken,
            onDismiss = { showRoleAiCopilot = false },
        )
    }

    if (showStudentLoadChanges && account.role == PortalRole.Student) {
        StudentLoadChangeAndWaitlistSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showStudentLoadChanges = false },
        )
    }

    if (showGuardianCompanion && account.role == PortalRole.Student) {
        StudentGuardianCompanionSheet(
            institution = institution,
            authToken = authToken,
            onDismiss = { showGuardianCompanion = false },
        )
    }

    if (pendingIncomingShare != null) {
        IncomingShareSubmissionSheet(
            payload = pendingIncomingShare,
            institution = institution,
            authToken = authToken,
            onDismiss = onConsumeIncomingShare,
        )
    }

    if (showCampusId) {
        if (privacyLocked) {
            val authCapability = rememberDeviceAuthCapability(platformActions)
            com.example.myapplication.ui.components.KoBottomSheet(
                onDismissRequest = { showCampusId = false },
            ) {
                PrivacyGateView(
                    sectionName = "Digital Campus ID",
                    capability = authCapability,
                    statusMessage = biometricStatus,
                    onUnlock = {
                        biometricStatus = null
                        platformActions.authenticateWithPasskeyOrDeviceLock(
                            title = "Unlock Digital Campus ID",
                            subtitle = "Confirm with biometrics or device screen lock",
                            onSuccess = { portalState.sensitiveAreaUnlocked = true },
                            onError = { message -> biometricStatus = message },
                        )
                    },
                    onOpenDeviceSetup = { platformActions.openDeviceLockSetup() },
                    onDisableLock = null,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                )
            }
        } else {
            DigitalCampusIdSheet(
                account = account,
                institutionName = institution.name,
                institution = institution,
                avatarUrl = userAvatarUrl,
                localAvatarBytes = localAvatarBytes,
                studentData = if (account.role == PortalRole.Student) studentData else null,
                facultyData = if (account.role == PortalRole.Faculty) facultyData else null,
                adminData = if (account.role == PortalRole.Admin) adminData else null,
                onDismiss = { showCampusId = false },
            )
        }
    }

    if (showStudentHelpDesk && account.role == PortalRole.Student) {
        StudentHelpDeskSheet(
            serverUrl = institution.serverUrl,
            bearerToken = authToken?.takeIf { !institution.isDemo },
            institutionName = institution.name,
            supportEmail = institution.supportEmail,
            onEmailSupport = institution.supportEmail.takeIf { it.isNotBlank() }?.let { email ->
                {
                    platformActions.openEmail(
                        email = email,
                        subject = "Student Support Request — ${account.id}",
                    )
                }
            },
            onDismiss = { showStudentHelpDesk = false },
        )
    }

    if (showContinuingEnrollmentSheet && account.role == PortalRole.Student) {
        StudentContinuingEnrollmentSheet(
            data = studentData,
            serverUrl = institution.serverUrl,
            bearerToken = authToken?.takeIf { !institution.isDemo },
            isDemo = institution.isDemo,
            onOpenWebUrl = { url ->
                if (!platformActions.openExternalUri(url)) {
                    platformActions.openExternalAuthUrl(url)
                }
            },
            onOpenHelpDesk = { showStudentHelpDesk = true },
            onEnrolled = { result ->
                showContinuingEnrollmentSheet = false
                onSilentPortalRefresh()
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Submitted ${result.subjectsCount} subject${if (result.subjectsCount == 1) "" else "s"} (${result.totalUnits}u) for advising",
                    )
                }
            },
            onDismiss = { showContinuingEnrollmentSheet = false },
        )
    }

    inspectedSyncError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = {
                inspectedSyncError = null
                inspectedErrorRetry = null
            },
            onRetry = inspectedErrorRetry ?: onRetrySync,
            onSignInAgain = onSignInAgain,
        )
    }
}

private data class SyncBannerStyle(
    val bg: androidx.compose.ui.graphics.Color,
    val fg: androidx.compose.ui.graphics.Color,
    val label: String,
    val showRetry: Boolean,
)

@Composable
private fun SyncStatusBanner(
    syncState: PortalSyncState,
    offlineOnlyMode: Boolean,
    fallbackSyncedAt: String?,
    onRetry: () -> Unit,
    onInspectError: (KoApiError) -> Unit = {},
    onSignInAgain: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    // Surface real server / auth / decode errors honestly — never disguise a 500 or 401 as "Offline"!
    when (syncState) {
        is PortalSyncState.Error -> {
            KoErrorBanner(
                message = syncState.message,
                apiError = syncState.error,
                onInspectDetails = syncState.error?.let { err -> { onInspectError(err) } },
                onRetry = onRetry,
                onSignInAgain = onSignInAgain,
                modifier = modifier,
            )
            return
        }
        is PortalSyncState.OfflineCached -> {
            val cachedErr = syncState.error
            if (cachedErr != null) {
                val savedTime = syncState.syncedAt ?: fallbackSyncedAt
                val cachedSubtitle = if (!savedTime.isNullOrBlank()) {
                    "Showing saved campus data from $savedTime"
                } else {
                    "Showing saved campus data"
                }
                KoErrorBanner(
                    message = syncState.reason,
                    apiError = cachedErr,
                    subtitle = cachedSubtitle,
                    onInspectDetails = { onInspectError(cachedErr) },
                    onRetry = onRetry,
                    onSignInAgain = onSignInAgain,
                    modifier = modifier,
                )
                return
            }
        }
        else -> Unit
    }

    val colors = MaterialTheme.colorScheme
    val style = when (syncState) {
        is PortalSyncState.OfflineCached -> {
            val savedTime = syncState.syncedAt ?: fallbackSyncedAt
            val prefix = if (offlineOnlyMode) "Offline mode" else "Offline"
            val label = if (!savedTime.isNullOrBlank()) {
                "$prefix · Saved $savedTime"
            } else {
                "$prefix · Showing saved campus data"
            }
            SyncBannerStyle(
                bg = colors.tertiaryContainer,
                fg = colors.onTertiaryContainer,
                label = label,
                showRetry = true,
            )
        }
        is PortalSyncState.Syncing -> SyncBannerStyle(
            bg = colors.secondaryContainer,
            fg = colors.onSecondaryContainer,
            label = "Fetching latest campus records…",
            showRetry = false,
        )
        else -> return
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = style.bg,
        contentColor = style.fg,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (syncState is PortalSyncState.Syncing) Icons.Outlined.Refresh else Icons.Outlined.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (style.showRetry) {
                TextButton(onClick = onRetry) {
                    Text(if (syncState is PortalSyncState.OfflineCached) "Fetch latest" else "Retry")
                }
            }
        }
    }
}

@Composable
private fun PendingOfflineSyncBanner(
    pendingCount: Int,
    isFlushing: Boolean,
    lastSummary: String?,
    canSyncNow: Boolean,
    onSyncNow: () -> Unit,
    onDismissSummary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val hasPending = pendingCount > 0
    val bg = if (hasPending) colors.secondaryContainer else colors.primaryContainer
    val fg = if (hasPending) colors.onSecondaryContainer else colors.onPrimaryContainer
    val text = when {
        isFlushing -> "Syncing $pendingCount offline action${if (pendingCount == 1) "" else "s"}…"
        hasPending -> "$pendingCount offline action${if (pendingCount == 1) "" else "s"} queued · Auto-syncs when online"
        !lastSummary.isNullOrBlank() -> lastSummary
        else -> return
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        contentColor = fg,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (hasPending) Icons.Outlined.CloudUpload else Icons.Outlined.CloudDone,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (hasPending && canSyncNow && !isFlushing) {
                TextButton(onClick = onSyncNow) {
                    Text("Sync now")
                }
            } else if (!hasPending) {
                IconButton(onClick = onDismissSummary, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Dismiss sync summary", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun PortalSection(
    tab: PortalTab,
    account: PortalAccount,
    studentData: StudentPortalData,
    facultyData: FacultyPortalData,
    adminData: AdminPortalData,
    authToken: String?,
    institution: InstitutionBrandConfig,
    preferences: AppPreferences,
    isLiveSession: Boolean,
    portalState: PortalSessionState,
    privacyLocked: Boolean = false,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit,
    onOpenFacultySection: (String) -> Unit,
    onSaveEnrollmentGrade: (section: FacultySection, student: RosterStudent, components: Map<String, Double?>, average: Double?, gradeSymbol: String?, remarks: String?, onResult: (Result<String>) -> Unit) -> Unit = { _, _, _, _, _, _, cb -> cb(Result.success("Saved")) },
    onSaveSubmissionGrade: (item: GradingItem, points: Double?, feedback: String?, isExcused: Boolean, status: GradingStatus, onResult: (Result<String>) -> Unit) -> Unit = { _, _, _, _, _, cb -> cb(Result.success("Saved")) },
    onSubmitClassGrades: (section: FacultySection, onResult: (Result<String>) -> Unit) -> Unit = { _, cb -> cb(Result.success("Submitted")) },
    onOpenDocuments: (() -> Unit)? = null,
    onOpenStudentHelpDesk: (() -> Unit)? = null,
    onStartStudentEnrollment: (() -> Unit)? = null,
    onOpenStudentFinanceRequests: () -> Unit = {},
    onOpenCampusId: (() -> Unit)? = null,
    onSilentPortalRefresh: () -> Unit = {},
    onShowSnackbar: (String) -> Unit = {},
    onOpenAdminPushStudio: (String?) -> Unit = {},
    onOpenAdminToolPage: (AdminToolRouteRequest) -> Unit = { request ->
        if (request.page == AdminToolPageId.PushStudio) onOpenAdminPushStudio(request.initialCategory)
    },
    onOpenAdminTuitionQueue: () -> Unit = {},
    onBroadcastDispatched: (AdminBroadcastItem, String) -> Unit = { created, _ ->
        portalState.addAdminBroadcast(created)
    },
) {
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            PortalTab.StudentHome -> StudentHomeScreen(
                account = account,
                data = studentData,
                innerPadding = innerPadding,
                institution = institution,
                privacyLocked = privacyLocked,
                onOpenTab = onOpenTab,
                onOpenDocuments = onOpenDocuments,
                onOpenHelpDesk = onOpenStudentHelpDesk,
                onStartEnrollment = onStartStudentEnrollment,
                onOpenFinanceRequests = onOpenStudentFinanceRequests,
                onOpenCampusId = onOpenCampusId,
                authToken = authToken,
                classworkRefreshKey = portalState.studentClassworkRefreshNonce,
                onOpenClassWorkspace = { classId, postId ->
                    portalState.selectedStudentClassId = classId
                    portalState.selectedStudentPostId = postId
                },
            )

            PortalTab.StudentSchedule -> StudentScheduleScreen(
                data = studentData,
                innerPadding = innerPadding,
                onStartEnrollment = onStartStudentEnrollment,
                onOpenHelpDesk = onOpenStudentHelpDesk,
                isLiveSession = isLiveSession,
                preferences = preferences,
                institution = institution,
                selectedScheduleDayOverride = portalState.selectedScheduleDayOverride,
                selectedScheduleCourseCode = portalState.selectedScheduleCourseCode,
                onConsumeScheduleOverride = portalState::consumeScheduleDeepLinkOverride,
                onOpenClassWorkspace = { classId, postId ->
                    portalState.selectedStudentClassId = classId
                    portalState.selectedStudentPostId = postId
                },
            )

            PortalTab.StudentGrades,
            PortalTab.StudentRecords,
            -> StudentGradesScreen(
                data = studentData,
                innerPadding = innerPadding,
                account = account,
                institution = institution,
                authToken = authToken,
                onOpenClassWorkspace = { classId, postId ->
                    portalState.selectedStudentClassId = classId
                    portalState.selectedStudentPostId = postId
                },
                onOpenAlumniServices = if (studentData.isGraduated) {
                    { onOpenTab(PortalTab.StudentServices) }
                } else {
                    null
                },
            )

            PortalTab.StudentServices -> StudentAlumniServicesScreen(
                account = account,
                data = studentData,
                innerPadding = innerPadding,
                institution = institution,
                authToken = authToken,
                onOpenFinance = { onOpenTab(PortalTab.StudentFinance) },
                onOpenDocuments = onOpenDocuments,
                onOpenHelpDesk = onOpenStudentHelpDesk,
                onSilentPortalRefresh = onSilentPortalRefresh,
                onShowSnackbar = onShowSnackbar,
            )

            PortalTab.StudentFinance -> StudentFinanceScreen(
                data = studentData,
                innerPadding = innerPadding,
                account = account,
                institution = institution,
                authToken = authToken,
                openRequestsSignal = portalState.studentFinanceOpenRequests,
                onConsumeOpenRequestsSignal = { portalState.studentFinanceOpenRequests = false },
            )

            PortalTab.FacultyHome -> FacultyHomeScreen(
                account = account,
                data = facultyData,
                innerPadding = innerPadding,
                institution = institution,
                authToken = authToken,
                onOpenTab = onOpenTab,
                onOpenSection = onOpenFacultySection,
                portalState = portalState,
                onUpdateGrade = portalState::updateGrade,
                onMarkRead = portalState::markRead,
                onSaveSubmissionGrade = onSaveSubmissionGrade,
            )

            PortalTab.FacultyClasses -> FacultyClassesScreen(
                data = facultyData,
                innerPadding = innerPadding,
                openSectionCode = portalState.selectedFacultySectionCode,
                onOpenSectionCodeChange = { portalState.selectedFacultySectionCode = it },
                portalState = portalState,
                institution = institution,
                authToken = authToken,
                onOpenClassWorkspace = { classId, postId ->
                    portalState.selectedFacultyClassId = classId
                    portalState.selectedFacultyPostId = postId
                },
                onSaveEnrollmentGrade = onSaveEnrollmentGrade,
                onSubmitClassGrades = onSubmitClassGrades,
            )

            PortalTab.FacultyGrading -> FacultyGradingScreen(
                data = facultyData,
                innerPadding = innerPadding,
                institution = institution,
                authToken = authToken,
                onUpdateGrade = portalState::updateGrade,
                onSaveSubmissionGrade = onSaveSubmissionGrade,
            )

            PortalTab.FacultyInbox -> FacultyInboxScreen(
                data = facultyData,
                innerPadding = innerPadding,
                onMarkRead = portalState::markRead,
                onMarkUnread = portalState::markUnread,
                sentRepliesFor = { subject -> portalState.sentReplies[subject].orEmpty() },
                onSendReply = portalState::addReply,
            )

            PortalTab.AdminOverview -> AdminOverviewScreen(
                account = account,
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
                onOpenTab = onOpenTab,
                onOpenPushStudio = onOpenAdminPushStudio,
                onOpenTuitionQueue = onOpenAdminTuitionQueue,
                onOpenTransactions = { mode ->
                    onOpenAdminToolPage(
                        AdminToolRouteRequest(
                            page = AdminToolPageId.Transactions,
                            initialCategory = mode,
                        ),
                    )
                },
            )

            PortalTab.AdminScanner -> AdminScannerScreen(
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
            )

            PortalTab.AdminApprovals -> AdminApprovalsScreen(
                account = account,
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
                onOpenTuitionQueue = onOpenAdminTuitionQueue,
            )

            PortalTab.AdminSchedules -> AdminSchedulePlannerScreen(
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
            )

            PortalTab.AdminRecords -> AdminRecordsScreen(
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
                onOpenTransactions = { mode ->
                    onOpenAdminToolPage(
                        AdminToolRouteRequest(
                            page = AdminToolPageId.Transactions,
                            initialCategory = mode,
                        ),
                    )
                },
            )

            PortalTab.AdminOps -> AdminOpsScreen(
                account = account,
                data = adminData,
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                innerPadding = innerPadding,
                onOpenTab = onOpenTab,
                onOpenPushStudio = onOpenAdminPushStudio,
                onOpenToolPage = onOpenAdminToolPage,
                onBroadcastDispatched = onBroadcastDispatched,
            )
        }
    }
}

@Preview(name = "Student portal")
@Composable
private fun StudentPortalPreview() {
    AppTheme {
        PortalScreen(
            account = PortalDirectory.resolve("2024-00123"),
            onOpenProfile = {},
        )
    }
}

@Preview(name = "Faculty portal")
@Composable
private fun FacultyPortalPreview() {
    AppTheme {
        PortalScreen(
            account = PortalDirectory.resolve("F-2019-004"),
            onOpenProfile = {},
        )
    }
}

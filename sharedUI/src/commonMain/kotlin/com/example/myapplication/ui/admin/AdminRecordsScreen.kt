package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminCampusRoom
import com.example.myapplication.portal.AdminClassDetail
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminCourseRecord
import com.example.myapplication.portal.AdminDepartmentRecord
import com.example.myapplication.portal.AdminDocumentRecord
import com.example.myapplication.portal.AdminEnrollmentRecord
import com.example.myapplication.portal.AdminFacultyRecord
import com.example.myapplication.portal.AdminHoldRecord
import com.example.myapplication.portal.AdminPageMeta
import com.example.myapplication.portal.AdminPaymentRecord
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminRoomScheduleSummary
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentHoldBadge
import com.example.myapplication.portal.AdminTransactionChargeItem
import com.example.myapplication.portal.AdminTransactionDetail
import com.example.myapplication.portal.AdminTransactionItem
import com.example.myapplication.portal.AdminTransactionOrigin
import com.example.myapplication.portal.AdminUpcomingEvent
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.SampleAdminClassesList
import com.example.myapplication.ui.SampleAdminCourseRecords
import com.example.myapplication.ui.SampleAdminDepartmentRecords
import com.example.myapplication.ui.SampleAdminDocumentRecords
import com.example.myapplication.ui.SampleAdminEnrollmentRecords
import com.example.myapplication.ui.SampleAdminFacultyRecords
import com.example.myapplication.ui.SampleAdminHoldRecords
import com.example.myapplication.ui.SampleAdminPaymentRecords
import com.example.myapplication.ui.SampleAdminScheduleRecords
import com.example.myapplication.ui.buildDemoClassDetail
import com.example.myapplication.ui.buildDemoStudentDetail
import com.example.myapplication.ui.buildDemoTransactionDetail
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoEmptyStateCard
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.createAdminDepartment
import com.example.myapplication.ui.createAdminEvent
import com.example.myapplication.ui.createAdminRoom
import com.example.myapplication.ui.decideAdminStudentDocument
import com.example.myapplication.ui.fetchAdminClassDetail
import com.example.myapplication.ui.fetchAdminCourses
import com.example.myapplication.ui.fetchAdminCoursesPaged
import com.example.myapplication.ui.fetchAdminDepartments
import com.example.myapplication.ui.fetchAdminDepartmentsPaged
import com.example.myapplication.ui.fetchAdminEnrollments
import com.example.myapplication.ui.fetchAdminEnrollmentsPaged
import com.example.myapplication.ui.fetchAdminFacultyRecords
import com.example.myapplication.ui.fetchAdminFacultyRecordsPaged
import com.example.myapplication.ui.fetchAdminHolds
import com.example.myapplication.ui.fetchAdminHoldsPaged
import com.example.myapplication.ui.fetchAdminPayments
import com.example.myapplication.ui.fetchAdminPaymentsPaged
import com.example.myapplication.ui.fetchAdminSchedules
import com.example.myapplication.ui.fetchAdminStudentDetail
import com.example.myapplication.ui.fetchAdminStudentDocuments
import com.example.myapplication.ui.fetchAdminStudentDocumentsPaged
import com.example.myapplication.ui.fetchAdminTransactionDetail
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.placeAdminStudentHold
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.recordAdminTuitionPayment
import com.example.myapplication.ui.releaseAdminHold
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.searchAdminClasses
import com.example.myapplication.ui.searchAdminClassesPaged
import com.example.myapplication.ui.searchAdminStudents
import com.example.myapplication.ui.searchAdminStudentsPaged
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.toggleAdminRoomActive
import com.example.myapplication.ui.updateAdminDepartmentActive
import com.example.myapplication.ui.updateAdminFacultyStatus
import com.example.myapplication.ui.updateAdminStudentRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Categories surfaced in the minimalist Admin Records Hub. */
enum class AdminRecordCategory(val label: String, val supportsQuickAdd: Boolean = false) {
    Students("Students"),
    Classes("Classes"),
    Schedules("Schedules"),
    Documents("Docs"),
    Holds("Holds"),
    Payments("Payments", supportsQuickAdd = true),
    Faculty("Faculty"),
    Enrollments("Enrollments"),
    Departments("Departments", supportsQuickAdd = true),
    Rooms("Rooms", supportsQuickAdd = true),
    Courses("Courses"),
    Events("Events", supportsQuickAdd = true),
    Users("Users"),
}

private val QuickPaymentMethods = listOf("GCash", "Cash", "Bank Transfer", "Maya", "Online Payment")
private val ScheduleDayFilters = listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

/**
 * TAB 3 — ADMIN RECORDS HUB:
 * Minimalist Material 3 Expressive browser & simple management hub for core KoAkademy web records.
 * Keeps every action calm, single-purpose, and thumb-friendly without complex desktop tables.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRecordsScreen(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenTransactions: (initialMode: String?) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val allowedCategories = remember(data.permissions) {
        AdminRecordCategory.entries.filter { cat ->
            when (cat) {
                AdminRecordCategory.Students -> data.hasAnyPermission(
                    AdminPermission.MANAGE_STUDENTS,
                    AdminPermission.VIEW_FINANCE,
                    AdminPermission.MANAGE_HOLDS,
                    AdminPermission.MANAGE_DOCUMENTS,
                )
                AdminRecordCategory.Classes -> data.hasPermission(AdminPermission.MANAGE_CLASSES)
                AdminRecordCategory.Schedules -> data.hasAnyPermission(
                    AdminPermission.MANAGE_SCHEDULES,
                    AdminPermission.MANAGE_CLASSES,
                )
                AdminRecordCategory.Documents -> data.hasPermission(AdminPermission.MANAGE_DOCUMENTS)
                AdminRecordCategory.Holds -> data.hasPermission(AdminPermission.MANAGE_HOLDS)
                AdminRecordCategory.Payments -> data.hasAnyPermission(
                    AdminPermission.VIEW_FINANCE,
                    AdminPermission.RECORD_PAYMENTS,
                )
                AdminRecordCategory.Faculty -> data.hasPermission(AdminPermission.MANAGE_FACULTY)
                AdminRecordCategory.Enrollments -> data.hasAnyPermission(
                    AdminPermission.MANAGE_STUDENTS,
                    AdminPermission.MANAGE_APPROVALS,
                )
                AdminRecordCategory.Departments -> data.hasPermission(AdminPermission.MANAGE_DEPARTMENTS)
                AdminRecordCategory.Rooms -> data.hasPermission(AdminPermission.MANAGE_ROOMS)
                AdminRecordCategory.Courses -> data.hasAnyPermission(
                    AdminPermission.MANAGE_CLASSES,
                    AdminPermission.MANAGE_DEPARTMENTS,
                )
                AdminRecordCategory.Events -> data.hasPermission(AdminPermission.MANAGE_EVENTS)
                AdminRecordCategory.Users -> data.hasPermission(AdminPermission.MANAGE_USERS)
            }
        }.ifEmpty { listOf(AdminRecordCategory.Students) }
    }

    val activeCategory = if (portalState.adminSelectedRecordCategory in allowedCategories) {
        portalState.adminSelectedRecordCategory
    } else {
        allowedCategories.first()
    }
    LaunchedEffect(allowedCategories, portalState.adminSelectedRecordCategory) {
        if (portalState.adminSelectedRecordCategory !in allowedCategories) {
            portalState.adminSelectedRecordCategory = allowedCategories.first()
        }
    }

    val canQuickAddActive = when (activeCategory) {
        AdminRecordCategory.Payments -> data.hasPermission(AdminPermission.RECORD_PAYMENTS)
        AdminRecordCategory.Departments -> data.hasPermission(AdminPermission.MANAGE_DEPARTMENTS)
        AdminRecordCategory.Rooms -> data.hasPermission(AdminPermission.MANAGE_ROOMS)
        AdminRecordCategory.Events -> data.hasPermission(AdminPermission.MANAGE_EVENTS)
        else -> false
    }

    val scheduleDayFilter = portalState.adminScheduleDayFilter
    var query by remember { mutableStateOf(portalState.adminRecordInitialQuery) }
    LaunchedEffect(portalState.adminRecordInitialQuery) {
        if (portalState.adminRecordInitialQuery.isNotBlank()) {
            query = portalState.adminRecordInitialQuery
            portalState.adminRecordInitialQuery = ""
        }
    }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var pageMetaByCategory by remember { mutableStateOf<Map<AdminRecordCategory, AdminPageMeta>>(emptyMap()) }
    var banner by remember { mutableStateOf<String?>(null) }

    val fallbackStudents = remember(data.offlineRoster) {
        data.offlineRoster.mapIndexed { idx, r ->
            AdminStudentDossier(
                id = "${idx + 1}",
                studentId = r.studentId,
                fullName = r.fullName,
                email = r.email,
                program = r.program,
                status = if (r.status == GateScanStatus.FinancialHold) "Hold" else "Enrolled",
                studentType = "college",
                yearLevel = "${(idx % 4) + 1}${when ((idx % 4) + 1) { 1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th" }} Year",
                academicYear = (idx % 4) + 1,
                isCleared = r.status != GateScanStatus.FinancialHold,
                activeHolds = if (r.status == GateScanStatus.FinancialHold) {
                    listOf(AdminStudentHoldBadge("HOLD-1", "Clearance Hold", "Registrar", "blocking"))
                } else {
                    emptyList()
                },
            )
        }
    }

    // Per-category state (live from API when connected, interactive demo seed offline)
    var studentList by remember(isLive, fallbackStudents) { mutableStateOf(if (isLive) emptyList() else fallbackStudents) }
    var classList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminClassesList) }
    var scheduleList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminScheduleRecords) }
    var facultyList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminFacultyRecords) }
    var departmentList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminDepartmentRecords) }
    var courseList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminCourseRecords) }
    var enrollmentList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminEnrollmentRecords) }
    var documentList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminDocumentRecords) }
    var holdList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminHoldRecords) }
    var paymentList by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminPaymentRecords) }
    var roomList by remember(data.rooms) { mutableStateOf(data.rooms) }
    var eventList by remember(data.upcomingEvents) { mutableStateOf(data.upcomingEvents) }

    // Detail modal sheets for Students, Classes & Schedules
    var activeStudentDetail by remember { mutableStateOf<AdminStudentDetail?>(null) }
    var loadingStudentDetail by remember { mutableStateOf(false) }
    var savingStudentEdit by remember { mutableStateOf(false) }
    var studentEditError by remember { mutableStateOf<String?>(null) }
    var activeClassDetail by remember { mutableStateOf<AdminClassDetail?>(null) }
    var loadingClassDetail by remember { mutableStateOf(false) }
    var editingScheduleRecord by remember { mutableStateOf<AdminScheduleRecord?>(null) }
    var inspectedPaymentDetail by remember { mutableStateOf<AdminTransactionDetail?>(null) }
    var loadingPaymentDetail by remember { mutableStateOf(false) }

    // Quick-add modal sheets
    var showAddPaymentSheet by remember { mutableStateOf(false) }
    var prefillPaymentStudentId by remember { mutableStateOf("") }
    var showAddDepartmentSheet by remember { mutableStateOf(false) }
    var showAddRoomSheet by remember { mutableStateOf(false) }
    var showAddEventSheet by remember { mutableStateOf(false) }
    var rejectDocTarget by remember { mutableStateOf<AdminDocumentRecord?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    fun openStudentDetail(dossier: AdminStudentDossier) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        studentEditError = null
        activeStudentDetail = buildDemoStudentDetail(dossier)
        if (isLive) {
            loadingStudentDetail = true
            scope.launch {
                if (courseList.isEmpty()) {
                    fetchAdminCourses(institution.serverUrl, authToken.orEmpty(), "")
                        .onSuccess { courseList = it }
                }
                fetchAdminStudentDetail(institution.serverUrl, authToken.orEmpty(), dossier.id)
                    .onSuccess { activeStudentDetail = it }
                    .onFailure { banner = it.message }
                loadingStudentDetail = false
            }
        }
    }

    fun openStudentDetailById(recordId: String, fallbackName: String, fallbackStudentId: String) {
        val matched = studentList.firstOrNull { it.id == recordId || it.studentId == fallbackStudentId }
            ?: fallbackStudents.firstOrNull { it.id == recordId || it.studentId == fallbackStudentId }
            ?: AdminStudentDossier(recordId, fallbackStudentId, fallbackName, "", "Student", "Enrolled", 28_500.0, 0.0, true)
        activeClassDetail = null
        openStudentDetail(matched)
    }

    fun openClassDetail(cls: AdminClassSnapshot) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        activeClassDetail = buildDemoClassDetail(cls)
        if (isLive) {
            loadingClassDetail = true
            scope.launch {
                fetchAdminClassDetail(institution.serverUrl, authToken.orEmpty(), cls.id)
                    .onSuccess { activeClassDetail = it }
                    .onFailure { banner = it.message }
                loadingClassDetail = false
            }
        }
    }

    fun openClassDetailById(classId: String) {
        val matched = classList.firstOrNull { it.id == classId }
            ?: SampleAdminClassesList.firstOrNull { it.id == classId }
            ?: AdminClassSnapshot(classId, "CLASS", "Class Details", "Section A", "TBA", "TBA", "Schedule TBA", 0, 40)
        activeStudentDetail = null
        openClassDetail(matched)
    }

    fun loadCategory(
        cat: AdminRecordCategory,
        q: String = query,
        day: String = scheduleDayFilter,
        page: Int = 1,
        append: Boolean = false,
    ) {
        if (!isLive) return
        scope.launch {
            if (append) loadingMore = true else loading = true
            loadError = null
            when (cat) {
                AdminRecordCategory.Students -> searchAdminStudentsPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        studentList = if (append) (studentList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Classes -> searchAdminClassesPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        classList = if (append) (classList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Schedules -> fetchAdminSchedules(institution.serverUrl, authToken.orEmpty(), q, day)
                    .onSuccess { scheduleList = it }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Faculty -> fetchAdminFacultyRecordsPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        facultyList = if (append) (facultyList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Departments -> fetchAdminDepartmentsPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        departmentList = if (append) (departmentList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Courses -> fetchAdminCoursesPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        courseList = if (append) (courseList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Enrollments -> fetchAdminEnrollmentsPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        enrollmentList = if (append) (enrollmentList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Documents -> fetchAdminStudentDocumentsPaged(institution.serverUrl, authToken.orEmpty(), "all", q, page = page)
                    .onSuccess { res ->
                        documentList = if (append) (documentList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Holds -> fetchAdminHoldsPaged(institution.serverUrl, authToken.orEmpty(), "all", "active", query = q, page = page)
                    .onSuccess { res ->
                        holdList = if (append) (holdList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                AdminRecordCategory.Payments -> fetchAdminPaymentsPaged(institution.serverUrl, authToken.orEmpty(), q, page = page)
                    .onSuccess { res ->
                        paymentList = if (append) (paymentList + res.items).distinctBy { it.id } else res.items
                        pageMetaByCategory = pageMetaByCategory + (cat to res.meta)
                    }
                    .onFailure { loadError = it.message }
                else -> Unit
            }
            loading = false
            loadingMore = false
        }
    }

    // Debounced server-side search & category switch fetch
    LaunchedEffect(activeCategory, query, scheduleDayFilter, isLive) {
        if (!isLive || activeCategory == AdminRecordCategory.Users) return@LaunchedEffect
        if (query.isNotBlank()) delay(300L)
        loadCategory(activeCategory, query, scheduleDayFilter, page = 1, append = false)
    }

    fun openQuickAdd() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (activeCategory) {
            AdminRecordCategory.Payments -> showAddPaymentSheet = true
            AdminRecordCategory.Departments -> showAddDepartmentSheet = true
            AdminRecordCategory.Rooms -> showAddRoomSheet = true
            AdminRecordCategory.Events -> showAddEventSheet = true
            else -> Unit
        }
    }

    fun scanForRecords() {
        platformActions.scanStudentCode(
            title = "Scan Student QR / Barcode",
            subtitle = "Search student records, documents, holds, or payments",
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
                        query = resolved.studentId.ifBlank { resolved.fullName }
                        if (activeCategory !in listOf(
                                AdminRecordCategory.Students,
                                AdminRecordCategory.Documents,
                                AdminRecordCategory.Holds,
                                AdminRecordCategory.Payments,
                                AdminRecordCategory.Enrollments,
                            )
                        ) {
                            portalState.adminSelectedRecordCategory = AdminRecordCategory.Students
                        }
                        loadCategory(portalState.adminSelectedRecordCategory, query)
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        banner = "Filtered records for ${resolved.badgeTitle}."
                    } else {
                        banner = "Could not parse student ID from scanned code."
                    }
                }
            },
            onInfo = { banner = it },
        )
    }

    val counts = data.analytics.recordCounts

    PortalPage(innerPadding = innerPadding) {
        // 1. Minimalist Editorial Header + Scan & Contextual + Add Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Records",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
                Text(
                    text = "${counts.students} students · ${counts.faculty} faculty · ${counts.courses} programs",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { scanForRecords() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan student ID", tint = colors.primary, modifier = Modifier.size(16.dp))
                        Text("Scan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (activeCategory.supportsQuickAdd && canQuickAddActive) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { openQuickAdd() },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Horizontal Morphing Category Chips (filtered by staff permissions)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            allowedCategories.forEach { category ->
                val badgeCount = when (category) {
                    AdminRecordCategory.Documents -> documentList.count { it.status == "pending_review" }
                    AdminRecordCategory.Holds -> holdList.count { it.status == "active" }
                    else -> 0
                }
                KoMorphChip(
                    label = category.label,
                    count = badgeCount.takeIf { it > 0 },
                    selected = activeCategory == category,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        portalState.adminSelectedRecordCategory = category
                    },
                )
            }
        }

        // 3. Feedback Banner
        AnimatedVisibility(
            visible = !banner.isNullOrBlank(),
            enter = fadeIn(tween(160)) + expandVertically(),
            exit = fadeOut(tween(120)) + shrinkVertically(),
        ) {
            banner?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { banner = null }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // 4. Unified Search Bar (debounced server search across Students, Classes, Schedules & all records)
        if (activeCategory != AdminRecordCategory.Users) {
            KoTextField(
                value = query,
                onValueChange = { next -> query = next },
                placeholder = when (activeCategory) {
                    AdminRecordCategory.Students -> "Search student name, ID, email, or program…"
                    AdminRecordCategory.Classes -> "Search subject, section, instructor, or room…"
                    AdminRecordCategory.Schedules -> "Search subject, room, building, or instructor…"
                    else -> "Search ${activeCategory.label.lowercase()}…"
                },
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
            )
        }

        // Day-of-week filter strip for Schedules
        if (activeCategory == AdminRecordCategory.Schedules) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ScheduleDayFilters.forEach { day ->
                    KoMorphChip(
                        label = day,
                        selected = scheduleDayFilter.equals(day, ignoreCase = true),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            portalState.adminScheduleDayFilter = day
                        },
                    )
                }
            }
        }

        val activeListEmpty = when (activeCategory) {
            AdminRecordCategory.Students -> studentList.isEmpty()
            AdminRecordCategory.Classes -> classList.isEmpty()
            AdminRecordCategory.Schedules -> scheduleList.isEmpty()
            AdminRecordCategory.Faculty -> facultyList.isEmpty()
            AdminRecordCategory.Departments -> departmentList.isEmpty()
            AdminRecordCategory.Courses -> courseList.isEmpty()
            AdminRecordCategory.Enrollments -> enrollmentList.isEmpty()
            AdminRecordCategory.Documents -> documentList.isEmpty()
            AdminRecordCategory.Holds -> holdList.isEmpty()
            AdminRecordCategory.Payments -> paymentList.isEmpty()
            else -> false
        }
        val activePageMeta = pageMetaByCategory[activeCategory]

        if (loading && !activeListEmpty) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Updating ${activeCategory.label.lowercase()}…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }

        // 5. Category Content with Shimmer Skeletons, Retry Empty States & Pagination
        AnimatedContent(
            targetState = activeCategory,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)) { it / 18 }) togetherWith
                    fadeOut(tween(110))
            },
            label = "adminRecordsContent",
        ) { cat ->
            val needle = query.trim().lowercase()
            val catMeta = pageMetaByCategory[cat]

            @Composable
            fun LoadMoreRow(loadedCount: Int) {
                if (isLive && catMeta != null && catMeta.hasMore) {
                    KoButton(
                        text = if (loadingMore) "Loading more…" else "Load more ($loadedCount of ${catMeta.total})",
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        loading = loadingMore,
                        onClick = { loadCategory(cat, query, scheduleDayFilter, page = catMeta.currentPage + 1, append = true) },
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                }
            }

            if (loading && activeListEmpty && cat != AdminRecordCategory.Users) {
                KoRecordSkeletonList(count = 4)
            } else if (loadError != null && activeListEmpty && cat != AdminRecordCategory.Users) {
                KoEmptyStateCard(
                    icon = Icons.Outlined.WarningAmber,
                    title = "Couldn't load ${cat.label.lowercase()}",
                    subtitle = loadError.orEmpty(),
                    actionLabel = "Retry",
                    onAction = { loadCategory(cat, query, scheduleDayFilter, page = 1, append = false) },
                )
            } else when (cat) {
                AdminRecordCategory.Students -> {
                    val filtered = studentList.filter {
                        needle.isEmpty() ||
                            it.fullName.lowercase().contains(needle) ||
                            it.studentId.lowercase().contains(needle) ||
                            it.lrn.lowercase().contains(needle) ||
                            it.email.lowercase().contains(needle) ||
                            it.phone.lowercase().contains(needle) ||
                            it.program.lowercase().contains(needle) ||
                            it.yearLevel.lowercase().contains(needle) ||
                            it.status.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No matching students", "Try another student name, ID, email, or tap Scan to read a student QR code.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { st ->
                                StudentRecordCard(
                                    student = st,
                                    onClick = { openStudentDetail(st) },
                                )
                            }
                            LoadMoreRow(studentList.size)
                        }
                    }
                }

                AdminRecordCategory.Classes -> {
                    val filtered = classList.filter {
                        needle.isEmpty() ||
                            it.subjectCode.lowercase().contains(needle) ||
                            it.subjectTitle.lowercase().contains(needle) ||
                            it.section.lowercase().contains(needle) ||
                            it.facultyName.lowercase().contains(needle) ||
                            it.roomName.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No matching classes", "Search by subject code, title, section, instructor, or room name.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { cls ->
                                ClassRecordCard(
                                    cls = cls,
                                    onClick = { openClassDetail(cls) },
                                )
                            }
                            LoadMoreRow(classList.size)
                        }
                    }
                }

                AdminRecordCategory.Schedules -> {
                    val filtered = scheduleList.filter { s ->
                        val matchesDay = scheduleDayFilter.equals("All", true) ||
                            s.day.startsWith(scheduleDayFilter, ignoreCase = true) ||
                            s.dayShort.equals(scheduleDayFilter, ignoreCase = true)
                        val matchesQuery = needle.isEmpty() ||
                            s.subjectCode.lowercase().contains(needle) ||
                            s.subjectTitle.lowercase().contains(needle) ||
                            s.section.lowercase().contains(needle) ||
                            s.facultyName.lowercase().contains(needle) ||
                            s.roomName.lowercase().contains(needle) ||
                            s.building.lowercase().contains(needle) ||
                            s.day.lowercase().contains(needle) ||
                            s.deliveryMode.lowercase().contains(needle)
                        matchesDay && matchesQuery
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard(
                            title = "No schedules found",
                            subtitle = if (scheduleDayFilter == "All") "Try another subject, room, building, or instructor." else "No scheduled classes on $scheduleDayFilter matching your search.",
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { sched ->
                                ScheduleRecordCard(
                                    schedule = sched,
                                    onClick = {
                                        if (sched.classId.isNotBlank()) {
                                            openClassDetailById(sched.classId)
                                        }
                                    },
                                    onEdit = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        editingScheduleRecord = sched
                                    },
                                )
                            }
                        }
                    }
                }

                AdminRecordCategory.Users -> AdminUsersSection(
                    users = data.managedUsers,
                    institution = institution,
                    authToken = authToken,
                    portalState = portalState,
                    offlineRoster = data.offlineRoster,
                    initialQuery = query,
                    onOpenStudentRecord = { studentDbId, fullName, studentId ->
                        openStudentDetailById(studentDbId, fullName, studentId)
                    },
                )

                AdminRecordCategory.Documents -> {
                    val filtered = documentList.filter {
                        needle.isEmpty() ||
                            it.studentName.lowercase().contains(needle) ||
                            it.studentId.lowercase().contains(needle) ||
                            it.documentLabel.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No student documents match", "Uploaded PSA, Form 138, and ID documents appear here for quick verification.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { doc ->
                                DocumentVerifyCard(
                                    doc = doc,
                                    onVerify = {
                                        documentList = documentList.map { if (it.id == doc.id) it.copy(status = "verified", rejectionReason = null) else it }
                                        platformActions.performHapticFeedback(HapticPattern.Success)
                                        if (isLive) {
                                            scope.launch {
                                                decideAdminStudentDocument(institution.serverUrl, authToken.orEmpty(), doc.id, "verified")
                                                    .onSuccess {
                                                        banner = it
                                                        silentPortalRefresh()
                                                    }
                                                    .onFailure { banner = it.message }
                                            }
                                        } else {
                                            banner = "Verified ${doc.documentLabel} for ${doc.studentName}."
                                        }
                                    },
                                    onReject = {
                                        rejectDocTarget = doc
                                        rejectReason = ""
                                    },
                                )
                            }
                            LoadMoreRow(documentList.size)
                        }
                    }
                }

                AdminRecordCategory.Holds -> {
                    val filtered = holdList.filter {
                        needle.isEmpty() ||
                            it.studentName.lowercase().contains(needle) ||
                            it.studentId.lowercase().contains(needle) ||
                            it.title.lowercase().contains(needle) ||
                            it.officeLabel.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No active holds", "All student accounts are clear across Registrar, Finance, and Library.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { hold ->
                                HoldRecordCard(
                                    hold = hold,
                                    onRelease = {
                                        holdList = holdList.filterNot { it.id == hold.id }
                                        platformActions.performHapticFeedback(HapticPattern.Success)
                                        if (isLive) {
                                            scope.launch {
                                                releaseAdminHold(institution.serverUrl, authToken.orEmpty(), hold.id)
                                                    .onSuccess {
                                                        banner = it
                                                        silentPortalRefresh()
                                                    }
                                                    .onFailure { banner = it.message }
                                            }
                                        } else {
                                            banner = "Released ${hold.officeLabel} hold for ${hold.studentName}."
                                        }
                                    },
                                )
                            }
                            LoadMoreRow(holdList.size)
                        }
                    }
                }

                AdminRecordCategory.Payments -> {
                    val filtered = paymentList.filter {
                        needle.isEmpty() ||
                            it.studentName.lowercase().contains(needle) ||
                            it.studentId.lowercase().contains(needle) ||
                            it.receiptNumber.lowercase().contains(needle) ||
                            it.originLabel.lowercase().contains(needle) ||
                            it.cashierName.lowercase().contains(needle)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Minimal editorial entry to full Transactions & Origin Analytics
                        Surface(
                            onClick = { onOpenTransactions("analytics") },
                            shape = RoundedCornerShape(20.dp),
                            color = colors.primaryContainer.copy(alpha = 0.58f),
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Origin Analytics & Trends",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "See where payments came from, channels & breakdowns",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                        }

                        if (filtered.isEmpty()) {
                            EmptyRecordCard("No recent payments", "Tap + Add to record a walk-in tuition payment and update the student's balance.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filtered.forEach { pay ->
                                    PaymentRecordCard(
                                        pay = pay,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val fallbackItem = AdminTransactionItem(
                                                id = pay.transactionId.ifBlank { pay.id },
                                                studentTransactionId = pay.id,
                                                transactionNumber = pay.receiptNumber,
                                                receiptNumber = pay.receiptNumber,
                                                studentId = pay.studentId,
                                                studentName = pay.studentName,
                                                amount = pay.amount,
                                                paymentMethod = pay.paymentMethod,
                                                status = pay.status,
                                                originKey = pay.originKey,
                                                originLabel = pay.originLabel,
                                                originDetail = pay.originDetail,
                                                cashierName = pay.cashierName,
                                                primaryCategoryLabel = pay.primaryCategoryLabel,
                                                description = pay.description,
                                                chargeItems = listOf(
                                                    AdminTransactionChargeItem("tuition_fee", pay.primaryCategoryLabel, "assessment", pay.amount),
                                                ),
                                                paidAt = pay.paidAt,
                                                relativeTime = pay.paidAt,
                                            )
                                            inspectedPaymentDetail = buildDemoTransactionDetail(fallbackItem)
                                            if (isLive && pay.transactionId.isNotBlank()) {
                                                loadingPaymentDetail = true
                                                scope.launch {
                                                    fetchAdminTransactionDetail(institution.serverUrl, authToken.orEmpty(), pay.transactionId)
                                                        .onSuccess { inspectedPaymentDetail = it }
                                                    loadingPaymentDetail = false
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                            LoadMoreRow(paymentList.size)
                        }
                    }
                }

                AdminRecordCategory.Faculty -> {
                    val filtered = facultyList.filter {
                        needle.isEmpty() ||
                            it.fullName.lowercase().contains(needle) ||
                            it.department.lowercase().contains(needle) ||
                            it.facultyId.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No faculty found", "Try another name, ID, or department.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { fac ->
                                FacultyRecordCard(
                                    faculty = fac,
                                    onCall = { if (fac.phone.isNotBlank()) platformActions.openDialer(fac.phone) },
                                    onEmail = { if (fac.email.isNotBlank()) platformActions.openEmail(fac.email) },
                                    onCycleStatus = {
                                        val nextStatus = when (fac.status.lowercase()) {
                                            "active" -> "on_leave"
                                            "on_leave" -> "inactive"
                                            else -> "active"
                                        }
                                        facultyList = facultyList.map { if (it.id == fac.id) it.copy(status = nextStatus) else it }
                                        platformActions.performHapticFeedback(HapticPattern.Tick)
                                        if (isLive) {
                                            scope.launch {
                                                updateAdminFacultyStatus(institution.serverUrl, authToken.orEmpty(), fac.id, nextStatus)
                                                    .onSuccess {
                                                        banner = it
                                                        silentPortalRefresh()
                                                    }
                                                    .onFailure { banner = it.message }
                                            }
                                        } else {
                                            banner = "${fac.fullName} set to ${nextStatus.replace('_', ' ')}."
                                        }
                                    },
                                )
                            }
                            LoadMoreRow(facultyList.size)
                        }
                    }
                }

                AdminRecordCategory.Enrollments -> {
                    val filtered = enrollmentList.filter {
                        needle.isEmpty() ||
                            it.studentName.lowercase().contains(needle) ||
                            it.studentId.lowercase().contains(needle) ||
                            it.program.lowercase().contains(needle) ||
                            it.status.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No enrollment records", "Recent applicants and active term enrollments appear here.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { enr ->
                                EnrollmentRecordCard(enr = enr)
                            }
                            LoadMoreRow(enrollmentList.size)
                        }
                    }
                }

                AdminRecordCategory.Departments -> {
                    val filtered = departmentList.filter {
                        needle.isEmpty() ||
                            it.name.lowercase().contains(needle) ||
                            it.code.lowercase().contains(needle) ||
                            it.headName.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No departments found", "Tap + Add to register a new academic department.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { dept ->
                                DepartmentRecordCard(
                                    dept = dept,
                                    onToggleActive = { enabled ->
                                        departmentList = departmentList.map { if (it.id == dept.id) it.copy(isActive = enabled) else it }
                                        if (isLive) {
                                            scope.launch {
                                                updateAdminDepartmentActive(institution.serverUrl, authToken.orEmpty(), dept.id, enabled)
                                                    .onSuccess {
                                                        banner = "${dept.code} ${if (enabled) "activated" else "paused"}."
                                                        silentPortalRefresh()
                                                    }
                                                    .onFailure { banner = it.message }
                                            }
                                        } else {
                                            banner = "${dept.code} ${if (enabled) "activated" else "paused"}."
                                        }
                                    },
                                )
                            }
                            LoadMoreRow(departmentList.size)
                        }
                    }
                }

                AdminRecordCategory.Rooms -> {
                    val filtered = roomList.filter {
                        needle.isEmpty() ||
                            it.name.lowercase().contains(needle) ||
                            it.building.lowercase().contains(needle) ||
                            it.type.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No rooms found", "Tap + Add to create a classroom or laboratory.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { room ->
                                RoomRecordCard(
                                    room = room,
                                    onToggleActive = { enabled ->
                                        roomList = roomList.map { if (it.id == room.id) it.copy(isActive = enabled) else it }
                                        if (isLive) {
                                            scope.launch {
                                                toggleAdminRoomActive(institution.serverUrl, authToken.orEmpty(), room.id)
                                                    .onSuccess {
                                                        banner = "${room.name} ${if (it) "active" else "inactive"}."
                                                        silentPortalRefresh()
                                                    }
                                                    .onFailure { banner = it.message }
                                            }
                                        } else {
                                            banner = "${room.name} marked ${if (enabled) "active" else "inactive"}."
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                AdminRecordCategory.Courses -> {
                    val filtered = courseList.filter {
                        needle.isEmpty() ||
                            it.code.lowercase().contains(needle) ||
                            it.title.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No programs match", "Search by program code (e.g. BSCS) or title.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { course ->
                                CourseRecordCard(course = course)
                            }
                            LoadMoreRow(courseList.size)
                        }
                    }
                }

                AdminRecordCategory.Events -> {
                    val filtered = eventList.filter {
                        needle.isEmpty() ||
                            it.title.lowercase().contains(needle) ||
                            it.location.lowercase().contains(needle) ||
                            it.category.lowercase().contains(needle)
                    }
                    if (filtered.isEmpty()) {
                        EmptyRecordCard("No upcoming events", "Tap + Add to schedule a campus event.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.forEach { ev ->
                                EventRecordCard(event = ev)
                            }
                        }
                    }
                }
            }
        }
    }

    // Student Detail & Direct Editor Bottom Sheet
    activeStudentDetail?.let { detail ->
        AdminStudentDetailSheet(
            detail = detail,
            courses = courseList,
            loading = loadingStudentDetail,
            savingEdit = savingStudentEdit,
            editError = studentEditError,
            onDismiss = {
                activeStudentDetail = null
                studentEditError = null
            },
            onOpenClass = { classId -> openClassDetailById(classId) },
            onSaveStudent = { payload, onSaved ->
                studentEditError = null
                if (isLive) {
                    savingStudentEdit = true
                    scope.launch {
                        updateAdminStudentRecord(institution.serverUrl, authToken.orEmpty(), detail.id, payload)
                            .onSuccess { updated ->
                                activeStudentDetail = updated
                                studentList = studentList.map { s -> if (s.id == updated.id) updated.toDossier() else s }
                                platformActions.performHapticFeedback(HapticPattern.Success)
                                banner = "Updated student record for ${updated.fullName}."
                                silentPortalRefresh()
                                onSaved()
                            }
                            .onFailure { err ->
                                studentEditError = err.message ?: "Failed to update student record."
                            }
                        savingStudentEdit = false
                    }
                } else {
                    val matchedCourse = courseList.firstOrNull { it.id == payload.courseId }
                    val newFullName = listOf(payload.firstName, payload.middleName, payload.lastName, payload.suffix)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { detail.fullName }
                    val newYearInt = payload.academicYear ?: detail.academicYear
                    val newYearLabel = when (newYearInt) {
                        1 -> "1st Year"
                        2 -> "2nd Year"
                        3 -> "3rd Year"
                        4 -> "4th Year"
                        5 -> "5th Year"
                        11 -> "Grade 11"
                        12 -> "Grade 12"
                        else -> "Year $newYearInt"
                    }
                    val statusLabel = payload.status.split('_').joinToString(" ") { part ->
                        part.replaceFirstChar { it.uppercase() }
                    }
                    val updated = detail.copy(
                        studentId = payload.studentId.ifBlank { detail.studentId },
                        lrn = payload.lrn,
                        firstName = payload.firstName,
                        middleName = payload.middleName,
                        lastName = payload.lastName,
                        suffix = payload.suffix,
                        fullName = newFullName,
                        studentType = payload.studentType,
                        studentTypeLabel = when (payload.studentType.lowercase()) {
                            "shs" -> "Senior High School Student"
                            "tesda" -> "TESDA Student"
                            "dhrt" -> "DHRT Student"
                            else -> "College Student"
                        },
                        statusKey = payload.status,
                        status = statusLabel,
                        courseId = payload.courseId,
                        program = matchedCourse?.code ?: detail.program,
                        programTitle = matchedCourse?.title ?: detail.programTitle,
                        academicYear = newYearInt,
                        yearLevel = newYearLabel,
                        scholarshipType = payload.scholarshipType,
                        scholarshipDetails = payload.scholarshipDetails,
                        remarks = payload.remarks,
                        email = payload.email,
                        phone = payload.phone,
                        birthDate = payload.birthDate,
                        birthDateLabel = payload.birthDate.ifBlank { detail.birthDateLabel },
                        gender = payload.gender,
                        civilStatus = payload.civilStatus,
                        nationality = payload.nationality,
                        religion = payload.religion,
                        address = payload.address,
                        cityOfOrigin = payload.cityOfOrigin,
                        provinceOfOrigin = payload.provinceOfOrigin,
                        birthplace = payload.birthplace,
                        bloodType = payload.bloodType,
                        currentAddress = payload.currentAddress,
                        permanentAddress = payload.permanentAddress,
                        emergencyContactName = payload.emergencyContactName,
                        emergencyContactPhone = payload.emergencyContactPhone,
                        emergencyContactRelationship = payload.emergencyContactRelationship,
                        emergencyContactAddress = payload.emergencyContactAddress,
                        facebook = payload.facebook,
                        fatherName = payload.fatherName,
                        fatherOccupation = payload.fatherOccupation,
                        fatherContact = payload.fatherContact,
                        motherName = payload.motherName,
                        motherOccupation = payload.motherOccupation,
                        motherContact = payload.motherContact,
                        guardianName = payload.guardianName,
                        guardianRelationship = payload.guardianRelationship,
                        guardianContact = payload.guardianContact,
                        familyAddress = payload.familyAddress,
                        elementarySchool = payload.elementarySchool,
                        elementaryYearGraduated = payload.elementaryYearGraduated,
                        juniorHighSchool = payload.juniorHighSchool,
                        juniorHighYearGraduated = payload.juniorHighYearGraduated,
                        seniorHighSchool = payload.seniorHighSchool,
                        seniorHighYearGraduated = payload.seniorHighYearGraduated,
                        collegeSchool = payload.collegeSchool,
                        collegeCourse = payload.collegeCourse,
                        collegeYearGraduated = payload.collegeYearGraduated,
                    )
                    activeStudentDetail = updated
                    studentList = studentList.map { s -> if (s.id == updated.id) updated.toDossier() else s }
                    platformActions.performHapticFeedback(HapticPattern.Success)
                    banner = "Updated student record for ${updated.fullName}."
                    onSaved()
                }
            },
            onPlaceHold = { office, title, reason ->
                val newBadge = AdminStudentHoldBadge("HOLD-NEW", title, office.replaceFirstChar { it.uppercase() }, "blocking")
                activeStudentDetail = detail.copy(isCleared = false, activeHolds = listOf(newBadge) + detail.activeHolds)
                studentList = studentList.map { s ->
                    if (s.id == detail.id) s.copy(isCleared = false, activeHolds = listOf(newBadge) + s.activeHolds) else s
                }
                platformActions.performHapticFeedback(HapticPattern.Warning)
                if (isLive) {
                    scope.launch {
                        placeAdminStudentHold(institution.serverUrl, authToken.orEmpty(), detail.id, office, title, reason, "blocking")
                            .onSuccess {
                                banner = "Hold placed on ${detail.fullName}."
                                silentPortalRefresh()
                            }
                            .onFailure { banner = it.message }
                    }
                } else {
                    banner = "Placed hold '$title' on ${detail.fullName}."
                }
            },
        )
    }

    // Transaction Provenance & Receipt Detail Sheet (opened from Payments tab)
    inspectedPaymentDetail?.let { detail ->
        AdminTransactionDetailSheet(
            detail = detail,
            loading = loadingPaymentDetail,
            onDismiss = { inspectedPaymentDetail = null },
            onCopyReceipt = { text ->
                platformActions.copyToClipboard("Receipt Number", text)
                platformActions.performHapticFeedback(HapticPattern.Tick)
                banner = "Copied $text to clipboard."
            },
            onShareSummary = { summary ->
                platformActions.shareText("Transaction ${detail.item.receiptNumber}", summary)
            },
        )
    }

    // Class & Schedule Detail Bottom Sheet
    activeClassDetail?.let { detail ->
        AdminClassDetailSheet(
            detail = detail,
            loading = loadingClassDetail,
            onDismiss = { activeClassDetail = null },
            onOpenStudent = { recordId, fallbackName, fallbackStudentId ->
                openStudentDetailById(recordId, fallbackName, fallbackStudentId)
            },
        )
    }

    // Direct Schedule Editor Sheet (reused from Admin Timetable Planner)
    editingScheduleRecord?.let { target ->
        val roomSummaries = remember(roomList) {
            roomList.map { r ->
                AdminRoomScheduleSummary(
                    id = r.id,
                    name = r.name,
                    building = r.building,
                    type = r.type,
                    capacity = r.capacity,
                    isActive = r.isActive,
                    slotsCount = r.classesCount,
                )
            }
        }
        AdminEditScheduleSheet(
            schedule = target,
            rooms = roomSummaries,
            allSchedules = scheduleList,
            isLive = isLive,
            institution = institution,
            authToken = authToken,
            onDismiss = { editingScheduleRecord = null },
            onSaved = { updated ->
                scheduleList = scheduleList.map { if (it.id == updated.id) updated else it }
                editingScheduleRecord = null
                platformActions.performHapticFeedback(HapticPattern.Success)
                banner = "Updated ${updated.subjectCode} (${updated.section}) → ${updated.dayShort} ${updated.timeRange} · ${updated.roomName}."
                silentPortalRefresh()
            },
            onDeleted = { deletedId ->
                scheduleList = scheduleList.filterNot { it.id == deletedId }
                editingScheduleRecord = null
                platformActions.performHapticFeedback(HapticPattern.Warning)
                banner = "Removed schedule slot for ${target.subjectCode} (${target.section})."
                silentPortalRefresh()
            },
        )
    }

    // Quick-Add Sheet 1: Record Walk-In Tuition Payment
    if (showAddPaymentSheet) {
        var studentQuery by remember(prefillPaymentStudentId) { mutableStateOf(prefillPaymentStudentId) }
        var amountText by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("GCash") }
        var refText by remember { mutableStateOf("") }
        KoBottomSheet(onDismissRequest = {
            showAddPaymentSheet = false
            prefillPaymentStudentId = ""
        }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("QUICK CASHIER", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                        Text("Record tuition payment", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier.clip(CircleShape).clickable {
                            platformActions.scanStudentCode(
                                title = "Scan Student for Payment",
                                subtitle = "Scan student QR or barcode to prefill ID",
                                onScanned = { res ->
                                    scope.launch {
                                        val r = resolveScannedStudent(
                                            rawValue = res.rawValue,
                                            formatLabel = res.formatLabel,
                                            data = data,
                                            institution = institution,
                                            authToken = authToken,
                                        )
                                        if (r != null) studentQuery = r.studentId
                                    }
                                },
                                onInfo = { banner = it },
                            )
                        },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Scan ID", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                KoTextField(value = studentQuery, onValueChange = { studentQuery = it }, label = "Student ID or Email *", placeholder = "2024-00123", singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(
                        value = amountText,
                        onValueChange = { raw -> if (raw.all { it.isDigit() || it == '.' }) amountText = raw },
                        label = "Amount paid (₱) *",
                        placeholder = "5000.00",
                        singleLine = true,
                        tabularFigures = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    KoTextField(value = refText, onValueChange = { refText = it }, label = "OR / Ref #", placeholder = "OR-2026-9201", singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPaymentMethods.forEach { m ->
                        KoMorphChip(label = m, selected = method == m, onClick = { method = m })
                    }
                }
                val parsed = amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
                KoButton(
                    text = parsed?.let { "Post ${formatTuitionAmount(it)} & Deduct" } ?: "Post Payment",
                    enabled = studentQuery.isNotBlank() && parsed != null,
                    onClick = {
                        val amt = parsed ?: return@KoButton
                        showAddPaymentSheet = false
                        if (isLive) {
                            scope.launch {
                                recordAdminTuitionPayment(institution.serverUrl, authToken.orEmpty(), studentQuery, amt, method, refText.ifBlank { null }, null)
                                    .onSuccess { msg ->
                                        banner = msg
                                        portalState.adminDeductedTotal += amt
                                        loadCategory(AdminRecordCategory.Payments)
                                        silentPortalRefresh()
                                    }
                                    .onFailure { banner = it.message }
                            }
                        } else {
                            val newPay = AdminPaymentRecord(
                                id = "p-${paymentList.size + 10}",
                                studentName = data.offlineRoster.firstOrNull { it.studentId.equals(studentQuery.trim(), true) }?.fullName ?: "Student ${studentQuery.trim()}",
                                studentId = studentQuery.trim(),
                                receiptNumber = refText.trim().ifBlank { "OR-2026-${9200 + paymentList.size}" },
                                paymentMethod = method,
                                amount = amt,
                                status = "Paid",
                                paidAt = "Just now",
                                originKey = AdminTransactionOrigin.MobileAdmin.key,
                                originLabel = AdminTransactionOrigin.MobileAdmin.label,
                                originDetail = "Recorded via Mobile Admin Quick Cashier",
                                cashierName = "You",
                                primaryCategoryLabel = "Tuition Fee",
                            )
                            paymentList = listOf(newPay) + paymentList
                            portalState.adminDeductedTotal += amt
                            banner = "Posted ${formatTuitionAmount(amt)} ($method) and deducted from tuition."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Quick-Add Sheet 2: Department
    if (showAddDepartmentSheet) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var head by remember { mutableStateOf("") }
        var loc by remember { mutableStateOf("") }
        KoBottomSheet(onDismissRequest = { showAddDepartmentSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Add Department", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(value = code, onValueChange = { code = it.uppercase() }, label = "Code *", placeholder = "CAS", singleLine = true, modifier = Modifier.weight(0.7f))
                    KoTextField(value = name, onValueChange = { name = it }, label = "Department name *", placeholder = "College of Arts & Sciences", singleLine = true, modifier = Modifier.weight(1.5f))
                }
                KoTextField(value = head, onValueChange = { head = it }, label = "Department head", placeholder = "Dr. Elena Ramos", singleLine = true)
                KoTextField(value = loc, onValueChange = { loc = it }, label = "Office location", placeholder = "Humanities Hall 2F", singleLine = true)
                KoButton(
                    text = "Create Department",
                    enabled = code.trim().length >= 2 && name.trim().length >= 2,
                    onClick = {
                        showAddDepartmentSheet = false
                        if (isLive) {
                            scope.launch {
                                createAdminDepartment(institution.serverUrl, authToken.orEmpty(), code, name, head.ifBlank { null }, loc.ifBlank { null })
                                    .onSuccess { created ->
                                        departmentList = listOf(created) + departmentList
                                        banner = "Department ${created.code} created."
                                        silentPortalRefresh()
                                    }
                                    .onFailure { banner = it.message }
                            }
                        } else {
                            departmentList = listOf(
                                AdminDepartmentRecord("d-new-${departmentList.size}", code.trim().uppercase(), name.trim(), head.trim(), loc.trim()),
                            ) + departmentList
                            banner = "Department ${code.trim().uppercase()} created."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Quick-Add Sheet 3: Room
    if (showAddRoomSheet) {
        var rName by remember { mutableStateOf("") }
        var rBuilding by remember { mutableStateOf("Main Building") }
        var rType by remember { mutableStateOf("Classroom") }
        var rCapacity by remember { mutableStateOf("40") }
        KoBottomSheet(onDismissRequest = { showAddRoomSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Add Campus Room", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                KoTextField(value = rName, onValueChange = { rName = it }, label = "Room name *", placeholder = "CS Lab 402", singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(value = rBuilding, onValueChange = { rBuilding = it }, label = "Building", placeholder = "Science Wing", singleLine = true, modifier = Modifier.weight(1.3f))
                    KoTextField(
                        value = rCapacity,
                        onValueChange = { raw -> if (raw.all { it.isDigit() }) rCapacity = raw },
                        label = "Seats *",
                        placeholder = "40",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Classroom", "Computer Lab", "Lecture Hall", "Auditorium").forEach { t ->
                        KoMorphChip(label = t, selected = rType == t, onClick = { rType = t })
                    }
                }
                KoButton(
                    text = "Add Room",
                    enabled = rName.trim().length >= 2 && (rCapacity.toIntOrNull() ?: 0) > 0,
                    onClick = {
                        val cap = rCapacity.toIntOrNull() ?: 40
                        showAddRoomSheet = false
                        if (isLive) {
                            scope.launch {
                                createAdminRoom(institution.serverUrl, authToken.orEmpty(), rName, rBuilding, rType, cap)
                                    .onSuccess { created ->
                                        roomList = listOf(created) + roomList
                                        banner = "Room ${created.name} added."
                                        silentPortalRefresh()
                                    }
                                    .onFailure { banner = it.message }
                            }
                        } else {
                            roomList = listOf(AdminCampusRoom("r-new-${roomList.size}", rName.trim(), rBuilding.trim(), rType, cap, true, 0)) + roomList
                            banner = "Room ${rName.trim()} added."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Quick-Add Sheet 4: Event
    if (showAddEventSheet) {
        var eTitle by remember { mutableStateOf("") }
        var eCategory by remember { mutableStateOf("Academic") }
        var eLocation by remember { mutableStateOf("Main Auditorium") }
        var eCapacity by remember { mutableStateOf("200") }
        KoBottomSheet(onDismissRequest = { showAddEventSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Schedule Campus Event", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                KoTextField(value = eTitle, onValueChange = { eTitle = it }, label = "Event title *", placeholder = "Finals Clearance Orientation", singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(value = eLocation, onValueChange = { eLocation = it }, label = "Location", placeholder = "Main Auditorium", singleLine = true, modifier = Modifier.weight(1.3f))
                    KoTextField(
                        value = eCapacity,
                        onValueChange = { raw -> if (raw.all { it.isDigit() }) eCapacity = raw },
                        label = "Capacity",
                        placeholder = "200",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Academic", "Campus", "Faculty", "Operations").forEach { c ->
                        KoMorphChip(label = c, selected = eCategory == c, onClick = { eCategory = c })
                    }
                }
                KoButton(
                    text = "Publish Event",
                    enabled = eTitle.trim().length >= 2,
                    onClick = {
                        val cap = eCapacity.toIntOrNull() ?: 150
                        showAddEventSheet = false
                        if (isLive) {
                            scope.launch {
                                createAdminEvent(institution.serverUrl, authToken.orEmpty(), eTitle, eCategory, eLocation, cap)
                                    .onSuccess { created ->
                                        eventList = listOf(created) + eventList
                                        banner = "Event \"${created.title}\" published."
                                        silentPortalRefresh()
                                    }
                                    .onFailure { banner = it.message }
                            }
                        } else {
                            eventList = listOf(AdminUpcomingEvent("ev-new-${eventList.size}", eTitle.trim(), eCategory, eLocation.trim(), "Upcoming · 9:00 AM", "NEW", "EVT", 0, cap)) + eventList
                            banner = "Event \"${eTitle.trim()}\" published."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Reject Document Reason Sheet
    rejectDocTarget?.let { doc ->
        KoBottomSheet(onDismissRequest = { rejectDocTarget = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Return ${doc.documentLabel}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${doc.studentName} · ${doc.studentId}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                KoTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = "Reason for resubmission",
                    placeholder = "e.g. Scan is blurry or corner cut off",
                    singleLine = false,
                    minLines = 2,
                )
                KoButton(
                    text = "Return Document",
                    onClick = {
                        val reason = rejectReason.trim().ifBlank { "Please re-upload a clearer copy." }
                        rejectDocTarget = null
                        documentList = documentList.map { if (it.id == doc.id) it.copy(status = "rejected", rejectionReason = reason) else it }
                        if (isLive) {
                            scope.launch {
                                decideAdminStudentDocument(institution.serverUrl, authToken.orEmpty(), doc.id, "rejected", reason)
                                    .onSuccess {
                                        banner = it
                                        silentPortalRefresh()
                                    }
                                    .onFailure { banner = it.message }
                            }
                        } else {
                            banner = "Returned ${doc.documentLabel} to ${doc.studentName}."
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EmptyRecordCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    KoEmptyStateCard(
        icon = Icons.Outlined.Search,
        title = title,
        subtitle = subtitle,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
private fun DocumentVerifyCard(
    doc: AdminDocumentRecord,
    onVerify: () -> Unit,
    onReject: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isPending = doc.status == "pending_review"
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    }
                    Column {
                        Text(doc.documentLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${doc.studentName} · ${doc.studentId}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
                StatusPill(
                    text = when (doc.status) {
                        "verified" -> "Verified"
                        "rejected" -> "Returned"
                        else -> "Pending"
                    },
                    tone = when (doc.status) {
                        "verified" -> StatusTone.Success
                        "rejected" -> StatusTone.Error
                        else -> StatusTone.Warning
                    },
                )
            }
            if (doc.fileName.isNotBlank()) {
                Text("${doc.fileName} · ${doc.uploadedAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            if (isPending) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoButton(text = "Verify", onClick = onVerify, variant = KoButtonVariant.Primary, size = KoButtonSize.Small, modifier = Modifier.weight(1f))
                    KoButton(text = "Return", onClick = onReject, variant = KoButtonVariant.Tonal, size = KoButtonSize.Small, modifier = Modifier.weight(0.8f))
                }
            }
        }
    }
}

@Composable
private fun HoldRecordCard(
    hold: AdminHoldRecord,
    onRelease: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = if (hold.severity == "blocking") colors.error else colors.tertiary, modifier = Modifier.size(18.dp))
                    Column {
                        Text(hold.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${hold.studentName} · ${hold.studentId}", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                    }
                }
                StatusPill(text = hold.officeLabel.substringBefore(" "), tone = if (hold.severity == "blocking") StatusTone.Error else StatusTone.Warning)
            }
            Text(hold.reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Placed ${hold.placedAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onRelease),
                ) {
                    Text("Release Hold", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun PaymentRecordCard(
    pay: AdminPaymentRecord,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val origin = AdminTransactionOrigin.fromKey(pay.originKey)
    val visual = rememberOriginVisual(origin, colors)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = visual.shape,
                    color = visual.container,
                    contentColor = visual.onContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(visual.icon, contentDescription = pay.originLabel, modifier = Modifier.size(19.dp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(pay.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${pay.receiptNumber} · ${pay.paymentMethod} · ${pay.paidAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = visual.container.copy(alpha = 0.72f),
                            contentColor = visual.onContainer,
                        ) {
                            Text(
                                text = pay.originLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        if (pay.cashierName.isNotBlank()) {
                            Text(
                                text = pay.cashierName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatTuitionAmount(pay.amount),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun FacultyRecordCard(
    faculty: AdminFacultyRecord,
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onCycleStatus: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(faculty.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${faculty.department} · ${faculty.position}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(
                    shape = CircleShape,
                    color = when (faculty.status.lowercase()) {
                        "active" -> colors.tertiaryContainer
                        "on_leave" -> colors.secondaryContainer
                        else -> colors.errorContainer
                    },
                    contentColor = when (faculty.status.lowercase()) {
                        "active" -> colors.onTertiaryContainer
                        "on_leave" -> colors.onSecondaryContainer
                        else -> colors.onErrorContainer
                    },
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onCycleStatus),
                ) {
                    Text(
                        text = faculty.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${faculty.facultyId} · ${faculty.classesCount} classes", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (faculty.phone.isNotBlank()) {
                        Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(32.dp)) {
                            IconButton(onClick = onCall) { Icon(Icons.Outlined.Phone, contentDescription = "Call", tint = colors.onPrimaryContainer, modifier = Modifier.size(16.dp)) }
                        }
                    }
                    if (faculty.email.isNotBlank()) {
                        Surface(shape = CircleShape, color = colors.surfaceContainerHigh, modifier = Modifier.size(32.dp)) {
                            IconButton(onClick = onEmail) { Icon(Icons.Outlined.Email, contentDescription = "Email", tint = colors.primary, modifier = Modifier.size(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnrollmentRecordCard(enr: AdminEnrollmentRecord) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(enr.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${enr.studentId} · ${enr.program} · Yr ${enr.yearLevel}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Text("${enr.schoolYear} · Sem ${enr.semester} · ${enr.createdAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant.copy(alpha = 0.8f))
            }
            StatusPill(
                text = enr.status,
                tone = when {
                    enr.status.contains("Enrol", true) -> StatusTone.Success
                    enr.status.contains("Pend", true) -> StatusTone.Warning
                    else -> StatusTone.Primary
                },
            )
        }
    }
}

@Composable
private fun DepartmentRecordCard(
    dept: AdminDepartmentRecord,
    onToggleActive: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(dept.code, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = colors.primary)
                    Text(dept.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (dept.headName.isNotBlank()) {
                    Text("Head: ${dept.headName}${if (dept.location.isNotBlank()) " · ${dept.location}" else ""}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text("${dept.coursesCount} courses · ${dept.usersCount} members", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            KoSwitch(checked = dept.isActive, onCheckedChange = onToggleActive)
        }
    }
}

@Composable
private fun RoomRecordCard(
    room: AdminCampusRoom,
    onToggleActive: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(room.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${room.building} · ${room.type} · ${room.capacity} seats", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            KoSwitch(checked = room.isActive, onCheckedChange = onToggleActive)
        }
    }
}

@Composable
private fun CourseRecordCard(course: AdminCourseRecord) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(course.code, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = colors.primary)
                Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${course.units} units · ${course.subjectsCount} subjects", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
            }
            Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                Text("${course.studentsCount}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun EventRecordCard(event: AdminUpcomingEvent) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(14.dp), color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, modifier = Modifier.size(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(event.dayBadge, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    Text(event.monthBadge, style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(event.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${event.location} · ${event.startsAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                if (event.maxAttendees > 0) {
                    Text("${event.rsvpCount} / ${event.maxAttendees} RSVPs · ${event.category}", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.primary)
                }
            }
        }
    }
}

@Composable
private fun StudentRecordCard(
    student: AdminStudentDossier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasHolds = student.activeHolds.isNotEmpty()
    val initials = student.fullName.split(' ').filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "S" }
    val statusTone = when (student.status.lowercase()) {
        "enrolled", "active" -> StatusTone.Success
        "graduated" -> StatusTone.Primary
        "on leave", "on_leave", "applicant" -> StatusTone.Warning
        "withdrawn", "dropped", "dropped out", "hold" -> StatusTone.Error
        else -> StatusTone.Neutral
    }
    val typeBadge = when (student.studentType.lowercase()) {
        "shs" -> "SHS"
        "tesda" -> "TESDA"
        "dhrt" -> "DHRT"
        else -> "College"
    }
    val academicSubtitle = listOf(student.studentId, student.program, student.yearLevel)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val contactSubtitle = listOf(
        student.email,
        student.lrn.takeIf { it.isNotBlank() }?.let { "LRN $it" } ?: student.phone,
    ).filter { it.isNotBlank() }.joinToString(" · ")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NotchShape)
            .clickable(onClick = onClick),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = SquircleShape,
                    color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(student.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(academicSubtitle, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (contactSubtitle.isNotBlank()) {
                        Text(contactSubtitle, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Surface(
                    shape = if (hasHolds) CloverShape(0.14f) else SoftStarburstShape(10),
                    color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasHolds) Icons.Outlined.WarningAmber else Icons.Outlined.Person,
                            contentDescription = null,
                            tint = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(text = student.status, tone = statusTone)
                    StatusPill(text = typeBadge, tone = StatusTone.Neutral)
                    if (hasHolds) {
                        StatusPill(text = "${student.activeHolds.size} Hold", tone = StatusTone.Error)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("View & Edit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ClassRecordCard(
    cls: AdminClassSnapshot,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ratio = if (cls.capacity > 0) (cls.enrolledCount.toFloat() / cls.capacity.toFloat()).coerceIn(0f, 1f) else 0f
    val isFull = ratio >= 0.95f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ScheduleBlockShape)
            .clickable(onClick = onClick),
        shape = ScheduleBlockShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                    Text(
                        text = "${cls.subjectCode} · ${cls.section}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "${cls.enrolledCount}/${cls.capacity} seats",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = if (isFull) colors.error else colors.primary,
                )
            }
            Text(cls.subjectTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(cls.facultyName, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.MeetingRoom, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(cls.roomName, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                    Text(cls.scheduleSummary, style = MaterialTheme.typography.labelSmall, color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
                Icon(Icons.Outlined.ChevronRight, contentDescription = "View class details", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (isFull) colors.error else colors.primary,
                trackColor = colors.surfaceContainerHighest,
            )
        }
    }
}

@Composable
private fun ScheduleRecordCard(
    schedule: AdminScheduleRecord,
    onClick: () -> Unit,
    onEdit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ScheduleBlockShape)
            .clickable(onClick = onClick),
        shape = ScheduleBlockShape,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = SquircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                modifier = Modifier.width(62.dp).height(58.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp),
                ) {
                    Text(
                        text = schedule.dayShort.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = schedule.startTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"),
                        maxLines = 1,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${schedule.subjectCode} · ${schedule.section}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = schedule.timeRange,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Text(
                    text = schedule.subjectTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOf(schedule.facultyName, schedule.roomName, schedule.building).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onEdit),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit schedule slot",
                    modifier = Modifier.padding(8.dp).size(16.dp),
                )
            }
        }
    }
}

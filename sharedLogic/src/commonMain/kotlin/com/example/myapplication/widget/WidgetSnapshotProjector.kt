package com.example.myapplication.widget

import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.greetingName
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.KoCapabilities
import kotlin.math.round

enum class WidgetTone {
    Neutral,
    Primary,
    Success,
    Warning,
    Error,
}

data class WidgetNoticeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String = "",
    val unread: Boolean = true,
)

data class WidgetNoticeSummary(
    val unreadCount: Int = 0,
    val items: List<WidgetNoticeItem> = emptyList(),
)

data class WidgetMetric(
    val label: String,
    val value: String,
    val tone: WidgetTone = WidgetTone.Neutral,
    val target: PushDeepLinkTarget? = null,
)

data class WidgetActionChip(
    val id: String,
    val label: String,
    val badge: String? = null,
    val iconKey: String,
    val target: PushDeepLinkTarget,
)

data class WidgetListRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val trailingBadge: String? = null,
    val tone: WidgetTone = WidgetTone.Neutral,
    val target: PushDeepLinkTarget,
    val progressFraction: Float? = null,
    val accentIndex: Int = 0,
    val iconKey: String? = null,
)

/**
 * Unified input bundle hydrated from local persisted caches for deterministic widget projection.
 * Notice: when [isLiveSession] is `true` and the active role's portal data is `null`, the projector
 * NEVER falls back to sample/demo data — it produces an explicit `SyncPending` model instead.
 */
data class WidgetInputSnapshot(
    val institutionName: String,
    val institutionShortCode: String,
    val account: PortalAccount?,
    val isLiveSession: Boolean,
    val biometricLockEnabled: Boolean,
    val capabilities: Set<String> = DEFAULT_CAPABILITIES,
    val lastSyncedLabel: String? = null,
    val isoDayOfWeek: Int = 1,
    val nowMinutes: Int = 9 * 60,
    val localGateScansToday: Int = 0,
    val studentData: StudentPortalData? = null,
    val studentDueSoon: List<StudentDueSoonItem> = emptyList(),
    val facultyData: FacultyPortalData? = null,
    val adminData: AdminPortalData? = null,
    val notices: WidgetNoticeSummary = WidgetNoticeSummary(),
)

/** Model rendered by the universal `Today` widget across all roles and signed-out state. */
data class TodayWidgetModel(
    val headerTitle: String,
    val headerSubtitle: String,
    val badgeLabel: String,
    val badgeTone: WidgetTone,
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val progressFraction: Float? = null,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val weeklyLoadCounts: List<Int> = emptyList(),
    val todayDayIndex: Int = -1,
    val metrics: List<WidgetMetric> = emptyList(),
    val previewRows: List<WidgetListRow> = emptyList(),
    val primaryActionTarget: PushDeepLinkTarget? = null,
    val primaryActionLabel: String = "Open app",
    val footerLabel: String,
    val isSignedOut: Boolean = false,
    val isSyncPending: Boolean = false,
    val isPrivacyLocked: Boolean = false,
)

enum class StudentStudyTab(val key: String, val label: String) {
    Deadlines("deadlines", "Deadlines"),
    Timetable("timetable", "Timetable"),
    Tasks("tasks", "Tasks");

    companion object {
        fun fromKey(raw: String?): StudentStudyTab =
            entries.firstOrNull { it.key == raw } ?: Deadlines
    }
}

data class StudentStudyWidgetModel(
    val headerTitle: String,
    val headerSubtitle: String,
    val activeTab: StudentStudyTab,
    val showNextDayTimetable: Boolean,
    val timetableDayLabel: String,
    val canToggleNextDay: Boolean,
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val heroProgress: Float? = null,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val weeklyLoadCounts: List<Int> = emptyList(),
    val todayDayIndex: Int = -1,
    val overdueCount: Int = 0,
    val dueSoonCount: Int = 0,
    val rows: List<WidgetListRow> = emptyList(),
    val emptyTitle: String = "",
    val emptySubtitle: String = "",
    val footerLabel: String = "",
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class StudentQuickDockModel(
    val headerTitle: String,
    val actions: List<WidgetActionChip> = emptyList(),
    val idHolderName: String = "",
    val idNumber: String = "",
    val idMeta: String = "",
    val idBadge: String = "Enrolled",
    val gwaLabel: String = "—",
    val dueSoonLabel: String = "0 due",
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

enum class FacultyProductivityTab(val key: String, val label: String) {
    Grading("grading", "Grading"),
    Today("today", "Today"),
    Alerts("alerts", "Alerts");

    companion object {
        fun fromKey(raw: String?): FacultyProductivityTab =
            entries.firstOrNull { it.key == raw } ?: Grading
    }
}

data class FacultyProductivityWidgetModel(
    val headerTitle: String,
    val headerSubtitle: String,
    val activeTab: FacultyProductivityTab,
    val showNextDaySchedule: Boolean,
    val scheduleDayLabel: String,
    val canToggleNextDay: Boolean,
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val heroProgress: Float? = null,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val overallGradedFraction: Float = 0f,
    val overallGradedPercent: Int = 0,
    val weeklyLoadCounts: List<Int> = emptyList(),
    val todayDayIndex: Int = -1,
    val totalUngradedCount: Int = 0,
    val sectionsPendingCount: Int = 0,
    val rows: List<WidgetListRow> = emptyList(),
    val emptyTitle: String = "",
    val emptySubtitle: String = "",
    val footerLabel: String = "",
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class FacultyQuickDockModel(
    val headerTitle: String,
    val actions: List<WidgetActionChip> = emptyList(),
    val idHolderName: String = "",
    val idNumber: String = "",
    val departmentLabel: String = "",
    val gradedProgressFraction: Float = 0f,
    val gradedProgressLabel: String = "",
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

enum class AdminOpsTab(val key: String, val label: String) {
    Queue("queue", "Queue"),
    Campus("campus", "Campus"),
    Alerts("alerts", "Alerts");

    companion object {
        fun fromKey(raw: String?): AdminOpsTab =
            entries.firstOrNull { it.key == raw } ?: Queue
    }
}

data class AdminOperationsWidgetModel(
    val headerTitle: String,
    val deskTitle: String,
    val activeTab: AdminOpsTab,
    val statusBadge: String,
    val statusTone: WidgetTone,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val heroGaugeFraction: Float? = null,
    val metrics: List<WidgetMetric> = emptyList(),
    val rows: List<WidgetListRow> = emptyList(),
    val emptyTitle: String = "",
    val emptySubtitle: String = "",
    val footerLabel: String = "",
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class AdminQuickDockModel(
    val headerTitle: String,
    val deskTitle: String,
    val actions: List<WidgetActionChip> = emptyList(),
    val staffName: String = "",
    val staffId: String = "",
    val staffOffice: String = "",
    val canUseGateScanner: Boolean = false,
    val gateScansTodayLabel: String = "",
    val offlineRosterLabel: String = "",
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

/**
 * Pure, deterministic projector that transforms cached portal snapshots + live device clock
 * into compact, role-exclusive, privacy-aware models for all 7 Android Glance widgets.
 */
object WidgetSnapshotProjector {

    private const val PRIVACY_HIDDEN = "Hidden · Unlock in app"

    // -------------------------------------------------------------------------
    // 1. Universal `Today` Widget
    // -------------------------------------------------------------------------

    fun projectToday(input: WidgetInputSnapshot): TodayWidgetModel {
        val account = input.account ?: return TodayWidgetModel(
            headerTitle = input.institutionName,
            headerSubtitle = "Campus Companion",
            badgeLabel = "Signed out",
            badgeTone = WidgetTone.Neutral,
            heroEyebrow = "GET STARTED",
            heroTitle = "Sign in to ${input.institutionName}",
            heroSubtitle = "Your student, faculty, or staff widgets unlock automatically after sign-in.",
            primaryActionLabel = "Sign in",
            footerLabel = "Role-adaptive widgets",
            isSignedOut = true,
        )

        val syncFooter = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: if (input.isLiveSession) "Tap refresh to sync" else "Preview campus"

        return when (account.role) {
            PortalRole.Student -> projectTodayStudent(input, account, syncFooter)
            PortalRole.Faculty -> projectTodayFaculty(input, account, syncFooter)
            PortalRole.Admin -> projectTodayAdmin(input, account, syncFooter)
        }
    }

    private fun projectTodayStudent(
        input: WidgetInputSnapshot,
        account: PortalAccount,
        syncFooter: String,
    ): TodayWidgetModel {
        val data = input.studentData
        if (data == null) {
            return syncPendingToday(
                institution = input.institutionName,
                roleLabel = "Student",
                greeting = account.greetingName() ?: account.id,
            )
        }

        val greeting = account.greetingName() ?: account.id
        val dueItems = mergedStudentDueSoon(data, input.studentDueSoon)
        val overdueCount = dueItems.count { it.isOverdue }
        val blockingHolds = data.activeHolds.filter { it.isBlocking }

        val sessions = data.courses.flatMap { course ->
            course.sessions.mapNotNull { session ->
                WidgetClockResolver.toTimedSession(session, course)
            }
        }
        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = input.isoDayOfWeek,
            nowMinutes = input.nowMinutes,
            sessions = sessions,
        )

        val (eyebrow, title, subtitle, progress, target) = when {
            data.isGraduated -> {
                val alumni = data.effectiveAlumniProfile
                val nextEvent = data.events.firstOrNull()
                HeroSlot(
                    eyebrow = alumni?.classLabel?.uppercase() ?: "ALUMNI",
                    title = nextEvent?.title ?: "Welcome back, $greeting",
                    subtitle = nextEvent?.let { "${it.dateLabel} · ${it.location}" }
                        ?: "Alumni credentials & campus events ready",
                    progress = null,
                    target = PushDeepLinkTarget.StudentDocuments,
                )
            }
            !data.isEnrolledCurrentTerm -> {
                val journey = data.enrollmentStatus.journey
                HeroSlot(
                    eyebrow = data.enrollmentStatus.studentStatusLabel.uppercase(),
                    title = journey?.statusLabel ?: data.enrollmentStatus.headline.ifBlank { "Enrollment status" },
                    subtitle = journey?.let { "Step ${it.currentStep}/${it.totalSteps} · ${it.subjectsCount} subjects" }
                        ?: data.enrollmentStatus.message.ifBlank { "Open enrollment status in app" },
                    progress = journey?.let {
                        if (it.totalSteps > 0) (it.currentStep.toFloat() / it.totalSteps.toFloat()).coerceIn(0f, 1f) else null
                    },
                    target = PushDeepLinkTarget.StudentEnrollment,
                )
            }
            else -> when (status) {
                is WidgetScheduleStatus.InProgress -> HeroSlot(
                    eyebrow = "IN CLASS · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                    title = "${status.session.payload.code} · ${status.session.payload.title}",
                    subtitle = "${status.session.room} · until ${status.session.endLabel}",
                    progress = status.progressFraction,
                    target = PushDeepLinkTarget.StudentSchedule,
                )
                is WidgetScheduleStatus.UpNextToday -> HeroSlot(
                    eyebrow = "UP NEXT · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                    title = "${status.session.payload.code} · ${status.session.payload.title}",
                    subtitle = "${status.session.startLabel} · ${status.session.room}",
                    progress = null,
                    target = PushDeepLinkTarget.StudentSchedule,
                )
                is WidgetScheduleStatus.NextTeachingDay -> HeroSlot(
                    eyebrow = "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                    title = "${status.session.payload.code} · ${status.session.payload.title}",
                    subtitle = "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                    progress = null,
                    target = PushDeepLinkTarget.StudentSchedule,
                )
                WidgetScheduleStatus.NoSchedule -> HeroSlot(
                    eyebrow = "STUDY FOCUS",
                    title = dueItems.firstOrNull()?.title ?: "No classes scheduled",
                    subtitle = dueItems.firstOrNull()?.let {
                        "${it.subjectCode} · ${formatClassworkDueLabel(it.dueAt, it.dueDate, it.isOverdue)}"
                    } ?: "All clear for now, $greeting",
                    progress = null,
                    target = if (dueItems.isNotEmpty()) {
                        PushDeepLinkTarget.StudentClasswork(dueItems.first().classId, dueItems.first().postId)
                    } else {
                        PushDeepLinkTarget.StudentSchedule
                    },
                )
            }
        }

        val metrics = buildList {
            if (KoCapabilities.LMS_CLASSROOM in input.capabilities) {
                add(
                    WidgetMetric(
                        label = if (overdueCount > 0) "Overdue" else "Due soon",
                        value = if (overdueCount > 0) "$overdueCount" else "${dueItems.size}",
                        tone = if (overdueCount > 0) WidgetTone.Error else if (dueItems.isNotEmpty()) WidgetTone.Warning else WidgetTone.Success,
                        target = PushDeepLinkTarget.StudentClasswork(),
                    ),
                )
            }
            if (KoCapabilities.STUDENT_GRADES in input.capabilities) {
                add(
                    WidgetMetric(
                        label = "GWA",
                        value = if (input.biometricLockEnabled) "Locked" else (data.formattedDisplayGwa ?: "—"),
                        tone = WidgetTone.Primary,
                        target = PushDeepLinkTarget.StudentGrades,
                    ),
                )
            }
            if (data.financeEnabled && KoCapabilities.STUDENT_FINANCE in input.capabilities) {
                add(
                    WidgetMetric(
                        label = "Balance",
                        value = if (input.biometricLockEnabled) "Locked" else data.tuitionBalance,
                        tone = if (blockingHolds.any { it.isFinanceRelated }) WidgetTone.Error else WidgetTone.Neutral,
                        target = PushDeepLinkTarget.StudentFinance(),
                    ),
                )
            }
        }.take(3)

        val previewRows = buildList {
            if (blockingHolds.isNotEmpty()) {
                val hold = blockingHolds.first()
                add(
                    WidgetListRow(
                        id = "hold_${hold.id}",
                        title = hold.title,
                        subtitle = "${hold.officeLabel} hold",
                        trailingBadge = "Hold",
                        tone = WidgetTone.Error,
                        target = if (hold.isFinanceRelated && data.financeEnabled) {
                            PushDeepLinkTarget.StudentFinance()
                        } else {
                            PushDeepLinkTarget.StudentEnrollment
                        },
                    ),
                )
            }
            dueItems.take(2).forEachIndexed { idx, item ->
                add(
                    WidgetListRow(
                        id = "due_${item.postId}",
                        title = "${item.subjectCode} · ${item.title}",
                        subtitle = formatClassworkDueLabel(item.dueAt, item.dueDate, item.isOverdue),
                        trailingBadge = if (item.isOverdue) "Overdue" else item.type.label,
                        tone = if (item.isOverdue) WidgetTone.Error else WidgetTone.Warning,
                        target = PushDeepLinkTarget.StudentClasswork(item.classId, item.postId),
                        accentIndex = idx,
                        iconKey = if (item.type.wireValue == "quiz") "quiz" else "assignment",
                    ),
                )
            }
        }.take(2)

        val badgeLabel = when {
            overdueCount > 0 -> "$overdueCount overdue"
            blockingHolds.isNotEmpty() -> "${blockingHolds.size} hold"
            dueItems.isNotEmpty() -> "${dueItems.size} due"
            else -> "On track"
        }
        val badgeTone = when {
            overdueCount > 0 || blockingHolds.isNotEmpty() -> WidgetTone.Error
            dueItems.isNotEmpty() -> WidgetTone.Warning
            else -> WidgetTone.Success
        }

        val (statVal, statUnit) = resolveScheduleHeroStat(
            status = status,
            fallbackValue = "${dueItems.size}",
            fallbackUnit = if (overdueCount > 0) "OVERDUE" else "DUE",
        )

        return TodayWidgetModel(
            headerTitle = input.institutionName,
            headerSubtitle = data.termShort.ifBlank { data.term },
            badgeLabel = badgeLabel,
            badgeTone = badgeTone,
            heroEyebrow = eyebrow,
            heroTitle = title,
            heroSubtitle = subtitle,
            progressFraction = progress,
            heroStatValue = statVal,
            heroStatUnit = statUnit,
            weeklyLoadCounts = computeWeeklyLoadCounts(sessions),
            todayDayIndex = isoToWeekIndex(input.isoDayOfWeek),
            metrics = metrics,
            previewRows = previewRows,
            primaryActionTarget = target,
            primaryActionLabel = "Open",
            footerLabel = syncFooter,
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    private fun projectTodayFaculty(
        input: WidgetInputSnapshot,
        account: PortalAccount,
        syncFooter: String,
    ): TodayWidgetModel {
        val data = input.facultyData
        if (data == null) {
            return syncPendingToday(
                institution = input.institutionName,
                roleLabel = "Faculty",
                greeting = account.greetingName() ?: account.id,
            )
        }

        val sessions = data.sections.flatMap { section ->
            section.sessions.mapNotNull { session ->
                WidgetClockResolver.toTimedSession(session, section)
            }
        }
        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = input.isoDayOfWeek,
            nowMinutes = input.nowMinutes,
            sessions = sessions,
        )

        val totalUngraded = computeFacultyUngradedTotal(data)
        val sectionsPending = data.sections.count { sectionUngradedCount(it) > 0 && !it.allGradesFinalized }
        val totalAtRisk = data.sections.sumOf { it.atRisk }

        val (eyebrow, title, subtitle, progress, target) = when (status) {
            is WidgetScheduleStatus.InProgress -> HeroSlot(
                eyebrow = "TEACHING NOW · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.room} · ${status.session.payload.enrolled} students · ends ${status.session.endLabel}",
                progress = status.progressFraction,
                target = PushDeepLinkTarget.FacultyClasses(status.session.payload.code),
            )
            is WidgetScheduleStatus.UpNextToday -> HeroSlot(
                eyebrow = "NEXT CLASS · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.startLabel} · ${status.session.room} · ${status.session.payload.enrolled} students",
                progress = null,
                target = PushDeepLinkTarget.FacultyClasses(status.session.payload.code),
            )
            is WidgetScheduleStatus.NextTeachingDay -> HeroSlot(
                eyebrow = "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                progress = null,
                target = PushDeepLinkTarget.FacultyToday,
            )
            WidgetScheduleStatus.NoSchedule -> HeroSlot(
                eyebrow = "TEACHING DESK",
                title = if (data.sections.isNotEmpty()) "${data.sections.size} active sections" else "No classes this term",
                subtitle = if (totalUngraded > 0) "$totalUngraded grades pending across $sectionsPending sections" else "All sections up to date",
                progress = null,
                target = PushDeepLinkTarget.FacultyClasses(),
            )
        }

        val metrics = listOf(
            WidgetMetric(
                label = "Ungraded",
                value = "$totalUngraded",
                tone = if (totalUngraded > 0) WidgetTone.Warning else WidgetTone.Success,
                target = PushDeepLinkTarget.FacultyGrading,
            ),
            WidgetMetric(
                label = "Sections",
                value = "${data.sections.size}",
                tone = WidgetTone.Primary,
                target = PushDeepLinkTarget.FacultyClasses(),
            ),
            WidgetMetric(
                label = "At-risk",
                value = if (input.biometricLockEnabled) "Locked" else "$totalAtRisk",
                tone = if (!input.biometricLockEnabled && totalAtRisk > 0) WidgetTone.Error else WidgetTone.Neutral,
                target = PushDeepLinkTarget.FacultyClasses(),
            ),
        )

        val topGradingRows = data.sections
            .map { it to sectionUngradedCount(it) }
            .filter { (sec, ungraded) -> ungraded > 0 && !sec.allGradesFinalized }
            .sortedByDescending { it.second }
            .take(2)
            .mapIndexed { idx, (sec, ungraded) ->
                val secProgress = if (sec.enrolled > 0) (sec.graded.toFloat() / sec.enrolled.toFloat()).coerceIn(0f, 1f) else 1f
                WidgetListRow(
                    id = "fac_sec_${sec.classId ?: sec.code}",
                    title = "${sec.code} · ${sec.title}",
                    subtitle = "${sec.graded}/${sec.enrolled} graded",
                    trailingBadge = "$ungraded left",
                    tone = WidgetTone.Warning,
                    target = PushDeepLinkTarget.FacultyClasses(sec.code),
                    progressFraction = secProgress,
                    accentIndex = idx,
                    iconKey = "grading",
                )
            }

        val totalEnrolled = data.sections.sumOf { it.enrolled }.coerceAtLeast(0)
        val totalGraded = data.sections.sumOf { it.graded.coerceIn(0, it.enrolled.coerceAtLeast(0)) }
        val overallGradedFrac = if (totalEnrolled > 0) (totalGraded.toFloat() / totalEnrolled.toFloat()).coerceIn(0f, 1f) else 1f
        val overallGradedPct = round(overallGradedFrac * 100f).toInt()
        val (statVal, statUnit) = if (status is WidgetScheduleStatus.InProgress) {
            WidgetClockResolver.formatCountdown(status.minutesRemaining) to "LEFT"
        } else {
            "$overallGradedPct%" to "GRADED"
        }

        return TodayWidgetModel(
            headerTitle = input.institutionName,
            headerSubtitle = data.term,
            badgeLabel = if (totalUngraded > 0) "$totalUngraded to grade" else "All graded",
            badgeTone = if (totalUngraded > 0) WidgetTone.Warning else WidgetTone.Success,
            heroEyebrow = eyebrow,
            heroTitle = title,
            heroSubtitle = subtitle,
            progressFraction = progress ?: overallGradedFrac,
            heroStatValue = statVal,
            heroStatUnit = statUnit,
            weeklyLoadCounts = computeWeeklyLoadCounts(sessions),
            todayDayIndex = isoToWeekIndex(input.isoDayOfWeek),
            metrics = metrics,
            previewRows = topGradingRows,
            primaryActionTarget = target,
            primaryActionLabel = "Open",
            footerLabel = syncFooter,
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    private fun projectTodayAdmin(
        input: WidgetInputSnapshot,
        account: PortalAccount,
        syncFooter: String,
    ): TodayWidgetModel {
        val data = input.adminData
        if (data == null) {
            return syncPendingToday(
                institution = input.institutionName,
                roleLabel = "Staff",
                greeting = account.greetingName() ?: account.id,
            )
        }

        val deskTitle = resolveAdminDeskTitle(data)
        val metrics = buildPermittedAdminMetrics(
            data = data,
            biometricLocked = input.biometricLockEnabled,
            localGateScansToday = input.localGateScansToday,
        ).take(3)

        val rows = buildPermittedAdminQueueRows(
            data = data,
            biometricLocked = input.biometricLockEnabled,
        ).take(2)

        val heroTarget = when {
            data.hasPermission(AdminPermission.MANAGE_APPROVALS) && data.pendingApprovalsCount > 0 ->
                PushDeepLinkTarget.AdminInbox()
            data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS) && data.financeSummary.openTuitionRequests > 0 ->
                PushDeepLinkTarget.AdminTuitionQueue()
            data.hasPermission(AdminPermission.GATE_VERIFICATION) ->
                PushDeepLinkTarget.AdminTool("gate_scanner")
            else -> PushDeepLinkTarget.NotificationCenter()
        }

        val (heroTitle, heroSub) = when {
            data.hasPermission(AdminPermission.MANAGE_APPROVALS) && data.pendingApprovalsCount > 0 ->
                "${data.pendingApprovalsCount} pending approvals" to
                    (if (data.urgentApprovalsCount > 0) "${data.urgentApprovalsCount} urgent waiting review" else "Tap to review inbox")
            data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS) && data.financeSummary.openTuitionRequests > 0 ->
                "${data.financeSummary.openTuitionRequests} tuition requests" to "Open finance reconciliation queue"
            data.hasPermission(AdminPermission.GATE_VERIFICATION) ->
                "Gate scanner ready" to
                    if (input.localGateScansToday > 0) "${input.localGateScansToday} scans logged on this device today"
                    else "${data.offlineRoster.size} IDs cached for offline check"
            else ->
                deskTitle to data.serverHealthLabel
        }

        val badgeLabel = when {
            data.termContext.maintenanceMode -> "Maintenance"
            data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) && data.serverMetrics.failedJobs > 0 ->
                "${data.serverMetrics.failedJobs} failed jobs"
            data.hasPermission(AdminPermission.MANAGE_APPROVALS) && data.urgentApprovalsCount > 0 ->
                "${data.urgentApprovalsCount} urgent"
            else -> "Healthy"
        }
        val badgeTone = when {
            data.termContext.maintenanceMode -> WidgetTone.Warning
            data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) && data.serverMetrics.failedJobs > 0 -> WidgetTone.Error
            data.hasPermission(AdminPermission.MANAGE_APPROVALS) && data.urgentApprovalsCount > 0 -> WidgetTone.Warning
            else -> WidgetTone.Success
        }

        val (adminStatVal, adminStatUnit, adminGauge) = resolveAdminHeroVisual(
            data = data,
            biometricLocked = input.biometricLockEnabled,
            localGateScansToday = input.localGateScansToday,
        )

        return TodayWidgetModel(
            headerTitle = input.institutionName,
            headerSubtitle = deskTitle,
            badgeLabel = badgeLabel,
            badgeTone = badgeTone,
            heroEyebrow = data.termContext.semesterLabel.uppercase().ifBlank { "CAMPUS OPS" },
            heroTitle = heroTitle,
            heroSubtitle = heroSub,
            progressFraction = adminGauge,
            heroStatValue = adminStatVal,
            heroStatUnit = adminStatUnit,
            metrics = metrics,
            previewRows = rows,
            primaryActionTarget = heroTarget,
            primaryActionLabel = "Open",
            footerLabel = syncFooter,
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    private fun syncPendingToday(
        institution: String,
        roleLabel: String,
        greeting: String,
    ): TodayWidgetModel = TodayWidgetModel(
        headerTitle = institution,
        headerSubtitle = "$roleLabel portal",
        badgeLabel = "Sync needed",
        badgeTone = WidgetTone.Warning,
        heroEyebrow = "CONNECTING",
        heroTitle = "Open $institution to sync",
        heroSubtitle = "Signed in as $greeting · refresh to load live data.",
        primaryActionLabel = "Open app",
        footerLabel = "Waiting for first sync",
        isSyncPending = true,
    )

    // -------------------------------------------------------------------------
    // 2. Student Study Planner Widget (`StudentStudyWidget`)
    // -------------------------------------------------------------------------

    fun projectStudentStudy(
        input: WidgetInputSnapshot,
        tab: StudentStudyTab,
        showNextDay: Boolean = false,
    ): StudentStudyWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Student) {
            return StudentStudyWidgetModel(
                headerTitle = input.institutionName,
                headerSubtitle = "Student Study Planner",
                activeTab = tab,
                showNextDayTimetable = false,
                timetableDayLabel = "",
                canToggleNextDay = false,
                heroEyebrow = "STUDENT WIDGET",
                heroTitle = "Student account required",
                heroSubtitle = "Sign in with a student account to use Study Planner.",
                isUnavailableForRole = true,
            )
        }
        val data = input.studentData
        if (data == null) {
            return StudentStudyWidgetModel(
                headerTitle = input.institutionName,
                headerSubtitle = "Study Planner",
                activeTab = tab,
                showNextDayTimetable = false,
                timetableDayLabel = "",
                canToggleNextDay = false,
                heroEyebrow = "SYNC PENDING",
                heroTitle = "Open app to sync classes",
                heroSubtitle = "Your live timetable and LMS deadlines will appear here.",
                isSyncPending = true,
            )
        }

        val dueItems = mergedStudentDueSoon(data, input.studentDueSoon)
        val overdueCount = dueItems.count { it.isOverdue }
        val sessions = data.courses.flatMap { course ->
            course.sessions.mapNotNull { WidgetClockResolver.toTimedSession(it, course) }
        }
        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = input.isoDayOfWeek,
            nowMinutes = input.nowMinutes,
            sessions = sessions,
        )

        val (heroEyebrow, heroTitle, heroSubtitle, heroProgress) = when (status) {
            is WidgetScheduleStatus.InProgress -> Quad(
                "IN CLASS · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.session.room} · until ${status.session.endLabel}",
                status.progressFraction,
            )
            is WidgetScheduleStatus.UpNextToday -> Quad(
                "NEXT CLASS · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.session.startLabel} · ${status.session.room}",
                null,
            )
            is WidgetScheduleStatus.NextTeachingDay -> Quad(
                "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                null,
            )
            WidgetScheduleStatus.NoSchedule -> Quad(
                "STUDY PLANNER",
                if (overdueCount > 0) "$overdueCount overdue task${if (overdueCount == 1) "" else "s"}" else "${dueItems.size} upcoming deadlines",
                data.termShort.ifBlank { data.term },
                null,
            )
        }

        val availableDays = sessions.map { it.day }.toSet()
        val todayClassDay = WidgetClockResolver.isoDayOfWeekToClassDay(input.isoDayOfWeek)
        val nextDayPair = WidgetClockResolver.nextActiveDayAfter(input.isoDayOfWeek, availableDays)
        val canToggleNextDay = availableDays.isNotEmpty() && (todayClassDay != null && nextDayPair != null && nextDayPair.first != todayClassDay)

        val selectedTimetableDay: ClassDay? = when {
            showNextDay && nextDayPair != null -> nextDayPair.first
            todayClassDay != null && todayClassDay in availableDays -> todayClassDay
            nextDayPair != null -> nextDayPair.first
            else -> todayClassDay
        }
        val timetableDayLabel = when {
            selectedTimetableDay == null -> "No classes"
            selectedTimetableDay == todayClassDay && !showNextDay -> "Today · ${selectedTimetableDay.short}"
            nextDayPair != null && selectedTimetableDay == nextDayPair.first ->
                "${WidgetClockResolver.formatDaysAwayLabel(nextDayPair.first, nextDayPair.second)} · ${nextDayPair.first.short}"
            else -> selectedTimetableDay.long
        }

        val rows: List<WidgetListRow>
        val emptyTitle: String
        val emptySubtitle: String

        when (tab) {
            StudentStudyTab.Deadlines -> {
                rows = dueItems.take(8).mapIndexed { idx, item ->
                    WidgetListRow(
                        id = "deadline_${item.postId}",
                        title = item.title,
                        subtitle = "${item.subjectCode} · ${formatClassworkDueLabel(item.dueAt, item.dueDate, item.isOverdue)}",
                        trailingBadge = if (item.isOverdue) "Overdue" else item.totalPoints?.let { "${it}pt" } ?: item.type.label,
                        tone = if (item.isOverdue) WidgetTone.Error else WidgetTone.Warning,
                        target = PushDeepLinkTarget.StudentClasswork(item.classId, item.postId),
                        accentIndex = idx,
                        iconKey = if (item.type.wireValue == "quiz") "quiz" else "assignment",
                    )
                }
                emptyTitle = "No pending deadlines"
                emptySubtitle = "All assignments and quizzes are caught up."
            }

            StudentStudyTab.Timetable -> {
                val daySessions = if (selectedTimetableDay != null) {
                    sessions.filter { it.day == selectedTimetableDay }
                        .sortedBy { it.startMinutes }
                } else {
                    emptyList()
                }
                rows = daySessions.take(8).mapIndexed { idx, s ->
                    val isNow = selectedTimetableDay == todayClassDay &&
                        input.nowMinutes >= s.startMinutes &&
                        input.nowMinutes < s.endMinutes
                    WidgetListRow(
                        id = "tt_${s.day.name}_${idx}_${s.payload.code}",
                        title = "${s.payload.code} · ${s.payload.title}",
                        subtitle = "${s.startLabel}–${s.endLabel} · ${s.room}",
                        trailingBadge = if (isNow) "Now" else s.startLabel,
                        tone = if (isNow) WidgetTone.Primary else WidgetTone.Neutral,
                        target = if (s.payload.id != null && KoCapabilities.LMS_CLASSROOM in input.capabilities) {
                            PushDeepLinkTarget.StudentClasswork(classId = s.payload.id)
                        } else {
                            PushDeepLinkTarget.StudentSchedule
                        },
                        accentIndex = idx,
                        iconKey = "schedule",
                    )
                }
                emptyTitle = "No classes on $timetableDayLabel"
                emptySubtitle = if (canToggleNextDay) "Tap Next Day to preview upcoming classes." else "Enjoy your free study block."
            }

            StudentStudyTab.Tasks -> {
                rows = buildList {
                    data.activeHolds.forEachIndexed { idx, hold ->
                        add(
                            WidgetListRow(
                                id = "task_hold_${hold.id}",
                                title = hold.title,
                                subtitle = "${hold.officeLabel} · ${hold.reason.ifBlank { "Action required" }}",
                                trailingBadge = if (hold.isBlocking) "Blocking" else "Hold",
                                tone = if (hold.isBlocking) WidgetTone.Error else WidgetTone.Warning,
                                target = if (hold.isFinanceRelated && data.financeEnabled) {
                                    PushDeepLinkTarget.StudentFinance()
                                } else {
                                    PushDeepLinkTarget.StudentEnrollment
                                },
                                accentIndex = idx,
                                iconKey = if (hold.isFinanceRelated) "finance" else "alerts",
                            ),
                        )
                    }
                    if (!data.isEnrolledCurrentTerm && !data.isGraduated) {
                        val journey = data.enrollmentStatus.journey
                        add(
                            WidgetListRow(
                                id = "task_enroll",
                                title = journey?.statusLabel ?: "Enrollment ${data.enrollmentStatus.studentStatusLabel}",
                                subtitle = journey?.let { "Step ${it.currentStep} of ${it.totalSteps}" }
                                    ?: data.enrollmentStatus.message.ifBlank { "Check enrollment requirements" },
                                trailingBadge = if (data.enrollmentStatus.state == StudentEnrollmentState.Blocked) "Blocked" else "Enroll",
                                tone = if (data.enrollmentStatus.state == StudentEnrollmentState.Blocked) WidgetTone.Error else WidgetTone.Primary,
                                target = PushDeepLinkTarget.StudentEnrollment,
                                progressFraction = journey?.let {
                                    if (it.totalSteps > 0) (it.currentStep.toFloat() / it.totalSteps.toFloat()).coerceIn(0f, 1f) else null
                                },
                                accentIndex = size,
                                iconKey = "classes",
                            ),
                        )
                    }
                    if (data.financeEnabled && KoCapabilities.STUDENT_FINANCE in input.capabilities) {
                        val currentTerm = data.effectiveBillingTerms.firstOrNull { it.isCurrent }
                            ?: data.effectiveBillingTerms.firstOrNull()
                        val nextMilestone = currentTerm?.nextUnpaidMilestone
                        if (nextMilestone != null) {
                            add(
                                WidgetListRow(
                                    id = "task_tuition",
                                    title = nextMilestone.label,
                                    subtitle = if (input.biometricLockEnabled) PRIVACY_HIDDEN else "${nextMilestone.amount} · ${currentTerm.tuitionDue}",
                                    trailingBadge = "Tuition",
                                    tone = WidgetTone.Warning,
                                    target = PushDeepLinkTarget.StudentFinance(),
                                    accentIndex = size,
                                    iconKey = "finance",
                                ),
                            )
                        }
                    }
                    if (data.isGraduated) {
                        data.events.take(3).forEach { ev ->
                            add(
                                WidgetListRow(
                                    id = "task_event_${ev.id}",
                                    title = ev.title,
                                    subtitle = "${ev.dateLabel} · ${ev.location}",
                                    trailingBadge = if (ev.isAttending) "Going" else "Event",
                                    tone = WidgetTone.Primary,
                                    target = PushDeepLinkTarget.NotificationCenter(),
                                    accentIndex = size,
                                    iconKey = "schedule",
                                ),
                            )
                        }
                    }
                    input.notices.items.take(3).forEach { notice ->
                        add(
                            WidgetListRow(
                                id = "task_notice_${notice.id}",
                                title = notice.title,
                                subtitle = notice.subtitle,
                                trailingBadge = notice.badge.ifBlank { if (notice.unread) "New" else null },
                                tone = if (notice.unread) WidgetTone.Primary else WidgetTone.Neutral,
                                target = PushDeepLinkTarget.NotificationCenter(notice.id),
                                accentIndex = size,
                                iconKey = "alerts",
                            ),
                        )
                    }
                }.take(8)
                emptyTitle = "No pending campus tasks"
                emptySubtitle = "Clearances, tuition, and notices are all up to date."
            }
        }

        val footer = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: "${data.courses.size} courses · ${data.units} units"
        val (statVal, statUnit) = resolveScheduleHeroStat(
            status = status,
            fallbackValue = "${dueItems.size}",
            fallbackUnit = if (overdueCount > 0) "OVERDUE" else "DUE",
        )

        return StudentStudyWidgetModel(
            headerTitle = "Study Planner",
            headerSubtitle = data.section.ifBlank { data.program },
            activeTab = tab,
            showNextDayTimetable = showNextDay,
            timetableDayLabel = timetableDayLabel,
            canToggleNextDay = canToggleNextDay,
            heroEyebrow = heroEyebrow,
            heroTitle = heroTitle,
            heroSubtitle = heroSubtitle,
            heroProgress = heroProgress,
            heroStatValue = statVal,
            heroStatUnit = statUnit,
            weeklyLoadCounts = computeWeeklyLoadCounts(sessions),
            todayDayIndex = isoToWeekIndex(input.isoDayOfWeek),
            overdueCount = overdueCount,
            dueSoonCount = dueItems.size,
            rows = rows,
            emptyTitle = emptyTitle,
            emptySubtitle = emptySubtitle,
            footerLabel = footer,
        )
    }

    // -------------------------------------------------------------------------
    // 3. Student Quick Dock & Digital ID Widget (`StudentQuickDockWidget`)
    // -------------------------------------------------------------------------

    fun projectStudentQuickDock(input: WidgetInputSnapshot): StudentQuickDockModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Student) {
            return StudentQuickDockModel(
                headerTitle = input.institutionName,
                isUnavailableForRole = true,
            )
        }
        val data = input.studentData
        if (data == null) {
            return StudentQuickDockModel(
                headerTitle = input.institutionName,
                isSyncPending = true,
            )
        }

        val dueItems = mergedStudentDueSoon(data, input.studentDueSoon)
        val actions = buildList {
            if (KoCapabilities.LMS_CLASSROOM in input.capabilities) {
                add(
                    WidgetActionChip(
                        id = "sq_classwork",
                        label = "Classwork",
                        badge = dueItems.size.takeIf { it > 0 }?.toString(),
                        iconKey = "classwork",
                        target = PushDeepLinkTarget.StudentClasswork(),
                    ),
                )
            }
            add(
                WidgetActionChip(
                    id = "sq_schedule",
                    label = "Schedule",
                    iconKey = "schedule",
                    target = PushDeepLinkTarget.StudentSchedule,
                ),
            )
            add(
                WidgetActionChip(
                    id = "sq_grades",
                    label = "Grades",
                    iconKey = "grades",
                    target = PushDeepLinkTarget.StudentGrades,
                ),
            )
            if (data.financeEnabled && KoCapabilities.STUDENT_FINANCE in input.capabilities) {
                add(
                    WidgetActionChip(
                        id = "sq_tuition",
                        label = "Tuition",
                        iconKey = "finance",
                        target = PushDeepLinkTarget.StudentFinance(),
                    ),
                )
            } else {
                add(
                    WidgetActionChip(
                        id = "sq_id",
                        label = "Campus ID",
                        iconKey = "campus_id",
                        target = PushDeepLinkTarget.OpenCampusId,
                    ),
                )
            }
        }.take(4)

        return StudentQuickDockModel(
            headerTitle = input.institutionName,
            actions = actions,
            idHolderName = account.name?.takeIf { it.isNotBlank() } ?: account.id,
            idNumber = if (input.biometricLockEnabled) "••••-••••" else account.id,
            idMeta = listOf(data.program, data.section).filter { it.isNotBlank() }.joinToString(" · "),
            idBadge = data.enrollmentStatus.digitalIdBadge.ifBlank { "Enrolled" },
            gwaLabel = if (input.biometricLockEnabled) "Locked" else (data.formattedDisplayGwa ?: "—"),
            dueSoonLabel = if (dueItems.isEmpty()) "Caught up" else "${dueItems.size} due",
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    // -------------------------------------------------------------------------
    // 4. Faculty Productivity Widget (`FacultyProductivityWidget`)
    // -------------------------------------------------------------------------

    fun projectFacultyProductivity(
        input: WidgetInputSnapshot,
        tab: FacultyProductivityTab,
        showNextDay: Boolean = false,
    ): FacultyProductivityWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Faculty) {
            return FacultyProductivityWidgetModel(
                headerTitle = input.institutionName,
                headerSubtitle = "Faculty Desk",
                activeTab = tab,
                showNextDaySchedule = false,
                scheduleDayLabel = "",
                canToggleNextDay = false,
                heroEyebrow = "FACULTY WIDGET",
                heroTitle = "Faculty account required",
                heroSubtitle = "Sign in with a faculty account to use Faculty Desk.",
                isUnavailableForRole = true,
            )
        }
        val data = input.facultyData
        if (data == null) {
            return FacultyProductivityWidgetModel(
                headerTitle = input.institutionName,
                headerSubtitle = "Faculty Desk",
                activeTab = tab,
                showNextDaySchedule = false,
                scheduleDayLabel = "",
                canToggleNextDay = false,
                heroEyebrow = "SYNC PENDING",
                heroTitle = "Open app to sync sections",
                heroSubtitle = "Your current-term teaching schedule and grading queue will appear here.",
                isSyncPending = true,
            )
        }

        val sessions = data.sections.flatMap { sec ->
            sec.sessions.mapNotNull { WidgetClockResolver.toTimedSession(it, sec) }
        }
        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = input.isoDayOfWeek,
            nowMinutes = input.nowMinutes,
            sessions = sessions,
        )

        val totalUngraded = computeFacultyUngradedTotal(data)
        val sectionsPending = data.sections.count { sectionUngradedCount(it) > 0 && !it.allGradesFinalized }

        val (heroEyebrow, heroTitle, heroSubtitle, heroProgress) = when (status) {
            is WidgetScheduleStatus.InProgress -> Quad(
                "TEACHING · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.session.room} · ${status.session.payload.enrolled} students",
                status.progressFraction,
            )
            is WidgetScheduleStatus.UpNextToday -> Quad(
                "UP NEXT · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.session.startLabel} · ${status.session.room}",
                null,
            )
            is WidgetScheduleStatus.NextTeachingDay -> Quad(
                "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                "${status.session.payload.code} · ${status.session.payload.title}",
                "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                null,
            )
            WidgetScheduleStatus.NoSchedule -> Quad(
                "FACULTY PRODUCTIVITY",
                if (totalUngraded > 0) "$totalUngraded grades pending" else "All sections graded",
                "${data.sections.size} sections · ${data.studentCount} students",
                null,
            )
        }

        val availableDays = sessions.map { it.day }.toSet()
        val todayClassDay = WidgetClockResolver.isoDayOfWeekToClassDay(input.isoDayOfWeek)
        val nextDayPair = WidgetClockResolver.nextActiveDayAfter(input.isoDayOfWeek, availableDays)
        val canToggleNextDay = availableDays.isNotEmpty() && (todayClassDay != null && nextDayPair != null && nextDayPair.first != todayClassDay)

        val selectedDay: ClassDay? = when {
            showNextDay && nextDayPair != null -> nextDayPair.first
            todayClassDay != null && todayClassDay in availableDays -> todayClassDay
            nextDayPair != null -> nextDayPair.first
            else -> todayClassDay
        }
        val scheduleDayLabel = when {
            selectedDay == null -> "No classes"
            selectedDay == todayClassDay && !showNextDay -> "Today · ${selectedDay.short}"
            nextDayPair != null && selectedDay == nextDayPair.first ->
                "${WidgetClockResolver.formatDaysAwayLabel(nextDayPair.first, nextDayPair.second)} · ${nextDayPair.first.short}"
            else -> selectedDay.long
        }

        val rows: List<WidgetListRow>
        val emptyTitle: String
        val emptySubtitle: String

        when (tab) {
            FacultyProductivityTab.Grading -> {
                rows = data.sections
                    .sortedWith(
                        compareByDescending<com.example.myapplication.portal.FacultySection> {
                            if (it.allGradesFinalized) -1 else sectionUngradedCount(it)
                        }.thenBy { it.code },
                    )
                    .take(8)
                    .mapIndexed { idx, sec ->
                        val ungraded = sectionUngradedCount(sec)
                        val badge = when {
                            sec.allGradesFinalized -> "Finalized"
                            ungraded > 0 -> "$ungraded left"
                            else -> "Ready"
                        }
                        val tone = when {
                            sec.allGradesFinalized -> WidgetTone.Success
                            ungraded > 0 -> WidgetTone.Warning
                            else -> WidgetTone.Primary
                        }
                        val sub = buildString {
                            append("${sec.graded}/${sec.enrolled} graded")
                            if (!input.biometricLockEnabled && sec.atRisk > 0) {
                                append(" · ${sec.atRisk} at risk")
                            }
                        }
                        val secProgress = if (sec.enrolled > 0) {
                            (sec.graded.toFloat() / sec.enrolled.toFloat()).coerceIn(0f, 1f)
                        } else {
                            1f
                        }
                        WidgetListRow(
                            id = "fg_${sec.classId ?: sec.code}",
                            title = "${sec.code} · ${sec.title}",
                            subtitle = sub,
                            trailingBadge = badge,
                            tone = tone,
                            target = PushDeepLinkTarget.FacultyClasses(sec.code),
                            progressFraction = secProgress,
                            accentIndex = idx,
                            iconKey = "grading",
                        )
                    }
                emptyTitle = "No sections to grade"
                emptySubtitle = "Assigned current-term sections will appear here."
            }

            FacultyProductivityTab.Today -> {
                val daySessions = if (selectedDay != null) {
                    sessions.filter { it.day == selectedDay }.sortedBy { it.startMinutes }
                } else {
                    emptyList()
                }
                rows = daySessions.take(8).mapIndexed { idx, s ->
                    val isNow = selectedDay == todayClassDay &&
                        input.nowMinutes >= s.startMinutes &&
                        input.nowMinutes < s.endMinutes
                    WidgetListRow(
                        id = "ft_${s.day.name}_${idx}_${s.payload.code}",
                        title = "${s.payload.code} · ${s.payload.title}",
                        subtitle = "${s.startLabel}–${s.endLabel} · ${s.room} · ${s.payload.enrolled} enrolled",
                        trailingBadge = if (isNow) "Now" else s.startLabel,
                        tone = if (isNow) WidgetTone.Primary else WidgetTone.Neutral,
                        target = PushDeepLinkTarget.FacultyClasses(s.payload.code),
                        accentIndex = idx,
                        iconKey = "schedule",
                    )
                }
                emptyTitle = "No classes on $scheduleDayLabel"
                emptySubtitle = if (canToggleNextDay) "Tap Next Day to preview your upcoming teaching load." else "Open time for grading and prep."
            }

            FacultyProductivityTab.Alerts -> {
                rows = buildList {
                    data.deadlines.take(4).forEachIndexed { idx, dl ->
                        add(
                            WidgetListRow(
                                id = "fdl_$idx",
                                title = dl.label,
                                subtitle = "Deadline · ${dl.due}",
                                trailingBadge = "Due",
                                tone = WidgetTone.Warning,
                                target = PushDeepLinkTarget.FacultyGrading,
                                accentIndex = idx,
                                iconKey = "alerts",
                            ),
                        )
                    }
                    if (!input.biometricLockEnabled) {
                        data.sections.filter { it.atRisk > 0 }.sortedByDescending { it.atRisk }.take(3).forEach { sec ->
                            add(
                                WidgetListRow(
                                    id = "frisk_${sec.classId ?: sec.code}",
                                    title = "${sec.code} · ${sec.atRisk} students at risk",
                                    subtitle = sec.title,
                                    trailingBadge = "Watch",
                                    tone = WidgetTone.Error,
                                    target = PushDeepLinkTarget.FacultyClasses(sec.code),
                                    accentIndex = size,
                                    iconKey = "alerts",
                                ),
                            )
                        }
                    } else if (data.sections.any { it.atRisk > 0 }) {
                        add(
                            WidgetListRow(
                                id = "frisk_locked",
                                title = "At-risk student alerts",
                                subtitle = PRIVACY_HIDDEN,
                                trailingBadge = "Locked",
                                tone = WidgetTone.Neutral,
                                target = PushDeepLinkTarget.FacultyClasses(),
                                accentIndex = size,
                                iconKey = "lock",
                            ),
                        )
                    }
                    input.notices.items.take(3).forEach { notice ->
                        add(
                            WidgetListRow(
                                id = "fnotice_${notice.id}",
                                title = notice.title,
                                subtitle = notice.subtitle,
                                trailingBadge = notice.badge.ifBlank { if (notice.unread) "New" else null },
                                tone = if (notice.unread) WidgetTone.Primary else WidgetTone.Neutral,
                                target = PushDeepLinkTarget.NotificationCenter(notice.id),
                                accentIndex = size,
                                iconKey = "inbox",
                            ),
                        )
                    }
                }.take(8)
                emptyTitle = "No urgent faculty alerts"
                emptySubtitle = "Deadlines and campus notices will show here."
            }
        }

        val totalEnrolled = data.sections.sumOf { it.enrolled }.coerceAtLeast(0)
        val totalGraded = data.sections.sumOf { it.graded.coerceIn(0, it.enrolled.coerceAtLeast(0)) }
        val overallGradedFrac = if (totalEnrolled > 0) (totalGraded.toFloat() / totalEnrolled.toFloat()).coerceIn(0f, 1f) else 1f
        val overallGradedPct = round(overallGradedFrac * 100f).toInt()
        val footer = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: "${data.sections.size} sections · ${data.studentCount} students"

        return FacultyProductivityWidgetModel(
            headerTitle = "Faculty Desk",
            headerSubtitle = data.department.ifBlank { data.term },
            activeTab = tab,
            showNextDaySchedule = showNextDay,
            scheduleDayLabel = scheduleDayLabel,
            canToggleNextDay = canToggleNextDay,
            heroEyebrow = heroEyebrow,
            heroTitle = heroTitle,
            heroSubtitle = heroSubtitle,
            heroProgress = heroProgress,
            heroStatValue = "$overallGradedPct%",
            heroStatUnit = "GRADED",
            overallGradedFraction = overallGradedFrac,
            overallGradedPercent = overallGradedPct,
            weeklyLoadCounts = computeWeeklyLoadCounts(sessions),
            todayDayIndex = isoToWeekIndex(input.isoDayOfWeek),
            totalUngradedCount = totalUngraded,
            sectionsPendingCount = sectionsPending,
            rows = rows,
            emptyTitle = emptyTitle,
            emptySubtitle = emptySubtitle,
            footerLabel = footer,
        )
    }

    // -------------------------------------------------------------------------
    // 5. Faculty Quick Dock & ID Pass (`FacultyQuickDockWidget`)
    // -------------------------------------------------------------------------

    fun projectFacultyQuickDock(input: WidgetInputSnapshot): FacultyQuickDockModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Faculty) {
            return FacultyQuickDockModel(
                headerTitle = input.institutionName,
                isUnavailableForRole = true,
            )
        }
        val data = input.facultyData
        if (data == null) {
            return FacultyQuickDockModel(
                headerTitle = input.institutionName,
                isSyncPending = true,
            )
        }

        val totalUngraded = computeFacultyUngradedTotal(data)
        val totalEnrolled = data.sections.sumOf { it.enrolled }.coerceAtLeast(0)
        val totalGraded = data.sections.sumOf { it.graded.coerceIn(0, it.enrolled.coerceAtLeast(0)) }
        val progress = if (totalEnrolled > 0) (totalGraded.toFloat() / totalEnrolled.toFloat()).coerceIn(0f, 1f) else 1f
        val pct = round(progress * 100f).toInt()

        val actions = buildList {
            add(
                WidgetActionChip(
                    id = "fq_today",
                    label = "Today",
                    iconKey = "schedule",
                    target = PushDeepLinkTarget.FacultyToday,
                ),
            )
            add(
                WidgetActionChip(
                    id = "fq_grading",
                    label = "Grading",
                    badge = totalUngraded.takeIf { it > 0 }?.toString(),
                    iconKey = "grading",
                    target = PushDeepLinkTarget.FacultyGrading,
                ),
            )
            add(
                WidgetActionChip(
                    id = "fq_classes",
                    label = "Classes",
                    badge = data.sections.size.takeIf { it > 0 }?.toString(),
                    iconKey = "classwork",
                    target = PushDeepLinkTarget.FacultyClasses(),
                ),
            )
            add(
                WidgetActionChip(
                    id = "fq_id",
                    label = "Faculty ID",
                    iconKey = "campus_id",
                    target = PushDeepLinkTarget.OpenCampusId,
                ),
            )
        }

        return FacultyQuickDockModel(
            headerTitle = input.institutionName,
            actions = actions,
            idHolderName = account.name?.takeIf { it.isNotBlank() } ?: account.id,
            idNumber = if (input.biometricLockEnabled) "••••-••••" else account.id,
            departmentLabel = data.department.ifBlank { account.affiliation },
            gradedProgressFraction = progress,
            gradedProgressLabel = if (totalEnrolled > 0) "$totalGraded/$totalEnrolled graded ($pct%)" else "No active roster",
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    // -------------------------------------------------------------------------
    // 6. Admin Operations Widget (`AdminOperationsWidget`)
    // -------------------------------------------------------------------------

    fun projectAdminOperations(
        input: WidgetInputSnapshot,
        tab: AdminOpsTab,
    ): AdminOperationsWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Admin) {
            return AdminOperationsWidgetModel(
                headerTitle = input.institutionName,
                deskTitle = "Staff Operations",
                activeTab = tab,
                statusBadge = "Restricted",
                statusTone = WidgetTone.Neutral,
                isUnavailableForRole = true,
            )
        }
        val data = input.adminData
        if (data == null) {
            return AdminOperationsWidgetModel(
                headerTitle = input.institutionName,
                deskTitle = "Staff Operations",
                activeTab = tab,
                statusBadge = "Sync needed",
                statusTone = WidgetTone.Warning,
                isSyncPending = true,
            )
        }

        val deskTitle = resolveAdminDeskTitle(data)
        val metrics = buildPermittedAdminMetrics(
            data = data,
            biometricLocked = input.biometricLockEnabled,
            localGateScansToday = input.localGateScansToday,
        ).take(3)

        val rows: List<WidgetListRow>
        val emptyTitle: String
        val emptySubtitle: String

        when (tab) {
            AdminOpsTab.Queue -> {
                rows = buildPermittedAdminQueueRows(data, input.biometricLockEnabled).take(8)
                emptyTitle = "No pending queue items"
                emptySubtitle = "Assigned approvals and requests are clear."
            }

            AdminOpsTab.Campus -> {
                rows = buildList {
                    if (data.hasPermission(AdminPermission.GATE_VERIFICATION)) {
                        add(
                            WidgetListRow(
                                id = "adm_gate",
                                title = "Campus Gate Scanner",
                                subtitle = if (input.localGateScansToday > 0) {
                                    "${input.localGateScansToday} scans today · ${data.offlineRoster.size} offline IDs"
                                } else {
                                    "${data.offlineRoster.size} IDs cached for offline verification"
                                },
                                trailingBadge = "Scan",
                                tone = WidgetTone.Primary,
                                target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                                accentIndex = size,
                                iconKey = "scanner",
                            ),
                        )
                    }
                    if (data.hasPermission(AdminPermission.VIEW_FINANCE)) {
                        add(
                            WidgetListRow(
                                id = "adm_fin",
                                title = "Tuition Collection Rate",
                                subtitle = if (input.biometricLockEnabled) {
                                    PRIVACY_HIDDEN
                                } else {
                                    "${data.financeSummary.collectionRatePercent}% collected · ${data.financeSummary.activeHolds} holds"
                                },
                                trailingBadge = if (input.biometricLockEnabled) "Locked" else "${data.financeSummary.collectionRatePercent}%",
                                tone = WidgetTone.Success,
                                target = if (data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                                    PushDeepLinkTarget.AdminTuitionQueue()
                                } else {
                                    PushDeepLinkTarget.AdminTool("transactions")
                                },
                                progressFraction = if (input.biometricLockEnabled) null else (data.financeSummary.collectionRatePercent / 100f).coerceIn(0f, 1f),
                                accentIndex = size,
                                iconKey = "finance",
                            ),
                        )
                    }
                    if (data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS)) {
                        add(
                            WidgetListRow(
                                id = "adm_sys",
                                title = "Server & Queue Health",
                                subtitle = "${data.livePresence.onlineTotal} online · ${data.serverMetrics.failedJobs} failed jobs",
                                trailingBadge = if (data.serverMetrics.failedJobs > 0) "Check" else "OK",
                                tone = if (data.serverMetrics.failedJobs > 0) WidgetTone.Error else WidgetTone.Success,
                                target = PushDeepLinkTarget.AdminTool("system_operations"),
                                accentIndex = size,
                                iconKey = "sysops",
                            ),
                        )
                    }
                    if (data.hasPermission(AdminPermission.MANAGE_EVENTS)) {
                        data.upcomingEvents.take(2).forEach { ev ->
                            add(
                                WidgetListRow(
                                    id = "adm_ev_${ev.id}",
                                    title = ev.title,
                                    subtitle = "${ev.monthBadge} ${ev.dayBadge} · ${ev.location}",
                                    trailingBadge = "${ev.rsvpCount} RSVP",
                                    tone = WidgetTone.Neutral,
                                    target = PushDeepLinkTarget.AdminTool("events"),
                                    accentIndex = size,
                                    iconKey = "schedule",
                                ),
                            )
                        }
                    }
                    if (data.hasPermission(AdminPermission.MANAGE_ROOMS)) {
                        val activeRooms = data.rooms.count { it.isActive }
                        add(
                            WidgetListRow(
                                id = "adm_rooms",
                                title = "Campus Rooms",
                                subtitle = "$activeRooms of ${data.rooms.size} rooms active",
                                trailingBadge = "Rooms",
                                tone = WidgetTone.Neutral,
                                target = PushDeepLinkTarget.AdminTool("rooms"),
                                progressFraction = if (data.rooms.isNotEmpty()) (activeRooms.toFloat() / data.rooms.size.toFloat()).coerceIn(0f, 1f) else null,
                                accentIndex = size,
                                iconKey = "classes",
                            ),
                        )
                    }
                }.take(8)
                emptyTitle = "No campus tools assigned"
                emptySubtitle = "Open the app to view your staff desk."
            }

            AdminOpsTab.Alerts -> {
                rows = buildList {
                    if (data.hasPermission(AdminPermission.MANAGE_TICKETS)) {
                        data.tickets
                            .filter { it.status.apiValue == "open" || it.status.apiValue == "in_progress" }
                            .take(4)
                            .forEach { t ->
                                add(
                                    WidgetListRow(
                                        id = "adm_tkt_${t.id}",
                                        title = t.subject,
                                        subtitle = if (input.biometricLockEnabled) {
                                            "Help desk · ${t.priority.label}"
                                        } else {
                                            "${t.reporterName} · ${t.createdAt}"
                                        },
                                        trailingBadge = t.priority.label,
                                        tone = if (t.priority.label == "Urgent" || t.priority.label == "High") WidgetTone.Error else WidgetTone.Warning,
                                        target = PushDeepLinkTarget.AdminInbox(ticketId = t.id),
                                        accentIndex = size,
                                        iconKey = "inbox",
                                    ),
                                )
                            }
                    }
                    data.recentBroadcasts.take(3).forEach { bc ->
                        add(
                            WidgetListRow(
                                id = "adm_bc_${bc.id}",
                                title = bc.title,
                                subtitle = "${bc.audience} · ${bc.sentAt}",
                                trailingBadge = if (bc.urgent) "Urgent" else "Broadcast",
                                tone = if (bc.urgent) WidgetTone.Error else WidgetTone.Primary,
                                target = PushDeepLinkTarget.NotificationCenter(bc.id),
                                accentIndex = size,
                                iconKey = "alerts",
                            ),
                        )
                    }
                }.take(8)
                emptyTitle = "No active alerts"
                emptySubtitle = "Tickets and campus broadcasts will appear here."
            }
        }

        val statusBadge = when {
            data.termContext.maintenanceMode -> "Maintenance"
            data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) && data.serverMetrics.failedJobs > 0 ->
                "${data.serverMetrics.failedJobs} failed"
            else -> "Online"
        }
        val statusTone = when {
            data.termContext.maintenanceMode -> WidgetTone.Warning
            data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) && data.serverMetrics.failedJobs > 0 -> WidgetTone.Error
            else -> WidgetTone.Success
        }
        val (adminStatVal, adminStatUnit, adminGauge) = resolveAdminHeroVisual(
            data = data,
            biometricLocked = input.biometricLockEnabled,
            localGateScansToday = input.localGateScansToday,
        )

        return AdminOperationsWidgetModel(
            headerTitle = input.institutionName,
            deskTitle = deskTitle,
            activeTab = tab,
            statusBadge = statusBadge,
            statusTone = statusTone,
            heroStatValue = adminStatVal,
            heroStatUnit = adminStatUnit,
            heroGaugeFraction = adminGauge,
            metrics = metrics,
            rows = rows,
            emptyTitle = emptyTitle,
            emptySubtitle = emptySubtitle,
            footerLabel = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" } ?: data.term,
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    // -------------------------------------------------------------------------
    // 7. Admin Quick Dock & Gate Scanner Launchpad (`AdminQuickDockWidget`)
    // -------------------------------------------------------------------------

    fun projectAdminQuickDock(input: WidgetInputSnapshot): AdminQuickDockModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Admin) {
            return AdminQuickDockModel(
                headerTitle = input.institutionName,
                deskTitle = "Staff Desk",
                isUnavailableForRole = true,
            )
        }
        val data = input.adminData
        if (data == null) {
            return AdminQuickDockModel(
                headerTitle = input.institutionName,
                deskTitle = "Staff Desk",
                isSyncPending = true,
            )
        }

        val actions = buildList {
            if (data.hasPermission(AdminPermission.GATE_VERIFICATION)) {
                add(
                    WidgetActionChip(
                        id = "aq_gate",
                        label = "Gate Scan",
                        badge = input.localGateScansToday.takeIf { it > 0 }?.toString(),
                        iconKey = "scanner",
                        target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                    ),
                )
            }
            if (data.hasPermission(AdminPermission.MANAGE_APPROVALS)) {
                add(
                    WidgetActionChip(
                        id = "aq_inbox",
                        label = "Approvals",
                        badge = data.pendingApprovalsCount.takeIf { it > 0 }?.toString(),
                        iconKey = "inbox",
                        target = PushDeepLinkTarget.AdminInbox(),
                    ),
                )
            }
            if (data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                add(
                    WidgetActionChip(
                        id = "aq_tuition",
                        label = "Tuition",
                        badge = data.financeSummary.openTuitionRequests.takeIf { it > 0 }?.toString(),
                        iconKey = "finance",
                        target = PushDeepLinkTarget.AdminTuitionQueue(),
                    ),
                )
            }
            if (data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) && size < 4) {
                add(
                    WidgetActionChip(
                        id = "aq_sysops",
                        label = "System",
                        badge = data.serverMetrics.failedJobs.takeIf { it > 0 }?.toString(),
                        iconKey = "sysops",
                        target = PushDeepLinkTarget.AdminTool("system_operations"),
                    ),
                )
            }
            if (data.hasPermission(AdminPermission.MANAGE_TICKETS) && size < 4) {
                add(
                    WidgetActionChip(
                        id = "aq_tickets",
                        label = "Tickets",
                        badge = data.openTicketsCount.takeIf { it > 0 }?.toString(),
                        iconKey = "alerts",
                        target = PushDeepLinkTarget.AdminInbox(),
                    ),
                )
            }
            if (size < 4) {
                add(
                    WidgetActionChip(
                        id = "aq_id",
                        label = "Staff ID",
                        iconKey = "campus_id",
                        target = PushDeepLinkTarget.OpenCampusId,
                    ),
                )
            }
        }.take(4)

        val canScan = data.hasPermission(AdminPermission.GATE_VERIFICATION)
        val scansTodayText = if (input.localGateScansToday > 0) {
            "${input.localGateScansToday} scans today"
        } else {
            "Ready to scan"
        }

        return AdminQuickDockModel(
            headerTitle = input.institutionName,
            deskTitle = resolveAdminDeskTitle(data),
            actions = actions,
            staffName = account.name?.takeIf { it.isNotBlank() } ?: account.id,
            staffId = if (input.biometricLockEnabled) "••••-••••" else account.id,
            staffOffice = data.office.ifBlank { resolveAdminDeskTitle(data) },
            canUseGateScanner = canScan,
            gateScansTodayLabel = scansTodayText,
            offlineRosterLabel = "${data.offlineRoster.size} offline IDs",
            isPrivacyLocked = input.biometricLockEnabled,
        )
    }

    // -------------------------------------------------------------------------
    // Shared Private Helpers
    // -------------------------------------------------------------------------

    private fun mergedStudentDueSoon(
        data: StudentPortalData,
        extraDueSoon: List<StudentDueSoonItem>,
    ): List<StudentDueSoonItem> {
        val combined = if (extraDueSoon.isNotEmpty()) extraDueSoon else data.dueSoon
        return combined
            .distinctBy { it.postId }
            .sortedWith(
                compareByDescending<StudentDueSoonItem> { it.isOverdue }
                    .thenBy { it.dueAt ?: it.dueDate ?: "9999-12-31" },
            )
    }

    private fun sectionUngradedCount(section: com.example.myapplication.portal.FacultySection): Int =
        if (section.allGradesFinalized) 0 else (section.enrolled - section.graded).coerceAtLeast(0)

    private fun computeFacultyUngradedTotal(data: FacultyPortalData): Int {
        val bySections = data.sections.sumOf { sectionUngradedCount(it) }
        return if (bySections > 0) bySections else data.pendingGrading
    }

    /**
     * Resolves an honest staff desk title without trusting the backend's `executive` fallback
     * for non-executive roles such as `security_guard`, `librarian`, `maintenance_staff`, etc.
     */
    fun resolveAdminDeskTitle(data: AdminPortalData): String {
        val role = data.staffRole.trim().lowercase()
        return when (role) {
            "super_admin", "admin", "president", "vp_academics" -> "Executive Desk"
            "registrar" -> "Registrar Desk"
            "accounting", "cashier", "bursar", "finance" -> "Finance & Bursar"
            "dean", "department_head", "program_head" -> "Academic Desk"
            "it_admin", "mis" -> "IT & System Ops"
            "student_affairs", "osa", "guidance" -> "Student Affairs"
            "security_guard", "security" -> "Campus Security"
            "librarian", "library" -> "Library Desk"
            "maintenance_staff", "facilities" -> "Campus Facilities"
            "hr_manager", "hr" -> "Human Resources"
            "administrative_assistant", "staff" -> "Staff Desk"
            else -> when {
                data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) -> "IT & System Ops"
                data.hasPermission(AdminPermission.VIEW_FINANCE) -> "Finance Desk"
                data.hasPermission(AdminPermission.MANAGE_APPROVALS) -> "Registrar Desk"
                data.hasPermission(AdminPermission.GATE_VERIFICATION) -> "Campus Security"
                else -> "Staff Desk"
            }
        }
    }

    private fun buildPermittedAdminMetrics(
        data: AdminPortalData,
        biometricLocked: Boolean,
        localGateScansToday: Int,
    ): List<WidgetMetric> = buildList {
        if (data.hasPermission(AdminPermission.MANAGE_APPROVALS)) {
            add(
                WidgetMetric(
                    label = "Approvals",
                    value = "${data.pendingApprovalsCount}",
                    tone = if (data.urgentApprovalsCount > 0) WidgetTone.Warning else WidgetTone.Primary,
                    target = PushDeepLinkTarget.AdminInbox(),
                ),
            )
        }
        if (data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
            add(
                WidgetMetric(
                    label = "Tuition Q",
                    value = "${data.financeSummary.openTuitionRequests}",
                    tone = if (data.financeSummary.openTuitionRequests > 0) WidgetTone.Warning else WidgetTone.Success,
                    target = PushDeepLinkTarget.AdminTuitionQueue(),
                ),
            )
        }
        if (data.hasPermission(AdminPermission.VIEW_FINANCE)) {
            add(
                WidgetMetric(
                    label = "Collected",
                    value = if (biometricLocked) "Locked" else "${data.financeSummary.collectionRatePercent}%",
                    tone = WidgetTone.Success,
                    target = PushDeepLinkTarget.AdminTool("transactions"),
                ),
            )
        }
        if (data.hasPermission(AdminPermission.MANAGE_TICKETS)) {
            add(
                WidgetMetric(
                    label = "Tickets",
                    value = "${data.openTicketsCount}",
                    tone = if (data.urgentTicketsCount > 0) WidgetTone.Error else WidgetTone.Neutral,
                    target = PushDeepLinkTarget.AdminInbox(),
                ),
            )
        }
        if (data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS)) {
            add(
                WidgetMetric(
                    label = "Online",
                    value = "${data.livePresence.onlineTotal}",
                    tone = if (data.serverMetrics.failedJobs > 0) WidgetTone.Error else WidgetTone.Primary,
                    target = PushDeepLinkTarget.AdminTool("system_operations"),
                ),
            )
        }
        if (data.hasPermission(AdminPermission.GATE_VERIFICATION)) {
            add(
                WidgetMetric(
                    label = "Scans",
                    value = "$localGateScansToday",
                    tone = WidgetTone.Primary,
                    target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                ),
            )
        }
    }

    private fun buildPermittedAdminQueueRows(
        data: AdminPortalData,
        biometricLocked: Boolean,
    ): List<WidgetListRow> = buildList {
        if (data.hasPermission(AdminPermission.MANAGE_APPROVALS)) {
            data.approvals
                .filter { it.status == AdminApprovalStatus.Pending }
                .sortedByDescending { it.urgent }
                .take(6)
                .forEach { item ->
                    val tuitionReq = item.tuitionRequest
                    val isTuition = tuitionReq != null
                    if (isTuition && !data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
                        return@forEach
                    }
                    val title = if (biometricLocked) {
                        "${item.category.label} request · ${item.id}"
                    } else {
                        item.title
                    }
                    val subtitle = if (biometricLocked) {
                        "Unlock app to inspect student details"
                    } else {
                        "${item.studentName} · ${item.submittedAt}"
                    }
                    val target = if (tuitionReq != null) {
                        PushDeepLinkTarget.AdminTuitionQueue(tuitionReq.requestId)
                    } else {
                        PushDeepLinkTarget.AdminInbox(approvalId = item.id)
                    }
                    add(
                        WidgetListRow(
                            id = "apr_${item.id}",
                            title = title,
                            subtitle = subtitle,
                            trailingBadge = if (item.urgent) "Urgent" else item.category.label,
                            tone = if (item.urgent) WidgetTone.Error else WidgetTone.Warning,
                            target = target,
                            accentIndex = size,
                            iconKey = if (isTuition) "finance" else "inbox",
                        ),
                    )
                }
        }
        if (isEmpty() && data.hasPermission(AdminPermission.MANAGE_TICKETS)) {
            data.tickets
                .filter { it.status.apiValue == "open" || it.status.apiValue == "in_progress" }
                .take(5)
                .forEach { t ->
                    add(
                        WidgetListRow(
                            id = "q_tkt_${t.id}",
                            title = t.subject,
                            subtitle = if (biometricLocked) "Help desk ticket" else "${t.reporterName} · ${t.createdAt}",
                            trailingBadge = t.priority.label,
                            tone = if (t.priority.label == "Urgent") WidgetTone.Error else WidgetTone.Warning,
                            target = PushDeepLinkTarget.AdminInbox(ticketId = t.id),
                            accentIndex = size,
                            iconKey = "inbox",
                        ),
                    )
                }
        }
    }

    private fun <T> computeWeeklyLoadCounts(sessions: List<TimedSession<T>>): List<Int> =
        listOf(ClassDay.Mon, ClassDay.Tue, ClassDay.Wed, ClassDay.Thu, ClassDay.Fri, ClassDay.Sat)
            .map { day -> sessions.count { it.day == day } }

    private fun isoToWeekIndex(isoDayOfWeek: Int): Int =
        if (isoDayOfWeek in 1..6) isoDayOfWeek - 1 else -1

    private fun shortClockDigits(label: String): String {
        val clean = label.trim()
        val beforeSpace = clean.substringBefore(' ').trim()
        return beforeSpace.ifEmpty { clean.take(5) }
    }

    private fun <T> resolveScheduleHeroStat(
        status: WidgetScheduleStatus<T>,
        fallbackValue: String,
        fallbackUnit: String,
    ): Pair<String, String> = when (status) {
        is WidgetScheduleStatus.InProgress -> WidgetClockResolver.formatCountdown(status.minutesRemaining) to "LEFT"
        is WidgetScheduleStatus.UpNextToday -> WidgetClockResolver.formatCountdown(status.minutesUntilStart) to "UNTIL"
        is WidgetScheduleStatus.NextTeachingDay -> shortClockDigits(status.session.startLabel) to status.day.short.uppercase()
        WidgetScheduleStatus.NoSchedule -> fallbackValue to fallbackUnit
    }

    private fun resolveAdminHeroVisual(
        data: AdminPortalData,
        biometricLocked: Boolean,
        localGateScansToday: Int,
    ): Triple<String, String, Float?> = when {
        data.hasPermission(AdminPermission.VIEW_FINANCE) && !biometricLocked -> Triple(
            "${data.financeSummary.collectionRatePercent}%",
            "PAID",
            (data.financeSummary.collectionRatePercent / 100f).coerceIn(0f, 1f),
        )
        data.hasPermission(AdminPermission.MANAGE_APPROVALS) -> Triple(
            "${data.pendingApprovalsCount}",
            "QUEUE",
            null,
        )
        data.hasPermission(AdminPermission.GATE_VERIFICATION) -> Triple(
            "$localGateScansToday",
            "SCANS",
            null,
        )
        data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS) -> Triple(
            "${data.livePresence.onlineTotal}",
            "ONLINE",
            null,
        )
        else -> Triple("OK", "READY", null)
    }

    private data class HeroSlot(
        val eyebrow: String,
        val title: String,
        val subtitle: String,
        val progress: Float?,
        val target: PushDeepLinkTarget?,
    )

    private data class Quad(
        val first: String,
        val second: String,
        val third: String,
        val fourth: Float?,
    )
}

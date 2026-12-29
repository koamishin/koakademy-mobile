package com.example.myapplication.widget

import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatDecimalPlaces
import com.example.myapplication.server.KoCapabilities
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToLong

const val PREF_KEY_STUDENT_TUITION_STYLE = "student_tuition_style"
const val PREF_KEY_STUDENT_WEEKLY_SCHEDULE_STYLE = "student_weekly_schedule_style"
const val PREF_KEY_FACULTY_SCHEDULE_STYLE = "faculty_schedule_style"
const val PREF_KEY_ADMIN_SUMMARY_STYLE = "admin_summary_style"

enum class StudentTuitionWidgetStyle(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    Minimalism("minimalism", "Minimalism", "Calm typographic balance due & due date"),
    Detailed("detailed", "Detailed", "Balance, paid/total ledger, fee items & next milestone"),
    Visualizing("visualizing", "Visualizing", "Circular paid ring, segmented breakdown & milestone chart");

    companion object {
        fun fromKey(key: String?): StudentTuitionWidgetStyle =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: Minimalism
    }
}

enum class StudentWeeklyScheduleStyle(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    WeatherForecast("weather_forecast", "Weather Forecast", "7-day weather-style strip + today & incoming classes"),
    CompactStrip("compact_strip", "Compact Strip", "Sleek 7-day load pills + next incoming class card"),
    DetailedAgenda("detailed_agenda", "Detailed Agenda", "7-day strip + current class progress + full day queue");

    companion object {
        fun fromKey(key: String?): StudentWeeklyScheduleStyle =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: WeatherForecast
    }
}

enum class FacultyScheduleQueueStyle(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    TeachingWeek("teaching_week", "Teaching Week", "7-day teaching strip, live class & prioritized queue"),
    ClassQueue("class_queue", "Class Queue", "Section queue sorted by upcoming schedule & ungraded load"),
    CompactFocus("compact_focus", "Compact Focus", "Current/next class hero + top ungraded sections");

    companion object {
        fun fromKey(key: String?): FacultyScheduleQueueStyle =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: TeachingWeek
    }
}

enum class AdminCampusSummaryStyle(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    ExecutivePulse("executive_pulse", "Executive Pulse", "Enrollment, tuition collection & campus pulse overview"),
    EnrollmentFocus("enrollment_focus", "Enrollment Focus", "Active students, applicants, documents & holds funnel"),
    TuitionLedger("tuition_ledger", "Tuition Ledger", "Collection rate ring, totals, requests & payment health");

    companion object {
        fun fromKey(key: String?): AdminCampusSummaryStyle =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: ExecutivePulse
    }
}

data class TuitionFeeRow(
    val label: String,
    val amount: String,
)

data class TuitionMilestoneRow(
    val label: String,
    val amount: String,
    val paid: Boolean,
    val isPartiallyPaid: Boolean = false,
)

data class StudentTuitionWidgetModel(
    val headerTitle: String,
    val termLabel: String,
    val termFull: String,
    val style: StudentTuitionWidgetStyle,
    val statusLabel: String,
    val statusTone: WidgetTone,
    val balanceDisplay: String,
    val totalDisplay: String,
    val paidDisplay: String,
    val dueDisplay: String,
    val paidSummaryLine: String,
    val paidFraction: Float?,
    val paidPercent: Int?,
    val gaugeCenterText: String,
    val discountDisplay: String? = null,
    val creditDisplay: String? = null,
    val nextMilestoneLabel: String? = null,
    val nextMilestoneAmount: String? = null,
    val milestonesCompletedCount: Int = 0,
    val milestonesTotalCount: Int = 0,
    val paidShareFraction: Float = 0f,
    val discountShareFraction: Float = 0f,
    val remainingShareFraction: Float = 0f,
    val feeRows: List<TuitionFeeRow> = emptyList(),
    val milestones: List<TuitionMilestoneRow> = emptyList(),
    val primaryTarget: PushDeepLinkTarget = PushDeepLinkTarget.StudentFinance(),
    val requestsTarget: PushDeepLinkTarget = PushDeepLinkTarget.StudentFinance(openRequestsTab = true),
    val footerLabel: String = "",
    val isSettled: Boolean = false,
    val isNoAssessment: Boolean = false,
    val isFinanceDisabled: Boolean = false,
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class WeekDayWeatherSlot(
    val isoDayOfWeek: Int,
    val classDay: ClassDay?,
    val shortLabel: String,
    val letterLabel: String,
    val dateNumber: String,
    val classCount: Int,
    val weatherConditionKey: String,
    val isToday: Boolean,
    val deepLinkTarget: PushDeepLinkTarget,
)

data class ScheduleClassCardModel(
    val id: String,
    val courseCode: String,
    val courseTitle: String,
    val instructor: String,
    val room: String,
    val startLabel: String,
    val endLabel: String,
    val timeRangeLabel: String,
    val day: ClassDay,
    val statusLabel: String,
    val isCurrent: Boolean,
    val isIncoming: Boolean,
    val isDone: Boolean,
    val progressFraction: Float? = null,
    val tone: WidgetTone = WidgetTone.Neutral,
    val deepLinkTarget: PushDeepLinkTarget,
)

data class StudentWeeklyScheduleWidgetModel(
    val headerTitle: String,
    val headerSubtitle: String,
    val style: StudentWeeklyScheduleStyle,
    val weekStrip: List<WeekDayWeatherSlot> = emptyList(),
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val heroWeatherKey: String = "clear",
    val heroProgress: Float? = null,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val heroTarget: PushDeepLinkTarget = PushDeepLinkTarget.StudentSchedule,
    val currentClass: ScheduleClassCardModel? = null,
    val todayClasses: List<ScheduleClassCardModel> = emptyList(),
    val incomingTodayClasses: List<ScheduleClassCardModel> = emptyList(),
    val nextTeachingDayLabel: String? = null,
    val nextDayClasses: List<ScheduleClassCardModel> = emptyList(),
    val scheduleTarget: PushDeepLinkTarget = PushDeepLinkTarget.StudentSchedule,
    val footerLabel: String = "",
    val isNotEnrolled: Boolean = false,
    val isScheduleDisabled: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class FacultyDayLoadSlot(
    val isoDayOfWeek: Int,
    val classDay: ClassDay?,
    val shortLabel: String,
    val letterLabel: String,
    val classCount: Int,
    val isToday: Boolean,
    val deepLinkTarget: PushDeepLinkTarget,
)

data class FacultyClassQueueRow(
    val id: String,
    val sectionCode: String,
    val sectionTitle: String,
    val scheduleLabel: String,
    val room: String,
    val enrolledCount: Int,
    val ungradedCount: Int,
    val gradedFraction: Float,
    val badgeText: String,
    val tone: WidgetTone,
    val isTeachingNow: Boolean,
    val isIncoming: Boolean,
    val deepLinkTarget: PushDeepLinkTarget,
)

data class FacultyScheduleQueueWidgetModel(
    val headerTitle: String,
    val headerSubtitle: String,
    val termWeekLabel: String,
    val style: FacultyScheduleQueueStyle,
    val weekLoadStrip: List<FacultyDayLoadSlot> = emptyList(),
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val heroProgress: Float? = null,
    val heroStatValue: String = "",
    val heroStatUnit: String = "",
    val heroTarget: PushDeepLinkTarget = PushDeepLinkTarget.FacultyToday,
    val currentClass: FacultyClassQueueRow? = null,
    val todayClasses: List<FacultyClassQueueRow> = emptyList(),
    val incomingTodayClasses: List<FacultyClassQueueRow> = emptyList(),
    val classQueue: List<FacultyClassQueueRow> = emptyList(),
    val totalUngradedCount: Int = 0,
    val totalStudentsCount: Int = 0,
    val overallGradedPercent: Int = 0,
    val overallGradedFraction: Float = 0f,
    val primaryTarget: PushDeepLinkTarget = PushDeepLinkTarget.FacultyToday,
    val gradingTarget: PushDeepLinkTarget = PushDeepLinkTarget.FacultyGrading,
    val footerLabel: String = "",
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

data class AdminPaymentHealthSnapshot(
    val fullyPaid: Int,
    val partial: Int,
    val unpaid: Int,
) {
    val total: Int get() = (fullyPaid + partial + unpaid).coerceAtLeast(1)
    val fullyPaidFraction: Float get() = (fullyPaid.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val partialFraction: Float get() = (partial.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val unpaidFraction: Float get() = (unpaid.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

data class AdminCampusSummaryWidgetModel(
    val headerTitle: String,
    val deskTitle: String,
    val termLabel: String,
    val style: AdminCampusSummaryStyle,
    val statusLabel: String,
    val statusTone: WidgetTone,
    val canViewEnrollment: Boolean = false,
    val canViewFinance: Boolean = false,
    val canViewSysOps: Boolean = false,
    val canViewRooms: Boolean = false,
    val canGateScan: Boolean = false,
    val enrolledDisplay: Int? = null,
    val activeClassesDisplay: Int? = null,
    val activeFacultyDisplay: Int? = null,
    val pendingApplicantsDisplay: Int? = null,
    val pendingDocumentsDisplay: Int? = null,
    val activeHoldsDisplay: Int? = null,
    val collectionRatePercent: Int? = null,
    val collectionRateDisplay: String? = null,
    val collectedDisplay: String? = null,
    val outstandingDisplay: String? = null,
    val assessedDisplay: String? = null,
    val openTuitionRequestsDisplay: Int? = null,
    val paymentHealth: AdminPaymentHealthSnapshot? = null,
    val onlineUsersDisplay: Int? = null,
    val activeRoomsDisplay: Int? = null,
    val totalRoomsDisplay: Int? = null,
    val gateScansTodayDisplay: Int? = null,
    val metrics: List<WidgetMetric> = emptyList(),
    val rows: List<WidgetListRow> = emptyList(),
    val primaryTarget: PushDeepLinkTarget = PushDeepLinkTarget.NotificationCenter(),
    val footerLabel: String = "",
    val isPrivacyLocked: Boolean = false,
    val isUnavailableForRole: Boolean = false,
    val isSyncPending: Boolean = false,
)

/**
 * Pure-KMP deterministic projectors for the expressive Material 3 Glance widgets:
 * - Student Current Semester Tuition Fee (`Minimalism`, `Detailed`, `Visualizing`)
 * - Student Weekly Schedule (`WeatherForecast`, `CompactStrip`, `DetailedAgenda`)
 * - Faculty Teaching Schedule & Class Queue (`TeachingWeek`, `ClassQueue`, `CompactFocus`)
 * - Admin Campus Summary (`ExecutivePulse`, `EnrollmentFocus`, `TuitionLedger`)
 */
object ExpressiveWidgetProjector {

    private val WEEK_DAYS: List<Triple<Int, ClassDay?, Pair<String, String>>> = listOf(
        Triple(1, ClassDay.Mon, "Mon" to "M"),
        Triple(2, ClassDay.Tue, "Tue" to "T"),
        Triple(3, ClassDay.Wed, "Wed" to "W"),
        Triple(4, ClassDay.Thu, "Thu" to "T"),
        Triple(5, ClassDay.Fri, "Fri" to "F"),
        Triple(6, ClassDay.Sat, "Sat" to "S"),
        Triple(7, ClassDay.Sun, "Sun" to "S"),
    )

    // -------------------------------------------------------------------------
    // R1 — Student Current Semester Tuition Fee Widget
    // -------------------------------------------------------------------------

    fun projectStudentTuition(
        input: WidgetInputSnapshot,
        style: StudentTuitionWidgetStyle = StudentTuitionWidgetStyle.Minimalism,
    ): StudentTuitionWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Student) {
            return StudentTuitionWidgetModel(
                headerTitle = input.institutionName,
                termLabel = "Tuition",
                termFull = "",
                style = style,
                statusLabel = "Student only",
                statusTone = WidgetTone.Neutral,
                balanceDisplay = "—",
                totalDisplay = "—",
                paidDisplay = "—",
                dueDisplay = "Sign in as a student",
                paidSummaryLine = "Student account required",
                paidFraction = 0f,
                paidPercent = 0,
                gaugeCenterText = "—",
                isUnavailableForRole = true,
            )
        }

        val data = input.studentData
        if (data == null) {
            return StudentTuitionWidgetModel(
                headerTitle = input.institutionName,
                termLabel = "Tuition",
                termFull = "",
                style = style,
                statusLabel = "Sync needed",
                statusTone = WidgetTone.Warning,
                balanceDisplay = "Syncing…",
                totalDisplay = "—",
                paidDisplay = "—",
                dueDisplay = "Open app to sync",
                paidSummaryLine = "Waiting for live billing cache",
                paidFraction = 0f,
                paidPercent = 0,
                gaugeCenterText = "—",
                footerLabel = "Waiting for first sync",
                isSyncPending = true,
            )
        }

        if (!data.financeEnabled || KoCapabilities.STUDENT_FINANCE !in input.capabilities) {
            return StudentTuitionWidgetModel(
                headerTitle = "Tuition",
                termLabel = data.termShort.ifBlank { "Current Term" },
                termFull = data.term,
                style = style,
                statusLabel = "Unavailable",
                statusTone = WidgetTone.Neutral,
                balanceDisplay = "Module off",
                totalDisplay = "—",
                paidDisplay = "—",
                dueDisplay = "Finance module unavailable for this institution",
                paidSummaryLine = "Student finance is disabled for this campus",
                paidFraction = 0f,
                paidPercent = 0,
                gaugeCenterText = "—",
                primaryTarget = PushDeepLinkTarget.StudentSchedule,
                footerLabel = data.termShort.ifBlank { input.institutionName },
                isFinanceDisabled = true,
            )
        }

        val activeTerm = data.effectiveBillingTerms.firstOrNull { it.isCurrent }
            ?: data.effectiveBillingTerms.firstOrNull()

        val isNoAssessment = !data.isEnrolledCurrentTerm ||
            activeTerm == null ||
            (activeTerm.tuitionTotal <= 0.0 && activeTerm.tuitionPaid <= 0.0 && data.billingTerms.isEmpty())

        if (isNoAssessment) {
            return StudentTuitionWidgetModel(
                headerTitle = "Tuition",
                termLabel = data.termShort.ifBlank { "Current Term" },
                termFull = data.term,
                style = style,
                statusLabel = "No assessment",
                statusTone = WidgetTone.Neutral,
                balanceDisplay = "No assessment",
                totalDisplay = "—",
                paidDisplay = "—",
                dueDisplay = "Up to date",
                paidSummaryLine = "No current semester assessment posted",
                paidFraction = 0f,
                paidPercent = 0,
                gaugeCenterText = "0%",
                primaryTarget = PushDeepLinkTarget.StudentFinance(),
                footerLabel = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
                    ?: data.termShort.ifBlank { data.term },
                isNoAssessment = true,
                isPrivacyLocked = input.biometricLockEnabled,
            )
        }

        val term = activeTerm
        val currency = term.currencySymbol.ifBlank { data.currencySymbol.ifBlank { "₱" } }
        val termLabel = term.termLabel.ifBlank { data.termShort.ifBlank { "Current Term" } }
        val termFull = term.termFull.ifBlank { data.term }
        val isSettled = term.isSettled
        val hasFinanceHold = data.activeHolds.any { it.isFinanceRelated && it.isBlocking }
        val footer = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: termLabel

        if (input.biometricLockEnabled) {
            val redactedFees = if (term.fees.isNotEmpty()) {
                term.fees.take(3).map { TuitionFeeRow(it.label, "••••") }
            } else {
                listOf(TuitionFeeRow("Tuition & fees", "Unlock in app"))
            }
            val redactedMilestones = if (term.milestoneSchedule.isNotEmpty()) {
                term.milestoneSchedule.map {
                    TuitionMilestoneRow(
                        label = it.label,
                        amount = "••••",
                        paid = false,
                        isPartiallyPaid = false,
                    )
                }
            } else if (!isSettled) {
                listOf(TuitionMilestoneRow("Installment schedule", "Unlock in app", paid = false))
            } else {
                emptyList()
            }

            return StudentTuitionWidgetModel(
                headerTitle = "Tuition",
                termLabel = termLabel,
                termFull = termFull,
                style = style,
                statusLabel = "Privacy lock",
                statusTone = WidgetTone.Neutral,
                balanceDisplay = "Locked",
                totalDisplay = "••••",
                paidDisplay = "••••",
                dueDisplay = "Unlock in app",
                paidSummaryLine = "Privacy lock enabled · Tap to unlock",
                paidFraction = null,
                paidPercent = null,
                gaugeCenterText = "LOCK",
                discountDisplay = null,
                creditDisplay = null,
                nextMilestoneLabel = if (isSettled) null else "Next milestone",
                nextMilestoneAmount = if (isSettled) null else "Locked",
                milestonesCompletedCount = 0,
                milestonesTotalCount = 0,
                paidShareFraction = 0f,
                discountShareFraction = 0f,
                remainingShareFraction = 0f,
                feeRows = redactedFees,
                milestones = redactedMilestones,
                footerLabel = footer,
                isSettled = isSettled,
                isPrivacyLocked = true,
            )
        }

        val totalDisplay = formatExactMoney(term.tuitionTotal, currency)
        val paidDisplay = formatExactMoney(term.tuitionPaid, currency)
        val balanceDisplay = term.tuitionBalance.takeIf { it.isNotBlank() }
            ?: formatExactMoney(term.tuitionBalanceAmount, currency)
        val dueDisplay = term.tuitionDue.takeIf { it.isNotBlank() }
            ?: if (isSettled) "Settled" else "Check assessment"
        val paidFrac = term.paidFraction.coerceIn(0f, 1f)
        val paidPct = round(paidFrac * 100f).toInt()

        val statusLabel = when {
            hasFinanceHold -> "Hold"
            term.needsFinanceReview -> "Review"
            isSettled -> "Settled"
            else -> "Due"
        }
        val statusTone = when {
            hasFinanceHold -> WidgetTone.Error
            term.needsFinanceReview -> WidgetTone.Warning
            isSettled -> WidgetTone.Success
            else -> WidgetTone.Primary
        }

        val feeRows = when {
            term.fees.isNotEmpty() -> term.fees.map { TuitionFeeRow(it.label, it.amount) }
            term.tuitionTotal > 0.0 -> buildList {
                add(TuitionFeeRow("Assessed Tuition & Fees", totalDisplay))
                add(TuitionFeeRow("Payments Posted", paidDisplay))
                if (term.discountAmount > 0.0) {
                    val discName = term.discountName?.takeIf { it.isNotBlank() } ?: "Discount"
                    add(TuitionFeeRow(discName, "-${formatExactMoney(term.discountAmount, currency)}"))
                }
            }
            else -> emptyList()
        }

        val milestones = when {
            term.milestoneSchedule.isNotEmpty() -> term.milestoneSchedule.map {
                TuitionMilestoneRow(
                    label = it.label,
                    amount = it.amount,
                    paid = it.paid,
                    isPartiallyPaid = it.isPartiallyPaid,
                )
            }
            !isSettled && !input.isLiveSession && term.tuitionTotal > 0.0 -> {
                val third = term.tuitionTotal / 3.0
                val thirdFormatted = formatExactMoney(third, currency)
                listOf(
                    TuitionMilestoneRow("Prelim", thirdFormatted, paid = term.tuitionPaid >= third),
                    TuitionMilestoneRow("Midterm", thirdFormatted, paid = term.tuitionPaid >= third * 2.0),
                    TuitionMilestoneRow("Finals", balanceDisplay, paid = false),
                )
            }
            !isSettled -> listOf(
                TuitionMilestoneRow(
                    label = "Remaining Balance",
                    amount = balanceDisplay,
                    paid = false,
                    isPartiallyPaid = term.tuitionPaid > 0.0,
                ),
            )
            else -> emptyList()
        }

        val nextUnpaid = term.nextUnpaidMilestone
        val nextMilestoneLabel = nextUnpaid?.label ?: if (!isSettled) "Remaining Balance" else null
        val nextMilestoneAmount = nextUnpaid?.amount ?: if (!isSettled) balanceDisplay else null

        val denom = (term.tuitionPaid.coerceAtLeast(0.0) +
            term.discountAmount.coerceAtLeast(0.0) +
            term.tuitionBalanceAmount.coerceAtLeast(0.0))
            .coerceAtLeast(term.tuitionTotal)
            .coerceAtLeast(1.0)
        val paidShare = (term.tuitionPaid.coerceAtLeast(0.0) / denom).toFloat().coerceIn(0f, 1f)
        val discountShare = (term.discountAmount.coerceAtLeast(0.0) / denom).toFloat().coerceIn(0f, 1f)
        val remainingShare = (term.tuitionBalanceAmount.coerceAtLeast(0.0) / denom).toFloat().coerceIn(0f, 1f)

        val discountDisplay = term.discountAmount.takeIf { it > 0.0 }?.let {
            formatExactMoney(it, currency)
        }
        val creditDisplay = term.creditFormatted?.takeIf { it.isNotBlank() }
            ?: term.creditAmount.takeIf { it > 0.0 }?.let { formatExactMoney(it, currency) }

        return StudentTuitionWidgetModel(
            headerTitle = "Tuition",
            termLabel = termLabel,
            termFull = termFull,
            style = style,
            statusLabel = statusLabel,
            statusTone = statusTone,
            balanceDisplay = balanceDisplay,
            totalDisplay = totalDisplay,
            paidDisplay = paidDisplay,
            dueDisplay = dueDisplay,
            paidSummaryLine = "$paidDisplay paid of $totalDisplay · $dueDisplay",
            paidFraction = paidFrac,
            paidPercent = paidPct,
            gaugeCenterText = "$paidPct%",
            discountDisplay = discountDisplay,
            creditDisplay = creditDisplay,
            nextMilestoneLabel = nextMilestoneLabel,
            nextMilestoneAmount = nextMilestoneAmount,
            milestonesCompletedCount = milestones.count { it.paid },
            milestonesTotalCount = milestones.size,
            paidShareFraction = paidShare,
            discountShareFraction = discountShare,
            remainingShareFraction = remainingShare,
            feeRows = feeRows,
            milestones = milestones,
            footerLabel = footer,
            isSettled = isSettled,
        )
    }

    // -------------------------------------------------------------------------
    // R2 — Student Weekly Schedule Widget (Weather-Style)
    // -------------------------------------------------------------------------

    fun projectStudentWeeklySchedule(
        input: WidgetInputSnapshot,
        style: StudentWeeklyScheduleStyle = StudentWeeklyScheduleStyle.WeatherForecast,
    ): StudentWeeklyScheduleWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Student) {
            return StudentWeeklyScheduleWidgetModel(
                headerTitle = "Weekly Schedule",
                headerSubtitle = input.institutionName,
                style = style,
                heroEyebrow = "STUDENT WIDGET",
                heroTitle = "Student account required",
                heroSubtitle = "Sign in with a student account to view your weekly schedule.",
                isUnavailableForRole = true,
            )
        }

        val data = input.studentData
        if (data == null) {
            return StudentWeeklyScheduleWidgetModel(
                headerTitle = "Weekly Schedule",
                headerSubtitle = input.institutionName,
                style = style,
                heroEyebrow = "SYNC PENDING",
                heroTitle = "Open app to sync schedule",
                heroSubtitle = "Your 7-day class forecast and incoming classes will appear here.",
                footerLabel = "Waiting for first sync",
                isSyncPending = true,
            )
        }

        val safeIsoDay = if (input.isoDayOfWeek in 1..7) input.isoDayOfWeek else 1
        val safeNow = input.nowMinutes.coerceIn(0, 24 * 60 - 1)
        val scheduleDisabled = KoCapabilities.STUDENT_SCHEDULE !in input.capabilities
        val notEnrolled = !data.isEnrolledCurrentTerm

        val timedSessions: List<TimedSession<Course>> = if (!notEnrolled && !scheduleDisabled) {
            data.courses.flatMap { course ->
                course.sessions.mapNotNull { session ->
                    WidgetClockResolver.toTimedSession(session, course)
                }
            }
        } else {
            emptyList()
        }

        val weekStrip = WEEK_DAYS.map { (iso, classDay, labels) ->
            val count = if (classDay != null) timedSessions.count { it.day == classDay } else 0
            val weatherKey = when {
                count >= 3 -> "busy"
                count in 1..2 -> "partly_cloudy"
                else -> "clear"
            }
            WeekDayWeatherSlot(
                isoDayOfWeek = iso,
                classDay = classDay,
                shortLabel = labels.first,
                letterLabel = labels.second,
                dateNumber = classDay?.let { data.dayDates[it] }.orEmpty(),
                classCount = count,
                weatherConditionKey = weatherKey,
                isToday = iso == safeIsoDay,
                deepLinkTarget = if (classDay != null) {
                    PushDeepLinkTarget.StudentScheduleDay(day = classDay, courseCode = null)
                } else {
                    PushDeepLinkTarget.StudentSchedule
                },
            )
        }

        fun classDeepLink(course: Course, day: ClassDay): PushDeepLinkTarget =
            if (course.id != null && KoCapabilities.LMS_CLASSROOM in input.capabilities) {
                PushDeepLinkTarget.StudentClasswork(classId = course.id, postId = null)
            } else {
                PushDeepLinkTarget.StudentScheduleDay(day = day, courseCode = course.code)
            }

        fun toClassCard(
            timed: TimedSession<Course>,
            isToday: Boolean,
            index: Int,
        ): ScheduleClassCardModel {
            val course = timed.payload
            val isCurrent = isToday && safeNow >= timed.startMinutes && safeNow < timed.endMinutes
            val isIncoming = isToday && timed.startMinutes > safeNow
            val isDone = isToday && timed.endMinutes <= safeNow
            val total = (timed.endMinutes - timed.startMinutes).coerceAtLeast(1)
            val progress = if (isCurrent) {
                ((safeNow - timed.startMinutes).toFloat() / total.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }
            val statusLabel = when {
                isCurrent -> WidgetClockResolver.formatCountdown((timed.endMinutes - safeNow).coerceAtLeast(1), suffix = " left")
                isIncoming -> WidgetClockResolver.formatCountdown((timed.startMinutes - safeNow).coerceAtLeast(1), prefix = "in ")
                isDone -> "Done"
                else -> timed.startLabel
            }
            val tone = when {
                isCurrent -> WidgetTone.Primary
                isIncoming -> WidgetTone.Success
                isDone -> WidgetTone.Neutral
                else -> WidgetTone.Neutral
            }
            return ScheduleClassCardModel(
                id = "${timed.day.name}_${index}_${course.code}_${timed.startMinutes}",
                courseCode = course.code,
                courseTitle = course.title,
                instructor = course.instructor,
                room = timed.room,
                startLabel = timed.startLabel,
                endLabel = timed.endLabel,
                timeRangeLabel = "${timed.startLabel} – ${timed.endLabel}",
                day = timed.day,
                statusLabel = statusLabel,
                isCurrent = isCurrent,
                isIncoming = isIncoming,
                isDone = isDone,
                progressFraction = progress,
                tone = tone,
                deepLinkTarget = classDeepLink(course, timed.day),
            )
        }

        val todayClassDay = WidgetClockResolver.isoDayOfWeekToClassDay(safeIsoDay)
        val todayTimed = if (todayClassDay != null) {
            timedSessions
                .filter { it.day == todayClassDay }
                .sortedWith(compareBy<TimedSession<Course>> { it.startMinutes }.thenBy { it.endMinutes })
        } else {
            emptyList()
        }
        val todayClasses = todayTimed.mapIndexed { idx, s -> toClassCard(s, isToday = true, index = idx) }
        val currentClass = todayClasses.firstOrNull { it.isCurrent }
        val incomingTodayClasses = todayClasses.filter { it.isIncoming }

        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = safeIsoDay,
            nowMinutes = safeNow,
            sessions = timedSessions,
        )

        val availableDays = timedSessions.map { it.day }.toSet()
        val nextDayPair = WidgetClockResolver.nextActiveDayAfter(safeIsoDay, availableDays)
        val nextTeachingDayLabel = nextDayPair?.let { (day, daysAway) ->
            "${WidgetClockResolver.formatDaysAwayLabel(day, daysAway)} · ${day.short}"
        }
        val nextDayClasses = if (nextDayPair != null) {
            timedSessions
                .filter { it.day == nextDayPair.first }
                .sortedWith(compareBy<TimedSession<Course>> { it.startMinutes }.thenBy { it.endMinutes })
                .mapIndexed { idx, s -> toClassCard(s, isToday = false, index = idx) }
        } else {
            emptyList()
        }

        val todaySlot = weekStrip.firstOrNull { it.isToday }
        val heroWeatherKey = todaySlot?.weatherConditionKey ?: "clear"

        val (heroEyebrow, heroTitle, heroSubtitle, heroProgress, heroStatValue, heroStatUnit, heroTarget) = when {
            notEnrolled -> HeroSeven(
                eyebrow = data.enrollmentStatus.studentStatusLabel.uppercase().ifBlank { "ENROLLMENT" },
                title = "No active schedule",
                subtitle = data.enrollmentStatus.headline.ifBlank { "Open enrollment status in app" },
                progress = null,
                statVal = "0",
                statUnit = "CLASSES",
                target = PushDeepLinkTarget.StudentEnrollment,
            )
            scheduleDisabled -> HeroSeven(
                eyebrow = "SCHEDULE",
                title = "Schedule unavailable",
                subtitle = "Schedule module is disabled for this campus",
                progress = null,
                statVal = "—",
                statUnit = "OFF",
                target = PushDeepLinkTarget.StudentClasswork(),
            )
            status is WidgetScheduleStatus.InProgress -> HeroSeven(
                eyebrow = "IN CLASS · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.room} · until ${status.session.endLabel}",
                progress = status.progressFraction,
                statVal = WidgetClockResolver.formatCountdown(status.minutesRemaining),
                statUnit = "LEFT",
                target = classDeepLink(status.session.payload, status.session.day),
            )
            status is WidgetScheduleStatus.UpNextToday -> HeroSeven(
                eyebrow = "INCOMING · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.startLabel} · ${status.session.room}",
                progress = null,
                statVal = WidgetClockResolver.formatCountdown(status.minutesUntilStart),
                statUnit = "UNTIL",
                target = classDeepLink(status.session.payload, status.session.day),
            )
            status is WidgetScheduleStatus.NextTeachingDay -> HeroSeven(
                eyebrow = "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                progress = null,
                statVal = status.day.short.uppercase(),
                statUnit = "${nextDayClasses.size} CLASS${if (nextDayClasses.size == 1) "" else "ES"}",
                target = classDeepLink(status.session.payload, status.day),
            )
            else -> HeroSeven(
                eyebrow = "WEEKLY SCHEDULE",
                title = "No classes scheduled",
                subtitle = data.termShort.ifBlank { data.term },
                progress = null,
                statVal = "0",
                statUnit = "TODAY",
                target = PushDeepLinkTarget.StudentSchedule,
            )
        }

        val todayDayName = weekStrip.firstOrNull { it.isToday }?.shortLabel ?: ""
        val dateText = todaySlot?.dateNumber?.takeIf { it.isNotBlank() }?.let { " ${data.monthLabel} $it" }.orEmpty()
        val headerSubtitle = buildString {
            append(todayDayName)
            append(dateText)
            if (data.section.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(data.section)
            }
        }.ifBlank { data.termShort.ifBlank { data.term } }

        val footerLabel = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: "${todayClasses.size} today · ${data.courses.size} courses"

        return StudentWeeklyScheduleWidgetModel(
            headerTitle = "Weekly Schedule",
            headerSubtitle = headerSubtitle,
            style = style,
            weekStrip = weekStrip,
            heroEyebrow = heroEyebrow,
            heroTitle = heroTitle,
            heroSubtitle = heroSubtitle,
            heroWeatherKey = heroWeatherKey,
            heroProgress = heroProgress,
            heroStatValue = heroStatValue,
            heroStatUnit = heroStatUnit,
            heroTarget = heroTarget,
            currentClass = currentClass,
            todayClasses = todayClasses,
            incomingTodayClasses = incomingTodayClasses,
            nextTeachingDayLabel = nextTeachingDayLabel,
            nextDayClasses = nextDayClasses,
            scheduleTarget = PushDeepLinkTarget.StudentSchedule,
            footerLabel = footerLabel,
            isNotEnrolled = notEnrolled,
            isScheduleDisabled = scheduleDisabled,
        )
    }

    // -------------------------------------------------------------------------
    // R3 Part B — Faculty Teaching Schedule & Class Queue Widget
    // -------------------------------------------------------------------------

    fun projectFacultyScheduleQueue(
        input: WidgetInputSnapshot,
        style: FacultyScheduleQueueStyle = FacultyScheduleQueueStyle.TeachingWeek,
    ): FacultyScheduleQueueWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Faculty) {
            return FacultyScheduleQueueWidgetModel(
                headerTitle = "Teaching Queue",
                headerSubtitle = input.institutionName,
                termWeekLabel = "",
                style = style,
                heroEyebrow = "FACULTY WIDGET",
                heroTitle = "Faculty account required",
                heroSubtitle = "Sign in with a faculty account to view your teaching queue.",
                isUnavailableForRole = true,
            )
        }

        val data = input.facultyData
        if (data == null) {
            return FacultyScheduleQueueWidgetModel(
                headerTitle = "Teaching Queue",
                headerSubtitle = input.institutionName,
                termWeekLabel = "",
                style = style,
                heroEyebrow = "SYNC PENDING",
                heroTitle = "Open app to sync sections",
                heroSubtitle = "Your teaching schedule and section grading queue will appear here.",
                footerLabel = "Waiting for first sync",
                isSyncPending = true,
            )
        }

        val safeIsoDay = if (input.isoDayOfWeek in 1..7) input.isoDayOfWeek else 1
        val safeNow = input.nowMinutes.coerceIn(0, 24 * 60 - 1)
        val sessions = data.sections.flatMap { sec ->
            sec.sessions.mapNotNull { WidgetClockResolver.toTimedSession(it, sec) }
        }
        val status = WidgetClockResolver.resolveScheduleStatus(safeIsoDay, safeNow, sessions)

        val weekLoadStrip = WEEK_DAYS.map { (iso, classDay, labels) ->
            val count = if (classDay != null) sessions.count { it.day == classDay } else 0
            FacultyDayLoadSlot(
                isoDayOfWeek = iso,
                classDay = classDay,
                shortLabel = labels.first,
                letterLabel = labels.second,
                classCount = count,
                isToday = iso == safeIsoDay,
                deepLinkTarget = if (count > 0) PushDeepLinkTarget.FacultyToday else PushDeepLinkTarget.FacultyClasses(),
            )
        }

        val todayClassDay = WidgetClockResolver.isoDayOfWeekToClassDay(safeIsoDay)
        val todayTimed = if (todayClassDay != null) {
            sessions.filter { it.day == todayClassDay }
                .sortedWith(compareBy<TimedSession<FacultySection>> { it.startMinutes }.thenBy { it.endMinutes })
        } else {
            emptyList()
        }

        fun sectionUngraded(sec: FacultySection): Int =
            if (sec.allGradesFinalized) 0 else (sec.enrolled - sec.graded).coerceAtLeast(0)

        fun sectionGradedFrac(sec: FacultySection): Float =
            if (sec.enrolled > 0) (sec.graded.toFloat() / sec.enrolled.toFloat()).coerceIn(0f, 1f) else 1f

        fun toFacultyRow(
            sec: FacultySection,
            timed: TimedSession<FacultySection>?,
            index: Int,
        ): FacultyClassQueueRow {
            val isNow = timed != null && timed.day == todayClassDay &&
                safeNow >= timed.startMinutes && safeNow < timed.endMinutes
            val isIncoming = timed != null && timed.day == todayClassDay && timed.startMinutes > safeNow
            val ungraded = sectionUngraded(sec)
            val badge = when {
                isNow -> WidgetClockResolver.formatCountdown((timed.endMinutes - safeNow).coerceAtLeast(1), suffix = " left")
                isIncoming -> WidgetClockResolver.formatCountdown((timed.startMinutes - safeNow).coerceAtLeast(1), prefix = "in ")
                sec.allGradesFinalized -> "Finalized"
                ungraded > 0 -> "$ungraded left"
                else -> "Ready"
            }
            val tone = when {
                isNow -> WidgetTone.Primary
                isIncoming -> WidgetTone.Success
                ungraded > 0 -> WidgetTone.Warning
                sec.allGradesFinalized -> WidgetTone.Success
                else -> WidgetTone.Neutral
            }
            return FacultyClassQueueRow(
                id = "fq_${sec.classId ?: sec.code}_$index",
                sectionCode = sec.code,
                sectionTitle = sec.title,
                scheduleLabel = timed?.let { "${it.startLabel}–${it.endLabel}" } ?: sec.schedule,
                room = timed?.room ?: sec.room,
                enrolledCount = sec.enrolled,
                ungradedCount = ungraded,
                gradedFraction = sectionGradedFrac(sec),
                badgeText = badge,
                tone = tone,
                isTeachingNow = isNow,
                isIncoming = isIncoming,
                deepLinkTarget = PushDeepLinkTarget.FacultyClasses(sec.code),
            )
        }

        val todayClasses = todayTimed.mapIndexed { idx, timed ->
            toFacultyRow(timed.payload, timed, idx)
        }
        val currentClass = todayClasses.firstOrNull { it.isTeachingNow }
        val incomingTodayClasses = todayClasses.filter { it.isIncoming }

        val nextTodayStartByCode = todayTimed
            .filter { it.endMinutes > safeNow }
            .groupBy { it.payload.code }
            .mapValues { (_, list) -> list.minOf { it.startMinutes } }

        val classQueue = data.sections
            .sortedWith(
                compareBy<FacultySection> { sec ->
                    val currentMatch = todayTimed.any {
                        it.payload.code == sec.code && safeNow >= it.startMinutes && safeNow < it.endMinutes
                    }
                    if (currentMatch) 0 else if (nextTodayStartByCode.containsKey(sec.code)) 1 else 2
                }
                    .thenBy { nextTodayStartByCode[it.code] ?: Int.MAX_VALUE }
                    .thenByDescending { sectionUngraded(it) }
                    .thenBy { it.code },
            )
            .mapIndexed { idx, sec ->
                val matchingTimed = todayTimed.firstOrNull { it.payload.code == sec.code && it.endMinutes > safeNow }
                toFacultyRow(sec, matchingTimed, idx)
            }

        val totalUngraded = data.sections.sumOf { sectionUngraded(it) }.let {
            if (it > 0) it else data.pendingGrading
        }
        val totalEnrolled = data.sections.sumOf { it.enrolled }.coerceAtLeast(0)
        val totalGraded = data.sections.sumOf { it.graded.coerceIn(0, it.enrolled.coerceAtLeast(0)) }
        val overallGradedFrac = if (totalEnrolled > 0) (totalGraded.toFloat() / totalEnrolled.toFloat()).coerceIn(0f, 1f) else 1f
        val overallGradedPct = round(overallGradedFrac * 100f).toInt()

        val (heroEyebrow, heroTitle, heroSubtitle, heroProgress, heroStatValue, heroStatUnit, heroTarget) = when (status) {
            is WidgetScheduleStatus.InProgress -> HeroSeven(
                eyebrow = "TEACHING NOW · ${WidgetClockResolver.formatCountdown(status.minutesRemaining, suffix = " left")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.room} · ${status.session.payload.enrolled} enrolled · until ${status.session.endLabel}",
                progress = status.progressFraction,
                statVal = WidgetClockResolver.formatCountdown(status.minutesRemaining),
                statUnit = "LEFT",
                target = PushDeepLinkTarget.FacultyClasses(status.session.payload.code),
            )
            is WidgetScheduleStatus.UpNextToday -> HeroSeven(
                eyebrow = "UP NEXT · ${WidgetClockResolver.formatCountdown(status.minutesUntilStart, prefix = "in ")}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.session.startLabel} · ${status.session.room} · ${status.session.payload.enrolled} enrolled",
                progress = null,
                statVal = WidgetClockResolver.formatCountdown(status.minutesUntilStart),
                statUnit = "UNTIL",
                target = PushDeepLinkTarget.FacultyClasses(status.session.payload.code),
            )
            is WidgetScheduleStatus.NextTeachingDay -> HeroSeven(
                eyebrow = "NEXT · ${WidgetClockResolver.formatDaysAwayLabel(status.day, status.daysAway).uppercase()}",
                title = "${status.session.payload.code} · ${status.session.payload.title}",
                subtitle = "${status.day.short} ${status.session.startLabel} · ${status.session.room}",
                progress = null,
                statVal = "$overallGradedPct%",
                statUnit = "GRADED",
                target = PushDeepLinkTarget.FacultyClasses(status.session.payload.code),
            )
            WidgetScheduleStatus.NoSchedule -> HeroSeven(
                eyebrow = "CLASS QUEUE",
                title = if (totalUngraded > 0) "$totalUngraded grades pending" else "All sections graded",
                subtitle = "${data.sections.size} sections · ${data.studentCount} students",
                progress = overallGradedFrac,
                statVal = "$overallGradedPct%",
                statUnit = "GRADED",
                target = PushDeepLinkTarget.FacultyGrading,
            )
        }

        val termWeekLabel = "Wk ${data.termWeek}/${data.termWeeks}"
        val footer = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: "${data.sections.size} sections · $totalUngraded to grade"

        return FacultyScheduleQueueWidgetModel(
            headerTitle = "Teaching Queue",
            headerSubtitle = data.department.ifBlank { data.term },
            termWeekLabel = termWeekLabel,
            style = style,
            weekLoadStrip = weekLoadStrip,
            heroEyebrow = heroEyebrow,
            heroTitle = heroTitle,
            heroSubtitle = heroSubtitle,
            heroProgress = heroProgress,
            heroStatValue = heroStatValue,
            heroStatUnit = heroStatUnit,
            heroTarget = heroTarget,
            currentClass = currentClass,
            todayClasses = todayClasses,
            incomingTodayClasses = incomingTodayClasses,
            classQueue = classQueue,
            totalUngradedCount = totalUngraded,
            totalStudentsCount = data.studentCount,
            overallGradedPercent = overallGradedPct,
            overallGradedFraction = overallGradedFrac,
            primaryTarget = heroTarget,
            footerLabel = footer,
        )
    }

    // -------------------------------------------------------------------------
    // R3 Part C — Admin Enrollment, Tuition & Campus Summary Widget
    // -------------------------------------------------------------------------

    fun projectAdminCampusSummary(
        input: WidgetInputSnapshot,
        style: AdminCampusSummaryStyle = AdminCampusSummaryStyle.ExecutivePulse,
    ): AdminCampusSummaryWidgetModel {
        val account = input.account
        if (account == null || account.role != PortalRole.Admin) {
            return AdminCampusSummaryWidgetModel(
                headerTitle = input.institutionName,
                deskTitle = "Campus Summary",
                termLabel = "",
                style = style,
                statusLabel = "Staff only",
                statusTone = WidgetTone.Neutral,
                isUnavailableForRole = true,
            )
        }

        val data = input.adminData
        if (data == null) {
            return AdminCampusSummaryWidgetModel(
                headerTitle = input.institutionName,
                deskTitle = "Campus Summary",
                termLabel = "",
                style = style,
                statusLabel = "Sync needed",
                statusTone = WidgetTone.Warning,
                footerLabel = "Waiting for first sync",
                isSyncPending = true,
            )
        }

        val deskTitle = WidgetSnapshotProjector.resolveAdminDeskTitle(data)
        val canViewEnrollment = data.hasAnyPermission(
            AdminPermission.VIEW_DASHBOARD,
            AdminPermission.MANAGE_STUDENTS,
            AdminPermission.MANAGE_APPROVALS,
        )
        val canViewFinance = data.hasAnyPermission(
            AdminPermission.VIEW_FINANCE,
            AdminPermission.MANAGE_TUITION_REQUESTS,
        )
        val canViewSysOps = data.hasPermission(AdminPermission.MANAGE_SYSTEM_OPERATIONS)
        val canViewRooms = data.hasPermission(AdminPermission.MANAGE_ROOMS)
        val canGateScan = data.hasPermission(AdminPermission.GATE_VERIFICATION)

        val locked = input.biometricLockEnabled

        val enrolledDisplay = if (canViewEnrollment) {
            val funnelEnrolled = data.analytics.enrollmentFunnel.enrolled
            if (funnelEnrolled > 0) funnelEnrolled else data.activeStudents
        } else {
            null
        }
        val activeClassesDisplay = if (canViewEnrollment) data.activeClasses else null
        val activeFacultyDisplay = if (canViewEnrollment) data.activeFaculty else null
        val pendingApplicantsDisplay = if (canViewEnrollment) data.analytics.enrollmentFunnel.pendingApplicants else null
        val pendingDocumentsDisplay = if (canViewEnrollment) data.analytics.enrollmentFunnel.pendingDocuments else null
        val activeHoldsDisplay = if (canViewEnrollment) {
            val funnelHolds = data.analytics.enrollmentFunnel.activeHolds
            if (funnelHolds > 0) funnelHolds else data.financeSummary.activeHolds
        } else {
            null
        }

        val collectionRatePercent: Int?
        val collectionRateDisplay: String?
        val collectedDisplay: String?
        val outstandingDisplay: String?
        val assessedDisplay: String?
        val openTuitionRequestsDisplay: Int?
        val paymentHealth: AdminPaymentHealthSnapshot?

        if (canViewFinance) {
            if (locked) {
                collectionRatePercent = null
                collectionRateDisplay = "Locked"
                collectedDisplay = "Locked"
                outstandingDisplay = "Locked"
                assessedDisplay = "Locked"
                openTuitionRequestsDisplay = null
                paymentHealth = null
            } else {
                val pct = data.financeSummary.collectionRatePercent.coerceIn(0, 100)
                collectionRatePercent = pct
                collectionRateDisplay = "$pct%"
                collectedDisplay = formatCompactMoney(data.financeSummary.totalCollected)
                outstandingDisplay = formatCompactMoney(data.financeSummary.totalOutstanding)
                assessedDisplay = formatCompactMoney(data.financeSummary.totalAssessed)
                openTuitionRequestsDisplay = data.financeSummary.openTuitionRequests
                val rawHealth = data.analytics.paymentHealth
                paymentHealth = if (rawHealth.fullyPaid + rawHealth.partial + rawHealth.unpaid > 0) {
                    AdminPaymentHealthSnapshot(
                        fullyPaid = rawHealth.fullyPaid,
                        partial = rawHealth.partial,
                        unpaid = rawHealth.unpaid,
                    )
                } else {
                    null
                }
            }
        } else {
            collectionRatePercent = null
            collectionRateDisplay = null
            collectedDisplay = null
            outstandingDisplay = null
            assessedDisplay = null
            openTuitionRequestsDisplay = null
            paymentHealth = null
        }

        val onlineUsersDisplay = if (canViewSysOps) data.livePresence.onlineTotal else null
        val activeRoomsDisplay = if (canViewRooms) {
            data.analytics.roomUtilization.activeRooms.takeIf { it > 0 } ?: data.rooms.count { it.isActive }
        } else {
            null
        }
        val totalRoomsDisplay = if (canViewRooms) {
            data.analytics.roomUtilization.totalRooms.takeIf { it > 0 } ?: data.rooms.size
        } else {
            null
        }
        val gateScansTodayDisplay = if (canGateScan) input.localGateScansToday else null

        val financeTarget = if (data.hasPermission(AdminPermission.MANAGE_TUITION_REQUESTS)) {
            PushDeepLinkTarget.AdminTuitionQueue()
        } else {
            PushDeepLinkTarget.AdminTool("transactions")
        }

        val metrics = buildList {
            if (canViewEnrollment && enrolledDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Enrolled",
                        value = formatCount(enrolledDisplay),
                        tone = WidgetTone.Primary,
                        target = if (data.hasPermission(AdminPermission.MANAGE_APPROVALS)) {
                            PushDeepLinkTarget.AdminInbox()
                        } else {
                            PushDeepLinkTarget.NotificationCenter()
                        },
                    ),
                )
            }
            if (canViewFinance && collectionRateDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Collected",
                        value = collectionRateDisplay,
                        tone = if (locked) WidgetTone.Neutral else WidgetTone.Success,
                        target = financeTarget,
                    ),
                )
            }
            if (canViewEnrollment && activeClassesDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Classes",
                        value = formatCount(activeClassesDisplay),
                        tone = WidgetTone.Neutral,
                        target = PushDeepLinkTarget.NotificationCenter(),
                    ),
                )
            }
            if (canViewSysOps && onlineUsersDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Online",
                        value = formatCount(onlineUsersDisplay),
                        tone = WidgetTone.Primary,
                        target = PushDeepLinkTarget.AdminTool("system_operations"),
                    ),
                )
            }
            if (canViewRooms && activeRoomsDisplay != null && totalRoomsDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Rooms",
                        value = "$activeRoomsDisplay/$totalRoomsDisplay",
                        tone = WidgetTone.Neutral,
                        target = PushDeepLinkTarget.AdminTool("rooms"),
                    ),
                )
            }
            if (canGateScan && gateScansTodayDisplay != null) {
                add(
                    WidgetMetric(
                        label = "Gate Scans",
                        value = formatCount(gateScansTodayDisplay),
                        tone = WidgetTone.Primary,
                        target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                    ),
                )
            }
        }.take(4)

        val rows = buildList {
            if (canViewEnrollment && enrolledDisplay != null) {
                val sub = buildString {
                    pendingApplicantsDisplay?.let { append("$it applicants") }
                    pendingDocumentsDisplay?.let {
                        if (isNotEmpty()) append(" · ")
                        append("$it docs")
                    }
                    activeHoldsDisplay?.let {
                        if (isNotEmpty()) append(" · ")
                        append("$it holds")
                    }
                }.ifBlank { "${data.activeFaculty} faculty · ${data.activeClasses} classes" }
                add(
                    WidgetListRow(
                        id = "sum_enroll",
                        title = "${formatCount(enrolledDisplay)} enrolled students",
                        subtitle = sub,
                        trailingBadge = if ((pendingApplicantsDisplay ?: 0) > 0) "${pendingApplicantsDisplay} pending" else "Active",
                        tone = WidgetTone.Primary,
                        target = if (data.hasPermission(AdminPermission.MANAGE_APPROVALS)) {
                            PushDeepLinkTarget.AdminInbox()
                        } else {
                            PushDeepLinkTarget.NotificationCenter()
                        },
                        accentIndex = size,
                        iconKey = "classes",
                    ),
                )
            }
            if (canViewFinance) {
                add(
                    WidgetListRow(
                        id = "sum_finance",
                        title = if (locked) "Tuition collection" else "Tuition · ${collectedDisplay ?: "—"} collected",
                        subtitle = if (locked) {
                            "Locked · Unlock in app"
                        } else {
                            "${outstandingDisplay ?: "—"} outstanding · ${openTuitionRequestsDisplay ?: 0} requests"
                        },
                        trailingBadge = collectionRateDisplay ?: "Locked",
                        tone = if (locked) WidgetTone.Neutral else WidgetTone.Success,
                        target = financeTarget,
                        progressFraction = collectionRatePercent?.let { it / 100f },
                        accentIndex = size,
                        iconKey = "finance",
                    ),
                )
            }
            if (canViewSysOps && onlineUsersDisplay != null) {
                add(
                    WidgetListRow(
                        id = "sum_sysops",
                        title = "$onlineUsersDisplay online right now",
                        subtitle = "${data.livePresence.onlineMobile} mobile · ${data.livePresence.onlineWeb} web",
                        trailingBadge = if (data.serverMetrics.failedJobs > 0) "${data.serverMetrics.failedJobs} failed" else "Healthy",
                        tone = if (data.serverMetrics.failedJobs > 0) WidgetTone.Error else WidgetTone.Success,
                        target = PushDeepLinkTarget.AdminTool("system_operations"),
                        accentIndex = size,
                        iconKey = "sysops",
                    ),
                )
            }
            if (canViewRooms && activeRoomsDisplay != null && totalRoomsDisplay != null) {
                val fillPct = data.analytics.roomUtilization.avgFillPercent
                add(
                    WidgetListRow(
                        id = "sum_rooms",
                        title = "$activeRoomsDisplay of $totalRoomsDisplay campus rooms active",
                        subtitle = if (fillPct > 0) "Average room fill $fillPct%" else "Campus room utilization",
                        trailingBadge = if (fillPct > 0) "$fillPct%" else "Rooms",
                        tone = WidgetTone.Neutral,
                        target = PushDeepLinkTarget.AdminTool("rooms"),
                        progressFraction = if (totalRoomsDisplay > 0) {
                            (activeRoomsDisplay.toFloat() / totalRoomsDisplay.toFloat()).coerceIn(0f, 1f)
                        } else {
                            null
                        },
                        accentIndex = size,
                        iconKey = "schedule",
                    ),
                )
            }
            if (canGateScan && gateScansTodayDisplay != null) {
                add(
                    WidgetListRow(
                        id = "sum_gate",
                        title = "$gateScansTodayDisplay gate scans today",
                        subtitle = "${data.offlineRoster.size} offline IDs cached",
                        trailingBadge = "Scan",
                        tone = WidgetTone.Primary,
                        target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                        accentIndex = size,
                        iconKey = "scanner",
                    ),
                )
            }
        }

        val statusLabel = when {
            data.termContext.maintenanceMode -> "Maintenance"
            canViewSysOps && data.serverMetrics.failedJobs > 0 -> "${data.serverMetrics.failedJobs} failed"
            locked -> "Privacy lock"
            else -> "Live pulse"
        }
        val statusTone = when {
            data.termContext.maintenanceMode -> WidgetTone.Warning
            canViewSysOps && data.serverMetrics.failedJobs > 0 -> WidgetTone.Error
            locked -> WidgetTone.Neutral
            else -> WidgetTone.Success
        }

        val primaryTarget = when {
            style == AdminCampusSummaryStyle.TuitionLedger && canViewFinance -> financeTarget
            canViewFinance && (openTuitionRequestsDisplay ?: 0) > 0 -> financeTarget
            data.hasPermission(AdminPermission.MANAGE_APPROVALS) -> PushDeepLinkTarget.AdminInbox()
            canViewSysOps -> PushDeepLinkTarget.AdminTool("system_operations")
            canGateScan -> PushDeepLinkTarget.AdminTool("gate_scanner")
            else -> PushDeepLinkTarget.NotificationCenter()
        }

        val footer = input.lastSyncedLabel?.takeIf { it.isNotBlank() }?.let { "Synced $it" }
            ?: data.term

        return AdminCampusSummaryWidgetModel(
            headerTitle = input.institutionName,
            deskTitle = deskTitle,
            termLabel = data.termContext.semesterLabel.ifBlank { data.term },
            style = style,
            statusLabel = statusLabel,
            statusTone = statusTone,
            canViewEnrollment = canViewEnrollment,
            canViewFinance = canViewFinance,
            canViewSysOps = canViewSysOps,
            canViewRooms = canViewRooms,
            canGateScan = canGateScan,
            enrolledDisplay = enrolledDisplay,
            activeClassesDisplay = activeClassesDisplay,
            activeFacultyDisplay = activeFacultyDisplay,
            pendingApplicantsDisplay = pendingApplicantsDisplay,
            pendingDocumentsDisplay = pendingDocumentsDisplay,
            activeHoldsDisplay = activeHoldsDisplay,
            collectionRatePercent = collectionRatePercent,
            collectionRateDisplay = collectionRateDisplay,
            collectedDisplay = collectedDisplay,
            outstandingDisplay = outstandingDisplay,
            assessedDisplay = assessedDisplay,
            openTuitionRequestsDisplay = openTuitionRequestsDisplay,
            paymentHealth = paymentHealth,
            onlineUsersDisplay = onlineUsersDisplay,
            activeRoomsDisplay = activeRoomsDisplay,
            totalRoomsDisplay = totalRoomsDisplay,
            gateScansTodayDisplay = gateScansTodayDisplay,
            metrics = metrics,
            rows = rows,
            primaryTarget = primaryTarget,
            footerLabel = footer,
            isPrivacyLocked = locked,
        )
    }

    // -------------------------------------------------------------------------
    // Formatting & Internal Helpers
    // -------------------------------------------------------------------------

    private fun formatExactMoney(amount: Double, currencySymbol: String): String {
        val sym = currencySymbol.trim().ifEmpty { "₱" }
        if (amount.isNaN() || amount.isInfinite()) return "${sym}0.00"
        val negative = amount < 0.0
        val totalCents = (abs(amount) * 100.0).roundToLong()
        val whole = totalCents / 100L
        val cents = (totalCents % 100L).toString().padStart(2, '0')
        val wholeStr = whole.toString()
        val grouped = buildString {
            wholeStr.forEachIndexed { idx, ch ->
                if (idx > 0 && (wholeStr.length - idx) % 3 == 0) append(',')
                append(ch)
            }
        }
        return if (negative) "-$sym$grouped.$cents" else "$sym$grouped.$cents"
    }

    private fun formatCompactMoney(amount: Double, currencySymbol: String = "₱"): String {
        val sym = currencySymbol.trim().ifEmpty { "₱" }
        if (amount.isNaN() || amount.isInfinite()) return "${sym}0"
        val absVal = abs(amount)
        val sign = if (amount < 0.0) "-" else ""
        return when {
            absVal >= 1_000_000.0 -> {
                val m = absVal / 1_000_000.0
                val formatted = formatDecimalPlaces(m, 2).trimEnd('0').trimEnd('.')
                "$sign$sym${formatted}M"
            }
            absVal >= 1_000.0 -> {
                val k = absVal / 1_000.0
                val formatted = formatDecimalPlaces(k, 1).trimEnd('0').trimEnd('.')
                "$sign$sym${formatted}K"
            }
            else -> "$sign$sym${round(absVal).toLong()}"
        }
    }

    private fun formatCount(value: Int): String {
        val str = value.toString()
        if (str.length <= 3) return str
        return buildString {
            str.forEachIndexed { idx, ch ->
                if (idx > 0 && (str.length - idx) % 3 == 0) append(',')
                append(ch)
            }
        }
    }

    private data class HeroSeven(
        val eyebrow: String,
        val title: String,
        val subtitle: String,
        val progress: Float?,
        val statVal: String,
        val statUnit: String,
        val target: PushDeepLinkTarget,
    )
}

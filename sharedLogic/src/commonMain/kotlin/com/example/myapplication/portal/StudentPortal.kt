package com.example.myapplication.portal

import kotlin.math.round

/** Teaching days used by the schedule views. */
enum class ClassDay(val short: String, val long: String) {
    Mon("Mon", "Monday"),
    Tue("Tue", "Tuesday"),
    Wed("Wed", "Wednesday"),
    Thu("Thu", "Thursday"),
    Fri("Fri", "Friday"),
    Sat("Sat", "Saturday"),
    Sun("Sun", "Sunday"),
}

data class ClassSession(
    val day: ClassDay,
    val start: String,
    val end: String,
    val room: String,
) {
    /** Minutes since midnight, so sessions sort 8:00 AM before 10:00 AM. */
    val startMinutes: Int get() = parseClockMinutes(start)
}

/**
 * Parses 12-hour ("8:00 AM", "1:30 PM", "12:00 PM") and 24-hour ("08:00", "14:30")
 * clock strings into minutes since midnight.
 */
fun parseClockMinutes(value: String): Int {
    val trimmed = value.trim()
    val clock = trimmed.substringBefore(' ')
    val meridiem = trimmed.substringAfter(' ', "").trim()
    val hours = clock.substringBefore(':').toIntOrNull() ?: 0
    val minutes = clock.substringAfter(':', "0").toIntOrNull() ?: 0
    val normalized = when {
        meridiem.equals("AM", ignoreCase = true) -> hours % 12
        meridiem.equals("PM", ignoreCase = true) -> (hours % 12) + 12
        else -> hours
    }
    return normalized * 60 + minutes
}

/** Minutes between two clock times, clamped to at least 30 minutes for display. */
fun sessionDurationMinutes(start: String, end: String): Int =
    (parseClockMinutes(end) - parseClockMinutes(start)).coerceAtLeast(30)

fun formatDecimalPlaces(value: Double, decimalPlaces: Int): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val places = decimalPlaces.coerceIn(0, 4)
    val factor = when (places) {
        0 -> 1.0
        1 -> 10.0
        2 -> 100.0
        3 -> 1000.0
        else -> 10000.0
    }
    val roundedLong = round(value * factor).toLong()
    val sign = if (roundedLong < 0L) "-" else ""
    val absVal = kotlin.math.abs(roundedLong)
    if (places == 0) return "$sign$absVal"
    val divisor = factor.toLong()
    val whole = absVal / divisor
    val frac = (absVal % divisor).toString().padStart(places, '0')
    return "$sign$whole.$frac"
}

data class GradingPolicyBand(
    val symbol: String = "",
    val label: String? = null,
    val min: Double? = null,
    val max: Double? = null,
    val outcome: String = "pass",
    val qualityPoints: Double? = null,
    val sortOrder: Int = 0,
)

data class GradingPolicyComponent(
    val key: String,
    val label: String,
    val weight: Double = 0.0,
    val required: Boolean = true,
    val sortOrder: Int = 0,
)

data class StudentGradingPolicy(
    val name: String = "Default Grading Policy",
    val inputType: String = "numeric",
    val numericMin: Double = 1.0,
    val numericMax: Double = 5.0,
    val direction: String = "lower_is_better",
    val decimalPlaces: Int = 2,
    val passingThreshold: Double? = null,
    val scaleLabel: String = "",
    val bands: List<GradingPolicyBand> = emptyList(),
    val components: List<GradingPolicyComponent> = emptyList(),
) {
    val isSymbolScale: Boolean
        get() = inputType.equals("symbol", ignoreCase = true)

    val isHigherBetter: Boolean
        get() = direction.equals("higher_is_better", ignoreCase = true)

    fun formatNumber(value: Double): String = formatDecimalPlaces(value, decimalPlaces)

    fun formatDisplayScale(): String {
        if (scaleLabel.isNotBlank()) return scaleLabel
        if (isSymbolScale) {
            val symbols = bands.sortedBy { it.sortOrder }.mapNotNull { it.symbol.takeIf(String::isNotBlank) }
            return if (symbols.isNotEmpty()) symbols.joinToString(" · ") else "Letter / Symbol"
        }
        return "${formatNumber(numericMin)}–${formatNumber(numericMax)}"
    }

    fun normalizedProgress(rawGrade: String?): Float? {
        val trimmed = rawGrade?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("null", ignoreCase = true) && it != "—"
        } ?: return null

        if (isSymbolScale) {
            val band = bands.firstOrNull { it.symbol.equals(trimmed, ignoreCase = true) }
                ?: return null
            val qps = bands.mapNotNull { it.qualityPoints }
            val qp = band.qualityPoints
            if (qp != null && qps.isNotEmpty()) {
                val minQp = qps.minOrNull() ?: 0.0
                val maxQp = qps.maxOrNull() ?: qp
                val span = maxQp - minQp
                return if (span > 0.0001) {
                    ((qp - minQp) / span).toFloat().coerceIn(0.05f, 1.0f)
                } else if (maxQp > 0.0) {
                    (qp / maxQp).toFloat().coerceIn(0.05f, 1.0f)
                } else if (band.outcome.equals("pass", ignoreCase = true)) {
                    0.8f
                } else {
                    0.2f
                }
            }
            return when {
                band.outcome.equals("fail", ignoreCase = true) -> 0.2f
                band.outcome.equals("pass", ignoreCase = true) -> {
                    val passBands = bands.filter { it.outcome.equals("pass", ignoreCase = true) }
                        .sortedBy { it.sortOrder }
                    val idx = passBands.indexOfFirst { it.symbol.equals(band.symbol, ignoreCase = true) }
                        .coerceAtLeast(0)
                    val n = passBands.size.coerceAtLeast(1)
                    (1.0f - (idx * (0.5f / n))).coerceIn(0.5f, 1.0f)
                }
                else -> 0.5f
            }
        }

        val num = trimmed.toDoubleOrNull() ?: return null
        val span = numericMax - numericMin
        if (span <= 0.0001) return 0.5f
        val frac = if (isHigherBetter) {
            (num - numericMin) / span
        } else {
            (numericMax - num) / span
        }
        return frac.toFloat().coerceIn(0f, 1f)
    }

    fun evaluateStanding(rawGrade: String?): String {
        val trimmed = rawGrade?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("null", ignoreCase = true) && it != "—"
        } ?: return "In progress"

        if (isSymbolScale) {
            val band = bands.firstOrNull { it.symbol.equals(trimmed, ignoreCase = true) }
                ?: return "In progress"
            return when (band.outcome.lowercase()) {
                "fail" -> "Academic watch"
                "incomplete" -> "In progress"
                "pass" -> {
                    val passBands = bands.filter { it.outcome.equals("pass", ignoreCase = true) }
                    val qp = band.qualityPoints
                    val passQps = passBands.mapNotNull { it.qualityPoints }
                    if (qp != null && passQps.size >= 2) {
                        val minQp = passQps.minOrNull() ?: qp
                        val maxQp = passQps.maxOrNull() ?: qp
                        val deansCutoff = maxQp - 0.40 * (maxQp - minQp)
                        if (qp >= deansCutoff - 0.0001) "Dean's list" else "Good standing"
                    } else {
                        val ordered = passBands.sortedBy { it.sortOrder }
                        val idx = ordered.indexOfFirst { it.symbol.equals(band.symbol, ignoreCase = true) }
                        if (idx == 0) "Dean's list" else "Good standing"
                    }
                }
                else -> "Good standing"
            }
        }

        val num = trimmed.toDoubleOrNull() ?: return "In progress"
        val span = (numericMax - numericMin).coerceAtLeast(0.0001)
        val passBands = bands.filter { it.outcome.equals("pass", ignoreCase = true) }
        val passingBound = if (isHigherBetter) {
            passBands.mapNotNull { it.min }.minOrNull() ?: passingThreshold ?: (numericMin + 0.75 * span)
        } else {
            passBands.mapNotNull { it.max }.maxOrNull() ?: passingThreshold ?: (numericMax - 0.50 * span)
        }

        val bandEpsilon = 1e-6
        val matchedBand = bands.firstOrNull { band ->
            val minOk = band.min == null || num >= band.min - bandEpsilon
            val maxOk = band.max == null || num <= band.max + bandEpsilon
            minOk && maxOk
        }

        if (matchedBand != null) {
            when (matchedBand.outcome.lowercase()) {
                "fail" -> return "Academic watch"
                "incomplete" -> return "In progress"
            }
        }

        val isPassing = if (matchedBand != null) {
            true
        } else if (isHigherBetter) {
            num >= passingBound - bandEpsilon
        } else {
            num <= passingBound + bandEpsilon
        }

        if (!isPassing) return "Academic watch"

        val deansThreshold = if (isHigherBetter) {
            numericMax - 0.40 * (numericMax - passingBound).coerceAtLeast(0.0)
        } else {
            numericMin + 0.40 * (passingBound - numericMin).coerceAtLeast(0.0)
        }

        return if (isHigherBetter) {
            if (num >= deansThreshold - bandEpsilon) "Dean's list" else "Good standing"
        } else {
            if (num <= deansThreshold + bandEpsilon) "Dean's list" else "Good standing"
        }
    }
}

data class Course(
    val code: String,
    val title: String,
    val units: Int,
    val instructor: String,
    val sessions: List<ClassSession>,
    val midtermRating: String,
    val finalRating: String,
    val finalGrade: String,
    val attendancePercent: Int,
    val excludedFromGwa: Boolean = false,
    val id: Long? = null,
    val gradeSymbol: String? = null,
    val gradeOutcome: String? = null,
    val gradeQualityPoints: Double? = null,
    val components: Map<String, String?> = emptyMap(),
    val remarks: String? = null,
)

data class Announcement(
    val source: String,
    val title: String,
    val body: String,
    val date: String,
)

data class FeeItem(val label: String, val amount: String)

data class PaymentAllocationItem(
    val label: String,
    val amount: String,
    val amountValue: Double = 0.0,
    val notes: String? = null,
)

data class StudentHoldItem(
    val id: Long = 0L,
    val office: String = "campus",
    val officeLabel: String = "Campus",
    val title: String,
    val reason: String = "",
    val severity: String = "warning",
    val blocksEnrollment: Boolean = false,
    val blocksGradeRelease: Boolean = false,
) {
    val isFinanceRelated: Boolean
        get() = office.equals("accounting", ignoreCase = true) ||
            office.equals("finance", ignoreCase = true) ||
            officeLabel.contains("finance", ignoreCase = true) ||
            officeLabel.contains("accounting", ignoreCase = true)

    val isBlocking: Boolean
        get() = severity.equals("blocking", ignoreCase = true) || blocksEnrollment || blocksGradeRelease
}

data class Payment(
    val date: String,
    val method: String,
    val reference: String,
    val amount: String,
    val transactionId: Long? = null,
    val description: String? = null,
    val status: String = "Posted",
    val originChannel: String? = null,
    val originLabel: String? = null,
    val cashierName: String? = null,
    val officialReceiptAvailable: Boolean = false,
    val officialReceiptDocumentNumber: String? = null,
    val allocations: List<PaymentAllocationItem> = emptyList(),
)

data class InstallmentItem(
    val label: String,
    val amount: String,
    val amountValue: Double = 0.0,
    val paid: Boolean = false,
    val paidAmount: Double = if (paid) amountValue else 0.0,
    val remainingAmount: Double = if (paid) 0.0 else amountValue,
    val isDownpayment: Boolean = false,
) {
    val isPartiallyPaid: Boolean
        get() = !paid && paidAmount > 0.009 && remainingAmount > 0.009
}

private fun formatPortalMoney(amount: Double, currencySymbol: String): String {
    val clamped = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount.coerceAtLeast(0.0)
    val cents = round(clamped * 100.0).toLong()
    val whole = cents / 100L
    val frac = (cents % 100L).toString().padStart(2, '0')
    val wholeStr = whole.toString()
    val grouped = buildString {
        wholeStr.forEachIndexed { idx, ch ->
            if (idx > 0 && (wholeStr.length - idx) % 3 == 0) append(',')
            append(ch)
        }
    }
    return "$currencySymbol$grouped.$frac"
}

data class BillingTerm(
    val id: String,
    val schoolYear: String,
    val semester: Int,
    val termLabel: String,
    val termFull: String,
    val isCurrent: Boolean = false,
    val status: String = "Partial",
    val currencySymbol: String = "₱",
    val tuitionTotal: Double = 0.0,
    val tuitionPaid: Double = 0.0,
    val tuitionBalanceAmount: Double = 0.0,
    val tuitionBalance: String = "₱0.00",
    val tuitionDue: String = "Up to date",
    val creditAmount: Double = 0.0,
    val creditFormatted: String? = null,
    val downpayment: Double = 0.0,
    val needsFinanceReview: Boolean = false,
    val gradeClearanceCleared: Boolean? = null,
    val gradeClearanceRemarks: String? = null,
    val discountPercent: Int = 0,
    val discountAmount: Double = 0.0,
    val discountName: String? = null,
    val assessmentAdjustment: Double = 0.0,
    val adjustmentNote: String? = null,
    val enrollmentId: Long? = null,
    val hasAssessmentPdf: Boolean = false,
    val fees: List<FeeItem> = emptyList(),
    val installments: List<InstallmentItem> = emptyList(),
    val payments: List<Payment> = emptyList(),
) {
    val isSettled: Boolean
        get() = tuitionBalanceAmount <= 0.009 || status.equals("Settled", ignoreCase = true) || status.equals("Paid", ignoreCase = true)

    val paidFraction: Float
        get() = if (tuitionTotal <= 0.0) {
            1f
        } else {
            (tuitionPaid / tuitionTotal).toFloat().coerceIn(0f, 1f)
        }

    /** Full payment milestones including Enrollment downpayment when present so figures reconcile to total tuition. */
    val milestoneSchedule: List<InstallmentItem>
        get() {
            val hasDownpaymentRow = installments.any {
                it.isDownpayment || it.label.contains("downpayment", ignoreCase = true)
            }
            if (downpayment <= 0.009 || hasDownpaymentRow) {
                return installments
            }
            val dpPaid = if (isSettled) downpayment else tuitionPaid.coerceIn(0.0, downpayment)
            val dpRem = if (isSettled) 0.0 else (downpayment - dpPaid).coerceAtLeast(0.0)
            val dpItem = InstallmentItem(
                label = "Enrollment downpayment",
                amount = formatPortalMoney(downpayment, currencySymbol),
                amountValue = downpayment,
                paid = isSettled || dpPaid + 0.009 >= downpayment,
                paidAmount = dpPaid,
                remainingAmount = dpRem,
                isDownpayment = true,
            )
            return listOf(dpItem) + installments
        }

    /** Next unpaid milestone (downpayment or installment) for actionable hero & quick-fill guidance. */
    val nextUnpaidMilestone: InstallmentItem?
        get() = if (isSettled) null else milestoneSchedule.firstOrNull { !it.paid }
}

enum class ChecklistSubjectStatus(val label: String) {
    Passed("Passed"),
    InProgress("In Progress"),
    Failed("Failed"),
    Dropped("Dropped"),
    Incomplete("Incomplete"),
    NotCompleted("Not Completed");

    val isPassed: Boolean get() = this == Passed

    companion object {
        fun fromKey(key: String?): ChecklistSubjectStatus = when (key?.trim()?.lowercase()) {
            "passed", "pass", "completed" -> Passed
            "in_progress", "in progress", "ongoing" -> InProgress
            "failed", "fail" -> Failed
            "dropped", "withdrawn" -> Dropped
            "incomplete", "inc" -> Incomplete
            else -> NotCompleted
        }
    }
}

data class ChecklistAttempt(
    val takeNumber: Int,
    val isPrimary: Boolean = false,
    val grade: String? = null,
    val equivalentGrade: String? = null,
    val status: ChecklistSubjectStatus = ChecklistSubjectStatus.InProgress,
    val classification: String = "internal",
    val remarks: String? = null,
    val schoolYear: String? = null,
    val semester: Int? = null,
    val schoolName: String? = null,
)

data class ChecklistSubject(
    val id: Int,
    val code: String,
    val title: String,
    val units: Int,
    val classification: String = "internal",
    val status: ChecklistSubjectStatus = ChecklistSubjectStatus.NotCompleted,
    val grade: String? = null,
    val equivalentGrade: String? = null,
    val remarks: String? = null,
    val schoolYear: String? = null,
    val semesterTaken: Int? = null,
    val schoolName: String? = null,
    val externalSubjectCode: String? = null,
    val externalSubjectTitle: String? = null,
    val retakeCount: Int = 0,
    val history: List<ChecklistAttempt> = emptyList(),
)

data class ChecklistSemesterGroup(
    val semester: Int,
    val label: String,
    val gwa: String? = null,
    val gradedSubjects: Int = 0,
    val totalSubjects: Int = 0,
    val gradedUnits: Int = 0,
    val totalUnits: Int = 0,
    val subjects: List<ChecklistSubject> = emptyList(),
)

data class ChecklistYearGroup(
    val year: Int,
    val label: String,
    val gwa: String? = null,
    val completedSubjects: Int = 0,
    val totalSubjects: Int = 0,
    val completedUnits: Int = 0,
    val totalUnits: Int = 0,
    val semesters: List<ChecklistSemesterGroup> = emptyList(),
)

data class ChecklistGradingMeta(
    val direction: String = "lower_is_better",
    val decimalPlaces: Int = 2,
    val numericMin: Double = 1.0,
    val numericMax: Double = 5.0,
    val scaleLabel: String = "1.00–5.00",
)

data class ChecklistSummary(
    val overallGwa: String? = null,
    val totalUnits: Int = 0,
    val completedUnits: Int = 0,
    val inProgressUnits: Int = 0,
    val failedUnits: Int = 0,
    val remainingUnits: Int = 0,
    val progressPercentage: Double = 0.0,
    val totalSubjects: Int = 0,
    val completedSubjects: Int = 0,
    val inProgressSubjects: Int = 0,
    val failedSubjects: Int = 0,
    val droppedSubjects: Int = 0,
    val notCompletedSubjects: Int = 0,
    val gradedSubjects: Int = 0,
    val gradedUnits: Int = 0,
)

data class StudentChecklistData(
    val grading: ChecklistGradingMeta = ChecklistGradingMeta(),
    val summary: ChecklistSummary = ChecklistSummary(),
    val years: List<ChecklistYearGroup> = emptyList(),
) {
    val isEmpty: Boolean get() = years.isEmpty()
    val progressFraction: Float
        get() = if (summary.totalUnits <= 0) {
            0f
        } else {
            (summary.completedUnits.toFloat() / summary.totalUnits.toFloat()).coerceIn(0f, 1f)
        }
}

enum class StudentEnrollmentState(val key: String) {
    Enrolled("enrolled"),
    InProgress("in_progress"),
    Eligible("eligible"),
    Blocked("blocked"),
    Closed("closed"),
    OnLeave("on_leave"),
    Graduated("graduated"),
    Former("former");

    companion object {
        fun fromKey(raw: String?): StudentEnrollmentState = when (raw?.trim()?.lowercase()) {
            "in_progress" -> InProgress
            "eligible" -> Eligible
            "blocked" -> Blocked
            "closed" -> Closed
            "on_leave" -> OnLeave
            "graduated" -> Graduated
            "former" -> Former
            else -> Enrolled
        }
    }
}

data class StudentAlumniProfile(
    val yearGraduated: Int? = null,
    val graduationSchoolYear: String? = null,
    val graduationSemester: Int? = null,
    val graduationTermLabel: String? = null,
    val employmentStatus: String? = null,
    val employmentStatusLabel: String? = null,
    val employerName: String? = null,
    val employmentDate: String? = null,
    val employedByInstitution: Boolean = false,
    val clearanceStatus: String? = null,
    val unpaidBalance: Double = 0.0,
    val unpaidBalanceFormatted: String? = null,
    val hasUnpaidBalance: Boolean = false,
    val hasActiveHolds: Boolean = false,
    val careerProfileComplete: Boolean = false,
) {
    val classLabel: String
        get() = yearGraduated?.let { "Class of $it" } ?: "Alumni"
}

data class CampusEventItem(
    val id: Long,
    val title: String,
    val description: String = "",
    val category: String = "Campus Event",
    val location: String = "Campus Grounds",
    val dateLabel: String = "Upcoming",
    val timeLabel: String = "",
    val requiresRsvp: Boolean = false,
    val rsvpStatus: String? = null,
    val isAttending: Boolean = false,
    val attendeesCount: Int = 0,
    val maxAttendees: Int? = null,
)

data class StudentEnrollmentStep(
    val key: String,
    val label: String,
    val completed: Boolean = false,
    val current: Boolean = false,
)

data class StudentEnrollmentJourney(
    val enrollmentId: Long,
    val status: String,
    val statusLabel: String,
    val currentStep: Int = 2,
    val totalSteps: Int = 4,
    val subjectsCount: Int = 0,
    val downpaymentRequired: Double = 0.0,
    val downpaymentPaid: Double = 0.0,
    val downpaymentRemaining: Double = 0.0,
    val downpaymentFormatted: String? = null,
    val submittedAt: String? = null,
    val submittedLabel: String = "Recently",
    val steps: List<StudentEnrollmentStep> = emptyList(),
)

data class StudentEnrollmentBlocker(
    val type: String,
    val office: String,
    val title: String,
    val detail: String,
    val actionTarget: String = "help",
    val actionLabel: String = "View",
    val blocking: Boolean = false,
    val amount: Double? = null,
)

data class StudentEnrollmentPeriod(
    val configured: Boolean = false,
    val isOpen: Boolean = true,
    val onlineEnrollmentEnabled: Boolean = false,
    val phase: String = "regular",
    val phaseLabel: String = "Registration",
    val isLate: Boolean = false,
    val opensAt: String? = null,
    val closesAt: String? = null,
    val daysRemaining: Int? = null,
    val summaryText: String = "",
    val webEnrollmentUrl: String? = null,
)

data class StudentLastTermSummary(
    val schoolYear: String,
    val semester: Int,
    val termShort: String,
    val termLabel: String,
    val subjectsCount: Int = 0,
    val units: Int = 0,
    val termGwa: String? = null,
    val gradedUnits: Int = 0,
)

data class StudentEnrollmentStatus(
    val state: StudentEnrollmentState = StudentEnrollmentState.Enrolled,
    val isEnrolledCurrentTerm: Boolean = true,
    val hasPastHistory: Boolean = false,
    val canSelfEnroll: Boolean = false,
    val studentStatus: String = "enrolled",
    val studentStatusLabel: String = "Enrolled",
    val headline: String = "",
    val message: String = "",
    val journey: StudentEnrollmentJourney? = null,
    val period: StudentEnrollmentPeriod = StudentEnrollmentPeriod(),
    val blockers: List<StudentEnrollmentBlocker> = emptyList(),
    val lastCompletedTerm: StudentLastTermSummary? = null,
    val alumniProfile: StudentAlumniProfile? = null,
    val digitalIdValid: Boolean = true,
    val digitalIdBadge: String = "Enrolled",
)

/**
 * Sample student term used until the app is connected to an institution's KoAkademy server.
 * Ratings follow the Philippine 1.00–5.00 scale, where lower is better.
 */
data class StudentPortalData(
    val term: String,
    val program: String,
    val yearLevel: String,
    val section: String,
    val today: ClassDay,
    val courses: List<Course>,
    val tuitionTotal: Double,
    val tuitionPaid: Double,
    val tuitionBalance: String,
    val tuitionDue: String,
    val fees: List<FeeItem>,
    val payments: List<Payment>,
    val announcements: List<Announcement>,
    val termWeek: Int = 12,
    val termWeeks: Int = 18,
    val schoolYear: String = "",
    val semester: Int = 1,
    val termStartDate: String? = null,
    val termEndDate: String? = null,
    val monthLabel: String = "October",
    val termShort: String = "First semester",
    val dayDates: Map<ClassDay, String> = mapOf(
        ClassDay.Mon to "26",
        ClassDay.Tue to "27",
        ClassDay.Wed to "28",
        ClassDay.Thu to "29",
        ClassDay.Fri to "30",
        ClassDay.Sat to "31",
    ),
    val holdNote: String? = null,
    val activeHolds: List<StudentHoldItem> = emptyList(),
    val checklist: StudentChecklistData = StudentChecklistData(),
    val billingTerms: List<BillingTerm> = emptyList(),
    val serverTermGwa: String? = null,
    val serverTermGradedUnits: Int? = null,
    val financeEnabled: Boolean = true,
    val currencySymbol: String = "₱",
    val creditAmount: Double = 0.0,
    val creditFormatted: String? = null,
    val downpayment: Double = 0.0,
    val needsFinanceReview: Boolean = false,
    val gradeClearanceCleared: Boolean? = null,
    val gradeClearanceRemarks: String? = null,
    val discountPercent: Int = 0,
    val discountAmount: Double = 0.0,
    val discountName: String? = null,
    val assessmentAdjustment: Double = 0.0,
    val adjustmentNote: String? = null,
    val enrollmentId: Long? = null,
    val hasAssessmentPdf: Boolean = false,
    val isEnrolledCurrentTerm: Boolean = true,
    val enrollmentStatus: StudentEnrollmentStatus = StudentEnrollmentStatus(),
    val alumni: StudentAlumniProfile? = null,
    val events: List<CampusEventItem> = emptyList(),
    val previousTermLabel: String? = null,
    val previousTermCourses: List<Course> = emptyList(),
    val termGwaIsHistorical: Boolean = false,
    val avatarUrl: String? = null,
    val gradingPolicy: StudentGradingPolicy? = null,
    val dueSoon: List<StudentDueSoonItem> = emptyList(),
) {
    val units: Int get() = courses.sumOf { it.units }
    val isGraduated: Boolean get() = enrollmentStatus.state == StudentEnrollmentState.Graduated
    val effectiveAlumniProfile: StudentAlumniProfile? get() = alumni ?: enrollmentStatus.alumniProfile

    /** All billing semesters (current + previous), synthesizing the active term when connected to older servers. */
    val effectiveBillingTerms: List<BillingTerm>
        get() = billingTerms.ifEmpty {
            val remaining = (tuitionTotal - tuitionPaid).coerceAtLeast(0.0)
            listOf(
                BillingTerm(
                    id = "current",
                    schoolYear = "",
                    semester = 1,
                    termLabel = termShort.ifBlank { "Current Term" },
                    termFull = term,
                    isCurrent = true,
                    status = if (remaining <= 0.009) "Settled" else "Partial",
                    currencySymbol = currencySymbol,
                    tuitionTotal = tuitionTotal,
                    tuitionPaid = tuitionPaid,
                    tuitionBalanceAmount = remaining,
                    tuitionBalance = tuitionBalance,
                    tuitionDue = tuitionDue,
                    creditAmount = creditAmount,
                    creditFormatted = creditFormatted,
                    downpayment = downpayment,
                    needsFinanceReview = needsFinanceReview,
                    gradeClearanceCleared = gradeClearanceCleared,
                    gradeClearanceRemarks = gradeClearanceRemarks,
                    discountPercent = discountPercent,
                    discountAmount = discountAmount,
                    discountName = discountName,
                    assessmentAdjustment = assessmentAdjustment,
                    adjustmentNote = adjustmentNote,
                    enrollmentId = enrollmentId,
                    hasAssessmentPdf = hasAssessmentPdf,
                    fees = fees,
                    installments = emptyList(),
                    payments = payments,
                ),
            )
        }
    val paidFraction: Float
        get() = if (tuitionTotal <= 0.0) {
            1f
        } else {
            (tuitionPaid / tuitionTotal).toFloat().coerceIn(0f, 1f)
        }

    /** True when the institution's grading policy uses higher-is-better numeric scores (e.g. 0–100% or 0.00–4.00 GPA). */
    val isHigherBetterGrading: Boolean
        get() {
            gradingPolicy?.let { return it.isHigherBetter }
            val meta = checklist.grading
            if (meta.direction.equals("higher_is_better", ignoreCase = true) &&
                (!checklist.isEmpty || meta.numericMax > 5.0 || meta.numericMin == 0.0)
            ) {
                return true
            }
            if (meta.direction.equals("lower_is_better", ignoreCase = true) && !checklist.isEmpty) {
                return false
            }
            val serverNumeric = serverTermGwa?.trim()?.toDoubleOrNull()
            if (serverNumeric != null && serverNumeric > 5.0) return true
            return courses.any { (it.finalGrade.trim().toDoubleOrNull() ?: 0.0) > 5.0 }
        }

    val gradingScaleLabel: String
        get() = when {
            gradingPolicy != null -> gradingPolicy.formatDisplayScale()
            !checklist.isEmpty && checklist.grading.scaleLabel.isNotBlank() -> checklist.grading.scaleLabel
            isHigherBetterGrading -> "0–100"
            else -> "1.00–5.00"
        }

    val activeDecimalPlaces: Int
        get() = (gradingPolicy?.decimalPlaces ?: checklist.grading.decimalPlaces).coerceIn(0, 4)

    val termGradedUnits: Int
        get() = serverTermGradedUnits ?: courses.sumOf { course ->
            if (!course.excludedFromGwa && course.units > 0 && course.finalGrade.trim().toDoubleOrNull() != null) {
                course.units
            } else {
                0
            }
        }

    /**
     * Weighted average of numerically graded non-excluded courses (`Sum(Grade × Units) / Sum(Graded Units)`),
     * preferring the server-computed policy-aware `serverTermGwa` when available.
     */
    val gpaOrNull: Double?
        get() {
            serverTermGwa?.trim()?.toDoubleOrNull()?.let { return it }
            var gradedUnits = 0
            var weighted = 0.0
            for (course in courses) {
                if (course.excludedFromGwa) continue
                val grade = course.finalGrade.trim().toDoubleOrNull() ?: continue
                if (course.units <= 0) continue
                gradedUnits += course.units
                weighted += course.units * grade
            }
            if (gradedUnits == 0) return null
            val places = activeDecimalPlaces
            val factor = when (places) {
                0 -> 1.0
                1 -> 10.0
                2 -> 100.0
                3 -> 1000.0
                else -> 10000.0
            }
            return round((weighted / gradedUnits) * factor) / factor
        }

    val gpa: Double get() = gpaOrNull ?: 0.0

    val formattedTermGwa: String?
        get() {
            val fromServer = serverTermGwa?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
            if (fromServer != null) return fromServer
            val avg = gpaOrNull ?: return null
            return formatDecimalPlaces(avg, activeDecimalPlaces)
        }

    val overallGwaOrNull: Double?
        get() = checklist.summary.overallGwa?.trim()?.toDoubleOrNull()

    val displayGwaOrNull: Double?
        get() = gpaOrNull ?: if (!isEnrolledCurrentTerm) overallGwaOrNull else null

    val isDisplayingOverallGwa: Boolean
        get() = gpaOrNull == null && !isEnrolledCurrentTerm && overallGwaOrNull != null

    val formattedDisplayGwa: String?
        get() = formattedTermGwa ?: if (!isEnrolledCurrentTerm) {
            checklist.summary.overallGwa
                ?.trim()
                ?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
        } else {
            null
        }

    private fun evaluateFallbackStanding(avg: Double): String {
        val meta = checklist.grading
        val min = if (!checklist.isEmpty || meta.numericMin != 1.0 || meta.numericMax != 5.0) meta.numericMin else if (isHigherBetterGrading) 0.0 else 1.0
        val max = if (!checklist.isEmpty || meta.numericMin != 1.0 || meta.numericMax != 5.0) meta.numericMax else if (isHigherBetterGrading) 100.0 else 5.0
        return StudentGradingPolicy(
            inputType = "numeric",
            numericMin = min,
            numericMax = max,
            direction = if (isHigherBetterGrading) "higher_is_better" else "lower_is_better",
            decimalPlaces = activeDecimalPlaces,
        ).evaluateStanding(avg.toString())
    }

    val displayAcademicStanding: String
        get() {
            val displayRaw = formattedDisplayGwa
            val avg = displayGwaOrNull
            if (displayRaw == null && avg == null) {
                return when {
                    isGraduated -> "Graduated"
                    !isEnrolledCurrentTerm -> "Archive"
                    else -> "In progress"
                }
            }
            gradingPolicy?.let { return it.evaluateStanding(displayRaw) }
            return if (avg != null) evaluateFallbackStanding(avg) else "In progress"
        }

    val academicStanding: String
        get() {
            val termRaw = formattedTermGwa
            val avg = gpaOrNull
            if (termRaw == null && avg == null) return "In progress"
            gradingPolicy?.let { return it.evaluateStanding(termRaw) }
            return if (avg != null) evaluateFallbackStanding(avg) else "In progress"
        }

    fun sessionsFor(day: ClassDay): List<Pair<Course, ClassSession>> =
        courses.flatMap { course ->
            course.sessions.filter { it.day == day }.map { course to it }
        }.sortedBy { it.second.startMinutes }
}

/** Fixed "today" so the preview reads consistently wherever it is opened. */
val SampleStudentPortal = StudentPortalData(
    term = "First Semester · A.Y. 2026–2027",
    program = "BS Computer Science",
    yearLevel = "2nd Year",
    section = "CS-2A",
    today = ClassDay.Thu,
    schoolYear = "2026-2027",
    semester = 1,
    courses = listOf(
        Course(
            code = "CS 201",
            title = "Data Structures",
            units = 3,
            instructor = "Prof. Marisol Cruz",
            sessions = listOf(
                ClassSession(ClassDay.Mon, "10:00 AM", "11:00 AM", "Room 304"),
                ClassSession(ClassDay.Wed, "10:00 AM", "11:00 AM", "Room 304"),
                ClassSession(ClassDay.Fri, "10:00 AM", "11:00 AM", "Room 304"),
            ),
            midtermRating = "1.75",
            finalRating = "1.50",
            finalGrade = "1.50",
            attendancePercent = 96,
            id = 1L,
        ),
        Course(
            code = "CS 210",
            title = "Object-Oriented Programming",
            units = 3,
            instructor = "Prof. Marisol Cruz",
            sessions = listOf(
                ClassSession(ClassDay.Mon, "1:00 PM", "2:30 PM", "Lab 2"),
                ClassSession(ClassDay.Wed, "1:00 PM", "2:30 PM", "Lab 2"),
            ),
            midtermRating = "1.50",
            finalRating = "1.25",
            finalGrade = "1.25",
            attendancePercent = 92,
            id = 2L,
        ),
        Course(
            code = "MATH 102",
            title = "Discrete Mathematics",
            units = 3,
            instructor = "Dr. Ramon Bautista",
            sessions = listOf(
                ClassSession(ClassDay.Tue, "8:00 AM", "9:30 AM", "Room 201"),
                ClassSession(ClassDay.Thu, "8:00 AM", "9:30 AM", "Room 201"),
            ),
            midtermRating = "2.00",
            finalRating = "1.75",
            finalGrade = "1.75",
            attendancePercent = 89,
            id = 3L,
        ),
        Course(
            code = "GE 105",
            title = "Ethics and Society",
            units = 3,
            instructor = "Dr. Liza Reyes",
            sessions = listOf(
                ClassSession(ClassDay.Tue, "10:00 AM", "11:30 AM", "Room 118"),
                ClassSession(ClassDay.Thu, "10:00 AM", "11:30 AM", "Room 118"),
            ),
            midtermRating = "1.50",
            finalRating = "1.50",
            finalGrade = "1.50",
            attendancePercent = 94,
            id = 4L,
        ),
        Course(
            code = "FIL 101",
            title = "Komunikasyon sa Akademikong Filipino",
            units = 3,
            instructor = "G. Noel Aquino",
            sessions = listOf(
                ClassSession(ClassDay.Wed, "3:00 PM", "4:00 PM", "Room 212"),
                ClassSession(ClassDay.Fri, "3:00 PM", "4:00 PM", "Room 212"),
            ),
            midtermRating = "1.75",
            finalRating = "1.75",
            finalGrade = "1.75",
            attendancePercent = 91,
            id = 5L,
        ),
        Course(
            code = "PE 102",
            title = "Physical Fitness",
            units = 2,
            instructor = "Coach Joel Dela Cruz",
            sessions = listOf(
                ClassSession(ClassDay.Fri, "4:00 PM", "5:00 PM", "Gymnasium"),
            ),
            midtermRating = "1.25",
            finalRating = "1.25",
            finalGrade = "1.25",
            attendancePercent = 98,
            id = 6L,
        ),
    ),
    tuitionTotal = 42_600.0,
    tuitionPaid = 30_150.0,
    tuitionBalance = "₱12,450.00",
    tuitionDue = "Due Nov 15",
    fees = listOf(
        FeeItem("Tuition (17 units)", "₱32,000.00"),
        FeeItem("Miscellaneous fees", "₱6,400.00"),
        FeeItem("Laboratory fees", "₱3,200.00"),
        FeeItem("Athletic and cultural fee", "₱1,000.00"),
    ),
    payments = listOf(
        Payment("Sep 30, 2026", "University cashier", "OR-2026-09114", "₱10,150.00"),
        Payment("Aug 12, 2026", "Bank transfer", "BT-884201", "₱20,000.00"),
    ),
    announcements = listOf(
        Announcement(
            source = "Office of the Registrar",
            title = "Second semester enrollment opens Nov 4",
            body = "Continuing students in CS-2A may enroll online from Nov 4 to Nov 8. Clear any " +
                "hold at the registrar before your slot is released.",
            date = "Oct 26",
        ),
        Announcement(
            source = "College of Computing",
            title = "Prelim grades are now posted",
            body = "Prelim ratings for all CS and MATH subjects have been released. Contact your " +
                "instructor within five days for corrections.",
            date = "Oct 22",
        ),
        Announcement(
            source = "University Library",
            title = "Library extends hours during finals",
            body = "The main library is open until 9:00 PM on weekdays from Oct 27 to Nov 14.",
            date = "Oct 20",
        ),
    ),
    holdNote = null,
    checklist = StudentChecklistData(
        grading = ChecklistGradingMeta(
            direction = "lower_is_better",
            decimalPlaces = 2,
            numericMin = 1.0,
            numericMax = 5.0,
            scaleLabel = "1.00–5.00",
        ),
        summary = ChecklistSummary(
            overallGwa = "1.61",
            totalUnits = 45,
            completedUnits = 20,
            inProgressUnits = 17,
            failedUnits = 0,
            remainingUnits = 8,
            progressPercentage = 44.4,
            totalSubjects = 16,
            completedSubjects = 7,
            inProgressSubjects = 6,
            failedSubjects = 0,
            droppedSubjects = 0,
            notCompletedSubjects = 3,
            gradedSubjects = 7,
            gradedUnits = 20,
        ),
        years = listOf(
            ChecklistYearGroup(
                year = 1,
                label = "1st Year",
                gwa = "1.61",
                completedSubjects = 7,
                totalSubjects = 7,
                completedUnits = 20,
                totalUnits = 20,
                semesters = listOf(
                    ChecklistSemesterGroup(
                        semester = 1,
                        label = "1st Semester",
                        gwa = "1.55",
                        gradedSubjects = 4,
                        totalSubjects = 4,
                        gradedUnits = 11,
                        totalUnits = 11,
                        subjects = listOf(
                            ChecklistSubject(
                                id = 101,
                                code = "CS 101",
                                title = "Introduction to Computing",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.25",
                                remarks = "Passed",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 1,
                            ),
                            ChecklistSubject(
                                id = 102,
                                code = "CS 102",
                                title = "Computer Programming 1",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.50",
                                remarks = "Passed",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 1,
                            ),
                            ChecklistSubject(
                                id = 103,
                                code = "MATH 101",
                                title = "Calculus 1",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "2.00",
                                remarks = "Passed on retake",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 2,
                                retakeCount = 1,
                                history = listOf(
                                    ChecklistAttempt(
                                        takeNumber = 2,
                                        isPrimary = true,
                                        grade = "2.00",
                                        status = ChecklistSubjectStatus.Passed,
                                        classification = "internal",
                                        remarks = "Passed on retake",
                                        schoolYear = "2025 - 2026",
                                        semester = 2,
                                    ),
                                    ChecklistAttempt(
                                        takeNumber = 1,
                                        isPrimary = false,
                                        grade = "5.00",
                                        status = ChecklistSubjectStatus.Failed,
                                        classification = "internal",
                                        remarks = "Retake required",
                                        schoolYear = "2025 - 2026",
                                        semester = 1,
                                    ),
                                ),
                            ),
                            ChecklistSubject(
                                id = 104,
                                code = "PE 101",
                                title = "Movement Enhancement",
                                units = 2,
                                classification = "credited",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.25",
                                remarks = "Credited from prior college",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 1,
                                schoolName = "Metro State University",
                                externalSubjectCode = "PATHFIT 1",
                                externalSubjectTitle = "Physical Activities Toward Health and Fitness 1",
                            ),
                        ),
                    ),
                    ChecklistSemesterGroup(
                        semester = 2,
                        label = "2nd Semester",
                        gwa = "1.67",
                        gradedSubjects = 3,
                        totalSubjects = 3,
                        gradedUnits = 9,
                        totalUnits = 9,
                        subjects = listOf(
                            ChecklistSubject(
                                id = 105,
                                code = "CS 103",
                                title = "Computer Programming 2",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.50",
                                remarks = "Passed",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 2,
                            ),
                            ChecklistSubject(
                                id = 106,
                                code = "GE 102",
                                title = "Purposive Communication",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.75",
                                remarks = "Passed",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 2,
                            ),
                            ChecklistSubject(
                                id = 107,
                                code = "GE 103",
                                title = "Readings in Philippine History",
                                units = 3,
                                classification = "internal",
                                status = ChecklistSubjectStatus.Passed,
                                grade = "1.75",
                                remarks = "Passed",
                                schoolYear = "2025 - 2026",
                                semesterTaken = 2,
                            ),
                        ),
                    ),
                ),
            ),
            ChecklistYearGroup(
                year = 2,
                label = "2nd Year",
                gwa = null,
                completedSubjects = 0,
                totalSubjects = 9,
                completedUnits = 0,
                totalUnits = 25,
                semesters = listOf(
                    ChecklistSemesterGroup(
                        semester = 1,
                        label = "1st Semester",
                        gwa = null,
                        gradedSubjects = 0,
                        totalSubjects = 6,
                        gradedUnits = 0,
                        totalUnits = 17,
                        subjects = listOf(
                            ChecklistSubject(201, "CS 201", "Data Structures", 3, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                            ChecklistSubject(202, "CS 210", "Object-Oriented Programming", 3, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                            ChecklistSubject(203, "MATH 102", "Discrete Mathematics", 3, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                            ChecklistSubject(204, "GE 105", "Ethics and Society", 3, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                            ChecklistSubject(205, "FIL 101", "Komunikasyon sa Akademikong Filipino", 3, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                            ChecklistSubject(206, "PE 102", "Physical Fitness", 2, status = ChecklistSubjectStatus.InProgress, schoolYear = "2026 - 2027", semesterTaken = 1),
                        ),
                    ),
                    ChecklistSemesterGroup(
                        semester = 2,
                        label = "2nd Semester",
                        gwa = null,
                        gradedSubjects = 0,
                        totalSubjects = 3,
                        gradedUnits = 0,
                        totalUnits = 8,
                        subjects = listOf(
                            ChecklistSubject(207, "CS 204", "Algorithms and Complexity", 3, status = ChecklistSubjectStatus.NotCompleted),
                            ChecklistSubject(208, "CS 205", "Database Management Systems", 3, status = ChecklistSubjectStatus.NotCompleted),
                            ChecklistSubject(209, "PE 103", "Individual & Dual Sports", 2, status = ChecklistSubjectStatus.NotCompleted),
                        ),
                    ),
                ),
            ),
        ),
    ),
    billingTerms = listOf(
        BillingTerm(
            id = "2026-2027-1",
            schoolYear = "2026–2027",
            semester = 1,
            termLabel = "1st Sem · 26–27",
            termFull = "First Semester · A.Y. 2026–2027",
            isCurrent = true,
            status = "Partial",
            tuitionTotal = 42_600.0,
            tuitionPaid = 30_150.0,
            tuitionBalanceAmount = 12_450.0,
            tuitionBalance = "₱12,450.00",
            tuitionDue = "Finals installment · Due Nov 15",
            downpayment = 10_000.0,
            fees = listOf(
                FeeItem("Tuition (17 units)", "₱32,000.00"),
                FeeItem("Miscellaneous fees", "₱6,400.00"),
                FeeItem("Laboratory fees", "₱3,200.00"),
                FeeItem("Athletic and cultural fee", "₱1,000.00"),
            ),
            installments = listOf(
                InstallmentItem("Prelim", "₱10,150.00", 10_150.0, paid = true, paidAmount = 10_150.0, remainingAmount = 0.0),
                InstallmentItem("Midterm", "₱10,000.00", 10_000.0, paid = true, paidAmount = 10_000.0, remainingAmount = 0.0),
                InstallmentItem("Finals", "₱12,450.00", 12_450.0, paid = false, paidAmount = 0.0, remainingAmount = 12_450.0),
            ),
            payments = listOf(
                Payment(
                    date = "Sep 30, 2026",
                    method = "University cashier",
                    reference = "OR-2026-09114",
                    amount = "₱10,150.00",
                    allocations = listOf(
                        PaymentAllocationItem("Prelim installment", "₱10,150.00", 10_150.0),
                    ),
                ),
                Payment(
                    date = "Aug 12, 2026",
                    method = "Bank transfer",
                    reference = "BT-884201",
                    amount = "₱20,000.00",
                    allocations = listOf(
                        PaymentAllocationItem("Enrollment downpayment", "₱10,000.00", 10_000.0),
                        PaymentAllocationItem("Midterm installment", "₱10,000.00", 10_000.0),
                    ),
                ),
            ),
        ),
        BillingTerm(
            id = "2025-2026-2",
            schoolYear = "2025–2026",
            semester = 2,
            termLabel = "2nd Sem · 25–26",
            termFull = "Second Semester · A.Y. 2025–2026",
            isCurrent = false,
            status = "Settled",
            tuitionTotal = 39_800.0,
            tuitionPaid = 39_800.0,
            tuitionBalanceAmount = 0.0,
            tuitionBalance = "₱0.00",
            tuitionDue = "Fully settled",
            downpayment = 10_000.0,
            gradeClearanceCleared = true,
            gradeClearanceRemarks = "Cleared for grade release",
            fees = listOf(
                FeeItem("Tuition (18 units)", "₱30,600.00"),
                FeeItem("Miscellaneous fees", "₱6,200.00"),
                FeeItem("Laboratory fees", "₱3,000.00"),
            ),
            installments = listOf(
                InstallmentItem("Prelim", "₱10,000.00", 10_000.0, paid = true),
                InstallmentItem("Midterm", "₱10,000.00", 10_000.0, paid = true),
                InstallmentItem("Finals", "₱9,800.00", 9_800.0, paid = true),
            ),
            payments = listOf(
                Payment("May 14, 2026", "Online transfer", "BT-741008", "₱9,800.00"),
                Payment("Mar 18, 2026", "University cashier", "OR-2026-04122", "₱15,000.00"),
                Payment("Jan 15, 2026", "Bank transfer", "BT-701294", "₱15,000.00"),
            ),
        ),
        BillingTerm(
            id = "2025-2026-1",
            schoolYear = "2025–2026",
            semester = 1,
            termLabel = "1st Sem · 25–26",
            termFull = "First Semester · A.Y. 2025–2026",
            isCurrent = false,
            status = "Settled",
            tuitionTotal = 38_400.0,
            tuitionPaid = 38_400.0,
            tuitionBalanceAmount = 0.0,
            tuitionBalance = "₱0.00",
            tuitionDue = "Fully settled",
            fees = listOf(
                FeeItem("Tuition (17 units)", "₱29,400.00"),
                FeeItem("Miscellaneous fees", "₱6,000.00"),
                FeeItem("Laboratory fees", "₱3,000.00"),
            ),
            installments = listOf(
                InstallmentItem("Prelim", "₱12,000.00", 12_000.0, paid = true),
                InstallmentItem("Midterm", "₱12,000.00", 12_000.0, paid = true),
                InstallmentItem("Finals", "₱14,400.00", 14_400.0, paid = true),
            ),
            payments = listOf(
                Payment("Dec 02, 2025", "University cashier", "OR-2025-11809", "₱18,400.00"),
                Payment("Aug 10, 2025", "Bank transfer", "BT-650112", "₱20,000.00"),
            ),
        ),
    ),
)

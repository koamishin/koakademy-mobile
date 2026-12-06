package com.example.myapplication

import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.BillingTerm
import com.example.myapplication.portal.ChecklistSubject
import com.example.myapplication.portal.ChecklistSubjectStatus
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.InstallmentItem
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.buildAttendanceCsv
import com.example.myapplication.ui.portal.buildBillingStatementPdfSpec
import com.example.myapplication.ui.portal.buildTermSoaPdfSpec
import com.example.myapplication.ui.portal.upcomingAssessmentFor
import com.example.myapplication.ui.portal.buildFacultyScheduleIcs
import com.example.myapplication.ui.portal.buildGradeSlipPdfSpec
import com.example.myapplication.ui.portal.buildReceiptPdfSpec
import com.example.myapplication.ui.portal.buildStudentScheduleIcs
import com.example.myapplication.ui.portal.buildWeeklyRRule
import com.example.myapplication.ui.portal.computeDayMinutes
import com.example.myapplication.ui.portal.deriveInstitutionalEmail
import com.example.myapplication.ui.portal.encodeCode128B
import com.example.myapplication.ui.portal.formatDurationShort
import com.example.myapplication.ui.portal.formatMeetingDays
import com.example.myapplication.ui.portal.nextActiveDay
import com.example.myapplication.ui.student.GradeTrend
import com.example.myapplication.ui.student.academicStandingFor
import com.example.myapplication.ui.student.buildBillingSummaryText
import com.example.myapplication.ui.student.buildGradeSummaryText
import com.example.myapplication.ui.student.buildReceiptShareText
import com.example.myapplication.ui.student.computeGradeTrend
import com.example.myapplication.ui.student.computeSimulatedGpa
import com.example.myapplication.ui.student.formatGradeDelta
import com.example.myapplication.ui.student.hasMeaningfulChecklistDetails
import com.example.myapplication.ui.student.matchesChecklistFilter
import com.example.myapplication.ui.student.parsePesoAmount
import com.example.myapplication.ui.student.stepRating
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharedUICommonTest {

    @Test
    fun preferencesDefaultToKoAkademyTheme() {
        val prefs = InMemoryAppPreferences()
        assertFalse(prefs.hasCompletedOnboarding)
        assertNull(prefs.signedInAccount)
        assertTrue(prefs.notifyClasses)
        assertFalse(prefs.biometricLockEnabled)
    }

    @Test
    fun scheduleHelpersFormatPatternsDurationsAndNextActiveDay() {
        val courses = SampleStudentPortal.courses
        assertEquals("MWF", formatMeetingDays(courses.first { it.code == "CS 201" }.sessions))
        assertEquals("MW", formatMeetingDays(courses.first { it.code == "CS 210" }.sessions))
        assertEquals("TTh", formatMeetingDays(courses.first { it.code == "MATH 102" }.sessions))
        assertEquals("Fri", formatMeetingDays(courses.first { it.code == "PE 102" }.sessions))
        assertEquals("TBA", formatMeetingDays(emptyList()))

        val thursdayMinutes = computeDayMinutes(SampleStudentPortal.sessionsFor(ClassDay.Thu).map { it.second })
        assertEquals(180, thursdayMinutes)
        assertEquals("3h", formatDurationShort(thursdayMinutes))
        assertEquals("1h 30m", formatDurationShort(90))
        assertEquals("30m", formatDurationShort(30))

        val nextAfterSat = nextActiveDay(ClassDay.Sat) { day ->
            SampleStudentPortal.sessionsFor(day).isNotEmpty()
        }
        assertEquals(ClassDay.Mon, nextAfterSat)
    }

    @Test
    fun portalSessionStateTracksFacultyRollCallGradingAndDeadlines() {
        val state = PortalSessionState()
        val section = SampleFacultyPortal.sections.first()
        val student = section.roster.first()

        assertEquals("Unmarked", state.attendanceFor(section.code, student.id))
        state.cycleAttendance(section.code, student.id)
        assertEquals("Present", state.attendanceFor(section.code, student.id))
        state.cycleAttendance(section.code, student.id)
        assertEquals("Late", state.attendanceFor(section.code, student.id))
        state.cycleAttendance(section.code, student.id)
        assertEquals("Absent", state.attendanceFor(section.code, student.id))
        state.cycleAttendance(section.code, student.id)
        assertEquals("Present", state.attendanceFor(section.code, student.id))

        state.markAllPresent(section)
        assertTrue(section.roster.all { state.attendanceFor(section.code, it.id) == "Present" })

        val baselinePending = SampleFacultyPortal.pendingGrading
        val item = SampleFacultyPortal.gradingQueue.first { it.status == GradingStatus.Awaiting }
        state.updateGrade(item, GradingStatus.Returned, "Rated 1.25")
        val updated = state.applyTo(SampleFacultyPortal)
        assertEquals(baselinePending - 1, updated.pendingGrading)

        val deadline = SampleFacultyPortal.deadlines.first().label
        assertFalse(deadline in state.completedDeadlines)
        state.toggleDeadline(deadline)
        assertTrue(deadline in state.completedDeadlines)

        assertFalse(student.id in state.contactedStudents)
        state.toggleStudentContacted(student.id)
        assertTrue(student.id in state.contactedStudents)
    }

    @Test
    fun gradesHelpersComputeTrendsSimulationsAndShareText() {
        assertEquals(GradeTrend.Improved, computeGradeTrend("1.75", "1.50"))
        assertEquals(GradeTrend.Steady, computeGradeTrend("1.50", "1.50"))
        assertEquals(GradeTrend.Declined, computeGradeTrend("1.50", "2.00"))
        assertEquals(GradeTrend.Pending, computeGradeTrend("1.50", "INC"))

        assertEquals("↑ 0.25", formatGradeDelta("1.75", "1.50"))
        assertEquals("↓ 0.50", formatGradeDelta("1.50", "2.00"))
        assertNull(formatGradeDelta("1.50", "1.50"))

        assertEquals(1.25, stepRating(1.50, -1))
        assertEquals(1.75, stepRating(1.50, +1))
        assertEquals(1.00, stepRating(1.00, -1))
        assertEquals(5.00, stepRating(5.00, +1))

        val baseline = computeSimulatedGpa(SampleStudentPortal.courses, emptyMap())
        assertEquals(SampleStudentPortal.gpa, baseline)

        val allOnes = SampleStudentPortal.courses.associate { it.code to 1.00 }
        assertEquals(1.00, computeSimulatedGpa(SampleStudentPortal.courses, allOnes))
        assertEquals("Dean's list", academicStandingFor(1.51))
        assertEquals("Good standing", academicStandingFor(2.25))
        assertEquals("Academic watch", academicStandingFor(3.50))
        assertEquals("In progress", academicStandingFor(null))

        // Percentage (0-100, higher_is_better) scale checks
        assertEquals(GradeTrend.Improved, computeGradeTrend("85.00", "91.50", higherIsBetter = true))
        assertEquals(GradeTrend.Declined, computeGradeTrend("91.50", "85.00", higherIsBetter = true))
        assertEquals(GradeTrend.Steady, computeGradeTrend("88.00", "88.00", higherIsBetter = true))
        assertEquals("↑ 6.50", formatGradeDelta("85.00", "91.50", higherIsBetter = true))
        assertEquals("↓ 6.50", formatGradeDelta("91.50", "85.00", higherIsBetter = true))
        assertEquals(91.0, stepRating(90.0, -1, higherIsBetter = true))
        assertEquals(89.0, stepRating(90.0, +1, higherIsBetter = true))
        assertEquals("Dean's list", academicStandingFor(92.50, higherIsBetter = true))
        assertEquals("Good standing", academicStandingFor(82.00, higherIsBetter = true))
        assertEquals("Academic watch", academicStandingFor(71.50, higherIsBetter = true))

        // Excluded courses must not affect simulated GWA
        val withExcluded = SampleStudentPortal.courses + SampleStudentPortal.courses.first().copy(
            code = "NSTP 1",
            units = 3,
            finalGrade = "5.00",
            excludedFromGwa = true,
        )
        assertEquals(SampleStudentPortal.gpa, computeSimulatedGpa(withExcluded, emptyMap()))

        val account = PortalDirectory.resolve("2024-00123")
        val gradeSlip = buildGradeSummaryText(account, SampleStudentPortal)
        assertTrue(account.id in gradeSlip)
        assertTrue("CS 201" in gradeSlip)
        assertTrue("1.51" in gradeSlip)
    }

    @Test
    fun financeHelpersParsePesosAndFormatReceipts() {
        assertEquals(32_000.0, parsePesoAmount("₱32,000.00"))
        assertEquals(1_000.0, parsePesoAmount("₱1,000.00"))
        assertEquals(0.0, parsePesoAmount("Waived"))

        val account = PortalDirectory.resolve("2024-00123")
        val statement = buildBillingSummaryText(account, SampleStudentPortal)
        assertTrue(account.id in statement)
        assertTrue(SampleStudentPortal.tuitionBalance in statement)

        val payment = SampleStudentPortal.payments.first()
        val receipt = buildReceiptShareText(account, payment, SampleStudentPortal.term)
        assertTrue(payment.reference in receipt)
        assertTrue(payment.amount in receipt)
        assertTrue(account.id in receipt)
    }

    @Test
    fun nativeFeatureHelpersBuildEmailIcsPdfAndBarcode() {
        assertEquals("m.cruz@school.edu", deriveInstitutionalEmail("Prof. Marisol Cruz"))
        assertEquals("r.bautista@school.edu", deriveInstitutionalEmail("Dr. Ramon Bautista"))
        assertEquals("ada.santos@school.edu", deriveInstitutionalEmail("Ada Santos"))
        assertEquals("k.pena@school.edu", deriveInstitutionalEmail("Kim Dela Peña"))

        val rrule = buildWeeklyRRule(listOf(ClassDay.Fri, ClassDay.Mon, ClassDay.Wed, ClassDay.Mon))
        assertEquals("FREQ=WEEKLY;BYDAY=MO,WE,FR", rrule)

        val studentIcs = buildStudentScheduleIcs(SampleStudentPortal)
        assertTrue("BEGIN:VCALENDAR" in studentIcs)
        assertTrue("RRULE:FREQ=WEEKLY;BYDAY=MO,WE,FR;COUNT=48" in studentIcs)
        assertTrue("END:VCALENDAR" in studentIcs)

        val facultyIcs = buildFacultyScheduleIcs(SampleFacultyPortal)
        assertTrue("BEGIN:VCALENDAR" in facultyIcs)
        assertTrue("CS 201" in facultyIcs)

        val bars = encodeCode128B("2024-00123")
        // 1 Start B + 10 chars + 1 checksum (11 modules each) + 13-module Stop = 12 * 11 + 13 = 145
        assertEquals(145, bars.size)
        assertTrue(bars.first())
        assertTrue(bars.last())

        val account = PortalDirectory.resolve("2024-00123")
        val gradePdf = buildGradeSlipPdfSpec(account, SampleStudentPortal)
        assertEquals(SampleStudentPortal.courses.size, gradePdf.rows.size)
        assertTrue("1.51" in gradePdf.highlightValue)

        val billingPdf = buildBillingStatementPdfSpec(account, SampleStudentPortal)
        assertEquals(SampleStudentPortal.tuitionBalance, billingPdf.highlightValue)

        val payment = SampleStudentPortal.payments.first()
        val receiptPdf = buildReceiptPdfSpec(account, payment, SampleStudentPortal.term)
        assertTrue(payment.reference in receiptPdf.fileName)
    }

    @Test
    fun portalUxHelpersExportCsvCountdownsRepliesAndDynamicTheme() {
        assertEquals(6, AppTheme.entries.size)
        assertTrue(AppTheme.Dynamic in AppTheme.entries)

        val cs201Assessment = upcomingAssessmentFor("CS 201")
        assertEquals("Tree Traversal Lab", cs201Assessment.title)
        assertEquals("Next week", upcomingAssessmentFor("UNKNOWN").dueLabel)

        val state = PortalSessionState()
        val section = SampleFacultyPortal.sections.first()
        val firstStudent = section.roster.first()
        state.cycleAttendance(section.code, firstStudent.id)
        val csv = buildAttendanceCsv(section) { id -> state.attendanceFor(section.code, id) }
        assertTrue("Section,Student ID,Name,Session Status" in csv)
        assertTrue("${firstStudent.id},\"${firstStudent.name}\",Present" in csv || "${firstStudent.id},${firstStudent.name},Present" in csv)

        val msg = SampleFacultyPortal.messages.first { it.unread }
        state.addReply(msg.subject, "Office hours today 2:00 PM")
        assertEquals(listOf("Office hours today 2:00 PM"), state.sentReplies[msg.subject])
        assertFalse(state.isUnread(msg.subject, msg.unread))
    }

    @Test
    fun studentChecklistModelsAndFiltersClassifyFinishedInProgressAndRemainingSubjects() {
        val checklist = SampleStudentPortal.checklist
        assertFalse(checklist.isEmpty)
        assertEquals(2, checklist.years.size)
        assertEquals(7, checklist.summary.completedSubjects)
        assertEquals(6, checklist.summary.inProgressSubjects)
        assertEquals(3, checklist.summary.notCompletedSubjects)
        assertEquals(20, checklist.summary.completedUnits)
        assertEquals(45, checklist.summary.totalUnits)

        val passedSubject = ChecklistSubject(1, "CS 101", "Intro", 3, status = ChecklistSubjectStatus.Passed, grade = "1.25")
        val ongoingSubject = ChecklistSubject(2, "CS 201", "DS", 3, status = ChecklistSubjectStatus.InProgress)
        val failedSubject = ChecklistSubject(3, "MATH 101", "Calc", 3, status = ChecklistSubjectStatus.Failed, grade = "5.00")
        val pendingSubject = ChecklistSubject(4, "CS 204", "Algo", 3, status = ChecklistSubjectStatus.NotCompleted)

        assertTrue(matchesChecklistFilter(passedSubject, "Finished"))
        assertFalse(matchesChecklistFilter(ongoingSubject, "Finished"))
        assertTrue(matchesChecklistFilter(ongoingSubject, "In Progress"))
        assertTrue(matchesChecklistFilter(failedSubject, "Remaining"))
        assertTrue(matchesChecklistFilter(pendingSubject, "Remaining"))
        assertFalse(matchesChecklistFilter(passedSubject, "Remaining"))

        assertEquals(ChecklistSubjectStatus.Passed, ChecklistSubjectStatus.fromKey("completed"))
        assertEquals(ChecklistSubjectStatus.InProgress, ChecklistSubjectStatus.fromKey("in_progress"))
        assertEquals(ChecklistSubjectStatus.Dropped, ChecklistSubjectStatus.fromKey("withdrawn"))
        assertEquals(ChecklistSubjectStatus.NotCompleted, ChecklistSubjectStatus.fromKey("unknown"))

        val plainPassed = ChecklistSubject(5, "CS 101", "Intro", 3, status = ChecklistSubjectStatus.Passed, grade = "1.25", remarks = "Passed")
        val credited = ChecklistSubject(6, "PE 101", "PE", 2, classification = "credited", status = ChecklistSubjectStatus.Passed, grade = "1.25", schoolName = "Metro State")
        assertFalse(hasMeaningfulChecklistDetails(plainPassed))
        assertTrue(hasMeaningfulChecklistDetails(credited))
    }

    @Test
    fun studentFinanceBillingTermsAndSoaPdfCoverCurrentAndPreviousSemesters() {
        val terms = SampleStudentPortal.effectiveBillingTerms
        assertEquals(3, terms.size)
        assertTrue(terms[0].isCurrent)
        assertFalse(terms[0].isSettled)
        assertTrue(terms[1].isSettled)
        assertEquals("₱0.00", terms[1].tuitionBalance)

        val account = PortalDirectory.resolve("2024-00123")
        val pastSoa = buildTermSoaPdfSpec(account, SampleStudentPortal, terms[1])
        assertTrue("2025-2026-2" in pastSoa.fileName)
        assertEquals("STATEMENT OF ACCOUNT (SOA)", pastSoa.eyebrow)
        assertEquals("₱0.00", pastSoa.highlightValue)
        assertTrue(pastSoa.rows.isNotEmpty())
    }

    @Test
    fun billingTermMilestoneScheduleIncludesDownpaymentAndPartialProgress() {
        val sampleCurrent = SampleStudentPortal.effectiveBillingTerms.first()
        val sampleSchedule = sampleCurrent.milestoneSchedule
        assertEquals(4, sampleSchedule.size)
        assertEquals("Enrollment downpayment", sampleSchedule.first().label)
        assertTrue(sampleSchedule.first().isDownpayment)
        assertTrue(sampleSchedule.first().paid)
        assertEquals(42_600.0, sampleSchedule.sumOf { it.amountValue })
        assertEquals("Finals", sampleCurrent.nextUnpaidMilestone?.label)
        assertEquals(12_450.0, sampleCurrent.nextUnpaidMilestone?.remainingAmount)

        // Settled term has no next unpaid milestone
        val settledTerm = SampleStudentPortal.effectiveBillingTerms[1]
        assertNull(settledTerm.nextUnpaidMilestone)
        assertTrue(settledTerm.milestoneSchedule.all { it.paid })

        // Partial installment progress and partially-paid downpayment
        val partialTerm = BillingTerm(
            id = "partial-1",
            schoolYear = "2026-2027",
            semester = 1,
            termLabel = "1st Sem · 2026-2027",
            termFull = "First Semester · A.Y. 2026-2027",
            tuitionTotal = 29_500.0,
            tuitionPaid = 18_500.0,
            tuitionBalanceAmount = 11_000.0,
            tuitionBalance = "₱11,000.00",
            downpayment = 10_000.0,
            installments = listOf(
                InstallmentItem("Prelim", "₱6,500.00", 6_500.0, paid = true, paidAmount = 6_500.0, remainingAmount = 0.0),
                InstallmentItem("Midterm", "₱6,500.00", 6_500.0, paid = false, paidAmount = 2_000.0, remainingAmount = 4_500.0),
                InstallmentItem("Finals", "₱6,500.00", 6_500.0, paid = false, paidAmount = 0.0, remainingAmount = 6_500.0),
            ),
        )
        assertEquals(4, partialTerm.milestoneSchedule.size)
        val next = partialTerm.nextUnpaidMilestone
        assertEquals("Midterm", next?.label)
        assertTrue(next?.isPartiallyPaid == true)
        assertEquals(2_000.0, next?.paidAmount)
        assertEquals(4_500.0, next?.remainingAmount)
    }
}

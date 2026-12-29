package com.example.myapplication.widget

import com.example.myapplication.portal.AdminEnrollmentFunnel
import com.example.myapplication.portal.AdminFinanceSummary
import com.example.myapplication.portal.AdminPaymentHealth
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.BillingTerm
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.FeeItem
import com.example.myapplication.portal.InstallmentItem
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentHoldItem
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.KoCapabilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExpressiveWidgetProjectorTest {

    private val studentAccount = PortalAccount("2024-00123", "Ada Santos", PortalRole.Student, "BSCS")
    private val facultyAccount = PortalAccount("F-2019-004", "Marisol Cruz", PortalRole.Faculty, "CS Dept")
    private val adminAccount = PortalAccount("A-2024-001", "Elena Reyes", PortalRole.Admin, "Registrar")

    // -------------------------------------------------------------------------
    // R1 — Student Current Semester Tuition Fee Widget
    // -------------------------------------------------------------------------

    @Test
    fun studentTuitionProjectsAllThreeStylesFromSamplePortal() {
        StudentTuitionWidgetStyle.entries.forEach { style ->
            assertEquals(style, StudentTuitionWidgetStyle.fromKey(style.key))
            val input = WidgetInputSnapshot(
                institutionName = "KoAkademy",
                institutionShortCode = "K",
                account = studentAccount,
                isLiveSession = false,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES,
                studentData = SampleStudentPortal,
            )
            val model = ExpressiveWidgetProjector.projectStudentTuition(input, style)
            assertEquals(style, model.style)
            assertFalse(model.isUnavailableForRole)
            assertFalse(model.isSyncPending)
            assertFalse(model.isFinanceDisabled)
            assertFalse(model.isNoAssessment)
            assertFalse(model.isPrivacyLocked)
            assertFalse(model.isSettled)
            assertEquals("₱12,450.00", model.balanceDisplay)
            assertEquals("₱30,150.00", model.paidDisplay)
            assertEquals("₱42,600.00", model.totalDisplay)
            assertEquals("Finals installment · Due Nov 15", model.dueDisplay)
            assertEquals(71, model.paidPercent)
            assertEquals("71%", model.gaugeCenterText)
            assertEquals(4, model.feeRows.size)
            assertEquals(4, model.milestones.size)
            assertEquals("Due", model.statusLabel)
            assertEquals(PushDeepLinkTarget.StudentFinance(), model.primaryTarget)
            assertEquals(PushDeepLinkTarget.StudentFinance(openRequestsTab = true), model.requestsTarget)
        }
        assertEquals(StudentTuitionWidgetStyle.Minimalism, StudentTuitionWidgetStyle.fromKey("unknown"))
    }

    @Test
    fun studentTuitionSelectsCurrentBillingTermAndRespectsLiveTotalsFallbackWithoutFakeDates() {
        val previousTerm = BillingTerm(
            id = "2025-2",
            schoolYear = "2025-2026",
            semester = 2,
            termLabel = "2nd Sem 25-26",
            termFull = "Second Semester · A.Y. 2025–2026",
            isCurrent = false,
            status = "Settled",
            tuitionTotal = 38_000.0,
            tuitionPaid = 38_000.0,
            tuitionBalanceAmount = 0.0,
            tuitionBalance = "$0.00",
        )
        val currentLiveTerm = BillingTerm(
            id = "2026-1",
            schoolYear = "2026-2027",
            semester = 1,
            termLabel = "1st Sem 26-27",
            termFull = "First Semester · A.Y. 2026–2027",
            isCurrent = true,
            status = "Partial",
            currencySymbol = "$",
            tuitionTotal = 2_000.0,
            tuitionPaid = 1_000.0,
            tuitionBalanceAmount = 800.0,
            tuitionBalance = "$800.00",
            tuitionDue = "Due Dec 1",
            discountAmount = 200.0,
            discountName = "Academic Scholar",
            fees = emptyList(),
            installments = emptyList(),
        )
        val liveInput = WidgetInputSnapshot(
            institutionName = "Pacific Tech",
            institutionShortCode = "PT",
            account = studentAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            capabilities = DEFAULT_CAPABILITIES,
            studentData = SampleStudentPortal.copy(
                billingTerms = listOf(previousTerm, currentLiveTerm),
                fees = emptyList(),
            ),
        )

        val model = ExpressiveWidgetProjector.projectStudentTuition(liveInput, StudentTuitionWidgetStyle.Detailed)
        assertEquals("1st Sem 26-27", model.termLabel)
        assertEquals("$800.00", model.balanceDisplay)
        assertEquals("$2,000.00", model.totalDisplay)
        assertEquals("$1,000.00", model.paidDisplay)
        assertEquals("$200.00", model.discountDisplay)
        // Clean live fee fallback derives from live totals only.
        assertEquals(3, model.feeRows.size)
        assertEquals("Assessed Tuition & Fees", model.feeRows[0].label)
        assertEquals("$2,000.00", model.feeRows[0].amount)
        assertEquals("Academic Scholar", model.feeRows[2].label)
        // Live session with empty installments must NOT fabricate Prelim/Midterm/Finals dates.
        assertEquals(1, model.milestones.size)
        assertEquals("Remaining Balance", model.milestones.first().label)
        assertEquals("$800.00", model.milestones.first().amount)
        assertTrue(model.milestones.first().isPartiallyPaid)
    }

    @Test
    fun studentTuitionGuardsRoleSyncPendingFinanceDisabledAndNoAssessment() {
        // Role guard
        val wrongRole = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot("Ko", "K", facultyAccount, isLiveSession = false, biometricLockEnabled = false),
        )
        assertTrue(wrongRole.isUnavailableForRole)

        // Live session without cache -> sync pending, never demo data
        val syncPending = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot("Ko", "K", studentAccount, isLiveSession = true, biometricLockEnabled = false, studentData = null),
        )
        assertTrue(syncPending.isSyncPending)
        assertFalse(syncPending.balanceDisplay.contains("12,450"))
        assertTrue(syncPending.feeRows.isEmpty())

        // Finance disabled (flag or capability)
        val flagDisabled = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES,
                studentData = SampleStudentPortal.copy(financeEnabled = false),
            ),
        )
        assertTrue(flagDisabled.isFinanceDisabled)
        assertEquals(PushDeepLinkTarget.StudentSchedule, flagDisabled.primaryTarget)

        val capDisabled = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES - KoCapabilities.STUDENT_FINANCE,
                studentData = SampleStudentPortal,
            ),
        )
        assertTrue(capDisabled.isFinanceDisabled)

        // Unenrolled or zero-assessment -> "No assessment", 0% ring, NOT "Settled" / "100% PAID"
        val unenrolled = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES,
                studentData = SampleStudentPortal.copy(isEnrolledCurrentTerm = false),
            ),
            StudentTuitionWidgetStyle.Visualizing,
        )
        assertTrue(unenrolled.isNoAssessment)
        assertFalse(unenrolled.isSettled)
        assertEquals("No assessment", unenrolled.balanceDisplay)
        assertEquals(0f, unenrolled.paidFraction)
        assertEquals("0%", unenrolled.gaugeCenterText)

        val zeroAssessment = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES,
                studentData = SampleStudentPortal.copy(
                    isEnrolledCurrentTerm = true,
                    tuitionTotal = 0.0,
                    tuitionPaid = 0.0,
                    tuitionBalance = "₱0.00",
                    billingTerms = emptyList(),
                    fees = emptyList(),
                ),
            ),
            StudentTuitionWidgetStyle.Visualizing,
        )
        assertTrue(zeroAssessment.isNoAssessment)
        assertFalse(zeroAssessment.isSettled)
        assertEquals(0f, zeroAssessment.paidFraction)
    }

    @Test
    fun studentTuitionRedactsBalancesPercentagesAndItemsAcrossAllStylesWhenBiometricLocked() {
        val termWithMilestones = BillingTerm(
            id = "2026-1",
            schoolYear = "2026-2027",
            semester = 1,
            termLabel = "1st Sem",
            termFull = "First Semester",
            isCurrent = true,
            tuitionTotal = 42_600.0,
            tuitionPaid = 30_150.0,
            tuitionBalanceAmount = 12_450.0,
            tuitionBalance = "₱12,450.00",
            fees = listOf(FeeItem("Tuition", "₱32,000.00")),
            installments = listOf(InstallmentItem("Finals", "₱12,450.00", 12_450.0, paid = false)),
        )
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = studentAccount,
            isLiveSession = true,
            biometricLockEnabled = true,
            capabilities = DEFAULT_CAPABILITIES,
            studentData = SampleStudentPortal.copy(billingTerms = listOf(termWithMilestones)),
        )

        StudentTuitionWidgetStyle.entries.forEach { style ->
            val model = ExpressiveWidgetProjector.projectStudentTuition(input, style)
            assertTrue(model.isPrivacyLocked)
            assertEquals("Locked", model.balanceDisplay)
            assertEquals("••••", model.totalDisplay)
            assertEquals("••••", model.paidDisplay)
            assertNull(model.paidFraction)
            assertNull(model.paidPercent)
            assertEquals("LOCK", model.gaugeCenterText)
            assertTrue(model.feeRows.all { !it.amount.contains("32,000") })
            assertTrue(model.milestones.all { !it.amount.contains("12,450") })
        }
    }

    @Test
    fun studentTuitionFlagsFinanceHoldStatus() {
        val holdData = SampleStudentPortal.copy(
            activeHolds = listOf(
                StudentHoldItem(
                    id = 1L,
                    office = "accounting",
                    officeLabel = "Accounting",
                    title = "Overdue balance",
                    severity = "blocking",
                    blocksEnrollment = true,
                ),
            ),
        )
        val model = ExpressiveWidgetProjector.projectStudentTuition(
            WidgetInputSnapshot("Ko", "K", studentAccount, isLiveSession = true, biometricLockEnabled = false, studentData = holdData),
        )
        assertEquals("Hold", model.statusLabel)
        assertEquals(WidgetTone.Error, model.statusTone)
    }

    // -------------------------------------------------------------------------
    // R2 — Student Weekly Schedule Widget (Weather-Style)
    // -------------------------------------------------------------------------

    @Test
    fun studentWeeklyScheduleProjects7DayStripCurrentAndIncomingClassesAndSundayRollover() {
        val wedInput = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = studentAccount,
            isLiveSession = false,
            biometricLockEnabled = false,
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
            isoDayOfWeek = 3, // Wed: CS 201 10-11, CS 210 1-2:30, FIL 101 3-4
            nowMinutes = 10 * 60 + 20, // Inside CS 201
            studentData = SampleStudentPortal,
        )

        StudentWeeklyScheduleStyle.entries.forEach { style ->
            assertEquals(style, StudentWeeklyScheduleStyle.fromKey(style.key))
            val model = ExpressiveWidgetProjector.projectStudentWeeklySchedule(wedInput, style)
            assertEquals(7, model.weekStrip.size)
            assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), model.weekStrip.map { it.shortLabel })
            assertTrue(model.weekStrip[2].isToday)
            assertEquals("busy", model.weekStrip[2].weatherConditionKey) // Wed has 3 classes
            assertEquals("partly_cloudy", model.weekStrip[1].weatherConditionKey) // Tue has 2 classes
            assertEquals("clear", model.weekStrip[5].weatherConditionKey) // Sat has 0 classes
            assertEquals("clear", model.weekStrip[6].weatherConditionKey) // Sun has 0 classes

            // Every Mon..Sat day tile routes to StudentScheduleDay(day); Sun routes to StudentSchedule.
            model.weekStrip.forEach { slot ->
                if (slot.classDay != null) {
                    assertEquals(
                        PushDeepLinkTarget.StudentScheduleDay(day = slot.classDay, courseCode = null),
                        slot.deepLinkTarget,
                    )
                } else {
                    assertEquals(PushDeepLinkTarget.StudentSchedule, slot.deepLinkTarget)
                }
            }

            // Current + incoming classes today
            assertNotNull(model.currentClass)
            assertEquals("CS 201", model.currentClass.courseCode)
            assertTrue(model.heroEyebrow.startsWith("IN CLASS"))
            assertEquals(3, model.todayClasses.size)
            assertEquals(listOf("CS 210", "FIL 101"), model.incomingTodayClasses.map { it.courseCode })
            assertTrue(model.incomingTodayClasses.all { it.isIncoming && it.statusLabel.startsWith("in ") })
        }

        // Sunday rollover -> Monday ("Tomorrow")
        val sunInput = wedInput.copy(isoDayOfWeek = 7, nowMinutes = 11 * 60)
        val sunModel = ExpressiveWidgetProjector.projectStudentWeeklySchedule(sunInput)
        assertTrue(sunModel.weekStrip[6].isToday)
        assertTrue(sunModel.todayClasses.isEmpty())
        assertTrue(sunModel.incomingTodayClasses.isEmpty())
        assertNotNull(sunModel.nextTeachingDayLabel)
        assertTrue(sunModel.nextTeachingDayLabel.startsWith("Tomorrow"))
        assertEquals(listOf("CS 201", "CS 210"), sunModel.nextDayClasses.map { it.courseCode })
    }

    @Test
    fun studentWeeklyScheduleClassRoutesToClassworkWhenLmsEnabledAndFallsBackWhenCourseIdMissingOrLmsOff() {
        val noIdCourse = Course(
            code = "PE 102",
            title = "Physical Fitness",
            units = 2,
            instructor = "Coach",
            sessions = SampleStudentPortal.courses.first { it.code == "PE 102" }.sessions,
            midtermRating = "1.25",
            finalRating = "1.25",
            finalGrade = "1.25",
            attendancePercent = 98,
            id = null,
        )
        val mixedData = SampleStudentPortal.copy(
            courses = SampleStudentPortal.courses.filter { it.code != "PE 102" } + noIdCourse,
        )

        // With LMS_CLASSROOM enabled: CS 201 (id=1) -> StudentClasswork(1), PE 102 (id=null) -> StudentScheduleDay(Fri, "PE 102")
        val lmsOnInput = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = studentAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
            isoDayOfWeek = 5, // Fri: CS 201 (id=1), FIL 101 (id=5), PE 102 (id=null)
            nowMinutes = 8 * 60,
            studentData = mixedData,
        )
        val lmsOnModel = ExpressiveWidgetProjector.projectStudentWeeklySchedule(lmsOnInput)
        val cs201LmsOn = lmsOnModel.todayClasses.first { it.courseCode == "CS 201" }
        val pe102LmsOn = lmsOnModel.todayClasses.first { it.courseCode == "PE 102" }
        assertEquals(PushDeepLinkTarget.StudentClasswork(classId = 1L, postId = null), cs201LmsOn.deepLinkTarget)
        assertEquals(PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Fri, courseCode = "PE 102"), pe102LmsOn.deepLinkTarget)

        // With LMS_CLASSROOM disabled: even CS 201 (id=1) falls back to StudentScheduleDay(Fri, "CS 201")
        val lmsOffInput = lmsOnInput.copy(capabilities = DEFAULT_CAPABILITIES - KoCapabilities.LMS_CLASSROOM)
        val lmsOffModel = ExpressiveWidgetProjector.projectStudentWeeklySchedule(lmsOffInput)
        val cs201LmsOff = lmsOffModel.todayClasses.first { it.courseCode == "CS 201" }
        assertEquals(PushDeepLinkTarget.StudentScheduleDay(day = ClassDay.Fri, courseCode = "CS 201"), cs201LmsOff.deepLinkTarget)
    }

    @Test
    fun studentWeeklyScheduleGuardsRoleSyncPendingUnenrolledAndDisabledCapability() {
        assertTrue(
            ExpressiveWidgetProjector.projectStudentWeeklySchedule(
                WidgetInputSnapshot("Ko", "K", facultyAccount, isLiveSession = false, biometricLockEnabled = false),
            ).isUnavailableForRole,
        )
        assertTrue(
            ExpressiveWidgetProjector.projectStudentWeeklySchedule(
                WidgetInputSnapshot("Ko", "K", studentAccount, isLiveSession = true, biometricLockEnabled = false, studentData = null),
            ).isSyncPending,
        )
        val unenrolled = ExpressiveWidgetProjector.projectStudentWeeklySchedule(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                studentData = SampleStudentPortal.copy(isEnrolledCurrentTerm = false),
            ),
        )
        assertTrue(unenrolled.isNotEnrolled)
        assertEquals(PushDeepLinkTarget.StudentEnrollment, unenrolled.heroTarget)

        val disabled = ExpressiveWidgetProjector.projectStudentWeeklySchedule(
            WidgetInputSnapshot(
                "Ko",
                "K",
                studentAccount,
                isLiveSession = true,
                biometricLockEnabled = false,
                capabilities = DEFAULT_CAPABILITIES - KoCapabilities.STUDENT_SCHEDULE,
                studentData = SampleStudentPortal,
            ),
        )
        assertTrue(disabled.isScheduleDisabled)
    }

    // -------------------------------------------------------------------------
    // R3 — Faculty Schedule Queue & Admin Campus Summary
    // -------------------------------------------------------------------------

    @Test
    fun facultyScheduleQueueProjectsAllStylesTeachingSessionsUngradedLoadAndGuards() {
        val input = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = facultyAccount,
            isLiveSession = false,
            biometricLockEnabled = false,
            isoDayOfWeek = 3, // Wed
            nowMinutes = 10 * 60 + 15, // Teaching CS 201 (10:00-11:00)
            facultyData = SampleFacultyPortal,
        )

        FacultyScheduleQueueStyle.entries.forEach { style ->
            assertEquals(style, FacultyScheduleQueueStyle.fromKey(style.key))
            val model = ExpressiveWidgetProjector.projectFacultyScheduleQueue(input, style)
            assertFalse(model.isUnavailableForRole)
            assertFalse(model.isSyncPending)
            assertEquals(7, model.weekLoadStrip.size)
            assertTrue(model.weekLoadStrip[2].isToday)
            assertNotNull(model.currentClass)
            assertEquals("CS 201", model.currentClass.sectionCode)
            assertTrue(model.heroEyebrow.startsWith("TEACHING NOW"))
            assertEquals(11, model.totalUngradedCount)
            assertEquals(90, model.overallGradedPercent)
            assertEquals("Wk 12/18", model.termWeekLabel)
            // Current class first, then incoming CS 210, then CS 314
            assertEquals("CS 201", model.classQueue.first().sectionCode)
            assertTrue(model.classQueue.all {
                val t = assertIs<PushDeepLinkTarget.FacultyClasses>(it.deepLinkTarget)
                t.sectionCode == it.sectionCode
            })
        }

        // Role & sync-pending guards
        assertTrue(
            ExpressiveWidgetProjector.projectFacultyScheduleQueue(
                input.copy(account = studentAccount),
            ).isUnavailableForRole,
        )
        assertTrue(
            ExpressiveWidgetProjector.projectFacultyScheduleQueue(
                input.copy(isLiveSession = true, facultyData = null),
            ).isSyncPending,
        )
    }

    @Test
    fun adminCampusSummaryProjectsAllStylesEnforcesPermissionsAndRedactsBiometricLock() {
        val fullAdminInput = WidgetInputSnapshot(
            institutionName = "KoAkademy",
            institutionShortCode = "K",
            account = adminAccount,
            isLiveSession = true,
            biometricLockEnabled = false,
            localGateScansToday = 24,
            adminData = SampleAdminPortal,
        )

        AdminCampusSummaryStyle.entries.forEach { style ->
            assertEquals(style, AdminCampusSummaryStyle.fromKey(style.key))
            val model = ExpressiveWidgetProjector.projectAdminCampusSummary(fullAdminInput, style)
            assertFalse(model.isUnavailableForRole)
            assertFalse(model.isSyncPending)
            assertTrue(model.canViewEnrollment)
            assertTrue(model.canViewFinance)
            assertTrue(model.canViewSysOps)
            assertTrue(model.canViewRooms)
            assertTrue(model.canGateScan)
            assertNotNull(model.enrolledDisplay)
            assertEquals(SampleAdminPortal.financeSummary.collectionRatePercent, model.collectionRatePercent)
            assertNotNull(model.collectedDisplay)
            assertNotNull(model.paymentHealth)
            assertEquals(24, model.gateScansTodayDisplay)
        }

        // Field-level fallback: analytics.enrollmentFunnel.enrolled == 0 -> uses activeStudents
        val zeroFunnelAdmin = SampleAdminPortal.copy(
            activeStudents = 1280,
            analytics = SampleAdminPortal.analytics.copy(
                enrollmentFunnel = AdminEnrollmentFunnel(enrolled = 0, pendingApplicants = 12, pendingDocuments = 4, activeHolds = 3),
                paymentHealth = AdminPaymentHealth(fullyPaid = 600, partial = 400, unpaid = 280),
            ),
            financeSummary = AdminFinanceSummary(
                totalAssessed = 2_000_000.0,
                totalCollected = 1_500_000.0,
                totalOutstanding = 500_000.0,
                collectionRatePercent = 75,
                openTuitionRequests = 9,
                activeHolds = 3,
            ),
        )
        val fallbackModel = ExpressiveWidgetProjector.projectAdminCampusSummary(
            fullAdminInput.copy(adminData = zeroFunnelAdmin),
            AdminCampusSummaryStyle.EnrollmentFocus,
        )
        assertEquals(1280, fallbackModel.enrolledDisplay)
        assertEquals(75, fallbackModel.collectionRatePercent)
        assertEquals("75%", fallbackModel.collectionRateDisplay)
        assertEquals("₱1.5M", fallbackModel.collectedDisplay)
        assertEquals("₱500K", fallbackModel.outstandingDisplay)

        // Biometric lock redacts finance figures while keeping enrollment/gate counts
        val lockedModel = ExpressiveWidgetProjector.projectAdminCampusSummary(
            fullAdminInput.copy(adminData = zeroFunnelAdmin, biometricLockEnabled = true),
            AdminCampusSummaryStyle.TuitionLedger,
        )
        assertTrue(lockedModel.isPrivacyLocked)
        assertNull(lockedModel.collectionRatePercent)
        assertEquals("Locked", lockedModel.collectionRateDisplay)
        assertEquals("Locked", lockedModel.collectedDisplay)
        assertEquals("Locked", lockedModel.outstandingDisplay)
        assertEquals("Locked", lockedModel.assessedDisplay)
        assertNull(lockedModel.paymentHealth)
        assertEquals("Privacy lock", lockedModel.statusLabel)

        // Strict permission gating: security_guard must NOT receive finance/tuition summary or sysops
        val guardPortal = SampleAdminPortal.copy(
            staffRole = "security_guard",
            permissions = setOf(AdminPermission.VIEW_DASHBOARD, AdminPermission.GATE_VERIFICATION),
        )
        val guardModel = ExpressiveWidgetProjector.projectAdminCampusSummary(
            fullAdminInput.copy(adminData = guardPortal, localGateScansToday = 19),
            AdminCampusSummaryStyle.TuitionLedger,
        )
        assertEquals("Campus Security", guardModel.deskTitle)
        assertFalse(guardModel.canViewFinance)
        assertFalse(guardModel.canViewSysOps)
        assertFalse(guardModel.canViewRooms)
        assertTrue(guardModel.canGateScan)
        assertNull(guardModel.collectionRatePercent)
        assertNull(guardModel.collectionRateDisplay)
        assertNull(guardModel.collectedDisplay)
        assertNull(guardModel.paymentHealth)
        assertEquals(19, guardModel.gateScansTodayDisplay)
        assertFalse(guardModel.metrics.any { it.label == "Collected" || it.label == "Online" })
        assertFalse(guardModel.rows.any { it.id == "sum_finance" || it.id == "sum_sysops" })

        // Role & sync-pending guards
        assertTrue(
            ExpressiveWidgetProjector.projectAdminCampusSummary(
                fullAdminInput.copy(account = studentAccount),
            ).isUnavailableForRole,
        )
        assertTrue(
            ExpressiveWidgetProjector.projectAdminCampusSummary(
                fullAdminInput.copy(adminData = null),
            ).isSyncPending,
        )
    }
}

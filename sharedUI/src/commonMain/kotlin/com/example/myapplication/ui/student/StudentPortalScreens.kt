package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.theme.bento
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentClassSummary
import com.example.myapplication.portal.StudentClassesOverview
import com.example.myapplication.portal.StudentGradingPolicy
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.greetingName
import com.example.myapplication.portal.parseClockMinutes
import com.example.myapplication.portal.sessionDurationMinutes
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.LocalOpenGuardianCompanion
import com.example.myapplication.ui.LocalOpenRoleAiCopilot
import com.example.myapplication.ui.LocalOpenStudentLoadChanges
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.fetchStudentClassesOverview
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.HeroCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.ListRow
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.ProgressRing
import com.example.myapplication.ui.portal.ScheduleDayRibbon
import com.example.myapplication.ui.portal.ScreenHeader
import com.example.myapplication.ui.portal.SectionTitle
import com.example.myapplication.ui.portal.SemiCircleGauge
import com.example.myapplication.ui.portal.StatTile
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.TermPulseBar
import com.example.myapplication.ui.portal.TicketHeroCard
import com.example.myapplication.ui.portal.TimeBadge
import com.example.myapplication.ui.portal.TimelineSessionItem
import com.example.myapplication.ui.portal.TimetableBlock
import com.example.myapplication.ui.portal.UpcomingDeadlinesChipRow
import com.example.myapplication.ui.portal.WeekLoadStrip
import com.example.myapplication.ui.portal.WeeklyTimetableCanvas
import com.example.myapplication.ui.portal.computeDayMinutes
import com.example.myapplication.ui.portal.buildCourseCalendarEvent
import com.example.myapplication.ui.portal.buildStudentScheduleIcs
import com.example.myapplication.ui.portal.computeStudentScheduleSyncHash
import com.example.myapplication.ui.portal.deriveInstitutionalEmail
import com.example.myapplication.ui.portal.studentScheduleTermKey
import com.example.myapplication.ui.portal.upcomingAssessmentFor
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.portal.formatDurationShort
import com.example.myapplication.ui.portal.formatGapLabel
import com.example.myapplication.ui.portal.formatMeetingDays
import com.example.myapplication.ui.portal.nextActiveDay
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.onHero
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Student home ("Calm, Task-First Campus"): compact greeting + hold alert, perforated next-class
 * pass, slim 2-tile standing/balance snapshot + quick pills, remaining classes today, and latest notices.
 */
@Composable
fun StudentHomeScreen(
    account: PortalAccount,
    data: StudentPortalData,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    privacyLocked: Boolean = false,
    onOpenDocuments: (() -> Unit)? = null,
    onOpenHelpDesk: (() -> Unit)? = null,
    onStartEnrollment: (() -> Unit)? = null,
    onOpenFinanceRequests: () -> Unit = { onOpenTab(PortalTab.StudentFinance) },
    onOpenCampusId: (() -> Unit)? = null,
    authToken: String? = null,
    classworkRefreshKey: Int = 0,
    onOpenClassWorkspace: (Long, Long?) -> Unit = { _, _ -> },
) {
    val canViewSchedule = institution.supports(KoCapabilities.STUDENT_SCHEDULE)
    val canViewGrades = institution.supports(KoCapabilities.STUDENT_GRADES)
    val canViewFinance = institution.supports(KoCapabilities.STUDENT_FINANCE)
    val canViewAnnouncements = institution.supports(KoCapabilities.MODULE_ANNOUNCEMENTS)
    val canViewClassroom = institution.supports(KoCapabilities.LMS_CLASSROOM)
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    var openNoticeTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllNotices by rememberSaveable { mutableStateOf(false) }
    var selectedCourseCode by rememberSaveable { mutableStateOf<String?>(null) }
    var classworkOverview by remember(canViewClassroom, institution.isDemo, data) {
        mutableStateOf<StudentClassesOverview?>(
            if (canViewClassroom && institution.isDemo) SampleStudentClasswork.sampleOverview(data) else null,
        )
    }
    var classworkAuthRequired by remember(canViewClassroom, institution.isDemo, institution.serverUrl, authToken) {
        mutableStateOf(false)
    }
    LaunchedEffect(canViewClassroom, institution.isDemo, institution.serverUrl, authToken, classworkRefreshKey) {
        if (!canViewClassroom) {
            classworkOverview = null
            classworkAuthRequired = false
            return@LaunchedEffect
        }
        if (institution.isDemo) {
            classworkOverview = SampleStudentClasswork.sampleOverview(data)
            classworkAuthRequired = false
            return@LaunchedEffect
        }
        val token = authToken?.takeIf { it.isNotBlank() }
        if (institution.serverUrl.isBlank() || token == null) {
            classworkOverview = null
            classworkAuthRequired = true
            return@LaunchedEffect
        }
        classworkAuthRequired = false
        when (val res = fetchStudentClassesOverview(institution.serverUrl, token)) {
            is KoApiResult.Success -> classworkOverview = res.value
            is KoApiResult.Failure -> Unit
        }
    }
    val todaySessions = data.sessionsFor(data.today)
    val todayMinutes = todaySessions.sumOf { (_, session) ->
        sessionDurationMinutes(session.start, session.end)
    }
    val nextSession = todaySessions.firstOrNull()
    val laterSessions = todaySessions.drop(1)
    val openNotice = data.announcements.firstOrNull { it.title == openNoticeTitle }
    val selectedCourse = data.courses.firstOrNull { it.code == selectedCourseCode }
        ?: data.previousTermCourses.firstOrNull { it.code == selectedCourseCode }
    val isEnrolled = data.isEnrolledCurrentTerm
    val isGraduated = data.isGraduated
    val alumni = data.effectiveAlumniProfile
    val isInitialSync = data.section == "Syncing" && data.courses.isEmpty() && data.previousTermCourses.isEmpty() && data.tuitionBalance == "—"
    val lastTerm = data.enrollmentStatus.lastCompletedTerm

    val openAiAdvisor = LocalOpenRoleAiCopilot.current
    val openLoadChanges = LocalOpenStudentLoadChanges.current
    val openGuardianCompanion = LocalOpenGuardianCompanion.current
    PortalPage(innerPadding) {
        // 1. Compact Greeting + Week / Alumni Eyebrow
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = when {
                    isInitialSync -> data.term
                    isGraduated -> "Alumni Portal"
                    isEnrolled -> "${data.today.long}, ${data.monthLabel} ${data.dayDates[data.today] ?: ""} · Week ${data.termWeek} of ${data.termWeeks}"
                    else -> data.term
                },
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Hello, ${account.greetingName() ?: if (isGraduated) "alumni" else "student"}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground,
            )
            if (!isInitialSync) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (openAiAdvisor != null) {
                        KoMorphChip(
                            label = "AI Advisor",
                            icon = Icons.Outlined.AutoAwesome,
                            selected = false,
                            onClick = openAiAdvisor,
                        )
                    }
                    if (!isGraduated && openLoadChanges != null) {
                        KoMorphChip(
                            label = "Add/Drop & Waitlists",
                            icon = Icons.Outlined.SwapHoriz,
                            selected = false,
                            onClick = openLoadChanges,
                        )
                    }
                    if (openGuardianCompanion != null) {
                        KoMorphChip(
                            label = "Guardian Link",
                            icon = Icons.Outlined.Shield,
                            selected = false,
                            onClick = openGuardianCompanion,
                        )
                    }
                }
            }
        }

        if (isInitialSync) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Syncing your campus portal…",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Loading enrollment status, grades, and billing records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        } else if (isEnrolled) {
            data.holdNote?.takeIf { it.isNotBlank() }?.let { hold ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(text = hold, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 2. Hero: Immediate Next Class Pass
            TicketHeroCard(
            onClick = { if (canViewSchedule) onOpenTab(PortalTab.StudentSchedule) },
            topContent = {
                if (nextSession != null) {
                    val (course, session) = nextSession
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "UP NEXT",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = onHero.copy(alpha = 0.72f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = session.start.substringBefore(' '),
                                style = MaterialTheme.typography.displaySmall,
                            )
                            Text(
                                text = session.start.substringAfter(' ', ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = onHero.copy(alpha = 0.78f),
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        VerticalDivider(
                            color = onHero.copy(alpha = 0.22f),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(text = course.code, tone = StatusTone.OnHero)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = course.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${session.room} · ${course.instructor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = onHero.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        StatusPill(text = "Free day", tone = StatusTone.OnHero)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No classes today",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "A quiet day for review or consultations",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onHero.copy(alpha = 0.82f),
                        )
                    }
                }
            },
            bottomContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (todaySessions.isEmpty()) {
                            "0 classes today"
                        } else {
                            "${todaySessions.size} ${if (todaySessions.size == 1) "class" else "classes"} today · ${todayMinutes / 60}h ${todayMinutes % 60}m"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = onHero.copy(alpha = 0.84f),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
        )
        } else if (isGraduated) {
            StudentAlumniHero(
                data = data,
                onRequestCredentials = { onOpenTab(PortalTab.StudentServices) },
                onOpenCareer = { onOpenTab(PortalTab.StudentServices) },
                onOpenFinance = { onOpenTab(PortalTab.StudentFinance) },
            )
        } else {
            StudentEnrollmentStatusHero(
                data = data,
                onStartEnrollment = onStartEnrollment,
                onOpenFinance = { onOpenTab(PortalTab.StudentFinance) },
                onOpenFinanceRequests = onOpenFinanceRequests,
                onOpenDocuments = onOpenDocuments,
                onOpenHelpDesk = onOpenHelpDesk,
            )
        }

        // 3. Clean 2-Tile Snapshot Row (Grades + Balance) & Slim Quick-Action Pills
        if (canViewGrades || canViewFinance) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (canViewGrades) {
                    KoBentoTile(
                        tone = BentoTone.Mint,
                        shape = NotchShape,
                        onClick = { onOpenTab(if (isGraduated) PortalTab.StudentRecords else PortalTab.StudentGrades) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when {
                                        isGraduated -> "OVERALL GWA"
                                        isEnrolled && !data.termGwaIsHistorical -> "TERM GWA"
                                        data.isDisplayingOverallGwa -> "OVERALL GWA"
                                        else -> "LAST TERM"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.onTertiaryContainer.copy(alpha = 0.72f),
                                )
                            }
                            Text(
                                text = if (privacyLocked) "•••" else (
                                    if (isGraduated) {
                                        data.checklist.summary.overallGwa?.takeIf { it.isNotBlank() } ?: data.formattedDisplayGwa ?: "—"
                                    } else {
                                        data.formattedDisplayGwa ?: "—"
                                    }
                                ),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.onTertiaryContainer,
                                maxLines = 1,
                            )
                            Text(
                                text = when {
                                    privacyLocked -> "Locked · Tap to view"
                                    isGraduated && !data.checklist.isEmpty && data.checklist.summary.completedUnits > 0 ->
                                        "${data.displayAcademicStanding} · ${data.checklist.summary.completedUnits}u"
                                    isGraduated -> data.displayAcademicStanding
                                    isEnrolled -> "${data.academicStanding} · ${data.units}u"
                                    data.isDisplayingOverallGwa && !data.checklist.isEmpty ->
                                        "${data.displayAcademicStanding} · ${data.checklist.summary.completedUnits}/${data.checklist.summary.totalUnits}u"
                                    lastTerm != null -> "${data.displayAcademicStanding} · ${lastTerm.units}u"
                                    else -> data.displayAcademicStanding
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (canViewFinance) {
                    val alumniBalanceDisplay = alumni?.unpaidBalanceFormatted ?: data.tuitionBalance
                    val alumniSettled = alumni?.hasUnpaidBalance == false
                    KoBentoTile(
                        tone = BentoTone.Coral,
                        shape = RoundedCornerShape(24.dp),
                        onClick = { onOpenTab(PortalTab.StudentFinance) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isGraduated) "FINANCE" else "BALANCE",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = colors.onSecondaryContainer.copy(alpha = 0.78f),
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.onSecondaryContainer.copy(alpha = 0.72f),
                                )
                            }
                            Text(
                                text = if (privacyLocked) "Locked" else if (isGraduated) alumniBalanceDisplay else data.tuitionBalance,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    privacyLocked -> "Tap to unlock tuition"
                                    isGraduated && alumniSettled -> "Cleared for credentials"
                                    isGraduated -> "Settle for TOR release"
                                    else -> data.tuitionDue
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSecondaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (onOpenCampusId != null || onOpenDocuments != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onOpenCampusId != null) {
                    Surface(
                        onClick = onOpenCampusId,
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        contentColor = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Badge,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (isGraduated) "Alumni Pass" else "Campus ID",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if ((isEnrolled || isGraduated) && onOpenDocuments != null) {
                    Surface(
                        onClick = onOpenDocuments,
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        contentColor = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderShared,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Documents",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 4. LMS Classwork & Remaining Classes Today (enrolled) or Minimalist Records & Services (unenrolled / alumni)
        if (isEnrolled) {
            if (canViewClassroom) {
                if (classworkAuthRequired) {
                    SectionTitle(text = "Classwork")
                    InfoNote(text = "Sign in to your campus account to view classwork and upcoming assignments.")
                } else {
                    val dueSoonItems = classworkOverview?.dueSoon?.takeIf { it.isNotEmpty() } ?: data.dueSoon
                    if (dueSoonItems.isNotEmpty()) {
                        SectionTitle(text = "Due soon")
                        GroupedCard {
                            dueSoonItems.take(5).forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenClassWorkspace(item.classId, item.postId) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconBadge(
                                        icon = Icons.AutoMirrored.Outlined.Assignment,
                                        size = 38.dp,
                                        containerColor = if (item.isOverdue) colors.errorContainer else colors.primaryContainer,
                                        contentColor = if (item.isOverdue) colors.onErrorContainer else colors.onPrimaryContainer,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.subjectCode}${if (item.section.isNotBlank()) " · ${item.section}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.isOverdue) colors.error else colors.primary,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = buildString {
                                                append(formatClassworkDueLabel(item.dueAt, item.dueDate, item.isOverdue))
                                                item.totalPoints?.let { append(" · $it pts") }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.isOverdue) colors.error else colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.outline,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    val classCards: List<StudentClassSummary> = remember(classworkOverview, data.courses, data.section) {
                        val liveClasses = classworkOverview?.classes.orEmpty()
                        if (liveClasses.isNotEmpty()) {
                            liveClasses
                        } else {
                            data.courses.mapNotNull { course ->
                                val cid = course.id ?: return@mapNotNull null
                                StudentClassSummary(
                                    id = cid,
                                    subjectCode = course.code,
                                    subjectTitle = course.title,
                                    section = data.section,
                                    instructor = course.instructor,
                                    room = course.sessions.firstOrNull()?.room ?: "TBA",
                                )
                            }
                        }
                    }
                    if (classCards.isNotEmpty()) {
                        SectionTitle(text = "My classes")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            classCards.forEach { cls ->
                                Surface(
                                    onClick = { onOpenClassWorkspace(cls.id, null) },
                                    modifier = Modifier.width(206.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    color = colors.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            StatusPill(
                                                text = cls.subjectCode,
                                                tone = StatusTone.Primary,
                                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                            )
                                            if (cls.pendingAssignmentsCount > 0) {
                                                StatusPill(
                                                    text = "${cls.pendingAssignmentsCount} due",
                                                    tone = StatusTone.Warning,
                                                )
                                            }
                                        }
                                        Text(
                                            text = cls.subjectTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = cls.instructor,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (laterSessions.isNotEmpty()) {
                SectionTitle(
                    text = "Later today",
                    action = {
                        TextButton(onClick = { onOpenTab(PortalTab.StudentSchedule) }) {
                            Text("Full week")
                        }
                    },
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    laterSessions.forEachIndexed { index, (course, session) ->
                        val nextItem = laterSessions.getOrNull(index + 1)
                        val gapMinutes = nextItem?.let {
                            parseClockMinutes(it.second.start) - parseClockMinutes(session.end)
                        } ?: 0
                        val breakLabel = if (gapMinutes >= 15) {
                            formatGapLabel(gapMinutes, if (gapMinutes >= 60) "open · study" else "break")
                        } else {
                            null
                        }
                        TimelineSessionItem(
                            startTime = session.start,
                            endTime = session.end,
                            code = course.code,
                            title = course.title,
                            subtitle = "${session.room} · ${course.instructor}",
                            isNext = false,
                            isFirst = index == 0,
                            isLast = index == laterSessions.lastIndex,
                            badgeText = null,
                            breakLabel = breakLabel,
                            onClick = { selectedCourseCode = course.code },
                        )
                    }
                }
            }
        } else if (isGraduated) {
            val careerSummary = listOfNotNull(
                alumni?.employmentStatusLabel,
                alumni?.employerName,
            ).joinToString(" · ").takeIf { it.isNotBlank() }
            StudentAlumniQuickLinks(
                alumniCareerSummary = careerSummary,
                upcomingEventsCount = data.events.size,
                onOpenServices = { onOpenTab(PortalTab.StudentServices) },
                onOpenHelpDesk = onOpenHelpDesk,
            )
        } else {
            StudentUnenrolledQuickLinks(
                canViewGrades = canViewGrades,
                canViewFinance = canViewFinance,
                onOpenGrades = { onOpenTab(PortalTab.StudentGrades) },
                onOpenFinance = { onOpenTab(PortalTab.StudentFinance) },
                onOpenDocuments = onOpenDocuments,
                onOpenHelpDesk = onOpenHelpDesk,
                onOpenPastSchedule = if (canViewSchedule && data.previousTermCourses.isNotEmpty()) {
                    { onOpenTab(PortalTab.StudentSchedule) }
                } else {
                    null
                },
                pastTermSubtitle = data.previousTermLabel?.let { "$it · ${data.previousTermCourses.size} subjects" },
                includeGradesAndFinance = !canViewGrades && !canViewFinance,
            )
        }

        if (canViewAnnouncements && data.announcements.isNotEmpty()) {
            val previewNotices = data.announcements.take(2)
            SectionTitle(
                text = "Notices",
                action = if (data.announcements.size > 2) {
                    {
                        TextButton(onClick = { showAllNotices = true }) {
                            Text("See all (${data.announcements.size})")
                        }
                    }
                } else {
                    null
                },
            )
            GroupedCard {
                previewNotices.forEachIndexed { index, announcement ->
                    if (index > 0) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openNoticeTitle = announcement.title }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) colors.primary else colors.outlineVariant),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${announcement.source} · ${announcement.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = announcement.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = colors.outline,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    if (showAllNotices) {
        AllNoticesSheet(
            data = data,
            onSelectNotice = { title ->
                showAllNotices = false
                openNoticeTitle = title
            },
            onDismiss = { showAllNotices = false },
        )
    }

    openNotice?.let { notice ->
        NoticeDetailSheet(
            source = notice.source,
            date = notice.date,
            title = notice.title,
            body = notice.body,
            onDismiss = { openNoticeTitle = null },
        )
    }

    selectedCourse?.let { course ->
        CourseDetailSheet(
            course = course,
            onDismiss = { selectedCourseCode = null },
            gradingPolicy = data.gradingPolicy,
            isArchived = !isEnrolled,
            archiveTermLabel = data.previousTermLabel,
            canOpenClasswork = canViewClassroom && course.id != null,
            onOpenClasswork = course.id?.let { cid ->
                {
                    selectedCourseCode = null
                    onOpenClassWorkspace(cid, null)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllNoticesSheet(
    data: StudentPortalData,
    onSelectNotice: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Campus notices",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.announcements.forEach { notice ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceContainer,
                        onClick = { onSelectNotice(notice.title) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${notice.source} · ${notice.date}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = colors.outline,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoticeDetailSheet(
    source: String,
    date: String,
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    KoBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = source, tone = StatusTone.Primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainer,
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Share",
                    onClick = { platformActions.shareText(title, "$source ($date)\n\n$body") },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Done",
                    onClick = onDismiss,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CourseDetailSheet(
    course: Course,
    onDismiss: () -> Unit,
    gradingPolicy: StudentGradingPolicy? = null,
    isLiveSession: Boolean = false,
    isArchived: Boolean = false,
    archiveTermLabel: String? = null,
    canOpenClasswork: Boolean = false,
    onOpenClasswork: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val instructorEmail = deriveInstitutionalEmail(course.instructor)
    val assessment = if (isArchived) null else upcomingAssessmentFor(course.code)
    var copiedLabel by remember(course.code) { mutableStateOf<String?>(null) }

    KoBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            platformActions.copyToClipboard("Course code", course.code)
                            copiedLabel = course.code
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (copiedLabel == course.code) "Copied ${course.code}" else course.code,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(
                            imageVector = if (copiedLabel == course.code) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = "Copy course code",
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(text = "${course.units} units", tone = StatusTone.Neutral)
                if (isArchived) {
                    Spacer(Modifier.weight(1f))
                    StatusPill(text = "Archived", tone = StatusTone.Neutral)
                } else if (!isLiveSession && assessment != null) {
                    Spacer(Modifier.weight(1f))
                    StatusPill(
                        text = "${assessment.title} · ${assessment.dueLabel}",
                        tone = StatusTone.Warning,
                    )
                }
            }
            Column {
                Text(text = course.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isArchived && !archiveTermLabel.isNullOrBlank()) {
                        "${course.instructor} · $archiveTermLabel"
                    } else {
                        course.instructor
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            val statItems = remember(course, gradingPolicy) {
                val base = if (gradingPolicy != null && gradingPolicy.components.isNotEmpty()) {
                    gradingPolicy.components.sortedBy { it.sortOrder }.take(2).map { comp ->
                        val raw = course.components[comp.key] ?: when (comp.key.lowercase()) {
                            "midterm" -> course.midtermRating.takeIf { it != "—" }
                            "final", "finals" -> course.finalRating.takeIf { it != "—" }
                            else -> null
                        }
                        comp.label to (raw ?: "—")
                    }
                } else {
                    listOf(
                        "Midterm" to course.midtermRating,
                        "Final" to course.finalRating,
                    )
                }
                base + ("Attendance" to "${course.attendancePercent}%")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                statItems.forEach { (lbl, value) ->
                    StatTile(
                        label = lbl,
                        value = value,
                        modifier = Modifier.weight(1f),
                        valueStyle = MaterialTheme.typography.titleLarge,
                    )
                }
            }

            if (course.sessions.isNotEmpty()) {
                GroupedCard {
                    course.sessions.forEachIndexed { idx, session ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    platformActions.copyToClipboard("Class room", "${course.code} · ${session.room}")
                                    copiedLabel = session.room
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = session.day.long,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (copiedLabel == session.room) {
                                    "Copied ${session.room}"
                                } else {
                                    "${session.start} – ${session.end} · ${session.room}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (copiedLabel == session.room) colors.primary else colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (canOpenClasswork && onOpenClasswork != null) {
                KoButton(
                    text = "Open Classwork",
                    onClick = onOpenClasswork,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.AutoMirrored.Outlined.Assignment,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = if (isArchived) "Email instructor" else "Email",
                    onClick = {
                        platformActions.openEmail(
                            email = instructorEmail,
                            subject = "${course.code} — Student Inquiry",
                        )
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.MailOutline,
                    modifier = Modifier.weight(1f),
                )
                if (!isArchived && course.sessions.isNotEmpty()) {
                    KoButton(
                        text = "Calendar",
                        onClick = {
                            platformActions.addCalendarEvent(
                                buildCourseCalendarEvent(
                                    code = course.code,
                                    title = course.title,
                                    description = "${course.instructor} · ${course.units} units",
                                    sessions = course.sessions,
                                ),
                            )
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.CalendarToday,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

internal enum class DaySessionLiveState {
    Done,
    LiveNow,
    UpNext,
    Upcoming,
}

/**
 * Classifies each session on a day relative to [nowMinutes] (minutes since midnight):
 * ongoing classes get `LiveNow` with remaining duration, the next future class gets `UpNext`,
 * and already-ended classes get `Done` instead of showing a stale `"Next"` badge.
 */
internal fun resolveDaySessionStates(
    sessions: List<ClassSession>,
    isToday: Boolean,
    nowMinutes: Int,
): List<Pair<DaySessionLiveState, String?>> {
    if (sessions.isEmpty()) return emptyList()
    if (!isToday) {
        return List(sessions.size) { DaySessionLiveState.Upcoming to null }
    }
    if (nowMinutes < 0) {
        return sessions.mapIndexed { idx, _ ->
            if (idx == 0) DaySessionLiveState.UpNext to "Next" else DaySessionLiveState.Upcoming to null
        }
    }
    val liveIndex = sessions.indexOfFirst { s ->
        val start = parseClockMinutes(s.start)
        val end = parseClockMinutes(s.end).coerceAtLeast(start + 30)
        nowMinutes in start until end
    }
    val nextIndex = if (liveIndex < 0) {
        sessions.indexOfFirst { s -> parseClockMinutes(s.start) > nowMinutes }
    } else {
        -1
    }
    return sessions.mapIndexed { idx, s ->
        val start = parseClockMinutes(s.start)
        val end = parseClockMinutes(s.end).coerceAtLeast(start + 30)
        when {
            idx == liveIndex -> {
                val left = (end - nowMinutes).coerceAtLeast(1)
                DaySessionLiveState.LiveNow to "Live · ${formatDurationShort(left)} left"
            }
            idx == nextIndex -> DaySessionLiveState.UpNext to "Next"
            end <= nowMinutes -> DaySessionLiveState.Done to null
            else -> DaySessionLiveState.Upcoming to null
        }
    }
}

private enum class StudentScheduleMode(val label: String) {
    Day("Day timeline"),
    Week("Week matrix"),
}

private enum class UnenrolledScheduleView(val label: String) {
    Current("Current Term"),
    Archive("Past Term"),
}

/** Clean schedule workspace: live-aware Day timeline, adaptive Week matrix, and native Device Calendar Sync. */
@Composable
fun StudentScheduleScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    onStartEnrollment: (() -> Unit)? = null,
    onOpenHelpDesk: (() -> Unit)? = null,
    isLiveSession: Boolean = false,
    preferences: AppPreferences = remember { InMemoryAppPreferences() },
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    selectedScheduleDayOverride: ClassDay? = null,
    selectedScheduleCourseCode: String? = null,
    onConsumeScheduleOverride: () -> Unit = {},
    onOpenClassWorkspace: (Long, Long?) -> Unit = { _, _ -> },
) {
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    var mode by rememberSaveable { mutableStateOf(StudentScheduleMode.Day) }
    var unenrolledView by rememberSaveable { mutableStateOf(UnenrolledScheduleView.Current) }
    var selectedDayName by rememberSaveable { mutableStateOf(data.today.name) }
    var selectedCourseCode by rememberSaveable { mutableStateOf<String?>(null) }
    var showCalendarSyncSheet by remember { mutableStateOf(false) }
    var syncStatusVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedScheduleDayOverride, selectedScheduleCourseCode) {
        if (selectedScheduleDayOverride != null || !selectedScheduleCourseCode.isNullOrBlank()) {
            selectedScheduleDayOverride?.let { day ->
                mode = StudentScheduleMode.Day
                selectedDayName = day.name
            }
            selectedScheduleCourseCode?.takeIf { it.isNotBlank() }?.let { code ->
                selectedCourseCode = code
            }
            onConsumeScheduleOverride()
        }
    }

    val selectedDay = ClassDay.entries.firstOrNull { it.name == selectedDayName } ?: data.today
    val sessions = data.sessionsFor(selectedDay)
    val minutes = computeDayMinutes(sessions.map { it.second })
    val selectedCourse = data.courses.firstOrNull { it.code == selectedCourseCode }
        ?: data.previousTermCourses.firstOrNull { it.code == selectedCourseCode }
    val colors = MaterialTheme.colorScheme
    if (!data.isEnrolledCurrentTerm) {
        PortalPage(innerPadding) {
            ScreenHeader(
                eyebrow = data.enrollmentStatus.digitalIdBadge.uppercase(),
                title = "Schedule",
                subtitle = data.term,
            )

            if (data.previousTermCourses.isNotEmpty()) {
                KoSegmentedTrack(
                    items = UnenrolledScheduleView.entries,
                    selected = unenrolledView,
                    onSelect = { unenrolledView = it },
                    label = { it.label },
                )
            }

            if (unenrolledView == UnenrolledScheduleView.Archive && data.previousTermCourses.isNotEmpty()) {
                StudentPastTermArchiveList(
                    termLabel = data.previousTermLabel,
                    courses = data.previousTermCourses,
                    onSelectCourse = { selectedCourseCode = it.code },
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "No active class schedule",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                        Text(
                            text = data.enrollmentStatus.message.ifBlank {
                                "You are not enrolled in any classes for ${data.term}. Weekly class reminders are paused until you enroll."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                        if (data.enrollmentStatus.canSelfEnroll && onStartEnrollment != null) {
                            Spacer(Modifier.height(2.dp))
                            KoButton(
                                text = "Enroll for ${data.termShort}",
                                onClick = onStartEnrollment,
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (onOpenHelpDesk != null) {
                            Spacer(Modifier.height(2.dp))
                            KoButton(
                                text = "Contact Registrar",
                                onClick = onOpenHelpDesk,
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        selectedCourse?.let { course ->
            CourseDetailSheet(
                course = course,
                isArchived = true,
                archiveTermLabel = data.previousTermLabel,
                onDismiss = { selectedCourseCode = null },
                isLiveSession = isLiveSession,
            )
        }
        return
    }

    val nowMinutes = remember(selectedDay, mode) { platformActions.currentClockMinutes() }
    val sessionStates = remember(sessions, selectedDay, data.today, nowMinutes) {
        resolveDaySessionStates(
            sessions = sessions.map { it.second },
            isToday = selectedDay == data.today,
            nowMinutes = nowMinutes,
        )
    }

    val termKey = remember(data) { studentScheduleTermKey(data) }
    val scheduleHash = remember(data) { computeStudentScheduleSyncHash(data) }
    val isSyncedAndCurrent = remember(termKey, scheduleHash, syncStatusVersion) {
        preferences.calendarSyncedTermKey == termKey && preferences.calendarSyncedHash == scheduleHash
    }
    val needsSyncUpdate = remember(termKey, scheduleHash, syncStatusVersion) {
        preferences.calendarSyncedTermKey == termKey &&
            !preferences.calendarSyncedHash.isNullOrBlank() &&
            preferences.calendarSyncedHash != scheduleHash
    }

    val timetableBlocks = data.courses.flatMapIndexed { courseIndex, course ->
        course.sessions.map { session ->
            TimetableBlock(
                id = course.code,
                code = course.code,
                title = course.title,
                room = session.room,
                day = session.day,
                start = session.start,
                end = session.end,
                toneIndex = courseIndex,
            )
        }
    }

    PortalPage(innerPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
                Text(
                    text = "${data.section} · Week ${data.termWeek} of ${data.termWeeks}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (isSyncedAndCurrent) {
                Surface(
                    shape = CircleShape,
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showCalendarSyncSheet = true
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Synced",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            } else {
                KoButton(
                    text = if (needsSyncUpdate) "Update sync" else "Sync",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showCalendarSyncSheet = true
                    },
                    variant = if (needsSyncUpdate) KoButtonVariant.Primary else KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.Outlined.EventRepeat,
                )
            }
        }

        KoSegmentedTrack(
            items = StudentScheduleMode.entries,
            selected = mode,
            onSelect = { mode = it },
            label = { it.label },
        )

        if (institution.supports(KoCapabilities.LMS_CLASSROOM) && data.dueSoon.isNotEmpty()) {
            UpcomingDeadlinesChipRow(
                deadlines = data.dueSoon,
                onSelectDeadline = { item ->
                    onOpenClassWorkspace(item.classId, item.postId)
                },
            )
        }

        AnimatedContent(targetState = mode, label = "studentScheduleMode") { currentMode ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (currentMode) {
                    StudentScheduleMode.Day -> {
                        ScheduleDayRibbon(
                            selectedDay = selectedDay,
                            today = data.today,
                            dayDates = data.dayDates,
                            sessionCountFor = { day -> data.sessionsFor(day).size },
                            onSelect = { selectedDayName = it.name },
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedDay.long} · ${data.dayDates[selectedDay] ?: ""} ${data.monthLabel}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onBackground,
                                )
                                Text(
                                    text = if (sessions.isEmpty()) {
                                        "No classes scheduled"
                                    } else {
                                        "${sessions.size} session${if (sessions.size == 1) "" else "s"} · ${formatDurationShort(minutes)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            if (selectedDay != data.today) {
                                TextButton(onClick = { selectedDayName = data.today.name }) {
                                    Text("Today", maxLines = 1)
                                }
                            }
                        }

                        // Horizontal swipe gesture lets students swipe smoothly between Mon–Sat
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(selectedDay) {
                                    var totalDrag = 0f
                                    detectHorizontalDragGestures(
                                        onDragStart = { totalDrag = 0f },
                                        onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                                        onDragEnd = {
                                            val thresholdPx = 64.dp.toPx()
                                            val idx = ClassDay.entries.indexOf(selectedDay)
                                            if (totalDrag <= -thresholdPx && idx < ClassDay.entries.lastIndex) {
                                                selectedDayName = ClassDay.entries[idx + 1].name
                                            } else if (totalDrag >= thresholdPx && idx > 0) {
                                                selectedDayName = ClassDay.entries[idx - 1].name
                                            }
                                        },
                                    )
                                },
                        ) {
                            if (sessions.isEmpty()) {
                                val nextDay = nextActiveDay(selectedDay) { data.sessionsFor(it).isNotEmpty() }
                                GroupedCard {
                                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconBadge(icon = Icons.Outlined.EventAvailable)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Open study day",
                                                    style = MaterialTheme.typography.titleSmall,
                                                )
                                                Text(
                                                    text = "No classes on ${selectedDay.long}.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        if (nextDay != null) {
                                            Spacer(Modifier.height(10.dp))
                                            KoButton(
                                                text = "Jump to ${nextDay.long} →",
                                                onClick = { selectedDayName = nextDay.name },
                                                variant = KoButtonVariant.Tonal,
                                                size = KoButtonSize.Medium,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    sessions.forEachIndexed { index, (course, session) ->
                                        val (liveState, liveBadge) = sessionStates.getOrElse(index) {
                                            DaySessionLiveState.Upcoming to null
                                        }
                                        val nextItem = sessions.getOrNull(index + 1)
                                        val gapMinutes = nextItem?.let {
                                            parseClockMinutes(it.second.start) - parseClockMinutes(session.end)
                                        } ?: 0
                                        val breakLabel = if (gapMinutes >= 15) {
                                            formatGapLabel(gapMinutes, if (gapMinutes >= 60) "open · study" else "break")
                                        } else {
                                            null
                                        }
                                        Box(
                                            modifier = Modifier.alpha(
                                                if (liveState == DaySessionLiveState.Done) 0.72f else 1f,
                                            ),
                                        ) {
                                            TimelineSessionItem(
                                                startTime = session.start,
                                                endTime = session.end,
                                                code = course.code,
                                                title = course.title,
                                                subtitle = "${session.room} · ${course.instructor}",
                                                isNext = liveState == DaySessionLiveState.LiveNow || liveState == DaySessionLiveState.UpNext,
                                                isFirst = index == 0,
                                                isLast = index == sessions.lastIndex,
                                                badgeText = liveBadge,
                                                breakLabel = breakLabel,
                                                onClick = { selectedCourseCode = course.code },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    StudentScheduleMode.Week -> {
                        WeeklyTimetableCanvas(
                            blocks = timetableBlocks,
                            today = data.today,
                            onBlockClick = { code -> selectedCourseCode = code },
                            nowMinutes = nowMinutes,
                        )
                    }
                }
            }
        }
    }

    if (showCalendarSyncSheet) {
        ScheduleCalendarSyncSheet(
            data = data,
            preferences = preferences,
            platformActions = platformActions,
            onSyncStateChanged = { syncStatusVersion++ },
            onDismiss = { showCalendarSyncSheet = false },
        )
    }

    selectedCourse?.let { course ->
        val canOpenClasswork = institution.supports(KoCapabilities.LMS_CLASSROOM) && course.id != null
        CourseDetailSheet(
            course = course,
            onDismiss = { selectedCourseCode = null },
            gradingPolicy = data.gradingPolicy,
            isLiveSession = isLiveSession,
            canOpenClasswork = canOpenClasswork,
            onOpenClasswork = course.id?.let { cid ->
                {
                    selectedCourseCode = null
                    onOpenClassWorkspace(cid, null)
                }
            },
        )
    }
}

/** Maps GWA to `[0f, 1f]` gauge fill using the active grading policy when available. */
internal fun ratingProgress(
    gpa: Double,
    higherIsBetter: Boolean = false,
    policy: StudentGradingPolicy? = null,
): Float {
    if (policy != null) {
        policy.normalizedProgress(policy.formatNumber(gpa))?.let { return it }
    }
    return if (higherIsBetter) {
        (gpa / 100.0).toFloat().coerceIn(0f, 1f)
    } else {
        ((5.0 - gpa) / 4.0).toFloat().coerceIn(0f, 1f)
    }
}

/** 1.51, 1.50 — ratings are always shown with two decimals. */
internal fun formatRating(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    val rounded = (value * 100).roundToInt()
    val whole = rounded / 100
    val cents = (rounded % 100).toString().padStart(2, '0')
    return "$whole.$cents"
}

/** ₱30,150.00 / $1,250.00 — grouped currency rounded at cent precision to avoid overflow or sign issues. */
internal fun formatMoney(value: Double, currencySymbol: String = "₱"): String {
    val sym = currencySymbol.trim().ifEmpty { "₱" }
    if (value.isNaN() || value.isInfinite()) return "${sym}0.00"
    val negative = value < 0
    val totalCents = (abs(value) * 100.0).roundToLong()
    val whole = totalCents / 100
    val cents = (totalCents % 100).toString().padStart(2, '0')
    val grouped = whole.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return if (negative) "-$sym$grouped.$cents" else "$sym$grouped.$cents"
}

@Preview(name = "Student home")
@Composable
private fun StudentHomePreview() {
    AppTheme {
        StudentHomeScreen(
            account = PortalDirectory.resolve("2024-00123"),
            data = SampleStudentPortal,
            innerPadding = PaddingValues(),
            onOpenTab = {},
        )
    }
}

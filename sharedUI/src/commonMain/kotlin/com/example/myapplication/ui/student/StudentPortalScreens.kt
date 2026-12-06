package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.greetingName
import com.example.myapplication.portal.parseClockMinutes
import com.example.myapplication.portal.sessionDurationMinutes
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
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
import com.example.myapplication.ui.portal.WeekLoadStrip
import com.example.myapplication.ui.portal.WeeklyTimetableCanvas
import com.example.myapplication.ui.portal.computeDayMinutes
import com.example.myapplication.ui.portal.buildCourseCalendarEvent
import com.example.myapplication.ui.portal.buildStudentScheduleIcs
import com.example.myapplication.ui.portal.deriveInstitutionalEmail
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
    onOpenDocuments: (() -> Unit)? = null,
    onOpenCampusId: (() -> Unit)? = null,
) {
    val canViewSchedule = institution.supports(KoCapabilities.STUDENT_SCHEDULE)
    val canViewGrades = institution.supports(KoCapabilities.STUDENT_GRADES)
    val canViewFinance = institution.supports(KoCapabilities.STUDENT_FINANCE)
    val canViewAnnouncements = institution.supports(KoCapabilities.MODULE_ANNOUNCEMENTS)
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    var openNoticeTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllNotices by rememberSaveable { mutableStateOf(false) }
    var selectedCourseCode by rememberSaveable { mutableStateOf<String?>(null) }
    val todaySessions = data.sessionsFor(data.today)
    val todayMinutes = todaySessions.sumOf { (_, session) ->
        sessionDurationMinutes(session.start, session.end)
    }
    val nextSession = todaySessions.firstOrNull()
    val laterSessions = todaySessions.drop(1)
    val openNotice = data.announcements.firstOrNull { it.title == openNoticeTitle }
    val selectedCourse = data.courses.firstOrNull { it.code == selectedCourseCode }

    PortalPage(innerPadding) {
        // 1. Compact Greeting + Week Eyebrow
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${data.today.long}, ${data.monthLabel} ${data.dayDates[data.today] ?: ""} · Week ${data.termWeek} of ${data.termWeeks}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Hello, ${account.greetingName() ?: "student"}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground,
            )
        }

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
                        onClick = { onOpenTab(PortalTab.StudentGrades) },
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
                                    text = "TERM GWA",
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
                                text = data.formattedTermGwa ?: "—",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.onTertiaryContainer,
                                maxLines = 1,
                            )
                            Text(
                                text = "${data.academicStanding} · ${data.units}u",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (canViewFinance) {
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
                                    text = "BALANCE",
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
                                text = data.tuitionBalance,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = data.tuitionDue,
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
                                text = "Campus ID",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (onOpenDocuments != null) {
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

        // 4. Remaining Classes Today (only if more than the Hero class) + Latest 2 Notices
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
internal fun CourseDetailSheet(course: Course, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val instructorEmail = deriveInstitutionalEmail(course.instructor)
    val assessment = upcomingAssessmentFor(course.code)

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
                StatusPill(text = course.code, tone = StatusTone.Primary)
                Spacer(Modifier.width(8.dp))
                StatusPill(text = "${course.units} units", tone = StatusTone.Neutral)
                Spacer(Modifier.weight(1f))
                StatusPill(
                    text = "${assessment.title} · ${assessment.dueLabel}",
                    tone = StatusTone.Warning,
                )
            }
            Column {
                Text(text = course.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = course.instructor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "Midterm",
                    value = course.midtermRating,
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
                StatTile(
                    label = "Final",
                    value = course.finalRating,
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
                StatTile(
                    label = "Attendance",
                    value = "${course.attendancePercent}%",
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
            }

            if (course.sessions.isNotEmpty()) {
                GroupedCard {
                    course.sessions.forEachIndexed { idx, session ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                text = "${session.start} – ${session.end} · ${session.room}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Email",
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
                if (course.sessions.isNotEmpty()) {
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

private enum class StudentScheduleMode(val label: String) {
    Day("Day timeline"),
    Week("Week matrix"),
}

/** Clean schedule workspace: Day timeline with density ribbon vs interactive Week timetable matrix. */
@Composable
fun StudentScheduleScreen(data: StudentPortalData, innerPadding: PaddingValues) {
    val platformActions = rememberPlatformActions()
    var mode by rememberSaveable { mutableStateOf(StudentScheduleMode.Day) }
    var selectedDayName by rememberSaveable { mutableStateOf(data.today.name) }
    var selectedCourseCode by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDay = ClassDay.entries.firstOrNull { it.name == selectedDayName } ?: data.today
    val sessions = data.sessionsFor(selectedDay)
    val minutes = computeDayMinutes(sessions.map { it.second })
    val selectedCourse = data.courses.firstOrNull { it.code == selectedCourseCode }
    val colors = MaterialTheme.colorScheme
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
            KoButton(
                text = "Export",
                onClick = {
                    platformActions.exportIcsCalendar(
                        fileName = "koakademy-${data.section.lowercase()}.ics",
                        icsContent = buildStudentScheduleIcs(data),
                        shareTitle = "Export ${data.section} schedule (.ics)",
                    )
                },
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Small,
                leadingIcon = Icons.Outlined.CalendarToday,
            )
        }

        KoSegmentedTrack(
            items = StudentScheduleMode.entries,
            selected = mode,
            onSelect = { mode = it },
            label = { it.label },
        )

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
                                    val nextItem = sessions.getOrNull(index + 1)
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
                                        isNext = selectedDay == data.today && index == 0,
                                        isFirst = index == 0,
                                        isLast = index == sessions.lastIndex,
                                        badgeText = if (selectedDay == data.today && index == 0) "Next" else null,
                                        breakLabel = breakLabel,
                                        onClick = { selectedCourseCode = course.code },
                                    )
                                }
                            }
                        }
                    }

                    StudentScheduleMode.Week -> {
                        WeeklyTimetableCanvas(
                            blocks = timetableBlocks,
                            today = data.today,
                            onBlockClick = { code -> selectedCourseCode = code },
                        )
                    }
                }
            }
        }
    }

    selectedCourse?.let { course ->
        CourseDetailSheet(
            course = course,
            onDismiss = { selectedCourseCode = null },
        )
    }
}

/** Maps GWA to `[0f, 1f]` gauge fill: 1.00 = full on point scale, 100 = full on percent scale. */
internal fun ratingProgress(gpa: Double, higherIsBetter: Boolean = false): Float =
    if (higherIsBetter) {
        (gpa / 100.0).toFloat().coerceIn(0f, 1f)
    } else {
        ((5.0 - gpa) / 4.0).toFloat().coerceIn(0f, 1f)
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

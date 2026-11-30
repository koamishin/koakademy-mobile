package com.example.myapplication.ui.faculty

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.FacultyMessage
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.GradingItem
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.greetingName
import com.example.myapplication.portal.parseClockMinutes
import com.example.myapplication.portal.sessionDurationMinutes
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.portal.FACULTY_QUICK_REPLIES
import com.example.myapplication.ui.portal.buildAttendanceCsv
import com.example.myapplication.ui.portal.buildFacultyScheduleIcs
import com.example.myapplication.ui.portal.buildSectionCalendarEvent
import com.example.myapplication.ui.portal.deriveInstitutionalEmail
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.portal.AppAvatar
import com.example.myapplication.ui.portal.AvatarStack
import com.example.myapplication.ui.portal.BarMeter
import com.example.myapplication.ui.portal.DaySelector
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.HeroCard
import com.example.myapplication.ui.portal.HeroTone
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.ProgressRing
import com.example.myapplication.ui.portal.ScheduleDayRibbon
import com.example.myapplication.ui.portal.ScreenHeader
import com.example.myapplication.ui.portal.SectionTitle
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
import com.example.myapplication.ui.portal.formatDurationShort
import com.example.myapplication.ui.portal.formatGapLabel
import com.example.myapplication.ui.portal.formatMeetingDays
import com.example.myapplication.ui.portal.nextActiveDay
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.onHero
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val DeskQuickScores = listOf("1.00", "1.25", "1.50", "1.75", "2.00")

/**
 * Dedicated Faculty Teaching Desk: built around real classroom tasks (live attendance roll call,
 * 3-tile triage strip, inline Next-to-Grade action card, connected teaching timeline, and
 * interactive deadline checklist) with zero decorative charts or boarding-pass gimmicks.
 */
@Composable
fun FacultyHomeScreen(
    account: PortalAccount,
    data: FacultyPortalData,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit,
    onOpenSection: (String) -> Unit = {},
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    portalState: PortalSessionState = remember(account.id) { PortalSessionState() },
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit = portalState::updateGrade,
    onMarkRead: (String) -> Unit = portalState::markRead,
) {
    val canTrackAttendance = institution.supports(KoCapabilities.FACULTY_ATTENDANCE)
    val canGradeSubmissions = institution.supports(KoCapabilities.FACULTY_GRADING)
    val colors = MaterialTheme.colorScheme
    var selectedDayName by rememberSaveable { mutableStateOf(data.today.name) }
    var showAtRiskDialog by rememberSaveable { mutableStateOf(false) }
    var rollCallSectionCode by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDay = ClassDay.entries.firstOrNull { it.name == selectedDayName } ?: data.today
    val selectedSessions = data.sessionsFor(selectedDay)
    val teachingToday = data.sessionsFor(data.today)
    val nextTeaching = teachingToday.firstOrNull()
    val totalAtRisk = data.sections.sumOf { it.atRisk }
    val nextPending = data.gradingQueue.firstOrNull { it.status != GradingStatus.Returned }
    val firstUnread = data.messages.firstOrNull { it.unread }
    val rollCallSection = data.sections.firstOrNull { it.code == rollCallSectionCode }

    PortalPage(innerPadding) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${data.today.long} · ${data.department}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Good day, ${account.greetingName() ?: "Professor"}",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
            )
            Spacer(Modifier.height(10.dp))
            TermPulseBar(currentWeek = data.termWeek, totalWeeks = data.termWeeks)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = NotchShape,
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                if (nextTeaching != null) {
                    val (section, session) = nextTeaching
                    val presentCount = section.roster.count {
                        portalState.attendanceFor(section.code, it.id) == "Present"
                    }
                    val lateCount = section.roster.count {
                        portalState.attendanceFor(section.code, it.id) == "Late"
                    }
                    val absentCount = section.roster.count {
                        portalState.attendanceFor(section.code, it.id) == "Absent"
                    }
                    val rollTaken = presentCount + lateCount + absentCount > 0

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "NEXT CLASS · ${session.start} – ${session.end}",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        StatusPill(text = section.code, tone = StatusTone.Primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${session.room} · ${section.enrolled} students · ${section.graded}/${section.enrolled} graded",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (rollTaken) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Roll call saved: $presentCount present · $lateCount late · $absentCount absent",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (canTrackAttendance) {
                            Button(
                                onClick = { rollCallSectionCode = section.code },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.FactCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Roll call", maxLines = 1)
                            }
                        }
                        FilledTonalButton(
                            onClick = { onOpenSection(section.code) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Roster →", maxLines = 1)
                        }
                    }
                } else {
                    Text(
                        text = "TEACHING DESK",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(text = "No classes today", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${data.studentCount} students across ${data.sections.size} sections · Open for consultation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (canGradeSubmissions) {
                StatTile(
                    label = "To grade",
                    value = data.pendingGrading.toString(),
                    modifier = Modifier.weight(1f),
                    containerColor = colors.surfaceContainerLow,
                    onClick = { onOpenTab(PortalTab.FacultyGrading) },
                )
            }
            StatTile(
                label = "Unread",
                value = data.unreadMessages.toString(),
                modifier = Modifier.weight(1f),
                containerColor = colors.surfaceContainerLow,
                onClick = { onOpenTab(PortalTab.FacultyInbox) },
            )
            StatTile(
                label = "At risk",
                value = totalAtRisk.toString(),
                modifier = Modifier.weight(1f),
                containerColor = colors.errorContainer.copy(alpha = 0.78f),
                contentColor = colors.onErrorContainer,
                onClick = { showAtRiskDialog = true },
            )
        }

        if (canGradeSubmissions) {
            SectionTitle(
                text = "Next to grade",
                action = {
                    TextButton(onClick = { onOpenTab(PortalTab.FacultyGrading) }) {
                        Text("Queue (${data.gradingQueue.size}) →", maxLines = 1)
                    }
                },
            )
            NextToGradeDeskCard(
                item = nextPending,
                onUpdateGrade = onUpdateGrade,
                onOpenGrading = { onOpenTab(PortalTab.FacultyGrading) },
            )
        }

        SectionTitle(
            text = if (selectedDay == data.today) "Today's teaching" else "${selectedDay.long} schedule",
            action = {
                TextButton(onClick = { onOpenTab(PortalTab.FacultyClasses) }) {
                    Text("Week view →", maxLines = 1)
                }
            },
        )
        ScheduleDayRibbon(
            selectedDay = selectedDay,
            today = data.today,
            sessionCountFor = { day -> data.sessionsFor(day).size },
            onSelect = { selectedDayName = it.name },
        )

        if (selectedSessions.isEmpty()) {
            val nextDay = nextActiveDay(selectedDay) { data.sessionsFor(it).isNotEmpty() }
            GroupedCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = "No teaching sessions on ${selectedDay.long}. Consultation or prep day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    if (nextDay != null) {
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = { selectedDayName = nextDay.name },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Jump to ${nextDay.long} →", maxLines = 1)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                selectedSessions.forEachIndexed { index, (section, session) ->
                    val nextItem = selectedSessions.getOrNull(index + 1)
                    val gapMinutes = nextItem?.let {
                        parseClockMinutes(it.second.start) - parseClockMinutes(session.end)
                    } ?: 0
                    val breakLabel = if (gapMinutes >= 15) {
                        formatGapLabel(gapMinutes, "open · consultation")
                    } else {
                        null
                    }
                    TimelineSessionItem(
                        startTime = session.start,
                        endTime = session.end,
                        code = section.code,
                        title = section.title,
                        subtitle = "${session.room} · ${section.enrolled} students",
                        isNext = selectedDay == data.today && index == 0,
                        isFirst = index == 0,
                        isLast = index == selectedSessions.lastIndex,
                        badgeText = if (selectedDay == data.today && index == 0) "Next" else null,
                        breakLabel = breakLabel,
                        onClick = { onOpenSection(section.code) },
                    )
                }
            }
        }

        val doneCount = data.deadlines.count { it.label in portalState.completedDeadlines }
        SectionTitle(
            text = "Deadlines & notices",
            action = {
                Text(
                    text = "$doneCount/${data.deadlines.size} done",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            },
        )
        GroupedCard {
            data.deadlines.forEachIndexed { index, deadline ->
                if (index > 0) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                }
                val done = deadline.label in portalState.completedDeadlines
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { portalState.toggleDeadline(deadline.label) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (done) colors.primary else colors.outline,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deadline.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (done) colors.onSurfaceVariant else colors.onSurface,
                        )
                        Text(
                            text = deadline.due,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            if (firstUnread != null) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onMarkRead(firstUnread.subject)
                            onOpenTab(PortalTab.FacultyInbox)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MailOutline,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Unread · ${firstUnread.from}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                        )
                        Text(
                            text = firstUnread.subject,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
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

    rollCallSection?.let { section ->
        QuickRollCallSheet(
            section = section,
            portalState = portalState,
            onDismiss = { rollCallSectionCode = null },
        )
    }

    if (showAtRiskDialog) {
        AtRiskWatchSheet(
            data = data,
            onDismiss = { showAtRiskDialog = false },
            onOpenSection = { code ->
                showAtRiskDialog = false
                onOpenSection(code)
            },
        )
    }
}

@Composable
private fun NextToGradeDeskCard(
    item: GradingItem?,
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit,
    onOpenGrading: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (item == null) {
        GroupedCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "All submissions returned",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onOpenGrading) { Text("Review", maxLines = 1) }
            }
        }
        return
    }

    val itemKey = "${item.sectionCode}|${item.activity}|${item.student}"
    var pickedScore by rememberSaveable(itemKey) { mutableStateOf("1.50") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = item.sectionCode, tone = StatusTone.Primary)
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = item.status.label,
                    tone = if (item.status == GradingStatus.Draft) StatusTone.Neutral else StatusTone.Warning,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = item.submitted.removePrefix("Submitted "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(text = item.student, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${item.activity} · ${item.attachment}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.note,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DeskQuickScores.forEach { score ->
                    val picked = score == pickedScore
                    Surface(
                        onClick = { pickedScore = score },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) colors.primary else colors.surfaceContainerHigh,
                        contentColor = if (picked) colors.onPrimary else colors.onSurface,
                    ) {
                        Text(
                            text = score,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { onUpdateGrade(item, GradingStatus.Draft, "Rated $pickedScore") },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save draft", maxLines = 1)
                }
                Button(
                    onClick = { onUpdateGrade(item, GradingStatus.Returned, "Rated $pickedScore") },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Return grade", maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickRollCallSheet(
    section: FacultySection,
    portalState: PortalSessionState,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val present = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Present" }
    val late = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Late" }
    val absent = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Absent" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ROLL CALL · ${section.code}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                    )
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val slug = section.code.lowercase().replace(" ", "-")
                        platformActions.exportCsv(
                            fileName = "attendance-$slug.csv",
                            csvContent = buildAttendanceCsv(section) { id ->
                                portalState.attendanceFor(section.code, id)
                            },
                            shareTitle = "Export ${section.code} attendance CSV",
                        )
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = "Export attendance CSV",
                        tint = colors.primary,
                    )
                }
                FilledTonalButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        portalState.markAllPresent(section)
                    },
                ) {
                    Text("Mark all", maxLines = 1)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = "$present Present", tone = StatusTone.Success)
                StatusPill(text = "$late Late", tone = StatusTone.Warning)
                StatusPill(text = "$absent Absent", tone = StatusTone.Error)
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                section.roster.forEach { student ->
                    val status = portalState.attendanceFor(section.code, student.id)
                    val (badgeBg, badgeFg) = when (status) {
                        "Present" -> colors.tertiaryContainer to colors.onTertiaryContainer
                        "Late" -> colors.secondaryContainer to colors.onSecondaryContainer
                        "Absent" -> colors.errorContainer to colors.onErrorContainer
                        else -> colors.surfaceContainerHigh to colors.onSurfaceVariant
                    }
                    Surface(
                        onClick = { portalState.cycleAttendance(section.code, student.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppAvatar(
                                label = initialsOf(student.name),
                                size = 38.dp,
                                containerColor = colors.surfaceContainerHighest,
                                contentColor = colors.onSurface,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (student.standing == RosterStanding.AtRisk) {
                                        "${student.id} · At risk"
                                    } else {
                                        student.id
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (student.standing == RosterStanding.AtRisk) {
                                        colors.error
                                    } else {
                                        colors.onSurfaceVariant
                                    },
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badgeBg,
                                contentColor = badgeFg,
                            ) {
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AtRiskWatchSheet(
    data: FacultyPortalData,
    onDismiss: () -> Unit,
    onOpenSection: (String) -> Unit,
) {
    val flagged = data.sections.flatMap { section ->
        section.roster
            .filter { it.standing == RosterStanding.AtRisk }
            .map { section to it }
    }
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("At-risk watch", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Tap a student to open their section, or email directly",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = "${flagged.size} flagged",
                    tone = if (flagged.isEmpty()) StatusTone.Success else StatusTone.Error,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (flagged.isEmpty()) {
                    InfoNote("No students flagged at risk across your sections.")
                } else {
                    flagged.forEach { (section, student) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainer,
                            onClick = { onOpenSection(section.code) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppAvatar(
                                    label = initialsOf(student.name),
                                    size = 40.dp,
                                    containerColor = colors.errorContainer,
                                    contentColor = colors.onErrorContainer,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${section.code} · ${student.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primary,
                                    )
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "Rating ${student.rating} · ${student.attendancePercent}% att.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        platformActions.openEmail(
                                            email = deriveInstitutionalEmail(student.name),
                                            subject = "${section.code} — Attendance & Standing Check-in",
                                        )
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MailOutline,
                                        contentDescription = "Email ${student.name}",
                                        tint = colors.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Done")
            }
        }
    }
}

private enum class FacultyClassesMode(val label: String) {
    Sections("Sections"),
    Schedule("Week schedule"),
}

/** Assigned sections & revamped teaching schedule; tapping a section or block opens its roster. */
@Composable
fun FacultyClassesScreen(
    data: FacultyPortalData,
    innerPadding: PaddingValues,
    openSectionCode: String? = null,
    onOpenSectionCodeChange: (String?) -> Unit = {},
    portalState: PortalSessionState = remember { PortalSessionState() },
) {
    var localCode by rememberSaveable { mutableStateOf<String?>(null) }
    var mode by rememberSaveable { mutableStateOf(FacultyClassesMode.Sections) }
    var selectedDayName by rememberSaveable { mutableStateOf(data.today.name) }
    var rollCallSectionCode by rememberSaveable { mutableStateOf<String?>(null) }

    val activeCode = openSectionCode ?: localCode
    val openSection = data.sections.firstOrNull { it.code == activeCode }

    if (openSection != null) {
        SectionDetailScreen(
            section = openSection,
            portalState = portalState,
            innerPadding = innerPadding,
            onBack = {
                localCode = null
                onOpenSectionCodeChange(null)
            },
        )
        return
    }

    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val selectedDay = ClassDay.entries.firstOrNull { it.name == selectedDayName } ?: data.today
    val selectedSessions = data.sessionsFor(selectedDay)
    val rollCallSection = data.sections.firstOrNull { it.code == rollCallSectionCode }
    val timetableBlocks = data.sections.flatMapIndexed { secIndex, section ->
        section.sessions.map { session ->
            TimetableBlock(
                id = section.code,
                code = section.code,
                title = section.title,
                room = session.room,
                day = session.day,
                start = session.start,
                end = session.end,
                toneIndex = secIndex,
            )
        }
    }
    val minutesByDay = ClassDay.entries.associateWith { day ->
        computeDayMinutes(data.sessionsFor(day).map { it.second })
    }

    fun selectSection(code: String) {
        localCode = code
        onOpenSectionCodeChange(code)
    }

    PortalPage(innerPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScreenHeader(
                eyebrow = data.term,
                title = "Classes & schedule",
                subtitle = "${data.studentCount} students across ${data.sections.size} sections",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    platformActions.exportIcsCalendar(
                        fileName = "koakademy-faculty-schedule.ics",
                        icsContent = buildFacultyScheduleIcs(data),
                        shareTitle = "Export teaching schedule (.ics)",
                    )
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Export", maxLines = 1)
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            FacultyClassesMode.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == mode,
                    onClick = { mode = option },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = FacultyClassesMode.entries.size,
                    ),
                    label = { Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }

        AnimatedContent(targetState = mode, label = "facultyClassesMode") { currentMode ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (currentMode) {
                    FacultyClassesMode.Sections -> {
                        data.sections.forEach { section ->
                            val pattern = formatMeetingDays(section.sessions)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.extraLarge)
                                    .clickable { selectSection(section.code) },
                                shape = MaterialTheme.shapes.extraLarge,
                                color = colors.surfaceContainerLow,
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = section.code,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.primary,
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                StatusPill(text = pattern, tone = StatusTone.Neutral)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = section.title,
                                                style = MaterialTheme.typography.titleLarge,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "${section.schedule} · ${section.room}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        ProgressRing(
                                            progress = section.gradedFraction,
                                            diameter = 68.dp,
                                            strokeWidth = 7.dp,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "${(section.gradedFraction * 100).roundToInt()}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                )
                                                Text(
                                                    text = "graded",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(text = "Avg ${section.average}", tone = StatusTone.Primary)
                                        Spacer(Modifier.width(6.dp))
                                        if (section.atRisk > 0) {
                                            StatusPill(
                                                text = "${section.atRisk} at risk",
                                                tone = StatusTone.Error,
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        FilledTonalButton(
                                            onClick = { rollCallSectionCode = section.code },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            Text("Roll call", maxLines = 1)
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronRight,
                                            contentDescription = "Open roster",
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }

                        InfoNote(
                            "Sections are assigned by your department chair. Load changes go through the " +
                                "registrar before the add-drop deadline.",
                        )
                    }

                    FacultyClassesMode.Schedule -> {
                        WeeklyTimetableCanvas(
                            blocks = timetableBlocks,
                            today = data.today,
                            onBlockClick = ::selectSection,
                        )

                        WeekLoadStrip(
                            title = "TEACHING HOURS",
                            minutesByDay = minutesByDay,
                            selectedDay = selectedDay,
                            onSelectDay = { selectedDayName = it.name },
                        )

                        ScheduleDayRibbon(
                            selectedDay = selectedDay,
                            today = data.today,
                            sessionCountFor = { day -> data.sessionsFor(day).size },
                            onSelect = { selectedDayName = it.name },
                        )

                        if (selectedSessions.isEmpty()) {
                            GroupedCard {
                                Text(
                                    text = "No teaching sessions scheduled on ${selectedDay.long}. Open for research or consultation.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${selectedDay.long} timeline",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = formatDurationShort(computeDayMinutes(selectedSessions.map { it.second })),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Column(modifier = Modifier.fillMaxWidth()) {
                                selectedSessions.forEachIndexed { index, (section, session) ->
                                    val nextItem = selectedSessions.getOrNull(index + 1)
                                    val gapMinutes = nextItem?.let {
                                        parseClockMinutes(it.second.start) - parseClockMinutes(session.end)
                                    } ?: 0
                                    val breakLabel = if (gapMinutes >= 15) {
                                        formatGapLabel(gapMinutes, "open · consultation")
                                    } else {
                                        null
                                    }
                                    TimelineSessionItem(
                                        startTime = session.start,
                                        endTime = session.end,
                                        code = section.code,
                                        title = section.title,
                                        subtitle = "${session.room} · ${section.enrolled} students",
                                        isNext = selectedDay == data.today && index == 0,
                                        isFirst = index == 0,
                                        isLast = index == selectedSessions.lastIndex,
                                        badgeText = if (selectedDay == data.today && index == 0) "Next" else null,
                                        breakLabel = breakLabel,
                                        onClick = { selectSection(section.code) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rollCallSection?.let { section ->
        QuickRollCallSheet(
            section = section,
            portalState = portalState,
            onDismiss = { rollCallSectionCode = null },
        )
    }
}

@Composable
private fun SectionDetailScreen(
    section: FacultySection,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    var rosterQuery by rememberSaveable(section.code) { mutableStateOf("") }
    var rosterFilter by rememberSaveable(section.code) { mutableStateOf("All") }
    var selectedStudentId by rememberSaveable(section.code) { mutableStateOf<String?>(null) }
    val normalizedQuery = rosterQuery.trim().lowercase()
    val filteredRoster = section.roster.filter { student ->
        val matchesStanding = when (rosterFilter) {
            "Watch" -> student.standing == RosterStanding.Watch
            "At risk" -> student.standing == RosterStanding.AtRisk
            else -> true
        }
        val matchesQuery = normalizedQuery.isEmpty() ||
            student.name.lowercase().contains(normalizedQuery) ||
            student.id.lowercase().contains(normalizedQuery)
        matchesStanding && matchesQuery
    }
    val selectedStudent = section.roster.firstOrNull { it.id == selectedStudentId }

    PlatformBackHandler(onBack = onBack)

    PortalPage(innerPadding) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to classes",
                    tint = colors.onSurface,
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = section.code,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = {
                    val slug = section.code.lowercase().replace(" ", "-")
                    platformActions.exportCsv(
                        fileName = "roster-$slug.csv",
                        csvContent = buildAttendanceCsv(section) { id ->
                            portalState.attendanceFor(section.code, id)
                        },
                        shareTitle = "Export ${section.code} CSV",
                    )
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = "Export roster CSV",
                    tint = colors.primary,
                )
            }
            if (section.sessions.isNotEmpty()) {
                IconButton(
                    onClick = {
                        platformActions.addCalendarEvent(buildSectionCalendarEvent(section))
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Add section to calendar",
                        tint = colors.primary,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                label = "Enrolled",
                value = section.enrolled.toString(),
                modifier = Modifier.weight(1f),
            )
            StatTile(
                label = "Graded",
                value = section.graded.toString(),
                caption = "of ${section.enrolled}",
                modifier = Modifier.weight(1f),
            )
            StatTile(
                label = "At risk",
                value = section.atRisk.toString(),
                caption = "Attendance",
                modifier = Modifier.weight(1f),
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerLow,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon = Icons.Outlined.Schedule, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${section.schedule} · ${section.room}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "${section.program} · ${section.yearLevel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row {
                    Text(
                        text = "Grading progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${(section.gradedFraction * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface,
                    )
                }
                Spacer(Modifier.height(6.dp))
                BarMeter(progress = section.gradedFraction)
            }
        }

        SectionTitle(text = "Roster · ${filteredRoster.size} shown")
        OutlinedTextField(
            value = rosterQuery,
            onValueChange = { rosterQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = CircleShape,
            placeholder = { Text("Search student name or ID") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (rosterQuery.isNotEmpty()) {
                    IconButton(onClick = { rosterQuery = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear roster search")
                    }
                }
            },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("All", "Watch", "At risk").forEach { option ->
                val isSelected = rosterFilter == option
                FilterChip(
                    selected = isSelected,
                    onClick = { rosterFilter = option },
                    label = { Text(option) },
                    shape = RoundedCornerShape(percent = if (isSelected) 50 else 32),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colors.surfaceContainerLow,
                        labelColor = colors.onSurfaceVariant,
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary,
                    ),
                    border = null,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (filteredRoster.isEmpty()) {
                InfoNote("No students in this standing filter for ${section.code}.")
            } else {
                filteredRoster.forEach { student ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLow,
                        onClick = { selectedStudentId = student.id },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppAvatar(
                                label = initialsOf(student.name),
                                size = 42.dp,
                                containerColor = colors.surfaceContainerHigh,
                                contentColor = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${student.id} · ${student.attendancePercent}% attendance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = student.rating,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                StandingPill(standing = student.standing)
                            }
                        }
                    }
                }
            }
        }

        InfoNote(
            "Showing ${section.roster.size} of ${section.enrolled} students. The complete " +
                "roster and grade sheets are in the web panel.",
        )
    }

    selectedStudent?.let { student ->
        StudentRosterSheet(
            sectionCode = section.code,
            student = student,
            onClose = { selectedStudentId = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentRosterSheet(
    sectionCode: String,
    student: RosterStudent,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppAvatar(
                    label = initialsOf(student.name),
                    size = 50.dp,
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$sectionCode · ${student.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Text(text = student.name, style = MaterialTheme.typography.headlineSmall)
                }
                StandingPill(standing = student.standing)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "Current rating",
                    value = student.rating,
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
                StatTile(
                    label = "Attendance",
                    value = "${student.attendancePercent}%",
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        platformActions.openEmail(
                            email = deriveInstitutionalEmail(student.name),
                            subject = "$sectionCode — Academic Check-in (${student.id})",
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.MailOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Email student", maxLines = 1)
                }
                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
private fun StandingPill(standing: RosterStanding) {
    StatusPill(
        text = standing.label,
        tone = when (standing) {
            RosterStanding.Good -> StatusTone.Success
            RosterStanding.Watch -> StatusTone.Warning
            RosterStanding.AtRisk -> StatusTone.Error
        },
    )
}

/** The grading board: live search, section & status filters, a hero submission and the rest of the queue. */
@Composable
fun FacultyGradingScreen(
    data: FacultyPortalData,
    innerPadding: PaddingValues,
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit = { _, _, _ -> },
) {
    val colors = MaterialTheme.colorScheme
    val filters = listOf("All", "Awaiting", "Draft", "Returned")
    val sectionOptions = listOf("All sections") + data.sections.map { it.code }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sectionFilter by rememberSaveable { mutableStateOf("All sections") }
    var filter by rememberSaveable { mutableStateOf("All") }
    val normalizedSearch = searchQuery.trim().lowercase()
    val filtered = data.gradingQueue.filter { item ->
        val matchesStatus = when (filter) {
            "Awaiting" -> item.status == GradingStatus.Awaiting
            "Draft" -> item.status == GradingStatus.Draft
            "Returned" -> item.status == GradingStatus.Returned
            else -> true
        }
        val matchesSection = sectionFilter == "All sections" || item.sectionCode == sectionFilter
        val matchesQuery = normalizedSearch.isEmpty() ||
            item.student.lowercase().contains(normalizedSearch) ||
            item.activity.lowercase().contains(normalizedSearch) ||
            item.sectionCode.lowercase().contains(normalizedSearch)
        matchesStatus && matchesSection && matchesQuery
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var gradingTargetIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    val safeIndex = if (filtered.isEmpty()) 0 else index.coerceIn(0, filtered.lastIndex)

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = "Queue",
            title = "Grading",
            subtitle = "${data.gradingQueue.size} in the queue · ${data.pendingGrading} still open",
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                index = 0
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = CircleShape,
            placeholder = { Text("Search student, activity or section") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            searchQuery = ""
                            index = 0
                        },
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                    }
                }
            },
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEach { option ->
                    val isSelected = option == filter
                    val corner by animateFloatAsState(
                        targetValue = if (isSelected) 50f else 32f,
                        animationSpec = KoMotion.gentle,
                        label = "filterShape",
                    )
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            filter = option
                            index = 0
                        },
                        label = { Text(option) },
                        shape = RoundedCornerShape(percent = corner.roundToInt()),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.surfaceContainerLow,
                            labelColor = colors.onSurfaceVariant,
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary,
                        ),
                        border = null,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sectionOptions.forEach { sectionOption ->
                    val isSelected = sectionOption == sectionFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            sectionFilter = sectionOption
                            index = 0
                        },
                        label = { Text(sectionOption) },
                        shape = RoundedCornerShape(percent = if (isSelected) 50 else 32),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.surfaceContainerLow,
                            labelColor = colors.onSurfaceVariant,
                            selectedContainerColor = colors.secondaryContainer,
                            selectedLabelColor = colors.onSecondaryContainer,
                        ),
                        border = null,
                    )
                }
            }
        }

        SectionTitle(
            text = "Top of the stack",
            action = {
                if (filtered.isNotEmpty()) {
                    StatusPill(text = "${filtered.size} sheets")
                }
            },
        )

        if (filtered.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconBadge(icon = Icons.Outlined.AttachFile)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Nothing in this filter",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Pick another filter to see the rest of the queue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            FeaturedSubmission(
                item = filtered[safeIndex],
                position = safeIndex + 1,
                total = filtered.size,
                onPrevious = { index = (safeIndex - 1 + filtered.size) % filtered.size },
                onNext = { index = (safeIndex + 1) % filtered.size },
                onGrade = { gradingTargetIndex = safeIndex },
            )
        }

        SectionTitle(text = "Whole queue")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEachIndexed { itemIndex, item ->
                QueueCard(
                    item = item,
                    selected = itemIndex == safeIndex,
                    onClick = { index = itemIndex },
                )
            }
        }

        InfoNote(
            "Final grades close on Nov 20 at 5:00 PM. Late encoding requires a signed " +
                "request from your department chair.",
        )
    }

    val gradingTarget = gradingTargetIndex?.let { idx -> filtered.getOrNull(idx) }
    if (gradingTarget != null) {
        QuickGradeSheet(
            item = gradingTarget,
            onDismiss = { gradingTargetIndex = null },
            onSave = { status, note ->
                onUpdateGrade(gradingTarget, status, note)
                gradingTargetIndex = null
            },
        )
    }
}

@Composable
private fun FeaturedSubmission(
    item: GradingItem,
    position: Int,
    total: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onGrade: () -> Unit,
) {
    HeroCard(tone = HeroTone.Tertiary, shape = NotchShape) {
        val colors = MaterialTheme.colorScheme
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.sectionCode,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            StatusPill(text = item.status.label, tone = StatusTone.Neutral)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.activity,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAvatar(
                label = initialsOf(item.student),
                size = 42.dp,
                containerColor = colors.onTertiaryContainer.copy(alpha = 0.12f),
                contentColor = colors.onTertiaryContainer,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.student,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = item.submitted,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onTertiaryContainer.copy(alpha = 0.75f),
                )
            }
            FilledTonalButton(
                onClick = onGrade,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.onTertiaryContainer,
                    contentColor = colors.tertiaryContainer,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (item.status == GradingStatus.Returned) "Edit" else "Grade")
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = colors.onTertiaryContainer.copy(alpha = 0.08f),
            contentColor = colors.onTertiaryContainer,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AttachFile,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.attachment,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = item.note,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onTertiaryContainer.copy(alpha = 0.85f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = colors.onTertiaryContainer.copy(alpha = 0.15f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onPrevious,
                enabled = total > 1,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colors.onTertiaryContainer,
                    disabledContentColor = colors.onTertiaryContainer.copy(alpha = 0.4f),
                ),
            ) {
                Text("Previous")
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "$position / $total",
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onNext,
                enabled = total > 1,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colors.onTertiaryContainer,
                    disabledContentColor = colors.onTertiaryContainer.copy(alpha = 0.4f),
                ),
            ) {
                Text("Next")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun QuickGradeSheet(
    item: GradingItem,
    onDismiss: () -> Unit,
    onSave: (GradingStatus, String?) -> Unit,
) {
    val ratings = listOf("1.00", "1.25", "1.50", "1.75", "2.00", "2.25", "2.50", "2.75", "3.00", "5.00")
    var selectedRating by rememberSaveable(item.student, item.activity) { mutableStateOf("1.50") }
    var feedback by rememberSaveable(item.student, item.activity) { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = "${item.sectionCode} · ${item.student}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
                Text(text = item.activity, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${item.attachment} · ${item.submitted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select rating (1.00–5.00)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ratings.forEach { rating ->
                        val picked = selectedRating == rating
                        FilterChip(
                            selected = picked,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedRating = rating
                            },
                            label = { Text(rating) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surfaceContainerHigh,
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary,
                            ),
                            border = null,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = feedback,
                onValueChange = { feedback = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                label = { Text("Remarks (optional)") },
                placeholder = { Text("Brief feedback for ${item.student}") },
                maxLines = 3,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val remark = buildString {
                            append("Draft saved ($selectedRating)")
                            if (feedback.isNotBlank()) append(": ${feedback.trim()}")
                        }
                        onSave(GradingStatus.Draft, remark)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Save draft", maxLines = 1)
                }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val remark = buildString {
                            append("Returned with rating $selectedRating")
                            if (feedback.isNotBlank()) append(" — ${feedback.trim()}")
                        }
                        onSave(GradingStatus.Returned, remark)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Return grade", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun QueueCard(
    item: GradingItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (selected) colors.tertiaryContainer.copy(alpha = 0.55f) else colors.surfaceContainerLow,
        border = if (selected) BorderStroke(1.5.dp, colors.tertiary) else null,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(
                icon = Icons.Outlined.AttachFile,
                size = 38.dp,
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.activity,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${item.sectionCode} · ${item.student} · ${item.submitted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            GradingStatusPill(status = item.status)
        }
    }
}

@Composable
private fun GradingStatusPill(status: GradingStatus) {
    StatusPill(
        text = status.label,
        tone = when (status) {
            GradingStatus.Awaiting -> StatusTone.Warning
            GradingStatus.Draft -> StatusTone.Neutral
            GradingStatus.Returned -> StatusTone.Success
        },
    )
}

/** Institutional correspondence with an interactive reply sheet and quick-response templates. */
@Composable
fun FacultyInboxScreen(
    data: FacultyPortalData,
    innerPadding: PaddingValues,
    onMarkRead: (String) -> Unit = {},
    onMarkUnread: (String) -> Unit = {},
    sentRepliesFor: (String) -> List<String> = { emptyList() },
    onSendReply: (String, String) -> Unit = { _, _ -> },
) {
    var openSubject by rememberSaveable { mutableStateOf<String?>(null) }
    val openMessage = data.messages.firstOrNull { it.subject == openSubject }
    val unread = data.messages.count { it.unread }

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = "${data.messages.size} this term",
            title = "Inbox",
            subtitle = if (unread > 0) "$unread unread letters" else "All caught up",
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.messages.sortedByDescending { it.unread }.forEach { message ->
                MessageRow(
                    message = message,
                    hasReply = sentRepliesFor(message.subject).isNotEmpty(),
                    onClick = {
                        openSubject = message.subject
                        if (message.unread) onMarkRead(message.subject)
                    },
                )
            }
        }

        InfoNote("Tap any message to read and reply directly using custom text or quick templates.")
    }

    openMessage?.let { message ->
        FacultyMessageSheet(
            message = message,
            replies = sentRepliesFor(message.subject),
            onSendReply = { text -> onSendReply(message.subject, text) },
            onMarkUnread = {
                onMarkUnread(message.subject)
                openSubject = null
            },
            onDismiss = { openSubject = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FacultyMessageSheet(
    message: FacultyMessage,
    replies: List<String>,
    onSendReply: (String) -> Unit,
    onMarkUnread: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var draft by rememberSaveable(message.subject) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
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
                AppAvatar(
                    label = initialsOf(message.from),
                    size = 46.dp,
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${message.from} · ${message.fromRole}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Text(
                        text = message.sent,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onMarkUnread) {
                    Text("Mark unread", maxLines = 1)
                }
            }

            Text(text = message.subject, style = MaterialTheme.typography.headlineSmall)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainer,
            ) {
                Text(
                    text = message.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }

            if (replies.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your replies",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    replies.forEach { reply ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Text(
                                text = reply,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick reply",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FACULTY_QUICK_REPLIES.forEach { template ->
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                draft = template
                            },
                        ) {
                            Text(
                                text = template,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    placeholder = { Text("Write a reply to ${message.from}…") },
                    maxLines = 4,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Close")
                    }
                    Button(
                        onClick = {
                            if (draft.isNotBlank()) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSendReply(draft)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Send reply", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageRow(
    message: FacultyMessage,
    hasReply: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (message.unread) colors.secondaryContainer else colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AppAvatar(
                label = initialsOf(message.from),
                size = 42.dp,
                containerColor = if (message.unread) {
                    colors.onSecondaryContainer.copy(alpha = 0.10f)
                } else {
                    colors.surfaceContainerHigh
                },
                contentColor = if (message.unread) colors.onSecondaryContainer else colors.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = message.from,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (message.unread) colors.onSecondaryContainer else colors.primary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hasReply) {
                        StatusPill(text = "Replied", tone = StatusTone.Success)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = message.sent,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = message.subject,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = message.preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (message.unread) {
                    Spacer(Modifier.height(6.dp))
                    StatusPill(text = "Unread", tone = StatusTone.Primary)
                }
            }
        }
    }
}

/** One or two initials for avatar labels, skipping minor connectors like "of" or "the". */
internal fun initialsOf(name: String): String {
    val connectors = setOf("of", "the", "and", "for")
    val words = name.split(' ', ',').filter { it.isNotBlank() }
    val meaningful = words.filter { it.lowercase() !in connectors }.ifEmpty { words }
    val initials = meaningful.mapNotNull { part -> part.firstOrNull()?.uppercaseChar() }
    return initials.take(2).joinToString("").ifEmpty { "K" }
}

@Preview(name = "Faculty home")
@Composable
private fun FacultyHomePreview() {
    AppTheme {
        FacultyHomeScreen(
            account = PortalDirectory.resolve("F-2019-004"),
            data = SampleFacultyPortal,
            innerPadding = PaddingValues(),
            onOpenTab = {},
        )
    }
}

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.components.KoTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.ui.DownloadedClassAttachment
import com.example.myapplication.ui.FacultyAttendanceQrToken
import com.example.myapplication.ui.FacultyAttendanceRecordPayload
import com.example.myapplication.ui.FacultyAttendanceSessionRecord
import com.example.myapplication.ui.FacultyBulkGradeEntry
import com.example.myapplication.ui.GlobalSearchHit
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoJson
import com.example.myapplication.ui.KoWidgetBridge
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.LocalOpenRoleAiCopilot
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.LocalSyncFacultyCalendar
import com.example.myapplication.ui.bulkSaveFacultyTermGrades
import com.example.myapplication.ui.downloadFacultyClassAttachment
import com.example.myapplication.ui.ensureFacultyAttendanceSession
import com.example.myapplication.ui.fetchFacultyAttendanceSessions
import com.example.myapplication.ui.generateFacultyAttendanceQrToken
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.reviewFacultyAttendanceExcuse
import com.example.myapplication.ui.runFacultyBulkSubmissionAction
import com.example.myapplication.ui.saveFacultyAttendanceRecords
import com.example.myapplication.ui.searchFacultyGlobal
import com.example.myapplication.ui.sendFacultyIntervention
import com.example.myapplication.ui.toJsonText
import com.example.myapplication.ui.portal.KoAdaptiveTwoPane
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.StudentGradingPolicy
import com.example.myapplication.portal.formatDecimalPlaces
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
import com.example.myapplication.ui.portal.LocalPortalRefreshHandler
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
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * Generates dynamic quick-score chips from the section's [StudentGradingPolicy] (replacing the old
 * hardcoded Philippine 1.00–5.00 list). Works across `0–100%`, `1.00–5.00`, `0.00–4.00`, custom
 * numeric ranges, and `symbol` policies.
 */
internal fun generatePolicyQuickChips(policy: StudentGradingPolicy?): List<String> {
    val active = policy ?: StudentGradingPolicy()
    if (active.isSymbolScale) {
        return active.bands
            .sortedBy { it.sortOrder }
            .mapNotNull { it.symbol.takeIf(String::isNotBlank) }
            .distinct()
    }
    val min = active.numericMin
    val max = active.numericMax
    val span = (max - min).coerceAtLeast(0.0)
    if (span <= 0.0001) return listOf(active.formatNumber(min))

    val bandValues = active.bands.flatMap { b ->
        listOfNotNull(b.min, b.max)
    }.filter { it in (min - 0.0001)..(max + 0.0001) }

    val rawCandidates = if (span <= 5.5) {
        val step = if (span <= 4.5 && min == 0.0) 0.25 else 0.25
        val steps = buildList {
            var v = min
            while (v <= max + 0.0001) {
                add(v.coerceIn(min, max))
                v += step
            }
        }
        val combined = (steps + bandValues).distinctBy { active.formatNumber(it) }
        if (active.isHigherBetter) combined.sortedDescending() else combined.sorted()
    } else {
        val passingBound = active.passingThreshold
            ?: active.bands.filter { it.outcome.equals("pass", true) }
                .let { pass ->
                    if (active.isHigherBetter) pass.mapNotNull { it.min }.minOrNull()
                    else pass.mapNotNull { it.max }.maxOrNull()
                }
            ?: (min + 0.75 * span)
        val milestones = listOf(
            max,
            min + 0.95 * span,
            min + 0.90 * span,
            min + 0.85 * span,
            min + 0.80 * span,
            passingBound.coerceIn(min, max),
            min + 0.65 * span,
            min,
        )
        val combined = (milestones + bandValues).distinctBy { active.formatNumber(it) }
        if (active.isHigherBetter) combined.sortedDescending() else combined.sorted()
    }
    return rawCandidates.take(10).map { active.formatNumber(it) }
}

internal fun computePolicyWeightedAverage(
    componentValues: Map<String, Double?>,
    policy: StudentGradingPolicy,
): Double? {
    val comps = policy.components.sortedBy { it.sortOrder }
    if (comps.isEmpty()) return null
    var weightedSum = 0.0
    var enteredWeightSum = 0.0
    for (comp in comps) {
        val score = componentValues[comp.key]
        if (score == null) {
            if (comp.required) return null
            continue
        }
        weightedSum += score * (comp.weight / 100.0)
        enteredWeightSum += comp.weight
    }
    if (enteredWeightSum <= 0.0001) return null
    val avg = weightedSum / (enteredWeightSum / 100.0)
    val places = policy.decimalPlaces.coerceIn(0, 4)
    val factor = when (places) {
        0 -> 1.0
        1 -> 10.0
        2 -> 100.0
        3 -> 1000.0
        else -> 10000.0
    }
    return round(avg * factor) / factor
}

/**
 * Policy-driven grade value editor supporting symbol chips, 1.00–5.00 / 0.00–4.00 dynamic chips,
 * and 0–100% / custom numeric decimal input with inline range validation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PolicyGradeValueEditor(
    policy: StudentGradingPolicy?,
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Grade",
    enabled: Boolean = true,
) {
    val active = policy ?: StudentGradingPolicy()
    val colors = MaterialTheme.colorScheme
    val quickChips = remember(active) { generatePolicyQuickChips(active) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "$label · ${active.formatDisplayScale()} (${active.decimalPlaces} dec.)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
        )
        if (active.isSymbolScale) {
            val bands = active.bands.sortedBy { it.sortOrder }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                bands.forEach { band ->
                    val sym = band.symbol.takeIf { it.isNotBlank() } ?: return@forEach
                    val chipText = if (!band.label.isNullOrBlank()) "$sym · ${band.label}" else sym
                    KoMorphChip(
                        label = chipText,
                        selected = value.equals(sym, ignoreCase = true),
                        enabled = enabled,
                        onClick = { onValueChange(sym) },
                    )
                }
            }
        } else {
            val parsed = value.trim().toDoubleOrNull()
            val outOfRange = value.isNotBlank() && (
                parsed == null ||
                    parsed < active.numericMin - 0.0001 ||
                    parsed > active.numericMax + 0.0001
                )
            KoTextField(
                value = value,
                onValueChange = onValueChange,
                label = label,
                placeholder = "${active.formatNumber(active.numericMin)} – ${active.formatNumber(active.numericMax)}",
                isError = outOfRange,
                enabled = enabled,
                supportingText = if (outOfRange) {
                    "Must be between ${active.formatNumber(active.numericMin)} and ${active.formatNumber(active.numericMax)}"
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            if (quickChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    quickChips.forEach { chip ->
                        KoMorphChip(
                            label = chip,
                            selected = value.trim() == chip,
                            enabled = enabled,
                            onClick = { onValueChange(chip) },
                        )
                    }
                }
            }
        }
    }
}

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
    authToken: String? = null,
    portalState: PortalSessionState = remember(account.id) { PortalSessionState() },
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit = portalState::updateGrade,
    onMarkRead: (String) -> Unit = portalState::markRead,
    onSaveSubmissionGrade: ((item: GradingItem, points: Double?, feedback: String?, isExcused: Boolean, status: GradingStatus, onResult: (Result<String>) -> Unit) -> Unit)? = null,
) {
    val canTrackAttendance = institution.supports(KoCapabilities.FACULTY_ATTENDANCE)
    val canGradeSubmissions = institution.supports(KoCapabilities.FACULTY_GRADING)
    val openAiCopilot = LocalOpenRoleAiCopilot.current
    val syncFacultyCalendar = LocalSyncFacultyCalendar.current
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
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (openAiCopilot != null) {
                    KoMorphChip(
                        label = "Teaching Copilot",
                        icon = Icons.Outlined.AutoAwesome,
                        selected = false,
                        onClick = openAiCopilot,
                    )
                }
                if (syncFacultyCalendar != null) {
                    KoMorphChip(
                        label = "Sync to Calendar",
                        icon = Icons.Outlined.CalendarMonth,
                        selected = false,
                        onClick = syncFacultyCalendar,
                    )
                }
            }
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
                sectionPolicy = nextPending?.let { item ->
                    data.sections.firstOrNull { it.code == item.sectionCode }?.gradingPolicy
                },
                onUpdateGrade = onUpdateGrade,
                onSaveSubmissionGrade = onSaveSubmissionGrade,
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
            institution = institution,
            authToken = authToken,
            onDismiss = { rollCallSectionCode = null },
        )
    }

    if (showAtRiskDialog) {
        AtRiskWatchSheet(
            data = data,
            institution = institution,
            authToken = authToken,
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
    sectionPolicy: StudentGradingPolicy?,
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit,
    onSaveSubmissionGrade: ((item: GradingItem, points: Double?, feedback: String?, isExcused: Boolean, status: GradingStatus, onResult: (Result<String>) -> Unit) -> Unit)?,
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
    val maxPoints = item.totalPoints
    val hasRawPoints = item.postId != null && maxPoints != null && maxPoints > 0.0
    val chips = remember(itemKey, hasRawPoints, maxPoints, sectionPolicy) {
        if (hasRawPoints) {
            val max = maxPoints!!
            listOf(1.0, 0.9, 0.85, 0.8, 0.75).map { pct ->
                formatDecimalPlaces(max * pct, 1).removeSuffix(".0")
            }.distinct()
        } else {
            generatePolicyQuickChips(sectionPolicy).take(6)
        }
    }
    var pickedScore by rememberSaveable(itemKey) {
        mutableStateOf(
            item.points?.let { formatDecimalPlaces(it, 1).removeSuffix(".0") }
                ?: chips.getOrNull(1)
                ?: chips.firstOrNull().orEmpty(),
        )
    }
    var saving by remember(itemKey) { mutableStateOf(false) }
    var deskError by remember(itemKey) { mutableStateOf<String?>(null) }

    fun submitDeskGrade(targetStatus: GradingStatus) {
        deskError = null
        val parsedPoints = pickedScore.trim().toDoubleOrNull()
        if (hasRawPoints && maxPoints != null && (parsedPoints == null || parsedPoints < 0.0 || parsedPoints > maxPoints)) {
            deskError = "Enter points between 0 and ${formatDecimalPlaces(maxPoints, 1).removeSuffix(".0")}"
            return
        }
        if (onSaveSubmissionGrade != null && item.classId != null && item.postId != null) {
            saving = true
            onSaveSubmissionGrade(
                item,
                parsedPoints,
                "Rated $pickedScore",
                false,
                targetStatus,
            ) { result ->
                saving = false
                result.onFailure { err ->
                    deskError = err.message ?: "Failed to save grade"
                }
            }
        } else {
            onUpdateGrade(item, targetStatus, "Rated $pickedScore")
        }
    }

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
                chips.forEach { score ->
                    val picked = score == pickedScore
                    Surface(
                        onClick = { pickedScore = score },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) colors.primary else colors.surfaceContainerHigh,
                        contentColor = if (picked) colors.onPrimary else colors.onSurface,
                    ) {
                        Text(
                            text = if (hasRawPoints) "$score pts" else score,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (!deskError.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                KoErrorBanner(message = deskError!!)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { submitDeskGrade(GradingStatus.Draft) },
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save draft", maxLines = 1)
                }
                Button(
                    onClick = { submitDeskGrade(GradingStatus.Returned) },
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Return grade", maxLines = 1)
                }
            }
        }
    }
}

internal fun resolveExcuseAttachmentLabel(attachmentName: String?): String =
    attachmentName?.trim()?.takeIf { it.isNotEmpty() } ?: "View excuse attachment"

internal suspend fun openExcuseAttachmentAction(
    excuseId: Long,
    attachmentUrl: String?,
    attachmentName: String?,
    isOnline: Boolean,
    isBusy: Boolean,
    onSetDownloadingId: (Long?) -> Unit,
    onSetStatusBanner: (String?) -> Unit,
    onSetErrorBanner: (String?) -> Unit,
    downloadAttachment: suspend (url: String, fallbackName: String?) -> KoApiResult<DownloadedClassAttachment>,
    openDocument: (fileName: String, mimeType: String, bytes: ByteArray, onError: (String) -> Unit) -> Unit,
) {
    if (isBusy) return
    val cleanUrl = attachmentUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return
    if (!isOnline) {
        onSetStatusBanner(null)
        onSetErrorBanner("You're offline. Connect to inspect this excuse attachment.")
        return
    }
    val label = resolveExcuseAttachmentLabel(attachmentName)
    onSetErrorBanner(null)
    onSetStatusBanner("Downloading $label…")
    onSetDownloadingId(excuseId)
    try {
        when (val res = downloadAttachment(cleanUrl, attachmentName)) {
            is KoApiResult.Success -> {
                onSetStatusBanner(null)
                openDocument(res.value.fileName, res.value.mimeType, res.value.bytes) { openErr ->
                    onSetErrorBanner(openErr)
                }
            }
            is KoApiResult.Failure -> {
                onSetStatusBanner(null)
                onSetErrorBanner(res.message)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onSetStatusBanner(null)
        onSetErrorBanner(e.message?.takeIf { it.isNotBlank() } ?: "Could not open excuse attachment.")
    } finally {
        onSetDownloadingId(null)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun QuickRollCallSheet(
    section: FacultySection,
    portalState: PortalSessionState,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val openDocument = rememberDocumentOpener()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentRefresh = LocalSilentPortalRefresh.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sessionDate = remember { KoWidgetBridge.todayIsoDate() }
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank() && section.classId != null

    var activeSessionId by remember(section.code, sessionDate) { mutableStateOf<Long?>(null) }
    var loadingSaved by remember(section.code, sessionDate) { mutableStateOf(false) }
    var saving by remember(section.code, sessionDate) { mutableStateOf(false) }
    var statusBanner by remember(section.code, sessionDate) { mutableStateOf<String?>(null) }
    var errorBanner by remember(section.code, sessionDate) { mutableStateOf<String?>(null) }
    var qrToken by remember(section.code, sessionDate) { mutableStateOf<FacultyAttendanceQrToken?>(null) }
    var qrBusy by remember(section.code, sessionDate) { mutableStateOf(false) }
    var downloadingExcuseId by remember(section.code, sessionDate) { mutableStateOf<Long?>(null) }
    var reviewingExcuseId by remember(section.code, sessionDate) { mutableStateOf<Long?>(null) }
    var pendingExcuses by remember(section.code, sessionDate) {
        mutableStateOf<List<Triple<Long, String, FacultyAttendanceSessionRecord>>>(emptyList())
    }

    LaunchedEffect(isLive, section.classId, sessionDate) {
        val cid = section.classId ?: return@LaunchedEffect
        val token = authToken?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        if (!isLive || !platformActions.isNetworkAvailable()) return@LaunchedEffect
        loadingSaved = true
        when (val res = fetchFacultyAttendanceSessions(institution.serverUrl, token, cid, sessionDate = null, includeRecords = true)) {
            is KoApiResult.Success -> {
                pendingExcuses = res.value.flatMap { sess ->
                    sess.records
                        .filter { it.excuseStatus == "pending" && it.id > 0L }
                        .map { rec -> Triple(sess.id, sess.sessionDate, rec) }
                }
                val todaySess = res.value.firstOrNull { it.sessionDate.startsWith(sessionDate) }
                if (todaySess != null) {
                    activeSessionId = todaySess.id
                    val byEnrollment = section.roster.mapNotNull { s -> s.enrollmentId?.let { it to s.id } }.toMap()
                    val hydrated = linkedMapOf<String, String>()
                    todaySess.records.forEach { rec ->
                        val studentKey = byEnrollment[rec.enrollmentId]
                            ?: section.roster.firstOrNull { it.id == rec.studentId.toString() }?.id
                            ?: return@forEach
                        val uiLabel = when (rec.status.lowercase()) {
                            "present" -> "Present"
                            "late" -> "Late"
                            "absent" -> "Absent"
                            "excused" -> "Excused"
                            else -> return@forEach
                        }
                        hydrated[studentKey] = uiLabel
                    }
                    if (hydrated.isNotEmpty()) {
                        portalState.hydrateAttendance(section.code, hydrated)
                    }
                }
            }
            is KoApiResult.Failure -> Unit
        }
        loadingSaved = false
    }

    fun buildAttendancePayloads(): List<FacultyAttendanceRecordPayload> =
        section.roster.mapNotNull { student ->
            val enrollId = student.enrollmentId ?: return@mapNotNull null
            val raw = portalState.attendanceFor(section.code, student.id).lowercase()
            if (raw !in setOf("present", "late", "absent", "excused")) return@mapNotNull null
            FacultyAttendanceRecordPayload(enrollmentId = enrollId, status = raw)
        }

    fun serializeAttendanceRecords(records: List<FacultyAttendanceRecordPayload>): String =
        KoJson.Arr(
            records.map { r ->
                KoJson.Obj(
                    buildMap {
                        put("enrollment_id", KoJson.Num(r.enrollmentId.toString()))
                        put("status", KoJson.Str(r.status))
                        if (!r.remarks.isNullOrBlank()) put("remarks", KoJson.Str(r.remarks))
                    },
                )
            },
        ).toJsonText()

    fun persistRollCall() {
        val cid = section.classId
        val records = buildAttendancePayloads()
        if (records.isEmpty()) {
            errorBanner = "Mark at least one student before saving."
            return
        }
        errorBanner = null
        statusBanner = null
        if (!isLive || cid == null || authToken.isNullOrBlank()) {
            statusBanner = "Saved ${records.size} attendance mark${if (records.size == 1) "" else "s"} locally (demo)."
            return
        }
        if (!platformActions.isNetworkAvailable()) {
            mutationQueue?.enqueue(
                kind = OfflineMutationKind.FacultyAttendance,
                summary = "Roll call (${section.code} · $sessionDate): ${records.size} students",
                payload = mapOf(
                    "class_id" to cid.toString(),
                    "session_date" to sessionDate,
                    "session_id" to (activeSessionId?.toString() ?: ""),
                    "records_json" to serializeAttendanceRecords(records),
                ),
                dedupeKey = "att|$cid|$sessionDate",
            )
            statusBanner = "Offline — queued ${records.size} attendance marks for auto-sync."
            return
        }
        scope.launch {
            saving = true
            val sessId = activeSessionId ?: when (
                val sessRes = ensureFacultyAttendanceSession(
                    serverUrl = institution.serverUrl,
                    bearerToken = authToken,
                    classId = cid,
                    sessionDate = sessionDate,
                    topic = "${section.code} Session",
                )
            ) {
                is KoApiResult.Success -> {
                    activeSessionId = sessRes.value
                    sessRes.value
                }
                is KoApiResult.Failure -> {
                    mutationQueue?.enqueue(
                        kind = OfflineMutationKind.FacultyAttendance,
                        summary = "Roll call (${section.code} · $sessionDate): ${records.size} students",
                        payload = mapOf(
                            "class_id" to cid.toString(),
                            "session_date" to sessionDate,
                            "records_json" to serializeAttendanceRecords(records),
                        ),
                        dedupeKey = "att|$cid|$sessionDate",
                    )
                    errorBanner = "${sessRes.message} Queued offline for retry."
                    saving = false
                    return@launch
                }
            }
            when (
                val saveRes = saveFacultyAttendanceRecords(
                    serverUrl = institution.serverUrl,
                    bearerToken = authToken,
                    classId = cid,
                    sessionId = sessId,
                    records = records,
                )
            ) {
                is KoApiResult.Success -> {
                    statusBanner = saveRes.value
                    silentRefresh()
                }
                is KoApiResult.Failure -> {
                    if (saveRes.error?.httpStatus !in setOf(403, 404, 422)) {
                        mutationQueue?.enqueue(
                            kind = OfflineMutationKind.FacultyAttendance,
                            summary = "Roll call (${section.code} · $sessionDate): ${records.size} students",
                            payload = mapOf(
                                "class_id" to cid.toString(),
                                "session_date" to sessionDate,
                                "session_id" to sessId.toString(),
                                "records_json" to serializeAttendanceRecords(records),
                            ),
                            dedupeKey = "att|$cid|$sessionDate",
                        )
                        errorBanner = "${saveRes.message} Queued for sync."
                    } else {
                        errorBanner = saveRes.message
                    }
                }
            }
            saving = false
        }
    }

    fun launchQrRollCall() {
        val cid = section.classId ?: return
        val token = authToken?.takeIf { it.isNotBlank() } ?: return
        if (!isLive || qrBusy) return
        scope.launch {
            qrBusy = true
            errorBanner = null
            val sessId = activeSessionId ?: when (
                val sessRes = ensureFacultyAttendanceSession(
                    serverUrl = institution.serverUrl,
                    bearerToken = token,
                    classId = cid,
                    sessionDate = sessionDate,
                    topic = "${section.code} QR Check-In",
                )
            ) {
                is KoApiResult.Success -> {
                    activeSessionId = sessRes.value
                    sessRes.value
                }
                is KoApiResult.Failure -> {
                    errorBanner = sessRes.message
                    qrBusy = false
                    return@launch
                }
            }
            when (val qrRes = generateFacultyAttendanceQrToken(institution.serverUrl, token, cid, sessId, ttlSeconds = 180)) {
                is KoApiResult.Success -> qrToken = qrRes.value
                is KoApiResult.Failure -> errorBanner = qrRes.message
            }
            qrBusy = false
        }
    }

    val present = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Present" }
    val late = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Late" }
    val absent = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Absent" }
    val excused = section.roster.count { portalState.attendanceFor(section.code, it.id) == "Excused" }

    KoBottomSheet(
        onDismissRequest = { if (!saving) onDismiss() },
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
                        text = "ROLL CALL · ${section.code} · $sessionDate",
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
                if (isLive) {
                    IconButton(
                        onClick = { launchQrRollCall() },
                        enabled = !qrBusy,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = "Generate QR roll-call code",
                            tint = colors.primary,
                        )
                    }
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
                    enabled = !saving,
                ) {
                    Text("Mark all", maxLines = 1)
                }
            }

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPill(text = "$present Present", tone = StatusTone.Success)
                StatusPill(text = "$late Late", tone = StatusTone.Warning)
                StatusPill(text = "$absent Absent", tone = StatusTone.Error)
                StatusPill(text = "$excused Excused", tone = StatusTone.Primary)
            }

            qrToken?.let { qr ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STUDENT CHECK-IN CODE",
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                text = qr.code.chunked(3).joinToString(" "),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "Valid ${qr.ttlSeconds / 60} min · Share on projector or copy",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        TextButton(onClick = { platformActions.copyToClipboard("Roll-call code", qr.code) }) {
                            Text("Copy")
                        }
                        TextButton(onClick = { launchQrRollCall() }, enabled = !qrBusy) {
                            Text("Rotate")
                        }
                    }
                }
            }

            if (loadingSaved) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Loading saved marks for $sessionDate…",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (!statusBanner.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                InfoNote(statusBanner!!)
            }
            if (!errorBanner.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                KoErrorBanner(message = errorBanner!!, onDismiss = { errorBanner = null })
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pendingExcuses.isNotEmpty() && section.classId != null && !authToken.isNullOrBlank()) {
                    val cid = section.classId!!
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Pending Excuse Slips (${pendingExcuses.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            pendingExcuses.forEach { (excSessionId, excSessionDate, exc) ->
                                val stName = section.roster.firstOrNull { it.enrollmentId == exc.enrollmentId }?.name
                                    ?: "Student #${exc.studentId}"
                                val isDownloading = downloadingExcuseId == exc.id
                                val isReviewing = reviewingExcuseId == exc.id
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (excSessionDate.isNotBlank()) "$stName · $excSessionDate" else stName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    exc.excuseReason?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
                                    val attachmentUrl = exc.excuseAttachmentUrl?.trim()?.takeIf { it.isNotEmpty() }
                                    val attachmentLabel = resolveExcuseAttachmentLabel(exc.excuseAttachmentName)
                                    if (attachmentUrl != null) {
                                        Surface(
                                            onClick = {
                                                if (downloadingExcuseId != null || reviewingExcuseId == exc.id) return@Surface
                                                scope.launch {
                                                    openExcuseAttachmentAction(
                                                        excuseId = exc.id,
                                                        attachmentUrl = attachmentUrl,
                                                        attachmentName = exc.excuseAttachmentName,
                                                        isOnline = platformActions.isNetworkAvailable(),
                                                        isBusy = downloadingExcuseId != null || reviewingExcuseId == exc.id,
                                                        onSetDownloadingId = { downloadingExcuseId = it },
                                                        onSetStatusBanner = { statusBanner = it },
                                                        onSetErrorBanner = { errorBanner = it },
                                                        downloadAttachment = { url, fallbackName ->
                                                            downloadFacultyClassAttachment(
                                                                serverUrl = institution.serverUrl,
                                                                bearerToken = authToken,
                                                                attachmentUrl = url,
                                                                fallbackFileName = fallbackName,
                                                            )
                                                        },
                                                        openDocument = openDocument,
                                                    )
                                                }
                                            },
                                            enabled = downloadingExcuseId == null && reviewingExcuseId != exc.id,
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.surfaceContainerHigh,
                                            contentColor = colors.primary,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AttachFile,
                                                    contentDescription = null,
                                                    tint = colors.primary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Text(
                                                    text = if (isDownloading) "Opening $attachmentLabel…" else attachmentLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (isDownloading) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp,
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Download,
                                                        contentDescription = "Open excuse attachment",
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    } else if (!exc.excuseAttachmentName.isNullOrBlank()) {
                                        Text(
                                            text = "Attachment: ${exc.excuseAttachmentName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            enabled = reviewingExcuseId == null && !isDownloading,
                                            onClick = {
                                                if (reviewingExcuseId != null || downloadingExcuseId == exc.id) return@TextButton
                                                errorBanner = null
                                                reviewingExcuseId = exc.id
                                                scope.launch {
                                                    try {
                                                        when (val r = reviewFacultyAttendanceExcuse(institution.serverUrl, authToken, cid, excSessionId, exc.id, "approved")) {
                                                            is KoApiResult.Success -> {
                                                                statusBanner = r.value
                                                                pendingExcuses = pendingExcuses.filterNot { it.third.id == exc.id }
                                                                if (excSessionId == activeSessionId) {
                                                                    section.roster.firstOrNull { it.enrollmentId == exc.enrollmentId }?.let { st ->
                                                                        portalState.setAttendance(section.code, st.id, "Excused")
                                                                    }
                                                                }
                                                            }
                                                            is KoApiResult.Failure -> errorBanner = r.message
                                                        }
                                                    } catch (e: CancellationException) {
                                                        throw e
                                                    } catch (e: Exception) {
                                                        errorBanner = e.message?.takeIf { it.isNotBlank() } ?: "Could not review excuse slip."
                                                    } finally {
                                                        if (reviewingExcuseId == exc.id) reviewingExcuseId = null
                                                    }
                                                }
                                            },
                                        ) { Text(if (isReviewing) "Saving…" else "Approve Excuse") }
                                        TextButton(
                                            enabled = reviewingExcuseId == null && !isDownloading,
                                            onClick = {
                                                if (reviewingExcuseId != null || downloadingExcuseId == exc.id) return@TextButton
                                                errorBanner = null
                                                reviewingExcuseId = exc.id
                                                scope.launch {
                                                    try {
                                                        when (val r = reviewFacultyAttendanceExcuse(institution.serverUrl, authToken, cid, excSessionId, exc.id, "rejected")) {
                                                            is KoApiResult.Success -> {
                                                                statusBanner = r.value
                                                                pendingExcuses = pendingExcuses.filterNot { it.third.id == exc.id }
                                                            }
                                                            is KoApiResult.Failure -> errorBanner = r.message
                                                        }
                                                    } catch (e: CancellationException) {
                                                        throw e
                                                    } catch (e: Exception) {
                                                        errorBanner = e.message?.takeIf { it.isNotBlank() } ?: "Could not review excuse slip."
                                                    } finally {
                                                        if (reviewingExcuseId == exc.id) reviewingExcuseId = null
                                                    }
                                                }
                                            },
                                        ) { Text("Reject", color = colors.error) }
                                    }
                                }
                            }
                        }
                    }
                }
                section.roster.forEach { student ->
                    val status = portalState.attendanceFor(section.code, student.id)
                    val (badgeBg, badgeFg) = when (status) {
                        "Present" -> colors.tertiaryContainer to colors.onTertiaryContainer
                        "Late" -> colors.secondaryContainer to colors.onSecondaryContainer
                        "Absent" -> colors.errorContainer to colors.onErrorContainer
                        "Excused" -> colors.primaryContainer to colors.onPrimaryContainer
                        else -> colors.surfaceContainerHigh to colors.onSurfaceVariant
                    }
                    Surface(
                        onClick = {
                            if (!saving) portalState.cycleAttendance(section.code, student.id, includeExcused = true)
                        },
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

            Spacer(Modifier.height(14.dp))
            KoButton(
                text = "Save Roll Call",
                loadingText = "Saving roll call…",
                loading = saving,
                enabled = !saving,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    persistRollCall()
                },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AtRiskWatchSheet(
    data: FacultyPortalData,
    onDismiss: () -> Unit,
    onOpenSection: (String) -> Unit,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
) {
    val flagged = data.sections.flatMap { section ->
        section.roster
            .filter { it.standing == RosterStanding.AtRisk }
            .map { section to it }
    }
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    var interventionStatus by remember { mutableStateOf<String?>(null) }
    var sendingForId by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(
        onDismissRequest = onDismiss,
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
                                        text = buildString {
                                            append("Rating ${student.rating}")
                                            if (student.attendanceRecorded) {
                                                append(" · ${student.attendancePercent}% att.")
                                            }
                                            if (student.atRiskSignals.isNotEmpty()) {
                                                append(" · ${student.atRiskSignals.joinToString(", ")}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                if (isLive && section.classId != null && student.enrollmentId != null && !authToken.isNullOrBlank()) {
                                    TextButton(
                                        enabled = sendingForId != student.id,
                                        onClick = {
                                            sendingForId = student.id
                                            val cid = section.classId!!
                                            val eid = student.enrollmentId!!
                                            val signalSummary = student.atRiskSignals.joinToString(", ").ifBlank { "current class standing" }
                                            scope.launch {
                                                when (
                                                    val res = sendFacultyIntervention(
                                                        serverUrl = institution.serverUrl,
                                                        bearerToken = authToken,
                                                        classId = cid,
                                                        enrollmentId = eid,
                                                        category = if (student.absences >= 2) "attendance" else "grades",
                                                        message = "Hi ${student.name}, checking in regarding your $signalSummary in ${section.code}. Please message me or drop by office hours so we can build a catch-up plan.",
                                                    )
                                                ) {
                                                    is KoApiResult.Success -> interventionStatus = res.value
                                                    is KoApiResult.Failure -> interventionStatus = res.message
                                                }
                                                sendingForId = null
                                            }
                                        },
                                    ) {
                                        Text(if (sendingForId == student.id) "Sending…" else "Nudge")
                                    }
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
            interventionStatus?.let { msg ->
                InfoNote(msg)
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
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    onOpenClassWorkspace: (classId: Long, postId: Long?) -> Unit = { _, _ -> },
    onSaveEnrollmentGrade: ((section: FacultySection, student: RosterStudent, components: Map<String, Double?>, average: Double?, gradeSymbol: String?, remarks: String?, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onSubmitClassGrades: ((section: FacultySection, onResult: (Result<String>) -> Unit) -> Unit)? = null,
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
            institution = institution,
            authToken = authToken,
            onOpenClassWorkspace = onOpenClassWorkspace,
            onSaveEnrollmentGrade = onSaveEnrollmentGrade,
            onSubmitClassGrades = onSubmitClassGrades,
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

        KoSegmentedTrack(
            items = FacultyClassesMode.entries,
            selected = mode,
            onSelect = { mode = it },
            label = { it.label },
        )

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
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StatusPill(text = "Avg ${section.average}", tone = StatusTone.Primary)
                                        if (section.isShs) {
                                            StatusPill(text = "SHS", tone = StatusTone.Neutral)
                                        }
                                        if (section.atRisk > 0) {
                                            StatusPill(
                                                text = "${section.atRisk} at risk",
                                                tone = StatusTone.Error,
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        if (section.classId != null) {
                                            FilledTonalButton(
                                                onClick = { onOpenClassWorkspace(section.classId!!, null) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            ) {
                                                Text("Classwork", maxLines = 1)
                                            }
                                        }
                                        FilledTonalButton(
                                            onClick = { rollCallSectionCode = section.code },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            Text("Roll call", maxLines = 1)
                                        }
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
            institution = institution,
            authToken = authToken,
            onDismiss = { rollCallSectionCode = null },
        )
    }
}

@Composable
private fun SectionDetailScreen(
    section: FacultySection,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    onOpenClassWorkspace: (classId: Long, postId: Long?) -> Unit = { _, _ -> },
    onSaveEnrollmentGrade: ((section: FacultySection, student: RosterStudent, components: Map<String, Double?>, average: Double?, gradeSymbol: String?, remarks: String?, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onSubmitClassGrades: ((section: FacultySection, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    var rosterQuery by rememberSaveable(section.code) { mutableStateOf("") }
    var rosterFilter by rememberSaveable(section.code) { mutableStateOf("All") }
    var selectedStudentId by rememberSaveable(section.code) { mutableStateOf<String?>(null) }
    var showBulkPasteSheet by rememberSaveable(section.code) { mutableStateOf(false) }
    var submitGradesBusy by remember(section.code) { mutableStateOf(false) }
    var submitGradesMessage by remember(section.code) { mutableStateOf<String?>(null) }
    var submitGradesError by remember(section.code) { mutableStateOf<String?>(null) }
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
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
    val refreshSectionFromServer = LocalPortalRefreshHandler.current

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
            if (refreshSectionFromServer != null) {
                IconButton(onClick = refreshSectionFromServer) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh section & grading policy",
                        tint = colors.primary,
                    )
                }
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

        if (section.classId != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoButton(
                    text = "Classwork & Gradebook",
                    onClick = { onOpenClassWorkspace(section.classId!!, null) },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.AutoMirrored.Outlined.Assignment,
                    modifier = Modifier.weight(1f),
                )
                if (isLive && !section.isShs && !section.allGradesFinalized) {
                    KoButton(
                        text = "Bulk Paste",
                        onClick = { showBulkPasteSheet = true },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.UploadFile,
                    )
                }
            }
        }

        if (section.isShs) {
            InfoNote(
                "Official SHS term grades are managed through LIS. Use the Classwork Gradebook inside Classwork for formative tracking and export.",
            )
        } else if (section.allGradesFinalized) {
            InfoNote(
                "All official grades in this section are finalized and locked (${section.gradesFinalizedCount}/${section.gradesFinalizedTotal}).",
            )
        } else if (section.anyGradesFinalized) {
            InfoNote(
                "${section.gradesFinalizedCount} of ${section.gradesFinalizedTotal} enrollments are finalized and locked from editing.",
            )
        }

        section.gradingPolicy?.let { pol ->
            StatusPill(
                text = "${pol.name} · ${pol.formatDisplayScale()} (${pol.decimalPlaces} dec.)",
                tone = StatusTone.Primary,
            )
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
                    Column(modifier = Modifier.weight(1f)) {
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
                if (!section.isShs && !section.allGradesFinalized && section.classId != null && onSubmitClassGrades != null) {
                    Spacer(Modifier.height(12.dp))
                    KoButton(
                        text = "Submit Final Grades",
                        loadingText = "Submitting…",
                        loading = submitGradesBusy,
                        enabled = !submitGradesBusy,
                        onClick = {
                            submitGradesBusy = true
                            submitGradesError = null
                            submitGradesMessage = null
                            onSubmitClassGrades(section) { result ->
                                submitGradesBusy = false
                                result.onSuccess { msg -> submitGradesMessage = msg }
                                    .onFailure { err -> submitGradesError = err.message ?: "Failed to submit final grades." }
                            }
                        },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Small,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        submitGradesError?.let { KoErrorBanner(message = it) }
        submitGradesMessage?.let { InfoNote(it) }

        SectionTitle(text = "Roster · ${filteredRoster.size} shown")
        KoTextField(
            value = rosterQuery,
            onValueChange = { rosterQuery = it },
            placeholder = "Search student name or ID",
            leadingIcon = Icons.Outlined.Search,
            trailing = if (rosterQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { rosterQuery = "" }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear roster search", modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                null
            },
            singleLine = true,
            cornerRadius = 16.dp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("All", "Watch", "At risk").forEach { option ->
                KoMorphChip(
                    label = option,
                    selected = rosterFilter == option,
                    onClick = { rosterFilter = option },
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    if (student.isGradeLocked) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = "Locked",
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = if (student.attendanceRecorded) {
                                        buildString {
                                            append("${student.id} · ${student.attendancePercent}% att.")
                                            if (student.absences > 0) append(" (${student.absences} abs)")
                                        }
                                    } else {
                                        "${student.id} · No attendance yet"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = student.gradeSymbol ?: student.rating,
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
            "Tap any student to view or encode grades using ${section.gradingPolicy?.name ?: "the school grading policy"}.",
        )
    }

    selectedStudent?.let { student ->
        StudentRosterSheet(
            section = section,
            student = student,
            onSaveGrade = onSaveEnrollmentGrade,
            onClose = { selectedStudentId = null },
        )
    }

    if (showBulkPasteSheet && section.classId != null && !authToken.isNullOrBlank()) {
        BulkPasteTermGradesSheet(
            section = section,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            onSaved = { msg ->
                showBulkPasteSheet = false
                submitGradesMessage = msg
                refreshSectionFromServer?.invoke()
            },
            onDismiss = { showBulkPasteSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudentRosterSheet(
    section: FacultySection,
    student: RosterStudent,
    onSaveGrade: ((section: FacultySection, student: RosterStudent, components: Map<String, Double?>, average: Double?, gradeSymbol: String?, remarks: String?, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val policy = section.gradingPolicy ?: StudentGradingPolicy()
    val isReadOnly = section.isShs || student.isGradeLocked || section.classId == null || student.enrollmentId == null || onSaveGrade == null

    val componentInputs = remember(student.id, student.enrollmentId, policy) {
        mutableStateMapOf<String, String>().apply {
            policy.components.forEach { comp ->
                val initial = student.components[comp.key] ?: when (comp.key.lowercase()) {
                    "prelim" -> student.prelimGrade
                    "midterm" -> student.midtermGrade
                    "final", "finals" -> student.finalsGrade
                    else -> null
                }
                put(comp.key, initial?.let { policy.formatNumber(it) }.orEmpty())
            }
        }
    }
    var autoCalculate by remember(student.id, section.autoAverage) {
        mutableStateOf(section.autoAverage)
    }
    var manualAverageOrSymbol by remember(student.id, student.rating, student.gradeSymbol) {
        mutableStateOf(
            if (policy.isSymbolScale) {
                student.gradeSymbol ?: student.rating.takeIf { it != "—" }.orEmpty()
            } else {
                student.totalAverage?.let { policy.formatNumber(it) }
                    ?: student.rating.takeIf { it != "—" }.orEmpty()
            },
        )
    }
    var remarks by remember(student.id, student.remarks) {
        mutableStateOf(student.remarks.orEmpty())
    }
    var saving by remember(student.id) { mutableStateOf(false) }
    var saveError by remember(student.id) { mutableStateOf<String?>(null) }

    val parsedComponents = policy.components.associate { comp ->
        comp.key to componentInputs[comp.key]?.trim()?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
    }
    val hasComponentOutOfRange = policy.components.any { comp ->
        val raw = componentInputs[comp.key]?.trim().orEmpty()
        if (raw.isEmpty()) false else {
            val v = raw.toDoubleOrNull()
            v == null || v < policy.numericMin - 0.0001 || v > policy.numericMax + 0.0001
        }
    }
    val computedAvg = remember(parsedComponents.values.toList(), policy) {
        computePolicyWeightedAverage(parsedComponents, policy)
    }
    val effectiveNumericAverage = when {
        policy.isSymbolScale -> null
        policy.components.isNotEmpty() && autoCalculate -> computedAvg
        else -> manualAverageOrSymbol.trim().toDoubleOrNull()
    }
    val manualOutOfRange = !policy.isSymbolScale &&
        (!autoCalculate || policy.components.isEmpty()) &&
        manualAverageOrSymbol.trim().isNotEmpty() && (
            effectiveNumericAverage == null ||
                effectiveNumericAverage < policy.numericMin - 0.0001 ||
                effectiveNumericAverage > policy.numericMax + 0.0001
            )

    val previewLabel = when {
        policy.isSymbolScale -> manualAverageOrSymbol.takeIf { it.isNotBlank() } ?: "—"
        effectiveNumericAverage != null -> policy.formatNumber(effectiveNumericAverage)
        else -> "—"
    }
    val previewStanding = policy.evaluateStanding(previewLabel)

    KoBottomSheet(
        onDismissRequest = { if (!saving) onClose() },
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
                    label = initialsOf(student.name),
                    size = 50.dp,
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${section.code} · ${student.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Text(text = student.name, style = MaterialTheme.typography.headlineSmall)
                }
                StandingPill(standing = student.standing)
            }

            if (section.isShs) {
                InfoNote("SHS official grades are managed through LIS and cannot be edited here.")
            } else if (student.isVerified) {
                InfoNote("Verified by Registrar — this grade record is locked.")
            } else if (student.isFinalized) {
                InfoNote("Finalized — this grade record is locked.")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = if (policy.isSymbolScale) "Symbol" else "Computed",
                    value = previewLabel,
                    caption = previewStanding,
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
                StatTile(
                    label = "Attendance",
                    value = "${student.attendancePercent}%",
                    caption = student.gradeQualityPoints?.let { "QP ${policy.formatNumber(it)}" },
                    modifier = Modifier.weight(1f),
                    valueStyle = MaterialTheme.typography.titleLarge,
                )
            }

            if (!isReadOnly) {
                if (!policy.isSymbolScale && policy.components.isNotEmpty()) {
                    Text(
                        text = "Grade components (${policy.formatDisplayScale()})",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant,
                    )
                    policy.components.sortedBy { it.sortOrder }.forEach { comp ->
                        val raw = componentInputs[comp.key].orEmpty()
                        val parsed = raw.trim().toDoubleOrNull()
                        val bad = raw.isNotBlank() && (parsed == null || parsed < policy.numericMin - 0.0001 || parsed > policy.numericMax + 0.0001)
                        KoTextField(
                            value = raw,
                            onValueChange = {
                                componentInputs[comp.key] = it
                                saveError = null
                            },
                            label = "${comp.label} (${formatDecimalPlaces(comp.weight, 0)}%${if (comp.required) "" else " · optional"})",
                            placeholder = "${policy.formatNumber(policy.numericMin)} – ${policy.formatNumber(policy.numericMax)}",
                            isError = bad,
                            enabled = !saving,
                            supportingText = if (bad) {
                                "Must be between ${policy.formatNumber(policy.numericMin)} and ${policy.formatNumber(policy.numericMax)}"
                            } else {
                                null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                        )
                    }

                    KoSwitchRow(
                        title = "Auto-calculate average",
                        subtitle = if (autoCalculate) {
                            "Weighted across entered components (blank optional weights re-normalize)"
                        } else {
                            "Manual override enabled — enter final average below"
                        },
                        checked = autoCalculate,
                        onCheckedChange = { checked ->
                            autoCalculate = checked
                            if (!checked && manualAverageOrSymbol.isBlank() && computedAvg != null) {
                                manualAverageOrSymbol = policy.formatNumber(computedAvg)
                            }
                        },
                        enabled = !saving,
                    )
                }

                if (policy.isSymbolScale || !autoCalculate || policy.components.isEmpty()) {
                    PolicyGradeValueEditor(
                        policy = policy,
                        value = manualAverageOrSymbol,
                        onValueChange = {
                            manualAverageOrSymbol = it
                            saveError = null
                        },
                        label = if (policy.isSymbolScale) "Select Grade Symbol" else "Final Grade Override",
                        enabled = !saving,
                    )
                }

                KoTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = "Remarks (optional)",
                    placeholder = "Registrar / student notes",
                    enabled = !saving,
                    singleLine = true,
                )
            }

            if (!saveError.isNullOrBlank()) {
                KoErrorBanner(message = saveError!!)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        platformActions.openEmail(
                            email = deriveInstitutionalEmail(student.name),
                            subject = "${section.code} — Academic Check-in (${student.id})",
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.MailOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Email", maxLines = 1)
                }
                if (!isReadOnly) {
                    KoButton(
                        text = "Save grade",
                        loadingText = "Saving…",
                        loading = saving,
                        enabled = !saving && !hasComponentOutOfRange && !manualOutOfRange &&
                            (!policy.isSymbolScale || manualAverageOrSymbol.isNotBlank()),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            saving = true
                            saveError = null
                            val avgOverride = if (!policy.isSymbolScale && (!autoCalculate || policy.components.isEmpty())) {
                                effectiveNumericAverage
                            } else {
                                null
                            }
                            val symbolToSend = if (policy.isSymbolScale) manualAverageOrSymbol.trim() else null
                            onSaveGrade!!.invoke(
                                section,
                                student,
                                parsedComponents,
                                avgOverride,
                                symbolToSend,
                                remarks.trim().takeIf { it.isNotEmpty() },
                            ) { result ->
                                saving = false
                                result.onSuccess { onClose() }
                                    .onFailure { err -> saveError = err.message ?: "Failed to save grade." }
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                } else {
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

/** The grading board: live search, section & status filters, a hero submission, bulk actions, and SpeedGrader. */
@Composable
fun FacultyGradingScreen(
    data: FacultyPortalData,
    innerPadding: PaddingValues,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    onUpdateGrade: (GradingItem, GradingStatus, String?) -> Unit = { _, _, _ -> },
    onSaveSubmissionGrade: ((item: GradingItem, points: Double?, feedback: String?, isExcused: Boolean, status: GradingStatus, onResult: (Result<String>) -> Unit) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val silentRefresh = LocalSilentPortalRefresh.current
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    val filters = listOf("Ungraded", "All", "Awaiting", "Draft", "Returned")
    val sectionOptions = listOf("All sections") + data.sections.map { it.code }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sectionFilter by rememberSaveable { mutableStateOf("All sections") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var bulkBusy by remember { mutableStateOf(false) }
    var bulkStatus by remember { mutableStateOf<String?>(null) }
    var bulkError by remember { mutableStateOf<String?>(null) }
    val normalizedSearch = searchQuery.trim().lowercase()
    val filtered = data.gradingQueue.filter { item ->
        val matchesStatus = when (filter) {
            "Ungraded" -> item.status != GradingStatus.Returned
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

        KoTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                index = 0
            },
            placeholder = "Search student, activity or section",
            leadingIcon = Icons.Outlined.Search,
            trailing = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = {
                            searchQuery = ""
                            index = 0
                        },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                null
            },
            singleLine = true,
            cornerRadius = 16.dp,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEach { option ->
                    KoMorphChip(
                        label = option,
                        selected = option == filter,
                        onClick = {
                            filter = option
                            index = 0
                        },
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
                    KoMorphChip(
                        label = sectionOption,
                        selected = sectionOption == sectionFilter,
                        onClick = {
                            sectionFilter = sectionOption
                            index = 0
                        },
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
            val focusedItem = filtered[safeIndex]
            KoAdaptiveTwoPane(
                masterWeight = 0.45f,
                master = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle(text = "Whole queue")
                        filtered.forEachIndexed { itemIndex, item ->
                            QueueCard(
                                item = item,
                                selected = itemIndex == safeIndex,
                                onClick = { index = itemIndex },
                            )
                        }
                    }
                },
                detail = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeaturedSubmission(
                            item = focusedItem,
                            position = safeIndex + 1,
                            total = filtered.size,
                            onPrevious = { index = (safeIndex - 1 + filtered.size) % filtered.size },
                            onNext = { index = (safeIndex + 1) % filtered.size },
                            onGrade = { gradingTargetIndex = safeIndex },
                        )

                        if (isLive && focusedItem.classId != null && focusedItem.postId != null && !authToken.isNullOrBlank()) {
                            val fCid = focusedItem.classId!!
                            val fPid = focusedItem.postId!!
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    "excuse_missing" to "Excuse missing",
                                    "apply_default_score" to "Zero missing",
                                    "nudge_unsubmitted" to "Nudge unsubmitted",
                                    "apply_late_penalty" to "Late -10%",
                                ).forEach { (actionKey, label) ->
                                    KoMorphChip(
                                        label = label,
                                        selected = false,
                                        enabled = !bulkBusy,
                                        onClick = {
                                            scope.launch {
                                                bulkBusy = true
                                                bulkStatus = null
                                                bulkError = null
                                                when (
                                                    val res = runFacultyBulkSubmissionAction(
                                                        serverUrl = institution.serverUrl,
                                                        bearerToken = authToken,
                                                        classId = fCid,
                                                        postId = fPid,
                                                        action = actionKey,
                                                        defaultScore = if (actionKey == "apply_default_score") 0.0 else null,
                                                        penaltyPercent = if (actionKey == "apply_late_penalty") 10.0 else null,
                                                    )
                                                ) {
                                                    is KoApiResult.Success -> {
                                                        bulkStatus = res.value
                                                        silentRefresh()
                                                    }
                                                    is KoApiResult.Failure -> bulkError = res.message
                                                }
                                                bulkBusy = false
                                            }
                                        },
                                    )
                                }
                            }
                            if (!bulkStatus.isNullOrBlank()) InfoNote(bulkStatus!!)
                            if (!bulkError.isNullOrBlank()) {
                                KoErrorBanner(message = bulkError!!, onDismiss = { bulkError = null })
                            }
                        }
                    }
                },
            )
        }

        InfoNote(
            data.gradingDeadlineNotice?.takeIf { it.isNotBlank() }
                ?: "Encode and finalize grades before your department's published term cutoff.",
        )
    }

    val gradingTarget = gradingTargetIndex?.let { idx -> filtered.getOrNull(idx) }
    if (gradingTarget != null) {
        val currentIdx = gradingTargetIndex!!
        val nextUngradedIndexAfterReturn = resolveNextUngradedAfterSave(
            filtered = filtered,
            currentIdx = currentIdx,
            activeFilter = filter,
            newStatus = GradingStatus.Returned,
        )
        val targetSection = data.sections.firstOrNull { it.code == gradingTarget.sectionCode }
        QuickGradeSheet(
            item = gradingTarget,
            sectionPolicy = targetSection?.gradingPolicy,
            hasNextUngraded = nextUngradedIndexAfterReturn != null,
            onDismiss = { gradingTargetIndex = null },
            onSave = { points, feedback, isExcused, status, advanceToNext, onDone ->
                val finishSave: () -> Unit = {
                    val targetNext = if (advanceToNext) {
                        resolveNextUngradedAfterSave(
                            filtered = filtered,
                            currentIdx = currentIdx,
                            activeFilter = filter,
                            newStatus = status,
                        )
                    } else {
                        null
                    }
                    if (targetNext != null) {
                        index = targetNext
                        gradingTargetIndex = targetNext
                    } else {
                        gradingTargetIndex = null
                    }
                }
                if (onSaveSubmissionGrade != null && gradingTarget.classId != null && gradingTarget.postId != null) {
                    onSaveSubmissionGrade(
                        gradingTarget,
                        points,
                        feedback,
                        isExcused,
                        status,
                    ) { res ->
                        onDone(res)
                        if (res.isSuccess) {
                            finishSave()
                        }
                    }
                } else {
                    val remark = buildString {
                        if (isExcused) append("Marked excused")
                        else if (points != null) append("${if (status == GradingStatus.Draft) "Draft saved" else "Returned"} (${formatDecimalPlaces(points, targetSection?.gradingPolicy?.decimalPlaces ?: 2)})")
                        if (!feedback.isNullOrBlank()) {
                            if (isNotEmpty()) append(" — ")
                            append(feedback)
                        }
                    }.ifBlank { null }
                    onUpdateGrade(gradingTarget, status, remark)
                    onDone(Result.success("Saved"))
                    finishSave()
                }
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

private val SPEEDGRADER_COMMENT_BANK = listOf(
    "Great work!",
    "Clear & well-structured",
    "Show complete solution steps",
    "Add citations / references",
    "Late submission noted",
)

internal fun resolveNextUngradedAfterSave(
    filtered: List<GradingItem>,
    currentIdx: Int,
    activeFilter: String,
    newStatus: GradingStatus,
): Int? {
    if (currentIdx !in filtered.indices) return null
    val orderedCandidates = ((currentIdx + 1) until filtered.size) + (0 until currentIdx)
    val rawNext = orderedCandidates.firstOrNull { idx ->
        filtered[idx].status != GradingStatus.Returned
    } ?: return null
    val currentWillBeFilteredOut = when (activeFilter) {
        "Ungraded" -> newStatus == GradingStatus.Returned
        "Awaiting" -> newStatus != GradingStatus.Awaiting
        "Draft" -> newStatus != GradingStatus.Draft
        "Returned" -> newStatus != GradingStatus.Returned
        else -> false
    }
    return if (currentWillBeFilteredOut && rawNext > currentIdx) rawNext - 1 else rawNext
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun QuickGradeSheet(
    item: GradingItem,
    sectionPolicy: StudentGradingPolicy?,
    hasNextUngraded: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (points: Double?, feedback: String?, isExcused: Boolean, status: GradingStatus, advanceToNext: Boolean, onDone: (Result<String>) -> Unit) -> Unit,
) {
    val activePolicy = sectionPolicy ?: StudentGradingPolicy()
    val maxPoints = item.totalPoints
    val hasRawPoints = item.postId != null && maxPoints != null && maxPoints > 0.0
    val chips = remember(item, hasRawPoints, maxPoints, activePolicy) {
        if (hasRawPoints) {
            val max = maxPoints!!
            listOf(1.0, 0.9, 0.85, 0.8, 0.75, 0.5).map { pct ->
                formatDecimalPlaces(max * pct, 1).removeSuffix(".0")
            }.distinct()
        } else {
            generatePolicyQuickChips(activePolicy)
        }
    }
    val itemStateKey = "${item.submissionId ?: ""}|${item.sectionCode}|${item.student}|${item.activity}"
    var scoreText by rememberSaveable(itemStateKey) {
        mutableStateOf(
            item.points?.let { formatDecimalPlaces(it, if (hasRawPoints) 1 else activePolicy.decimalPlaces).removeSuffix(".0") }
                ?: chips.getOrNull(1)
                ?: chips.firstOrNull().orEmpty(),
        )
    }
    var isExcused by rememberSaveable(itemStateKey) { mutableStateOf(item.isExcused) }
    var feedback by rememberSaveable(itemStateKey) { mutableStateOf("") }
    var saving by remember(itemStateKey) { mutableStateOf(false) }
    var errorMsg by remember(itemStateKey) { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    val parsedScore = scoreText.trim().toDoubleOrNull()
    val outOfRange = !isExcused && scoreText.isNotBlank() && when {
        hasRawPoints && maxPoints != null -> parsedScore == null || parsedScore < 0.0 || parsedScore > maxPoints
        activePolicy.isSymbolScale -> false
        else -> parsedScore == null || parsedScore < activePolicy.numericMin - 0.0001 || parsedScore > activePolicy.numericMax + 0.0001
    }

    KoBottomSheet(
        onDismissRequest = { if (!saving) onDismiss() },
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

            if (item.postId != null) {
                KoSwitchRow(
                    title = "Mark Excused",
                    subtitle = "Excludes this item from the student's weighted average",
                    checked = isExcused,
                    onCheckedChange = { isExcused = it },
                    enabled = !saving,
                )
            }

            if (!isExcused) {
                if (hasRawPoints && maxPoints != null) {
                    val maxLabel = formatDecimalPlaces(maxPoints, 1).removeSuffix(".0")
                    KoTextField(
                        value = scoreText,
                        onValueChange = {
                            scoreText = it
                            errorMsg = null
                        },
                        label = "Points (max $maxLabel)",
                        placeholder = "0 – $maxLabel",
                        isError = outOfRange,
                        enabled = !saving,
                        supportingText = if (outOfRange) "Enter a score between 0 and $maxLabel" else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        chips.forEach { chip ->
                            KoMorphChip(
                                label = "$chip pts",
                                selected = scoreText.trim() == chip,
                                enabled = !saving,
                                onClick = { scoreText = chip },
                            )
                        }
                    }
                } else {
                    PolicyGradeValueEditor(
                        policy = activePolicy,
                        value = scoreText,
                        onValueChange = {
                            scoreText = it
                            errorMsg = null
                        },
                        label = "Score",
                        enabled = !saving,
                    )
                }
            }

            KoTextField(
                value = feedback,
                onValueChange = { feedback = it },
                label = "Feedback (optional)",
                placeholder = "Brief feedback for ${item.student}",
                enabled = !saving,
                singleLine = false,
                maxLines = 3,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SPEEDGRADER_COMMENT_BANK.forEach { snippet ->
                    KoMorphChip(
                        label = snippet,
                        selected = feedback.contains(snippet, ignoreCase = true),
                        enabled = !saving,
                        onClick = {
                            feedback = if (feedback.isBlank()) snippet else "$feedback $snippet"
                        },
                    )
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                KoErrorBanner(message = errorMsg!!)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Save draft",
                    enabled = !saving && !outOfRange,
                    onClick = {
                        saving = true
                        errorMsg = null
                        onSave(
                            if (isExcused) null else parsedScore,
                            feedback.trim().ifBlank { scoreText.trim().takeIf { !isExcused && activePolicy.isSymbolScale } },
                            isExcused,
                            GradingStatus.Draft,
                            false,
                        ) { res ->
                            saving = false
                            res.onFailure { err -> errorMsg = err.message ?: "Could not save draft." }
                        }
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Return grade",
                    loadingText = "Saving…",
                    loading = saving,
                    enabled = !saving && !outOfRange,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        saving = true
                        errorMsg = null
                        onSave(
                            if (isExcused) null else parsedScore,
                            feedback.trim().ifBlank { scoreText.trim().takeIf { !isExcused && activePolicy.isSymbolScale } },
                            isExcused,
                            GradingStatus.Returned,
                            false,
                        ) { res ->
                            saving = false
                            res.onFailure { err -> errorMsg = err.message ?: "Could not return grade." }
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
            }

            if (hasNextUngraded) {
                KoButton(
                    text = "Save & Next Ungraded",
                    loadingText = "Saving & loading next…",
                    loading = saving,
                    enabled = !saving && !outOfRange,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        saving = true
                        errorMsg = null
                        onSave(
                            if (isExcused) null else parsedScore,
                            feedback.trim().ifBlank { scoreText.trim().takeIf { !isExcused && activePolicy.isSymbolScale } },
                            isExcused,
                            GradingStatus.Returned,
                            true,
                        ) { res ->
                            saving = false
                            res.onFailure { err -> errorMsg = err.message ?: "Could not save grade." }
                        }
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                )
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
                KoTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = "Write a reply to ${message.from}…",
                    singleLine = false,
                    maxLines = 4,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KoButton(
                        text = "Close",
                        onClick = onDismiss,
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Send reply",
                        onClick = {
                            if (draft.isNotBlank()) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSendReply(draft)
                                draft = ""
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        enabled = draft.isNotBlank(),
                        leadingIcon = Icons.AutoMirrored.Outlined.Send,
                        modifier = Modifier.weight(1f),
                    )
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

/**
 * Spreadsheet-paste Bulk Term Grades sheet wired to `PATCH /api/class-enrollments/class/{classId}/bulk-grades`.
 * Accepts tab- or comma-separated lines: `student_id, prelim, midterm, finals` (or `student_id, grade`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BulkPasteTermGradesSheet(
    section: FacultySection,
    serverUrl: String,
    authToken: String,
    onSaved: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var rawText by rememberSaveable(section.code) { mutableStateOf("") }
    var targetPeriod by rememberSaveable(section.code) { mutableStateOf("finals") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val byStudentId = remember(section.roster) {
        section.roster.associateBy { it.id.trim().lowercase() }
    }
    val parsedEntries = remember(rawText, targetPeriod, byStudentId) {
        rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val cols = line.split('\t', ',').map { it.trim() }.filter { it.isNotEmpty() }
                if (cols.size < 2) return@mapNotNull null
                val student = byStudentId[cols[0].lowercase()] ?: return@mapNotNull null
                val enrollmentId = student.enrollmentId ?: return@mapNotNull null
                if (student.isGradeLocked) return@mapNotNull null
                if (cols.size >= 4) {
                    FacultyBulkGradeEntry(
                        enrollmentId = enrollmentId,
                        prelimGrade = cols[1].toDoubleOrNull(),
                        midtermGrade = cols[2].toDoubleOrNull(),
                        finalsGrade = cols[3].toDoubleOrNull(),
                    )
                } else {
                    val v = cols[1].toDoubleOrNull() ?: return@mapNotNull null
                    when (targetPeriod) {
                        "prelim" -> FacultyBulkGradeEntry(enrollmentId = enrollmentId, prelimGrade = v)
                        "midterm" -> FacultyBulkGradeEntry(enrollmentId = enrollmentId, midtermGrade = v)
                        else -> FacultyBulkGradeEntry(enrollmentId = enrollmentId, finalsGrade = v)
                    }
                }
            }
            .toList()
    }

    KoBottomSheet(onDismissRequest = { if (!busy) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Bulk Paste Grades · ${section.code}",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Paste rows from Excel or Google Sheets: student_id, grade (or student_id, prelim, midterm, finals).",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("prelim" to "Prelim", "midterm" to "Midterm", "finals" to "Finals").forEach { (key, label) ->
                    KoMorphChip(
                        label = label,
                        selected = targetPeriod == key,
                        enabled = !busy,
                        onClick = { targetPeriod = key },
                    )
                }
            }
            KoTextField(
                value = rawText,
                onValueChange = {
                    rawText = it
                    errorMsg = null
                },
                label = "CSV / TSV rows",
                placeholder = "2024-00123, 1.50\n2024-00124, 1.75",
                singleLine = false,
                maxLines = 8,
                enabled = !busy,
            )
            StatusPill(
                text = "${parsedEntries.size} unlocked student${if (parsedEntries.size == 1) "" else "s"} matched",
                tone = if (parsedEntries.isNotEmpty()) StatusTone.Success else StatusTone.Neutral,
            )
            if (!errorMsg.isNullOrBlank()) {
                KoErrorBanner(message = errorMsg!!)
            }
            KoButton(
                text = "Upload ${parsedEntries.size} Grades",
                loadingText = "Saving grades…",
                loading = busy,
                enabled = !busy && parsedEntries.isNotEmpty() && section.classId != null,
                onClick = {
                    val cid = section.classId ?: return@KoButton
                    scope.launch {
                        busy = true
                        errorMsg = null
                        when (val res = bulkSaveFacultyTermGrades(serverUrl, authToken, cid, parsedEntries)) {
                            is KoApiResult.Success -> onSaved(res.value)
                            is KoApiResult.Failure -> errorMsg = res.message
                        }
                        busy = false
                    }
                },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Faculty Global Search sheet backed by `GET /api/v1/faculty/search` (with instant local fallback).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyGlobalSearchSheet(
    data: FacultyPortalData,
    serverUrl: String,
    authToken: String?,
    isLive: Boolean,
    onOpenSection: (String) -> Unit,
    onOpenClassWorkspace: (classId: Long, postId: Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var serverHits by remember { mutableStateOf<List<GlobalSearchHit>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    val localHits = remember(query, data) {
        val q = query.trim().lowercase()
        if (q.length < 2) return@remember emptyList()
        buildList {
            data.sections.forEach { sec ->
                if (sec.code.lowercase().contains(q) || sec.title.lowercase().contains(q) || sec.room.lowercase().contains(q)) {
                    add(
                        GlobalSearchHit(
                            id = sec.code,
                            title = "${sec.code} · ${sec.title}",
                            subtitle = "${sec.enrolled} students · ${sec.schedule}",
                            category = "Class",
                            classId = sec.classId,
                        ),
                    )
                }
                sec.roster.forEach { st ->
                    if (st.name.lowercase().contains(q) || st.id.lowercase().contains(q)) {
                        add(
                            GlobalSearchHit(
                                id = "${sec.code}|${st.id}",
                                title = st.name,
                                subtitle = "${st.id} · ${sec.code} · ${st.rating}",
                                category = "Student",
                                classId = sec.classId,
                            ),
                        )
                    }
                }
            }
            data.gradingQueue.forEach { item ->
                if (item.activity.lowercase().contains(q) || item.student.lowercase().contains(q)) {
                    add(
                        GlobalSearchHit(
                            id = "${item.sectionCode}|${item.activity}|${item.student}",
                            title = item.activity,
                            subtitle = "${item.sectionCode} · ${item.student} (${item.status.label})",
                            category = "Submission",
                            classId = item.classId,
                            postId = item.postId,
                        ),
                    )
                }
            }
        }.take(20)
    }

    LaunchedEffect(query, isLive, serverUrl, authToken) {
        val clean = query.trim()
        if (!isLive || authToken.isNullOrBlank() || clean.length < 2) {
            serverHits = emptyList()
            searching = false
            return@LaunchedEffect
        }
        searching = true
        searchFacultyGlobal(serverUrl, authToken, clean)
            .onSuccess { serverHits = it }
            .onFailure { serverHits = emptyList() }
        searching = false
    }

    val hits = if (serverHits.isNotEmpty()) serverHits else localHits

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Search faculty portal", style = MaterialTheme.typography.headlineSmall)
            KoTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Classes, students, assignments…",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
            )
            if (searching) {
                Text(
                    text = "Searching server…",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (query.trim().length < 2) {
                    InfoNote("Type at least 2 characters to search across your sections, rosters, and classwork posts.")
                } else if (hits.isEmpty() && !searching) {
                    InfoNote("No matching classes, students, or posts found.")
                } else {
                    hits.forEach { hit ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainer,
                            onClick = {
                                val matchingSection = data.sections.firstOrNull {
                                    (hit.classId != null && it.classId == hit.classId) || hit.id.startsWith(it.code)
                                }
                                if (hit.postId != null && hit.classId != null) {
                                    onOpenClassWorkspace(hit.classId, hit.postId)
                                } else if (matchingSection != null) {
                                    onOpenSection(matchingSection.code)
                                } else if (hit.classId != null) {
                                    onOpenClassWorkspace(hit.classId, null)
                                }
                                onDismiss()
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hit.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = hit.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                StatusPill(text = hit.category, tone = StatusTone.Primary)
                            }
                        }
                    }
                }
            }
        }
    }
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

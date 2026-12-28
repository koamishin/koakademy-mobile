package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.ui.CalendarDeadlineEventSpec
import com.example.myapplication.ui.DeviceCalendarAccount
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.appendDeadlineEventsToIcs
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.portal.buildStudentRecurringSeries
import com.example.myapplication.ui.portal.buildStudentScheduleIcs
import com.example.myapplication.ui.portal.computeStudentScheduleSyncHash
import com.example.myapplication.ui.portal.studentScheduleTermKey
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.launch

private val ReminderOptions = listOf(
    0 to "None",
    10 to "10m",
    15 to "15m",
    30 to "30m",
)

/**
 * Calm Material 3 Expressive bottom sheet for syncing the student's current semester schedule
 * into Google Calendar or any configured default calendar on the device via Android CalendarContract.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleCalendarSyncSheet(
    data: StudentPortalData,
    preferences: AppPreferences,
    platformActions: PlatformActions,
    onSyncStateChanged: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val termKey = remember(data) { studentScheduleTermKey(data) }
    val series = remember(data) { buildStudentRecurringSeries(data) }
    val totalWeeklyMeetings = remember(series) { series.sumOf { it.days.size } }
    val deadlineSpecs = remember(data.dueSoon) {
        data.dueSoon.mapNotNull { item ->
            val iso = item.dueAt?.takeIf { it.isNotBlank() }
                ?: item.dueDate?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            CalendarDeadlineEventSpec(
                eventKey = "${item.classId}-${item.postId}",
                title = item.title,
                courseCode = item.subjectCode,
                description = if (item.section.isNotBlank()) "Section ${item.section}" else "",
                dueAtIso = iso,
                totalPoints = item.totalPoints,
                postTypeLabel = item.type.label,
            )
        }
    }

    var hasPermission by remember { mutableStateOf(platformActions.hasCalendarPermission()) }
    var calendars by remember { mutableStateOf<List<DeviceCalendarAccount>>(emptyList()) }
    var loadingCalendars by remember { mutableStateOf(false) }
    var selectedCalendarId by remember { mutableLongStateOf(preferences.calendarTargetId) }
    var reminderMinutes by remember { mutableIntStateOf(preferences.calendarReminderMinutes) }
    var autoSyncEnabled by remember { mutableStateOf(preferences.calendarAutoSyncEnabled) }
    var includeDeadlines by remember { mutableStateOf(true) }
    val scheduleHash = remember(data, includeDeadlines) {
        computeStudentScheduleSyncHash(data, includeDeadlines = includeDeadlines)
    }
    var syncing by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    var syncedTermKey by remember { mutableStateOf(preferences.calendarSyncedTermKey) }
    var syncedHash by remember { mutableStateOf(preferences.calendarSyncedHash) }
    var lastSyncedLabel by remember { mutableStateOf(preferences.calendarLastSyncedLabel) }

    val isSyncedThisTerm = syncedTermKey == termKey && !syncedHash.isNullOrBlank()
    val isUpToDate = isSyncedThisTerm && syncedHash == scheduleHash

    fun loadCalendars() {
        loadingCalendars = true
        scope.launch {
            val found = platformActions.listWritableCalendars()
            calendars = found
            if (found.isNotEmpty() && found.none { it.id == selectedCalendarId }) {
                selectedCalendarId = found.first().id
                preferences.calendarTargetId = selectedCalendarId
            }
            loadingCalendars = false
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            loadCalendars()
        }
    }

    fun executeSync() {
        if (syncing || removing) return
        val activeDeadlines = if (includeDeadlines) deadlineSpecs else emptyList()
        if (series.isEmpty() && activeDeadlines.isEmpty()) {
            feedbackIsError = true
            feedbackMessage = "No scheduled classes or deadlines to sync for this semester."
            return
        }
        syncing = true
        feedbackMessage = null
        scope.launch {
            val result = platformActions.syncSemesterScheduleToCalendar(
                termKey = termKey,
                termLabel = data.term,
                series = series,
                targetCalendarId = selectedCalendarId.takeIf { it > 0L },
                reminderMinutes = reminderMinutes,
                termStartDateIso = data.termStartDate,
                deadlines = activeDeadlines,
            )
            result.onSuccess { summary ->
                preferences.calendarTargetId = summary.calendarId
                preferences.calendarReminderMinutes = reminderMinutes
                preferences.calendarAutoSyncEnabled = autoSyncEnabled
                preferences.calendarSyncedTermKey = termKey
                preferences.calendarSyncedHash = scheduleHash
                preferences.calendarLastSyncedLabel = summary.syncedAtLabel

                selectedCalendarId = summary.calendarId
                syncedTermKey = termKey
                syncedHash = scheduleHash
                lastSyncedLabel = summary.syncedAtLabel
                feedbackIsError = false
                feedbackMessage = buildString {
                    append("Synced ${summary.totalSyncedSeries} events to ${summary.calendarLabel}")
                    if (activeDeadlines.isNotEmpty()) append(" (incl. ${activeDeadlines.size} deadline${if (activeDeadlines.size == 1) "" else "s"})")
                    if (summary.removed > 0) append(" (${summary.removed} old removed)")
                }
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSyncStateChanged()
            }.onFailure { err ->
                feedbackIsError = true
                feedbackMessage = err.message ?: "Unable to sync schedule to calendar."
            }
            syncing = false
        }
    }

    KoBottomSheet(onDismissRequest = { if (!syncing && !removing) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Editorial Header
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "CALENDAR SYNC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Sync semester schedule",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                val endNote = data.termEndDate?.takeIf { it.isNotBlank() }?.let { " · Ends $it" }.orEmpty()
                Text(
                    text = "${data.termShort} · ${data.section} · ${data.courses.size} courses ($totalWeeklyMeetings weekly meetings)$endNote",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }

            // Status / Feedback Banner
            AnimatedVisibility(
                visible = !feedbackMessage.isNullOrBlank(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                feedbackMessage?.let { msg ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (feedbackIsError) colors.errorContainer else colors.tertiaryContainer,
                        contentColor = if (feedbackIsError) colors.onErrorContainer else colors.onTertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (feedbackIsError) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Destination Calendar Picker (Google Calendar / Default Device Calendar)
            if (!hasPermission) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotchShape,
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = SquircleShape,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Google Calendar or phone default",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Grant calendar access to pick which calendar receives your classes. KoAkademy only updates or removes its own class blocks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        KoButton(
                            text = "Grant access & choose calendar",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                platformActions.requestCalendarPermission { granted ->
                                    hasPermission = granted
                                    if (!granted) {
                                        feedbackIsError = true
                                        feedbackMessage = "Calendar permission was declined. You can still share an .ics file below."
                                    } else {
                                        feedbackMessage = null
                                    }
                                }
                            },
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.EventRepeat,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Destination calendar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (loadingCalendars) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "Checking calendars on this device…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    } else if (calendars.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Text(
                                text = "No writable calendar found on this device. Use Share .ics file below to import externally.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        calendars.forEach { cal ->
                            val isSelected = cal.id == selectedCalendarId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(if (isSelected) NotchShape else RoundedCornerShape(20.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCalendarId = cal.id
                                        preferences.calendarTargetId = cal.id
                                    },
                                shape = if (isSelected) NotchShape else RoundedCornerShape(20.dp),
                                color = if (isSelected) colors.primaryContainer.copy(alpha = 0.55f) else colors.surfaceContainerLow,
                                border = if (isSelected) BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.5f)) else null,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        shape = SquircleShape,
                                        color = if (isSelected) colors.primary else colors.surfaceContainerHigh,
                                        contentColor = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (cal.isGoogle) Icons.Outlined.CloudSync else Icons.Outlined.CalendarMonth,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cal.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = cal.providerSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isSelected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.primary,
                                            contentColor = colors.onPrimary,
                                            modifier = Modifier.size(22.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = "Selected",
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Class Reminder Lead Time Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsNone,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Class reminder",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReminderOptions.forEach { (mins, label) ->
                        KoMorphChip(
                            label = if (mins == 0) label else "$label before",
                            selected = reminderMinutes == mins,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                reminderMinutes = mins
                                preferences.calendarReminderMinutes = mins
                            },
                        )
                    }
                }
            }

            // Auto-Update Toggle Row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = !autoSyncEnabled
                            autoSyncEnabled = next
                            preferences.calendarAutoSyncEnabled = next
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Keep updated automatically",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Refresh calendar events automatically if rooms or class times change.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = autoSyncEnabled,
                        onCheckedChange = { checked ->
                            autoSyncEnabled = checked
                            preferences.calendarAutoSyncEnabled = checked
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                    )
                }
            }

            // Classwork Deadlines Toggle Row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = deadlineSpecs.isNotEmpty()) {
                            includeDeadlines = !includeDeadlines
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Include assignment deadlines",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (deadlineSpecs.isNotEmpty()) {
                                "${deadlineSpecs.size} upcoming deadline${if (deadlineSpecs.size == 1) "" else "s"} from your enrolled classes"
                            } else {
                                "No upcoming classwork deadlines right now"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = includeDeadlines && deadlineSpecs.isNotEmpty(),
                        enabled = deadlineSpecs.isNotEmpty(),
                        onCheckedChange = { checked ->
                            includeDeadlines = checked
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                    )
                }
            }

            // Primary Sync Button (once permission is granted)
            if (hasPermission && calendars.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    KoButton(
                        text = when {
                            syncing -> "Syncing classes…"
                            isSyncedThisTerm && !isUpToDate -> "Sync schedule updates"
                            isUpToDate -> "Re-sync to Calendar"
                            else -> "Sync to Calendar"
                        },
                        onClick = ::executeSync,
                        enabled = !syncing && !removing && (series.isNotEmpty() || (includeDeadlines && deadlineSpecs.isNotEmpty())),
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        leadingIcon = if (isUpToDate) Icons.Outlined.EventAvailable else Icons.Outlined.EventRepeat,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    lastSyncedLabel?.takeIf { isSyncedThisTerm && it.isNotBlank() }?.let { syncedAt ->
                        Text(
                            text = "Last synced · $syncedAt",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }

            // Secondary Actions: Remove Synced Events + Share .ics File
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (hasPermission && isSyncedThisTerm) {
                    KoButton(
                        text = if (removing) "Removing…" else "Remove synced",
                        onClick = {
                            if (removing || syncing) return@KoButton
                            removing = true
                            feedbackMessage = null
                            scope.launch {
                                val res = platformActions.removeSyncedSemesterSchedule(termKey)
                                res.onSuccess { count ->
                                    preferences.calendarSyncedTermKey = null
                                    preferences.calendarSyncedHash = null
                                    preferences.calendarLastSyncedLabel = null
                                    syncedTermKey = null
                                    syncedHash = null
                                    lastSyncedLabel = null
                                    feedbackIsError = false
                                    feedbackMessage = if (count > 0) {
                                        "Removed $count synced class series from your calendar."
                                    } else {
                                        "Synced schedule cleared."
                                    }
                                    onSyncStateChanged()
                                }.onFailure { err ->
                                    feedbackIsError = true
                                    feedbackMessage = err.message ?: "Unable to remove synced events."
                                }
                                removing = false
                            }
                        },
                        enabled = !removing && !syncing,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        modifier = Modifier.weight(1f),
                    )
                }
                KoButton(
                    text = "Share .ics",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val baseIcs = buildStudentScheduleIcs(data, reminderMinutes = reminderMinutes)
                        val fullIcs = if (includeDeadlines && deadlineSpecs.isNotEmpty()) {
                            appendDeadlineEventsToIcs(baseIcs, deadlineSpecs, reminderMinutes = reminderMinutes)
                        } else {
                            baseIcs
                        }
                        platformActions.exportIcsCalendar(
                            fileName = "koakademy-${data.section.lowercase()}.ics",
                            icsContent = fullIcs,
                            shareTitle = "Share ${data.section} schedule (.ics)",
                        )
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

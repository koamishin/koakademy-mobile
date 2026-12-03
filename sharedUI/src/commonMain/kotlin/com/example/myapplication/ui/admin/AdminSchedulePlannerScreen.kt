package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminRoomScheduleSummary
import com.example.myapplication.portal.AdminScheduleCreatePayload
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminScheduleUpdatePayload
import com.example.myapplication.portal.countRoomActiveSlots
import com.example.myapplication.portal.detectLocalScheduleConflict
import com.example.myapplication.portal.formatSchedule24To12
import com.example.myapplication.portal.normalizeScheduleDay
import com.example.myapplication.portal.parseScheduleTimeMinutes
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.SampleAdminClassesList
import com.example.myapplication.ui.SampleAdminRoomScheduleSummaries
import com.example.myapplication.ui.SampleAdminScheduleRecords
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoDestructiveConfirmDialog
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.createAdminSchedule
import com.example.myapplication.ui.deleteAdminSchedule
import com.example.myapplication.ui.fetchAdminRoomSchedules
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.searchAdminClasses
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.updateAdminSchedule
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class TimetableViewMode(val label: String) {
    ByRoom("By Room"),
    BySubject("By Subject"),
}

private enum class TimetableDisplayLayout(val label: String) {
    Grid("Grid"),
    List("List"),
}

private enum class DeliveryModeOption(val label: String, val apiValue: String) {
    FaceToFace("Face to Face", "face_to_face"),
    OnlineSync("Online Sync", "online_synchronous"),
    OnlineAsync("Online", "online"),
}

private val PlannerDaysFilter = listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val PlannerWeekdays = listOf(
    "Mon" to "Monday",
    "Tue" to "Tuesday",
    "Wed" to "Wednesday",
    "Thu" to "Thursday",
    "Fri" to "Friday",
    "Sat" to "Saturday",
)
private val TimeSlotPresets = listOf(
    Triple("7:30–9:00 AM", "07:30", "09:00"),
    Triple("9:00–10:30 AM", "09:00", "10:30"),
    Triple("10:30–12:00 PM", "10:30", "12:00"),
    Triple("1:00–2:30 PM", "13:00", "14:30"),
    Triple("2:30–4:00 PM", "14:30", "16:00"),
    Triple("4:00–5:30 PM", "16:00", "17:30"),
)

/**
 * TAB 3 — ADMIN VISUAL TIMETABLE PLANNER:
 * Material 3 Expressive weekly visual timetable grid (hours × Mon–Sat columns) + optional compact list view.
 * Admins can inspect schedules **By Room** or **By Subject**, and tap any time block to edit day, time, room,
 * or delivery mode with live room-conflict detection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSchedulePlannerScreen(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var viewMode by remember { mutableStateOf(TimetableViewMode.ByRoom) }
    var displayLayout by remember { mutableStateOf(TimetableDisplayLayout.Grid) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectCode by remember { mutableStateOf("All") }
    val dayFilter = portalState.adminScheduleDayFilter
    var loading by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    val fallbackRooms = remember(data.rooms) {
        if (data.rooms.isNotEmpty() && !institution.isDemo) {
            data.rooms.map {
                AdminRoomScheduleSummary(
                    id = it.id,
                    name = it.name,
                    building = it.building,
                    type = it.type,
                    capacity = it.capacity,
                    isActive = it.isActive,
                    slotsCount = it.classesCount,
                )
            }
        } else {
            SampleAdminRoomScheduleSummaries
        }
    }

    var rooms by remember(isLive, fallbackRooms) { mutableStateOf(if (isLive) fallbackRooms else SampleAdminRoomScheduleSummaries) }
    var schedules by remember(isLive) { mutableStateOf(if (isLive) emptyList() else SampleAdminScheduleRecords) }
    var availableClasses by remember(isLive) { mutableStateOf(if (isLive) emptyList<AdminClassSnapshot>() else SampleAdminClassesList) }
    var selectedRoomId by remember(rooms) { mutableStateOf(rooms.firstOrNull()?.id.orEmpty()) }
    var editingSchedule by remember { mutableStateOf<AdminScheduleRecord?>(null) }
    var showAddSlotSheet by remember { mutableStateOf(false) }

    fun loadRoomSchedules() {
        if (!isLive) return
        scope.launch {
            loading = true
            fetchAdminRoomSchedules(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                roomId = "",
                query = "",
                day = "All",
            ).onSuccess { payload ->
                if (payload.rooms.isNotEmpty()) {
                    rooms = payload.rooms
                    if (selectedRoomId.isBlank() || payload.rooms.none { it.id == selectedRoomId }) {
                        selectedRoomId = payload.rooms.first().id
                    }
                }
                schedules = payload.schedules
            }.onFailure { err ->
                banner = err.message
            }
            loading = false
        }
    }

    fun openAddSlotSheet() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        showAddSlotSheet = true
        if (isLive && availableClasses.isEmpty()) {
            scope.launch {
                searchAdminClasses(institution.serverUrl, authToken.orEmpty(), "")
                    .onSuccess { if (it.isNotEmpty()) availableClasses = it }
            }
        }
    }

    LaunchedEffect(isLive) {
        if (isLive) loadRoomSchedules()
    }

    val roomSlotCounts = remember(schedules) {
        countRoomActiveSlots(schedules)
    }
    val roomsWithCounts = remember(rooms, roomSlotCounts) {
        rooms.map { r -> r.copy(slotsCount = roomSlotCounts[r.id] ?: 0) }
    }
    val subjectCodes = remember(schedules) {
        listOf("All") + schedules.map { it.subjectCode }.distinct().sorted()
    }
    val needle = searchQuery.trim().lowercase()

    PortalPage(
        innerPadding = innerPadding,
        onRefresh = if (isLive) {
            { loadRoomSchedules() }
        } else {
            null
        },
    ) {
        // 1. Editorial Header + Add Slot + Grid / List Layout Toggle Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Timetable",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
                Text(
                    text = "${roomsWithCounts.size} rooms · ${schedules.size} class slots",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { openAddSlotSheet() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add schedule slot", modifier = Modifier.size(15.dp))
                    Text("Slot", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                shape = CircleShape,
                color = colors.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TimetableDisplayLayout.entries.forEach { layout ->
                        val active = displayLayout == layout
                        Surface(
                            shape = CircleShape,
                            color = if (active) colors.primary else Color.Transparent,
                            contentColor = if (active) colors.onPrimary else colors.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    displayLayout = layout
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (layout == TimetableDisplayLayout.Grid) Icons.Outlined.CalendarViewWeek else Icons.AutoMirrored.Outlined.ViewList,
                                    contentDescription = layout.label,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(layout.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Material 3 Expressive Connected Mode Switcher: By Room | By Subject
        KoSegmentedTrack(
            items = TimetableViewMode.entries,
            selected = viewMode,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewMode = it
            },
            label = { it.label },
        )

        // 3. Feedback Banner
        AnimatedVisibility(
            visible = !banner.isNullOrBlank(),
            enter = fadeIn(tween(160)) + expandVertically(),
            exit = fadeOut(tween(120)) + shrinkVertically(),
        ) {
            banner?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { banner = null }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // 4. Unified Search Field (instant in-memory filtering keeps room slot counts & conflict detection intact)
        KoTextField(
            value = searchQuery,
            onValueChange = { next -> searchQuery = next },
            placeholder = when (viewMode) {
                TimetableViewMode.ByRoom -> "Filter rooms, subjects, or instructors…"
                TimetableViewMode.BySubject -> "Find subject code, title, section, or faculty…"
            },
            leadingIcon = Icons.Outlined.Search,
            singleLine = true,
        )

        if (loading && schedules.isEmpty()) {
            KoRecordSkeletonList(count = 4)
        } else if (loading) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Loading schedules…", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        // 5. Mode Content (Visual Weekly Timetable Grid by default, or List)
        AnimatedContent(
            targetState = Triple(viewMode, displayLayout, dayFilter),
            transitionSpec = {
                (fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)) { it / 24 }) togetherWith
                    fadeOut(tween(100))
            },
            label = "adminTimetableMode",
        ) { (mode, layout, activeDayFilter) ->
            when (mode) {
                TimetableViewMode.ByRoom -> {
                    val visibleRooms = roomsWithCounts.filter { rm ->
                        needle.isEmpty() ||
                            rm.name.lowercase().contains(needle) ||
                            rm.building.lowercase().contains(needle) ||
                            rm.type.lowercase().contains(needle) ||
                            schedules.any { it.roomId == rm.id && matchesScheduleNeedle(it, needle) }
                    }
                    val activeRoom = visibleRooms.firstOrNull { it.id == selectedRoomId } ?: visibleRooms.firstOrNull()
                    val roomAllSlots = schedules
                        .filter { s ->
                            val matchesRoom = activeRoom != null && (s.roomId == activeRoom.id || s.roomName.equals(activeRoom.name, true))
                            val matchesQ = needle.isEmpty() ||
                                (activeRoom?.name?.lowercase()?.contains(needle) == true) ||
                                matchesScheduleNeedle(s, needle)
                            matchesRoom && matchesQ
                        }
                        .sortedBy { scheduleSortKey(it) }

                    val dayFilteredSlots = roomAllSlots.filter { s ->
                        activeDayFilter.equals("All", true) ||
                            s.day.startsWith(activeDayFilter, true) ||
                            s.dayShort.equals(activeDayFilter, true)
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val twoPane = maxWidth >= 760.dp
                        if (visibleRooms.isEmpty()) {
                            EmptyTimetableCard(
                                title = "No matching rooms",
                                subtitle = "Try another room name, building, or switch to By Subject view.",
                            )
                        } else if (twoPane) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                // Left Pane: Vertical Room Picker List
                                Column(
                                    modifier = Modifier.width(248.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "ROOMS (${visibleRooms.size})",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = colors.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    visibleRooms.forEach { room ->
                                        RoomSelectorChipCard(
                                            room = room,
                                            selected = activeRoom?.id == room.id,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedRoomId = room.id
                                            },
                                        )
                                    }
                                }
                                // Right Pane: Day filter + Weekly Timetable / Slots
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    DayFilterChipRow(
                                        activeDay = activeDayFilter,
                                        onSelectDay = { day ->
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            portalState.adminScheduleDayFilter = day
                                        },
                                    )
                                    if (layout == TimetableDisplayLayout.Grid) {
                                        val totalHours = roomAllSlots.sumOf { slotDurationHours(it) }
                                        WeeklyTimetableGridCard(
                                            title = activeRoom?.name ?: "Room Timetable",
                                            subtitle = activeRoom?.let { "${it.building} · ${it.capacity} seats · ${formatHoursLabel(totalHours)}/wk" }.orEmpty(),
                                            slots = dayFilteredSlots,
                                            focusedDay = activeDayFilter,
                                            showRoomInsideBlock = false,
                                            onTapSlot = { editingSchedule = it },
                                        )
                                    } else if (dayFilteredSlots.isEmpty()) {
                                        EmptyTimetableCard(
                                            title = "Room is open",
                                            subtitle = if (activeDayFilter == "All") {
                                                "No classes are scheduled in ${activeRoom?.name ?: "this room"} right now."
                                            } else {
                                                "${activeRoom?.name ?: "This room"} has no scheduled classes on $activeDayFilter."
                                            },
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            dayFilteredSlots.forEach { slot ->
                                                EditableScheduleSlotCard(
                                                    schedule = slot,
                                                    showRoomName = false,
                                                    onEdit = { editingSchedule = slot },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Horizontal Room Selector Strip
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(visibleRooms, key = { it.id }) { room ->
                                        RoomSelectorChipCard(
                                            room = room,
                                            selected = activeRoom?.id == room.id,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedRoomId = room.id
                                            },
                                        )
                                    }
                                }

                                // Day Filter Strip
                                DayFilterChipRow(
                                    activeDay = activeDayFilter,
                                    onSelectDay = { day ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        portalState.adminScheduleDayFilter = day
                                    },
                                )

                                if (layout == TimetableDisplayLayout.Grid) {
                                    val totalHours = roomAllSlots.sumOf { slotDurationHours(it) }
                                    WeeklyTimetableGridCard(
                                        title = activeRoom?.name ?: "Room Timetable",
                                        subtitle = activeRoom?.let { "${it.building} · ${it.capacity} seats · ${formatHoursLabel(totalHours)}/wk" }.orEmpty(),
                                        slots = dayFilteredSlots,
                                        focusedDay = activeDayFilter,
                                        showRoomInsideBlock = false,
                                        onTapSlot = { editingSchedule = it },
                                    )
                                } else {
                                    if (dayFilteredSlots.isEmpty()) {
                                        EmptyTimetableCard(
                                            title = "Room is open",
                                            subtitle = if (activeDayFilter == "All") {
                                                "No classes are scheduled in ${activeRoom?.name ?: "this room"} right now."
                                            } else {
                                                "${activeRoom?.name ?: "This room"} has no scheduled classes on $activeDayFilter."
                                            },
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            dayFilteredSlots.forEach { slot ->
                                                EditableScheduleSlotCard(
                                                    schedule = slot,
                                                    showRoomName = false,
                                                    onEdit = { editingSchedule = slot },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TimetableViewMode.BySubject -> {
                    val matchingSlots = schedules
                        .filter { s ->
                            val matchesSubject = selectedSubjectCode == "All" || s.subjectCode.equals(selectedSubjectCode, true)
                            val matchesDay = activeDayFilter.equals("All", true) ||
                                s.day.startsWith(activeDayFilter, true) ||
                                s.dayShort.equals(activeDayFilter, true)
                            val matchesQ = needle.isEmpty() || matchesScheduleNeedle(s, needle)
                            matchesSubject && matchesDay && matchesQ
                        }
                        .sortedBy { scheduleSortKey(it) }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Subject Quick-Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            subjectCodes.forEach { code ->
                                KoMorphChip(
                                    label = code,
                                    selected = selectedSubjectCode == code,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSubjectCode = code
                                    },
                                )
                            }
                        }

                        DayFilterChipRow(
                            activeDay = activeDayFilter,
                            onSelectDay = { day ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                portalState.adminScheduleDayFilter = day
                            },
                        )

                        if (layout == TimetableDisplayLayout.Grid) {
                            val titleText = if (selectedSubjectCode == "All") {
                                "All Subject Classes"
                            } else {
                                val firstMatch = matchingSlots.firstOrNull()
                                if (firstMatch != null) "${firstMatch.subjectCode} · ${firstMatch.subjectTitle}" else selectedSubjectCode
                            }
                            WeeklyTimetableGridCard(
                                title = titleText,
                                subtitle = "${matchingSlots.size} meeting${if (matchingSlots.size == 1) "" else "s"} · tap any block to edit",
                                slots = matchingSlots,
                                focusedDay = activeDayFilter,
                                showRoomInsideBlock = true,
                                onTapSlot = { editingSchedule = it },
                            )
                        } else {
                            val grouped = matchingSlots.groupBy { "${it.classId}|${it.subjectCode}|${it.section}" }
                            if (grouped.isEmpty()) {
                                EmptyTimetableCard(
                                    title = "No subject schedules found",
                                    subtitle = "Try searching another subject code, course title, section, or instructor.",
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    grouped.values.forEach { classSlots ->
                                        SubjectScheduleGroupCard(
                                            head = classSlots.first(),
                                            slots = classSlots,
                                            onEditSlot = { editingSchedule = it },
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

    // Material 3 Expressive Edit Schedule Sheet
    editingSchedule?.let { target ->
        AdminEditScheduleSheet(
            schedule = target,
            rooms = roomsWithCounts,
            allSchedules = schedules,
            isLive = isLive,
            institution = institution,
            authToken = authToken,
            onDismiss = { editingSchedule = null },
            onSaved = { updated ->
                schedules = schedules.map { if (it.id == updated.id) updated else it }
                if (updated.roomId.isNotBlank() && viewMode == TimetableViewMode.ByRoom) {
                    selectedRoomId = updated.roomId
                }
                editingSchedule = null
                platformActions.performHapticFeedback(HapticPattern.Success)
                banner = "Updated ${updated.subjectCode} (${updated.section}) → ${updated.dayShort} ${updated.timeRange} · ${updated.roomName}."
                silentPortalRefresh()
            },
            onDeleted = { deletedId ->
                schedules = schedules.filterNot { it.id == deletedId }
                editingSchedule = null
                platformActions.performHapticFeedback(HapticPattern.Warning)
                banner = "Removed schedule slot for ${target.subjectCode} (${target.section})."
                silentPortalRefresh()
            },
        )
    }

    // Material 3 Expressive Add Schedule Slot Sheet
    if (showAddSlotSheet) {
        AdminAddScheduleSheet(
            classes = availableClasses,
            rooms = roomsWithCounts,
            allSchedules = schedules,
            defaultRoomId = selectedRoomId,
            isLive = isLive,
            institution = institution,
            authToken = authToken,
            onDismiss = { showAddSlotSheet = false },
            onCreated = { created ->
                schedules = (schedules + created).sortedBy { scheduleSortKey(it) }
                if (created.roomId.isNotBlank() && viewMode == TimetableViewMode.ByRoom) {
                    selectedRoomId = created.roomId
                }
                showAddSlotSheet = false
                platformActions.performHapticFeedback(HapticPattern.Success)
                banner = "Added ${created.subjectCode} (${created.section}) → ${created.dayShort} ${created.timeRange} · ${created.roomName}."
                silentPortalRefresh()
            },
        )
    }
}

private data class TimetableBlockTone(
    val container: Color,
    val onContainer: Color,
    val spine: Color,
)

private data class PositionedTimetableBlock(
    val schedule: AdminScheduleRecord,
    val startMin: Int,
    val endMin: Int,
    val lane: Int,
    val laneCount: Int,
    val hasRoomConflict: Boolean,
)

/**
 * Proper Material 3 Expressive Weekly Visual Timetable Grid:
 * - Sticky left hourly time axis (7 AM – 5/6 PM dynamically sized to data)
 * - Horizontally scrollable Mon–Sat day columns with sticky pill headers (or full-width focused day)
 * - Proportionally positioned & sized color-coded schedule blocks with automatic side-by-side overlap lanes
 * - 1-tap on any block opens the Edit Schedule sheet
 */
@Composable
private fun WeeklyTimetableGridCard(
    title: String,
    subtitle: String,
    slots: List<AdminScheduleRecord>,
    focusedDay: String,
    showRoomInsideBlock: Boolean,
    onTapSlot: (AdminScheduleRecord) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hScroll = rememberScrollState()

    val visibleDays = remember(focusedDay) {
        if (focusedDay.equals("All", true)) {
            PlannerWeekdays
        } else {
            PlannerWeekdays.filter { (short, full) ->
                short.equals(focusedDay, true) || full.startsWith(focusedDay, true)
            }.ifEmpty { PlannerWeekdays }
        }
    }

    // Compute clean hour bounds from actual scheduled times (default 7 AM to 5 PM, expands automatically)
    val (startHour, endHour) = remember(slots) {
        var minH = 8
        var maxH = 16
        slots.forEach { s ->
            val sm = parseHhMmMinutes(s.startTime24)
            val em = parseHhMmMinutes(s.endTime24)
            if (sm != null) minH = min(minH, sm / 60)
            if (em != null) maxH = max(maxH, (em + 59) / 60)
        }
        minH.coerceIn(6, 9) to maxH.coerceIn(15, 21)
    }

    val hourHeight: Dp = 74.dp
    val totalHours = (endHour - startHour).coerceAtLeast(6)
    val gridBodyHeight: Dp = hourHeight * totalHours
    val timeGutterWidth: Dp = 46.dp

    val slotsByDay = remember(slots, visibleDays) {
        visibleDays.associate { (_, fullDay) ->
            val dayItems = slots.filter { normalizeFullDay(it.day).equals(fullDay, true) }
            fullDay to layoutDayBlocks(dayItems)
        }
    }

    val tones = listOf(
        TimetableBlockTone(colors.primaryContainer, colors.onPrimaryContainer, colors.primary),
        TimetableBlockTone(colors.tertiaryContainer, colors.onTertiaryContainer, colors.tertiary),
        TimetableBlockTone(colors.secondaryContainer, colors.onSecondaryContainer, colors.secondary),
        TimetableBlockTone(colors.surfaceContainerHighest, colors.onSurface, colors.primary.copy(alpha = 0.78f)),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Timetable Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                        Text("Tap block", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (slots.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainerHigh.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(24.dp))
                        Text("No classes in this timeframe", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Switch room, subject, or day filter to view scheduled blocks.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            } else {
                // Visual Grid: Sticky Left Time Axis + Scrollable Day Columns
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val availableForDays = (maxWidth - timeGutterWidth).coerceAtLeast(180.dp)
                    val dayColWidth: Dp = if (visibleDays.size == 1) {
                        availableForDays
                    } else {
                        maxOf(112.dp, availableForDays / 3f)
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Sticky Left Time Gutter
                        Column(modifier = Modifier.width(timeGutterWidth)) {
                            Spacer(Modifier.height(36.dp)) // Aligns with day header strip
                            Box(modifier = Modifier.width(timeGutterWidth).height(gridBodyHeight)) {
                                for (h in startHour until endHour) {
                                    val topOffset = hourHeight * (h - startHour)
                                    Text(
                                        text = formatHourShort(h),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.onSurfaceVariant,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(y = (topOffset - 6.dp).coerceAtLeast(0.dp))
                                            .padding(end = 6.dp),
                                    )
                                }
                            }
                        }

                        // Horizontally Scrollable Day Columns (Mon–Sat)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(hScroll),
                        ) {
                            visibleDays.forEachIndexed { dayIdx, (dayShort, dayFull) ->
                                val dayBlocks = slotsByDay[dayFull].orEmpty()
                                val hasClasses = dayBlocks.isNotEmpty()
                                Column(modifier = Modifier.width(dayColWidth)) {
                                    // Day Header Pill
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                            .padding(horizontal = 3.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (hasClasses) colors.primaryContainer else colors.surfaceContainerHigh,
                                            contentColor = if (hasClasses) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = dayShort.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                                if (hasClasses) {
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "· ${dayBlocks.size}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                        color = colors.primary,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Day Timeline Canvas + Positioned Schedule Blocks
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(gridBodyHeight),
                                    ) {
                                        val gridLineColor = colors.outlineVariant.copy(alpha = 0.42f)
                                        val halfLineColor = colors.outlineVariant.copy(alpha = 0.20f)
                                        val columnBorderColor = colors.outlineVariant.copy(alpha = 0.28f)

                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val hourPx = hourHeight.toPx()
                                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                            // Left subtle column divider
                                            drawLine(
                                                color = columnBorderColor,
                                                start = Offset(0f, 0f),
                                                end = Offset(0f, size.height),
                                                strokeWidth = 1.dp.toPx(),
                                            )
                                            for (i in 0..totalHours) {
                                                val y = i * hourPx
                                                drawLine(
                                                    color = gridLineColor,
                                                    start = Offset(0f, y),
                                                    end = Offset(size.width, y),
                                                    strokeWidth = 1.dp.toPx(),
                                                )
                                                if (i < totalHours) {
                                                    val halfY = y + hourPx / 2f
                                                    drawLine(
                                                        color = halfLineColor,
                                                        start = Offset(0f, halfY),
                                                        end = Offset(size.width, halfY),
                                                        strokeWidth = 0.8.dp.toPx(),
                                                        pathEffect = dashEffect,
                                                    )
                                                }
                                            }
                                        }

                                        // Positioned Schedule Blocks
                                        val originMin = startHour * 60
                                        dayBlocks.forEach { block ->
                                            val topDp = hourHeight * ((block.startMin - originMin).coerceAtLeast(0) / 60f)
                                            val durationMin = (block.endMin - block.startMin).coerceAtLeast(45)
                                            val blockHeight = (hourHeight * (durationMin / 60f)).coerceAtLeast(64.dp)
                                            val laneWidth = (dayColWidth - 6.dp) / block.laneCount
                                            val leftOffset = 3.dp + laneWidth * block.lane

                                            val tone = if (block.hasRoomConflict) {
                                                TimetableBlockTone(colors.errorContainer, colors.onErrorContainer, colors.error)
                                            } else {
                                                tones[abs(block.schedule.subjectCode.hashCode()) % tones.size]
                                            }

                                            TimetableGridBlock(
                                                schedule = block.schedule,
                                                tone = tone,
                                                showRoomInsideBlock = showRoomInsideBlock,
                                                hasConflict = block.hasRoomConflict,
                                                modifier = Modifier
                                                    .offset(x = leftOffset, y = topDp + 1.dp)
                                                    .width((laneWidth - 2.dp).coerceAtLeast(52.dp))
                                                    .height((blockHeight - 2.dp).coerceAtLeast(62.dp)),
                                                onClick = { onTapSlot(block.schedule) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (visibleDays.size > 3) {
                    Text(
                        text = "Swipe horizontally across Mon–Sat · tap any colored block to edit",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TimetableGridBlock(
    schedule: AdminScheduleRecord,
    tone: TimetableBlockTone,
    showRoomInsideBlock: Boolean,
    hasConflict: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.96f)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(13.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = tone.container,
        contentColor = tone.onContainer,
        border = BorderStroke(
            width = if (hasConflict) 1.5.dp else 0.8.dp,
            color = tone.spine.copy(alpha = if (hasConflict) 0.85f else 0.28f),
        ),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Expressive left tonal spine
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(tone.spine),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = schedule.subjectCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (hasConflict) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = "Room conflict", tint = tone.spine, modifier = Modifier.size(12.dp))
                    }
                }
                Text(
                    text = schedule.section,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = tone.onContainer.copy(alpha = 0.84f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${schedule.startTime.replace(" ", "")}–${schedule.endTime.replace(" ", "")}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontFeatureSettings = "tnum"),
                    color = tone.onContainer.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val footer = if (showRoomInsideBlock) schedule.roomName else schedule.facultyName.substringAfterLast(' ', schedule.facultyName)
                if (footer.isNotBlank()) {
                    Text(
                        text = footer,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = tone.spine,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayFilterChipRow(
    activeDay: String,
    onSelectDay: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PlannerDaysFilter.forEach { day ->
            KoMorphChip(
                label = day,
                selected = activeDay.equals(day, ignoreCase = true),
                onClick = { onSelectDay(day) },
            )
        }
    }
}

private fun layoutDayBlocks(items: List<AdminScheduleRecord>): List<PositionedTimetableBlock> {
    if (items.isEmpty()) return emptyList()
    val parsed = items.map { s ->
        val sm = parseHhMmMinutes(s.startTime24) ?: 540
        val em = (parseHhMmMinutes(s.endTime24) ?: (sm + 90)).coerceAtLeast(sm + 30)
        Triple(s, sm, em)
    }.sortedBy { it.second }

    // Greedy interval lane assignment
    val laneEndTimes = mutableListOf<Int>()
    val assignedLanes = mutableListOf<Pair<Triple<AdminScheduleRecord, Int, Int>, Int>>()
    for (item in parsed) {
        var placedLane = -1
        for (i in laneEndTimes.indices) {
            if (laneEndTimes[i] <= item.second) {
                placedLane = i
                laneEndTimes[i] = item.third
                break
            }
        }
        if (placedLane == -1) {
            placedLane = laneEndTimes.size
            laneEndTimes.add(item.third)
        }
        assignedLanes.add(item to placedLane)
    }

    return assignedLanes.map { (triple, lane) ->
        val (sched, sm, em) = triple
        val overlapping = assignedLanes.filter { (other, _) ->
            other.first.id != sched.id && sm < other.third && em > other.second
        }
        val roomConflict = overlapping.any { (other, _) ->
            sched.deliveryModeRaw == "face_to_face" &&
                other.first.deliveryModeRaw == "face_to_face" &&
                sched.roomId.isNotBlank() &&
                sched.roomId == other.first.roomId
        }
        val maxLaneInCluster = (overlapping.maxOfOrNull { it.second } ?: lane).coerceAtLeast(lane) + 1
        PositionedTimetableBlock(
            schedule = sched,
            startMin = sm,
            endMin = em,
            lane = lane,
            laneCount = maxLaneInCluster,
            hasRoomConflict = roomConflict,
        )
    }
}

@Composable
private fun RoomSelectorChipCard(
    room: AdminRoomScheduleSummary,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.96f)
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        animationSpec = KoMotion.color,
        label = "roomCardBg_${room.id}",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurface,
        animationSpec = KoMotion.color,
        label = "roomCardFg_${room.id}",
    )

    Surface(
        modifier = Modifier
            .width(152.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(SquircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = SquircleShape,
        color = bg,
        contentColor = fg,
        border = if (selected) BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.55f)) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.MeetingRoom,
                    contentDescription = null,
                    tint = if (selected) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Surface(
                    shape = CircleShape,
                    color = if (selected) colors.primary else colors.surfaceContainerHighest,
                    contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                ) {
                    Text(
                        text = "${room.slotsCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = room.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = room.building.ifBlank { room.type },
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EditableScheduleSlotCard(
    schedule: AdminScheduleRecord,
    showRoomName: Boolean,
    onEdit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ScheduleBlockShape)
            .clickable(onClick = onEdit),
        shape = ScheduleBlockShape,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = SquircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                modifier = Modifier.width(62.dp).height(58.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp),
                ) {
                    Text(
                        text = schedule.dayShort.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = schedule.startTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"),
                        maxLines = 1,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${schedule.subjectCode} · ${schedule.section}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit schedule", modifier = Modifier.size(12.dp))
                            Text("Edit", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = schedule.subjectTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(schedule.timeRange)
                        if (showRoomName && schedule.roomName.isNotBlank()) {
                            append(" · ")
                            append(schedule.roomName)
                        }
                        if (schedule.facultyName.isNotBlank()) {
                            append(" · ")
                            append(schedule.facultyName)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SubjectScheduleGroupCard(
    head: AdminScheduleRecord,
    slots: List<AdminScheduleRecord>,
    onEditSlot: (AdminScheduleRecord) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                    Text(
                        text = "${head.subjectCode} · ${head.section}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "${head.enrolledCount}/${head.capacity} seats",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(head.subjectTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(head.facultyName, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slots.forEach { slot ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onEditSlot(slot) },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.width(46.dp).height(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(slot.dayShort.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = colors.onSecondaryContainer)
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(slot.timeRange, style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                                    Text(
                                        text = listOf(slot.roomName, slot.building, slot.deliveryMode).filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit slot", modifier = Modifier.size(13.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val ScheduleStatusOptions = listOf(
    "active" to "Active",
    "rescheduled" to "Rescheduled",
    "cancelled" to "Cancelled",
)

private fun parseServerConflict(raw: String): Pair<String, String>? {
    if (!raw.startsWith("CONFLICT:")) return null
    val rest = raw.removePrefix("CONFLICT:").trim()
    return when {
        rest.startsWith("faculty:", ignoreCase = true) -> "faculty" to rest.substringAfter(':').trim()
        rest.startsWith("room:", ignoreCase = true) -> "room" to rest.substringAfter(':').trim()
        else -> "room" to rest
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminEditScheduleSheet(
    schedule: AdminScheduleRecord,
    rooms: List<AdminRoomScheduleSummary>,
    allSchedules: List<AdminScheduleRecord>,
    isLive: Boolean,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
    onSaved: (AdminScheduleRecord) -> Unit,
    onDeleted: ((String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var selectedDayFull by remember(schedule.id) { mutableStateOf(normalizeFullDay(schedule.day)) }
    var startTime24 by remember(schedule.id) { mutableStateOf(schedule.startTime24.ifBlank { "09:00" }) }
    var endTime24 by remember(schedule.id) { mutableStateOf(schedule.endTime24.ifBlank { "10:30" }) }
    var selectedMode by remember(schedule.id) {
        mutableStateOf(
            when (schedule.deliveryModeRaw.lowercase()) {
                "online_synchronous" -> DeliveryModeOption.OnlineSync
                "online", "online_asynchronous" -> DeliveryModeOption.OnlineAsync
                else -> DeliveryModeOption.FaceToFace
            },
        )
    }
    var selectedRoomId by remember(schedule.id) {
        mutableStateOf(
            schedule.roomId.ifBlank {
                rooms.firstOrNull { it.name.equals(schedule.roomName, true) }?.id ?: rooms.firstOrNull()?.id.orEmpty()
            },
        )
    }
    var selectedStatus by remember(schedule.id) {
        mutableStateOf(schedule.status.lowercase().ifBlank { "active" })
    }
    var saving by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var confirmDelete by remember(schedule.id) { mutableStateOf(false) }
    var deleteUseBiometric by remember(schedule.id) { mutableStateOf(false) }
    var serverConflict by remember { mutableStateOf<Pair<String, String>?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val startMin = parseHhMmMinutes(startTime24)
    val endMin = parseHhMmMinutes(endTime24)
    val timesValid = startMin != null && endMin != null && endMin > startMin

    val localConflict = remember(selectedDayFull, startTime24, endTime24, selectedMode, selectedRoomId, selectedStatus, allSchedules) {
        detectLocalScheduleConflict(
            allSchedules = allSchedules,
            rooms = rooms,
            excludeScheduleId = schedule.id,
            dayOfWeek = selectedDayFull,
            startTime24 = startTime24,
            endTime24 = endTime24,
            deliveryModeRaw = selectedMode.apiValue,
            roomId = if (selectedMode == DeliveryModeOption.FaceToFace) selectedRoomId else null,
            facultyId = schedule.facultyId,
            facultyName = schedule.facultyName,
            status = selectedStatus,
        )
    }

    val conflictType = serverConflict?.first ?: localConflict?.type
    val effectiveConflictMessage = serverConflict?.second ?: localConflict?.message

    fun submit(forceOverride: Boolean) {
        if (!timesValid) {
            errorMsg = "Enter valid 24-hour times (HH:mm) with end time after start time."
            return
        }
        errorMsg = null
        serverConflict = null
        val chosenRoom = if (selectedMode == DeliveryModeOption.FaceToFace) {
            rooms.firstOrNull { it.id == selectedRoomId }
        } else {
            null
        }
        val payload = AdminScheduleUpdatePayload(
            dayOfWeek = selectedDayFull,
            startTime24 = startTime24.trim(),
            endTime24 = endTime24.trim(),
            roomId = chosenRoom?.id,
            deliveryMode = selectedMode.apiValue,
            status = selectedStatus,
            force = forceOverride,
        )

        if (!isLive) {
            val start12 = format24To12(startTime24)
            val end12 = format24To12(endTime24)
            onSaved(
                schedule.copy(
                    day = selectedDayFull,
                    dayShort = selectedDayFull.take(3),
                    startTime = start12,
                    endTime = end12,
                    startTime24 = startTime24.trim(),
                    endTime24 = endTime24.trim(),
                    timeRange = "$start12 – $end12",
                    roomId = chosenRoom?.id.orEmpty(),
                    roomName = chosenRoom?.name ?: "Online",
                    building = chosenRoom?.building.orEmpty(),
                    deliveryMode = selectedMode.label,
                    deliveryModeRaw = selectedMode.apiValue,
                    status = selectedStatus,
                ),
            )
            return
        }

        saving = true
        scope.launch {
            updateAdminSchedule(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                scheduleId = schedule.id,
                payload = payload,
            ).onSuccess { updated ->
                onSaved(updated)
            }.onFailure { err ->
                val raw = err.message.orEmpty()
                val parsed = parseServerConflict(raw)
                if (parsed != null) {
                    serverConflict = parsed
                } else {
                    errorMsg = raw.ifBlank { "Could not save schedule update." }
                }
            }
            saving = false
        }
    }

    fun deleteSlot() {
        if (onDeleted == null) return
        if (!isLive) {
            onDeleted(schedule.id)
            return
        }
        deleting = true
        errorMsg = null
        scope.launch {
            deleteAdminSchedule(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                scheduleId = schedule.id,
            ).onSuccess {
                onDeleted(schedule.id)
            }.onFailure { err ->
                errorMsg = err.message ?: "Could not remove schedule slot."
                confirmDelete = false
            }
            deleting = false
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "EDIT SCHEDULE · ${schedule.subjectCode} · ${schedule.section}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = schedule.subjectTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Instructor: ${schedule.facultyName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // Day of Week Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DAY OF WEEK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlannerWeekdays.forEach { (short, full) ->
                        KoMorphChip(
                            label = short,
                            selected = selectedDayFull.equals(full, true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedDayFull = full
                                serverConflict = null
                            },
                        )
                    }
                }
            }

            // Time Presets + Custom HH:mm Fields
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("TIME WINDOW", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    if (timesValid) {
                        Text(
                            text = "${format24To12(startTime24)} – ${format24To12(endTime24)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimeSlotPresets.forEach { (label, presetStart, presetEnd) ->
                        KoMorphChip(
                            label = label,
                            selected = startTime24 == presetStart && endTime24 == presetEnd,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                startTime24 = presetStart
                                endTime24 = presetEnd
                                serverConflict = null
                                errorMsg = null
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(
                        value = startTime24,
                        onValueChange = { next ->
                            if (next.length <= 5) {
                                startTime24 = next
                                serverConflict = null
                            }
                        },
                        label = "Start (24h HH:mm)",
                        placeholder = "09:00",
                        singleLine = true,
                        tabularFigures = true,
                        modifier = Modifier.weight(1f),
                    )
                    KoTextField(
                        value = endTime24,
                        onValueChange = { next ->
                            if (next.length <= 5) {
                                endTime24 = next
                                serverConflict = null
                            }
                        },
                        label = "End (24h HH:mm)",
                        placeholder = "10:30",
                        singleLine = true,
                        tabularFigures = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Delivery Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DELIVERY MODE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                KoSegmentedTrack(
                    items = DeliveryModeOption.entries,
                    selected = selectedMode,
                    onSelect = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedMode = it
                        serverConflict = null
                    },
                    label = { it.label },
                )
            }

            // Room Picker (only when Face to Face)
            if (selectedMode == DeliveryModeOption.FaceToFace) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ASSIGNED ROOM", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    if (rooms.isEmpty()) {
                        Text("No campus rooms available yet.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rooms.forEach { rm ->
                                KoMorphChip(
                                    label = "${rm.name} (${rm.capacity})",
                                    selected = selectedRoomId == rm.id,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedRoomId = rm.id
                                        serverConflict = null
                                    },
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "Online classes automatically release their physical room assignment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            // Slot Status Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SLOT STATUS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ScheduleStatusOptions.forEach { (key, label) ->
                        KoMorphChip(
                            label = label,
                            selected = selectedStatus.equals(key, true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedStatus = key
                                serverConflict = null
                            },
                        )
                    }
                }
            }

            // Conflict / Validation Notice
            effectiveConflictMessage?.let { conflict ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (conflictType == "faculty") "Instructor conflict detected" else "Room conflict detected",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(conflict, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            errorMsg?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            // Save Actions
            if (effectiveConflictMessage != null) {
                KoButton(
                    text = if (saving) "Saving…" else "Override Conflict & Save",
                    variant = KoButtonVariant.Danger,
                    size = KoButtonSize.Large,
                    enabled = timesValid && !saving && !deleting,
                    loading = saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { submit(forceOverride = true) },
                )
            } else {
                KoButton(
                    text = if (saving) "Saving…" else "Save Schedule Changes",
                    leadingIcon = Icons.Outlined.Schedule,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    enabled = timesValid && !saving && !deleting,
                    loading = saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { submit(forceOverride = false) },
                )
            }

            // Optional Remove Slot with consistent destructive safeguard modal
            if (onDeleted != null) {
                KoButton(
                    text = "Remove Schedule Slot",
                    leadingIcon = Icons.Outlined.DeleteOutline,
                    variant = KoButtonVariant.Subtle,
                    enabled = !saving && !deleting,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { confirmDelete = true },
                )
            }
        }
    }

    if (confirmDelete && onDeleted != null) {
        KoDestructiveConfirmDialog(
            eyebrow = "Delete Schedule Slot",
            title = "Remove ${schedule.subjectCode} (${schedule.section})?",
            body = "This removes the ${schedule.dayShort} ${schedule.timeRange} meeting in ${schedule.roomName} from the campus timetable.",
            confirmText = if (deleting) "Removing…" else "Remove Slot",
            confirmLoading = deleting,
            requireBiometricOption = true,
            biometricEnabled = deleteUseBiometric,
            onBiometricEnabledChange = { deleteUseBiometric = it },
            onDismiss = { confirmDelete = false },
            onConfirm = {
                if (deleteUseBiometric) {
                    platformActions.authenticateWithPasskeyOrDeviceLock(
                        title = "Remove ${schedule.subjectCode} slot",
                        subtitle = "Confirm timetable slot deletion",
                        onSuccess = {
                            confirmDelete = false
                            deleteSlot()
                        },
                        onError = { err ->
                            confirmDelete = false
                            errorMsg = err
                        },
                    )
                } else {
                    confirmDelete = false
                    deleteSlot()
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminAddScheduleSheet(
    classes: List<AdminClassSnapshot>,
    rooms: List<AdminRoomScheduleSummary>,
    allSchedules: List<AdminScheduleRecord>,
    defaultRoomId: String,
    isLive: Boolean,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
    onCreated: (AdminScheduleRecord) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var classQuery by remember { mutableStateOf("") }
    val filteredClasses = remember(classes, classQuery) {
        val q = classQuery.trim().lowercase()
        if (q.isEmpty()) {
            classes
        } else {
            classes.filter {
                it.subjectCode.lowercase().contains(q) ||
                    it.subjectTitle.lowercase().contains(q) ||
                    it.section.lowercase().contains(q) ||
                    it.facultyName.lowercase().contains(q)
            }
        }
    }
    var selectedClassId by remember(classes) { mutableStateOf(classes.firstOrNull()?.id.orEmpty()) }
    val selectedClass = classes.firstOrNull { it.id == selectedClassId } ?: filteredClasses.firstOrNull()

    var selectedDayFull by remember { mutableStateOf("Monday") }
    var startTime24 by remember { mutableStateOf("09:00") }
    var endTime24 by remember { mutableStateOf("10:30") }
    var selectedMode by remember { mutableStateOf(DeliveryModeOption.FaceToFace) }
    var selectedRoomId by remember(defaultRoomId, rooms) {
        mutableStateOf(defaultRoomId.ifBlank { rooms.firstOrNull()?.id.orEmpty() })
    }
    var saving by remember { mutableStateOf(false) }
    var serverConflict by remember { mutableStateOf<Pair<String, String>?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val startMin = parseHhMmMinutes(startTime24)
    val endMin = parseHhMmMinutes(endTime24)
    val timesValid = startMin != null && endMin != null && endMin > startMin

    val localConflict = remember(selectedClass, selectedDayFull, startTime24, endTime24, selectedMode, selectedRoomId, allSchedules) {
        detectLocalScheduleConflict(
            allSchedules = allSchedules,
            rooms = rooms,
            excludeScheduleId = null,
            dayOfWeek = selectedDayFull,
            startTime24 = startTime24,
            endTime24 = endTime24,
            deliveryModeRaw = selectedMode.apiValue,
            roomId = if (selectedMode == DeliveryModeOption.FaceToFace) selectedRoomId else null,
            facultyName = selectedClass?.facultyName.orEmpty(),
            status = "active",
        )
    }

    val conflictType = serverConflict?.first ?: localConflict?.type
    val effectiveConflictMessage = serverConflict?.second ?: localConflict?.message

    fun submit(forceOverride: Boolean) {
        val chosenClass = selectedClass
        if (chosenClass == null) {
            errorMsg = "Select a class before adding a schedule slot."
            return
        }
        if (!timesValid) {
            errorMsg = "Enter valid 24-hour times (HH:mm) with end time after start time."
            return
        }
        errorMsg = null
        serverConflict = null
        val chosenRoom = if (selectedMode == DeliveryModeOption.FaceToFace) {
            rooms.firstOrNull { it.id == selectedRoomId }
        } else {
            null
        }
        val payload = AdminScheduleCreatePayload(
            classId = chosenClass.id,
            dayOfWeek = selectedDayFull,
            startTime24 = startTime24.trim(),
            endTime24 = endTime24.trim(),
            roomId = chosenRoom?.id,
            deliveryMode = selectedMode.apiValue,
            status = "active",
            force = forceOverride,
        )

        if (!isLive) {
            val start12 = format24To12(startTime24)
            val end12 = format24To12(endTime24)
            onCreated(
                AdminScheduleRecord(
                    id = "DEMO-${allSchedules.size + 1}-${chosenClass.id}",
                    classId = chosenClass.id,
                    day = selectedDayFull,
                    dayShort = selectedDayFull.take(3),
                    startTime = start12,
                    endTime = end12,
                    timeRange = "$start12 – $end12",
                    subjectCode = chosenClass.subjectCode,
                    subjectTitle = chosenClass.subjectTitle,
                    section = chosenClass.section,
                    facultyName = chosenClass.facultyName,
                    roomName = chosenRoom?.name ?: "Online",
                    building = chosenRoom?.building.orEmpty(),
                    deliveryMode = selectedMode.label,
                    enrolledCount = chosenClass.enrolledCount,
                    capacity = chosenClass.capacity,
                    roomId = chosenRoom?.id.orEmpty(),
                    startTime24 = startTime24.trim(),
                    endTime24 = endTime24.trim(),
                    deliveryModeRaw = selectedMode.apiValue,
                    status = "active",
                ),
            )
            return
        }

        saving = true
        scope.launch {
            createAdminSchedule(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                payload = payload,
            ).onSuccess { created ->
                onCreated(created)
            }.onFailure { err ->
                val raw = err.message.orEmpty()
                val parsed = parseServerConflict(raw)
                if (parsed != null) {
                    serverConflict = parsed
                } else {
                    errorMsg = raw.ifBlank { "Could not add schedule slot." }
                }
            }
            saving = false
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "NEW TIMETABLE SLOT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Add Class Schedule",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Assign a class to a room and weekly time window with automatic room & instructor conflict checking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // Class Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CLASS / SECTION", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (classes.size > 5) {
                    KoTextField(
                        value = classQuery,
                        onValueChange = { classQuery = it },
                        placeholder = "Filter classes by code, section, or faculty…",
                        leadingIcon = Icons.Outlined.Search,
                        singleLine = true,
                    )
                }
                if (filteredClasses.isEmpty()) {
                    Text(
                        text = if (classes.isEmpty()) "Loading campus classes…" else "No matching classes found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filteredClasses.take(30).forEach { cls ->
                            KoMorphChip(
                                label = "${cls.subjectCode} · ${cls.section}",
                                selected = selectedClass?.id == cls.id,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedClassId = cls.id
                                    serverConflict = null
                                },
                            )
                        }
                    }
                    selectedClass?.let { cls ->
                        Text(
                            text = "${cls.subjectTitle} · ${cls.facultyName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Day of Week Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DAY OF WEEK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlannerWeekdays.forEach { (short, full) ->
                        KoMorphChip(
                            label = short,
                            selected = selectedDayFull.equals(full, true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedDayFull = full
                                serverConflict = null
                            },
                        )
                    }
                }
            }

            // Time Presets + Custom HH:mm Fields
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("TIME WINDOW", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    if (timesValid) {
                        Text(
                            text = "${format24To12(startTime24)} – ${format24To12(endTime24)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimeSlotPresets.forEach { (label, presetStart, presetEnd) ->
                        KoMorphChip(
                            label = label,
                            selected = startTime24 == presetStart && endTime24 == presetEnd,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                startTime24 = presetStart
                                endTime24 = presetEnd
                                serverConflict = null
                                errorMsg = null
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(
                        value = startTime24,
                        onValueChange = { next ->
                            if (next.length <= 5) {
                                startTime24 = next
                                serverConflict = null
                            }
                        },
                        label = "Start (24h HH:mm)",
                        placeholder = "09:00",
                        singleLine = true,
                        tabularFigures = true,
                        modifier = Modifier.weight(1f),
                    )
                    KoTextField(
                        value = endTime24,
                        onValueChange = { next ->
                            if (next.length <= 5) {
                                endTime24 = next
                                serverConflict = null
                            }
                        },
                        label = "End (24h HH:mm)",
                        placeholder = "10:30",
                        singleLine = true,
                        tabularFigures = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Delivery Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DELIVERY MODE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                KoSegmentedTrack(
                    items = DeliveryModeOption.entries,
                    selected = selectedMode,
                    onSelect = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedMode = it
                        serverConflict = null
                    },
                    label = { it.label },
                )
            }

            // Room Picker (only when Face to Face)
            if (selectedMode == DeliveryModeOption.FaceToFace) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ASSIGNED ROOM", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rooms.forEach { rm ->
                            KoMorphChip(
                                label = "${rm.name} (${rm.capacity})",
                                selected = selectedRoomId == rm.id,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRoomId = rm.id
                                    serverConflict = null
                                },
                            )
                        }
                    }
                }
            }

            effectiveConflictMessage?.let { conflict ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (conflictType == "faculty") "Instructor conflict detected" else "Room conflict detected",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(conflict, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            errorMsg?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            if (effectiveConflictMessage != null) {
                KoButton(
                    text = if (saving) "Adding…" else "Override Conflict & Add Slot",
                    variant = KoButtonVariant.Danger,
                    size = KoButtonSize.Large,
                    enabled = selectedClass != null && timesValid && !saving,
                    loading = saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { submit(forceOverride = true) },
                )
            } else {
                KoButton(
                    text = if (saving) "Adding…" else "Add Schedule Slot",
                    leadingIcon = Icons.Outlined.Add,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    enabled = selectedClass != null && timesValid && !saving,
                    loading = saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { submit(forceOverride = false) },
                )
            }
        }
    }
}

@Composable
private fun EmptyTimetableCard(title: String, subtitle: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

private fun matchesScheduleNeedle(s: AdminScheduleRecord, needle: String): Boolean =
    s.subjectCode.lowercase().contains(needle) ||
        s.subjectTitle.lowercase().contains(needle) ||
        s.section.lowercase().contains(needle) ||
        s.facultyName.lowercase().contains(needle) ||
        s.roomName.lowercase().contains(needle) ||
        s.building.lowercase().contains(needle) ||
        s.day.lowercase().contains(needle) ||
        s.deliveryMode.lowercase().contains(needle) ||
        s.status.lowercase().contains(needle)

private fun scheduleSortKey(s: AdminScheduleRecord): String =
    com.example.myapplication.portal.scheduleSortKey(s)

private fun normalizeFullDay(raw: String): String = normalizeScheduleDay(raw)

private fun parseHhMmMinutes(hhmm: String): Int? = parseScheduleTimeMinutes(hhmm)

private fun slotDurationHours(s: AdminScheduleRecord): Double {
    val sm = parseHhMmMinutes(s.startTime24) ?: return 1.5
    val em = parseHhMmMinutes(s.endTime24) ?: return 1.5
    return ((em - sm).coerceAtLeast(30)) / 60.0
}

private fun formatHoursLabel(hours: Double): String {
    val rounded = (hours * 10.0).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) "${rounded.toInt()} hrs" else "$rounded hrs"
}

private fun formatHourShort(hour24: Int): String = when {
    hour24 == 0 -> "12 AM"
    hour24 < 12 -> "$hour24 AM"
    hour24 == 12 -> "12 PM"
    else -> "${hour24 - 12} PM"
}

private fun format24To12(hhmm: String): String = formatSchedule24To12(hhmm)

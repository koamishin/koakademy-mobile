package com.example.myapplication.ui.portal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.parseClockMinutes
import com.example.myapplication.portal.sessionDurationMinutes
import com.example.myapplication.ui.theme.CalendarBadgeShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.ScheduleBlockShape

/** Normalized session block rendered inside [WeeklyTimetableCanvas]. */
data class TimetableBlock(
    val id: String,
    val code: String,
    val title: String,
    val room: String,
    val day: ClassDay,
    val start: String,
    val end: String,
    val toneIndex: Int,
)

/** Compact meeting pattern badge for enrolled courses & teaching sections (e.g. "MWF", "TTh"). */
fun formatMeetingDays(sessions: List<ClassSession>): String {
    if (sessions.isEmpty()) return "TBA"
    val ordered = ClassDay.entries.filter { day -> sessions.any { it.day == day } }
    if (ordered.size == 1) return ordered.first().short
    return ordered.joinToString("") { day ->
        when (day) {
            ClassDay.Mon -> "M"
            ClassDay.Tue -> "T"
            ClassDay.Wed -> "W"
            ClassDay.Thu -> "Th"
            ClassDay.Fri -> "F"
            ClassDay.Sat -> "S"
            ClassDay.Sun -> "Su"
        }
    }
}

/** Total scheduled minutes across [sessions] for a day. */
fun computeDayMinutes(sessions: List<ClassSession>): Int =
    sessions.sumOf { sessionDurationMinutes(it.start, it.end) }

/** Compact duration label (e.g. 90 -> "1h 30m", 60 -> "1h", 30 -> "30m"). */
fun formatDurationShort(minutes: Int): String {
    if (minutes <= 0) return "0m"
    val hrs = minutes / 60
    val mins = minutes % 60
    return when {
        hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
        hrs > 0 -> "${hrs}h"
        else -> "${mins}m"
    }
}

/** Next teaching day after [from] (wrapping around the week) where [hasSessions] is true. */
fun nextActiveDay(from: ClassDay, hasSessions: (ClassDay) -> Boolean): ClassDay? {
    val all = ClassDay.entries
    val startIdx = all.indexOf(from)
    for (offset in 1 until all.size) {
        val candidate = all[(startIdx + offset) % all.size]
        if (hasSessions(candidate)) return candidate
    }
    return null
}

/**
 * Custom Material 3 Expressive dated day ribbon: every tile uses [CalendarBadgeShape] and displays
 * tiny session-density dots underneath the date numeral so busy vs light days read at a glance.
 */
@Composable
fun ScheduleDayRibbon(
    selectedDay: ClassDay,
    today: ClassDay,
    dayDates: Map<ClassDay, String> = emptyMap(),
    sessionCountFor: (ClassDay) -> Int,
    onSelect: (ClassDay) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ribbonDays = if (today == ClassDay.Sun || selectedDay == ClassDay.Sun || sessionCountFor(ClassDay.Sun) > 0) {
        ClassDay.entries
    } else {
        ClassDay.entries.filterNot { it == ClassDay.Sun }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ribbonDays.forEach { day ->
            val isSelected = day == selectedDay
            val isToday = day == today
            val count = sessionCountFor(day)
            val dateText = dayDates[day] ?: if (isToday) "•" else ""

            val bg by animateColorAsState(
                targetValue = if (isSelected) colors.primary else colors.surfaceContainerLow,
                animationSpec = KoMotion.color,
                label = "ribbonBg_${day.short}",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) colors.onPrimary else colors.onSurface,
                animationSpec = KoMotion.color,
                label = "ribbonFg_${day.short}",
            )

            Surface(
                onClick = { onSelect(day) },
                modifier = Modifier.weight(1f),
                shape = CalendarBadgeShape,
                color = bg,
                contentColor = fg,
                border = when {
                    !isSelected && isToday -> BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.7f))
                    !isSelected -> BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
                    else -> null
                },
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = day.short,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = if (isSelected) 0.85f else 0.7f),
                        maxLines = 1,
                    )
                    if (dateText.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val dotCount = count.coerceAtMost(3)
                        if (dotCount == 0) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(fg.copy(alpha = 0.16f)),
                            )
                        } else {
                            repeat(dotCount) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) colors.onPrimary else colors.primary,
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val WeekdayTimetableDays = listOf(
    ClassDay.Mon,
    ClassDay.Tue,
    ClassDay.Wed,
    ClassDay.Thu,
    ClassDay.Fri,
)

private val FullTimetableDays = listOf(
    ClassDay.Mon,
    ClassDay.Tue,
    ClassDay.Wed,
    ClassDay.Thu,
    ClassDay.Fri,
    ClassDay.Sat,
)

private val SevenDayTimetableDays = listOf(
    ClassDay.Mon,
    ClassDay.Tue,
    ClassDay.Wed,
    ClassDay.Thu,
    ClassDay.Fri,
    ClassDay.Sat,
    ClassDay.Sun,
)

private fun abbreviateRoom(room: String): String = when {
    room.startsWith("Room ", ignoreCase = true) -> "Rm ${room.removePrefix("Room ").trim()}"
    room.equals("Gymnasium", ignoreCase = true) -> "Gym"
    else -> room
}

/**
 * Proportional visual timetable (`Mon–Fri`, automatically expanding to `Sat` or `Sun` when weekend
 * classes exist and expanding early/evening hours so 7 AM or 6–9 PM classes never clip). Displays a subtle
 * horizontal "Now" indicator line across today's column when [nowMinutes] is within the grid.
 */
@Composable
fun WeeklyTimetableCanvas(
    blocks: List<TimetableBlock>,
    today: ClassDay,
    onBlockClick: (String) -> Unit,
    nowMinutes: Int = -1,
) {
    val colors = MaterialTheme.colorScheme
    val visibleDays = when {
        blocks.any { it.day == ClassDay.Sun } -> SevenDayTimetableDays
        blocks.any { it.day == ClassDay.Sat } -> FullTimetableDays
        else -> WeekdayTimetableDays
    }
    val earliestHour = blocks.minOfOrNull { parseClockMinutes(it.start) / 60 } ?: 8
    val latestEndHour = blocks.maxOfOrNull { (parseClockMinutes(it.end) + 59) / 60 } ?: 18
    val startHour = minOf(8, earliestHour).coerceIn(6, 10)
    val endHour = maxOf(18, latestEndHour).coerceIn(startHour + 6, 22)
    val startMinutes = startHour * 60
    val endMinutes = endHour * 60
    val totalMinutes = (endHour - startHour) * 60
    val hourHeight = 46.dp
    val gridHeight = hourHeight * (endHour - startHour)
    val gutterWidth = 26.dp
    val gridLineColor = colors.outlineVariant.copy(alpha = 0.42f)
    val todayHighlightColor = colors.primaryContainer.copy(alpha = 0.22f)
    val nowLineColor = colors.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "WEEKLY MATRIX",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Tap any block for details",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(gutterWidth))
                visibleDays.forEach { day ->
                    val isToday = day == today
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isToday) colors.primary else colors.surfaceContainerLow,
                            contentColor = if (isToday) colors.onPrimary else colors.onSurfaceVariant,
                        ) {
                            Text(
                                text = day.short,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight),
            ) {
                Box(
                    modifier = Modifier
                        .width(gutterWidth)
                        .fillMaxHeight(),
                ) {
                    (startHour until endHour step 2).forEach { hour ->
                        val offsetY = hourHeight * (hour - startHour)
                        val label = when {
                            hour < 12 -> "${hour}a"
                            hour == 12 -> "12p"
                            else -> "${hour - 12}p"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.offset(y = offsetY - 6.dp),
                        )
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    val colWidth = maxWidth / visibleDays.size
                    val todayColIndex = visibleDays.indexOf(today)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (todayColIndex >= 0) {
                            val colW = size.width / visibleDays.size
                            drawRect(
                                color = todayHighlightColor,
                                topLeft = Offset(todayColIndex * colW, 0f),
                                size = androidx.compose.ui.geometry.Size(colW, size.height),
                            )
                        }
                        val stepPx = size.height / (endHour - startHour)
                        for (h in 0..(endHour - startHour) step 2) {
                            val y = h * stepPx
                            drawLine(
                                color = gridLineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.5f,
                            )
                        }
                        if (todayColIndex >= 0 && nowMinutes in startMinutes..endMinutes) {
                            val colW = size.width / visibleDays.size
                            val nowFrac = (nowMinutes - startMinutes).toFloat() / totalMinutes.toFloat()
                            val nowY = (nowFrac * size.height).coerceIn(4f, size.height - 4f)
                            val colStart = todayColIndex * colW
                            drawLine(
                                color = nowLineColor.copy(alpha = 0.85f),
                                start = Offset(colStart, nowY),
                                end = Offset(colStart + colW, nowY),
                                strokeWidth = 2.dp.toPx(),
                            )
                            drawCircle(
                                color = nowLineColor,
                                radius = 3.5.dp.toPx(),
                                center = Offset(colStart + 3.dp.toPx(), nowY),
                            )
                        }
                    }

                    blocks.forEach { block ->
                        val dayIndex = visibleDays.indexOf(block.day)
                        if (dayIndex < 0) return@forEach

                        val startMin = parseClockMinutes(block.start)
                        val durMin = sessionDurationMinutes(block.start, block.end)
                        val topFrac = ((startMin - startMinutes).toFloat() / totalMinutes).coerceIn(0f, 0.94f)
                        val heightFrac = (durMin.toFloat() / totalMinutes).coerceIn(0.08f, 1f - topFrac)

                        val (container, content, spine) = when (block.toneIndex % 3) {
                            0 -> Triple(
                                colors.primaryContainer,
                                colors.onPrimaryContainer,
                                colors.primary,
                            )

                            1 -> Triple(
                                colors.tertiaryContainer,
                                colors.onTertiaryContainer,
                                colors.tertiary,
                            )

                            else -> Triple(
                                colors.secondaryContainer,
                                colors.onSecondaryContainer,
                                colors.secondary,
                            )
                        }

                        Surface(
                            onClick = { onBlockClick(block.id) },
                            modifier = Modifier
                                .offset(
                                    x = colWidth * dayIndex + 2.dp,
                                    y = gridHeight * topFrac,
                                )
                                .width((colWidth - 4.dp).coerceAtLeast(24.dp))
                                .height((gridHeight * heightFrac - 2.dp).coerceAtLeast(36.dp)),
                            shape = ScheduleBlockShape,
                            color = container,
                            contentColor = content,
                        ) {
                            Row(modifier = Modifier.fillMaxSize().height(IntrinsicSize.Min)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .background(spine),
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 3.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = block.code,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            lineHeight = 11.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = abbreviateRoom(block.room),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            lineHeight = 11.sp,
                                        ),
                                        color = content.copy(alpha = 0.78f),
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
    }
}

/**
 * Compact Monday–Saturday workload bar strip showing hours per day; tapping any day selects it.
 */
@Composable
fun WeekLoadStrip(
    title: String = "WEEKLY LOAD",
    minutesByDay: Map<ClassDay, Int>,
    selectedDay: ClassDay,
    onSelectDay: (ClassDay) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val maxMinutes = (minutesByDay.values.maxOrNull() ?: 60).coerceAtLeast(60)
    val totalMinutes = minutesByDay.values.sum()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${formatDurationShort(totalMinutes)} total",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ClassDay.entries.forEach { day ->
                    val mins = minutesByDay[day] ?: 0
                    val isSelected = day == selectedDay
                    val targetFrac = if (mins == 0) 0f else (mins.toFloat() / maxMinutes).coerceIn(0.18f, 1f)
                    val animFrac by animateFloatAsState(
                        targetValue = targetFrac,
                        animationSpec = KoMotion.gentle,
                        label = "loadBar_${day.short}",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDay(day) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (mins > 0) formatDurationShort(mins) else "Free",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(colors.surfaceContainerHighest),
                            )
                            if (mins > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .fillMaxHeight(animFrac)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (isSelected) colors.primary else colors.tertiary,
                                        ),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = day.short,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.primary else colors.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact horizontal deadline preview strip shown in Schedule & Calendar Sync views so upcoming
 * assignments, activities, and quizzes sit alongside weekly classes.
 */
@Composable
fun UpcomingDeadlinesChipRow(
    deadlines: List<StudentDueSoonItem>,
    onSelectDeadline: (StudentDueSoonItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (deadlines.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "UPCOMING DEADLINES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.primary,
            )
            Text(
                text = "${deadlines.size} due",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            deadlines.forEach { item ->
                val bg = if (item.isOverdue) colors.errorContainer else colors.surfaceContainerLow
                val fg = if (item.isOverdue) colors.onErrorContainer else colors.onSurface
                Surface(
                    onClick = { onSelectDeadline(item) },
                    shape = RoundedCornerShape(18.dp),
                    color = bg,
                    contentColor = fg,
                    border = BorderStroke(
                        1.dp,
                        if (item.isOverdue) colors.error.copy(alpha = 0.4f) else colors.outlineVariant.copy(alpha = 0.45f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .width(196.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = if (item.isOverdue) colors.error else colors.primary,
                            )
                            Text(
                                text = "${item.subjectCode} · ${item.type.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isOverdue) colors.error else colors.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatClassworkDueLabel(item.dueAt, item.dueDate, item.isOverdue),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

package com.example.myapplication.widget

import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession

/**
 * Pure-KMP clock and schedule resolver for home-screen widgets.
 *
 * Uses ISO-8601 day-of-week (`1 = Monday .. 6 = Saturday, 7 = Sunday`) so Sunday rollovers
 * work properly even though [ClassDay] only models Monday through Saturday.
 */
data class TimedSession<T>(
    val day: ClassDay,
    val startMinutes: Int,
    val endMinutes: Int,
    val startLabel: String,
    val endLabel: String,
    val room: String,
    val payload: T,
)

sealed interface WidgetScheduleStatus<out T> {
    data class InProgress<T>(
        val session: TimedSession<T>,
        val minutesRemaining: Int,
        val progressFraction: Float,
    ) : WidgetScheduleStatus<T>

    data class UpNextToday<T>(
        val session: TimedSession<T>,
        val minutesUntilStart: Int,
    ) : WidgetScheduleStatus<T>

    data class NextTeachingDay<T>(
        val day: ClassDay,
        val daysAway: Int,
        val session: TimedSession<T>,
    ) : WidgetScheduleStatus<T>

    data object NoSchedule : WidgetScheduleStatus<Nothing>
}

object WidgetClockResolver {

    /**
     * Parses 12-hour ("8:00 AM", "1:30 PM", "12:00 PM") and 24-hour ("08:00", "14:30", "08:00:00")
     * labels into minutes since midnight (`0..1439`). Returns `null` for blank/TBA/invalid values.
     */
    fun parseTimeLabelToMinutes(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.equals("TBA", ignoreCase = true) || trimmed == "—") {
            return null
        }
        val match = Regex(
            "^(\\d{1,2}):(\\d{2})(?::\\d{2})?\\s*(AM|PM)?$",
            RegexOption.IGNORE_CASE,
        ).matchEntire(trimmed) ?: return null

        val rawHour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        if (minute !in 0..59) return null

        val meridiem = match.groupValues[3]
        val hour24 = when {
            meridiem.equals("AM", ignoreCase = true) -> {
                if (rawHour !in 1..12) return null
                rawHour % 12
            }
            meridiem.equals("PM", ignoreCase = true) -> {
                if (rawHour !in 1..12) return null
                (rawHour % 12) + 12
            }
            else -> {
                if (rawHour !in 0..23) return null
                rawHour
            }
        }
        return hour24 * 60 + minute
    }

    fun isoDayOfWeekToClassDay(isoDayOfWeek: Int): ClassDay? = when (isoDayOfWeek) {
        1 -> ClassDay.Mon
        2 -> ClassDay.Tue
        3 -> ClassDay.Wed
        4 -> ClassDay.Thu
        5 -> ClassDay.Fri
        6 -> ClassDay.Sat
        7 -> ClassDay.Sun
        else -> null
    }

    fun classDayToIsoDayOfWeek(day: ClassDay): Int = when (day) {
        ClassDay.Mon -> 1
        ClassDay.Tue -> 2
        ClassDay.Wed -> 3
        ClassDay.Thu -> 4
        ClassDay.Fri -> 5
        ClassDay.Sat -> 6
        ClassDay.Sun -> 7
    }

    /** Converts a [ClassSession] + payload into a validated [TimedSession], skipping TBA/invalid times. */
    fun <T> toTimedSession(session: ClassSession, payload: T): TimedSession<T>? {
        val startMin = parseTimeLabelToMinutes(session.start) ?: return null
        val parsedEnd = parseTimeLabelToMinutes(session.end)
        val endMin = when {
            parsedEnd != null && parsedEnd > startMin -> parsedEnd
            else -> (startMin + 60).coerceAtMost(24 * 60)
        }
        return TimedSession(
            day = session.day,
            startMinutes = startMin,
            endMinutes = endMin,
            startLabel = session.start.trim(),
            endLabel = session.end.trim(),
            room = session.room.trim().ifEmpty { "TBA" },
            payload = payload,
        )
    }

    /**
     * Resolves the live class status at `(isoDayOfWeek, nowMinutes)`:
     * 1. Currently in progress (`start <= now < end`)
     * 2. Next session later today (`start > now`)
     * 3. First session on the next active teaching day (wrapping across Sunday)
     * 4. [WidgetScheduleStatus.NoSchedule] when there are no timed sessions
     */
    fun <T> resolveScheduleStatus(
        isoDayOfWeek: Int,
        nowMinutes: Int,
        sessions: List<TimedSession<T>>,
    ): WidgetScheduleStatus<T> {
        if (sessions.isEmpty()) return WidgetScheduleStatus.NoSchedule
        val safeIsoDay = if (isoDayOfWeek in 1..7) isoDayOfWeek else 1
        val safeNow = nowMinutes.coerceIn(0, 24 * 60 - 1)

        val todayClassDay = isoDayOfWeekToClassDay(safeIsoDay)
        if (todayClassDay != null) {
            val todaySessions = sessions
                .filter { it.day == todayClassDay }
                .sortedWith(compareBy<TimedSession<T>> { it.startMinutes }.thenBy { it.endMinutes })

            val active = todaySessions.firstOrNull { safeNow >= it.startMinutes && safeNow < it.endMinutes }
            if (active != null) {
                val total = (active.endMinutes - active.startMinutes).coerceAtLeast(1)
                val elapsed = (safeNow - active.startMinutes).coerceIn(0, total)
                val remaining = (active.endMinutes - safeNow).coerceAtLeast(1)
                return WidgetScheduleStatus.InProgress(
                    session = active,
                    minutesRemaining = remaining,
                    progressFraction = (elapsed.toFloat() / total.toFloat()).coerceIn(0f, 1f),
                )
            }

            val upcomingToday = todaySessions.firstOrNull { it.startMinutes > safeNow }
            if (upcomingToday != null) {
                return WidgetScheduleStatus.UpNextToday(
                    session = upcomingToday,
                    minutesUntilStart = (upcomingToday.startMinutes - safeNow).coerceAtLeast(1),
                )
            }
        }

        // Look forward 1..7 days (wrapping across Sunday) for the earliest upcoming teaching day.
        for (offset in 1..7) {
            val candidateIso = ((safeIsoDay - 1 + offset) % 7) + 1
            val candidateDay = isoDayOfWeekToClassDay(candidateIso) ?: continue
            val daySessions = sessions
                .filter { it.day == candidateDay }
                .sortedWith(compareBy<TimedSession<T>> { it.startMinutes }.thenBy { it.endMinutes })
            val first = daySessions.firstOrNull()
            if (first != null) {
                return WidgetScheduleStatus.NextTeachingDay(
                    day = candidateDay,
                    daysAway = offset,
                    session = first,
                )
            }
        }

        return WidgetScheduleStatus.NoSchedule
    }

    /**
     * Finds the next active [ClassDay] strictly after [isoDayOfWeek], returning `(day, daysAway)`
     * where `daysAway` is in `1..7`.
     */
    fun nextActiveDayAfter(
        isoDayOfWeek: Int,
        availableDays: Set<ClassDay>,
    ): Pair<ClassDay, Int>? {
        if (availableDays.isEmpty()) return null
        val safeIsoDay = if (isoDayOfWeek in 1..7) isoDayOfWeek else 1
        for (offset in 1..7) {
            val candidateIso = ((safeIsoDay - 1 + offset) % 7) + 1
            val candidateDay = isoDayOfWeekToClassDay(candidateIso) ?: continue
            if (candidateDay in availableDays) {
                return candidateDay to offset
            }
        }
        return null
    }

    /**
     * Returns the next interesting minute boundary today (start or end of a session strictly after
     * [nowMinutes]) so the Android widget scheduler can schedule a single exact/inexact alarm
     * right when the active class starts or ends.
     */
    fun <T> nextBoundaryMinutesToday(
        isoDayOfWeek: Int,
        nowMinutes: Int,
        sessions: List<TimedSession<T>>,
    ): Int? {
        val todayClassDay = isoDayOfWeekToClassDay(isoDayOfWeek) ?: return null
        val boundaries = sessions
            .filter { it.day == todayClassDay }
            .flatMap { listOf(it.startMinutes, it.endMinutes) }
            .filter { it > nowMinutes && it < 24 * 60 }
        return boundaries.minOrNull()
    }

    /** Formats a relative countdown like `"in 15m"`, `"in 1h 20m"`, or `"25m left"`. */
    fun formatCountdown(minutes: Int, suffix: String = "", prefix: String = ""): String {
        val clamped = minutes.coerceAtLeast(1)
        val hours = clamped / 60
        val mins = clamped % 60
        val core = when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
        return buildString {
            if (prefix.isNotEmpty()) append(prefix)
            append(core)
            if (suffix.isNotEmpty()) append(suffix)
        }
    }

    fun formatDaysAwayLabel(day: ClassDay, daysAway: Int): String = when (daysAway) {
        1 -> "Tomorrow"
        else -> day.short
    }
}

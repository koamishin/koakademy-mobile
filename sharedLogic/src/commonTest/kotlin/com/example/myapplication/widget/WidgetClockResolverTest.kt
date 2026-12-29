package com.example.myapplication.widget

import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WidgetClockResolverTest {

    @Test
    fun parses12HourAnd24HourTimeLabels() {
        assertEquals(8 * 60, WidgetClockResolver.parseTimeLabelToMinutes("8:00 AM"))
        assertEquals(12 * 60, WidgetClockResolver.parseTimeLabelToMinutes("12:00 PM"))
        assertEquals(0, WidgetClockResolver.parseTimeLabelToMinutes("12:00 AM"))
        assertEquals(13 * 60 + 30, WidgetClockResolver.parseTimeLabelToMinutes("1:30 PM"))
        assertEquals(14 * 60 + 45, WidgetClockResolver.parseTimeLabelToMinutes("14:45"))
        assertEquals(9 * 60 + 15, WidgetClockResolver.parseTimeLabelToMinutes("09:15:00"))
        assertNull(WidgetClockResolver.parseTimeLabelToMinutes("TBA"))
        assertNull(WidgetClockResolver.parseTimeLabelToMinutes(""))
        assertNull(WidgetClockResolver.parseTimeLabelToMinutes("25:00"))
    }

    @Test
    fun resolvesInProgressAndProgressFraction() {
        val sessions = listOfNotNull(
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Wed, "10:00 AM", "11:00 AM", "Room 304"),
                "CS 201",
            ),
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Wed, "1:00 PM", "2:30 PM", "Lab 2"),
                "CS 210",
            ),
        )

        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = 3, // Wednesday
            nowMinutes = 10 * 60 + 15,
            sessions = sessions,
        )
        val active = assertIs<WidgetScheduleStatus.InProgress<String>>(status)
        assertEquals("CS 201", active.session.payload)
        assertEquals(45, active.minutesRemaining)
        assertTrue(active.progressFraction in 0.24f..0.26f)
    }

    @Test
    fun resolvesUpNextTodayAndBoundaryMinutes() {
        val sessions = listOfNotNull(
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Tue, "8:00 AM", "9:30 AM", "Room 201"),
                "MATH 102",
            ),
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Tue, "10:00 AM", "11:30 AM", "Room 118"),
                "GE 105",
            ),
        )

        val status = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = 2, // Tuesday
            nowMinutes = 9 * 60 + 40,
            sessions = sessions,
        )
        val upNext = assertIs<WidgetScheduleStatus.UpNextToday<String>>(status)
        assertEquals("GE 105", upNext.session.payload)
        assertEquals(20, upNext.minutesUntilStart)

        assertEquals(10 * 60, WidgetClockResolver.nextBoundaryMinutesToday(2, 9 * 60 + 40, sessions))
        assertEquals(11 * 60 + 30, WidgetClockResolver.nextBoundaryMinutesToday(2, 10 * 60 + 5, sessions))
        assertNull(WidgetClockResolver.nextBoundaryMinutesToday(2, 12 * 60, sessions))
    }

    @Test
    fun rollsOverAfterHoursAndAcrossSunday() {
        val sessions = listOfNotNull(
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Mon, "8:00 AM", "9:00 AM", "Room 101"),
                "CS 101",
            ),
            WidgetClockResolver.toTimedSession(
                ClassSession(ClassDay.Fri, "3:00 PM", "4:00 PM", "Room 212"),
                "FIL 101",
            ),
        )

        // Friday 5:00 PM -> rolls across Saturday & Sunday to Monday (3 days away)
        val fridayEvening = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = 5,
            nowMinutes = 17 * 60,
            sessions = sessions,
        )
        val nextFromFri = assertIs<WidgetScheduleStatus.NextTeachingDay<String>>(fridayEvening)
        assertEquals(ClassDay.Mon, nextFromFri.day)
        assertEquals(3, nextFromFri.daysAway)
        assertEquals("CS 101", nextFromFri.session.payload)

        // Sunday -> Monday is 1 day away ("Tomorrow")
        val sunday = WidgetClockResolver.resolveScheduleStatus(
            isoDayOfWeek = 7,
            nowMinutes = 10 * 60,
            sessions = sessions,
        )
        val nextFromSun = assertIs<WidgetScheduleStatus.NextTeachingDay<String>>(sunday)
        assertEquals(ClassDay.Mon, nextFromSun.day)
        assertEquals(1, nextFromSun.daysAway)
        assertEquals("Tomorrow", WidgetClockResolver.formatDaysAwayLabel(nextFromSun.day, nextFromSun.daysAway))

        // nextActiveDayAfter wraps cleanly from Saturday
        val nextDay = WidgetClockResolver.nextActiveDayAfter(6, setOf(ClassDay.Mon, ClassDay.Fri))
        assertEquals(ClassDay.Mon to 2, nextDay)
    }
}

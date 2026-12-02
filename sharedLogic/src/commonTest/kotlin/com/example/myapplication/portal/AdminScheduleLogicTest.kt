package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AdminScheduleLogicTest {

    private val rooms = listOf(
        AdminRoomScheduleSummary(id = "10", name = "CS Lab 501", building = "Innovation Wing", capacity = 40),
        AdminRoomScheduleSummary(id = "20", name = "Eng Hall 209", building = "Engineering Wing", capacity = 50),
    )

    private val existingSchedules = listOf(
        AdminScheduleRecord(
            id = "1",
            classId = "101",
            day = "Monday",
            dayShort = "Mon",
            startTime = "9:00 AM",
            endTime = "10:30 AM",
            timeRange = "9:00 AM – 10:30 AM",
            subjectCode = "CS 301",
            subjectTitle = "Algorithms",
            section = "BSCS-3A",
            facultyName = "Prof. Elena Navarro",
            facultyId = "55",
            roomName = "CS Lab 501",
            roomId = "10",
            startTime24 = "09:00",
            endTime24 = "10:30",
            deliveryModeRaw = "face_to_face",
            status = "active",
        ),
        AdminScheduleRecord(
            id = "2",
            classId = "102",
            day = "Monday",
            dayShort = "Mon",
            startTime = "1:00 PM",
            endTime = "2:30 PM",
            timeRange = "1:00 PM – 2:30 PM",
            subjectCode = "IT 205",
            subjectTitle = "Networks",
            section = "BSIT-2B",
            facultyName = "Prof. Marco Reyes",
            facultyId = "66",
            roomName = "Online",
            roomId = "20", // legacy online row with stray roomId should be ignored
            startTime24 = "13:00",
            endTime24 = "14:30",
            deliveryModeRaw = "online_synchronous",
            status = "active",
        ),
        AdminScheduleRecord(
            id = "3",
            classId = "103",
            day = "Monday",
            dayShort = "Mon",
            startTime = "11:00 AM",
            endTime = "12:30 PM",
            timeRange = "11:00 AM – 12:30 PM",
            subjectCode = "CS 105",
            subjectTitle = "Discrete Math",
            section = "BSCS-1A",
            facultyName = "Prof. Elena Navarro",
            facultyId = "55",
            roomName = "Eng Hall 209",
            roomId = "20",
            startTime24 = "11:00",
            endTime24 = "12:30",
            deliveryModeRaw = "face_to_face",
            status = "cancelled",
        ),
    )

    @Test
    fun parsesAndFormats24HourTimesCorrectly() {
        assertEquals(0, parseScheduleTimeMinutes("00:00"))
        assertEquals(9 * 60, parseScheduleTimeMinutes("09:00"))
        assertEquals(23 * 60 + 59, parseScheduleTimeMinutes("23:59"))
        assertNull(parseScheduleTimeMinutes("24:00"))
        assertNull(parseScheduleTimeMinutes("09:60"))
        assertNull(parseScheduleTimeMinutes("not-a-time"))

        assertEquals("12:15 AM", formatSchedule24To12("00:15"))
        assertEquals("9:00 AM", formatSchedule24To12("09:00"))
        assertEquals("12:30 PM", formatSchedule24To12("12:30"))
        assertEquals("1:45 PM", formatSchedule24To12("13:45"))
    }

    @Test
    fun detectsRoomOverlapAndIgnoresAdjacentOrSelf() {
        val conflict = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "99",
            dayOfWeek = "Monday",
            startTime24 = "09:30",
            endTime24 = "11:00",
            deliveryModeRaw = "face_to_face",
            roomId = "10",
            facultyId = "77",
            facultyName = "Prof. Other",
        )
        assertNotNull(conflict)
        assertEquals("room", conflict.type)
        assertEquals("1", conflict.conflictingSlot.id)

        // Back-to-back starting exactly at 10:30 must NOT conflict
        val adjacent = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "99",
            dayOfWeek = "Monday",
            startTime24 = "10:30",
            endTime24 = "12:00",
            deliveryModeRaw = "face_to_face",
            roomId = "10",
            facultyId = "77",
            facultyName = "Prof. Other",
        )
        assertNull(adjacent)

        // Editing self should not conflict with itself
        val selfEdit = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "1",
            dayOfWeek = "Monday",
            startTime24 = "09:15",
            endTime24 = "10:45",
            deliveryModeRaw = "face_to_face",
            roomId = "10",
            facultyId = "55",
            facultyName = "Prof. Elena Navarro",
        )
        assertNull(selfEdit)
    }

    @Test
    fun detectsFacultyConflictAcrossDifferentRoomsAndSkipsAsyncOrCancelled() {
        // Same faculty (55) in DIFFERENT room (20) overlapping Monday 09:00-10:30
        val facultyConflict = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "99",
            dayOfWeek = "Monday",
            startTime24 = "09:30",
            endTime24 = "11:00",
            deliveryModeRaw = "face_to_face",
            roomId = "20",
            facultyId = "55",
            facultyName = "Prof. Elena Navarro",
        )
        assertNotNull(facultyConflict)
        assertEquals("faculty", facultyConflict.type)
        assertEquals("1", facultyConflict.conflictingSlot.id)

        // Asynchronous online slot does not block instructor
        val asyncSlot = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "99",
            dayOfWeek = "Monday",
            startTime24 = "09:30",
            endTime24 = "11:00",
            deliveryModeRaw = "online",
            roomId = null,
            facultyId = "55",
            facultyName = "Prof. Elena Navarro",
        )
        assertNull(asyncSlot)

        // Slot overlapping a CANCELLED slot (id = 3, 11:00-12:30 in room 20) must NOT conflict
        val overCancelled = detectLocalScheduleConflict(
            allSchedules = existingSchedules,
            rooms = rooms,
            excludeScheduleId = "99",
            dayOfWeek = "Monday",
            startTime24 = "11:00",
            endTime24 = "12:30",
            deliveryModeRaw = "face_to_face",
            roomId = "20",
            facultyId = "55",
            facultyName = "Prof. Elena Navarro",
        )
        assertNull(overCancelled)
    }

    @Test
    fun countsOnlyActivePhysicalRoomSlotsAndSortsByWeekdayAndStartTime() {
        val counts = countRoomActiveSlots(existingSchedules)
        assertEquals(mapOf("10" to 1), counts)

        val wedMorning = existingSchedules.first().copy(id = "w", day = "Wednesday", startTime24 = "08:00")
        val monAfternoon = existingSchedules.first().copy(id = "m2", day = "Monday", startTime24 = "14:00")
        val monEarly = existingSchedules.first().copy(id = "m1", day = "Mon", startTime24 = "07:30")
        val sorted = listOf(wedMorning, monAfternoon, monEarly).sortedBy(::scheduleSortKey)
        assertEquals(listOf("m1", "m2", "w"), sorted.map { it.id })
    }
}

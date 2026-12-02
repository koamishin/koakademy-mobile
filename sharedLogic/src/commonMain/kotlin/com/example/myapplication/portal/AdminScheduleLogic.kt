package com.example.myapplication.portal

/** Detected scheduling conflict (room double-booking or instructor overlap). */
data class ScheduleConflict(
    val type: String, // "room" | "faculty"
    val message: String,
    val conflictingSlot: AdminScheduleRecord,
)

fun normalizeScheduleDay(raw: String): String = when (raw.trim().lowercase().take(3)) {
    "mon" -> "Monday"
    "tue" -> "Tuesday"
    "wed" -> "Wednesday"
    "thu" -> "Thursday"
    "fri" -> "Friday"
    "sat" -> "Saturday"
    "sun" -> "Sunday"
    else -> "Monday"
}

fun parseScheduleTimeMinutes(hhmm: String): Int? {
    val parts = hhmm.trim().split(':')
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

fun formatSchedule24To12(hhmm: String): String {
    val mins = parseScheduleTimeMinutes(hhmm) ?: return hhmm
    val h24 = mins / 60
    val m = mins % 60
    val amPm = if (h24 >= 12) "PM" else "AM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    val mStr = m.toString().padStart(2, '0')
    return "$h12:$mStr $amPm"
}

fun scheduleSortKey(s: AdminScheduleRecord): String {
    val dayRank = when (normalizeScheduleDay(s.day).lowercase()) {
        "monday" -> 1
        "tuesday" -> 2
        "wednesday" -> 3
        "thursday" -> 4
        "friday" -> 5
        "saturday" -> 6
        "sunday" -> 7
        else -> 9
    }
    val startMin = parseScheduleTimeMinutes(s.startTime24) ?: 9999
    return "$dayRank-${startMin.toString().padStart(4, '0')}"
}

fun isOnlineDeliveryMode(deliveryModeRaw: String): Boolean =
    deliveryModeRaw.trim().lowercase() in setOf("online", "online_synchronous", "online_asynchronous")

fun isAsyncOnlineDeliveryMode(deliveryModeRaw: String): Boolean =
    deliveryModeRaw.trim().lowercase() in setOf("online", "online_asynchronous")

/**
 * Counts active, non-online physical room bookings per room ID.
 */
fun countRoomActiveSlots(schedules: List<AdminScheduleRecord>): Map<String, Int> =
    schedules
        .filter { slot ->
            slot.roomId.isNotBlank() &&
                !isOnlineDeliveryMode(slot.deliveryModeRaw) &&
                !slot.status.equals("cancelled", ignoreCase = true)
        }
        .groupingBy { it.roomId }
        .eachCount()

/**
 * Detects local room double-booking or instructor overlap for a proposed schedule slot.
 * Mirrors the KoAkademy server rules (`AdminRecordsApiController::detectScheduleConflict`).
 */
fun detectLocalScheduleConflict(
    allSchedules: List<AdminScheduleRecord>,
    rooms: List<AdminRoomScheduleSummary>,
    excludeScheduleId: String?,
    dayOfWeek: String,
    startTime24: String,
    endTime24: String,
    deliveryModeRaw: String,
    roomId: String?,
    facultyId: String = "",
    facultyName: String = "",
    status: String = "active",
): ScheduleConflict? {
    if (status.equals("cancelled", ignoreCase = true)) return null
    val startMin = parseScheduleTimeMinutes(startTime24) ?: return null
    val endMin = parseScheduleTimeMinutes(endTime24) ?: return null
    if (endMin <= startMin) return null

    val normalizedDay = normalizeScheduleDay(dayOfWeek)
    val isOnline = isOnlineDeliveryMode(deliveryModeRaw)
    val isAsync = isAsyncOnlineDeliveryMode(deliveryModeRaw)

    // 1. Physical room conflict
    if (!isOnline && !roomId.isNullOrBlank()) {
        val roomConflict = allSchedules.firstOrNull { other ->
            other.id != excludeScheduleId &&
                !other.status.equals("cancelled", ignoreCase = true) &&
                !isOnlineDeliveryMode(other.deliveryModeRaw) &&
                other.roomId == roomId &&
                normalizeScheduleDay(other.day).equals(normalizedDay, ignoreCase = true) &&
                overlapsWindow(startMin, endMin, other)
        }
        if (roomConflict != null) {
            val roomName = rooms.firstOrNull { it.id == roomId }?.name
                ?: roomConflict.roomName.ifBlank { "Selected room" }
            val sec = roomConflict.section.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            return ScheduleConflict(
                type = "room",
                message = "$roomName is already booked on $normalizedDay (${roomConflict.timeRange}) by ${roomConflict.subjectCode}$sec.",
                conflictingSlot = roomConflict,
            )
        }
    }

    // 2. Instructor / faculty conflict (skipped for asynchronous online meetings)
    val cleanFacultyId = facultyId.trim()
    val cleanFacultyName = facultyName.trim()
    val hasFacultyIdentity = cleanFacultyId.isNotEmpty() ||
        (cleanFacultyName.isNotEmpty() && !cleanFacultyName.equals("TBA", ignoreCase = true))

    if (!isAsync && hasFacultyIdentity) {
        val facultyConflict = allSchedules.firstOrNull { other ->
            other.id != excludeScheduleId &&
                !other.status.equals("cancelled", ignoreCase = true) &&
                !isAsyncOnlineDeliveryMode(other.deliveryModeRaw) &&
                normalizeScheduleDay(other.day).equals(normalizedDay, ignoreCase = true) &&
                matchesSameFaculty(cleanFacultyId, cleanFacultyName, other) &&
                overlapsWindow(startMin, endMin, other)
        }
        if (facultyConflict != null) {
            val instructorLabel = cleanFacultyName.ifBlank { facultyConflict.facultyName.ifBlank { "Assigned instructor" } }
            val sec = facultyConflict.section.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            return ScheduleConflict(
                type = "faculty",
                message = "$instructorLabel is already teaching ${facultyConflict.subjectCode}$sec on $normalizedDay (${facultyConflict.timeRange}).",
                conflictingSlot = facultyConflict,
            )
        }
    }

    return null
}

private fun matchesSameFaculty(
    facultyId: String,
    facultyName: String,
    other: AdminScheduleRecord,
): Boolean {
    if (facultyId.isNotEmpty() && other.facultyId.isNotBlank()) {
        return facultyId == other.facultyId.trim()
    }
    return facultyName.isNotEmpty() &&
        !facultyName.equals("TBA", ignoreCase = true) &&
        other.facultyName.trim().equals(facultyName, ignoreCase = true)
}

private fun overlapsWindow(startMin: Int, endMin: Int, other: AdminScheduleRecord): Boolean {
    val oStart = parseScheduleTimeMinutes(other.startTime24) ?: return false
    val oEnd = parseScheduleTimeMinutes(other.endTime24) ?: return false
    return startMin < oEnd && endMin > oStart
}

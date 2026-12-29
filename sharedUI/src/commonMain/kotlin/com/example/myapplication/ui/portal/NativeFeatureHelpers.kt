package com.example.myapplication.ui.portal

import com.example.myapplication.portal.BillingTerm
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.Payment
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.parseClockMinutes
import com.example.myapplication.ui.CalendarEventSpec
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.PdfTableRow
import com.example.myapplication.ui.student.formatMoney
import com.example.myapplication.ui.student.formatRating

const val SUPPORT_REGISTRAR_EMAIL = "registrar@school.edu"
const val SUPPORT_HELPDESK_EMAIL = "it-helpdesk@school.edu"
const val SUPPORT_REGISTRAR_PHONE = "+63285550142"

val FACULTY_QUICK_REPLIES = listOf(
    "Approved — see remarks",
    "Office hours today 2:00 PM",
    "Please submit before Friday",
    "Noted, thank you for letting me know.",
)

data class UpcomingAssessment(val title: String, val dueLabel: String)

fun upcomingAssessmentFor(courseCode: String): UpcomingAssessment = when (courseCode.trim().uppercase()) {
    "CS 201" -> UpcomingAssessment("Tree Traversal Lab", "In 2 days")
    "CS 210" -> UpcomingAssessment("OOP Design Quiz", "In 4 days")
    "MATH 102" -> UpcomingAssessment("Graph Theory Exam", "In 5 days")
    "GE 105" -> UpcomingAssessment("Ethics Case Essay", "In 6 days")
    "FIL 101" -> UpcomingAssessment("Talumpati Outline", "In 1 week")
    "PE 102" -> UpcomingAssessment("Fitness Practical", "In 1 week")
    else -> UpcomingAssessment("Module Check-in", "Next week")
}

private fun csvEscape(value: String): String {
    val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
    return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
}

/** Formats a section roster + live roll-call state as CSV for faculty records. */
fun buildAttendanceCsv(
    section: FacultySection,
    attendanceStatus: (String) -> String,
): String = buildString {
    appendLine("Section,Student ID,Name,Session Status,Standing,Rating,Term Attendance %")
    section.roster.forEach { student ->
        val row = listOf(
            section.code,
            student.id,
            student.name,
            attendanceStatus(student.id),
            student.standing.label,
            student.rating,
            "${student.attendancePercent}%",
        ).joinToString(",") { csvEscape(it) }
        appendLine(row)
    }
}

private val HONORIFICS = setOf("prof", "dr", "coach", "g", "mr", "ms", "mrs")

/** Derives an institutional email address for faculty/students from display name. */
fun deriveInstitutionalEmail(fullName: String): String {
    val trimmed = fullName.trim()
    if (trimmed.equals("Prof. Marisol Cruz", ignoreCase = true)) return "m.cruz@school.edu"
    if (trimmed.equals("Ada Santos", ignoreCase = true)) return "ada.santos@school.edu"

    val rawTokens = trimmed
        .split(' ', '\t')
        .map { token -> token.trim().trimEnd('.') }
        .filter { it.isNotEmpty() }

    val meaningful = rawTokens.dropWhile { it.lowercase() in HONORIFICS }
        .ifEmpty { rawTokens }
        .map { token ->
            buildString {
                for (ch in token.lowercase()) {
                    when {
                        ch in 'a'..'z' || ch in '0'..'9' -> append(ch)
                        ch == 'ñ' -> append('n')
                    }
                }
            }
        }
        .filter { it.isNotEmpty() }

    if (meaningful.isEmpty()) return "portal@school.edu"
    if (meaningful.size == 1) return "${meaningful.first()}@school.edu"
    val firstInitial = meaningful.first().first()
    val lastName = meaningful.last()
    return "$firstInitial.$lastName@school.edu"
}

fun classDayToIcsByDay(day: ClassDay): String = when (day) {
    ClassDay.Mon -> "MO"
    ClassDay.Tue -> "TU"
    ClassDay.Wed -> "WE"
    ClassDay.Thu -> "TH"
    ClassDay.Fri -> "FR"
    ClassDay.Sat -> "SA"
    ClassDay.Sun -> "SU"
}

fun buildWeeklyRRule(days: List<ClassDay>): String {
    val ordered = days.distinct().sortedBy { it.ordinal }
    val byDay = ordered.joinToString(",") { classDayToIcsByDay(it) }
    return if (byDay.isEmpty()) "FREQ=WEEKLY" else "FREQ=WEEKLY;BYDAY=$byDay"
}

private fun anchorDateFor(day: ClassDay): String = when (day) {
    ClassDay.Mon -> "20261026"
    ClassDay.Tue -> "20261027"
    ClassDay.Wed -> "20261028"
    ClassDay.Thu -> "20261029"
    ClassDay.Fri -> "20261030"
    ClassDay.Sat -> "20261031"
    ClassDay.Sun -> "20261101"
}

private fun formatIcsTime(minutes: Int): String {
    val safe = minutes.coerceIn(0, 23 * 60 + 59)
    val h = (safe / 60).toString().padStart(2, '0')
    val m = (safe % 60).toString().padStart(2, '0')
    return "${h}${m}00"
}

private fun buildIcsDocument(calName: String, events: List<String>): String = buildString {
    append("BEGIN:VCALENDAR\r\n")
    append("VERSION:2.0\r\n")
    append("PRODID:-//KoAkademy//Mobile Portal//EN\r\n")
    append("X-WR-CALNAME:$calName\r\n")
    events.forEach { append(it) }
    append("END:VCALENDAR\r\n")
}

/**
 * A recurring weekly class series grouped by `(startMinutes, endMinutes, room)` so a course with
 * separate Lecture and Laboratory times or rooms syncs accurately without collapsing onto one slot.
 */
data class RecurringClassSeries(
    val seriesKey: String,
    val courseCode: String,
    val courseTitle: String,
    val instructor: String,
    val section: String,
    val units: Int,
    val room: String,
    val days: List<ClassDay>,
    val startMinutes: Int,
    val endMinutes: Int,
    val rrule: String,
)

private fun normalizeIsoDateCompact(isoDate: String?): String? {
    val clean = isoDate?.trim()?.take(10) ?: return null
    if (clean.length != 10 || clean[4] != '-' || clean[7] != '-') return null
    val digits = clean.replace("-", "")
    return digits.takeIf { it.length == 8 && it.all(Char::isDigit) }
}

private fun sanitizeSeriesToken(raw: String): String = buildString {
    raw.trim().forEach { ch ->
        if (ch.isLetterOrDigit()) append(ch.uppercaseChar())
    }
}.ifEmpty { "CLASS" }

/** Stable semester key used to scope synced calendar events (`koakademy://schedule/<termKey>/...`). */
fun studentScheduleTermKey(data: StudentPortalData): String {
    val sy = data.schoolYear.trim().ifEmpty {
        data.term.substringAfter("A.Y.", "").trim().ifEmpty { data.termShort }
    }
    return "${sanitizeSeriesToken(sy)}-S${data.semester.coerceAtLeast(1)}"
}

/**
 * Splits a student's current-semester courses into accurate recurring weekly series grouped by
 * `(startMinutes, endMinutes, room)`. Uses `UNTIL=<termEndDate>` when the server exposes semester
 * end dates, or falls back to `COUNT=48` for older/sample payloads.
 */
fun buildStudentRecurringSeries(data: StudentPortalData): List<RecurringClassSeries> {
    val untilCompact = normalizeIsoDateCompact(data.termEndDate)
    val rruleTail = if (untilCompact != null) {
        ";UNTIL=${untilCompact}T235959Z"
    } else {
        ";COUNT=48"
    }

    return data.courses.flatMap { course ->
        val grouped = course.sessions
            .groupBy { session ->
                val startMin = parseClockMinutes(session.start)
                val endMin = parseClockMinutes(session.end).coerceAtLeast(startMin + 30)
                Triple(startMin, endMin, session.room.trim().ifEmpty { "Campus" })
            }
            .entries
            .sortedWith(
                compareBy<Map.Entry<Triple<Int, Int, String>, List<ClassSession>>>(
                    { it.value.minOf { s -> s.day.ordinal } },
                    { it.key.first },
                    { it.key.third },
                ),
            )

        grouped.map { (key, matchingSessions) ->
            val (startMin, endMin, room) = key
            val orderedDays = matchingSessions.map { it.day }.distinct().sortedBy { it.ordinal }
            val byDayToken = orderedDays.joinToString("") { classDayToIcsByDay(it) }
            val seriesKey = listOf(
                sanitizeSeriesToken(course.code),
                startMin.toString(),
                endMin.toString(),
                sanitizeSeriesToken(room).take(16),
                byDayToken,
            ).joinToString("_")
            RecurringClassSeries(
                seriesKey = seriesKey,
                courseCode = course.code,
                courseTitle = course.title,
                instructor = course.instructor,
                section = data.section,
                units = course.units,
                room = room,
                days = orderedDays,
                startMinutes = startMin,
                endMinutes = endMin,
                rrule = "${buildWeeklyRRule(orderedDays)}$rruleTail",
            )
        }
    }
}

/** Builds recurring RFC-5545 calendar series for all faculty teaching sessions. */
fun buildFacultyRecurringSeries(
    data: com.example.myapplication.portal.FacultyPortalData,
    instructorName: String = data.department,
): List<RecurringClassSeries> {
    val result = mutableListOf<RecurringClassSeries>()
    for (sec in data.sections) {
        val grouped = sec.sessions.groupBy { slot ->
            Triple(
                com.example.myapplication.portal.parseClockMinutes(slot.start),
                com.example.myapplication.portal.parseClockMinutes(slot.end),
                slot.room.ifBlank { sec.room }.ifBlank { "TBA" },
            )
        }
        grouped.forEach { (key, slots) ->
            val (startMin, rawEndMin, room) = key
            if (startMin < 0) return@forEach
            val endMin = if (rawEndMin > startMin) rawEndMin else startMin + 60
            val orderedDays = slots.map { it.day }.distinct().sortedBy { it.ordinal }
            if (orderedDays.isEmpty()) return@forEach
            val byDayToken = orderedDays.joinToString("") { it.short.take(2).uppercase() }
            val seriesKey = listOf(
                "FAC",
                sanitizeSeriesToken(sec.code),
                startMin.toString(),
                endMin.toString(),
                sanitizeSeriesToken(room).take(16),
                byDayToken,
            ).joinToString("_")
            result += RecurringClassSeries(
                seriesKey = seriesKey,
                courseCode = sec.code,
                courseTitle = sec.title,
                instructor = instructorName.ifBlank { data.department },
                section = sec.code,
                units = 3,
                room = room,
                days = orderedDays,
                startMinutes = startMin,
                endMinutes = endMin,
                rrule = buildWeeklyRRule(orderedDays),
            )
        }
    }
    return result
}

/** Deterministic schedule fingerprint used to detect room, time, instructor, or course load changes. */
fun computeStudentScheduleSyncHash(
    data: StudentPortalData,
    includeDeadlines: Boolean = false,
): String {
    val termKey = studentScheduleTermKey(data)
    val payload = buildString {
        append(termKey)
        append('|')
        append(data.termStartDate.orEmpty())
        append('|')
        append(data.termEndDate.orEmpty())
        buildStudentRecurringSeries(data).forEach { s ->
            append('\n')
            append(s.seriesKey)
            append('|')
            append(s.courseTitle)
            append('|')
            append(s.instructor)
            append('|')
            append(s.room)
            append('|')
            append(s.rrule)
        }
        if (includeDeadlines) {
            data.dueSoon
                .sortedWith(compareBy({ it.classId }, { it.postId }))
                .forEach { item ->
                    append("\nD|")
                    append(item.classId)
                    append('|')
                    append(item.postId)
                    append('|')
                    append(item.title)
                    append('|')
                    append(item.dueAt ?: item.dueDate.orEmpty())
                }
        }
    }
    var hash = 1125899906842597L
    for (ch in payload) {
        hash = hash * 31L + ch.code.toLong()
    }
    return hash.toULong().toString(16)
}

private fun appendIcsEvent(
    uid: String,
    summary: String,
    location: String,
    description: String,
    sessions: List<ClassSession>,
    rruleOverride: String? = null,
    reminderMinutes: Int = 0,
): String? {
    if (sessions.isEmpty()) return null
    val first = sessions.minBy { it.day.ordinal }
    val date = anchorDateFor(first.day)
    val startStr = formatIcsTime(parseClockMinutes(first.start))
    val endStr = formatIcsTime(parseClockMinutes(first.end))
    val rrule = rruleOverride ?: "${buildWeeklyRRule(sessions.map { it.day })};COUNT=48"
    return buildString {
        append("BEGIN:VEVENT\r\n")
        append("UID:$uid@koakademy.local\r\n")
        append("DTSTART:${date}T$startStr\r\n")
        append("DTEND:${date}T$endStr\r\n")
        append("RRULE:$rrule\r\n")
        append("SUMMARY:$summary\r\n")
        append("LOCATION:$location\r\n")
        append("DESCRIPTION:$description\r\n")
        if (reminderMinutes > 0) {
            append("BEGIN:VALARM\r\n")
            append("TRIGGER:-PT${reminderMinutes}M\r\n")
            append("ACTION:DISPLAY\r\n")
            append("DESCRIPTION:$summary ($location)\r\n")
            append("END:VALARM\r\n")
        }
        append("END:VEVENT\r\n")
    }
}

fun buildStudentScheduleIcs(data: StudentPortalData, reminderMinutes: Int = 15): String {
    val events = buildStudentRecurringSeries(data).mapNotNull { series ->
        val firstDay = series.days.firstOrNull() ?: return@mapNotNull null
        val date = anchorDateFor(firstDay)
        val startStr = formatIcsTime(series.startMinutes)
        val endStr = formatIcsTime(series.endMinutes)
        val summary = "${series.courseCode} — ${series.courseTitle}"
        val description = "${series.instructor} (${series.section} · ${series.units} units)"
        buildString {
            append("BEGIN:VEVENT\r\n")
            append("UID:student-${series.seriesKey}@koakademy.local\r\n")
            append("DTSTART:${date}T$startStr\r\n")
            append("DTEND:${date}T$endStr\r\n")
            append("RRULE:${series.rrule}\r\n")
            append("SUMMARY:$summary\r\n")
            append("LOCATION:${series.room}\r\n")
            append("DESCRIPTION:$description\r\n")
            if (reminderMinutes > 0) {
                append("BEGIN:VALARM\r\n")
                append("TRIGGER:-PT${reminderMinutes}M\r\n")
                append("ACTION:DISPLAY\r\n")
                append("DESCRIPTION:$summary (${series.room})\r\n")
                append("END:VALARM\r\n")
            }
            append("END:VEVENT\r\n")
        }
    }
    return buildIcsDocument("KoAkademy (${data.section})", events)
}

fun buildFacultyScheduleIcs(data: FacultyPortalData): String {
    val events = data.sections.mapNotNull { section ->
        appendIcsEvent(
            uid = "faculty-${section.code.replace(" ", "")}",
            summary = "${section.code} — ${section.title}",
            location = section.room,
            description = "${section.program} · ${section.enrolled} students",
            sessions = section.sessions,
        )
    }
    return buildIcsDocument("KoAkademy Teaching Load", events)
}

fun buildCourseCalendarEvent(
    code: String,
    title: String,
    description: String,
    sessions: List<ClassSession>,
): CalendarEventSpec {
    val sorted = sessions.sortedBy { it.day.ordinal }
    val first = sorted.firstOrNull()
    val start = first?.let { parseClockMinutes(it.start) } ?: 8 * 60
    val end = first?.let { parseClockMinutes(it.end) } ?: 9 * 60
    return CalendarEventSpec(
        title = "$code — $title",
        location = first?.room ?: "Campus",
        description = description,
        day = first?.day ?: ClassDay.Mon,
        startMinutes = start,
        endMinutes = end.coerceAtLeast(start + 30),
        rrule = if (sorted.isNotEmpty()) buildWeeklyRRule(sorted.map { it.day }) else null,
    )
}

fun buildSectionCalendarEvent(section: FacultySection): CalendarEventSpec =
    buildCourseCalendarEvent(
        code = section.code,
        title = section.title,
        description = "${section.program} (${section.yearLevel}) · ${section.enrolled} students",
        sessions = section.sessions,
    )

fun buildGradeSlipPdfSpec(account: PortalAccount, data: StudentPortalData): PdfDocumentSpec {
    val useArchive = !data.isEnrolledCurrentTerm && data.courses.isEmpty() && data.previousTermCourses.isNotEmpty()
    val targetCourses = if (useArchive) data.previousTermCourses else data.courses
    val targetUnits = if (useArchive) targetCourses.sumOf { it.units } else data.units
    val targetTerm = if (useArchive) data.previousTermLabel ?: data.term else data.term
    val gwaLabel = when {
        data.isDisplayingOverallGwa -> "Cumulative General Weighted Average"
        useArchive -> "Archived Term General Weighted Average"
        else -> "Term General Weighted Average"
    }
    return PdfDocumentSpec(
        fileName = "koakademy-grade-slip-${account.id}.pdf",
        shareTitle = "KoAkademy Grade Slip PDF",
        eyebrow = if (useArchive) "ARCHIVED GRADE SLIP" else "UNOFFICIAL GRADE SLIP",
        title = account.name ?: account.id,
        subtitle = "${account.id} · ${data.program}" +
            if (data.isEnrolledCurrentTerm && data.section.isNotBlank()) " (${data.section})" else "",
        metaLeftLabel = if (useArchive) "Archived term" else "Academic term",
        metaLeftValue = targetTerm,
        metaRightLabel = "Total load",
        metaRightValue = "$targetUnits units (${targetCourses.size} courses)",
        highlightLabel = gwaLabel,
        highlightValue = "${data.formattedDisplayGwa ?: "In progress"} · ${data.displayAcademicStanding}",
        columnLeftTitle = "Course",
        columnMiddleTitle = "Mid / Final / Att.",
        columnRightTitle = "Grade",
        rows = targetCourses.map { course ->
            PdfTableRow(
                label = "${course.code} (${course.units}u) — ${course.title}",
                detail = "${course.midtermRating} / ${course.finalRating} / ${course.attendancePercent}%",
                value = course.finalGrade,
            )
        },
        footerNote = "Generated by KoAkademy Mobile. Valid for personal & scholarship advising reference; verify official seals with the Registrar.",
    )
}

fun buildBillingStatementPdfSpec(account: PortalAccount, data: StudentPortalData): PdfDocumentSpec =
    buildTermSoaPdfSpec(account, data, data.effectiveBillingTerms.first())

fun buildTermSoaPdfSpec(
    account: PortalAccount,
    data: StudentPortalData,
    term: BillingTerm,
): PdfDocumentSpec {
    val safeTermSlug = term.id.lowercase().replace(Regex("[^a-z0-9-]+"), "-").trim('-').ifEmpty { "term" }
    val feeRows = term.fees.map { fee ->
        PdfTableRow(
            label = fee.label,
            detail = "Assessment",
            value = fee.amount,
        )
    }
    val paymentRows = term.payments.map { payment ->
        PdfTableRow(
            label = "${payment.method} (${payment.reference})",
            detail = payment.date,
            value = "-${payment.amount}",
        )
    }
    val summaryRow = PdfTableRow(
        label = "Total credited (${term.payments.size} payments)",
        detail = term.status,
        value = "-${formatMoney(term.tuitionPaid, term.currencySymbol)}",
    )
    val rows = feeRows + (if (paymentRows.isNotEmpty()) paymentRows else emptyList()) + summaryRow
    return PdfDocumentSpec(
        fileName = "koakademy-soa-${account.id}-$safeTermSlug.pdf",
        shareTitle = "KoAkademy Statement of Account (${term.termLabel})",
        eyebrow = "STATEMENT OF ACCOUNT (SOA)",
        title = account.name ?: account.id,
        subtitle = "${account.id} · ${data.program} (${data.section}) · ${term.termFull}",
        metaLeftLabel = "Assessed / Total Paid",
        metaLeftValue = "${formatMoney(term.tuitionTotal, term.currencySymbol)} / ${formatMoney(term.tuitionPaid, term.currencySymbol)}",
        metaRightLabel = "Billing status",
        metaRightValue = if (term.isSettled) "Settled" else term.tuitionDue,
        highlightLabel = if (term.isSettled) "Account Balance (Settled)" else "Remaining Balance Due",
        highlightValue = term.tuitionBalance,
        columnLeftTitle = "Particulars",
        columnMiddleTitle = "Category / Date",
        columnRightTitle = "Amount",
        rows = rows,
        footerNote = if (term.isSettled) {
            "Statement of Account for ${term.termFull}. Account settled in full — keep this PDF for registrar & clearance records."
        } else {
            "Statement of Account for ${term.termFull}. Present student ID (${account.id}) at the cashier or partner bank (${term.tuitionDue})."
        },
    )
}

fun buildReceiptPdfSpec(account: PortalAccount, payment: Payment, term: String): PdfDocumentSpec =
    PdfDocumentSpec(
        fileName = "koakademy-receipt-${payment.reference}.pdf",
        shareTitle = "KoAkademy Receipt ${payment.reference}",
        eyebrow = "OFFICIAL PAYMENT RECEIPT",
        title = account.name ?: account.id,
        subtitle = "Student ID ${account.id} · $term",
        metaLeftLabel = "Reference number",
        metaLeftValue = payment.reference,
        metaRightLabel = "Date posted",
        metaRightValue = payment.date,
        highlightLabel = "Confirmed Amount Posted",
        highlightValue = payment.amount,
        columnLeftTitle = "Transaction detail",
        columnMiddleTitle = "Status",
        columnRightTitle = "Value",
        rows = buildList {
            payment.description?.takeIf { it.isNotBlank() }?.let { desc ->
                add(PdfTableRow("Particulars", payment.status, desc))
            }
            add(PdfTableRow("Payment method", payment.status, payment.method))
            payment.originLabel?.takeIf { it.isNotBlank() }?.let { origin ->
                add(PdfTableRow("Recorded via", "Verified", origin))
            }
            payment.cashierName?.takeIf { it.isNotBlank() }?.let { cashier ->
                add(PdfTableRow("Processed by", "Staff", cashier))
            }
            add(PdfTableRow("OR / Trace reference", "Posted", payment.reference))
            payment.officialReceiptDocumentNumber?.takeIf { it.isNotBlank() }?.let { docNo ->
                add(PdfTableRow("Official eReceipt #", "Issued", docNo))
            }
            add(PdfTableRow("Amount credited", "Cleared", payment.amount))
        },
        footerNote = "Keep this digital copy for accounting clearance. Official queries require reference ${payment.reference}.",
    )

/**
 * ISO/IEC 15417 Code 128B module patterns (`11` modules per symbol 0..105, `13` modules for Stop 106).
 * Returns a flat list of modules where `true` represents a dark bar and `false` represents a space.
 */
fun encodeCode128B(text: String): List<Boolean> {
    val sanitized = text.filter { it.code in 32..126 }.ifEmpty { "0000" }
    val codes = ArrayList<Int>(sanitized.length + 3)
    codes.add(104) // Start Code B
    var checksum = 104
    sanitized.forEachIndexed { index, ch ->
        val value = ch.code - 32
        codes.add(value)
        checksum += value * (index + 1)
    }
    codes.add(checksum % 103)
    codes.add(106) // Stop

    val modules = ArrayList<Boolean>(codes.size * 11 + 2)
    codes.forEach { code ->
        val pattern = CODE_128_PATTERNS[code]
        var isBar = true
        for (widthChar in pattern) {
            val width = widthChar - '0'
            repeat(width) { modules.add(isBar) }
            isBar = !isBar
        }
    }
    return modules
}

private val CODE_128_PATTERNS = arrayOf(
    "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213",
    "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132",
    "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211",
    "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
    "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331",
    "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111",
    "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214",
    "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
    "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141",
    "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141",
    "114131", "311141", "411131", "211412", "211214", "211232", "2331112",
)

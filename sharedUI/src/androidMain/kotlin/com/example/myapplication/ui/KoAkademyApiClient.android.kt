package com.example.myapplication.ui

import com.example.myapplication.portal.Announcement
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.FeeItem
import com.example.myapplication.portal.Payment
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.server.CURRENT_MOBILE_VERSION
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ApiHttpResponse(
    val code: Int,
    val body: String = "",
    val error: String? = null,
)

private val FACULTY_ROLES = setOf(
    "professor",
    "associate_professor",
    "assistant_professor",
    "instructor",
    "part_time_faculty",
    "faculty",
    "dean",
    "associate_dean",
    "department_head",
    "program_chair",
)

actual suspend fun loginToKoAkademy(
    serverUrl: String,
    email: String,
    password: String,
): KoLoginResult = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty()) {
        return@withContext KoLoginResult.Failure("No KoAkademy server URL is configured.")
    }

    val payload = KoJson.Obj(
        mapOf(
            "email" to KoJson.Str(email.trim()),
            "password" to KoJson.Str(password),
            "device_name" to KoJson.Str("KoAkademy Android"),
        ),
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/auth/login",
        method = "POST",
        jsonBody = payload,
    )

    if (res.code == 202) {
        return@withContext KoLoginResult.Failure(
            "Two-factor verification is enabled on this account and is not yet supported in this screen.",
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        val message = extractApiErrorMessage(res.body)
            ?: res.error
            ?: if (res.code > 0) "Sign-in failed (HTTP ${res.code})" else "Unable to connect to $cleanBase"
        return@withContext KoLoginResult.Failure(message)
    }

    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoLoginResult.Failure("Unexpected response from $cleanBase")
    val data = root.obj("data") ?: root
    val token = data.str("token")?.trim().orEmpty()
    if (token.isEmpty()) {
        return@withContext KoLoginResult.Failure("Server did not issue an access token.")
    }

    val userObj = data.obj("user")
    val roleStr = userObj?.str("role")?.trim()?.lowercase().orEmpty()
    val role = if (roleStr in FACULTY_ROLES) PortalRole.Faculty else PortalRole.Student
    val fullName = userObj?.str("name")?.trim()?.ifEmpty { email.trim() } ?: email.trim()
    val userEmail = userObj?.str("email")?.trim()?.ifEmpty { email.trim() } ?: email.trim()
    val department = userObj?.str("department")?.trim().orEmpty()
    val account = PortalAccount(
        id = userEmail,
        name = fullName,
        role = role,
        affiliation = when (role) {
            PortalRole.Student -> department.ifEmpty { "Student · Connected campus" }
            PortalRole.Faculty -> department.ifEmpty { "Faculty · Connected campus" }
        },
    )

    KoLoginResult.Success(
        token = token,
        account = account,
        accountJson = serializeAccountCache(account),
    )
}

actual suspend fun fetchStudentPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<StudentPortalData> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/portal",
        method = "GET",
        bearerToken = token,
    )

    if (res.code == 401 || res.code == 403) {
        return@withContext KoPortalSyncResult.Failure(
            message = extractApiErrorMessage(res.body) ?: "Session expired. Please sign in again.",
            isUnauthorized = res.code == 401,
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext KoPortalSyncResult.Failure(
            message = res.error ?: extractApiErrorMessage(res.body) ?: "Server returned HTTP ${res.code}",
        )
    }

    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext KoPortalSyncResult.Failure("Failed to decode student portal response.")
    val parsed = parseStudentPortalFromObj(root)
        ?: return@withContext KoPortalSyncResult.Failure("Could not parse student portal data.")

    val dataObj = root.obj("data") ?: root
    val studentObj = dataObj.obj("student")
    val updatedAccount = if (studentObj != null) {
        val program = studentObj.str("program")?.trim().orEmpty()
        val yearLevel = studentObj.str("year_level")?.trim().orEmpty()
        val section = studentObj.str("section")?.trim().orEmpty()
        val affiliationParts = listOf(program, yearLevel, section).filter { it.isNotEmpty() }
        fallbackAccount.copy(
            id = studentObj.str("student_id")?.trim()?.ifEmpty { fallbackAccount.id } ?: fallbackAccount.id,
            name = studentObj.str("full_name")?.trim()?.ifEmpty { fallbackAccount.name } ?: fallbackAccount.name,
            role = PortalRole.Student,
            affiliation = if (affiliationParts.isNotEmpty()) {
                affiliationParts.joinToString(" · ")
            } else {
                fallbackAccount.affiliation
            },
        )
    } else {
        fallbackAccount
    }
    val syncedAt = dataObj.str("synced_at")?.trim()?.ifEmpty { "Just now" } ?: "Just now"
    KoPortalSyncResult.Success(
        data = parsed,
        account = updatedAccount,
        rawJson = res.body,
        syncedAt = syncedAt,
    )
}

actual suspend fun fetchFacultyPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<FacultyPortalData> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val classesRes = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes",
        method = "GET",
        bearerToken = token,
    )

    if (classesRes.code == 401 || classesRes.code == 403) {
        return@withContext KoPortalSyncResult.Failure(
            message = extractApiErrorMessage(classesRes.body) ?: "Session expired. Please sign in again.",
            isUnauthorized = classesRes.code == 401,
        )
    }

    if (classesRes.code !in 200..299 || classesRes.body.isBlank()) {
        return@withContext KoPortalSyncResult.Failure(
            message = classesRes.error ?: extractApiErrorMessage(classesRes.body) ?: "Server returned HTTP ${classesRes.code}",
        )
    }

    val classesRoot = parseKoJson(classesRes.body) as? KoJson.Obj
        ?: return@withContext KoPortalSyncResult.Failure("Failed to decode faculty classes response.")

    val profileRes = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/profile",
        method = "GET",
        bearerToken = token,
    )
    val profileData = (parseKoJson(profileRes.body) as? KoJson.Obj)?.obj("data")

    val rawClasses = classesRoot.arr("data").filterIsInstance<KoJson.Obj>()
    val meta = classesRoot.obj("meta")
    val enrichedClasses = rawClasses.take(10).map { classObj ->
        val classId = classObj.int("id", -1)
        val detailStudents = if (classId > 0) {
            val detailRes = executeApiRequest(
                endpoint = "$cleanBase/api/faculty/classes/$classId",
                method = "GET",
                bearerToken = token,
            )
            if (detailRes.code in 200..299 && detailRes.body.isNotBlank()) {
                val detailData = (parseKoJson(detailRes.body) as? KoJson.Obj)?.obj("data")
                KoJson.Arr(detailData?.arr("students").orEmpty())
            } else {
                KoJson.Arr(emptyList())
            }
        } else {
            KoJson.Arr(emptyList())
        }
        KoJson.Obj(classObj.fields + ("students" to detailStudents))
    }

    val firstClass = enrichedClasses.firstOrNull()
    val semester = firstClass?.int("semester", 1) ?: 1
    val schoolYear = firstClass?.str("school_year")?.trim()?.ifEmpty { "2026-2027" } ?: "2026-2027"
    val termShort = if (semester == 1) "First Semester" else "Second Semester"
    val facultyName = profileData?.str("full_name")?.trim().orEmpty()
        .ifEmpty { meta?.str("faculty_name")?.trim().orEmpty() }
    val department = profileData?.str("department")?.trim().orEmpty()
        .ifEmpty { "Academic Faculty" }
    val facultyIdNumber = profileData?.str("faculty_id_number")?.trim().orEmpty()

    val snapshotObj = KoJson.Obj(
        mapOf(
            "term" to KoJson.Str("$termShort · A.Y. $schoolYear"),
            "department" to KoJson.Str(department),
            "faculty_name" to KoJson.Str(facultyName),
            "faculty_id_number" to KoJson.Str(facultyIdNumber),
            "classes" to KoJson.Arr(enrichedClasses),
            "synced_at" to KoJson.Str("Just now"),
        ),
    )
    val rawSnapshot = snapshotObj.toJsonText()
    val parsed = parseCachedFacultyPortal(rawSnapshot)
        ?: return@withContext KoPortalSyncResult.Failure("Could not build faculty portal model.")

    val updatedAccount = fallbackAccount.copy(
        id = facultyIdNumber.ifEmpty { fallbackAccount.id },
        name = facultyName.ifEmpty { fallbackAccount.name },
        role = PortalRole.Faculty,
        affiliation = "Faculty · $department",
    )

    KoPortalSyncResult.Success(
        data = parsed,
        account = updatedAccount,
        rawJson = rawSnapshot,
        syncedAt = "Just now",
    )
}

actual suspend fun logoutFromKoAkademy(serverUrl: String, token: String) {
    withContext(Dispatchers.IO) {
        val cleanBase = serverUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty() || token.isBlank()) return@withContext
        executeApiRequest(
            endpoint = "$cleanBase/api/v1/auth/logout",
            method = "POST",
            bearerToken = token,
            jsonBody = "{}",
        )
    }
}

actual fun serializeAccountCache(account: PortalAccount): String = KoJson.Obj(
    mapOf(
        "id" to KoJson.Str(account.id),
        "name" to (account.name?.let { KoJson.Str(it) } ?: KoJson.Null),
        "role" to KoJson.Str(account.role.name),
        "affiliation" to KoJson.Str(account.affiliation),
    ),
).toJsonText()

actual fun parseCachedAccount(json: String?): PortalAccount? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val obj = parseKoJson(clean) as? KoJson.Obj ?: return null
    val id = obj.str("id")?.trim()?.ifEmpty { null } ?: return null
    val roleName = obj.str("role").orEmpty()
    val role = PortalRole.entries.firstOrNull { it.name == roleName } ?: PortalRole.Student
    val nameValue = obj.str("name")?.trim()?.ifEmpty { null }
    return PortalAccount(
        id = id,
        name = nameValue,
        role = role,
        affiliation = obj.str("affiliation")?.trim()?.ifEmpty { null } ?: role.portalName,
    )
}

actual fun parseCachedStudentPortal(json: String?): StudentPortalData? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val root = parseKoJson(clean) as? KoJson.Obj ?: return null
    return parseStudentPortalFromObj(root)
}

private fun parseStudentPortalFromObj(root: KoJson.Obj): StudentPortalData? {
    val data = root.obj("data") ?: root
    val student = data.obj("student")
    val finance = data.obj("finance")

    val courses = data.arr("courses").filterIsInstance<KoJson.Obj>().map { c ->
        val sessions = c.arr("sessions").filterIsInstance<KoJson.Obj>().map { s ->
            ClassSession(
                day = parseClassDay(s.str("day") ?: "Mon"),
                start = formatClockLabel(s.str("start") ?: "8:00 AM"),
                end = formatClockLabel(s.str("end") ?: "9:00 AM"),
                room = s.str("room")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            )
        }
        Course(
            code = c.str("code")?.trim()?.ifEmpty { "COURSE" } ?: "COURSE",
            title = c.str("title")?.trim()?.ifEmpty { "Enrolled Subject" } ?: "Enrolled Subject",
            units = c.int("units", 3),
            instructor = c.str("instructor")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            sessions = sessions,
            midtermRating = c.str("midterm_rating")?.trim()?.ifEmpty { "—" } ?: "—",
            finalRating = c.str("final_rating")?.trim()?.ifEmpty { "—" } ?: "—",
            finalGrade = c.str("final_grade")?.trim()?.ifEmpty { "—" } ?: "—",
            attendancePercent = c.int("attendance_percent", 100),
        )
    }

    val fees = finance?.arr("fees")?.filterIsInstance<KoJson.Obj>()?.map { f ->
        FeeItem(f.str("label").orEmpty(), f.str("amount").orEmpty())
    }.orEmpty()

    val payments = finance?.arr("payments")?.filterIsInstance<KoJson.Obj>()?.map { p ->
        Payment(
            date = p.str("date").orEmpty(),
            method = p.str("method").orEmpty(),
            reference = p.str("reference").orEmpty(),
            amount = p.str("amount").orEmpty(),
        )
    }.orEmpty()

    val announcements = data.arr("announcements").filterIsInstance<KoJson.Obj>().map { a ->
        Announcement(
            source = a.str("source")?.ifBlank { "Campus" } ?: "Campus",
            title = a.str("title").orEmpty(),
            body = a.str("body").orEmpty(),
            date = a.str("date")?.ifBlank { "Recent" } ?: "Recent",
        )
    }

    return StudentPortalData(
        term = data.str("term")?.trim()?.ifEmpty { "Current Semester" } ?: "Current Semester",
        program = student?.str("program")?.trim()?.ifEmpty { "Enrolled Program" } ?: "Enrolled Program",
        yearLevel = student?.str("year_level")?.trim()?.ifEmpty { "Student" } ?: "Student",
        section = student?.str("section")?.trim()?.ifEmpty { "Section A" } ?: "Section A",
        today = firstSessionDayOrDefault(courses.flatMap { it.sessions }),
        courses = courses,
        tuitionTotal = finance?.double("tuition_total", 0.0) ?: 0.0,
        tuitionPaid = finance?.double("tuition_paid", 0.0) ?: 0.0,
        tuitionBalance = finance?.str("tuition_balance")?.trim()?.ifEmpty { "₱0.00" } ?: "₱0.00",
        tuitionDue = finance?.str("tuition_due")?.trim()?.ifEmpty { "Up to date" } ?: "Up to date",
        fees = fees,
        payments = payments,
        announcements = announcements,
        termShort = data.str("term_short")?.trim()?.ifEmpty { "Current semester" } ?: "Current semester",
    )
}

actual fun parseCachedFacultyPortal(json: String?): FacultyPortalData? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val root = parseKoJson(clean) as? KoJson.Obj ?: return null
    val rawClasses = root.arr("classes").filterIsInstance<KoJson.Obj>()

    val sections = rawClasses.map { c ->
        val classRoomName = c.obj("room")?.str("name")?.trim().orEmpty()
        val sessions = c.arr("schedules").filterIsInstance<KoJson.Obj>().map { s ->
            val roomName = s.obj("room")?.str("name")?.trim().orEmpty()
                .ifEmpty { classRoomName }
                .ifEmpty { "TBA" }
            ClassSession(
                day = parseClassDay(s.str("day_of_week") ?: "Mon"),
                start = formatClockLabel(s.str("start_time") ?: "08:00"),
                end = formatClockLabel(s.str("end_time") ?: "09:00"),
                room = roomName,
            )
        }
        val scheduleSummary = if (sessions.isNotEmpty()) {
            val daysLabel = sessions.map { it.day.short }.distinct().joinToString("/")
            val first = sessions.first()
            "$daysLabel ${first.start}–${first.end}"
        } else {
            "Schedule TBA"
        }
        val primaryRoom = sessions.firstOrNull()?.room
            ?: classRoomName.ifEmpty { "TBA" }

        var gradedCount = 0
        var gradeSum = 0.0
        var numericCount = 0
        var atRiskCount = 0
        val roster = c.arr("students").filterIsInstance<KoJson.Obj>().mapIndexed { idx, st ->
            val gradesObj = st.obj("grades")
            val avgStr = gradesObj?.let { optNumericString(it, "total_average") }
                ?: gradesObj?.let { optNumericString(it, "midterm") }
                ?: gradesObj?.let { optNumericString(it, "prelim") }
            val avgDouble = avgStr?.toDoubleOrNull()
            if (avgDouble != null) {
                gradeSum += avgDouble
                numericCount++
            }
            val finalized = gradesObj?.bool("is_finalized", false) == true || avgStr != null
            if (finalized) gradedCount++

            val standing = when {
                avgDouble != null && avgDouble > 3.0 -> RosterStanding.AtRisk
                avgDouble != null && avgDouble > 2.25 -> RosterStanding.Watch
                else -> RosterStanding.Good
            }
            if (standing == RosterStanding.AtRisk) atRiskCount++

            RosterStudent(
                name = st.str("full_name")?.trim()?.ifEmpty { "Enrolled Student" } ?: "Enrolled Student",
                id = st.str("student_id")?.trim()?.ifEmpty { "STU-${idx + 1}" } ?: "STU-${idx + 1}",
                rating = avgStr ?: "—",
                attendancePercent = 100,
                standing = standing,
            )
        }

        val enrolled = maxOf(c.int("enrolled_count", roster.size), roster.size)
        val averageStr = if (numericCount > 0) {
            String.format(Locale.US, "%.2f", gradeSum / numericCount)
        } else {
            "—"
        }
        val subjectCode = c.str("subject_code")?.trim()?.ifEmpty { "CLASS" } ?: "CLASS"
        val sectionName = c.str("section")?.trim().orEmpty()
        val displayCode = if (sectionName.isNotEmpty()) "$subjectCode · $sectionName" else subjectCode
        val yearVal = c.str("academic_year")?.trim().orEmpty()
        val yearLabel = when (yearVal) {
            "1" -> "1st Year"
            "2" -> "2nd Year"
            "3" -> "3rd Year"
            "4" -> "4th Year"
            "" -> "College"
            else -> yearVal
        }

        FacultySection(
            code = displayCode,
            title = c.str("subject_title")?.trim()?.ifEmpty { subjectCode } ?: subjectCode,
            program = c.str("classification")?.trim()?.ifEmpty { "College" } ?: "College",
            yearLevel = yearLabel,
            schedule = scheduleSummary,
            room = primaryRoom,
            enrolled = enrolled,
            graded = gradedCount,
            average = averageStr,
            atRisk = atRiskCount,
            roster = roster,
            sessions = sessions,
        )
    }

    return FacultyPortalData(
        term = root.str("term")?.trim()?.ifEmpty { "Current Semester" } ?: "Current Semester",
        department = root.str("department")?.trim()?.ifEmpty { "Academic Department" } ?: "Academic Department",
        today = firstSessionDayOrDefault(sections.flatMap { it.sessions }),
        sections = sections,
        gradingQueue = emptyList(),
        messages = emptyList(),
        deadlines = emptyList(),
    )
}

private fun firstSessionDayOrDefault(sessions: List<ClassSession>): ClassDay =
    sessions.firstOrNull()?.day ?: ClassDay.Mon

private fun parseClassDay(raw: String): ClassDay = when (raw.trim().take(3).lowercase()) {
    "mon" -> ClassDay.Mon
    "tue" -> ClassDay.Tue
    "wed" -> ClassDay.Wed
    "thu" -> ClassDay.Thu
    "fri" -> ClassDay.Fri
    "sat" -> ClassDay.Sat
    else -> ClassDay.Mon
}

private fun formatClockLabel(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "8:00 AM"
    if (trimmed.contains("AM", ignoreCase = true) || trimmed.contains("PM", ignoreCase = true)) {
        return trimmed
    }
    val parts = trimmed.split(':')
    val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return trimmed
    val min = parts.getOrNull(1)?.take(2)?.toIntOrNull() ?: 0
    val suffix = if (h24 >= 12) "PM" else "AM"
    val h12 = if (h24 % 12 == 0) 12 else h24 % 12
    return String.format(Locale.US, "%d:%02d %s", h12, min, suffix)
}

private fun optNumericString(obj: KoJson.Obj, key: String): String? {
    val text = obj.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
        ?: return null
    val numeric = text.toDoubleOrNull() ?: return text
    return String.format(Locale.US, "%.2f", numeric)
}

private fun extractApiErrorMessage(body: String): String? {
    if (body.isBlank()) return null
    val obj = parseKoJson(body) as? KoJson.Obj ?: return null
    return obj.str("message")?.trim()?.takeIf { it.isNotEmpty() }
}

private fun executeApiRequest(
    endpoint: String,
    method: String,
    bearerToken: String? = null,
    jsonBody: String? = null,
): ApiHttpResponse {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            instanceFollowRedirects = true
            connectTimeout = 7_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "KoAkademyMobile/$CURRENT_MOBILE_VERSION")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        ApiHttpResponse(code = code, body = text)
    } catch (e: IOException) {
        ApiHttpResponse(code = -1, error = e.localizedMessage ?: "Connection failed")
    } catch (e: Exception) {
        ApiHttpResponse(code = -1, error = e.localizedMessage ?: "Request failed")
    } finally {
        conn?.disconnect()
    }
}

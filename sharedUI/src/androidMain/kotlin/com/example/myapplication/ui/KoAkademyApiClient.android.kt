package com.example.myapplication.ui

import com.example.myapplication.portal.AdminAiPendingApproval
import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.AdminAiToolCallSummary
import com.example.myapplication.portal.AdminAppVersionStat
import com.example.myapplication.portal.AdminApprovalCategory
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminEnrollmentFunnel
import com.example.myapplication.portal.AdminPaymentHealth
import com.example.myapplication.portal.AdminPaymentMethodSlice
import com.example.myapplication.portal.AdminProgramSlice
import com.example.myapplication.portal.AdminPulseAnalytics
import com.example.myapplication.portal.AdminRecordCounts
import com.example.myapplication.portal.AdminRevenuePoint
import com.example.myapplication.portal.AdminRoomUtilization
import com.example.myapplication.portal.AdminScheduleDayLoad
import com.example.myapplication.portal.AdminYearLevelSlice
import com.example.myapplication.portal.AdminTuitionReceiptAttachment
import com.example.myapplication.portal.AdminTuitionRequestMeta
import com.example.myapplication.portal.AdminAuditLogItem
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.portal.AdminCampusRoom
import com.example.myapplication.portal.AdminChartPoint
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminDeskHighlight
import com.example.myapplication.portal.AdminDeskSummary
import com.example.myapplication.portal.AdminFeatureToggle
import com.example.myapplication.portal.AdminFinanceSummary
import com.example.myapplication.portal.AdminGradeReleaseItem
import com.example.myapplication.portal.AdminHelpTicket
import com.example.myapplication.portal.AdminLivePresence
import com.example.myapplication.portal.AdminManagedUser
import com.example.myapplication.portal.AdminOnlineUserItem
import com.example.myapplication.portal.AdminPageMeta
import com.example.myapplication.portal.AdminPageResult
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPlatformTrendPoint
import com.example.myapplication.portal.AdminPlatformUsage
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminPresenceRefreshPayload
import com.example.myapplication.portal.AdminRosterLookup
import com.example.myapplication.portal.AdminServerMetrics
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentHoldBadge
import com.example.myapplication.portal.AdminTermContext
import com.example.myapplication.portal.AdminTicketPriority
import com.example.myapplication.portal.AdminTicketReply
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.AdminUpcomingEvent
import com.example.myapplication.portal.Announcement
import com.example.myapplication.portal.BillingTerm
import com.example.myapplication.portal.CampusKeyContact
import com.example.myapplication.portal.ChecklistAttempt
import com.example.myapplication.portal.ChecklistGradingMeta
import com.example.myapplication.portal.ChecklistSemesterGroup
import com.example.myapplication.portal.ChecklistSubject
import com.example.myapplication.portal.ChecklistSubjectStatus
import com.example.myapplication.portal.ChecklistSummary
import com.example.myapplication.portal.ChecklistYearGroup
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.portal.ClassSession
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.FacultyDeadline
import com.example.myapplication.portal.FacultyMessage
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.FeeItem
import com.example.myapplication.portal.GradingItem
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.KoAiAgentOption
import com.example.myapplication.portal.FieldIncidentReport
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.InstallmentItem
import com.example.myapplication.portal.Payment
import com.example.myapplication.portal.PaymentAllocationItem
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.StudentChecklistData
import com.example.myapplication.portal.CampusEventItem
import com.example.myapplication.portal.StudentAlumniProfile
import com.example.myapplication.portal.StudentDueSoonItem
import com.example.myapplication.portal.StudentEnrollmentBlocker
import com.example.myapplication.portal.StudentEnrollmentJourney
import com.example.myapplication.portal.StudentEnrollmentPeriod
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentEnrollmentStatus
import com.example.myapplication.portal.StudentEnrollmentStep
import com.example.myapplication.portal.StudentGradingPolicy
import com.example.myapplication.portal.StudentHoldItem
import com.example.myapplication.portal.StudentLastTermSummary
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatDecimalPlaces
import com.example.myapplication.server.CURRENT_MOBILE_VERSION
import com.example.myapplication.server.isSecureOrLocalUrl
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val API_LOG_TAG = "KoAkademyApi"

internal data class ApiHttpResponse(
    val code: Int,
    val body: String = "",
    val error: String? = null,
    val etag: String? = null,
    val method: String = "GET",
    val endpoint: String = "",
    val finalUrl: String? = null,
    val httpReason: String? = null,
    val contentType: String? = null,
    val requestId: String? = null,
    val retryAfter: String? = null,
    val exceptionClass: String? = null,
    val durationMs: Long = 0L,
    val timestamp: String = currentTimestampLabel(),
    val readTimeoutSec: Int = 20,
)

internal fun readBoundedBytes(
    stream: InputStream,
    maxBytes: Int = 25 * 1024 * 1024,
): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    var total = 0
    while (true) {
        val read = stream.read(buffer)
        if (read == -1) break
        total += read
        if (total > maxBytes) {
            throw IOException("Response exceeded safe size limit ($maxBytes bytes).")
        }
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}

internal fun readBoundedUtf8(
    stream: InputStream,
    maxBytes: Int = 4 * 1024 * 1024,
): String = readBoundedBytes(stream, maxBytes).toString(Charsets.UTF_8)

internal fun logApiDiagnostic(error: KoApiError) {
    runCatching {
        val sanitizedRequest = error.requestLabel?.substringBefore('?')
        val summary = buildString {
            append(error.statusBadgeLabel)
            sanitizedRequest?.let { append(" | ").append(it) }
            error.durationMs?.let { append(" | ").append(it).append("ms") }
            error.requestId?.let { append(" | reqId=").append(it) }
            append(" | category=").append(error.category.name)
            error.serverException?.let { append(" | exc=").append(it) }
        }
        Log.w(API_LOG_TAG, summary)
    }
}

internal fun ApiHttpResponse.toKoApiError(
    actionLabel: String,
    record: Boolean = true,
): KoApiError {
    val apiError = if (code <= 0) {
        buildNetworkApiError(
            actionLabel = actionLabel,
            method = method,
            endpointUrl = endpoint,
            exceptionClass = exceptionClass,
            exceptionMessage = error,
            durationMs = durationMs.takeIf { it > 0L },
            timestamp = timestamp,
            timeoutSeconds = readTimeoutSec,
        )
    } else if (code !in 200..299) {
        buildHttpApiError(
            actionLabel = actionLabel,
            method = method,
            endpointUrl = endpoint,
            httpStatus = code,
            httpReason = httpReason,
            body = body,
            contentType = contentType,
            finalUrl = finalUrl,
            requestIdHeader = requestId,
            retryAfterHeader = retryAfter,
            durationMs = durationMs.takeIf { it > 0L },
            timestamp = timestamp,
        )
    } else {
        buildDecodeApiError(
            actionLabel = actionLabel,
            method = method,
            endpointUrl = endpoint,
            httpStatus = code,
            body = body,
            parseError = if (body.isBlank()) "Empty response body" else null,
            contentType = contentType,
            finalUrl = finalUrl,
            requestIdHeader = requestId,
            durationMs = durationMs.takeIf { it > 0L },
            timestamp = timestamp,
        )
    }
    if (record) {
        KoErrorDiagnosticsStore.record(apiError)
        logApiDiagnostic(apiError)
    }
    return apiError
}

internal fun ApiHttpResponse.toDecodeApiError(
    actionLabel: String,
    parseError: String?,
    record: Boolean = true,
): KoApiError {
    val apiError = buildDecodeApiError(
        actionLabel = actionLabel,
        method = method,
        endpointUrl = endpoint,
        httpStatus = code,
        body = body,
        parseError = parseError,
        contentType = contentType,
        finalUrl = finalUrl,
        requestIdHeader = requestId,
        durationMs = durationMs.takeIf { it > 0L },
        timestamp = timestamp,
    )
    if (record) {
        KoErrorDiagnosticsStore.record(apiError)
        logApiDiagnostic(apiError)
    }
    return apiError
}

internal fun <T> apiFailureResult(res: ApiHttpResponse, actionLabel: String): Result<T> =
    Result.failure(KoApiException(res.toKoApiError(actionLabel)))

private fun currentTimestampLabel(): String =
    SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date())

private val FACULTY_ROLES = setOf(
    "professor",
    "associate_professor",
    "assistant_professor",
    "instructor",
    "part_time_faculty",
    "faculty",
)

internal val ADMIN_ROLES = setOf(
    "developer",
    "admin",
    "super_admin",
    "president",
    "vice_president",
    "dean",
    "associate_dean",
    "department_head",
    "program_chair",
    "registrar",
    "assistant_registrar",
    "student_affairs_officer",
    "guidance_counselor",
    "librarian",
    "cashier",
    "accounting_officer",
    "bursar_officer",
    "hr_manager",
    "it_support",
    "security_guard",
    "maintenance_staff",
    "administrative_assistant",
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

    toLoginResult(res = res, cleanBase = cleanBase, fallbackEmail = email.trim())
}

actual suspend fun fetchStudentPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
    ifNoneMatch: String?,
): KoPortalSyncResult<StudentPortalData> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/portal",
        method = "GET",
        bearerToken = token,
        ifNoneMatch = ifNoneMatch,
    )

    if (res.code == 304) {
        return@withContext KoPortalSyncResult.NotModified(syncedAt = currentTimestampLabel())
    }

    if (res.code == 401 || res.code == 403) {
        val err = res.toKoApiError("Failed to load student portal")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = res.code == 401,
            error = err,
        )
    }

    if (res.code == 404) {
        return@withContext fetchStudentPortalFromLegacyEndpoints(
            cleanBase = cleanBase,
            token = token,
            fallbackAccount = fallbackAccount,
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Failed to load student portal")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }

    val (parsedJson, parseErr) = parseKoJsonWithError(res.body)
    val root = parsedJson as? KoJson.Obj
    if (root == null) {
        val err = res.toDecodeApiError("Failed to decode student portal", parseErr)
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }
    val parsed = parseStudentPortalFromObj(root)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not parse student portal data", "Missing expected portal structure")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            error = err,
        )
    }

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
    val syncedAt = dataObj.str("synced_at")?.trim()?.ifEmpty { null } ?: currentTimestampLabel()
    KoPortalSyncResult.Success(
        data = parsed,
        account = updatedAccount,
        rawJson = res.body,
        syncedAt = syncedAt,
        etag = res.etag,
    )
}

/**
 * Fallback composer for KoAkademy servers that do not yet expose the unified
 * `/api/v1/student/portal` route. Assembles the exact same canonical student portal snapshot from
 * `/api/v1/profile/me`, `/api/enrollments`, `/api/enrollments/{id}/schedule`,
 * `/api/enrollments/{id}/assessment`, and `/api/class-enrollments`.
 */
private fun fetchStudentPortalFromLegacyEndpoints(
    cleanBase: String,
    token: String,
    fallbackAccount: PortalAccount,
): KoPortalSyncResult<StudentPortalData> {
    val profileRes = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/me",
        method = "GET",
        bearerToken = token,
    )
    if (profileRes.code == 401 || profileRes.code == 403) {
        val err = profileRes.toKoApiError("Failed to load student profile")
        return KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = profileRes.code == 401,
            error = err,
        )
    }

    var enrollmentsRes = executeApiRequest(
        endpoint = "$cleanBase/api/enrollments?current_period=1&per_page=10",
        method = "GET",
        bearerToken = token,
    )
    if (enrollmentsRes.code == 401) {
        val err = enrollmentsRes.toKoApiError("Failed to load enrollments")
        return KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = true,
            error = err,
        )
    }
    var enrollmentsRoot = parseKoJson(enrollmentsRes.body) as? KoJson.Obj
    if (enrollmentsRes.code !in 200..299 || enrollmentsRoot?.arr("data").orEmpty().isEmpty()) {
        val allRes = executeApiRequest(
            endpoint = "$cleanBase/api/enrollments?per_page=10",
            method = "GET",
            bearerToken = token,
        )
        if (allRes.code in 200..299 && allRes.body.isNotBlank()) {
            enrollmentsRes = allRes
            enrollmentsRoot = parseKoJson(allRes.body) as? KoJson.Obj
        } else if (enrollmentsRes.code !in 200..299) {
            enrollmentsRes = allRes
        }
    }

    val profileRoot = parseKoJson(profileRes.body) as? KoJson.Obj
    if (profileRes.code !in 200..299 && enrollmentsRes.code !in 200..299) {
        val primaryFailure = if (enrollmentsRes.code >= 500 || enrollmentsRes.code <= 0) enrollmentsRes else profileRes
        val err = primaryFailure.toKoApiError("Could not load student portal data")
        return KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }
    // If enrollments crashed with a 5xx server error, surface the error rather than rendering a blank 0-course portal.
    if (enrollmentsRes.code >= 500 || enrollmentsRes.code <= 0) {
        val err = enrollmentsRes.toKoApiError("Failed to load student enrollments")
        return KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }

    val classEnrollmentsRes = executeApiRequest(
        endpoint = "$cleanBase/api/class-enrollments?per_page=50",
        method = "GET",
        bearerToken = token,
    )
    val classEnrollmentsRoot = if (classEnrollmentsRes.code in 200..299) {
        parseKoJson(classEnrollmentsRes.body) as? KoJson.Obj
    } else {
        if (classEnrollmentsRes.code >= 500 || classEnrollmentsRes.code <= 0) {
            classEnrollmentsRes.toKoApiError("Failed to load class grades")
        }
        null
    }

    val primaryEnrollment = enrollmentsRoot
        ?.arr("data")
        ?.filterIsInstance<KoJson.Obj>()
        ?.firstOrNull()
    val enrollmentId = primaryEnrollment?.int("id", -1) ?: -1

    val hasInlineSchedules = primaryEnrollment
        ?.arr("subjects_enrolled")
        ?.filterIsInstance<KoJson.Obj>()
        ?.any { it.obj("class")?.arr("schedule").orEmpty().isNotEmpty() } == true

    val scheduleRoot = if (enrollmentId > 0 && !hasInlineSchedules) {
        val schedRes = executeApiRequest(
            endpoint = "$cleanBase/api/enrollments/$enrollmentId/schedule",
            method = "GET",
            bearerToken = token,
        )
        if (schedRes.code in 200..299) {
            parseKoJson(schedRes.body) as? KoJson.Obj
        } else {
            if (schedRes.code >= 500 || schedRes.code <= 0) {
                schedRes.toKoApiError("Failed to load class schedule")
            }
            null
        }
    } else {
        null
    }

    val assessmentRoot = if (enrollmentId > 0 && primaryEnrollment?.obj("tuition") == null) {
        val assessRes = executeApiRequest(
            endpoint = "$cleanBase/api/enrollments/$enrollmentId/assessment",
            method = "GET",
            bearerToken = token,
        )
        if (assessRes.code in 200..299) {
            parseKoJson(assessRes.body) as? KoJson.Obj
        } else {
            if (assessRes.code >= 500 || assessRes.code <= 0) {
                assessRes.toKoApiError("Failed to load tuition assessment")
            }
            null
        }
    } else {
        null
    }

    val syncedAt = currentTimestampLabel()
    val snapshot = buildStudentPortalSnapshotFromLegacy(
        profileRoot = profileRoot,
        enrollmentsRoot = enrollmentsRoot,
        classEnrollmentsRoot = classEnrollmentsRoot,
        scheduleRoot = scheduleRoot,
        assessmentRoot = assessmentRoot,
        fallbackAccount = fallbackAccount,
        syncedAt = syncedAt,
    )
    val rawJson = snapshot.toJsonText()
    val parsed = parseStudentPortalFromObj(snapshot)
        ?: return KoPortalSyncResult.Failure("Could not decode student portal data.")

    val studentObj = snapshot.obj("data")?.obj("student")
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

    return KoPortalSyncResult.Success(
        data = parsed,
        account = updatedAccount,
        rawJson = rawJson,
        syncedAt = syncedAt,
        etag = null,
    )
}

internal fun buildStudentPortalSnapshotFromLegacy(
    profileRoot: KoJson.Obj?,
    enrollmentsRoot: KoJson.Obj?,
    classEnrollmentsRoot: KoJson.Obj?,
    scheduleRoot: KoJson.Obj?,
    assessmentRoot: KoJson.Obj?,
    fallbackAccount: PortalAccount,
    syncedAt: String,
): KoJson.Obj {
    val profileData = profileRoot?.obj("data") ?: profileRoot
    val profileUser = profileData?.obj("user")
    val profileStudent = profileData?.obj("student")

    val enrollment = enrollmentsRoot
        ?.arr("data")
        ?.filterIsInstance<KoJson.Obj>()
        ?.firstOrNull()
    val enrollmentStudent = enrollment?.obj("student")
    val enrollmentCourse = enrollment?.obj("course") ?: enrollmentStudent?.obj("course") ?: profileStudent?.obj("course")

    val classEnrollments = classEnrollmentsRoot
        ?.arr("data")
        ?.filterIsInstance<KoJson.Obj>()
        .orEmpty()
    val gradesByClassId = buildMap<Int, KoJson.Obj> {
        classEnrollments.forEach { ce ->
            val cid = ce.int("class_id", -1)
            if (cid > 0) put(cid, ce)
        }
    }
    val gradesBySubjectCode = buildMap<String, KoJson.Obj> {
        classEnrollments.forEach { ce ->
            val code = ce.obj("class")?.str("subject_code")?.trim()?.uppercase()
            if (!code.isNullOrEmpty()) put(code, ce)
        }
    }

    val externalSchedulesByCode = buildMap<String, MutableList<KoJson.Obj>> {
        scheduleRoot?.arr("schedule")?.filterIsInstance<KoJson.Obj>().orEmpty().forEach { entry ->
            val code = entry.obj("subject")?.str("code")?.trim()?.uppercase().orEmpty()
            if (code.isNotEmpty()) {
                getOrPut(code) { mutableListOf() }.add(entry)
            }
        }
    }

    val subjectsEnrolled = enrollment?.arr("subjects_enrolled")?.filterIsInstance<KoJson.Obj>().orEmpty()
    var firstSection = ""
    val coursesJson = if (subjectsEnrolled.isNotEmpty()) {
        subjectsEnrolled.map { item ->
            val subj = item.obj("subject")
            val cls = item.obj("class")
            val code = subj?.str("code")?.trim()?.ifEmpty { "COURSE" } ?: "COURSE"
            val title = subj?.str("title")?.trim()?.ifEmpty { code } ?: code
            val classId = item.int("class_id", cls?.int("id", -1) ?: -1)
            val section = cls?.str("section")?.trim().orEmpty()
            if (firstSection.isEmpty() && section.isNotEmpty()) firstSection = section

            val lecUnits = item.int("enrolled_lecture_units", subj?.int("lecture", 0) ?: 0)
            val labUnits = item.int("enrolled_laboratory_units", subj?.int("laboratory", 0) ?: 0)
            val units = (lecUnits + labUnits).takeIf { it > 0 } ?: subj?.int("units", 3) ?: 3

            val gradeRow = gradesByClassId[classId] ?: gradesBySubjectCode[code.uppercase()]
            val instructor = cls?.obj("faculty")?.str("full_name")?.trim()?.ifEmpty { null }
                ?: gradeRow?.obj("class")?.str("faculty")?.trim()?.ifEmpty { null }
                ?: externalSchedulesByCode[code.uppercase()]?.firstOrNull()?.obj("class")?.str("faculty")?.trim()?.ifEmpty { null }
                ?: "TBA"

            val inlineSessions = cls?.arr("schedule")?.filterIsInstance<KoJson.Obj>().orEmpty().map { s ->
                KoJson.Obj(
                    mapOf(
                        "day" to KoJson.Str(s.str("day_of_week") ?: "Mon"),
                        "start" to KoJson.Str(s.str("start_time") ?: "08:00"),
                        "end" to KoJson.Str(s.str("end_time") ?: "09:00"),
                        "room" to KoJson.Str(s.obj("room")?.str("name")?.trim()?.ifEmpty { "TBA" } ?: "TBA"),
                    ),
                )
            }
            val sessions = if (inlineSessions.isNotEmpty()) {
                inlineSessions
            } else {
                externalSchedulesByCode[code.uppercase()].orEmpty().map { s ->
                    KoJson.Obj(
                        mapOf(
                            "day" to KoJson.Str(s.str("day_of_week") ?: "Mon"),
                            "start" to KoJson.Str(s.str("start_time") ?: "08:00"),
                            "end" to KoJson.Str(s.str("end_time") ?: "09:00"),
                            "room" to KoJson.Str(s.str("room")?.trim()?.ifEmpty { "TBA" } ?: "TBA"),
                        ),
                    )
                }
            }

            val midterm = gradeRow?.let { optRawGradeString(it, "midterm_grade") }
            val finals = gradeRow?.let { optRawGradeString(it, "finals_grade") }
            val finalGrade = gradeRow?.let {
                optRawGradeString(it, "grade_point")
                    ?: optRawGradeString(it, "total_average")
                    ?: it.str("grade_symbol")?.trim()?.takeIf { sym -> sym.isNotEmpty() && !sym.equals("null", ignoreCase = true) }
            }

            KoJson.Obj(
                buildMap {
                    if (classId > 0) put("id", KoJson.Num(classId.toString()))
                    put("code", KoJson.Str(code))
                    put("title", KoJson.Str(title))
                    put("units", KoJson.Num(units.toString()))
                    put("instructor", KoJson.Str(instructor))
                    put("sessions", KoJson.Arr(sessions))
                    put("midterm_rating", midterm?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("final_rating", finals?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("final_grade", finalGrade?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("attendance_percent", KoJson.Num("100"))
                },
            )
        }
    } else {
        classEnrollments.map { ce ->
            val cls = ce.obj("class")
            val classId = ce.int("class_id", cls?.int("id", -1) ?: -1)
            val code = cls?.str("subject_code")?.trim()?.ifEmpty { "COURSE" } ?: "COURSE"
            val title = cls?.str("subject_title")?.trim()?.ifEmpty { code } ?: code
            val section = cls?.str("section")?.trim().orEmpty()
            if (firstSection.isEmpty() && section.isNotEmpty()) firstSection = section
            val instructor = cls?.str("faculty")?.trim()?.ifEmpty { "TBA" } ?: "TBA"
            val midterm = optRawGradeString(ce, "midterm_grade")
            val finals = optRawGradeString(ce, "finals_grade")
            val finalGrade = optRawGradeString(ce, "grade_point")
                ?: optRawGradeString(ce, "total_average")
                ?: ce.str("grade_symbol")?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

            KoJson.Obj(
                buildMap {
                    if (classId > 0) put("id", KoJson.Num(classId.toString()))
                    put("code", KoJson.Str(code))
                    put("title", KoJson.Str(title))
                    put("units", KoJson.Num("3"))
                    put("instructor", KoJson.Str(instructor))
                    put("sessions", KoJson.Arr(emptyList()))
                    put("midterm_rating", midterm?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("final_rating", finals?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("final_grade", finalGrade?.let { KoJson.Str(it) } ?: KoJson.Null)
                    put("attendance_percent", KoJson.Num("100"))
                },
            )
        }
    }

    val tuitionObj = enrollment?.obj("tuition") ?: assessmentRoot?.obj("tuition")
    val overallTuition = tuitionObj?.double("overall_tuition", 0.0)
        ?.takeIf { it > 0.0 }
        ?: tuitionObj?.double("total_tuition", 0.0)
        ?: 0.0
    val totalBalance = tuitionObj?.double("total_balance", 0.0) ?: 0.0
    val downpayment = tuitionObj?.double("downpayment", 0.0) ?: 0.0
    val tuitionPaid = (overallTuition - totalBalance).coerceAtLeast(downpayment).coerceAtLeast(0.0)

    val feesJson = buildList<KoJson.Obj> {
        val lecFee = tuitionObj?.double("total_lectures", 0.0) ?: 0.0
        val labFee = tuitionObj?.double("total_laboratory", 0.0) ?: 0.0
        val miscFee = tuitionObj?.double("total_miscelaneous_fees", 0.0) ?: 0.0
        val discount = tuitionObj?.double("discount", 0.0) ?: 0.0
        if (lecFee > 0.0) add(KoJson.Obj(mapOf("label" to KoJson.Str("Tuition / Lecture fees"), "amount" to KoJson.Str(formatPeso(lecFee)))))
        if (labFee > 0.0) add(KoJson.Obj(mapOf("label" to KoJson.Str("Laboratory fees"), "amount" to KoJson.Str(formatPeso(labFee)))))
        if (miscFee > 0.0) add(KoJson.Obj(mapOf("label" to KoJson.Str("Miscellaneous fees"), "amount" to KoJson.Str(formatPeso(miscFee)))))

        val additionalItems = enrollment?.obj("additional_fees")?.arr("items")?.filterIsInstance<KoJson.Obj>()
            ?: assessmentRoot?.arr("additional_fees")?.filterIsInstance<KoJson.Obj>()
            ?: emptyList()
        additionalItems.forEach { fee ->
            val label = fee.str("fee_name")?.trim()?.ifEmpty { "Additional fee" } ?: "Additional fee"
            val amount = fee.double("amount", 0.0)
            if (amount > 0.0) {
                add(KoJson.Obj(mapOf("label" to KoJson.Str(label), "amount" to KoJson.Str(formatPeso(amount)))))
            }
        }
        if (discount > 0.0) {
            add(KoJson.Obj(mapOf("label" to KoJson.Str("Discount / Scholarship"), "amount" to KoJson.Str("-${formatPeso(discount)}"))))
        }
    }

    val transactions = enrollment?.arr("transactions")?.filterIsInstance<KoJson.Obj>().orEmpty()
    val paymentsJson = if (transactions.isNotEmpty()) {
        transactions.map { tx ->
            val ref = tx.str("invoicenumber")?.trim()?.ifEmpty { null }
                ?: tx.str("transaction_number")?.trim()?.ifEmpty { null }
                ?: "Payment"
            val amount = tx.double("total_amount", 0.0)
            KoJson.Obj(
                mapOf(
                    "date" to KoJson.Str(tx.str("transaction_date")?.trim()?.ifEmpty { "Recorded" } ?: "Recorded"),
                    "method" to KoJson.Str(tx.str("description")?.trim()?.ifEmpty { "Cashier" } ?: "Cashier"),
                    "reference" to KoJson.Str(ref),
                    "amount" to KoJson.Str(formatPeso(amount)),
                ),
            )
        }
    } else if (downpayment > 0.0) {
        listOf(
            KoJson.Obj(
                mapOf(
                    "date" to KoJson.Str("Enrollment"),
                    "method" to KoJson.Str("Downpayment"),
                    "reference" to KoJson.Str("Assessed"),
                    "amount" to KoJson.Str(formatPeso(downpayment)),
                ),
            ),
        )
    } else {
        emptyList()
    }

    val semesterInt = enrollment?.int("semester", 1) ?: 1
    val schoolYear = enrollment?.str("school_year")?.trim()?.ifEmpty { null }
    val termShort = when (semesterInt) {
        1 -> "First Semester"
        2 -> "Second Semester"
        3 -> "Summer Term"
        else -> "Semester $semesterInt"
    }
    val termFull = if (schoolYear != null) "$termShort · A.Y. $schoolYear" else termShort

    val fullName = enrollmentStudent?.str("full_name")?.trim()?.ifEmpty { null }
        ?: listOf(profileStudent?.str("first_name"), profileStudent?.str("last_name"))
            .mapNotNull { it?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .joinToString(" ")
            .ifEmpty { null }
        ?: profileUser?.str("name")?.trim()?.ifEmpty { null }
        ?: fallbackAccount.name
        ?: "Student"

    val studentId = profileStudent?.str("student_id")?.trim()?.ifEmpty { null }
        ?: fallbackAccount.id
    val program = enrollmentCourse?.str("title")?.trim()?.ifEmpty { null }
        ?: enrollmentCourse?.str("code")?.trim()?.ifEmpty { null }
        ?: "Enrolled Program"
    val yearLevel = enrollmentStudent?.str("formatted_academic_year")?.trim()?.ifEmpty { null }
        ?: profileStudent?.str("formatted_academic_year")?.trim()?.ifEmpty { null }
        ?: enrollment?.str("academic_year")?.trim()?.ifEmpty { null }
        ?: "Student"

    return KoJson.Obj(
        mapOf(
            "data" to KoJson.Obj(
                mapOf(
                    "student" to KoJson.Obj(
                        mapOf(
                            "student_id" to KoJson.Str(studentId),
                            "full_name" to KoJson.Str(fullName),
                            "program" to KoJson.Str(program),
                            "year_level" to KoJson.Str(yearLevel),
                            "section" to KoJson.Str(firstSection.ifEmpty { enrollmentCourse?.str("code")?.trim().orEmpty().ifEmpty { "Enrolled" } }),
                        ),
                    ),
                    "term" to KoJson.Str(termFull),
                    "term_short" to KoJson.Str(termShort),
                    "courses" to KoJson.Arr(coursesJson),
                    "finance" to KoJson.Obj(
                        mapOf(
                            "currency" to KoJson.Str("₱"),
                            "tuition_total" to KoJson.Num(String.format(Locale.US, "%.2f", overallTuition)),
                            "tuition_paid" to KoJson.Num(String.format(Locale.US, "%.2f", tuitionPaid)),
                            "tuition_balance" to KoJson.Str(formatPeso(totalBalance)),
                            "tuition_due" to KoJson.Str(if (totalBalance <= 0.0) "Settled" else "Balance due"),
                            "fees" to KoJson.Arr(feesJson),
                            "payments" to KoJson.Arr(paymentsJson),
                        ),
                    ),
                    "announcements" to KoJson.Arr(emptyList()),
                    "synced_at" to KoJson.Str(syncedAt),
                ),
            ),
        ),
    )
}

private fun formatCurrency(amount: Double, symbol: String = "₱"): String {
    val cleanSymbol = symbol.trim().ifEmpty { "₱" }
    val sign = if (amount < 0.0) "-" else ""
    return "$sign$cleanSymbol" + String.format(Locale.US, "%,.2f", kotlin.math.abs(amount))
}

private fun formatPeso(amount: Double): String = formatCurrency(amount, "₱")

actual suspend fun fetchFacultyPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
    ifNoneMatch: String?,
): KoPortalSyncResult<FacultyPortalData> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')

    // Prefer single-shot ETag-cached GET /api/v1/faculty/portal (returns real attendance, grading queue, deadlines, messages, at-risk alerts).
    val unifiedRes = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/portal",
        method = "GET",
        bearerToken = token,
        ifNoneMatch = ifNoneMatch,
    )
    if (unifiedRes.code == 304) {
        return@withContext KoPortalSyncResult.NotModified(syncedAt = currentTimestampLabel())
    }
    if (unifiedRes.code == 401 || unifiedRes.code == 403) {
        val err = unifiedRes.toKoApiError("Failed to load faculty portal")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = unifiedRes.code == 401,
            error = err,
        )
    }
    if (unifiedRes.code in 200..299 && unifiedRes.body.isNotBlank()) {
        val root = parseKoJson(unifiedRes.body) as? KoJson.Obj
        val dataObj = root?.obj("data") ?: root
        if (dataObj != null) {
            val rawSnapshot = dataObj.toJsonText()
            val parsed = parseCachedFacultyPortal(rawSnapshot)
            if (parsed != null) {
                val facultyName = dataObj.str("faculty_name")?.trim().orEmpty()
                val department = dataObj.str("department")?.trim().orEmpty().ifEmpty { "Academic Faculty" }
                val facultyIdNumber = dataObj.str("faculty_id_number")?.trim().orEmpty()
                val updatedAccount = fallbackAccount.copy(
                    id = facultyIdNumber.ifEmpty { fallbackAccount.id },
                    name = facultyName.ifEmpty { fallbackAccount.name },
                    role = PortalRole.Faculty,
                    affiliation = "Faculty · $department",
                )
                return@withContext KoPortalSyncResult.Success(
                    data = parsed,
                    account = updatedAccount,
                    rawJson = rawSnapshot,
                    syncedAt = currentTimestampLabel(),
                    etag = unifiedRes.etag,
                )
            }
        }
    }

    // Backwards-compatible fallback for older servers without /api/v1/faculty/portal
    val classesRes = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/classes",
        method = "GET",
        bearerToken = token,
    )

    if (classesRes.code == 401 || classesRes.code == 403) {
        val err = classesRes.toKoApiError("Failed to load faculty classes")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = classesRes.code == 401,
            error = err,
        )
    }

    if (classesRes.code !in 200..299 || classesRes.body.isBlank()) {
        val err = classesRes.toKoApiError("Failed to load faculty classes")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }

    val (classesJson, classesParseErr) = parseKoJsonWithError(classesRes.body)
    val classesRoot = classesJson as? KoJson.Obj
    if (classesRoot == null) {
        val err = classesRes.toDecodeApiError("Failed to decode faculty classes", classesParseErr)
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }

    val profileRes = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/profile",
        method = "GET",
        bearerToken = token,
    )
    if (profileRes.code >= 500 || profileRes.code <= 0) {
        profileRes.toKoApiError("Failed to load faculty profile")
    }
    val profileData = (parseKoJson(profileRes.body) as? KoJson.Obj)?.obj("data")

    val allRawClasses = classesRoot.arr("data").filterIsInstance<KoJson.Obj>()
    val rawClasses = filterCurrentTermFacultyClasses(allRawClasses)
    val meta = classesRoot.obj("meta")
    val enrichedClasses = rawClasses.map { classObj ->
        val classId = classObj.int("id", -1)
        val extraFields = linkedMapOf<String, KoJson>()
        var detailStudents: KoJson = KoJson.Arr(emptyList())
        if (classId > 0) {
            val detailRes = executeApiRequest(
                endpoint = "$cleanBase/api/faculty/classes/$classId",
                method = "GET",
                bearerToken = token,
            )
            if (detailRes.code in 200..299 && detailRes.body.isNotBlank()) {
                val detailData = (parseKoJson(detailRes.body) as? KoJson.Obj)?.obj("data")
                detailStudents = KoJson.Arr(detailData?.arr("students").orEmpty())
                detailData?.get("grading_policy")?.let { extraFields["grading_policy"] = it }
                detailData?.get("is_shs")?.let { extraFields["is_shs"] = it }
                detailData?.get("auto_average")?.let { extraFields["auto_average"] = it }
                detailData?.get("grades_finalized")?.let { extraFields["grades_finalized"] = it }
            } else {
                if (detailRes.code >= 500 || detailRes.code <= 0) {
                    detailRes.toKoApiError("Failed to load class #$classId roster")
                }
            }
        }
        KoJson.Obj(classObj.fields + extraFields + ("students" to detailStudents))
    }

    val firstClass = enrichedClasses.firstOrNull()
    val semester = firstClass?.int("semester", 1) ?: 1
    val schoolYear = firstClass?.str("school_year")?.trim()?.ifEmpty { "2026-2027" } ?: "2026-2027"
    val termShort = when (semester) {
        1 -> "First Semester"
        2 -> "Second Semester"
        3 -> "Summer Term"
        else -> "Semester $semester"
    }
    val facultyName = profileData?.str("full_name")?.trim().orEmpty()
        .ifEmpty { meta?.str("faculty_name")?.trim().orEmpty() }
    val department = profileData?.str("department")?.trim().orEmpty()
        .ifEmpty { "Academic Faculty" }
    val facultyIdNumber = profileData?.str("faculty_id_number")?.trim().orEmpty()

    val syncedLabel = currentTimestampLabel()
    val snapshotObj = KoJson.Obj(
        mapOf(
            "term" to KoJson.Str("$termShort · A.Y. $schoolYear"),
            "department" to KoJson.Str(department),
            "faculty_name" to KoJson.Str(facultyName),
            "faculty_id_number" to KoJson.Str(facultyIdNumber),
            "classes" to KoJson.Arr(enrichedClasses),
            "synced_at" to KoJson.Str(syncedLabel),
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
        syncedAt = syncedLabel,
    )
}

actual suspend fun fetchAdminPortalFromServer(
    serverUrl: String,
    token: String,
    fallbackAccount: PortalAccount,
    ifNoneMatch: String?,
): KoPortalSyncResult<AdminPortalData> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/portal",
        method = "GET",
        bearerToken = token,
        ifNoneMatch = ifNoneMatch,
    )

    if (res.code == 304) {
        return@withContext KoPortalSyncResult.NotModified(syncedAt = currentTimestampLabel())
    }

    if (res.code == 401 || res.code == 403) {
        val err = res.toKoApiError("Failed to load admin portal")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = res.code == 401,
            error = err,
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Failed to load admin portal")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }

    val (parsedJson, parseErr) = parseKoJsonWithError(res.body)
    val root = parsedJson as? KoJson.Obj
    if (root == null) {
        val err = res.toDecodeApiError("Failed to decode admin portal", parseErr)
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            isUnauthorized = err.requiresReauth,
            error = err,
        )
    }
    val parsed = parseAdminPortalFromObj(root)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not parse admin portal data", "Missing expected admin payload structure")
        return@withContext KoPortalSyncResult.Failure(
            message = err.compactBannerMessage,
            error = err,
        )
    }

    val data = root.obj("data") ?: root
    val adminObj = data.obj("admin")
    val updatedAccount = if (adminObj != null) {
        val roleLabel = adminObj.str("role_label")?.trim().orEmpty()
        val office = adminObj.str("office")?.trim().orEmpty()
        val affiliation = listOf(roleLabel, office).filter { it.isNotEmpty() }.joinToString(" · ")
        fallbackAccount.copy(
            id = adminObj.str("email")?.trim()?.ifEmpty { fallbackAccount.id } ?: fallbackAccount.id,
            name = adminObj.str("name")?.trim()?.ifEmpty { fallbackAccount.name } ?: fallbackAccount.name,
            role = PortalRole.Admin,
            affiliation = affiliation.ifEmpty { fallbackAccount.affiliation },
        )
    } else {
        fallbackAccount.copy(role = PortalRole.Admin)
    }

    val syncedAt = data.str("synced_at")?.trim()?.ifEmpty { null } ?: currentTimestampLabel()
    KoPortalSyncResult.Success(
        data = parsed,
        account = updatedAccount,
        rawJson = res.body,
        syncedAt = syncedAt,
        etag = res.etag,
    )
}

actual fun generateKoClientUuid(): String = java.util.UUID.randomUUID().toString()

actual fun currentIsoUtcTimestamp(): String {
    val fmt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
    fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
    return fmt.format(java.util.Date())
}

actual suspend fun recordGateScanOnServer(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
    direction: String,
    gateLabel: String,
    checkpointType: String,
    scannedAtIso: String?,
    clientScanId: String?,
): StudentVerifyResult? = recordGateScanOnServerResult(
    serverUrl = serverUrl,
    token = token,
    studentId = studentId,
    email = email,
    direction = direction,
    gateLabel = gateLabel,
    checkpointType = checkpointType,
    scannedAtIso = scannedAtIso,
    clientScanId = clientScanId,
).getOrNull()

actual suspend fun recordGateScanOnServerResult(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
    direction: String,
    gateLabel: String,
    checkpointType: String,
    scannedAtIso: String?,
    clientScanId: String?,
): Result<StudentVerifyResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val cleanId = studentId.trim()
    val cleanEmail = email.trim()
    if (cleanBase.isEmpty() || token.isBlank()) {
        return@withContext Result.failure(
            KoApiException(
                KoApiError(
                    category = KoErrorCategory.Unauthorized,
                    httpStatus = 401,
                    headline = "Sign in required",
                    detail = "Missing server URL or session token for gate scan sync.",
                    suggestion = "Sign in again to sync queued gate scans.",
                    requiresReauth = true,
                ),
            ),
        )
    }
    if (cleanId.isEmpty() && cleanEmail.isEmpty()) {
        return@withContext Result.failure(
            KoApiException(
                KoApiError(
                    category = KoErrorCategory.Validation,
                    httpStatus = 422,
                    headline = "Invalid gate scan",
                    detail = "Student ID or email is required for campus gate scan.",
                    suggestion = "Rescan the student's campus ID.",
                ),
            ),
        )
    }

    val fields = linkedMapOf<String, KoJson>(
        "direction" to KoJson.Str(direction.lowercase().ifBlank { "entry" }),
        "gate_label" to KoJson.Str(gateLabel.trim().ifBlank { "Main Gate" }),
        "checkpoint_type" to KoJson.Str(checkpointType.trim().ifBlank { "gate_entry" }),
    )
    if (cleanId.isNotEmpty()) fields["student_id"] = KoJson.Str(cleanId)
    if (cleanEmail.isNotEmpty()) fields["email"] = KoJson.Str(cleanEmail)
    scannedAtIso?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["scanned_at"] = KoJson.Str(it) }
    clientScanId?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["client_scan_id"] = KoJson.Str(it) }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/gate-logs",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )

    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val fallback = verifyStudentOnServer(serverUrl, token, cleanId, cleanEmail)
        return@withContext if (fallback != null) {
            Result.success(fallback)
        } else {
            apiFailureResult(res, "Failed to verify student on campus server")
        }
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext apiFailureResult(res, "Failed to record campus gate scan")
    }

    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext Result.failure(IllegalStateException("Campus server returned an invalid gate scan response."))
    val data = root.obj("data") ?: root
    val exists = data.bool("exists", default = data.str("status") != "not_found")
    val rawStatus = data.str("status")?.trim()?.lowercase().orEmpty()
    val scanStatus = when {
        !exists || rawStatus == "not_found" -> GateScanStatus.NotFound
        rawStatus.contains("hold") || rawStatus.contains("suspend") || rawStatus.contains("drop") -> GateScanStatus.FinancialHold
        else -> GateScanStatus.Verified
    }
    Result.success(
        StudentVerifyResult(
            exists = exists,
            studentId = data.str("student_id")?.trim()?.ifEmpty { cleanId } ?: cleanId,
            fullName = data.str("full_name")?.trim()?.ifEmpty { if (exists) "Verified Student" else "Unregistered ID" }
                ?: if (exists) "Verified Student" else "Unregistered ID",
            email = data.str("email")?.trim().orEmpty(),
            status = scanStatus,
            note = data.str("note")?.trim()?.ifEmpty { "Logged at $gateLabel" } ?: "Logged at $gateLabel",
            syncedToServer = true,
        ),
    )
}

actual suspend fun verifyStudentOnServer(
    serverUrl: String,
    token: String,
    studentId: String,
    email: String,
): StudentVerifyResult? = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val cleanId = studentId.trim()
    val cleanEmail = email.trim()
    if (cleanBase.isEmpty() || token.isBlank() || (cleanId.isEmpty() && cleanEmail.isEmpty())) {
        return@withContext null
    }

    val fields = linkedMapOf<String, KoJson>()
    if (cleanId.isNotEmpty()) fields["student_id"] = KoJson.Str(cleanId)
    if (cleanEmail.isNotEmpty()) fields["email"] = KoJson.Str(cleanEmail)
    val payload = KoJson.Obj(fields).toJsonText()

    var res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/students/verify",
        method = "POST",
        bearerToken = token,
        jsonBody = payload,
    )

    // Backwards-compatible fallback for older servers when both ID and email are present.
    if ((res.code == 404 || res.code == 405) && res.body.contains("could not be found", ignoreCase = true) && cleanId.isNotEmpty() && cleanEmail.isNotEmpty()) {
        res = executeApiRequest(
            endpoint = "$cleanBase/api/students/verify",
            method = "POST",
            bearerToken = token,
            jsonBody = payload,
        )
    }

    if (res.code == 404) {
        return@withContext StudentVerifyResult(
            exists = false,
            studentId = cleanId.ifBlank { cleanEmail.ifBlank { "—" } },
            fullName = "Unregistered ID",
            email = cleanEmail,
            status = GateScanStatus.NotFound,
            note = "No matching student record found on server",
            syncedToServer = true,
        )
    }

    if (res.code !in 200..299 || res.body.isBlank()) {
        res.toKoApiError("Failed to verify student ID")
        return@withContext null
    }
    val root = parseKoJson(res.body) as? KoJson.Obj ?: return@withContext null
    val data = root.obj("data") ?: root
    val exists = data.bool("exists", default = true)
    val rawStatus = data.str("status")?.trim()?.lowercase().orEmpty()
    val scanStatus = when {
        !exists -> GateScanStatus.NotFound
        rawStatus.contains("hold") || rawStatus.contains("suspend") || rawStatus.contains("drop") -> GateScanStatus.FinancialHold
        else -> GateScanStatus.Verified
    }
    val serverNote = data.str("note")?.trim().orEmpty()
    StudentVerifyResult(
        exists = exists,
        studentId = data.str("student_id")?.trim()?.ifEmpty { cleanId } ?: cleanId,
        fullName = data.str("full_name")?.trim()?.ifEmpty { "Verified Student" } ?: "Verified Student",
        email = data.str("email")?.trim().orEmpty(),
        status = scanStatus,
        note = serverNote.ifEmpty {
            buildString {
                append(data.str("student_type")?.trim()?.ifEmpty { "Student" } ?: "Student")
                if (rawStatus.isNotEmpty()) append(" · ").append(rawStatus.replaceFirstChar { it.uppercaseChar() })
            }
        },
        syncedToServer = true,
    )
}

actual fun parseCachedAdminPortal(json: String?): AdminPortalData? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val root = parseKoJson(clean) as? KoJson.Obj ?: return null
    return parseAdminPortalFromObj(root)
}

internal fun parseAdminPortalFromObj(root: KoJson.Obj): AdminPortalData? {
    val data = root.obj("data") ?: root
    val stats = data.obj("stats")
    val approvals = data.arr("approvals").filterIsInstance<KoJson.Obj>().mapIndexed { idx, item ->
        val catStr = item.str("category")?.trim()?.lowercase().orEmpty()
        val category = when {
            catStr.contains("clear") -> AdminApprovalCategory.Clearance
            catStr.contains("fin") || catStr.contains("pay") || catStr.contains("tuit") -> AdminApprovalCategory.Finance
            catStr.contains("doc") || catStr.contains("cert") -> AdminApprovalCategory.Document
            else -> AdminApprovalCategory.Enrollment
        }
        val statusStr = item.str("status")?.trim()?.lowercase().orEmpty()
        val status = when {
            statusStr.contains("approv") || statusStr.contains("enrol") -> AdminApprovalStatus.Approved
            statusStr.contains("return") || statusStr.contains("reject") -> AdminApprovalStatus.Returned
            else -> AdminApprovalStatus.Pending
        }
        val tuitionRequestMeta = parseAdminTuitionRequestMeta(item.obj("tuition_request"))
        AdminApprovalItem(
            id = item.str("id")?.trim()?.ifEmpty { "APR-${idx + 1}" } ?: "APR-${idx + 1}",
            studentName = item.str("student_name")?.trim()?.ifEmpty { "Student" } ?: "Student",
            studentId = item.str("student_id")?.trim()?.ifEmpty { "—" } ?: "—",
            program = item.str("program")?.trim()?.ifEmpty { "Campus" } ?: "Campus",
            category = category,
            title = item.str("title")?.trim()?.ifEmpty { "Pending request" } ?: "Pending request",
            detail = item.str("detail")?.trim().orEmpty(),
            submittedAt = item.str("submitted_at")?.trim()?.ifEmpty { "Today" } ?: "Today",
            urgent = item.bool("urgent", default = false),
            status = status,
            tuitionRequest = tuitionRequestMeta,
        )
    }
    val broadcasts = data.arr("broadcasts").filterIsInstance<KoJson.Obj>().mapIndexed { idx, b ->
        AdminBroadcastItem(
            id = b.str("id")?.trim()?.ifEmpty { "BC-${idx + 1}" } ?: "BC-${idx + 1}",
            title = b.str("title")?.trim()?.ifEmpty { "Campus Notice" } ?: "Campus Notice",
            message = b.str("message")?.trim().orEmpty(),
            audience = b.str("audience")?.trim()?.ifEmpty { "All Campus" } ?: "All Campus",
            urgent = b.bool("urgent", default = false),
            sentAt = b.str("sent_at")?.trim()?.ifEmpty { "Recent" } ?: "Recent",
        )
    }
    val contacts = data.arr("contacts").filterIsInstance<KoJson.Obj>().map { c ->
        CampusKeyContact(
            name = c.str("name")?.trim()?.ifEmpty { "Campus Office" } ?: "Campus Office",
            role = c.str("role")?.trim().orEmpty(),
            office = c.str("office")?.trim().orEmpty(),
            phone = c.str("phone")?.trim().orEmpty(),
            email = c.str("email")?.trim().orEmpty(),
        )
    }
    val roster = data.arr("roster").filterIsInstance<KoJson.Obj>().map { r ->
        val st = r.str("status")?.trim()?.lowercase().orEmpty()
        AdminRosterLookup(
            studentId = r.str("student_id")?.trim().orEmpty(),
            fullName = r.str("full_name")?.trim().orEmpty(),
            email = r.str("email")?.trim().orEmpty(),
            program = r.str("program")?.trim().orEmpty(),
            status = if (st.contains("hold") || st.contains("suspend")) GateScanStatus.FinancialHold else GateScanStatus.Verified,
            note = r.str("note")?.trim().orEmpty(),
        )
    }
    val metricsObj = data.obj("server_metrics")
    val serverMetrics = if (metricsObj != null) {
        AdminServerMetrics(
            onlineTotal = metricsObj.int("online_total", 0),
            onlineStudents = metricsObj.int("online_students", 0),
            onlineFaculty = metricsObj.int("online_faculty", 0),
            onlineAdmins = metricsObj.int("online_admins", 0),
            onlineWeb = metricsObj.int("online_web", 0),
            onlineMobile = metricsObj.int("online_mobile", 0),
            onlineBoth = metricsObj.int("online_both", 0),
            phpVersion = metricsObj.str("php_version")?.trim()?.ifEmpty { "8.4" } ?: "8.4",
            laravelVersion = metricsObj.str("laravel_version")?.trim()?.ifEmpty { "12.x" } ?: "12.x",
            environment = metricsObj.str("environment")?.trim()?.ifEmpty { "production" } ?: "production",
            dbDriver = metricsObj.str("db_driver")?.trim()?.ifEmpty { "mysql" } ?: "mysql",
            cacheDriver = metricsObj.str("cache_driver")?.trim()?.ifEmpty { "file" } ?: "file",
            queueDriver = metricsObj.str("queue_driver")?.trim()?.ifEmpty { "sync" } ?: "sync",
            pendingJobs = metricsObj.int("pending_jobs", 0),
            failedJobs = metricsObj.int("failed_jobs", 0),
            diskUsedPercent = metricsObj.int("disk_used_percent", 0),
            memoryMb = metricsObj.int("memory_mb", 0),
        )
    } else {
        AdminServerMetrics()
    }
    val activitySeries = data.arr("activity_series").filterIsInstance<KoJson.Obj>().map { p ->
        AdminChartPoint(
            label = p.str("label")?.trim()?.ifEmpty { "—" } ?: "—",
            value = p.int("value", 0),
        )
    }
    val managedUsers = data.arr("users").filterIsInstance<KoJson.Obj>().map { u ->
        parseManagedUserFromObj(u)
    }
    val tickets = data.arr("tickets").filterIsInstance<KoJson.Obj>().map { t ->
        val rawStatus = t.str("status")?.trim()?.lowercase().orEmpty()
        val status = when {
            rawStatus.contains("progress") -> AdminTicketStatus.InProgress
            rawStatus.contains("resolv") -> AdminTicketStatus.Resolved
            rawStatus.contains("clos") -> AdminTicketStatus.Closed
            else -> AdminTicketStatus.Open
        }
        val rawPriority = t.str("priority")?.trim()?.lowercase().orEmpty()
        val priority = when {
            rawPriority.contains("urg") || rawPriority.contains("crit") -> AdminTicketPriority.Urgent
            rawPriority.contains("high") -> AdminTicketPriority.High
            rawPriority.contains("low") -> AdminTicketPriority.Low
            else -> AdminTicketPriority.Normal
        }
        val replies = t.arr("replies").filterIsInstance<KoJson.Obj>().mapIndexed { rIdx, r ->
            AdminTicketReply(
                id = r.str("id")?.trim()?.ifEmpty { "R-${rIdx + 1}" } ?: "R-${rIdx + 1}",
                author = r.str("author")?.trim()?.ifEmpty { "Support" } ?: "Support",
                message = r.str("message")?.trim().orEmpty(),
                createdAt = r.str("created_at")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
            )
        }
        AdminHelpTicket(
            id = t.str("id")?.trim().orEmpty(),
            subject = t.str("subject")?.trim()?.ifEmpty { "Support Ticket" } ?: "Support Ticket",
            message = t.str("message")?.trim().orEmpty(),
            type = t.str("type")?.trim()?.ifEmpty { "general" } ?: "general",
            status = status,
            priority = priority,
            reporterName = t.str("reporter_name")?.trim()?.ifEmpty { "Campus User" } ?: "Campus User",
            reporterEmail = t.str("reporter_email")?.trim().orEmpty(),
            createdAt = t.str("created_at")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
            replies = replies,
        )
    }
    val featureToggles = data.arr("feature_toggles").filterIsInstance<KoJson.Obj>().map { ft ->
        AdminFeatureToggle(
            key = ft.str("key")?.trim().orEmpty(),
            label = ft.str("label")?.trim().orEmpty(),
            description = ft.str("description")?.trim().orEmpty(),
            enabled = ft.bool("enabled", false),
        )
    }
    val auditLogs = data.arr("audit_logs").filterIsInstance<KoJson.Obj>().mapIndexed { idx, a ->
        AdminAuditLogItem(
            id = a.str("id")?.trim()?.ifEmpty { "AUD-${idx + 1}" } ?: "AUD-${idx + 1}",
            description = a.str("description")?.trim()?.ifEmpty { "System activity" } ?: "System activity",
            event = a.str("event")?.trim()?.ifEmpty { "activity" } ?: "activity",
            actor = a.str("actor")?.trim()?.ifEmpty { "System" } ?: "System",
            subject = a.str("subject")?.trim()?.ifEmpty { "Campus" } ?: "Campus",
            createdAt = a.str("created_at")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
        )
    }
    val deskObj = data.obj("desk")
    val desk = if (deskObj != null) {
        AdminDeskSummary(
            key = deskObj.str("key")?.trim()?.ifEmpty { "executive" } ?: "executive",
            title = deskObj.str("title")?.trim()?.ifEmpty { "Executive Desk" } ?: "Executive Desk",
            subtitle = deskObj.str("subtitle")?.trim().orEmpty(),
            highlights = deskObj.arr("highlights").filterIsInstance<KoJson.Obj>().map { h ->
                AdminDeskHighlight(
                    label = h.str("label")?.trim().orEmpty(),
                    value = h.str("value")?.trim().orEmpty(),
                )
            },
        )
    } else {
        AdminDeskSummary()
    }
    val termObj = data.obj("term_context")
    val termContext = if (termObj != null) {
        AdminTermContext(
            semester = termObj.int("semester", 1),
            semesterLabel = termObj.str("semester_label")?.trim()?.ifEmpty { "1st Semester" } ?: "1st Semester",
            schoolYear = termObj.str("school_year")?.trim()?.ifEmpty { "Current Year" } ?: "Current Year",
            maintenanceMode = termObj.bool("maintenance_mode", false),
        )
    } else {
        AdminTermContext()
    }
    val finObj = data.obj("finance_summary")
    val collectionRate = stats?.int("collection_rate_percent", 0) ?: data.int("collection_rate_percent", 0)
    val financeSummary = if (finObj != null) {
        AdminFinanceSummary(
            totalAssessed = finObj.double("total_assessed", 0.0),
            totalCollected = finObj.double("total_collected", 0.0),
            totalOutstanding = finObj.double("total_outstanding", 0.0),
            collectionRatePercent = finObj.int("collection_rate_percent", collectionRate),
            openTuitionRequests = finObj.int("open_tuition_requests", 0),
            activeHolds = finObj.int("active_holds", 0),
        )
    } else {
        AdminFinanceSummary(collectionRatePercent = collectionRate)
    }
    val rooms = data.arr("rooms").filterIsInstance<KoJson.Obj>().mapIndexed { idx, r ->
        AdminCampusRoom(
            id = r.str("id")?.trim()?.ifEmpty { "${idx + 1}" } ?: "${idx + 1}",
            name = r.str("name")?.trim()?.ifEmpty { "Room" } ?: "Room",
            building = r.str("building")?.trim()?.ifEmpty { "Campus" } ?: "Campus",
            type = r.str("type")?.trim()?.ifEmpty { "Classroom" } ?: "Classroom",
            capacity = r.int("capacity", 0),
            isActive = r.bool("is_active", true),
            classesCount = r.int("classes_count", 0),
        )
    }
    val upcomingEvents = data.arr("upcoming_events").filterIsInstance<KoJson.Obj>().mapIndexed { idx, ev ->
        AdminUpcomingEvent(
            id = ev.str("id")?.trim()?.ifEmpty { "${idx + 1}" } ?: "${idx + 1}",
            title = ev.str("title")?.trim()?.ifEmpty { "Campus Event" } ?: "Campus Event",
            category = ev.str("category")?.trim()?.ifEmpty { "Campus" } ?: "Campus",
            location = ev.str("location")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            startsAt = ev.str("starts_at")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            dayBadge = ev.str("day_badge")?.trim()?.ifEmpty { "--" } ?: "--",
            monthBadge = ev.str("month_badge")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            rsvpCount = ev.int("rsvp_count", 0),
            maxAttendees = ev.int("max_attendees", 0),
        )
    }

    val activeStudentsCount = stats?.int("active_students", 0) ?: data.int("active_students", 0)
    val activeFacultyCount = stats?.int("active_faculty", 0) ?: data.int("active_faculty", 0)
    val analyticsObj = data.obj("analytics")
    val parsedAnalytics = if (analyticsObj != null) {
        val revSeries = analyticsObj.arr("revenue_series").filterIsInstance<KoJson.Obj>().map { pt ->
            AdminRevenuePoint(
                label = pt.str("label")?.trim().orEmpty(),
                amount = pt.double("value", 0.0),
            )
        }
        val progDist = analyticsObj.arr("program_distribution").filterIsInstance<KoJson.Obj>().map { p ->
            AdminProgramSlice(
                code = p.str("code")?.trim().orEmpty(),
                title = p.str("title")?.trim().orEmpty(),
                count = p.int("count", 0),
                percent = p.int("percent", 0),
            )
        }
        val payMethods = analyticsObj.arr("payment_methods")?.filterIsInstance<KoJson.Obj>().orEmpty().map { m ->
            AdminPaymentMethodSlice(
                label = m.str("label")?.trim().orEmpty().ifBlank { "Other" },
                amount = m.double("amount", 0.0),
                count = m.int("count", 0),
                percent = m.int("percent", 0),
            )
        }
        val yearLvls = analyticsObj.arr("year_levels")?.filterIsInstance<KoJson.Obj>().orEmpty().map { y ->
            AdminYearLevelSlice(
                label = y.str("label")?.trim().orEmpty(),
                count = y.int("count", 0),
                percent = y.int("percent", 0),
            )
        }
        val schedLoad = analyticsObj.arr("schedule_load")?.filterIsInstance<KoJson.Obj>().orEmpty().map { s ->
            AdminScheduleDayLoad(
                day = s.str("day")?.trim().orEmpty(),
                classesCount = s.int("classes_count", 0),
                roomsUsed = s.int("rooms_used", 0),
            )
        }
        val roomUtilObj = analyticsObj.obj("room_utilization")
        val payHealthObj = analyticsObj.obj("payment_health")
        val funnelObj = analyticsObj.obj("enrollment_funnel")
        val countsObj = analyticsObj.obj("record_counts")
        AdminPulseAnalytics(
            revenueSeries = revSeries,
            collectedToday = analyticsObj.double("collected_today", 0.0),
            programDistribution = progDist,
            paymentMethods = payMethods,
            yearLevels = yearLvls,
            scheduleLoad = schedLoad,
            roomUtilization = AdminRoomUtilization(
                activeRooms = roomUtilObj?.int("active_rooms", 0) ?: 0,
                totalRooms = roomUtilObj?.int("total_rooms", rooms.size) ?: rooms.size,
                scheduledRooms = roomUtilObj?.int("scheduled_rooms", 0) ?: 0,
                avgFillPercent = roomUtilObj?.int("avg_fill_percent", 0) ?: 0,
                fullClassesCount = roomUtilObj?.int("full_classes_count", 0) ?: 0,
                totalClasses = roomUtilObj?.int("total_classes", 0) ?: 0,
            ),
            paymentHealth = AdminPaymentHealth(
                fullyPaid = payHealthObj?.int("fully_paid", 0) ?: 0,
                partial = payHealthObj?.int("partial", 0) ?: 0,
                unpaid = payHealthObj?.int("unpaid", 0) ?: 0,
            ),
            enrollmentFunnel = AdminEnrollmentFunnel(
                enrolled = funnelObj?.int("enrolled", 0) ?: 0,
                pendingApplicants = funnelObj?.int("pending_applicants", 0) ?: 0,
                pendingDocuments = funnelObj?.int("pending_documents", 0) ?: 0,
                activeHolds = funnelObj?.int("active_holds", 0) ?: 0,
            ),
            recordCounts = AdminRecordCounts(
                students = countsObj?.int("students", activeStudentsCount) ?: activeStudentsCount,
                faculty = countsObj?.int("faculty", activeFacultyCount) ?: activeFacultyCount,
                departments = countsObj?.int("departments", 0) ?: 0,
                courses = countsObj?.int("courses", 0) ?: 0,
                rooms = countsObj?.int("rooms", rooms.size) ?: rooms.size,
                events = countsObj?.int("events", upcomingEvents.size) ?: upcomingEvents.size,
                pendingDocuments = countsObj?.int("pending_documents", 0) ?: 0,
                activeHolds = countsObj?.int("active_holds", financeSummary.activeHolds) ?: financeSummary.activeHolds,
            ),
        )
    } else {
        AdminPulseAnalytics(
            recordCounts = AdminRecordCounts(
                students = activeStudentsCount,
                faculty = activeFacultyCount,
                rooms = rooms.size,
                events = upcomingEvents.size,
                activeHolds = financeSummary.activeHolds,
            ),
        )
    }

    val staffRole = data.str("staff_role")?.trim()?.ifEmpty { null }
        ?: data.obj("admin")?.str("role")?.trim()?.ifEmpty { null }
        ?: "admin"
    val rawPermsField = data.fields["permissions"] ?: data.obj("admin")?.fields?.get("permissions")
    val parsedPermissions: Set<String> = when (rawPermsField) {
        is KoJson.Arr -> rawPermsField.items
            .mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .toSet()
        else -> AdminPermission.ALL
    }

    return AdminPortalData(
        term = data.str("term")?.trim()?.ifEmpty { SampleAdminPortal.term } ?: SampleAdminPortal.term,
        office = data.obj("admin")?.str("office")?.trim()?.ifEmpty { SampleAdminPortal.office } ?: SampleAdminPortal.office,
        activeStudents = activeStudentsCount,
        activeFaculty = activeFacultyCount,
        activeClasses = stats?.int("active_classes", 0) ?: data.int("active_classes", 0),
        gateCheckInsToday = stats?.int("gate_check_ins_today", 0) ?: data.int("gate_check_ins_today", 0),
        collectionRatePercent = collectionRate,
        serverHealthLabel = data.str("server_health")?.trim()?.ifEmpty { "Connected to KoAkademy" } ?: "Connected to KoAkademy",
        approvals = approvals,
        recentBroadcasts = broadcasts,
        keyContacts = if (contacts.isNotEmpty()) contacts else SampleAdminPortal.keyContacts,
        offlineRoster = roster,
        totalUsers = stats?.int("total_users", activeStudentsCount + activeFacultyCount) ?: (activeStudentsCount + activeFacultyCount),
        suspendedUsers = stats?.int("suspended_users", 0) ?: 0,
        serverMetrics = serverMetrics,
        livePresence = parseLivePresence(data.obj("live_presence"), fallbackMetrics = serverMetrics),
        platformUsage7d = parsePlatformUsage(data.obj("platform_usage"), defaultDays = 7),
        platformUsage30d = parsePlatformUsage(data.obj("platform_usage_30d"), defaultDays = 30),
        activitySeries = activitySeries,
        managedUsers = managedUsers,
        tickets = tickets,
        featureToggles = featureToggles,
        auditLogs = auditLogs,
        desk = desk,
        termContext = termContext,
        financeSummary = financeSummary,
        rooms = rooms,
        upcomingEvents = upcomingEvents,
        analytics = parsedAnalytics,
        staffRole = staffRole,
        permissions = parsedPermissions,
    )
}

internal fun parseAdminPageMeta(root: KoJson.Obj?, fallbackCount: Int, fallbackPage: Int = 1, fallbackPerPage: Int = 40): AdminPageMeta {
    val meta = root?.obj("meta")
    val currentPage = meta?.int("current_page", fallbackPage) ?: fallbackPage
    val perPage = meta?.int("per_page", fallbackPerPage) ?: fallbackPerPage
    val total = meta?.int("total", fallbackCount) ?: fallbackCount
    val lastPage = meta?.int("last_page", 1) ?: 1
    val hasMore = meta?.bool("has_more", currentPage < lastPage) ?: (currentPage < lastPage)
    return AdminPageMeta(
        currentPage = currentPage,
        perPage = perPage,
        total = total,
        lastPage = lastPage,
        hasMore = hasMore,
    )
}

private fun parseManagedUserFromObj(u: KoJson.Obj): AdminManagedUser = AdminManagedUser(
    id = u.str("id")?.trim().orEmpty(),
    name = u.str("name")?.trim()?.ifEmpty { "User" } ?: "User",
    email = u.str("email")?.trim().orEmpty(),
    role = u.str("role")?.trim().orEmpty(),
    roleLabel = u.str("role_label")?.trim()?.ifEmpty { "User" } ?: "User",
    isOnline = u.bool("is_online", false),
    isSuspended = u.bool("is_suspended", false),
    lastActiveAt = u.str("last_active_at")?.trim()?.ifEmpty { "Never" } ?: "Never",
    activeTokens = u.int("active_tokens", 0),
    emailVerified = u.bool("email_verified", true),
    phone = u.str("phone")?.trim().orEmpty(),
    departmentId = u.str("department_id")?.trim().orEmpty(),
    department = u.str("department")?.trim().orEmpty(),
    position = u.str("position")?.trim().orEmpty(),
    isDeleted = u.bool("is_deleted", false),
    twoFactorEnabled = u.bool("two_factor_enabled", false),
    canEdit = u.bool("can_edit", true),
    canDelete = u.bool("can_delete", true),
    lastPlatform = u.str("last_platform")?.trim().orEmpty(),
    lastAppVersion = u.str("last_app_version")?.trim().orEmpty(),
)

actual suspend fun toggleAdminUserSuspension(
    serverUrl: String,
    token: String,
    userId: String,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/$userId/toggle-suspend",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update user suspension")
    }
    val obj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(obj?.bool("is_suspended", false) ?: false)
}

actual suspend fun revokeAdminUserSessions(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/$userId/revoke-sessions",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to revoke user sessions")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Active sessions revoked."
    Result.success(msg)
}

actual suspend fun replyAdminTicket(
    serverUrl: String,
    token: String,
    ticketId: String,
    message: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("message" to KoJson.Str(message.trim()))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/tickets/$ticketId/reply",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to send ticket reply")
    }
    Result.success("Reply sent")
}

actual suspend fun updateAdminTicketStatus(
    serverUrl: String,
    token: String,
    ticketId: String,
    statusApiValue: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("status" to KoJson.Str(statusApiValue))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/tickets/$ticketId/status",
        method = "PATCH",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update ticket status")
    }
    Result.success("Status updated")
}

actual suspend fun updateAdminFeatureToggle(
    serverUrl: String,
    token: String,
    key: String,
    enabled: Boolean,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("key" to KoJson.Str(key), "enabled" to KoJson.Bool(enabled))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/feature-toggles",
        method = "PATCH",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update feature toggle")
    }
    Result.success(enabled)
}

actual suspend fun decideAdminApproval(
    serverUrl: String,
    token: String,
    approvalId: String,
    decision: String,
    note: String?,
    approvedAmount: Double?,
    paymentMethod: String?,
    referenceNumber: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>("decision" to KoJson.Str(decision))
    if (!note.isNullOrBlank()) {
        fields["note"] = KoJson.Str(note.trim())
    }
    if (approvedAmount != null && approvedAmount > 0.0) {
        fields["approved_amount"] = KoJson.Num(approvedAmount.toString())
    }
    if (!paymentMethod.isNullOrBlank()) {
        fields["payment_method"] = KoJson.Str(paymentMethod.trim())
    }
    if (!referenceNumber.isNullOrBlank()) {
        fields["reference_number"] = KoJson.Str(referenceNumber.trim())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/approvals/${URLEncoder.encode(approvalId, "UTF-8")}/decide",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update approval decision")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Approval updated."
    Result.success(msg)
}

actual suspend fun sendAdminBroadcast(
    serverUrl: String,
    token: String,
    title: String,
    message: String,
    audience: String,
    urgent: Boolean,
): Result<AdminBroadcastItem> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "title" to KoJson.Str(title.trim()),
            "message" to KoJson.Str(message.trim()),
            "audience" to KoJson.Str(audience.trim()),
            "urgent" to KoJson.Bool(urgent),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/broadcasts",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to publish campus broadcast")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        AdminBroadcastItem(
            id = data?.str("id")?.trim()?.ifEmpty { "ANN-LIVE" } ?: "ANN-LIVE",
            title = data?.str("title")?.trim()?.ifEmpty { title.trim() } ?: title.trim(),
            message = data?.str("message")?.trim()?.ifEmpty { message.trim() } ?: message.trim(),
            audience = data?.str("audience")?.trim()?.ifEmpty { audience } ?: audience,
            urgent = data?.bool("urgent", urgent) ?: urgent,
            sentAt = data?.str("sent_at")?.trim()?.ifEmpty { "Just now" } ?: "Just now",
        ),
    )
}

actual suspend fun searchAdminUsers(
    serverUrl: String,
    token: String,
    query: String,
    filter: String,
): Result<List<AdminManagedUser>> = searchAdminUsersPaged(serverUrl, token, query, filter, page = 1, perPage = 40).map { it.items }

actual suspend fun searchAdminUsersPaged(
    serverUrl: String,
    token: String,
    query: String,
    filter: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminManagedUser>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val encodedQ = URLEncoder.encode(query.trim(), "UTF-8")
    val encodedFilter = URLEncoder.encode(filter.trim().lowercase(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users?q=$encodedQ&filter=$encodedFilter&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to search campus users")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val users = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.map { parseManagedUserFromObj(it) }.orEmpty()
    Result.success(AdminPageResult(users, parseAdminPageMeta(root, users.size, page, perPage)))
}

actual suspend fun sendAdminUserPasswordReset(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/$userId/send-password-reset",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to send password reset")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Password reset link sent."
    Result.success(msg)
}

actual suspend fun verifyAdminUserEmail(
    serverUrl: String,
    token: String,
    userId: String,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/$userId/verify-email",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to verify user email")
    }
    Result.success(true)
}

actual suspend fun retryAdminFailedJobs(
    serverUrl: String,
    token: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/jobs/retry-failed",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to retry queue jobs")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Retried failed jobs."
    Result.success(msg)
}

actual suspend fun toggleAdminRoomActive(
    serverUrl: String,
    token: String,
    roomId: String,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/rooms/$roomId/toggle-active",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update room status")
    }
    val active = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")?.bool("is_active", true) ?: true
    Result.success(active)
}

actual suspend fun updateAdminAcademicTerm(
    serverUrl: String,
    token: String,
    semester: Int,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("semester" to KoJson.Num(semester.toString()))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/term",
        method = "PATCH",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update academic term")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Updated academic term."
    Result.success(msg)
}

actual suspend fun searchAdminStudents(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminStudentDossier>> = searchAdminStudentsPaged(serverUrl, token, query, page = 1, perPage = 40).map { it.items }

actual suspend fun searchAdminStudentsPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminStudentDossier>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val encodedQ = URLEncoder.encode(query.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/students?q=$encodedQ&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to search student dossiers")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val students = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapIndexed { idx, s ->
        val holds = s.arr("active_holds").filterIsInstance<KoJson.Obj>().mapIndexed { hIdx, h ->
            AdminStudentHoldBadge(
                id = h.str("id")?.trim()?.ifEmpty { "HOLD-${hIdx + 1}" } ?: "HOLD-${hIdx + 1}",
                title = h.str("title")?.trim()?.ifEmpty { "Student Hold" } ?: "Student Hold",
                office = h.str("office")?.trim()?.ifEmpty { "Registrar" } ?: "Registrar",
                severity = h.str("severity")?.trim()?.ifEmpty { "blocking" } ?: "blocking",
            )
        }
        AdminStudentDossier(
            id = s.str("id")?.trim()?.ifEmpty { "${idx + 1}" } ?: "${idx + 1}",
            studentId = s.str("student_id")?.trim()?.ifEmpty { "—" } ?: "—",
            fullName = s.str("full_name")?.trim()?.ifEmpty { "Student" } ?: "Student",
            email = s.str("email")?.trim().orEmpty(),
            program = s.str("program")?.trim()?.ifEmpty { "Student" } ?: "Student",
            status = s.str("status")?.trim()?.ifEmpty { "Enrolled" } ?: "Enrolled",
            overallTuition = s.double("overall_tuition", 0.0),
            balance = s.double("balance", 0.0),
            isCleared = s.bool("is_cleared", true),
            activeHolds = holds,
            lrn = s.str("lrn")?.trim().orEmpty(),
            phone = s.str("phone")?.trim().orEmpty(),
            gender = s.str("gender")?.trim().orEmpty(),
            studentType = s.str("student_type")?.trim()?.ifEmpty { "college" } ?: "college",
            yearLevel = s.str("year_level")?.trim().orEmpty(),
            academicYear = s.int("academic_year", 1),
            courseId = s.str("course_id")?.trim().orEmpty(),
            programTitle = s.str("program_title")?.trim()?.ifEmpty { s.str("program")?.trim().orEmpty() } ?: "",
        )
    }.orEmpty()
    Result.success(AdminPageResult(students, parseAdminPageMeta(root, students.size, page, perPage)))
}

actual suspend fun placeAdminStudentHold(
    serverUrl: String,
    token: String,
    studentDbId: String,
    office: String,
    title: String,
    reason: String,
    severity: String,
): Result<AdminStudentHoldBadge> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "office" to KoJson.Str(office.trim().lowercase()),
            "title" to KoJson.Str(title.trim()),
            "reason" to KoJson.Str(reason.trim().ifEmpty { "Placed via mobile admin" }),
            "severity" to KoJson.Str(severity),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/students/$studentDbId/holds",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to place student hold")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        AdminStudentHoldBadge(
            id = data?.str("id")?.trim()?.ifEmpty { "HOLD-LIVE" } ?: "HOLD-LIVE",
            title = data?.str("title")?.trim()?.ifEmpty { title.trim() } ?: title.trim(),
            office = data?.str("office")?.trim()?.ifEmpty { office } ?: office,
            severity = data?.str("severity")?.trim()?.ifEmpty { severity } ?: severity,
        ),
    )
}

actual suspend fun searchAdminClasses(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminClassSnapshot>> = searchAdminClassesPaged(serverUrl, token, query, page = 1, perPage = 30).map { it.items }

actual suspend fun searchAdminClassesPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminClassSnapshot>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val encodedQ = URLEncoder.encode(query.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/classes?q=$encodedQ&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to search campus classes")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val classes = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapIndexed { idx, c ->
        AdminClassSnapshot(
            id = c.str("id")?.trim()?.ifEmpty { "${idx + 1}" } ?: "${idx + 1}",
            subjectCode = c.str("subject_code")?.trim()?.ifEmpty { "CLASS" } ?: "CLASS",
            subjectTitle = c.str("subject_title")?.trim()?.ifEmpty { "Class" } ?: "Class",
            section = c.str("section")?.trim()?.ifEmpty { "Section A" } ?: "Section A",
            facultyName = c.str("faculty_name")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            roomName = c.str("room_name")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            scheduleSummary = c.str("schedule_summary")?.trim()?.ifEmpty { "Schedule TBA" } ?: "Schedule TBA",
            enrolledCount = c.int("enrolled_count", 0),
            capacity = c.int("capacity", 40),
        )
    }.orEmpty()
    Result.success(AdminPageResult(classes, parseAdminPageMeta(root, classes.size, page, perPage)))
}

actual suspend fun submitAdminIncidentReport(
    serverUrl: String,
    token: String,
    location: String,
    notes: String,
    category: String,
): Result<FieldIncidentReport> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "location" to KoJson.Str(location.trim()),
            "notes" to KoJson.Str(notes.trim()),
            "category" to KoJson.Str(category.trim()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/incidents",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to submit incident report")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        FieldIncidentReport(
            id = data?.str("id")?.trim()?.ifEmpty { "INC-LIVE" } ?: "INC-LIVE",
            location = data?.str("location")?.trim()?.ifEmpty { location.trim() } ?: location.trim(),
            category = category,
            notes = data?.str("notes")?.trim()?.ifEmpty { notes.trim() } ?: notes.trim(),
            photoPath = null,
            timestamp = data?.str("timestamp")?.trim()?.ifEmpty { "Just now" } ?: "Just now",
        ),
    )
}

private fun parseAiReplyFromObj(data: KoJson.Obj?): AdminAiReply {
    val answer = data?.str("answer")?.trim()?.ifEmpty { "No summary available." } ?: "No summary available."
    val metrics = data?.arr("metrics")?.filterIsInstance<KoJson.Obj>()?.map { m ->
        AdminDeskHighlight(m.str("label").orEmpty(), m.str("value").orEmpty())
    }.orEmpty()
    val suggestions = data?.arr("suggestions")?.mapNotNull { (it as? KoJson.Str)?.value?.trim() }.orEmpty()
    val pendingApprovals = data?.arr("pending_approvals")?.filterIsInstance<KoJson.Obj>()?.mapNotNull { a ->
        val id = a.str("approval_id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val tool = a.str("tool")?.trim().orEmpty()
        val reason = a.str("reason")?.trim().orEmpty()
        val argsText = a["arguments"]?.toJsonText()?.take(200).orEmpty()
        AdminAiPendingApproval(approvalId = id, tool = tool, reason = reason, argumentsSummary = argsText)
    }.orEmpty()
    val toolCalls = data?.arr("tool_calls")?.filterIsInstance<KoJson.Obj>()?.mapNotNull { t ->
        val name = t.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        AdminAiToolCallSummary(
            id = t.str("id").orEmpty(),
            name = name,
            status = t.str("status") ?: "called",
            successful = t.bool("successful", true),
        )
    }.orEmpty()
    return AdminAiReply(
        answer = answer,
        metrics = metrics,
        suggestions = suggestions,
        conversationId = data?.str("conversation_id")?.trim()?.takeIf { it.isNotEmpty() },
        agentKey = data?.str("agent")?.trim()?.takeIf { it.isNotEmpty() },
        status = data?.str("status")?.trim()?.ifEmpty { "completed" } ?: "completed",
        mode = data?.str("mode")?.trim()?.ifEmpty { "kpi" } ?: "kpi",
        pendingApprovals = pendingApprovals,
        toolCalls = toolCalls,
    )
}

actual suspend fun askAdminAssistant(
    serverUrl: String,
    token: String,
    prompt: String,
): Result<AdminAiReply> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("prompt" to KoJson.Str(prompt.trim()))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/ai/ask",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
        readTimeoutMs = 45_000,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to query Campus AI Assistant")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(parseAiReplyFromObj(data))
}

actual suspend fun fetchAiCopilotAgents(
    serverUrl: String,
    token: String,
): Result<List<KoAiAgentOption>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/ai/agents",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load AI copilot agents")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    val agents = data?.arr("agents")?.filterIsInstance<KoJson.Obj>()?.mapNotNull { a ->
        val key = a.str("key")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        KoAiAgentOption(
            key = key,
            label = a.str("label")?.trim()?.ifEmpty { key } ?: key,
            subtitle = a.str("subtitle")?.trim().orEmpty(),
            suggestions = a.arr("suggestions").mapNotNull { (it as? KoJson.Str)?.value?.trim() },
        )
    }.orEmpty()
    Result.success(agents)
}

actual suspend fun sendAiCopilotMessage(
    serverUrl: String,
    token: String,
    agentKey: String?,
    message: String?,
    conversationId: String?,
    decisions: Map<String, String>?,
): Result<AdminAiReply> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>()
    agentKey?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["agent"] = KoJson.Str(it) }
    conversationId?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["conversation_id"] = KoJson.Str(it) }
    if (!decisions.isNullOrEmpty()) {
        fields["decisions"] = KoJson.Obj(
            decisions.mapValues { (_, action) ->
                KoJson.Obj(mapOf("action" to KoJson.Str(action)))
            },
        )
    } else if (!message.isNullOrBlank()) {
        fields["message"] = KoJson.Str(message.trim())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/ai/chat",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
        readTimeoutMs = 60_000,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "AI Copilot could not answer")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(parseAiReplyFromObj(data).copy(mode = "agent"))
}

private fun parseAdminTuitionRequestMeta(trObj: KoJson.Obj?): AdminTuitionRequestMeta? =
    trObj?.let { tr ->
        val receipts = tr.arr("receipts").filterIsInstance<KoJson.Obj>().mapIndexed { rIdx, r ->
            AdminTuitionReceiptAttachment(
                id = r.str("id")?.toLongOrNull() ?: (rIdx + 1L),
                receiptNumber = r.str("receipt_number")?.trim().orEmpty(),
                amount = r.str("amount")?.toDoubleOrNull(),
                fileName = r.str("file_name")?.trim()?.takeIf { it.isNotEmpty() },
                mimeType = r.str("mime_type")?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = r.str("image_url")?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
        AdminTuitionRequestMeta(
            requestId = tr.str("id")?.toLongOrNull() ?: 0L,
            concernType = tr.str("concern_type")?.trim()?.ifEmpty { "missing_payment" } ?: "missing_payment",
            amount = tr.str("amount")?.toDoubleOrNull(),
            receiptNumber = tr.str("receipt_number")?.trim()?.takeIf { it.isNotEmpty() },
            schoolYear = tr.str("school_year")?.trim().orEmpty(),
            semester = tr.int("semester", default = 1),
            requestStatus = tr.str("request_status")?.trim()?.ifEmpty { "pending" } ?: "pending",
            reviewerName = tr.str("reviewer_name")?.trim()?.takeIf { it.isNotEmpty() },
            overallTuition = tr.str("overall_tuition")?.toDoubleOrNull(),
            paidBefore = tr.str("paid_before")?.toDoubleOrNull(),
            balanceBefore = tr.str("balance_before")?.toDoubleOrNull(),
            receipts = receipts,
        )
    }

actual suspend fun fetchAdminApprovalsPage(
    serverUrl: String,
    token: String,
    category: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminApprovalItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/approvals?category=${java.net.URLEncoder.encode(category, "UTF-8")}&page=${page.coerceAtLeast(1)}&per_page=${perPage.coerceIn(10, 100)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load admin approvals")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val items = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapIndexed { idx, a ->
        val rawCat = a.str("category")?.trim()?.lowercase().orEmpty()
        val cat = when {
            rawCat.contains("enroll") -> AdminApprovalCategory.Enrollment
            rawCat.contains("finance") || rawCat.contains("tuition") -> AdminApprovalCategory.Finance
            rawCat.contains("doc") -> AdminApprovalCategory.Document
            else -> AdminApprovalCategory.Clearance
        }
        val statusStr = a.str("status")?.trim()?.lowercase().orEmpty()
        val status = when {
            statusStr.contains("approv") || statusStr.contains("enrol") -> AdminApprovalStatus.Approved
            statusStr.contains("return") || statusStr.contains("reject") -> AdminApprovalStatus.Returned
            else -> AdminApprovalStatus.Pending
        }
        AdminApprovalItem(
            id = a.str("id")?.trim()?.ifEmpty { "APR-${idx + 1}" } ?: "APR-${idx + 1}",
            studentName = a.str("student_name")?.trim()?.ifEmpty { "Student" } ?: "Student",
            studentId = a.str("student_id")?.trim().orEmpty(),
            program = a.str("program")?.trim().orEmpty(),
            category = cat,
            title = a.str("title")?.trim()?.ifEmpty { "Approval item" } ?: "Approval item",
            detail = a.str("detail")?.trim().orEmpty(),
            submittedAt = a.str("submitted_at")?.trim().orEmpty(),
            urgent = a.bool("urgent", false),
            status = status,
            tuitionRequest = parseAdminTuitionRequestMeta(a.obj("tuition_request")),
        )
    }.orEmpty()
    val metaObj = root?.obj("meta")
    val meta = AdminPageMeta(
        currentPage = metaObj?.int("current_page", page) ?: page,
        perPage = metaObj?.int("per_page", perPage) ?: perPage,
        total = metaObj?.int("total", items.size) ?: items.size,
        lastPage = metaObj?.int("last_page", 1) ?: 1,
        hasMore = metaObj?.bool("has_more", false) ?: false,
    )
    Result.success(AdminPageResult(items = items, meta = meta))
}

actual suspend fun batchDecideAdminApprovals(
    serverUrl: String,
    token: String,
    approvalIds: List<String>,
    decision: String,
    note: String?,
): Result<BatchApprovalDecisionResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "approval_ids" to KoJson.Arr(approvalIds.map { KoJson.Str(it) }),
        "decision" to KoJson.Str(decision),
    )
    note?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["note"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/approvals/batch-decide",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Batch approval failed")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val dataObj = root?.obj("data")
    val hasStructuredLists = dataObj != null && (dataObj["succeeded"] != null || dataObj["failed"] != null)
    val succeededIds = if (hasStructuredLists) {
        dataObj?.arr("succeeded").orEmpty().mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
    } else {
        approvalIds
    }
    val failedItems = dataObj?.arr("failed").orEmpty().filterIsInstance<KoJson.Obj>().mapNotNull { f ->
        val id = f.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val errMsg = f.str("message")?.trim()?.ifEmpty { "Decision failed" } ?: "Decision failed"
        id to errMsg
    }
    val msg = root?.str("message") ?: "Processed ${succeededIds.size} approval(s)."
    Result.success(
        BatchApprovalDecisionResult(
            message = msg,
            succeededIds = succeededIds,
            failedItems = failedItems,
        ),
    )
}

actual suspend fun fetchAdminGradeReleases(
    serverUrl: String,
    token: String,
): Result<List<AdminGradeReleaseItem>> =
    fetchAdminGradeReleasesPage(serverUrl, token, query = "", page = 1, perPage = 50).map { it.items }

actual suspend fun fetchAdminGradeReleasesPage(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminGradeReleaseItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val qParam = if (query.isNotBlank()) "&q=${java.net.URLEncoder.encode(query.trim(), "UTF-8")}" else ""
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/grade-releases?page=${page.coerceAtLeast(1)}&per_page=${perPage.coerceIn(10, 100)}$qParam",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load grade releases")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val items = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapIndexed { idx, g ->
        AdminGradeReleaseItem(
            id = g.str("id")?.trim()?.ifEmpty { "${idx + 1}" } ?: "${idx + 1}",
            subjectCode = g.str("subject_code")?.trim()?.ifEmpty { "CLASS" } ?: "CLASS",
            subjectTitle = g.str("subject_title")?.trim()?.ifEmpty { "Class" } ?: "Class",
            section = g.str("section")?.trim()?.ifEmpty { "Section A" } ?: "Section A",
            facultyName = g.str("faculty_name")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
            enrolledCount = g.int("enrolled_count", 0),
            gradedCount = g.int("graded_count", 0),
            finalizedCount = g.int("finalized_count", 0),
            isPublished = g.bool("is_published", false),
        )
    }.orEmpty()
    val metaObj = root?.obj("meta")
    val meta = AdminPageMeta(
        currentPage = metaObj?.int("current_page", page) ?: page,
        perPage = metaObj?.int("per_page", perPage) ?: perPage,
        total = metaObj?.int("total", items.size) ?: items.size,
        lastPage = metaObj?.int("last_page", 1) ?: 1,
        hasMore = metaObj?.bool("has_more", false) ?: false,
    )
    Result.success(AdminPageResult(items = items, meta = meta))
}

actual suspend fun searchAdminGlobal(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<GlobalSearchHit>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/search?q=${java.net.URLEncoder.encode(query.trim(), "UTF-8")}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Global search failed")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val data = root?.obj("data") ?: root
    val hits = mutableListOf<GlobalSearchHit>()
    fun collectBucket(bucketKey: String, categoryLabel: String) {
        val arr = data?.arr(bucketKey)?.takeIf { it.isNotEmpty() } ?: data?.obj("results")?.arr(bucketKey) ?: emptyList()
        arr.filterIsInstance<KoJson.Obj>().forEachIndexed { idx, row ->
            val title = row.str("record_title")?.takeIf { it.isNotBlank() }
                ?: row.str("title")?.takeIf { it.isNotBlank() }
                ?: row.str("full_name")?.takeIf { it.isNotBlank() }
                ?: row.str("student_name")?.takeIf { it.isNotBlank() }
                ?: row.str("name")?.takeIf { it.isNotBlank() }
                ?: row.str("subject_code")?.takeIf { it.isNotBlank() }
                ?: row.str("code")?.takeIf { it.isNotBlank() }
                ?: return@forEachIndexed
            val subtitle = listOfNotNull(
                row.str("subtitle")?.takeIf { it.isNotBlank() },
                row.str("subject_title")?.takeIf { it.isNotBlank() && it != title },
                row.str("course_code")?.takeIf { it.isNotBlank() },
                row.str("day_of_week")?.takeIf { it.isNotBlank() },
                row.str("time_range")?.takeIf { it.isNotBlank() },
                row.str("email")?.takeIf { it.isNotBlank() },
                row.str("student_id")?.takeIf { it.isNotBlank() },
                row.str("section")?.takeIf { it.isNotBlank() },
                row.str("status")?.takeIf { it.isNotBlank() },
            ).take(2).joinToString(" · ").ifBlank { categoryLabel }
            hits += GlobalSearchHit(
                id = row.str("id") ?: "$bucketKey-$idx",
                title = title.trim(),
                subtitle = subtitle.trim(),
                category = categoryLabel,
            )
        }
    }
    collectBucket("students", "Student")
    collectBucket("faculty", "Faculty")
    collectBucket("classes", "Class")
    collectBucket("users", "User")
    collectBucket("courses", "Course")
    collectBucket("subjects", "Subject")
    collectBucket("schedule", "Schedule")
    collectBucket("rooms", "Room")
    collectBucket("enrollments", "Enrollment")
    Result.success(hits)
}

actual suspend fun searchFacultyGlobal(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<GlobalSearchHit>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/faculty/search?q=${java.net.URLEncoder.encode(query.trim(), "UTF-8")}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Faculty search failed")
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    val hits = mutableListOf<GlobalSearchHit>()
    data?.arr("classes")?.filterIsInstance<KoJson.Obj>()?.forEach { c ->
        val cid = c.koLong("id")
        val title = c.str("record_title")?.takeIf { it.isNotBlank() }
            ?: c.str("title")?.takeIf { it.isNotBlank() }
            ?: c.str("label")?.takeIf { it.isNotBlank() }
            ?: c.str("subject_code")?.takeIf { it.isNotBlank() }
            ?: return@forEach
        val subtitle = listOfNotNull(
            c.str("subtitle")?.takeIf { it.isNotBlank() },
            c.str("subject_title")?.takeIf { it.isNotBlank() && it != title },
            c.str("section")?.takeIf { it.isNotBlank() },
        ).take(2).joinToString(" · ").ifBlank { "Class" }
        hits += GlobalSearchHit(id = "cls-${cid ?: title}", title = title, subtitle = subtitle, category = "Class", classId = cid)
    }
    data?.arr("students")?.filterIsInstance<KoJson.Obj>()?.forEach { s ->
        val title = s.str("title")?.takeIf { it.isNotBlank() }
            ?: s.str("label")?.takeIf { it.isNotBlank() }
            ?: s.str("full_name")?.takeIf { it.isNotBlank() }
            ?: s.str("name")?.takeIf { it.isNotBlank() }
            ?: return@forEach
        val subtitle = listOfNotNull(
            s.str("subtitle")?.takeIf { it.isNotBlank() },
            s.str("student_id")?.takeIf { it.isNotBlank() },
            s.str("course")?.takeIf { it.isNotBlank() },
            s.str("email")?.takeIf { it.isNotBlank() },
        ).take(2).joinToString(" · ").ifBlank { "Student" }
        hits += GlobalSearchHit(id = "stu-${s.str("id") ?: title}", title = title, subtitle = subtitle, category = "Student")
    }
    data?.arr("posts")?.filterIsInstance<KoJson.Obj>()?.forEach { p ->
        val pid = p.koLong("id")
        val cid = p.koLong("class_id")
        val title = p.str("title") ?: return@forEach
        val subtitle = listOfNotNull(p.str("section_code"), p.str("type")?.replaceFirstChar { it.uppercaseChar() }).joinToString(" · ")
        hits += GlobalSearchHit(id = "post-${pid ?: title}", title = title, subtitle = subtitle, category = "Classwork", classId = cid, postId = pid)
    }
    Result.success(hits)
}

actual suspend fun fetchAdminOrganizations(
    serverUrl: String,
    token: String,
): Result<List<AdminCampusOrganization>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/organizations",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load campus list")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val dataObj = root?.obj("data")
    val list = dataObj?.arr("organizations") ?: root?.arr("data") ?: emptyList()
    val currentId = dataObj?.str("current_school_id") ?: dataObj?.obj("current")?.str("id")
    val orgs = list.filterIsInstance<KoJson.Obj>().mapNotNull { o ->
        val id = o.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        AdminCampusOrganization(
            id = id,
            name = o.str("name")?.trim()?.ifEmpty { "Campus #$id" } ?: "Campus #$id",
            code = o.str("code")?.trim().orEmpty(),
            isCurrent = o.bool("is_current", false) || id == currentId,
        )
    }
    Result.success(orgs)
}

actual suspend fun switchAdminOrganizationContext(
    serverUrl: String,
    token: String,
    schoolId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/context",
        method = "PUT",
        bearerToken = token,
        jsonBody = KoJson.Obj(mapOf("school_id" to KoJson.Num(schoolId))).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Could not switch campus context")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Switched active campus."
    Result.success(msg)
}

actual suspend fun fetchAdminCredentialRequests(
    serverUrl: String,
    token: String,
    status: String,
): Result<List<AdminCredentialRequestItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val statusQuery = if (status != "all") "?status=${java.net.URLEncoder.encode(status, "UTF-8")}" else ""
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/credential-requests$statusQuery",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load credential requests")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val items = root?.arr("data")?.filterIsInstance<KoJson.Obj>()?.mapNotNull { row ->
        val id = row.koLong("id") ?: return@mapNotNull null
        val st = row.obj("student")
        AdminCredentialRequestItem(
            id = id,
            referenceNumber = row.str("reference_number")?.trim().orEmpty(),
            studentName = row.str("student_name") ?: st?.str("full_name") ?: "Student",
            studentId = row.str("student_number") ?: st?.str("student_id") ?: "",
            credentialLabel = row.str("credential_label") ?: row.str("credential_type") ?: "Credential",
            status = row.str("status")?.trim()?.lowercase() ?: "submitted",
            requestedAt = row.str("created_at")?.take(10).orEmpty(),
            notes = row.str("registrar_notes") ?: row.str("purpose") ?: "",
        )
    }.orEmpty()
    Result.success(items)
}

actual suspend fun updateAdminCredentialRequestStatus(
    serverUrl: String,
    token: String,
    requestId: Long,
    status: String,
    notes: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>("status" to KoJson.Str(status))
    notes?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["registrar_notes"] = KoJson.Str(it) }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/credential-requests/$requestId",
        method = "PATCH",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Could not update credential request")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Credential request updated."
    Result.success(msg)
}

actual suspend fun publishAdminClassGrades(
    serverUrl: String,
    token: String,
    classId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/grade-releases/$classId/publish",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to publish class grades")
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Grades published."
    Result.success(msg)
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
        "can_switch_to_faculty" to KoJson.Bool(account.canSwitchToFaculty),
        "can_switch_to_admin" to KoJson.Bool(account.canSwitchToAdmin),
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
        canSwitchToFaculty = obj.bool("can_switch_to_faculty", false),
        canSwitchToAdmin = obj.bool("can_switch_to_admin", false),
    )
}

actual fun parseCachedStudentPortal(json: String?): StudentPortalData? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val root = parseKoJson(clean) as? KoJson.Obj ?: return null
    return parseStudentPortalFromObj(root)
}

internal fun parseStudentPortalFromObj(root: KoJson.Obj): StudentPortalData? {
    val data = root.obj("data") ?: root
    val student = data.obj("student")
    val finance = data.obj("finance")

    fun parseCourseList(items: List<KoJson>): List<Course> =
        items.filterIsInstance<KoJson.Obj>().map { c ->
            val sessions = c.arr("sessions").filterIsInstance<KoJson.Obj>().map { s ->
                ClassSession(
                    day = parseClassDay(s.str("day") ?: "Mon"),
                    start = formatClockLabel(s.str("start") ?: "8:00 AM"),
                    end = formatClockLabel(s.str("end") ?: "9:00 AM"),
                    room = s.str("room")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
                )
            }
            val courseId = c.str("id")?.trim()?.toLongOrNull()?.takeIf { it > 0L }
                ?: c.int("id", -1).takeIf { it > 0 }?.toLong()
            val componentsMap = linkedMapOf<String, String?>()
            c.obj("components")?.fields?.forEach { (k, v) ->
                componentsMap[k] = when (v) {
                    is KoJson.Str -> v.value.trim().takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
                    is KoJson.Num -> v.raw
                    else -> null
                }
            }
            Course(
                code = c.str("code")?.trim()?.ifEmpty { "COURSE" } ?: "COURSE",
                title = c.str("title")?.trim()?.ifEmpty { "Enrolled Subject" } ?: "Enrolled Subject",
                units = c.int("units", 0).coerceAtLeast(0),
                instructor = c.str("instructor")?.trim()?.ifEmpty { "TBA" } ?: "TBA",
                sessions = sessions,
                midtermRating = optRawGradeString(c, "midterm_rating") ?: "—",
                finalRating = optRawGradeString(c, "final_rating") ?: "—",
                finalGrade = optRawGradeString(c, "final_grade") ?: "—",
                attendancePercent = c.int("attendance_percent", 100),
                excludedFromGwa = c.bool("excluded_from_gwa", false),
                id = courseId,
                gradeSymbol = c.koCleanStr("grade_symbol") ?: c.koCleanStr("symbol"),
                gradeOutcome = c.koCleanStr("grade_outcome") ?: c.koCleanStr("outcome"),
                gradeQualityPoints = c.koDouble("grade_quality_points") ?: c.koDouble("quality_points"),
                components = componentsMap,
                remarks = c.koCleanStr("remarks"),
            )
        }

    val courses = parseCourseList(data.arr("courses"))
    val previousTermCourses = parseCourseList(data.arr("previous_term_courses"))

    fun KoJson.Obj.optCleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    fun KoJson.Obj.optLong(key: String): Long? =
        optCleanStr(key)?.toLongOrNull()

    fun parsePaymentRow(p: KoJson.Obj): Payment {
        val allocations = p.arr("allocations").filterIsInstance<KoJson.Obj>().mapNotNull { alloc ->
            val label = alloc.optCleanStr("label") ?: return@mapNotNull null
            val amountStr = alloc.optCleanStr("amount") ?: return@mapNotNull null
            PaymentAllocationItem(
                label = label,
                amount = amountStr,
                amountValue = alloc.double("amount_value", 0.0),
                notes = alloc.optCleanStr("notes"),
            )
        }
        return Payment(
            date = p.str("date").orEmpty(),
            method = p.str("method").orEmpty(),
            reference = p.str("reference").orEmpty(),
            amount = p.str("amount").orEmpty(),
            transactionId = p.optLong("transaction_id") ?: p.optLong("id"),
            description = p.optCleanStr("description"),
            status = p.optCleanStr("status") ?: "Posted",
            originChannel = p.optCleanStr("origin_channel"),
            originLabel = p.optCleanStr("origin_label"),
            cashierName = p.optCleanStr("cashier_name"),
            officialReceiptAvailable = p.bool("official_receipt_available", false),
            officialReceiptDocumentNumber = p.optCleanStr("official_receipt_document_number"),
            allocations = allocations,
        )
    }

    val financeEnabled = data.bool("finance_enabled", finance?.bool("enabled", true) ?: true)
    val financeCurrency = finance?.optCleanStr("currency") ?: "₱"

    val fees = finance?.arr("fees")?.filterIsInstance<KoJson.Obj>()?.map { f ->
        FeeItem(f.str("label").orEmpty(), f.str("amount").orEmpty())
    }.orEmpty()

    val payments = finance?.arr("payments")?.filterIsInstance<KoJson.Obj>()?.map { p ->
        parsePaymentRow(p)
    }.orEmpty()

    val billingTerms = finance?.arr("terms")?.filterIsInstance<KoJson.Obj>()?.mapIndexed { idx, t ->
        val sem = t.int("semester", 1)
        val sy = t.str("school_year")?.trim().orEmpty()
        val termCurrency = t.optCleanStr("currency") ?: financeCurrency
        val termFees = t.arr("fees").filterIsInstance<KoJson.Obj>().map { f ->
            FeeItem(f.str("label").orEmpty(), f.str("amount").orEmpty())
        }
        val termInstallments = t.arr("installments").filterIsInstance<KoJson.Obj>().map { inst ->
            val amtVal = inst.double("amount_value", 0.0)
            val isPaid = inst.bool("paid", false)
            val paidAmt = inst.double("paid_amount", if (isPaid) amtVal else 0.0).coerceAtLeast(0.0)
            val remAmt = inst.double("remaining_amount", if (isPaid) 0.0 else (amtVal - paidAmt).coerceAtLeast(0.0)).coerceAtLeast(0.0)
            InstallmentItem(
                label = inst.str("label")?.trim()?.ifEmpty { "Installment" } ?: "Installment",
                amount = inst.str("amount")?.trim().orEmpty(),
                amountValue = amtVal,
                paid = isPaid,
                paidAmount = paidAmt,
                remainingAmount = remAmt,
            )
        }
        val termPayments = t.arr("payments").filterIsInstance<KoJson.Obj>().map { p ->
            parsePaymentRow(p)
        }
        val total = t.double("tuition_total", 0.0)
        val paid = t.double("tuition_paid", 0.0)
        val balAmt = t.double("tuition_balance_amount", (total - paid).coerceAtLeast(0.0))
        val creditAmt = t.double("credit_amount", 0.0).coerceAtLeast(0.0)
        val termDownpayment = t.double("downpayment", 0.0).coerceAtLeast(0.0)
        val termGradeClearance = t.obj("grade_clearance")
        val discountPct = t.int("discount_percent", t.double("discount", 0.0).toInt()).coerceIn(0, 100)
        BillingTerm(
            id = t.str("id")?.trim()?.ifEmpty { "term-$idx" } ?: "term-$idx",
            schoolYear = sy,
            semester = sem,
            termLabel = t.str("term_label")?.trim()?.ifEmpty { null }
                ?: listOf(if (sem == 1) "1st Sem" else if (sem == 2) "2nd Sem" else "Summer", sy)
                    .filter { it.isNotEmpty() }
                    .joinToString(" · "),
            termFull = t.str("term_full")?.trim()?.ifEmpty { null }
                ?: t.str("term_label")?.trim()?.ifEmpty { "Semester $sem" }
                ?: "Semester $sem",
            isCurrent = t.bool("is_current", idx == 0),
            status = t.str("status")?.trim()?.ifEmpty { if (balAmt <= 0.009) "Settled" else "Partial" }
                ?: if (balAmt <= 0.009) "Settled" else "Partial",
            currencySymbol = termCurrency,
            tuitionTotal = total,
            tuitionPaid = paid,
            tuitionBalanceAmount = balAmt,
            tuitionBalance = t.str("tuition_balance")?.trim()?.ifEmpty { formatCurrency(balAmt, termCurrency) }
                ?: formatCurrency(balAmt, termCurrency),
            tuitionDue = t.str("tuition_due")?.trim()?.ifEmpty { "Up to date" } ?: "Up to date",
            creditAmount = creditAmt,
            creditFormatted = t.optCleanStr("credit") ?: creditAmt.takeIf { it > 0.009 }?.let { formatCurrency(it, termCurrency) },
            downpayment = termDownpayment,
            needsFinanceReview = t.bool("needs_finance_review", false),
            gradeClearanceCleared = termGradeClearance?.let { it.bool("cleared", false) },
            gradeClearanceRemarks = termGradeClearance?.optCleanStr("remarks"),
            discountPercent = discountPct,
            discountAmount = t.double("discount_amount", 0.0).coerceAtLeast(0.0),
            discountName = t.optCleanStr("discount_name"),
            assessmentAdjustment = t.double("assessment_adjustment", 0.0),
            adjustmentNote = t.optCleanStr("adjustment_note"),
            enrollmentId = t.optLong("enrollment_id"),
            hasAssessmentPdf = t.bool("has_assessment_pdf", false),
            fees = termFees,
            installments = termInstallments,
            payments = termPayments,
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

    val dayDatesObj = data.obj("day_dates")
    val parsedDayDates = if (dayDatesObj != null) {
        buildMap {
            ClassDay.entries.forEach { day ->
                val num = dayDatesObj.str(day.short)?.trim()?.takeIf { it.isNotEmpty() }
                if (num != null) put(day, num)
            }
        }
    } else {
        emptyMap()
    }
    val holdNote = data.str("hold_note")?.trim()?.takeIf {
        it.isNotEmpty() && !it.equals("null", ignoreCase = true)
    }
    val activeHolds = data.arr("active_holds").filterIsInstance<KoJson.Obj>().mapNotNull { h ->
        val title = h.optCleanStr("title") ?: return@mapNotNull null
        StudentHoldItem(
            id = h.optLong("id") ?: 0L,
            office = h.optCleanStr("office") ?: "campus",
            officeLabel = h.optCleanStr("office_label") ?: "Campus",
            title = title,
            reason = h.optCleanStr("reason").orEmpty(),
            severity = h.optCleanStr("severity") ?: "warning",
            blocksEnrollment = h.bool("blocks_enrollment", false),
            blocksGradeRelease = h.bool("blocks_grade_release", false),
        )
    }
    val topGradeClearance = finance?.obj("grade_clearance")
    val serverTermGwa = data.str("term_gwa")?.trim()?.takeIf {
        it.isNotEmpty() && !it.equals("null", ignoreCase = true)
    }
    val serverTermGradedUnits = data.int("term_graded_units", -1).takeIf { it >= 0 }
    val checklist = parseStudentChecklist(data.obj("checklist"))
    val enrollmentStatusObj = data.obj("enrollment_status")
    val hasModernEnrollmentState = enrollmentStatusObj != null ||
        data.optCleanStr("enrollment_state") != null ||
        data.fields.containsKey("is_enrolled_current_term")
    val enrollmentStatus = if (hasModernEnrollmentState) {
        parseStudentEnrollmentStatus(
            statusObj = enrollmentStatusObj,
            fallbackState = data.optCleanStr("enrollment_state"),
            fallbackEnrolled = data.bool("is_enrolled_current_term", courses.isNotEmpty()),
        )
    } else {
        StudentEnrollmentStatus(
            state = StudentEnrollmentState.Enrolled,
            isEnrolledCurrentTerm = true,
            digitalIdValid = true,
            digitalIdBadge = "Enrolled",
        )
    }
    val isEnrolledCurrentTerm = if (hasModernEnrollmentState) {
        data.bool("is_enrolled_current_term", enrollmentStatus.isEnrolledCurrentTerm)
    } else {
        true
    }
    val previousTermLabel = data.optCleanStr("previous_term_label")
        ?: enrollmentStatus.lastCompletedTerm?.termLabel
    val termGwaIsHistorical = data.bool("term_gwa_is_historical", false)
    val alumniProfile = parseStudentAlumniProfile(data.obj("alumni"))
        ?: enrollmentStatus.alumniProfile
    val campusEvents = parseCampusEventsList(data.arr("events"))
    val gradingPolicy = parseGradingPolicyFromObj(data.obj("grading_policy"))
    val dueSoon = data.arr("due_soon").filterIsInstance<KoJson.Obj>().mapNotNull(::parseStudentDueSoonItem)

    val todayFromDevice = when (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)) {
        java.util.Calendar.MONDAY -> ClassDay.Mon
        java.util.Calendar.TUESDAY -> ClassDay.Tue
        java.util.Calendar.WEDNESDAY -> ClassDay.Wed
        java.util.Calendar.THURSDAY -> ClassDay.Thu
        java.util.Calendar.FRIDAY -> ClassDay.Fri
        java.util.Calendar.SATURDAY -> ClassDay.Sat
        java.util.Calendar.SUNDAY -> ClassDay.Sun
        else -> ClassDay.Mon
    }

    return StudentPortalData(
        term = data.str("term")?.trim()?.ifEmpty { "Current Semester" } ?: "Current Semester",
        program = student?.str("program")?.trim()?.ifEmpty { "Enrolled Program" } ?: "Enrolled Program",
        yearLevel = student?.str("year_level")?.trim()?.ifEmpty { "Student" } ?: "Student",
        section = student?.str("section")?.trim()?.ifEmpty { if (isEnrolledCurrentTerm) "Section A" else "Not Enrolled" }
            ?: if (isEnrolledCurrentTerm) "Section A" else "Not Enrolled",
        today = todayFromDevice,
        courses = courses,
        tuitionTotal = finance?.double("tuition_total", 0.0) ?: 0.0,
        tuitionPaid = finance?.double("tuition_paid", 0.0) ?: 0.0,
        tuitionBalance = finance?.str("tuition_balance")?.trim()?.ifEmpty { formatCurrency(0.0, financeCurrency) }
            ?: formatCurrency(0.0, financeCurrency),
        tuitionDue = finance?.str("tuition_due")?.trim()?.ifEmpty { "Up to date" } ?: "Up to date",
        fees = fees,
        payments = payments,
        announcements = announcements,
        termWeek = data.int("term_week", 12),
        termWeeks = data.int("term_weeks", 18),
        schoolYear = data.optCleanStr("school_year").orEmpty(),
        semester = data.int("semester", 1).coerceAtLeast(1),
        termStartDate = data.optCleanStr("term_start_date"),
        termEndDate = data.optCleanStr("term_end_date"),
        monthLabel = data.str("month_label")?.trim()?.ifEmpty { "October" } ?: "October",
        termShort = data.str("term_short")?.trim()?.ifEmpty { "Current semester" } ?: "Current semester",
        dayDates = if (parsedDayDates.isNotEmpty()) parsedDayDates else StudentPortalData(
            term = "", program = "", yearLevel = "", section = "", today = ClassDay.Mon,
            courses = emptyList(), tuitionTotal = 0.0, tuitionPaid = 0.0,
            tuitionBalance = "", tuitionDue = "", fees = emptyList(), payments = emptyList(),
            announcements = emptyList(),
        ).dayDates,
        holdNote = holdNote,
        activeHolds = activeHolds,
        checklist = checklist,
        billingTerms = billingTerms,
        serverTermGwa = serverTermGwa,
        serverTermGradedUnits = serverTermGradedUnits,
        financeEnabled = financeEnabled,
        currencySymbol = financeCurrency,
        creditAmount = (finance?.double("credit_amount", 0.0) ?: 0.0).coerceAtLeast(0.0),
        creditFormatted = finance?.optCleanStr("credit"),
        downpayment = (finance?.double("downpayment", 0.0) ?: 0.0).coerceAtLeast(0.0),
        needsFinanceReview = finance?.bool("needs_finance_review", false) ?: false,
        gradeClearanceCleared = topGradeClearance?.let { it.bool("cleared", false) },
        gradeClearanceRemarks = topGradeClearance?.optCleanStr("remarks"),
        discountPercent = (finance?.int("discount_percent", 0) ?: 0).coerceIn(0, 100),
        discountAmount = (finance?.double("discount_amount", 0.0) ?: 0.0).coerceAtLeast(0.0),
        discountName = finance?.optCleanStr("discount_name"),
        assessmentAdjustment = finance?.double("assessment_adjustment", 0.0) ?: 0.0,
        adjustmentNote = finance?.optCleanStr("adjustment_note"),
        enrollmentId = finance?.optLong("enrollment_id"),
        hasAssessmentPdf = finance?.bool("has_assessment_pdf", false) ?: false,
        isEnrolledCurrentTerm = isEnrolledCurrentTerm,
        enrollmentStatus = enrollmentStatus,
        alumni = alumniProfile,
        events = campusEvents,
        previousTermLabel = previousTermLabel,
        previousTermCourses = previousTermCourses,
        termGwaIsHistorical = termGwaIsHistorical,
        avatarUrl = student?.optCleanStr("avatar_url"),
        gradingPolicy = gradingPolicy,
        dueSoon = dueSoon,
    )
}

internal fun parseStudentEnrollmentStatus(
    statusObj: KoJson.Obj?,
    fallbackState: String? = null,
    fallbackEnrolled: Boolean = true,
): StudentEnrollmentStatus {
    if (statusObj == null) {
        val state = StudentEnrollmentState.fromKey(fallbackState ?: if (fallbackEnrolled) "enrolled" else "eligible")
        return StudentEnrollmentStatus(
            state = state,
            isEnrolledCurrentTerm = fallbackEnrolled || state == StudentEnrollmentState.Enrolled,
            digitalIdValid = fallbackEnrolled || state == StudentEnrollmentState.Enrolled,
            digitalIdBadge = if (fallbackEnrolled) "Enrolled" else "Not Enrolled (Current Term)",
        )
    }

    fun KoJson.Obj.cleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val state = StudentEnrollmentState.fromKey(statusObj.cleanStr("state") ?: fallbackState)
    val isEnrolled = statusObj.bool("is_enrolled_current_term", state == StudentEnrollmentState.Enrolled)

    val journeyObj = statusObj.obj("journey")
    val journey = journeyObj?.let { j ->
        val steps = j.arr("steps").filterIsInstance<KoJson.Obj>().map { s ->
            StudentEnrollmentStep(
                key = s.cleanStr("key") ?: "",
                label = s.cleanStr("label") ?: "",
                completed = s.bool("completed", false),
                current = s.bool("current", false),
            )
        }
        StudentEnrollmentJourney(
            enrollmentId = j.cleanStr("enrollment_id")?.toLongOrNull() ?: j.int("enrollment_id", 0).toLong(),
            status = j.cleanStr("status") ?: "Pending",
            statusLabel = j.cleanStr("status_label") ?: "Enrollment in progress",
            currentStep = j.int("current_step", 2).coerceIn(1, 4),
            totalSteps = j.int("total_steps", 4).coerceAtLeast(1),
            subjectsCount = j.int("subjects_count", 0).coerceAtLeast(0),
            downpaymentRequired = j.double("downpayment_required", 0.0).coerceAtLeast(0.0),
            downpaymentPaid = j.double("downpayment_paid", 0.0).coerceAtLeast(0.0),
            downpaymentRemaining = j.double("downpayment_remaining", 0.0).coerceAtLeast(0.0),
            downpaymentFormatted = j.cleanStr("downpayment_formatted"),
            submittedAt = j.cleanStr("submitted_at"),
            submittedLabel = j.cleanStr("submitted_label") ?: "Recently",
            steps = steps,
        )
    }

    val periodObj = statusObj.obj("period")
    val period = if (periodObj != null) {
        StudentEnrollmentPeriod(
            configured = periodObj.bool("configured", false),
            isOpen = periodObj.bool("is_open", true),
            onlineEnrollmentEnabled = periodObj.bool("online_enrollment_enabled", false),
            phase = periodObj.cleanStr("phase") ?: "regular",
            phaseLabel = periodObj.cleanStr("phase_label") ?: "Registration",
            isLate = periodObj.bool("is_late", false),
            opensAt = periodObj.cleanStr("opens_at"),
            closesAt = periodObj.cleanStr("closes_at"),
            daysRemaining = periodObj.cleanStr("days_remaining")?.toIntOrNull(),
            summaryText = periodObj.cleanStr("summary_text").orEmpty(),
            webEnrollmentUrl = periodObj.cleanStr("web_enrollment_url"),
        )
    } else {
        StudentEnrollmentPeriod()
    }

    val blockers = statusObj.arr("blockers").filterIsInstance<KoJson.Obj>().map { b ->
        StudentEnrollmentBlocker(
            type = b.cleanStr("type") ?: "hold",
            office = b.cleanStr("office") ?: "registrar",
            title = b.cleanStr("title") ?: "Account Hold",
            detail = b.cleanStr("detail").orEmpty(),
            actionTarget = b.cleanStr("action_target") ?: "help",
            actionLabel = b.cleanStr("action_label") ?: "View",
            blocking = b.bool("blocking", false),
            amount = b.cleanStr("amount")?.toDoubleOrNull(),
        )
    }

    val lastTermObj = statusObj.obj("last_completed_term")
    val lastCompletedTerm = lastTermObj?.let { lt ->
        StudentLastTermSummary(
            schoolYear = lt.cleanStr("school_year").orEmpty(),
            semester = lt.int("semester", 1),
            termShort = lt.cleanStr("term_short") ?: "Previous Term",
            termLabel = lt.cleanStr("term_label") ?: "Previous Term",
            subjectsCount = lt.int("subjects_count", 0).coerceAtLeast(0),
            units = lt.int("units", 0).coerceAtLeast(0),
            termGwa = lt.cleanStr("term_gwa"),
            gradedUnits = lt.int("graded_units", 0).coerceAtLeast(0),
        )
    }

    val alumniObj = statusObj.obj("alumni")
    val alumniProfile = parseStudentAlumniProfile(alumniObj)

    return StudentEnrollmentStatus(
        state = state,
        isEnrolledCurrentTerm = isEnrolled,
        hasPastHistory = statusObj.bool("has_past_history", false),
        canSelfEnroll = statusObj.bool("can_self_enroll", false),
        studentStatus = statusObj.cleanStr("student_status") ?: "enrolled",
        studentStatusLabel = statusObj.cleanStr("student_status_label") ?: "Enrolled",
        headline = statusObj.cleanStr("headline").orEmpty(),
        message = statusObj.cleanStr("message").orEmpty(),
        journey = journey,
        period = period,
        blockers = blockers,
        lastCompletedTerm = lastCompletedTerm,
        alumniProfile = alumniProfile,
        digitalIdValid = statusObj.bool("digital_id_valid", isEnrolled),
        digitalIdBadge = statusObj.cleanStr("digital_id_badge")
            ?: if (isEnrolled) "Enrolled" else "Not Enrolled (Current Term)",
    )
}

internal fun parseStudentAlumniProfile(obj: KoJson.Obj?): StudentAlumniProfile? {
    if (obj == null) return null
    fun KoJson.Obj.cleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val yearGrad = obj.cleanStr("year_graduated")?.toIntOrNull()
        ?: obj.int("year_graduated", -1).takeIf { it > 1900 }
    val gradSem = obj.cleanStr("graduation_semester")?.toIntOrNull()
        ?: obj.int("graduation_semester", -1).takeIf { it > 0 }
    val unpaidBalance = obj.double("unpaid_balance", 0.0).coerceAtLeast(0.0)

    return StudentAlumniProfile(
        yearGraduated = yearGrad,
        graduationSchoolYear = obj.cleanStr("graduation_school_year"),
        graduationSemester = gradSem,
        graduationTermLabel = obj.cleanStr("graduation_term_label"),
        employmentStatus = obj.cleanStr("employment_status"),
        employmentStatusLabel = obj.cleanStr("employment_status_label"),
        employerName = obj.cleanStr("employer_name"),
        employmentDate = obj.cleanStr("employment_date"),
        employedByInstitution = obj.bool("employed_by_institution", false),
        clearanceStatus = obj.cleanStr("clearance_status"),
        unpaidBalance = unpaidBalance,
        unpaidBalanceFormatted = obj.cleanStr("unpaid_balance_formatted"),
        hasUnpaidBalance = obj.bool("has_unpaid_balance", unpaidBalance > 0.01),
        hasActiveHolds = obj.bool("has_active_holds", false),
        careerProfileComplete = obj.bool("career_profile_complete", false),
    )
}

internal fun parseCampusEventsList(items: List<KoJson>): List<CampusEventItem> {
    fun KoJson.Obj.cleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    return items.filterIsInstance<KoJson.Obj>().mapNotNull { e ->
        val id = e.cleanStr("id")?.toLongOrNull() ?: e.int("id", 0).toLong()
        val title = e.cleanStr("title") ?: return@mapNotNull null
        if (id <= 0L) return@mapNotNull null
        val rsvpStatus = e.cleanStr("rsvp_status")
        val maxAtt = e.cleanStr("max_attendees")?.toIntOrNull()
            ?: e.int("max_attendees", -1).takeIf { it > 0 }
        CampusEventItem(
            id = id,
            title = title,
            description = e.cleanStr("description").orEmpty(),
            category = e.cleanStr("category") ?: "Campus Event",
            location = e.cleanStr("location") ?: "Campus Grounds",
            dateLabel = e.cleanStr("date_label") ?: "Upcoming",
            timeLabel = e.cleanStr("time_label").orEmpty(),
            requiresRsvp = e.bool("requires_rsvp", false),
            rsvpStatus = rsvpStatus,
            isAttending = e.bool("is_attending", rsvpStatus == "attending"),
            attendeesCount = e.int("attendees_count", 0).coerceAtLeast(0),
            maxAttendees = maxAtt,
        )
    }
}

private fun parseStudentChecklist(obj: KoJson.Obj?): StudentChecklistData {
    if (obj == null) return StudentChecklistData()

    val gradingObj = obj.obj("grading")
    val grading = if (gradingObj != null) {
        ChecklistGradingMeta(
            direction = gradingObj.str("direction")?.trim()?.ifEmpty { "higher_is_better" } ?: "higher_is_better",
            decimalPlaces = gradingObj.int("decimal_places", 2),
            numericMin = gradingObj.double("numeric_min", 0.0),
            numericMax = gradingObj.double("numeric_max", 100.0),
            scaleLabel = gradingObj.str("scale_label")?.trim()?.ifEmpty { "0–100" } ?: "0–100",
        )
    } else {
        ChecklistGradingMeta()
    }

    val summaryObj = obj.obj("summary")
    val summary = if (summaryObj != null) {
        ChecklistSummary(
            overallGwa = summaryObj.str("overall_gwa")?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) },
            totalUnits = summaryObj.int("total_units", 0),
            completedUnits = summaryObj.int("completed_units", 0),
            inProgressUnits = summaryObj.int("in_progress_units", 0),
            failedUnits = summaryObj.int("failed_units", 0),
            remainingUnits = summaryObj.int("remaining_units", 0),
            progressPercentage = summaryObj.double("progress_percentage", 0.0),
            totalSubjects = summaryObj.int("total_subjects", 0),
            completedSubjects = summaryObj.int("completed_subjects", 0),
            inProgressSubjects = summaryObj.int("in_progress_subjects", 0),
            failedSubjects = summaryObj.int("failed_subjects", 0),
            droppedSubjects = summaryObj.int("dropped_subjects", 0),
            notCompletedSubjects = summaryObj.int("not_completed_subjects", 0),
            gradedSubjects = summaryObj.int("graded_subjects", 0),
            gradedUnits = summaryObj.int("graded_units", 0),
        )
    } else {
        ChecklistSummary()
    }

    fun KoJson.Obj.optCleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val years = obj.arr("years").filterIsInstance<KoJson.Obj>().map { y ->
        val yearInt = y.int("year", 1)
        val semesters = y.arr("semesters").filterIsInstance<KoJson.Obj>().map { sem ->
            val semInt = sem.int("semester", 1)
            val subjects = sem.arr("subjects").filterIsInstance<KoJson.Obj>().map { s ->
                val history = s.arr("history").filterIsInstance<KoJson.Obj>().map { h ->
                    val statusKey = h.optCleanStr("status_key") ?: h.optCleanStr("status")
                    val semTaken = h.int("semester", -1).takeIf { it > 0 }
                    ChecklistAttempt(
                        takeNumber = h.int("take_number", 1),
                        isPrimary = h.bool("is_primary", false),
                        grade = h.optCleanStr("grade"),
                        equivalentGrade = h.optCleanStr("equivalent_grade"),
                        status = ChecklistSubjectStatus.fromKey(statusKey),
                        classification = h.optCleanStr("classification") ?: "internal",
                        remarks = h.optCleanStr("remarks"),
                        schoolYear = h.optCleanStr("school_year"),
                        semester = semTaken,
                        schoolName = h.optCleanStr("school_name"),
                    )
                }
                val statusKey = s.optCleanStr("status_key") ?: s.optCleanStr("status")
                val semTaken = s.int("semester_taken", -1).takeIf { it > 0 }
                ChecklistSubject(
                    id = s.int("id", 0),
                    code = s.optCleanStr("code") ?: "SUBJ",
                    title = s.optCleanStr("title") ?: "Curriculum Subject",
                    units = s.int("units", 0),
                    classification = s.optCleanStr("classification") ?: "internal",
                    status = ChecklistSubjectStatus.fromKey(statusKey),
                    grade = s.optCleanStr("grade"),
                    equivalentGrade = s.optCleanStr("equivalent_grade"),
                    remarks = s.optCleanStr("remarks"),
                    schoolYear = s.optCleanStr("school_year"),
                    semesterTaken = semTaken,
                    schoolName = s.optCleanStr("school_name"),
                    externalSubjectCode = s.optCleanStr("external_subject_code"),
                    externalSubjectTitle = s.optCleanStr("external_subject_title"),
                    retakeCount = s.int("retake_count", maxOf(0, history.size - 1)),
                    history = history,
                )
            }
            ChecklistSemesterGroup(
                semester = semInt,
                label = sem.optCleanStr("label") ?: when (semInt) {
                    1 -> "1st Semester"
                    2 -> "2nd Semester"
                    3 -> "Summer"
                    else -> "Semester $semInt"
                },
                gwa = sem.optCleanStr("gwa"),
                gradedSubjects = sem.int("graded_subjects", 0),
                totalSubjects = sem.int("total_subjects", subjects.size),
                gradedUnits = sem.int("graded_units", 0),
                totalUnits = sem.int("total_units", subjects.sumOf { it.units }),
                subjects = subjects,
            )
        }
        ChecklistYearGroup(
            year = yearInt,
            label = y.optCleanStr("label") ?: when (yearInt) {
                1 -> "1st Year"
                2 -> "2nd Year"
                3 -> "3rd Year"
                4 -> "4th Year"
                11 -> "Grade 11"
                12 -> "Grade 12"
                else -> "${yearInt}th Year"
            },
            gwa = y.optCleanStr("gwa"),
            completedSubjects = y.int("completed_subjects", 0),
            totalSubjects = y.int("total_subjects", semesters.sumOf { it.subjects.size }),
            completedUnits = y.int("completed_units", 0),
            totalUnits = y.int("total_units", semesters.sumOf { it.totalUnits }),
            semesters = semesters,
        )
    }

    return StudentChecklistData(
        grading = grading,
        summary = summary,
        years = years,
    )
}

actual fun parseCachedFacultyPortal(json: String?): FacultyPortalData? {
    val clean = json?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val root = parseKoJson(clean) as? KoJson.Obj ?: return null
    val rawClasses = root.arr("classes").filterIsInstance<KoJson.Obj>()

    val sections = rawClasses.map { c ->
        val classId = c.koLong("id")
        val isShs = c.bool("is_shs", false) ||
            c.koCleanStr("classification").equals("shs", ignoreCase = true)
        val gradingPolicy = parseGradingPolicyFromObj(c.obj("grading_policy"))
        val autoAverage = c.bool("auto_average", true)
        val gradesFinObj = c.obj("grades_finalized")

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
            val enrollmentId = st.koLong("enrollment_id") ?: gradesObj?.koLong("enrollment_id")
            val isFinalized = gradesObj?.bool("is_finalized", false) == true
            val isVerified = gradesObj?.bool("is_verified", false) == true
            val gradeSymbol = gradesObj?.koCleanStr("symbol") ?: gradesObj?.koCleanStr("grade_symbol")
            val gradeOutcome = gradesObj?.koCleanStr("outcome") ?: gradesObj?.koCleanStr("grade_outcome")
            val gradeQualityPoints = gradesObj?.koDouble("quality_points") ?: gradesObj?.koDouble("grade_quality_points")
            val remarks = gradesObj?.koCleanStr("remarks")

            val prelimGrade = gradesObj?.koDouble("prelim") ?: gradesObj?.koDouble("prelim_grade")
            val midtermGrade = gradesObj?.koDouble("midterm") ?: gradesObj?.koDouble("midterm_grade")
            val finalsGrade = gradesObj?.koDouble("finals")
                ?: gradesObj?.koDouble("final")
                ?: gradesObj?.koDouble("finals_grade")
            val totalAverage = gradesObj?.koDouble("total_average") ?: gradesObj?.koDouble("average")

            val components = linkedMapOf<String, Double?>()
            gradesObj?.obj("components")?.fields?.forEach { (k, v) ->
                components[k] = when (v) {
                    is KoJson.Num -> v.toDoubleOrNull()
                    is KoJson.Str -> v.value.trim().toDoubleOrNull()
                    else -> null
                }
            }
            if (components.isEmpty()) {
                prelimGrade?.let { components["prelim"] = it }
                midtermGrade?.let { components["midterm"] = it }
                finalsGrade?.let { components["final"] = it }
            }

            val rawAvgStr = gradesObj?.let { optRawGradeString(it, "total_average") }
                ?: gradesObj?.let { optRawGradeString(it, "finals") }
                ?: gradesObj?.let { optRawGradeString(it, "final") }
                ?: gradesObj?.let { optRawGradeString(it, "midterm") }
                ?: gradesObj?.let { optRawGradeString(it, "prelim") }
            val displayRating = if (gradingPolicy?.isSymbolScale == true) {
                gradeSymbol ?: rawAvgStr ?: "—"
            } else {
                rawAvgStr ?: gradeSymbol ?: "—"
            }

            val avgDouble = totalAverage ?: rawAvgStr?.toDoubleOrNull()
            if (avgDouble != null) {
                gradeSum += avgDouble
                numericCount++
            }
            if (isFinalized || rawAvgStr != null || gradeSymbol != null) {
                gradedCount++
            }

            val attObj = st.obj("attendance")
            val rawAttPct = (st["attendance_percent"] as? KoJson.Num)?.toIntOrNull()
                ?: (attObj?.get("percent") as? KoJson.Num)?.toIntOrNull()
            val attRecordedTotal = attObj?.int("total_recorded", 0) ?: 0
            val attendanceRecorded = rawAttPct != null || attRecordedTotal > 0
            val attendancePercent = rawAttPct ?: 100
            val absencesCount = attObj?.int("absent", 0) ?: 0
            val latesCount = attObj?.int("late", 0) ?: 0
            val serverAtRisk = st.bool("at_risk", false)
            val atRiskSignals = st.arr("at_risk_signals").mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }

            val standing = when {
                serverAtRisk -> RosterStanding.AtRisk
                gradingPolicy != null -> {
                    val policyStanding = gradingPolicy.evaluateStanding(displayRating)
                    val progress = gradingPolicy.normalizedProgress(displayRating)
                    when {
                        gradeOutcome.equals("fail", ignoreCase = true) ||
                            policyStanding == "Academic watch" -> RosterStanding.AtRisk
                        policyStanding == "In progress" -> RosterStanding.Good
                        progress != null && progress < 0.55f -> RosterStanding.Watch
                        else -> RosterStanding.Good
                    }
                }
                else -> when {
                    avgDouble != null && avgDouble > 3.0 -> RosterStanding.AtRisk
                    avgDouble != null && avgDouble > 2.25 -> RosterStanding.Watch
                    else -> RosterStanding.Good
                }
            }
            if (standing == RosterStanding.AtRisk) atRiskCount++

            RosterStudent(
                name = st.str("full_name")?.trim()?.ifEmpty { "Enrolled Student" } ?: "Enrolled Student",
                id = st.str("student_id")?.trim()?.ifEmpty { "STU-${idx + 1}" } ?: "STU-${idx + 1}",
                rating = displayRating,
                attendancePercent = attendancePercent,
                standing = standing,
                enrollmentId = enrollmentId,
                isFinalized = isFinalized,
                isVerified = isVerified,
                gradeSymbol = gradeSymbol,
                gradeOutcome = gradeOutcome,
                gradeQualityPoints = gradeQualityPoints,
                components = components,
                prelimGrade = prelimGrade,
                midtermGrade = midtermGrade,
                finalsGrade = finalsGrade,
                totalAverage = totalAverage,
                remarks = remarks,
                attendanceRecorded = attendanceRecorded,
                absences = absencesCount,
                lates = latesCount,
                atRiskSignals = atRiskSignals,
            )
        }

        val enrolled = maxOf(c.int("enrolled_count", roster.size), roster.size)
        val averageStr = if (numericCount > 0) {
            formatDecimalPlaces(gradeSum / numericCount, gradingPolicy?.decimalPlaces ?: 2)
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
            classId = classId,
            isShs = isShs,
            gradingPolicy = gradingPolicy,
            autoAverage = autoAverage,
            gradesFinalizedTotal = gradesFinObj?.int("total", enrolled) ?: enrolled,
            gradesFinalizedCount = gradesFinObj?.int("finalized", roster.count { it.isFinalized }) ?: roster.count { it.isFinalized },
            allGradesFinalized = gradesFinObj?.bool("all_finalized", false) ?: (roster.isNotEmpty() && roster.all { it.isFinalized }),
            anyGradesFinalized = gradesFinObj?.bool("any_finalized", false) ?: roster.any { it.isFinalized },
        )
    }

    val parsedQueue = root.arr("grading_queue").filterIsInstance<KoJson.Obj>().map { g ->
        val rawStatus = g.str("status")?.trim()?.lowercase().orEmpty()
        val status = when (rawStatus) {
            "returned", "graded" -> GradingStatus.Returned
            "draft" -> GradingStatus.Draft
            else -> GradingStatus.Awaiting
        }
        val attachCount = g.int("attachments_count", 0)
        val attachLabel = when {
            attachCount == 1 -> "1 attachment"
            attachCount > 1 -> "$attachCount attachments"
            else -> "Online text submission"
        }
        GradingItem(
            sectionCode = g.str("section_code")?.trim().orEmpty(),
            activity = g.str("activity")?.trim()?.ifEmpty { "Classwork" } ?: "Classwork",
            student = g.str("student_name")?.trim()?.ifEmpty { "Student" } ?: "Student",
            submitted = g.str("submitted_at")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
            status = status,
            attachment = attachLabel,
            note = g.str("feedback")?.trim()?.takeIf { it.isNotEmpty() }
                ?: g.str("content_preview")?.trim().orEmpty(),
            classId = g.koLong("class_id"),
            postId = g.koLong("post_id"),
            submissionId = g.koLong("submission_id"),
            studentDbId = g.koLong("student_id"),
            totalPoints = g.koDouble("total_points"),
            points = g.koDouble("points"),
            isExcused = g.bool("is_excused", false),
            isLate = g.bool("is_late", false),
        )
    }

    val parsedMessages = root.arr("messages").filterIsInstance<KoJson.Obj>().map { m ->
        val preview = m.str("preview")?.trim().orEmpty()
        FacultyMessage(
            from = m.str("sender")?.trim()?.ifEmpty { "Campus Notice" } ?: "Campus Notice",
            fromRole = m.str("role")?.trim()?.ifEmpty { "Notice" } ?: "Notice",
            subject = m.str("subject")?.trim()?.ifEmpty { "Update" } ?: "Update",
            preview = preview,
            body = m.str("body")?.trim()?.ifEmpty { preview } ?: preview,
            sent = m.str("timestamp")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
            unread = m.bool("unread", false),
            classId = m.koLong("class_id"),
            postId = m.koLong("post_id"),
            notificationId = m.str("notification_id")?.trim()?.takeIf { it.isNotEmpty() },
        )
    }

    val parsedDeadlines = root.arr("deadlines").filterIsInstance<KoJson.Obj>().map { d ->
        FacultyDeadline(
            label = d.str("label")?.trim()?.ifEmpty { "Deadline" } ?: "Deadline",
            due = d.str("due_label")?.trim()?.ifEmpty { d.str("date")?.trim().orEmpty() } ?: "TBA",
            urgent = d.bool("urgent", false),
        )
    }

    val resolvedToday = root.str("today")?.trim()?.takeIf { it.isNotEmpty() }?.let(::parseClassDay)
        ?: currentDeviceClassDay()

    return FacultyPortalData(
        term = root.str("term")?.trim()?.ifEmpty { "Current Semester" } ?: "Current Semester",
        department = root.str("department")?.trim()?.ifEmpty { "Academic Department" } ?: "Academic Department",
        today = resolvedToday,
        sections = sections,
        gradingQueue = parsedQueue,
        messages = parsedMessages,
        deadlines = parsedDeadlines,
        gradingDeadlineNotice = root.str("grading_deadline_notice")?.trim()?.takeIf { it.isNotEmpty() },
    )
}

private fun currentDeviceClassDay(): ClassDay = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.MONDAY -> ClassDay.Mon
    Calendar.TUESDAY -> ClassDay.Tue
    Calendar.WEDNESDAY -> ClassDay.Wed
    Calendar.THURSDAY -> ClassDay.Thu
    Calendar.FRIDAY -> ClassDay.Fri
    Calendar.SATURDAY -> ClassDay.Sat
    Calendar.SUNDAY -> ClassDay.Sun
    else -> ClassDay.Mon
}

private fun filterCurrentTermFacultyClasses(rawClasses: List<KoJson.Obj>): List<KoJson.Obj> {
    if (rawClasses.size <= 1) return rawClasses
    // Prefer explicitly flagged current-term classes if the server provides `is_current_term` / `is_current`.
    val flagged = rawClasses.filter { it.bool("is_current_term", false) || it.bool("is_current", false) }
    if (flagged.isNotEmpty()) return flagged

    fun termSortKey(obj: KoJson.Obj): Pair<Int, Int> {
        val sy = obj.str("school_year")?.trim().orEmpty()
        val startYear = Regex("(\\d{4})").find(sy)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val sem = obj.int("semester", 0)
        return startYear to sem
    }

    val latestKey = rawClasses
        .map(::termSortKey)
        .filter { it.first > 0 || it.second > 0 }
        .maxWithOrNull(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
        ?: return rawClasses

    val filtered = rawClasses.filter { termSortKey(it) == latestKey }
    return filtered.ifEmpty { rawClasses }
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
    "sun" -> ClassDay.Sun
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

private fun optRawGradeString(obj: KoJson.Obj, key: String): String? =
    obj.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

internal fun extractApiErrorMessage(body: String): String? {
    if (body.isBlank()) return null
    val parsed = parseServerErrorBody(body)
    return when {
        parsed.validationErrors.isNotEmpty() -> parsed.validationErrors.first()
        parsed.isGenericMessage && !parsed.secondaryDetail.isNullOrBlank() -> parsed.secondaryDetail
        parsed.isGenericMessage && !parsed.serverException.isNullOrBlank() ->
            "${parsed.primaryMessage ?: "Server error"} — ${parsed.serverException}"
        !parsed.primaryMessage.isNullOrBlank() -> parsed.primaryMessage
        !parsed.secondaryDetail.isNullOrBlank() -> parsed.secondaryDetail
        else -> null
    }
}

internal fun extractApiSuccessMessage(body: String): String? {
    if (body.isBlank()) return null
    val obj = parseKoJson(body) as? KoJson.Obj ?: return null
    return obj.str("message")?.trim()?.takeIf { it.isNotEmpty() }
}

@Volatile
private var koClientAppVersion: String = CURRENT_MOBILE_VERSION

@Volatile
private var koClientAppVariant: String = "official"

internal fun currentKoClientAppVersion(): String = koClientAppVersion

internal fun currentKoClientAppVariant(): String = koClientAppVariant

actual fun configureKoClientIdentity(appVersion: String, isWhitelabel: Boolean) {
    koClientAppVersion = appVersion.trim().trimStart('v', 'V').ifEmpty { CURRENT_MOBILE_VERSION }
    koClientAppVariant = if (isWhitelabel) "whitelabel" else "official"
}

actual suspend fun sendPresenceHeartbeat(serverUrl: String, token: String) {
    withContext(Dispatchers.IO) {
        val cleanBase = serverUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty() || token.isBlank()) return@withContext
        executeApiRequest(
            endpoint = "$cleanBase/api/v1/auth/heartbeat",
            method = "POST",
            bearerToken = token,
            jsonBody = "{}",
        )
    }
}

actual suspend fun fetchAdminPresence(
    serverUrl: String,
    token: String,
): Result<AdminPresenceRefreshPayload> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || token.isBlank()) {
        return@withContext Result.failure(IllegalStateException("Not connected to a live server."))
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/presence",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to refresh active presence")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext Result.failure(IllegalStateException("Invalid presence response."))
    val data = root.obj("data") ?: root
    val parsed = parseAdminPresencePayload(data)
    Result.success(parsed)
}

internal fun parseAdminPresencePayload(data: KoJson.Obj): AdminPresenceRefreshPayload {
    val metricsObj = data.obj("server_metrics_presence")
    val fallbackMetrics = if (metricsObj != null) {
        AdminServerMetrics(
            onlineTotal = metricsObj.int("online_total", 0),
            onlineStudents = metricsObj.int("online_students", 0),
            onlineFaculty = metricsObj.int("online_faculty", 0),
            onlineAdmins = metricsObj.int("online_admins", 0),
            onlineWeb = metricsObj.int("online_web", 0),
            onlineMobile = metricsObj.int("online_mobile", 0),
            onlineBoth = metricsObj.int("online_both", 0),
        )
    } else {
        AdminServerMetrics()
    }
    return AdminPresenceRefreshPayload(
        livePresence = parseLivePresence(data.obj("live_presence"), fallbackMetrics = fallbackMetrics),
        platformUsage7d = parsePlatformUsage(data.obj("platform_usage"), defaultDays = 7),
        platformUsage30d = parsePlatformUsage(data.obj("platform_usage_30d"), defaultDays = 30),
    )
}

private fun parseVersionStats(items: List<KoJson>): List<AdminAppVersionStat> =
    items.filterIsInstance<KoJson.Obj>().mapNotNull { v ->
        val ver = v.str("version")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        AdminAppVersionStat(
            version = ver,
            users = v.int("users", 0),
            sharePercent = v.int("share_percent", 0),
            isLatest = v.bool("is_latest", false),
        )
    }

private fun parseLivePresence(
    obj: KoJson.Obj?,
    fallbackMetrics: AdminServerMetrics = AdminServerMetrics(),
): AdminLivePresence {
    if (obj == null) {
        return AdminLivePresence(
            onlineTotal = fallbackMetrics.onlineTotal,
            onlineWeb = fallbackMetrics.onlineWeb,
            onlineMobile = fallbackMetrics.onlineMobile,
            onlineWebOnly = (fallbackMetrics.onlineWeb - fallbackMetrics.onlineBoth).coerceAtLeast(0),
            onlineMobileOnly = (fallbackMetrics.onlineMobile - fallbackMetrics.onlineBoth).coerceAtLeast(0),
            onlineBoth = fallbackMetrics.onlineBoth,
            onlineStudents = fallbackMetrics.onlineStudents,
            onlineFaculty = fallbackMetrics.onlineFaculty,
            onlineAdmins = fallbackMetrics.onlineAdmins,
        )
    }
    val users = obj.arr("online_users").filterIsInstance<KoJson.Obj>().mapNotNull { u ->
        val id = u.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        AdminOnlineUserItem(
            id = id,
            name = u.str("name")?.trim()?.ifEmpty { "User" } ?: "User",
            email = u.str("email")?.trim().orEmpty(),
            role = u.str("role")?.trim().orEmpty(),
            roleLabel = u.str("role_label")?.trim()?.ifEmpty { "User" } ?: "User",
            onMobile = u.bool("on_mobile", false),
            onWeb = u.bool("on_web", false),
            mobilePlatform = u.str("mobile_platform")?.trim()?.lowercase().orEmpty(),
            activeMobileVersion = u.str("active_mobile_version")?.trim().orEmpty(),
            activeWebVersion = u.str("active_web_version")?.trim().orEmpty(),
            appVariant = u.str("app_variant")?.trim().orEmpty(),
            lastSeenAt = u.str("last_seen_at")?.trim().orEmpty(),
            lastSeenLabel = u.str("last_seen_label")?.trim()?.ifEmpty { "Active now" } ?: "Active now",
        )
    }
    return AdminLivePresence(
        windowMinutes = obj.int("window_minutes", 15),
        onlineTotal = obj.int("online_total", fallbackMetrics.onlineTotal),
        onlineWeb = obj.int("online_web", fallbackMetrics.onlineWeb),
        onlineMobile = obj.int("online_mobile", fallbackMetrics.onlineMobile),
        onlineWebOnly = obj.int("online_web_only", (fallbackMetrics.onlineWeb - fallbackMetrics.onlineBoth).coerceAtLeast(0)),
        onlineMobileOnly = obj.int("online_mobile_only", (fallbackMetrics.onlineMobile - fallbackMetrics.onlineBoth).coerceAtLeast(0)),
        onlineBoth = obj.int("online_both", fallbackMetrics.onlineBoth),
        onlineStudents = obj.int("online_students", fallbackMetrics.onlineStudents),
        onlineFaculty = obj.int("online_faculty", fallbackMetrics.onlineFaculty),
        onlineAdmins = obj.int("online_admins", fallbackMetrics.onlineAdmins),
        webCurrentVersion = obj.str("web_current_version")?.trim().orEmpty(),
        latestMobileVersion = obj.str("latest_mobile_version")?.trim().orEmpty(),
        onlineAppVersions = parseVersionStats(obj.arr("online_app_versions")),
        onlineWebVersions = parseVersionStats(obj.arr("online_web_versions")),
        onlineUsers = users,
        refreshedAt = obj.str("refreshed_at")?.trim().orEmpty(),
    )
}

private fun parsePlatformUsage(obj: KoJson.Obj?, defaultDays: Int): AdminPlatformUsage {
    if (obj == null) return AdminPlatformUsage(periodDays = defaultDays)
    val trend = obj.arr("daily_trend").filterIsInstance<KoJson.Obj>().map { pt ->
        AdminPlatformTrendPoint(
            label = pt.str("label")?.trim().orEmpty(),
            web = pt.int("web", 0),
            mobile = pt.int("mobile", 0),
        )
    }
    val versions = parseVersionStats(obj.arr("app_versions"))
    val webVersions = parseVersionStats(obj.arr("web_versions"))
    return AdminPlatformUsage(
        periodDays = obj.int("period_days", defaultDays),
        webUsers = obj.int("web_users", 0),
        mobileUsers = obj.int("mobile_users", 0),
        bothUsers = obj.int("both_users", 0),
        totalActiveUsers = obj.int("total_active_users", 0),
        webSharePercent = obj.int("web_share_percent", 0),
        mobileSharePercent = obj.int("mobile_share_percent", 0),
        popularPlatform = obj.str("popular_platform")?.trim()?.lowercase()?.ifEmpty { "tie" } ?: "tie",
        dailyTrend = trend,
        appVersions = versions,
        webVersions = webVersions,
    )
}

internal fun executeApiRequest(
    endpoint: String,
    method: String,
    bearerToken: String? = null,
    jsonBody: String? = null,
    ifNoneMatch: String? = null,
    connectTimeoutMs: Int = 10_000,
    readTimeoutMs: Int = 20_000,
    extraHeaders: Map<String, String> = emptyMap(),
): ApiHttpResponse {
    if (!isSecureOrLocalUrl(endpoint)) {
        return ApiHttpResponse(
            code = -1,
            error = "Blocked insecure HTTP request to non-local host. HTTPS is required.",
            method = method,
            endpoint = endpoint,
            exceptionClass = "SecurityException",
            readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
        )
    }
    // Retry safe GET requests once when Android's keep-alive pool hits a stale closed socket (EOFException).
    val isGet = method.equals("GET", ignoreCase = true)
    val maxAttempts = if (isGet) 2 else 1
    var lastResponse: ApiHttpResponse? = null

    fun effectivePort(u: URL): Int = if (u.port != -1) u.port else u.defaultPort

    for (attempt in 1..maxAttempts) {
        val startedAt = System.currentTimeMillis()
        val timestamp = currentTimestampLabel()
        var conn: HttpURLConnection? = null
        var completedCleanly = false
        try {
            val originUrl = URL(endpoint)
            var currentUrl = originUrl
            var sendAuth = !bearerToken.isNullOrBlank()
            var sendExtraHeaders = extraHeaders.isNotEmpty()
            var code = -1

            // Controlled redirect loop: never auto-follow via HttpURLConnection.
            // Mutations never follow redirects; GET follows at most 3 same-origin hops and strips
            // Authorization whenever leaving /api/ (e.g., expired-session redirect to /login).
            for (hop in 0..3) {
                conn?.disconnect()
                val activeConn = (currentUrl.openConnection() as HttpURLConnection).apply {
                    try {
                        requestMethod = method
                    } catch (e: java.net.ProtocolException) {
                        if (method.equals("PATCH", ignoreCase = true)) {
                            requestMethod = "POST"
                            setRequestProperty("X-HTTP-Method-Override", "PATCH")
                        } else {
                            throw e
                        }
                    }
                    instanceFollowRedirects = false
                    connectTimeout = connectTimeoutMs
                    readTimeout = readTimeoutMs
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("X-Requested-With", "XMLHttpRequest")
                    setRequestProperty("User-Agent", "KoAkademyMobile/$koClientAppVersion")
                    setRequestProperty("X-KoAkademy-Client", "android")
                    setRequestProperty("X-KoAkademy-App-Version", koClientAppVersion)
                    setRequestProperty("X-KoAkademy-App-Variant", koClientAppVariant)
                    if (attempt > 1) {
                        setRequestProperty("Connection", "close")
                    }
                    if (sendAuth && !bearerToken.isNullOrBlank()) {
                        setRequestProperty("Authorization", "Bearer $bearerToken")
                    }
                    if (sendExtraHeaders && extraHeaders.isNotEmpty()) {
                        extraHeaders.forEach { (headerName, headerValue) ->
                            if (headerName.isNotBlank() && headerValue.isNotBlank()) {
                                setRequestProperty(headerName, headerValue)
                            }
                        }
                    }
                    if (hop == 0 && !ifNoneMatch.isNullOrBlank()) {
                        setRequestProperty("If-None-Match", ifNoneMatch)
                    }
                    if (hop == 0 && jsonBody != null) {
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
                    }
                }
                conn = activeConn
                code = activeConn.responseCode

                val isRedirect = code in 301..303 || code == 307 || code == 308
                if (!isRedirect || !isGet || hop == 3) break

                val loc = activeConn.getHeaderField("Location")?.trim()?.takeIf { it.isNotEmpty() } ?: break
                val nextUrl = URL(currentUrl, loc)
                val sameOrigin = nextUrl.protocol.equals(originUrl.protocol, ignoreCase = true) &&
                    nextUrl.host.equals(originUrl.host, ignoreCase = true) &&
                    effectivePort(nextUrl) == effectivePort(originUrl)
                if (!sameOrigin || !isSecureOrLocalUrl(nextUrl.toString())) {
                    // Refuse cross-origin or protocol-downgrading redirects so Bearer tokens can never leak.
                    break
                }
                // Strip Bearer token if redirected away from /api/ (e.g., to a web /login HTML page).
                if (!nextUrl.path.startsWith("/api/", ignoreCase = true)) {
                    sendAuth = false
                    sendExtraHeaders = false
                }
                currentUrl = nextUrl
            }

            val activeConn = conn ?: continue
            val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
            val etag = activeConn.getHeaderField("ETag")?.trim()?.takeIf { it.isNotEmpty() }
            val contentType = activeConn.contentType?.trim()?.takeIf { it.isNotEmpty() }
            val finalUrl = activeConn.url?.toString()?.takeIf { it.isNotBlank() }
            val httpReason = runCatching { activeConn.responseMessage }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            val requestId = listOf(
                "X-Request-Id",
                "X-Correlation-Id",
                "X-Trace-Id",
                "CF-Ray",
                "X-Amzn-RequestId",
            ).firstNotNullOfOrNull { header ->
                activeConn.getHeaderField(header)?.trim()?.takeIf { it.isNotEmpty() }
            }
            val retryAfter = activeConn.getHeaderField("Retry-After")?.trim()?.takeIf { it.isNotEmpty() }

            if (code == 304) {
                runCatching { activeConn.inputStream?.close() }
                completedCleanly = true
                return ApiHttpResponse(
                    code = 304,
                    etag = etag ?: ifNoneMatch,
                    method = method,
                    endpoint = endpoint,
                    finalUrl = finalUrl,
                    httpReason = httpReason,
                    contentType = contentType,
                    requestId = requestId,
                    durationMs = durationMs,
                    timestamp = timestamp,
                    readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
                )
            }
            val stream = if (code in 200..299) activeConn.inputStream else activeConn.errorStream
            val text = stream?.use { readBoundedUtf8(it) }.orEmpty()
            completedCleanly = true
            return ApiHttpResponse(
                code = code,
                body = text,
                etag = etag,
                method = method,
                endpoint = endpoint,
                finalUrl = finalUrl,
                httpReason = httpReason,
                contentType = contentType,
                requestId = requestId,
                retryAfter = retryAfter,
                durationMs = durationMs,
                timestamp = timestamp,
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            )
        } catch (e: EOFException) {
            val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
            lastResponse = ApiHttpResponse(
                code = -1,
                error = e.localizedMessage ?: "Unexpected end of stream",
                method = method,
                endpoint = endpoint,
                exceptionClass = e::class.java.simpleName,
                durationMs = durationMs,
                timestamp = timestamp,
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            )
            if (attempt < maxAttempts) {
                runCatching { Thread.sleep(250L) }
                continue
            }
            return lastResponse
        } catch (e: IOException) {
            val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
            return ApiHttpResponse(
                code = -1,
                error = e.localizedMessage ?: "Connection failed",
                method = method,
                endpoint = endpoint,
                exceptionClass = e::class.java.simpleName,
                durationMs = durationMs,
                timestamp = timestamp,
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            )
        } catch (e: Exception) {
            val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
            return ApiHttpResponse(
                code = -1,
                error = e.localizedMessage ?: "Request failed",
                method = method,
                endpoint = endpoint,
                exceptionClass = e::class.java.simpleName,
                durationMs = durationMs,
                timestamp = timestamp,
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            )
        } finally {
            if (!completedCleanly) {
                conn?.disconnect()
            }
        }
    }
    return lastResponse ?: ApiHttpResponse(code = -1, error = "Request failed", method = method, endpoint = endpoint)
}

internal data class MultipartFilePart(
    val fieldName: String,
    val fileName: String,
    val contentType: String,
    val bytes: ByteArray,
)

internal data class BinaryHttpResponse(
    val code: Int,
    val bytes: ByteArray = ByteArray(0),
    val contentType: String? = null,
    val fileName: String? = null,
    val documentNumber: String? = null,
    val errorResponse: ApiHttpResponse? = null,
)

internal fun executeMultipartApiRequest(
    endpoint: String,
    bearerToken: String,
    fields: Map<String, String> = emptyMap(),
    filePart: MultipartFilePart,
    connectTimeoutMs: Int = 15_000,
    readTimeoutMs: Int = 45_000,
): ApiHttpResponse = executeMultiFileMultipartApiRequest(
    endpoint = endpoint,
    bearerToken = bearerToken,
    fields = fields.entries.map { it.key to it.value },
    fileParts = listOf(filePart),
    connectTimeoutMs = connectTimeoutMs,
    readTimeoutMs = readTimeoutMs,
)

internal fun executeMultiFileMultipartApiRequest(
    endpoint: String,
    bearerToken: String,
    fields: List<Pair<String, String>> = emptyList(),
    fileParts: List<MultipartFilePart> = emptyList(),
    connectTimeoutMs: Int = 15_000,
    readTimeoutMs: Int = 45_000,
): ApiHttpResponse {
    if (!isSecureOrLocalUrl(endpoint)) {
        return ApiHttpResponse(
            code = -1,
            error = "Blocked insecure HTTP upload to non-local host. HTTPS is required.",
            method = "POST",
            endpoint = endpoint,
            exceptionClass = "SecurityException",
            readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
        )
    }
    val startedAt = System.currentTimeMillis()
    val timestamp = currentTimestampLabel()
    val boundary = "----KoAkademyUpload${System.currentTimeMillis()}${System.nanoTime()}"
    var conn: HttpURLConnection? = null
    var completedCleanly = false
    return try {
        conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            instanceFollowRedirects = false
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-Requested-With", "XMLHttpRequest")
            setRequestProperty("User-Agent", "KoAkademyMobile/$koClientAppVersion")
            setRequestProperty("X-KoAkademy-Client", "android")
            setRequestProperty("X-KoAkademy-App-Version", koClientAppVersion)
            setRequestProperty("X-KoAkademy-App-Variant", koClientAppVariant)
            setRequestProperty("Authorization", "Bearer $bearerToken")
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

            outputStream.use { out ->
                fields.forEach { (rawName, value) ->
                    val safeName = rawName.replace("\r", "").replace("\n", "").replace("\"", "")
                    val partHeader = buildString {
                        append("--").append(boundary).append("\r\n")
                        append("Content-Disposition: form-data; name=\"").append(safeName).append("\"\r\n")
                        append("Content-Type: text/plain; charset=UTF-8\r\n\r\n")
                        append(value).append("\r\n")
                    }
                    out.write(partHeader.toByteArray(Charsets.UTF_8))
                }

                fileParts.forEach { filePart ->
                    val safeFileName = filePart.fileName
                        .replace("\r", "")
                        .replace("\n", "")
                        .replace("\"", "_")
                        .ifBlank { "upload.bin" }
                    val safeContentType = filePart.contentType
                        .replace("\r", "")
                        .replace("\n", "")
                        .ifBlank { "application/octet-stream" }
                    val safeField = filePart.fieldName.replace("\r", "").replace("\n", "").replace("\"", "")
                    val fileHeader = buildString {
                        append("--").append(boundary).append("\r\n")
                        append("Content-Disposition: form-data; name=\"").append(safeField)
                        append("\"; filename=\"").append(safeFileName).append("\"\r\n")
                        append("Content-Type: ").append(safeContentType).append("\r\n\r\n")
                    }
                    out.write(fileHeader.toByteArray(Charsets.UTF_8))
                    out.write(filePart.bytes)
                    out.write("\r\n".toByteArray(Charsets.UTF_8))
                }

                out.write("--$boundary--\r\n".toByteArray(Charsets.UTF_8))
                out.flush()
            }
        }

        val code = conn.responseCode
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        val contentType = conn.contentType?.trim()?.takeIf { it.isNotEmpty() }
        val finalUrl = conn.url?.toString()?.takeIf { it.isNotBlank() }
        val httpReason = runCatching { conn.responseMessage }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        val requestId = listOf("X-Request-Id", "X-Correlation-Id", "X-Trace-Id", "CF-Ray")
            .firstNotNullOfOrNull { header -> conn.getHeaderField(header)?.trim()?.takeIf { it.isNotEmpty() } }
        val retryAfter = conn.getHeaderField("Retry-After")?.trim()?.takeIf { it.isNotEmpty() }
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.use { readBoundedUtf8(it) }.orEmpty()
        completedCleanly = true

        ApiHttpResponse(
            code = code,
            body = text,
            method = "POST",
            endpoint = endpoint,
            finalUrl = finalUrl,
            httpReason = httpReason,
            contentType = contentType,
            requestId = requestId,
            retryAfter = retryAfter,
            durationMs = durationMs,
            timestamp = timestamp,
            readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
        )
    } catch (e: Exception) {
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        ApiHttpResponse(
            code = -1,
            error = e.localizedMessage ?: "Upload failed",
            method = "POST",
            endpoint = endpoint,
            exceptionClass = e::class.java.simpleName,
            durationMs = durationMs,
            timestamp = timestamp,
            readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
        )
    } finally {
        if (!completedCleanly) {
            conn?.disconnect()
        }
    }
}

internal fun executeBinaryGetRequest(
    endpoint: String,
    bearerToken: String,
    connectTimeoutMs: Int = 12_000,
    readTimeoutMs: Int = 35_000,
): BinaryHttpResponse {
    if (!isSecureOrLocalUrl(endpoint)) {
        return BinaryHttpResponse(
            code = -1,
            errorResponse = ApiHttpResponse(
                code = -1,
                error = "Blocked insecure HTTP download from non-local host. HTTPS is required.",
                method = "GET",
                endpoint = endpoint,
                exceptionClass = "SecurityException",
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            ),
        )
    }
    val startedAt = System.currentTimeMillis()
    val timestamp = currentTimestampLabel()
    var conn: HttpURLConnection? = null
    var completedCleanly = false
    fun effectivePort(u: URL): Int = if (u.port != -1) u.port else u.defaultPort

    return try {
        val originUrl = URL(endpoint)
        var currentUrl = originUrl
        var sendAuth = bearerToken.isNotBlank()
        var code = -1

        // Follow at most 3 HTTPS/local redirects; strip Bearer Authorization on any cross-origin
        // hop (e.g., presigned R2/S3 storage URLs) or redirect leaving /api/.
        for (hop in 0..3) {
            conn?.disconnect()
            val activeConn = (currentUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                setRequestProperty("Accept", "*/*")
                setRequestProperty("User-Agent", "KoAkademyMobile/$koClientAppVersion")
                setRequestProperty("X-KoAkademy-Client", "android")
                setRequestProperty("X-KoAkademy-App-Version", koClientAppVersion)
                setRequestProperty("X-KoAkademy-App-Variant", koClientAppVariant)
                if (sendAuth && bearerToken.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
            }
            conn = activeConn
            code = activeConn.responseCode

            val isRedirect = code in 301..303 || code == 307 || code == 308
            if (!isRedirect || hop == 3) break

            val loc = activeConn.getHeaderField("Location")?.trim()?.takeIf { it.isNotEmpty() } ?: break
            val nextUrl = URL(currentUrl, loc)
            if (!isSecureOrLocalUrl(nextUrl.toString())) {
                break
            }
            val sameOrigin = nextUrl.protocol.equals(originUrl.protocol, ignoreCase = true) &&
                nextUrl.host.equals(originUrl.host, ignoreCase = true) &&
                effectivePort(nextUrl) == effectivePort(originUrl)
            if (!sameOrigin || !nextUrl.path.startsWith("/api/", ignoreCase = true)) {
                sendAuth = false
            }
            currentUrl = nextUrl
        }

        val activeConn = conn ?: throw IOException("No connection opened")
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        val contentType = activeConn.contentType?.substringBefore(';')?.trim()?.takeIf { it.isNotEmpty() }
        val finalUrl = activeConn.url?.toString()?.takeIf { it.isNotBlank() }
        val httpReason = runCatching { activeConn.responseMessage }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        val requestId = listOf("X-Request-Id", "X-Correlation-Id", "CF-Ray")
            .firstNotNullOfOrNull { header -> activeConn.getHeaderField(header)?.trim()?.takeIf { it.isNotEmpty() } }

        if (code in 200..299) {
            val bytes = activeConn.inputStream.use { readBoundedBytes(it, maxBytes = 25 * 1024 * 1024) }
            completedCleanly = true
            val disposition = activeConn.getHeaderField("Content-Disposition")
            val parsedName = disposition?.let { header ->
                Regex("""filename\*?=(?:UTF-8''|")?([^";\r\n]+)""", RegexOption.IGNORE_CASE)
                    .find(header)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.trim()
                    ?.trim('"')
            }
            val documentNumber = activeConn.getHeaderField("X-Document-Number")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            BinaryHttpResponse(
                code = code,
                bytes = bytes,
                contentType = contentType,
                fileName = parsedName,
                documentNumber = documentNumber,
            )
        } else {
            val errBody = activeConn.errorStream?.use { readBoundedUtf8(it) }.orEmpty()
            completedCleanly = true
            BinaryHttpResponse(
                code = code,
                contentType = contentType,
                errorResponse = ApiHttpResponse(
                    code = code,
                    body = errBody,
                    method = "GET",
                    endpoint = endpoint,
                    finalUrl = finalUrl,
                    httpReason = httpReason,
                    contentType = contentType,
                    requestId = requestId,
                    durationMs = durationMs,
                    timestamp = timestamp,
                    readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
                ),
            )
        }
    } catch (e: Exception) {
        val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        BinaryHttpResponse(
            code = -1,
            errorResponse = ApiHttpResponse(
                code = -1,
                error = e.localizedMessage ?: "Download failed",
                method = "GET",
                endpoint = endpoint,
                exceptionClass = e::class.java.simpleName,
                durationMs = durationMs,
                timestamp = timestamp,
                readTimeoutSec = (readTimeoutMs / 1000).coerceAtLeast(1),
            ),
        )
    } finally {
        if (!completedCleanly) {
            conn?.disconnect()
        }
    }
}

actual suspend fun fetchAdminDesks(
    serverUrl: String,
    token: String,
): Result<Pair<String?, List<AdminDeskOptionItem>>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/desks",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load desks").compactBannerMessage))
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    val defaultId = data?.str("default_desk_id")?.trim()?.takeIf { it.isNotEmpty() }
    val desks = data?.arr("desks").orEmpty().filterIsInstance<KoJson.Obj>().mapNotNull { obj ->
        val id = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        AdminDeskOptionItem(
            id = id,
            title = obj.str("title")?.trim()?.ifEmpty { id } ?: id,
            description = obj.str("description")?.trim().orEmpty(),
        )
    }
    Result.success(defaultId to desks)
}

actual suspend fun fetchAdminDeskDetail(
    serverUrl: String,
    token: String,
    deskId: String,
): Result<AdminDeskDetailSnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val encoded = URLEncoder.encode(deskId.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/desks/$encoded",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load desk snapshot").compactBannerMessage))
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Invalid desk payload."))
    val kpis = data.arr("kpis").filterIsInstance<KoJson.Obj>().mapNotNull { k ->
        val label = k.str("label")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val value = k.str("display_value")?.trim()?.ifEmpty { null }
            ?: k.str("formatted")?.trim()?.ifEmpty { null }
            ?: k.str("value")?.trim()?.ifEmpty { null }
            ?: (k["value"] as? KoJson.Num)?.raw
            ?: "0"
        val deltaNum = (k["delta_percent"] as? KoJson.Num)?.toDoubleOrNull()
        val deltaFormatted = deltaNum?.let { d -> "${if (d > 0) "+" else ""}${String.format(Locale.US, "%.1f", d)}%" }
        val trend = k.str("delta_label")?.trim()?.ifEmpty { null }
            ?: deltaFormatted
            ?: k.str("description")?.trim()?.ifEmpty { null }
            ?: k.str("subtitle")?.trim().orEmpty()
        AdminDeskKpiItem(
            label = label,
            value = value,
            trend = trend,
        )
    }
    val queues = data.arr("queues").filterIsInstance<KoJson.Obj>().mapNotNull { q ->
        val label = q.str("label")?.trim()?.ifEmpty { q.str("title")?.trim() } ?: return@mapNotNull null
        AdminDeskQueueItem(
            label = label,
            count = q.int("count", q.int("value", 0)),
            description = q.str("description")?.trim() ?: q.str("subtitle")?.trim().orEmpty(),
        )
    }
    Result.success(
        AdminDeskDetailSnapshot(
            id = data.str("id") ?: deskId,
            title = data.str("title") ?: deskId,
            description = data.str("description").orEmpty(),
            periodLabel = data.str("period_label").orEmpty(),
            kpis = kpis,
            queues = queues,
        ),
    )
}

actual suspend fun fetchAdminEnrollments(
    serverUrl: String,
    token: String,
    status: String,
): Result<List<AdminEnrollmentPipelineItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val query = if (status.isNotBlank() && status != "all") "?status=${URLEncoder.encode(status, "UTF-8")}&per_page=30" else "?per_page=30"
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments$query",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load enrollments").compactBannerMessage))
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val arr = when (val d = root?.get("data")) {
        is KoJson.Arr -> d.items
        is KoJson.Obj -> d.arr("items").ifEmpty { d.arr("enrollments") }
        else -> emptyList()
    }
    val items = arr.filterIsInstance<KoJson.Obj>().mapNotNull { row ->
        val id = row.long("id", -1L).takeIf { it > 0L } ?: return@mapNotNull null
        val stObj = row.obj("student")
        val studentName = row.str("student_name")?.trim()?.ifEmpty { null }
            ?: stObj?.str("full_name")?.trim()?.ifEmpty { null }
            ?: listOfNotNull(stObj?.str("first_name"), stObj?.str("last_name")).joinToString(" ").trim()
            .ifEmpty { "Student #$id" }
        val studentNum = row.str("student_id")?.trim()?.ifEmpty { null }
            ?: row.str("student_number")?.trim()?.ifEmpty { null }
            ?: stObj?.str("student_id")?.trim().orEmpty()
        val program = row.str("course_code")?.trim()?.ifEmpty { null }
            ?: row.obj("course")?.str("code")?.trim()
            ?: row.str("program")?.trim().orEmpty()
        val balance = row.obj("tuition")?.double("balance", -1.0)
            ?: row.double("balance", -1.0)
        val primaryTransition = row.arr("allowed_transitions").firstOrNull() as? KoJson.Obj
        val nextKey = primaryTransition?.str("key")?.trim()?.takeIf { it.isNotEmpty() }
            ?: primaryTransition?.str("transition_key")?.trim()?.takeIf { it.isNotEmpty() }
        val nextLabel = row.str("next_stage_label")?.trim()?.ifEmpty { null }
            ?: primaryTransition?.str("label")?.trim()?.ifEmpty { null }
            ?: row.str("next_stage_status")?.trim().orEmpty()
        AdminEnrollmentPipelineItem(
            id = id,
            studentName = studentName,
            studentNumber = studentNum,
            program = program,
            status = row.str("status")?.trim()?.ifEmpty { "pending" } ?: "pending",
            schoolYear = row.str("school_year").orEmpty(),
            semester = row.int("semester", 1),
            balanceLabel = if (balance >= 0.0) "₱${"%,.2f".format(Locale.US, balance)}" else "",
            nextStageLabel = nextLabel,
            nextTransitionKey = nextKey,
            isCompleted = row.bool("is_completed", false),
            isCancelled = row.bool("is_cancelled", false),
        )
    }
    Result.success(items)
}

actual suspend fun transitionAdminEnrollment(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
    transitionKey: String?,
    note: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>()
    transitionKey?.trim()?.takeIf { it.isNotEmpty() }?.let { fields["transition_key"] = KoJson.Str(it) }
    note?.trim()?.takeIf { it.isNotEmpty() }?.let {
        fields["reason"] = KoJson.Str(it)
        fields["remarks"] = KoJson.Str(it)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/$enrollmentId/transition",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Enrollment transition failed").compactBannerMessage))
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Enrollment updated."
    Result.success(msg)
}

actual suspend fun fetchAdminWaitlists(
    serverUrl: String,
    token: String,
): Result<AdminWaitlistSnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/waitlists",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load waitlists").compactBannerMessage))
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val dataObj = root?.obj("data")
    val termObj = dataObj?.obj("term")
    val schoolYear = termObj?.str("school_year")?.trim().orEmpty()
    val semester = termObj?.int("semester", 1) ?: 1
    val arr = when (val d = root?.get("data")) {
        is KoJson.Arr -> d.items
        is KoJson.Obj -> d.arr("waitlists").ifEmpty { d.arr("items") }
        else -> emptyList()
    }
    val items = arr.filterIsInstance<KoJson.Obj>().mapNotNull { w ->
        val id = w.long("id", -1L).takeIf { it > 0L } ?: return@mapNotNull null
        AdminWaitlistEntryItem(
            id = id,
            studentName = w.str("student_name") ?: w.obj("student")?.str("full_name") ?: "Student",
            subjectCode = w.str("subject_code") ?: w.obj("subject")?.str("code") ?: w.obj("class")?.str("subject_code") ?: "Subject",
            section = w.str("promoted_section")?.takeIf { it.isNotBlank() }
                ?: w.str("preferred_section")?.takeIf { it.isNotBlank() }
                ?: w.str("section")
                ?: w.obj("class")?.str("section").orEmpty(),
            position = w.int("position", 1),
            status = w.str("status") ?: "waiting",
        )
    }
    Result.success(AdminWaitlistSnapshot(schoolYear = schoolYear, semester = semester, entries = items))
}

actual suspend fun promoteAdminWaitlist(
    serverUrl: String,
    token: String,
    waitlistId: Long,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/waitlists/$waitlistId/promote",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Could not promote waitlist").compactBannerMessage))
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Student promoted from waitlist."
    Result.success(msg)
}

actual suspend fun autoAssignAdminWaitlists(
    serverUrl: String,
    token: String,
    schoolYear: String,
    semester: Int,
    confirmEntireTerm: Boolean,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "scope" to KoJson.Str("term"),
        "confirm_entire_term" to KoJson.Bool(confirmEntireTerm),
        "waitlist_when_full" to KoJson.Bool(true),
    )
    val cleanYear = schoolYear.trim()
    if (cleanYear.isNotEmpty() && semester in 1..3) {
        fields["school_year"] = KoJson.Str(cleanYear)
        fields["semester"] = KoJson.Num(semester.toString())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/waitlists/auto-assign",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Auto-assign waitlists failed").compactBannerMessage))
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Waitlist auto-assignment completed."
    Result.success(msg)
}

actual suspend fun fetchAdminLoadChanges(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
): Result<List<AdminLoadChangeItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/$enrollmentId/load-changes",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load change-of-load queue").compactBannerMessage))
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    val arr = data?.arr("load_changes").orEmpty()
    val items = arr.filterIsInstance<KoJson.Obj>().mapNotNull { lc ->
        val id = lc.long("id", -1L).takeIf { it > 0L } ?: return@mapNotNull null
        val type = lc.str("change_type")?.uppercase() ?: "SWAP"
        val added = lc.obj("added_subject")?.str("code") ?: lc.str("added_subject_code").orEmpty()
        val dropped = lc.obj("dropped_subject")?.str("code") ?: lc.str("dropped_subject_code").orEmpty()
        val summary = listOfNotNull(
            added.takeIf { it.isNotEmpty() }?.let { "+$it" },
            dropped.takeIf { it.isNotEmpty() }?.let { "-$it" },
        ).joinToString(" / ").ifEmpty { type }
        val delta = lc.double("tuition_delta", 0.0)
        AdminLoadChangeItem(
            id = id,
            enrollmentId = enrollmentId,
            changeType = type,
            status = lc.str("status") ?: "pending",
            summary = summary,
            reason = lc.str("reason").orEmpty(),
            tuitionDeltaLabel = if (delta != 0.0) "${if (delta > 0) "+" else ""}₱${"%,.2f".format(Locale.US, delta)}" else "",
        )
    }
    Result.success(items)
}

actual suspend fun decideAdminLoadChange(
    serverUrl: String,
    token: String,
    enrollmentId: Long,
    loadChangeId: Long,
    approve: Boolean,
    note: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val verb = if (approve) "approve" else "reject"
    val fields = linkedMapOf<String, KoJson>()
    val cleanNote = note?.trim().orEmpty()
    if (!approve) {
        val rejectionReason = if (cleanNote.length >= 3) cleanNote else "Declined via mobile admin console"
        fields["rejection_reason"] = KoJson.Str(rejectionReason)
    } else if (cleanNote.isNotEmpty()) {
        fields["notes"] = KoJson.Str(cleanNote)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/enrollments/$enrollmentId/load-changes/$loadChangeId/$verb",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to $verb load change").compactBannerMessage))
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Load change ${if (approve) "approved" else "rejected"}."
    Result.success(msg)
}

actual suspend fun fetchAdminExportJobs(
    serverUrl: String,
    token: String,
): Result<List<AdminExportJobItem>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/active-jobs",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to load export jobs").compactBannerMessage))
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val arr = root?.arr("jobs")?.takeIf { it.isNotEmpty() }
        ?: when (val d = root?.get("data")) {
            is KoJson.Arr -> d.items
            is KoJson.Obj -> d.arr("jobs").ifEmpty { d.arr("items") }
            else -> emptyList()
        }
    val items = arr.filterIsInstance<KoJson.Obj>().mapNotNull { j ->
        val id = j.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val status = j.str("status")?.trim()?.lowercase() ?: "queued"
        val actionsObj = j.obj("actions")
        val errorSummary = j.obj("error")?.str("summary")?.trim()?.takeIf { it.isNotEmpty() }
            ?: j.str("error_message")?.trim()?.takeIf { it.isNotEmpty() }
        AdminExportJobItem(
            id = id,
            label = j.str("title")?.takeIf { it.isNotBlank() }
                ?: j.str("label")?.takeIf { it.isNotBlank() }
                ?: j.str("message")?.takeIf { it.isNotBlank() }
                ?: j.str("type")
                ?: "Export Job #$id",
            status = status,
            progressPercent = j.int("percentage", j.int("progress_percent", j.int("progress", 0))).coerceIn(0, 100),
            createdAt = j.str("created_at").orEmpty(),
            errorMessage = errorSummary,
            canRetry = actionsObj?.bool("can_retry", status in setOf("failed", "cancelled"))
                ?: (status in setOf("failed", "cancelled")),
            canCancel = actionsObj?.bool("can_cancel", status in setOf("pending", "processing", "queued"))
                ?: (status in setOf("pending", "processing", "queued")),
            canDismiss = actionsObj?.bool("can_dismiss", status in setOf("completed", "failed", "cancelled"))
                ?: (status in setOf("completed", "failed", "cancelled")),
        )
    }
    Result.success(items)
}

actual suspend fun mutateAdminExportJob(
    serverUrl: String,
    token: String,
    jobId: String,
    action: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val encodedId = URLEncoder.encode(jobId.trim(), "UTF-8")
    val (endpoint, method) = when (action.lowercase()) {
        "retry" -> "$cleanBase/api/v1/active-jobs/$encodedId/retry" to "POST"
        "cancel" -> "$cleanBase/api/v1/active-jobs/$encodedId/cancel" to "POST"
        else -> "$cleanBase/api/v1/active-jobs/$encodedId" to "DELETE"
    }
    val res = executeApiRequest(
        endpoint = endpoint,
        method = method,
        bearerToken = token,
        jsonBody = if (method == "POST") "{}" else null,
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to $action job").compactBannerMessage))
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val msg = root?.str("message")
        ?: root?.obj("job")?.str("message")
        ?: "Job updated."
    Result.success(msg)
}

actual suspend fun fetchAdminDuplicateStudents(
    serverUrl: String,
    token: String,
): Result<List<AdminDuplicateCluster>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/students/duplicates",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to scan duplicate students").compactBannerMessage))
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val arr = when (val d = root?.get("data")) {
        is KoJson.Arr -> d.items
        is KoJson.Obj -> d.arr("clusters").ifEmpty { d.arr("groups") }.ifEmpty { d.arr("duplicates") }
        else -> root?.arr("clusters").orEmpty()
    }
    val clusters = arr.filterIsInstance<KoJson.Obj>().mapIndexedNotNull { idx, c ->
        val studentsArr = c.arr("students").ifEmpty { c.arr("records") }.filterIsInstance<KoJson.Obj>()
        val students = studentsArr.mapNotNull { s ->
            val id = s.long("id", -1L).takeIf { it > 0L } ?: return@mapNotNull null
            AdminDuplicateStudentRecord(
                id = id,
                studentNumber = s.str("student_id") ?: s.str("student_number") ?: "#$id",
                fullName = s.str("full_name") ?: listOfNotNull(s.str("first_name"), s.str("last_name")).joinToString(" ").trim().ifEmpty { "Student #$id" },
                email = s.str("email").orEmpty(),
                program = s.str("program")?.takeIf { it.isNotBlank() }
                    ?: s.str("course")
                    ?: s.obj("course")?.str("code").orEmpty(),
            )
        }
        if (students.size < 2) return@mapIndexedNotNull null
        val matchLabel = c.str("match_label")?.trim()?.takeIf { it.isNotEmpty() }
        val matchValue = c.str("match_value")?.trim()?.takeIf { it.isNotEmpty() }
        val reason = c.str("reason")?.trim()?.takeIf { it.isNotEmpty() }
            ?: listOfNotNull(matchLabel, matchValue).joinToString(" · ").takeIf { it.isNotEmpty() }
            ?: c.str("match_type")
            ?: "Possible duplicate profile"
        AdminDuplicateCluster(
            key = c.str("id")?.takeIf { it.isNotBlank() } ?: c.str("key") ?: "cluster-$idx",
            reason = reason,
            students = students,
        )
    }
    Result.success(clusters)
}

actual suspend fun mergeAdminDuplicateStudents(
    serverUrl: String,
    token: String,
    primaryStudentId: Long,
    duplicateStudentId: Long,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val payload = KoJson.Obj(
        mapOf(
            "target_student_id" to KoJson.Num(primaryStudentId.toString()),
            "source_student_id" to KoJson.Num(duplicateStudentId.toString()),
            "archive_source" to KoJson.Bool(true),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/students/duplicates/merge",
        method = "POST",
        bearerToken = token,
        jsonBody = payload,
    )
    if (res.code !in 200..299) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Failed to merge duplicate student").compactBannerMessage))
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Duplicate student merged."
    Result.success(msg)
}

actual suspend fun fetchAdminDeltaSnapshot(
    serverUrl: String,
    token: String,
    sinceIso: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val sincePart = sinceIso?.trim()?.takeIf { it.isNotEmpty() }?.let { "&since=${URLEncoder.encode(it, "UTF-8")}" }.orEmpty()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/sync/delta?entities=students,classes,faculty,courses,holds,gate_logs&limit=250$sincePart",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        return@withContext Result.failure(IllegalStateException(res.toKoApiError("Delta sync failed").compactBannerMessage))
    }
    Result.success(res.body)
}

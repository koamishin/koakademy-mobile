package com.example.myapplication.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun fetchStudentEnrollmentOptions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentContinuingEnrollmentOptions> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/enrollment/options",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "In-app continuing enrollment is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load enrollment options")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }

    val parsed = parseStudentEnrollmentOptions(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode enrollment options", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun submitStudentContinuingEnrollment(
    serverUrl: String,
    bearerToken: String,
    subjectIds: List<Int>,
    academicYear: Int?,
    remarks: String?,
): KoApiResult<StudentContinuingEnrollmentResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val payloadJson = buildString {
        append("{\"subject_ids\":[")
        append(subjectIds.distinct().joinToString(","))
        append("]")
        if (academicYear != null) {
            append(",\"academic_year\":")
            append(academicYear)
        }
        val cleanRemarks = remarks?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanRemarks != null) {
            append(",\"remarks\":")
            append(escapeEnrollmentJsonString(cleanRemarks))
        }
        append("}")
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/student/enrollment/submit",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = payloadJson,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        val notFoundStudent = (parseKoJson(res.body) as? KoJson.Obj)?.str("code") == "NOT_FOUND"
        if (!notFoundStudent) {
            return@withContext KoApiResult.Failure(
                "In-app continuing enrollment is not enabled on this campus server yet.",
                unsupported = true,
            )
        }
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val serverMsg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.takeIf { it.isNotEmpty() }
        val err = res.toKoApiError(serverMsg ?: "Could not submit enrollment request")
        return@withContext KoApiResult.Failure(message = serverMsg ?: err.compactBannerMessage, error = err)
    }

    val parsed = parseStudentEnrollmentSubmitResult(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode enrollment response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

internal fun parseStudentEnrollmentOptions(rawJson: String): StudentContinuingEnrollmentOptions? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root

    fun KoJson.Obj.cleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val studentObj = data.obj("student")
    val termObj = data.obj("term")
    val status = parseStudentEnrollmentStatus(data.obj("enrollment_status"), fallbackEnrolled = false)

    val subjects = data.arr("subjects").filterIsInstance<KoJson.Obj>().map { s ->
        val missingPrereqs = s.arr("missing_prerequisites").mapNotNull { item ->
            when (item) {
                is KoJson.Str -> item.value.trim().takeIf { it.isNotEmpty() }
                is KoJson.Num -> item.raw
                else -> null
            }
        }
        StudentEnrollmentSubjectOption(
            id = s.int("id", 0),
            code = s.cleanStr("code") ?: "SUBJ",
            title = s.cleanStr("title") ?: "Curriculum Subject",
            units = s.int("units", 0).coerceAtLeast(0),
            lectureUnits = s.int("lecture_units", 0).coerceAtLeast(0),
            laboratoryUnits = s.int("laboratory_units", 0).coerceAtLeast(0),
            academicYear = s.int("academic_year", 1).coerceAtLeast(1),
            semester = s.int("semester", 1).coerceAtLeast(1),
            hasOpenClass = s.bool("has_open_class", false),
            recommended = s.bool("recommended", false),
            prerequisitesMet = s.bool("prerequisites_met", true),
            missingPrerequisites = missingPrereqs,
            estimatedFee = s.double("estimated_fee", 0.0).coerceAtLeast(0.0),
        )
    }.filter { it.id > 0 }

    val recommendedIds = data.arr("recommended_subject_ids").mapNotNull { item ->
        when (item) {
            is KoJson.Num -> item.toIntOrNull()
            is KoJson.Str -> item.value.trim().toIntOrNull()
            else -> null
        }
    }

    return StudentContinuingEnrollmentOptions(
        canSubmit = data.bool("can_submit", false),
        enrollmentStatus = status,
        studentAcademicYear = studentObj?.int("academic_year", 1)?.coerceAtLeast(1) ?: 1,
        courseId = studentObj?.int("course_id", -1)?.takeIf { it > 0 },
        courseCode = studentObj?.cleanStr("course_code"),
        courseTitle = studentObj?.cleanStr("course_title"),
        schoolYear = termObj?.cleanStr("school_year").orEmpty(),
        semester = termObj?.int("semester", 1) ?: 1,
        termShort = termObj?.cleanStr("term_short") ?: "Current Term",
        termLabel = termObj?.cleanStr("term_label") ?: "Current Term",
        currency = data.cleanStr("currency") ?: "₱",
        miscellaneousFee = data.double("miscellaneous_fee", 0.0).coerceAtLeast(0.0),
        minUnits = data.int("min_units", 1).coerceAtLeast(1),
        maxUnits = data.int("max_units", 27).coerceAtLeast(1),
        recommendedSubjectIds = recommendedIds,
        subjects = subjects,
    )
}

internal fun parseStudentEnrollmentSubmitResult(rawJson: String): StudentContinuingEnrollmentResult? {
    val root = parseKoJson(rawJson) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: return null

    fun KoJson.Obj.cleanStr(key: String): String? =
        str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val enrollmentId = data.cleanStr("enrollment_id")?.toLongOrNull()
        ?: data.int("enrollment_id", 0).toLong()
    if (enrollmentId <= 0L) return null

    val estimated = data.double("estimated_tuition", 0.0).coerceAtLeast(0.0)
    val status = parseStudentEnrollmentStatus(
        statusObj = data.obj("enrollment_status"),
        fallbackState = "in_progress",
        fallbackEnrolled = false,
    )

    return StudentContinuingEnrollmentResult(
        enrollmentId = enrollmentId,
        status = data.cleanStr("status") ?: "Pending",
        subjectsCount = data.int("subjects_count", 0).coerceAtLeast(0),
        totalUnits = data.int("total_units", 0).coerceAtLeast(0),
        estimatedTuition = estimated,
        estimatedTuitionFormatted = data.cleanStr("estimated_tuition_formatted")
            ?: formatEnrollmentCurrency(estimated),
        enrollmentStatus = status,
        message = root.cleanStr("message") ?: "Enrollment request submitted for advising.",
    )
}

private fun escapeEnrollmentJsonString(value: String): String = buildString {
    append('"')
    value.forEach { ch ->
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}

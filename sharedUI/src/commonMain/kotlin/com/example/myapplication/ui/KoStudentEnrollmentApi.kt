package com.example.myapplication.ui

import com.example.myapplication.portal.StudentEnrollmentStatus
import com.example.myapplication.portal.StudentPortalData
import kotlin.math.roundToLong

data class StudentEnrollmentSubjectOption(
    val id: Int,
    val code: String,
    val title: String,
    val units: Int,
    val lectureUnits: Int = 0,
    val laboratoryUnits: Int = 0,
    val academicYear: Int = 1,
    val semester: Int = 1,
    val hasOpenClass: Boolean = false,
    val recommended: Boolean = false,
    val prerequisitesMet: Boolean = true,
    val missingPrerequisites: List<String> = emptyList(),
    val estimatedFee: Double = 0.0,
)

data class StudentContinuingEnrollmentOptions(
    val canSubmit: Boolean = false,
    val enrollmentStatus: StudentEnrollmentStatus = StudentEnrollmentStatus(),
    val studentAcademicYear: Int = 1,
    val courseId: Int? = null,
    val courseCode: String? = null,
    val courseTitle: String? = null,
    val schoolYear: String = "",
    val semester: Int = 1,
    val termShort: String = "Current Term",
    val termLabel: String = "Current Term",
    val currency: String = "₱",
    val miscellaneousFee: Double = 0.0,
    val minUnits: Int = 1,
    val maxUnits: Int = 27,
    val recommendedSubjectIds: List<Int> = emptyList(),
    val subjects: List<StudentEnrollmentSubjectOption> = emptyList(),
)

data class StudentContinuingEnrollmentResult(
    val enrollmentId: Long,
    val status: String,
    val subjectsCount: Int,
    val totalUnits: Int,
    val estimatedTuition: Double,
    val estimatedTuitionFormatted: String,
    val enrollmentStatus: StudentEnrollmentStatus,
    val message: String = "Enrollment request submitted for advising.",
)

data class ContinuingEnrollmentSelectionSummary(
    val selectedCount: Int,
    val totalUnits: Int,
    val estimatedTuition: Double,
)

internal fun computeContinuingEnrollmentSummary(
    subjects: List<StudentEnrollmentSubjectOption>,
    selectedIds: Set<Int>,
    miscellaneousFee: Double,
): ContinuingEnrollmentSelectionSummary {
    val picked = subjects.filter { it.id in selectedIds }
    val units = picked.sumOf { it.units.coerceAtLeast(0) }
    val subjectFees = picked.sumOf { it.estimatedFee.coerceAtLeast(0.0) }
    val total = if (picked.isEmpty()) 0.0 else subjectFees + miscellaneousFee.coerceAtLeast(0.0)
    return ContinuingEnrollmentSelectionSummary(
        selectedCount = picked.size,
        totalUnits = units,
        estimatedTuition = total,
    )
}

internal fun formatEnrollmentCurrency(amount: Double, currency: String = "₱"): String {
    val cents = (amount.coerceAtLeast(0.0) * 100.0).roundToLong()
    val whole = cents / 100L
    val rem = cents % 100L
    val wholeStr = whole.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return "$currency$wholeStr.${rem.toString().padStart(2, '0')}"
}

internal fun sampleStudentEnrollmentOptions(data: StudentPortalData): StudentContinuingEnrollmentOptions {
    val subjects = listOf(
        StudentEnrollmentSubjectOption(
            id = 101,
            code = "IT-201",
            title = "Data Structures and Algorithms",
            units = 3,
            lectureUnits = 2,
            laboratoryUnits = 1,
            academicYear = 2,
            semester = 1,
            hasOpenClass = true,
            recommended = true,
            prerequisitesMet = true,
            estimatedFee = 2100.0,
        ),
        StudentEnrollmentSubjectOption(
            id = 102,
            code = "IT-202",
            title = "Information Management",
            units = 3,
            lectureUnits = 2,
            laboratoryUnits = 1,
            academicYear = 2,
            semester = 1,
            hasOpenClass = true,
            recommended = true,
            prerequisitesMet = true,
            estimatedFee = 2100.0,
        ),
        StudentEnrollmentSubjectOption(
            id = 103,
            code = "IT-301",
            title = "Software Engineering",
            units = 3,
            lectureUnits = 3,
            laboratoryUnits = 0,
            academicYear = 3,
            semester = 1,
            hasOpenClass = false,
            recommended = false,
            prerequisitesMet = false,
            missingPrerequisites = listOf("IT-201"),
            estimatedFee = 1800.0,
        ),
    )
    return StudentContinuingEnrollmentOptions(
        canSubmit = true,
        enrollmentStatus = data.enrollmentStatus,
        studentAcademicYear = 2,
        courseId = 1,
        courseCode = "BSIT",
        courseTitle = data.program,
        schoolYear = "2026 - 2027",
        semester = 1,
        termShort = data.termShort,
        termLabel = data.term,
        currency = data.currencySymbol,
        miscellaneousFee = 3500.0,
        minUnits = 1,
        maxUnits = 27,
        recommendedSubjectIds = listOf(101, 102),
        subjects = subjects,
    )
}

/** `GET /api/v1/student/enrollment/options` */
expect suspend fun fetchStudentEnrollmentOptions(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<StudentContinuingEnrollmentOptions>

/** `POST /api/v1/student/enrollment/submit` */
expect suspend fun submitStudentContinuingEnrollment(
    serverUrl: String,
    bearerToken: String,
    subjectIds: List<Int>,
    academicYear: Int? = null,
    remarks: String? = null,
): KoApiResult<StudentContinuingEnrollmentResult>

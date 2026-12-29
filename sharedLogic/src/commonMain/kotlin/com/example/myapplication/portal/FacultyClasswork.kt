package com.example.myapplication.portal

import kotlin.math.round

enum class ClassGradingScoreMode(val wireValue: String, val label: String) {
    RawPoints("raw_points", "Raw Points"),
    Percentage("percentage", "Percentage (0–100%)"),
    SchoolScale("school_scale", "School Scale"),
    ;

    companion object {
        fun fromWire(raw: String?): ClassGradingScoreMode = when (raw?.trim()?.lowercase()) {
            "percentage" -> Percentage
            "school_scale" -> SchoolScale
            else -> RawPoints
        }
    }
}

data class ClassGradingCategory(
    val id: Long? = null,
    val key: String,
    val label: String,
    val weight: Double,
    val dropLowestCount: Int = 0,
    val sortOrder: Int = 0,
)

data class ClassGradingConfig(
    val presetKey: String? = null,
    val scoreEntryMode: ClassGradingScoreMode = ClassGradingScoreMode.RawPoints,
    val transmutationEnabled: Boolean = false,
    val dropLowestEnabled: Boolean = false,
    val treatMissingAsZero: Boolean = false,
    val allowExcused: Boolean = true,
    val categories: List<ClassGradingCategory> = emptyList(),
) {
    val totalWeight: Double
        get() = categories.sumOf { it.weight }

    val isWeightValid: Boolean
        get() = categories.isNotEmpty() && kotlin.math.abs(totalWeight - 100.0) <= 0.01
}

fun depedShsPresetCategories(): List<ClassGradingCategory> = listOf(
    ClassGradingCategory(key = "written_work", label = "Written Work", weight = 25.0, sortOrder = 0),
    ClassGradingCategory(key = "performance_task", label = "Performance Task", weight = 50.0, sortOrder = 1),
    ClassGradingCategory(key = "quarterly_assessment", label = "Quarterly Assessment", weight = 25.0, sortOrder = 2),
)

fun collegeStandardPresetCategories(): List<ClassGradingCategory> = listOf(
    ClassGradingCategory(key = "quizzes", label = "Quizzes", weight = 20.0, sortOrder = 0),
    ClassGradingCategory(key = "activities_labs", label = "Activities & Labs", weight = 30.0, sortOrder = 1),
    ClassGradingCategory(key = "major_exams", label = "Major Exams", weight = 50.0, sortOrder = 2),
)

data class FacultyClassPost(
    val id: Long,
    val classId: Long,
    val title: String,
    val content: String = "",
    val instruction: String? = null,
    val type: ClassPostType = ClassPostType.Assignment,
    val publicationStatus: String = "published",
    val publishedAt: String? = null,
    val dueDate: String? = null,
    val dueAt: String? = null,
    val latePolicy: String? = null,
    val effectiveLatePolicy: String = "block",
    val allowUnsubmit: Boolean = true,
    val totalPoints: Int? = null,
    val topicId: Long? = null,
    val topicTitle: String? = null,
    val gradingCategoryId: Long? = null,
    val gradingCategoryLabel: String? = null,
    val termPeriodKey: String? = null,
    val audienceMode: String = "all_students",
    val assignedStudentIds: List<Long> = emptyList(),
    val rubric: List<ClassRubricCriterion> = emptyList(),
    val quizQuestions: List<QuizQuestionSpec> = emptyList(),
    val attachments: List<ClassAttachment> = emptyList(),
    val submissionsCount: Int = 0,
    val gradedCount: Int = 0,
    val commentsCount: Int = 0,
    val createdAt: String? = null,
)

data class FacultyPostUpsertRequest(
    val title: String,
    val content: String = "",
    val instruction: String? = null,
    val type: ClassPostType = ClassPostType.Assignment,
    val publicationStatus: String = "published",
    val publishedAt: String? = null,
    val dueDate: String? = null,
    val dueAt: String? = null,
    val latePolicy: String? = null,
    val allowUnsubmit: Boolean = true,
    val totalPoints: Int? = null,
    val topicId: Long? = null,
    val gradingCategoryId: Long? = null,
    val termPeriodKey: String? = null,
    val audienceMode: String = "all_students",
    val assignedStudentIds: List<Long> = emptyList(),
    val rubric: List<ClassRubricCriterion> = emptyList(),
    val quizQuestions: List<QuizQuestionSpec> = emptyList(),
    val targetClassIds: List<Long> = emptyList(),
)

data class FacultySubmissionItem(
    val id: Long,
    val postId: Long,
    val studentId: Long,
    val studentNumber: String = "",
    val studentName: String,
    val content: String? = null,
    val status: StudentSubmissionStatus = StudentSubmissionStatus.Submitted,
    val isLate: Boolean = false,
    val isExcused: Boolean = false,
    val points: Double? = null,
    val feedback: String? = null,
    val attemptNumber: Int = 1,
    val rubricScores: List<SubmissionRubricScore> = emptyList(),
    val attachments: List<ClassAttachment> = emptyList(),
    val attempts: List<SubmissionAttempt> = emptyList(),
    val submittedAt: String? = null,
    val gradedAt: String? = null,
)

data class MissingSubmissionStudent(
    val studentId: Long,
    val studentNumber: String = "",
    val studentName: String,
    val enrollmentId: Long? = null,
)

data class FacultyPostSubmissionsPayload(
    val post: FacultyClassPost? = null,
    val submissions: List<FacultySubmissionItem> = emptyList(),
    val missingStudents: List<MissingSubmissionStudent> = emptyList(),
)

data class ClassworkGradebookCell(
    val postId: Long,
    val score: Double? = null,
    val percentage: Double? = null,
    val status: String = "missing",
    val isLate: Boolean = false,
    val isExcused: Boolean = false,
)

data class ClassworkGradebookStudentRow(
    val enrollmentId: Long,
    val studentId: Long,
    val studentNumber: String = "",
    val studentName: String,
    val cells: Map<Long, ClassworkGradebookCell> = emptyMap(),
    val categoryAverages: Map<String, Double?> = emptyMap(),
    val overallPercentage: Double? = null,
    val proposedGrade: String? = null,
    val proposedNumeric: Double? = null,
    val proposedSymbol: String? = null,
    val proposedOutcome: String? = null,
)

data class ClassworkGradebookMatrix(
    val classId: Long,
    val config: ClassGradingConfig,
    val posts: List<FacultyClassPost> = emptyList(),
    val students: List<ClassworkGradebookStudentRow> = emptyList(),
)

data class GradeSyncPreviewRow(
    val enrollmentId: Long,
    val studentId: String,
    val studentName: String,
    val currentTermScore: String? = null,
    val proposedTermScore: String? = null,
    val proposedSymbol: String? = null,
    val proposedOutcome: String? = null,
    val delta: Double? = null,
    val isFinalized: Boolean = false,
    val isVerified: Boolean = false,
    val willUpdate: Boolean = false,
    val skipReason: String? = null,
) {
    val isLocked: Boolean get() = isFinalized || isVerified
}

data class GradeSyncPreview(
    val termPeriodKey: String,
    val termLabel: String,
    val isShs: Boolean = false,
    val canSync: Boolean = true,
    val rows: List<GradeSyncPreviewRow> = emptyList(),
    val total: Int = 0,
    val willUpdateCount: Int = 0,
    val skippedLockedCount: Int = 0,
    val unchangedCount: Int = 0,
)

data class GradeSyncCommitResult(
    val message: String,
    val updatedCount: Int = 0,
    val skippedLockedCount: Int = 0,
)

data class FacultyGradeSaveResult(
    val message: String,
    val enrollmentId: Long,
    val prelimGrade: Double? = null,
    val midtermGrade: Double? = null,
    val finalsGrade: Double? = null,
    val totalAverage: Double? = null,
    val gradeSymbol: String? = null,
    val gradeOutcome: String? = null,
    val gradeQualityPoints: Double? = null,
    val components: Map<String, Double?> = emptyMap(),
    val isFinalized: Boolean = false,
    val isVerified: Boolean = false,
    val remarks: String? = null,
)

sealed interface PolicyScaleResult {
    data class Numeric(val value: Double, val formatted: String) : PolicyScaleResult
    data class Symbolic(val symbol: String) : PolicyScaleResult
}

/**
 * Converts a 0–100% classwork score into the school's configured [StudentGradingPolicy] scale,
 * matching SPEC.md §4.2 piecewise linear mapping and symbolic bucket mapping.
 */
fun percentageToPolicyScale(pct: Double, policy: StudentGradingPolicy): PolicyScaleResult {
    val clampedPct = pct.coerceIn(0.0, 100.0)
    if (policy.isSymbolScale) {
        val bands = policy.bands.sortedBy { it.sortOrder }
        val failBand = bands.firstOrNull { it.outcome.equals("fail", ignoreCase = true) }
        val passBands = bands.filter { it.outcome.equals("pass", ignoreCase = true) }
        if (clampedPct < 75.0 && failBand != null) {
            return PolicyScaleResult.Symbolic(failBand.symbol)
        }
        if (passBands.isNotEmpty()) {
            // Map [75..100] evenly across passing bands sorted best-to-worst by sortOrder
            val ratioFromTop = ((100.0 - clampedPct) / 25.0).coerceIn(0.0, 0.9999)
            val idx = (ratioFromTop * passBands.size).toInt().coerceIn(0, passBands.lastIndex)
            return PolicyScaleResult.Symbolic(passBands[idx].symbol)
        }
        val fallbackSymbol = bands.firstOrNull()?.symbol ?: formatDecimalPlaces(clampedPct, policy.decimalPlaces)
        return PolicyScaleResult.Symbolic(fallbackSymbol)
    }

    val minVal = policy.numericMin
    val maxVal = policy.numericMax
    val span = (maxVal - minVal).coerceAtLeast(0.0001)
    val passBands = policy.bands.filter { it.outcome.equals("pass", ignoreCase = true) }
    val targetPassing = if (policy.isHigherBetter) {
        passBands.mapNotNull { it.min }.minOrNull() ?: policy.passingThreshold ?: (minVal + 0.75 * span)
    } else {
        passBands.mapNotNull { it.max }.maxOrNull() ?: policy.passingThreshold ?: (maxVal - 0.50 * span)
    }

    val sourcePctPassing = 75.0
    val isPass = clampedPct >= sourcePctPassing
    val rawVal = if (policy.isHigherBetter) {
        if (isPass) {
            targetPassing + ((clampedPct - sourcePctPassing) / 25.0) * (maxVal - targetPassing)
        } else {
            targetPassing - ((sourcePctPassing - clampedPct) / 75.0) * (targetPassing - minVal)
        }
    } else {
        if (isPass) {
            targetPassing - ((clampedPct - sourcePctPassing) / 25.0) * (targetPassing - minVal)
        } else {
            targetPassing + ((sourcePctPassing - clampedPct) / 75.0) * (maxVal - targetPassing)
        }
    }

    val bounded = rawVal.coerceIn(minVal, maxVal)
    val places = policy.decimalPlaces.coerceIn(0, 4)
    val factor = when (places) {
        0 -> 1.0
        1 -> 10.0
        2 -> 100.0
        3 -> 1000.0
        else -> 10000.0
    }
    val rounded = round(bounded * factor) / factor
    return PolicyScaleResult.Numeric(
        value = rounded,
        formatted = formatDecimalPlaces(rounded, places),
    )
}

/**
 * Normalizes a single submission score into 0–100% according to [scoreEntryMode].
 * Returns null for posts without valid `totalPoints` in `raw_points` mode.
 */
fun normalizeScoreToPercentage(
    points: Double?,
    totalPoints: Int?,
    scoreEntryMode: ClassGradingScoreMode,
    policy: StudentGradingPolicy? = null,
): Double? {
    if (points == null) return null
    return when (scoreEntryMode) {
        ClassGradingScoreMode.RawPoints -> {
            val total = totalPoints ?: return null
            if (total <= 0) return null
            ((points / total.toDouble()) * 100.0).coerceIn(0.0, 100.0)
        }
        ClassGradingScoreMode.Percentage -> {
            val total = totalPoints
            if (total == null || total == 100 || total <= 0) {
                points.coerceIn(0.0, 100.0)
            } else {
                ((points / total.toDouble()) * 100.0).coerceIn(0.0, 100.0)
            }
        }
        ClassGradingScoreMode.SchoolScale -> {
            val min = policy?.numericMin ?: 1.0
            val max = policy?.numericMax ?: 5.0
            val span = (max - min).coerceAtLeast(0.0001)
            val pct = if (policy?.isHigherBetter != false) {
                ((points - min) / span) * 100.0
            } else {
                ((max - points) / span) * 100.0
            }
            pct.coerceIn(0.0, 100.0)
        }
    }
}

data class ClassworkCategoryScoreEntry(
    val percentage: Double?,
    val isExcused: Boolean = false,
    val isMissingEligible: Boolean = false,
)

/**
 * Computes weighted overall percentage across [categories] following SPEC.md §4.2 exact step order:
 * 1. Skip excused entries (`isExcused == true`).
 * 2. Apply `treatMissingAsZero` BEFORE `dropLowest`.
 * 3. Drop lowest `dropLowestCount` entries when `dropLowestEnabled`.
 * 4. Re-normalize by `enteredWeightSum`; return null when `enteredWeightSum <= 0.0` (zero-weight guard).
 */
fun computeClassworkOverallPercentage(
    config: ClassGradingConfig,
    entriesByCategoryKey: Map<String, List<ClassworkCategoryScoreEntry>>,
): Double? {
    var weightedSum = 0.0
    var enteredWeightSum = 0.0

    for (category in config.categories) {
        if (category.weight <= 0.0) continue
        val entries = entriesByCategoryKey[category.key].orEmpty()
        val scores = mutableListOf<Double>()
        for (entry in entries) {
            if (entry.isExcused && config.allowExcused) continue
            val pct = entry.percentage
            if (pct != null) {
                scores += pct.coerceIn(0.0, 100.0)
            } else if (config.treatMissingAsZero && entry.isMissingEligible) {
                scores += 0.0
            }
        }
        if (config.dropLowestEnabled && category.dropLowestCount > 0 && scores.size > category.dropLowestCount) {
            val sorted = scores.sorted()
            val kept = sorted.drop(category.dropLowestCount)
            if (kept.isNotEmpty()) {
                weightedSum += kept.average() * category.weight
                enteredWeightSum += category.weight
            }
        } else if (scores.isNotEmpty()) {
            weightedSum += scores.average() * category.weight
            enteredWeightSum += category.weight
        }
    }

    if (enteredWeightSum <= 0.0) return null
    return round((weightedSum / enteredWeightSum) * 100.0) / 100.0
}

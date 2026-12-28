package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoSegmentedTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.Payment
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.StudentClassworkGradesSummary
import com.example.myapplication.portal.StudentGradingPolicy
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatDecimalPlaces
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.fetchStudentClassWorkspace
import com.example.myapplication.ui.portal.BarMeter
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.ProgressRing
import com.example.myapplication.ui.portal.ScreenHeader
import com.example.myapplication.ui.portal.SectionTitle
import com.example.myapplication.ui.portal.SemiCircleGauge
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.TicketHeroCard
import com.example.myapplication.ui.portal.buildBillingStatementPdfSpec
import com.example.myapplication.ui.portal.buildGradeSlipPdfSpec
import com.example.myapplication.ui.portal.buildReceiptPdfSpec
import com.example.myapplication.ui.portal.deriveInstitutionalEmail
import com.example.myapplication.ui.portal.formatMeetingDays
import com.example.myapplication.ui.portal.upcomingAssessmentFor
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.onHero
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

internal val PhilippineRatingScale: List<Double> =
    listOf(1.00, 1.25, 1.50, 1.75, 2.00, 2.25, 2.50, 2.75, 3.00, 5.00)

internal enum class GradeTrend { Improved, Steady, Declined, Pending }

private enum class GradesViewMode(val label: String) {
    ThisTerm("This Term"),
    Classwork("Classwork"),
    Checklist("Checklist"),
}

/** Compares midterm vs final using the active scale (`higherIsBetter = true` for 0–100% / 0.00–4.00, `false` for 1.00–5.00). */
internal fun computeGradeTrend(
    midtermRating: String,
    finalRating: String,
    higherIsBetter: Boolean = false,
): GradeTrend {
    val midterm = midtermRating.trim().toDoubleOrNull()
    val final = finalRating.trim().toDoubleOrNull()
    if (midterm == null || final == null) return GradeTrend.Pending
    return if (higherIsBetter) {
        when {
            final > midterm + 0.0001 -> GradeTrend.Improved
            final < midterm - 0.0001 -> GradeTrend.Declined
            else -> GradeTrend.Steady
        }
    } else {
        when {
            final < midterm - 0.0001 -> GradeTrend.Improved
            final > midterm + 0.0001 -> GradeTrend.Declined
            else -> GradeTrend.Steady
        }
    }
}

internal fun formatGradeDelta(
    midtermRating: String,
    finalRating: String,
    higherIsBetter: Boolean = false,
    decimalPlaces: Int = 2,
): String? {
    val midterm = midtermRating.trim().toDoubleOrNull() ?: return null
    val final = finalRating.trim().toDoubleOrNull() ?: return null
    return if (higherIsBetter) {
        when {
            final > midterm + 0.0001 -> "↑ ${formatDecimalPlaces(final - midterm, decimalPlaces)}"
            final < midterm - 0.0001 -> "↓ ${formatDecimalPlaces(midterm - final, decimalPlaces)}"
            else -> null
        }
    } else {
        when {
            final < midterm - 0.0001 -> "↑ ${formatDecimalPlaces(midterm - final, decimalPlaces)}"
            final > midterm + 0.0001 -> "↓ ${formatDecimalPlaces(final - midterm, decimalPlaces)}"
            else -> null
        }
    }
}

/**
 * Steps a rating (`stepDelta = -1` strengthens the grade: toward 1.00 on point scale, toward 100 on percent scale).
 */
internal fun stepRating(
    current: Double,
    stepDelta: Int,
    higherIsBetter: Boolean = false,
): Double {
    if (higherIsBetter) {
        return (current - stepDelta).coerceIn(0.0, 100.0)
    }
    val nearestIdx = PhilippineRatingScale.indices.minByOrNull { idx ->
        abs(PhilippineRatingScale[idx] - current)
    } ?: 0
    val nextIdx = (nearestIdx + stepDelta).coerceIn(0, PhilippineRatingScale.lastIndex)
    return PhilippineRatingScale[nextIdx]
}

internal fun computeSimulatedGpa(courses: List<Course>, overrides: Map<String, Double>): Double? {
    var totalUnits = 0
    var weighted = 0.0
    for (course in courses) {
        if (course.excludedFromGwa) continue
        val rating = overrides[course.code] ?: course.finalGrade.trim().toDoubleOrNull() ?: continue
        if (course.units <= 0) continue
        totalUnits += course.units
        weighted += course.units * rating
    }
    if (totalUnits == 0) return null
    return round(weighted / totalUnits * 100.0) / 100.0
}

internal fun academicStandingFor(
    gpa: Double?,
    higherIsBetter: Boolean = false,
    policy: StudentGradingPolicy? = null,
): String {
    if (gpa == null) return "In progress"
    if (policy != null) {
        return policy.evaluateStanding(policy.formatNumber(gpa))
    }
    return when {
        higherIsBetter -> when {
            gpa >= 90.0 -> "Dean's list"
            gpa >= 75.0 -> "Good standing"
            else -> "Academic watch"
        }
        gpa <= 1.75 -> "Dean's list"
        gpa <= 3.00 -> "Good standing"
        else -> "Academic watch"
    }
}

internal fun parsePesoAmount(formatted: String): Double {
    val cleaned = buildString {
        for (ch in formatted) {
            if (ch.isDigit() || ch == '.') append(ch)
        }
    }
    return (cleaned.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
}

internal fun buildGradeSummaryText(account: PortalAccount, data: StudentPortalData): String {
    val useArchive = !data.isEnrolledCurrentTerm && data.courses.isEmpty() && data.previousTermCourses.isNotEmpty()
    val targetCourses = if (useArchive) data.previousTermCourses else data.courses
    val targetTerm = if (useArchive) data.previousTermLabel ?: data.term else data.term
    val gpaText = data.formattedDisplayGwa ?: "In progress"
    val courseLines = targetCourses.joinToString("\n") { course ->
        val excludedSuffix = if (course.excludedFromGwa) " [Excluded from GWA]" else ""
        "• ${course.code} — ${course.title} (${course.units}u): ${course.finalGrade}$excludedSuffix"
    }
    return buildString {
        appendLine("KoAkademy Unofficial Grade Summary")
        appendLine("${account.name} · ${account.id}")
        appendLine("${data.program} (${data.section}) · $targetTerm")
        appendLine("${if (data.isDisplayingOverallGwa) "Overall GWA" else "Term GWA"}: $gpaText (${data.displayAcademicStanding})")
        appendLine()
        append(courseLines)
    }
}

internal fun buildBillingSummaryText(account: PortalAccount, data: StudentPortalData): String {
    val feeLines = data.fees.joinToString("\n") { fee ->
        "• ${fee.label}: ${fee.amount}"
    }
    return buildString {
        appendLine("KoAkademy Billing Statement")
        appendLine("${account.name} · ${account.id}")
        appendLine(data.term)
        appendLine()
        appendLine("Assessed: ${formatMoney(data.tuitionTotal)}")
        appendLine("Paid: ${formatMoney(data.tuitionPaid)}")
        appendLine("Remaining balance: ${data.tuitionBalance} (${data.tuitionDue})")
        appendLine()
        appendLine("Fee breakdown:")
        append(feeLines)
    }
}

internal fun buildReceiptShareText(
    account: PortalAccount,
    payment: Payment,
    term: String,
): String = buildString {
    appendLine("KoAkademy Payment Receipt")
    appendLine("Student: ${account.name} · ${account.id}")
    appendLine("Term: $term")
    appendLine("Reference: ${payment.reference}")
    appendLine("Method: ${payment.method}")
    appendLine("Date posted: ${payment.date}")
    append("Amount paid: ${payment.amount}")
}

/**
 * Streamlined Grades screen: compact header + PDF slip pill, immediate This Term | Checklist switch,
 * single slim GWA summary strip, and collapsed-by-default course grades visible above the fold.
 */
@Composable
fun StudentGradesScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    account: PortalAccount = PortalDirectory.resolve("2024-00123"),
    onOpenAlumniServices: (() -> Unit)? = null,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    onOpenClassWorkspace: ((Long, Long?) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    val isGraduated = data.isGraduated
    val isHistoricalTerm = !data.isEnrolledCurrentTerm
    val activeCourses = remember(data.courses, data.previousTermCourses, isHistoricalTerm) {
        if (isHistoricalTerm && data.courses.isEmpty()) data.previousTermCourses else data.courses
    }
    val showClassworkTab = !isGraduated &&
        !isHistoricalTerm &&
        institution.supports(KoCapabilities.LMS_CLASSROOM) &&
        activeCourses.any { it.id != null }

    var mode by rememberSaveable(isHistoricalTerm, data.checklist.isEmpty) {
        mutableStateOf(
            if (isHistoricalTerm && !data.checklist.isEmpty) GradesViewMode.Checklist else GradesViewMode.ThisTerm,
        )
    }
    val orderedModes = remember(isGraduated, showClassworkTab) {
        when {
            isGraduated -> listOf(GradesViewMode.Checklist, GradesViewMode.ThisTerm)
            showClassworkTab -> listOf(GradesViewMode.ThisTerm, GradesViewMode.Classwork, GradesViewMode.Checklist)
            else -> listOf(GradesViewMode.ThisTerm, GradesViewMode.Checklist)
        }
    }
    var expandedCode by rememberSaveable { mutableStateOf<String?>(null) }
    val policy = data.gradingPolicy
    val higherIsBetter = data.isHigherBetterGrading
    val decimalPlaces = data.activeDecimalPlaces
    val activeUnits = remember(data.units, activeCourses, isHistoricalTerm) {
        if (isHistoricalTerm && data.courses.isEmpty()) activeCourses.sumOf { it.units } else data.units
    }

    var classworkSummaries by remember(activeCourses, institution.serverUrl, authToken) {
        mutableStateOf<Map<Long, StudentClassworkGradesSummary?>>(emptyMap())
    }
    var loadingClasswork by remember(activeCourses) { mutableStateOf(false) }

    LaunchedEffect(mode, showClassworkTab, activeCourses, institution.isDemo, institution.serverUrl, authToken) {
        if (mode != GradesViewMode.Classwork || !showClassworkTab) return@LaunchedEffect
        val token = authToken?.takeIf { it.isNotBlank() }
        if (institution.isDemo) {
            classworkSummaries = activeCourses.mapNotNull { c ->
                val cid = c.id ?: return@mapNotNull null
                val ws = SampleStudentClasswork.sampleWorkspace(cid, data)
                cid to ws.classworkGrades
            }.toMap()
            return@LaunchedEffect
        }
        if (institution.serverUrl.isBlank() || token == null) return@LaunchedEffect
        loadingClasswork = true
        val loaded = linkedMapOf<Long, StudentClassworkGradesSummary?>()
        activeCourses.forEach { course ->
            val cid = course.id ?: return@forEach
            when (val res = fetchStudentClassWorkspace(institution.serverUrl, token, cid)) {
                is KoApiResult.Success -> loaded[cid] = res.value.classworkGrades
                is KoApiResult.Failure -> Unit
            }
        }
        classworkSummaries = loaded
        loadingClasswork = false
    }

    PortalPage(innerPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isGraduated) "Records" else "Grades",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
                Text(
                    text = when {
                        isGraduated -> {
                            val classLabel = data.effectiveAlumniProfile?.classLabel ?: "Alumni"
                            if (!data.checklist.isEmpty && data.checklist.summary.completedUnits > 0) {
                                "$classLabel · ${data.checklist.summary.completedUnits} units completed"
                            } else {
                                "$classLabel · Permanent academic archive"
                            }
                        }
                        isHistoricalTerm -> "${data.previousTermLabel ?: data.termShort} · $activeUnits units"
                        else -> "${data.termShort} · ${data.units} units"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            KoButton(
                text = "PDF slip",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    platformActions.exportAndSharePdf(
                        buildGradeSlipPdfSpec(account, data),
                    )
                },
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Small,
                leadingIcon = Icons.Outlined.PictureAsPdf,
            )
        }

        KoSegmentedTrack(
            items = orderedModes,
            selected = mode,
            onSelect = { mode = it },
            label = {
                when {
                    it == GradesViewMode.ThisTerm && isGraduated -> "Term Archive"
                    it == GradesViewMode.ThisTerm && isHistoricalTerm -> "Last Term"
                    else -> it.label
                }
            },
        )

        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                (
                    fadeIn(tween(240)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 340f,
                            ),
                        ) { fullHeight -> (fullHeight / 18).coerceAtMost(56) }
                    ) togetherWith fadeOut(tween(130))
            },
            label = "gradesViewMode",
        ) { currentMode ->
            when (currentMode) {
                GradesViewMode.ThisTerm -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isHistoricalTerm && activeCourses.isNotEmpty()) {
                            InfoNote(
                                if (isGraduated) {
                                    "Showing archived subjects from ${data.previousTermLabel ?: "your final completed term"}."
                                } else {
                                    "Showing archived grades from ${data.previousTermLabel ?: "your last completed term"}. You are not enrolled for ${data.term}."
                                },
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = NotchShape,
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = when {
                                                data.isDisplayingOverallGwa -> "Overall GWA"
                                                isHistoricalTerm || data.termGwaIsHistorical -> "Last Term GWA"
                                                else -> "Term GWA"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = data.formattedDisplayGwa ?: "—",
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.primary,
                                            )
                                            val standing = data.displayAcademicStanding
                                            StatusPill(
                                                text = standing,
                                                tone = when (standing) {
                                                    "Dean's list" -> StatusTone.Primary
                                                    "Good standing" -> StatusTone.Success
                                                    "Academic watch" -> StatusTone.Error
                                                    else -> StatusTone.Neutral
                                                },
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = if (data.isDisplayingOverallGwa && !data.checklist.isEmpty) {
                                                "${data.checklist.summary.completedUnits}/${data.checklist.summary.totalUnits} units"
                                            } else {
                                                "${activeCourses.size} courses · ${activeUnits}u"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.onSurface,
                                        )
                                        Text(
                                            text = "${data.gradingScaleLabel} scale",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                                val gwaProgress = policy?.normalizedProgress(data.formattedDisplayGwa)
                                    ?: data.displayGwaOrNull?.let { avg ->
                                        ratingProgress(avg, higherIsBetter = higherIsBetter, policy = policy)
                                    }
                                if (gwaProgress != null) {
                                    KoProgressTrack(
                                        progress = gwaProgress,
                                        color = colors.primary,
                                        trackColor = colors.surfaceContainerHighest,
                                    )
                                }
                            }
                        }

                        if (activeCourses.isEmpty()) {
                            InfoNote(
                                if (isHistoricalTerm) {
                                    "No completed term grades on file yet. Switch to Checklist to view your curriculum."
                                } else {
                                    "No enrolled courses for the current term yet."
                                },
                            )
                        } else {
                            GroupedCard {
                                activeCourses.forEachIndexed { index, course ->
                                    if (index > 0) {
                                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                                    }
                                    ExpandableCourseGradeRow(
                                        course = course,
                                        policy = policy,
                                        higherIsBetter = higherIsBetter,
                                        decimalPlaces = decimalPlaces,
                                        isHistorical = isHistoricalTerm,
                                        expanded = expandedCode == course.code,
                                        onToggle = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            expandedCode = if (expandedCode == course.code) null else course.code
                                        },
                                        onOpenClasswork = if (!isHistoricalTerm && course.id != null && onOpenClassWorkspace != null && institution.supports(KoCapabilities.LMS_CLASSROOM)) {
                                            { onOpenClassWorkspace(course.id!!, null) }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                GradesViewMode.Classwork -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoNote(
                            "Formative classwork standings from your instructors. Official term grades released by the Registrar appear in This Term.",
                        )
                        if (loadingClasswork && classworkSummaries.isEmpty()) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        activeCourses.forEach { course ->
                            val cid = course.id
                            val summary = cid?.let { classworkSummaries[it] }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                                onClick = {
                                    if (cid != null) onOpenClassWorkspace?.invoke(cid, null)
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = course.code,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primary,
                                            )
                                            Text(
                                                text = course.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        val pct = summary?.overallPercentage
                                        val proposed = summary?.proposedGrade
                                        if (pct != null || !proposed.isNullOrBlank()) {
                                            StatusPill(
                                                text = buildString {
                                                    if (!proposed.isNullOrBlank()) append(proposed)
                                                    if (pct != null) {
                                                        if (isNotEmpty()) append(" · ")
                                                        append("${formatDecimalPlaces(pct, 1)}%")
                                                    }
                                                },
                                                tone = StatusTone.Primary,
                                            )
                                        } else {
                                            StatusPill(text = "View classwork", tone = StatusTone.Neutral)
                                        }
                                    }
                                    if (summary != null && summary.categories.isNotEmpty()) {
                                        summary.categories.forEach { cat ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "${cat.label} (${formatDecimalPlaces(cat.weight, 0)}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = cat.percentage?.let { "${formatDecimalPlaces(it, 1)}%" }
                                                        ?: "${cat.gradedCount}/${cat.totalCount} graded",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.onSurface,
                                                )
                                            }
                                        }
                                    } else if (summary != null && !summary.enabled) {
                                        Text(
                                            text = "Grade visibility is disabled for this class.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                GradesViewMode.Checklist -> {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        StudentChecklistView(checklist = data.checklist)
                        if (isGraduated && onOpenAlumniServices != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Need an official dry-sealed TOR?",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                            color = colors.onSurface,
                                        )
                                        Text(
                                            text = "Request certified copies directly from the Registrar.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    KoButton(
                                        text = "Services",
                                        onClick = onOpenAlumniServices,
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMetricTile(
    label: String,
    value: String,
    accent: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = if (accent) colors.primary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandableCourseGradeRow(
    course: Course,
    policy: StudentGradingPolicy?,
    higherIsBetter: Boolean,
    decimalPlaces: Int,
    isHistorical: Boolean = false,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenClasswork: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val displayGrade = if (policy?.isSymbolScale == true) {
        course.gradeSymbol?.takeIf { it.isNotBlank() } ?: course.finalGrade
    } else {
        course.finalGrade
    }
    val progress = policy?.normalizedProgress(displayGrade)
        ?: displayGrade.trim().toDoubleOrNull()?.let {
            ratingProgress(it, higherIsBetter = higherIsBetter, policy = policy)
        }
    val standing = policy?.evaluateStanding(displayGrade)
        ?: academicStandingFor(displayGrade.trim().toDoubleOrNull(), higherIsBetter = higherIsBetter, policy = policy)

    val badgeColors = when {
        course.gradeOutcome.equals("fail", ignoreCase = true) || standing == "Academic watch" ->
            colors.errorContainer to colors.onErrorContainer
        standing == "Dean's list" || (progress != null && progress >= 0.80f) ->
            colors.primaryContainer to colors.onPrimaryContainer
        progress != null && progress >= 0.55f ->
            colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.surfaceContainerHigh to colors.onSurface
    }
    val showDelta = policy?.isSymbolScale != true
    val trend = if (showDelta) computeGradeTrend(course.midtermRating, course.finalRating, higherIsBetter) else GradeTrend.Pending
    val deltaText = if (showDelta) formatGradeDelta(course.midtermRating, course.finalRating, higherIsBetter, decimalPlaces) else null
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = KoMotion.spatial,
        label = "gradeExpand",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .animateContentSize()
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = SquircleShape,
                color = badgeColors.first,
                contentColor = badgeColors.second,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = displayGrade,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = course.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Text(
                        text = " · ${course.units}u",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (course.excludedFromGwa) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        ) {
                            Text(
                                text = "Excl. GWA",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (deltaText != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (trend == GradeTrend.Improved) {
                                colors.primaryContainer
                            } else {
                                colors.errorContainer
                            },
                            contentColor = if (trend == GradeTrend.Improved) {
                                colors.onPrimaryContainer
                            } else {
                                colors.onErrorContainer
                            },
                        ) {
                            Text(
                                text = deltaText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse details" else "Expand details",
                tint = colors.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation),
            )
        }

        AnimatedVisibility(visible = expanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val componentStats = remember(course, policy) {
                        if (policy != null && policy.components.isNotEmpty()) {
                            policy.components.sortedBy { it.sortOrder }.map { comp ->
                                val raw = course.components[comp.key] ?: when (comp.key.lowercase()) {
                                    "midterm" -> course.midtermRating.takeIf { it != "—" }
                                    "final", "finals" -> course.finalRating.takeIf { it != "—" }
                                    else -> null
                                }
                                comp.label to (raw ?: "—")
                            }
                        } else if (course.components.isNotEmpty()) {
                            course.components.entries.map { (k, v) ->
                                k.replaceFirstChar { it.uppercaseChar() } to (v ?: "—")
                            }
                        } else {
                            listOf(
                                "Midterm" to course.midtermRating,
                                "Final" to course.finalRating,
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        componentStats.forEach { (label, valText) ->
                            GradeMicroStat(label = label, value = valText)
                        }
                        val sym = course.gradeSymbol
                        if (sym != null && sym != displayGrade) {
                            GradeMicroStat(label = "Symbol", value = sym)
                        }
                        course.gradeQualityPoints?.let { qp ->
                            GradeMicroStat(label = "Quality pts", value = formatDecimalPlaces(qp, decimalPlaces))
                        }
                        GradeMicroStat(label = "Attendance", value = "${course.attendancePercent}%")
                    }

                    if (progress != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Grade standing",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = standing,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                            }
                            BarMeter(progress = progress, height = 6.dp)
                        }
                    }

                    if (!course.gradeOutcome.isNullOrBlank() || !course.remarks.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            course.gradeOutcome?.takeIf { it.isNotBlank() }?.let { outcome ->
                                StatusPill(
                                    text = outcome.replaceFirstChar { it.uppercaseChar() },
                                    tone = when (outcome.lowercase()) {
                                        "pass", "passed" -> StatusTone.Success
                                        "fail", "failed" -> StatusTone.Error
                                        else -> StatusTone.Neutral
                                    },
                                )
                            }
                            course.remarks?.takeIf { it.isNotBlank() }?.let { rem ->
                                Text(
                                    text = rem,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    if (onOpenClasswork != null) {
                        KoButton(
                            text = "Open Classwork",
                            onClick = onOpenClasswork,
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            leadingIcon = Icons.AutoMirrored.Outlined.Assignment,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else if (!isHistorical) {
                        val upcoming = upcomingAssessmentFor(course.code)
                        StatusPill(
                            text = "Next: ${upcoming.title} · ${upcoming.dueLabel}",
                            tone = StatusTone.Warning,
                        )
                    }

                    val room = course.sessions.firstOrNull()?.room
                    val meta = listOfNotNull(
                        course.instructor,
                        formatMeetingDays(course.sessions),
                        room,
                    ).joinToString(" · ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        val actionCtx = rememberPlatformActions()
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                            onClick = {
                                actionCtx.openEmail(
                                    email = deriveInstitutionalEmail(course.instructor),
                                    subject = "${course.code} — Grade / Course Inquiry",
                                )
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MailOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Email",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeMicroStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

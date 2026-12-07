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
import com.example.myapplication.portal.StudentPortalData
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
    Checklist("Checklist"),
}

/** Compares midterm vs final using the active scale (`higherIsBetter = true` for 0–100%, `false` for 1.00–5.00). */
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
            final > midterm + 0.001 -> GradeTrend.Improved
            final < midterm - 0.001 -> GradeTrend.Declined
            else -> GradeTrend.Steady
        }
    } else {
        when {
            final < midterm - 0.001 -> GradeTrend.Improved
            final > midterm + 0.001 -> GradeTrend.Declined
            else -> GradeTrend.Steady
        }
    }
}

internal fun formatGradeDelta(
    midtermRating: String,
    finalRating: String,
    higherIsBetter: Boolean = false,
): String? {
    val midterm = midtermRating.trim().toDoubleOrNull() ?: return null
    val final = finalRating.trim().toDoubleOrNull() ?: return null
    return if (higherIsBetter) {
        when {
            final > midterm + 0.001 -> "↑ ${formatRating(final - midterm)}"
            final < midterm - 0.001 -> "↓ ${formatRating(midterm - final)}"
            else -> null
        }
    } else {
        when {
            final < midterm - 0.001 -> "↑ ${formatRating(midterm - final)}"
            final > midterm + 0.001 -> "↓ ${formatRating(final - midterm)}"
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
): String = when {
    gpa == null -> "In progress"
    higherIsBetter -> when {
        gpa >= 90.0 -> "Dean's list"
        gpa >= 75.0 -> "Good standing"
        else -> "Academic watch"
    }
    gpa <= 1.75 -> "Dean's list"
    gpa <= 3.00 -> "Good standing"
    else -> "Academic watch"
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
 * Redesigned Grades screen: perforated academic standing ticket, concise summary metrics,
 * tap-to-expand course rows with midterm-to-final progression badges, curriculum checklist,
 * and native grade slip sharing.
 */
@Composable
fun StudentGradesScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    account: PortalAccount = PortalDirectory.resolve("2024-00123"),
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    val isHistoricalTerm = !data.isEnrolledCurrentTerm
    val activeCourses = remember(data.courses, data.previousTermCourses, isHistoricalTerm) {
        if (isHistoricalTerm && data.courses.isEmpty()) data.previousTermCourses else data.courses
    }
    var mode by rememberSaveable(isHistoricalTerm, data.checklist.isEmpty) {
        mutableStateOf(
            if (isHistoricalTerm && !data.checklist.isEmpty) GradesViewMode.Checklist else GradesViewMode.ThisTerm,
        )
    }
    var improvedOnly by rememberSaveable { mutableStateOf(false) }
    var expandedCode by rememberSaveable { mutableStateOf<String?>(activeCourses.firstOrNull()?.code) }

    val higherIsBetter = data.isHigherBetterGrading
    val displayGpa = data.displayGwaOrNull
    val improvedCount = remember(activeCourses, higherIsBetter) {
        activeCourses.count { computeGradeTrend(it.midtermRating, it.finalRating, higherIsBetter) == GradeTrend.Improved }
    }
    val bestRating = remember(activeCourses, higherIsBetter) {
        val numericGrades = activeCourses.mapNotNull { it.finalGrade.trim().toDoubleOrNull() }
        val best = if (higherIsBetter) numericGrades.maxOrNull() else numericGrades.minOrNull()
        best?.let(::formatRating) ?: "—"
    }
    val avgAttendance = remember(activeCourses) {
        if (activeCourses.isEmpty()) 0 else (activeCourses.sumOf { it.attendancePercent }.toFloat() / activeCourses.size).roundToInt()
    }
    val activeUnits = remember(data.units, activeCourses, isHistoricalTerm) {
        if (isHistoricalTerm && data.courses.isEmpty()) activeCourses.sumOf { it.units } else data.units
    }

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = if (isHistoricalTerm) "Academic archive" else "Academic standing",
            title = "Grades",
            subtitle = if (isHistoricalTerm) {
                "${data.program} · ${data.previousTermLabel ?: data.termShort}"
            } else {
                "${data.program} · ${data.section} · ${data.termShort}"
            },
        )

        TicketHeroCard(
            topContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                data.isDisplayingOverallGwa && !data.checklist.isEmpty ->
                                    "Overall GWA · ${data.checklist.summary.completedUnits}/${data.checklist.summary.totalUnits} units"
                                isHistoricalTerm || data.termGwaIsHistorical ->
                                    "Last Completed Term · $activeUnits units"
                                else ->
                                    "Term GWA · ${data.units} units"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = onHero.copy(alpha = 0.82f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = data.displayAcademicStanding,
                            style = MaterialTheme.typography.headlineMedium,
                            color = onHero,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                data.isDisplayingOverallGwa && !data.checklist.isEmpty ->
                                    "${data.checklist.summary.completedSubjects}/${data.checklist.summary.totalSubjects} subjects completed · ${data.gradingScaleLabel}"
                                isHistoricalTerm ->
                                    "${activeCourses.size} archived subject${if (activeCourses.size == 1) "" else "s"} · ${data.gradingScaleLabel}"
                                else ->
                                    "${data.courses.size} enrolled courses · ${data.gradingScaleLabel}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = onHero.copy(alpha = 0.8f),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    SemiCircleGauge(
                        progress = displayGpa?.let { ratingProgress(it, higherIsBetter) } ?: 0f,
                        valueText = data.formattedDisplayGwa ?: "—",
                        caption = if (data.isDisplayingOverallGwa) "OVERALL" else "GWA",
                        color = onHero,
                        trackColor = onHero.copy(alpha = 0.24f),
                        modifier = Modifier.width(116.dp),
                    )
                }
            },
            bottomContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val bottomLeftText = when {
                        bestRating != "—" -> "Best $bestRating · Avg att. $avgAttendance%"
                        data.isDisplayingOverallGwa && !data.checklist.isEmpty ->
                            "${data.checklist.summary.progressPercentage.roundToInt()}% curriculum progress"
                        activeCourses.isNotEmpty() -> "${activeCourses.size} subjects · Avg att. $avgAttendance%"
                        else -> "Academic archive"
                    }
                    Text(
                        text = bottomLeftText,
                        style = MaterialTheme.typography.labelMedium,
                        color = onHero.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = onHero.copy(alpha = 0.16f),
                        contentColor = onHero,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            platformActions.exportAndSharePdf(
                                buildGradeSlipPdfSpec(account, data),
                            )
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "PDF slip",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            },
        )

        AnimatedVisibility(
            visible = mode != GradesViewMode.Checklist,
            enter = fadeIn(tween(200)) + expandVertically(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
            ),
            exit = fadeOut(tween(130)) + shrinkVertically(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 440f),
            ),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompactMetricTile(
                        label = "Improved",
                        value = "$improvedCount up",
                        accent = improvedCount > 0,
                        modifier = Modifier.weight(1f),
                    )
                    CompactMetricTile(
                        label = "Best mark",
                        value = bestRating,
                        accent = false,
                        modifier = Modifier.weight(1f),
                    )
                    CompactMetricTile(
                        label = "Attendance",
                        value = "$avgAttendance%",
                        accent = false,
                        modifier = Modifier.weight(1f),
                    )
                }

                val checklistSummary = data.checklist.summary
                val hasChecklist = !data.checklist.isEmpty && checklistSummary.totalUnits > 0
                val completedUnits = if (hasChecklist) checklistSummary.completedUnits else 0
                val totalDegreeUnits = if (hasChecklist) checklistSummary.totalUnits else data.units
                val inProgressUnits = if (hasChecklist) checklistSummary.inProgressUnits else data.units
                val progressPercent = if (hasChecklist) {
                    checklistSummary.progressPercentage.roundToInt()
                } else {
                    0
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mode = GradesViewMode.Checklist
                    },
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${data.program} progress",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (hasChecklist) {
                                    "$completedUnits / $totalDegreeUnits units"
                                } else {
                                    "${data.units}u this term"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Open curriculum checklist",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        KoProgressTrack(
                            progress = if (hasChecklist) data.checklist.progressFraction else 0f,
                            color = colors.primary,
                            trackColor = colors.surfaceContainerHighest,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (hasChecklist) {
                                val ongoingSuffix = if (inProgressUnits > 0) " · +${inProgressUnits}u in progress" else ""
                                "$progressPercent% completed · ${checklistSummary.completedSubjects}/${checklistSummary.totalSubjects} subjects finished$ongoingSuffix"
                            } else {
                                "Tap to view curriculum checklist · ${activeCourses.size} subject${if (activeCourses.size == 1) "" else "s"}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        KoSegmentedTrack(
            items = GradesViewMode.entries,
            selected = mode,
            onSelect = { mode = it },
            label = { if (it == GradesViewMode.ThisTerm && isHistoricalTerm) "Last Term" else it.label },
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
                    val displayedCourses = remember(activeCourses, improvedOnly, higherIsBetter) {
                        if (improvedOnly) {
                            activeCourses.filter {
                                computeGradeTrend(it.midtermRating, it.finalRating, higherIsBetter) == GradeTrend.Improved
                            }
                        } else {
                            activeCourses
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isHistoricalTerm && activeCourses.isNotEmpty()) {
                            InfoNote(
                                "Showing archived grades from ${data.previousTermLabel ?: "your last completed term"}. You are not enrolled for ${data.term}.",
                            )
                        }
                        if (improvedCount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KoMorphChip(
                                    label = "All",
                                    selected = !improvedOnly,
                                    onClick = { improvedOnly = false },
                                    count = activeCourses.size,
                                )
                                KoMorphChip(
                                    label = "Improved",
                                    selected = improvedOnly,
                                    onClick = { improvedOnly = true },
                                    count = improvedCount,
                                )
                            }
                        }

                        if (displayedCourses.isEmpty()) {
                            InfoNote(
                                if (improvedOnly) {
                                    "No courses show an upward change from midterm to final yet."
                                } else if (isHistoricalTerm) {
                                    "No completed term grades on file yet. Switch to Checklist to view your curriculum."
                                } else {
                                    "No enrolled courses for the current term yet."
                                },
                            )
                        } else {
                            GroupedCard {
                                displayedCourses.forEachIndexed { index, course ->
                                    if (index > 0) {
                                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                                    }
                                    ExpandableCourseGradeRow(
                                        course = course,
                                        higherIsBetter = higherIsBetter,
                                        expanded = expandedCode == course.code,
                                        onToggle = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            expandedCode = if (expandedCode == course.code) null else course.code
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                GradesViewMode.Checklist -> {
                    StudentChecklistView(checklist = data.checklist)
                }
            }
        }

        val scaleNote = if (!data.checklist.isEmpty) {
            "Checklist grades reflect published registrar records (${data.gradingScaleLabel} scale). GWA is weighted by subject units. Registrar grade review window is five days after posting."
        } else if (higherIsBetter) {
            "Grades follow the ${data.gradingScaleLabel} scale where higher scores are better. GWA is weighted by subject units. Registrar grade review window is five days after posting."
        } else {
            "Ratings follow the ${data.gradingScaleLabel} scale where 1.00 is highest. GWA is weighted by subject units. Registrar grade review window is five days after posting."
        }
        InfoNote(scaleNote)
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

@Composable
private fun ExpandableCourseGradeRow(
    course: Course,
    higherIsBetter: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val numericFinal = course.finalGrade.trim().toDoubleOrNull()
    val badgeColors = when {
        numericFinal == null -> colors.surfaceContainerHigh to colors.onSurface
        higherIsBetter && numericFinal >= 90.0 -> colors.primaryContainer to colors.onPrimaryContainer
        higherIsBetter && numericFinal >= 80.0 -> colors.secondaryContainer to colors.onSecondaryContainer
        higherIsBetter && numericFinal < 75.0 -> colors.errorContainer to colors.onErrorContainer
        !higherIsBetter && numericFinal <= 1.50 -> colors.primaryContainer to colors.onPrimaryContainer
        !higherIsBetter && numericFinal <= 2.00 -> colors.secondaryContainer to colors.onSecondaryContainer
        !higherIsBetter && numericFinal > 3.00 -> colors.errorContainer to colors.onErrorContainer
        else -> colors.surfaceContainerHigh to colors.onSurface
    }
    val trend = computeGradeTrend(course.midtermRating, course.finalRating, higherIsBetter)
    val deltaText = formatGradeDelta(course.midtermRating, course.finalRating, higherIsBetter)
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
                modifier = Modifier.size(46.dp),
                shape = SquircleShape,
                color = badgeColors.first,
                contentColor = badgeColors.second,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = course.finalGrade,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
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
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        GradeMicroStat(label = "Midterm", value = course.midtermRating)
                        GradeMicroStat(label = "Final", value = course.finalRating)
                        GradeMicroStat(label = "Attendance", value = "${course.attendancePercent}%")
                    }
                    Spacer(Modifier.height(10.dp))
                    BarMeter(progress = course.attendancePercent / 100f, height = 6.dp)
                    Spacer(Modifier.height(10.dp))
                    val upcoming = upcomingAssessmentFor(course.code)
                    StatusPill(
                        text = "Next: ${upcoming.title} · ${upcoming.dueLabel}",
                        tone = StatusTone.Warning,
                    )
                    Spacer(Modifier.height(10.dp))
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

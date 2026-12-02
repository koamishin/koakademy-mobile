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
    WhatIf("What-If"),
}

/** Compares midterm vs final on the Philippine 1.00-5.00 scale (lower is better). */
internal fun computeGradeTrend(midtermRating: String, finalRating: String): GradeTrend {
    val midterm = midtermRating.trim().toDoubleOrNull()
    val final = finalRating.trim().toDoubleOrNull()
    if (midterm == null || final == null) return GradeTrend.Pending
    return when {
        final < midterm - 0.001 -> GradeTrend.Improved
        final > midterm + 0.001 -> GradeTrend.Declined
        else -> GradeTrend.Steady
    }
}

internal fun formatGradeDelta(midtermRating: String, finalRating: String): String? {
    val midterm = midtermRating.trim().toDoubleOrNull() ?: return null
    val final = finalRating.trim().toDoubleOrNull() ?: return null
    return when {
        final < midterm - 0.001 -> "↑ ${formatRating(midterm - final)}"
        final > midterm + 0.001 -> "↓ ${formatRating(final - midterm)}"
        else -> null
    }
}

/** Moves along the Philippine 1.00–5.00 step table (`stepDelta = -1` strengthens toward 1.00). */
internal fun stepRating(current: Double, stepDelta: Int): Double {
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
        val rating = overrides[course.code] ?: course.finalGrade.trim().toDoubleOrNull() ?: continue
        if (course.units <= 0) continue
        totalUnits += course.units
        weighted += course.units * rating
    }
    if (totalUnits == 0) return null
    return round(weighted / totalUnits * 100.0) / 100.0
}

internal fun academicStandingFor(gpa: Double?): String = when {
    gpa == null -> "In progress"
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
    val gpaText = data.gpaOrNull?.let(::formatRating) ?: "In progress"
    val courseLines = data.courses.joinToString("\n") { course ->
        "• ${course.code} — ${course.title} (${course.units}u): ${course.finalGrade}"
    }
    return buildString {
        appendLine("KoAkademy Unofficial Grade Summary")
        appendLine("${account.name} · ${account.id}")
        appendLine("${data.program} (${data.section}) · ${data.term}")
        appendLine("Term GWA: $gpaText (${data.academicStanding})")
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
 * tap-to-expand course rows with midterm-to-final progression badges, an interactive
 * What-If GWA simulator, and native grade slip sharing.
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

    var mode by rememberSaveable { mutableStateOf(GradesViewMode.ThisTerm) }
    var improvedOnly by rememberSaveable { mutableStateOf(false) }
    var expandedCode by rememberSaveable { mutableStateOf<String?>(data.courses.firstOrNull()?.code) }
    var simulatedOverrides by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    val gpa = data.gpaOrNull
    val improvedCount = remember(data.courses) {
        data.courses.count { computeGradeTrend(it.midtermRating, it.finalRating) == GradeTrend.Improved }
    }
    val bestRating = remember(data.courses) {
        data.courses.mapNotNull { it.finalGrade.trim().toDoubleOrNull() }.minOrNull()?.let(::formatRating) ?: "—"
    }
    val avgAttendance = remember(data.courses) {
        if (data.courses.isEmpty()) 0 else (data.courses.sumOf { it.attendancePercent }.toFloat() / data.courses.size).roundToInt()
    }

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = "Academic standing",
            title = "Grades",
            subtitle = "${data.program} · ${data.section} · ${data.termShort}",
        )

        TicketHeroCard(
            topContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Term GWA · ${data.units} units",
                            style = MaterialTheme.typography.labelMedium,
                            color = onHero.copy(alpha = 0.82f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = data.academicStanding,
                            style = MaterialTheme.typography.headlineMedium,
                            color = onHero,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${data.courses.size} enrolled courses · 1.00–5.00",
                            style = MaterialTheme.typography.bodySmall,
                            color = onHero.copy(alpha = 0.8f),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    SemiCircleGauge(
                        progress = gpa?.let(::ratingProgress) ?: 0f,
                        valueText = gpa?.let(::formatRating) ?: "—",
                        caption = "GWA",
                        color = onHero,
                        trackColor = onHero.copy(alpha = 0.24f),
                        modifier = Modifier.width(116.dp),
                    )
                }
            },
            bottomContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Best $bestRating · Avg att. $avgAttendance%",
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
                                "$progressPercent% completed · ${checklistSummary.completedSubjects}/${checklistSummary.totalSubjects} subjects finished · +${inProgressUnits}u in progress"
                            } else {
                                "Tap to view curriculum checklist · ${data.courses.size} enrolled this term"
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
            label = { it.label },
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
                    val displayedCourses = remember(data.courses, improvedOnly) {
                        if (improvedOnly) {
                            data.courses.filter {
                                computeGradeTrend(it.midtermRating, it.finalRating) == GradeTrend.Improved
                            }
                        } else {
                            data.courses
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    count = data.courses.size,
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

                GradesViewMode.WhatIf -> {
                    val projected = computeSimulatedGpa(data.courses, simulatedOverrides)
                    val delta = if (gpa != null && projected != null) gpa - projected else 0.0
                    val deltaText = when {
                        delta > 0.005 -> "${formatRating(delta)} stronger"
                        delta < -0.005 -> "${formatRating(-delta)} lower"
                        else -> "Baseline GWA"
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Projected GWA",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSecondaryContainer.copy(alpha = 0.8f),
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = projected?.let(::formatRating) ?: "—",
                                            style = MaterialTheme.typography.headlineLarge,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        StatusPill(
                                            text = academicStandingFor(projected),
                                            tone = StatusTone.Primary,
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = deltaText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSecondaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                                if (simulatedOverrides.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            simulatedOverrides = emptyMap()
                                        },
                                    ) {
                                        Text("Reset")
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Tap − to test a higher grade (1.00 is best).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )

                        GroupedCard {
                            data.courses.forEachIndexed { index, course ->
                                if (index > 0) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                                }
                                val baseRating = course.finalGrade.trim().toDoubleOrNull() ?: 2.00
                                val activeRating = simulatedOverrides[course.code] ?: baseRating
                                val isChanged = course.code in simulatedOverrides
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${course.code} · ${course.units}u",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isChanged) colors.primary else colors.onSurfaceVariant,
                                        )
                                        Text(
                                            text = course.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    RatingStepper(
                                        rating = activeRating,
                                        highlighted = isChanged,
                                        onImprove = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = stepRating(activeRating, -1)
                                            simulatedOverrides = if (abs(next - baseRating) < 0.001) {
                                                simulatedOverrides - course.code
                                            } else {
                                                simulatedOverrides + (course.code to next)
                                            }
                                        },
                                        onLower = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = stepRating(activeRating, +1)
                                            simulatedOverrides = if (abs(next - baseRating) < 0.001) {
                                                simulatedOverrides - course.code
                                            } else {
                                                simulatedOverrides + (course.code to next)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val scaleNote = if (!data.checklist.isEmpty) {
            "Checklist grades reflect published registrar records (${data.checklist.grading.scaleLabel} scale). Registrar grade review window is five days after posting."
        } else {
            "Ratings follow the 1.00–5.00 scale where 1.00 is highest. Registrar grade review window is five days after posting."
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
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val numericFinal = course.finalGrade.trim().toDoubleOrNull()
    val badgeColors = when {
        numericFinal != null && numericFinal <= 1.50 -> colors.primaryContainer to colors.onPrimaryContainer
        numericFinal != null && numericFinal <= 2.00 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.surfaceContainerHigh to colors.onSurface
    }
    val trend = computeGradeTrend(course.midtermRating, course.finalRating)
    val deltaText = formatGradeDelta(course.midtermRating, course.finalRating)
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

@Composable
private fun RatingStepper(
    rating: Double,
    highlighted: Boolean,
    onImprove: () -> Unit,
    onLower: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            onClick = onImprove,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "Stronger grade",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = formatRating(rating),
            style = MaterialTheme.typography.titleSmall,
            color = if (highlighted) colors.primary else colors.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            onClick = onLower,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Lower grade",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Redesigned Tuition & Finance screen: perforated billing pass, copyable reference & installment
 * split planner, proportional Canvas fee breakdown, and sculpted perforated receipt sheets with
 * native Android Share & Copy actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFinanceScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    account: PortalAccount = PortalDirectory.resolve("2024-00123"),
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    val paidPercent = (data.paidFraction * 100).roundToInt()
    val remainingAmount = (data.tuitionTotal - data.tuitionPaid).coerceAtLeast(0.0)
    var splitCount by rememberSaveable { mutableIntStateOf(2) }
    var copiedAccountId by remember { mutableStateOf(false) }
    var selectedPaymentRef by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedPayment = data.payments.firstOrNull { it.reference == selectedPaymentRef }

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = "Student account",
            title = "Tuition & finance",
            subtitle = data.term,
        )

        TicketHeroCard(
            topContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Remaining balance",
                            style = MaterialTheme.typography.labelMedium,
                            color = onHero.copy(alpha = 0.82f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = data.tuitionBalance,
                            style = MaterialTheme.typography.headlineLarge,
                            color = onHero,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(8.dp))
                        StatusPill(text = data.tuitionDue, tone = StatusTone.OnHero)
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressRing(
                        progress = data.paidFraction,
                        diameter = 78.dp,
                        strokeWidth = 7.dp,
                        color = onHero,
                        trackColor = onHero.copy(alpha = 0.22f),
                        accessibilityLabel = "$paidPercent percent paid",
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$paidPercent%",
                                style = MaterialTheme.typography.titleMedium,
                                color = onHero,
                            )
                            Text(
                                text = "paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = onHero.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            },
            bottomContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column {
                            Text(
                                text = "Assessed",
                                style = MaterialTheme.typography.labelSmall,
                                color = onHero.copy(alpha = 0.74f),
                            )
                            Text(
                                text = formatMoney(data.tuitionTotal),
                                style = MaterialTheme.typography.labelLarge,
                                color = onHero,
                            )
                        }
                        Column {
                            Text(
                                text = "Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = onHero.copy(alpha = 0.74f),
                            )
                            Text(
                                text = formatMoney(data.tuitionPaid),
                                style = MaterialTheme.typography.labelLarge,
                                color = onHero,
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = onHero.copy(alpha = 0.16f),
                        contentColor = onHero,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            platformActions.exportAndSharePdf(
                                buildBillingStatementPdfSpec(account, data),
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
                                text = "PDF statement",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            },
        )

        GroupedCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Payment reference",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = account.id,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (copiedAccountId) colors.tertiaryContainer else colors.primaryContainer,
                    contentColor = if (copiedAccountId) colors.onTertiaryContainer else colors.onPrimaryContainer,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        platformActions.copyToClipboard("Student reference", account.id)
                        copiedAccountId = true
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (copiedAccountId) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (copiedAccountId) "Copied" else "Copy ID",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            if (remainingAmount > 0.0) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Plan remaining balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatMoney(remainingAmount / splitCount),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.primary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "Full", 2 to "2×", 3 to "3×", 4 to "4×").forEach { (count, label) ->
                            val selected = splitCount == count
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                color = if (selected) colors.primary else colors.surfaceContainerHigh,
                                contentColor = if (selected) colors.onPrimary else colors.onSurface,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    splitCount = count
                                },
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (splitCount == 1) {
                            "Single payment settles the remaining balance before ${data.tuitionDue}."
                        } else {
                            "$splitCount equal installments of ${formatMoney(remainingAmount / splitCount)} each."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        SectionTitle(text = "Assessment")
        val feeColors = listOf(
            colors.primary,
            colors.secondary,
            colors.tertiary,
            colors.primary.copy(alpha = 0.45f),
        )
        val parsedFees = remember(data.fees) {
            data.fees.map { it to parsePesoAmount(it.amount) }
        }
        val feeSum = remember(parsedFees) {
            parsedFees.sumOf { it.second }.coerceAtLeast(1.0)
        }

        GroupedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                FeeBreakdownBar(
                    weights = parsedFees.map { (it.second / feeSum).toFloat() },
                    colors = parsedFees.indices.map { idx -> feeColors[idx % feeColors.size] },
                )
                Spacer(Modifier.height(14.dp))
                parsedFees.forEachIndexed { index, (fee, amount) ->
                    val dotColor = feeColors[index % feeColors.size]
                    val pct = ((amount / feeSum) * 100.0).roundToInt()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(9.dp),
                            shape = CircleShape,
                            color = dotColor,
                            content = {},
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = fee.label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        Text(
                            text = fee.amount,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.55f),
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                DetailRow(
                    label = "Total assessment",
                    value = formatMoney(data.tuitionTotal),
                    emphasize = true,
                )
            }
        }

        SectionTitle(text = "Payments & receipts")
        GroupedCard {
            data.payments.forEachIndexed { index, payment ->
                if (index > 0) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedPaymentRef = payment.reference
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = SquircleShape,
                        color = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = payment.method,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${payment.date} · ${payment.reference}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = payment.amount,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Open receipt",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        InfoNote(
            "Online payments post within one banking day. Tap any posted payment to copy or share an official receipt.",
        )
    }

    selectedPayment?.let { payment ->
        var copiedRef by remember(payment.reference) { mutableStateOf(false) }
        KoBottomSheet(
            onDismissRequest = { selectedPaymentRef = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TicketCutoutShape(cutoutFraction = 0.36f),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Official payment receipt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = payment.amount,
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            }
                            StatusPill(text = "Posted", tone = StatusTone.Primary)
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(1.dp),
                        ) {
                            drawLine(
                                color = colors.outlineVariant,
                                start = Offset.Zero,
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                        ) {
                            DetailRow(label = "Reference", value = payment.reference, emphasize = true)
                            DetailRow(label = "Channel", value = payment.method)
                            DetailRow(label = "Date posted", value = payment.date)
                            DetailRow(label = "Student", value = "${account.name} · ${account.id}")
                            DetailRow(label = "Term", value = data.termShort)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KoButton(
                        text = if (copiedRef) "Copied" else "Copy ref",
                        onClick = {
                            platformActions.copyToClipboard("Receipt reference", payment.reference)
                            copiedRef = true
                        },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = if (copiedRef) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Share PDF",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            platformActions.exportAndSharePdf(
                                buildReceiptPdfSpec(account, payment, data.term),
                            )
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.PictureAsPdf,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeeBreakdownBar(
    weights: List<Float>,
    colors: List<Color>,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .semantics { contentDescription = "Proportional tuition fee breakdown" },
    ) {
        val positiveWeights = weights.map { it.coerceAtLeast(0.02f) }
        val gapPx = 3.dp.toPx()
        val totalGaps = (positiveWeights.size - 1).coerceAtLeast(0) * gapPx
        val usableWidth = (size.width - totalGaps).coerceAtLeast(1f)
        val totalWeight = positiveWeights.sum().coerceAtLeast(0.01f)
        val radius = size.height / 2f

        var cursorX = 0f
        positiveWeights.forEachIndexed { index, weight ->
            val segmentWidth = usableWidth * (weight / totalWeight)
            drawRoundRect(
                color = colors[index % colors.size],
                topLeft = Offset(cursorX, 0f),
                size = Size(segmentWidth, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
            cursorX += segmentWidth + gapPx
        }
    }
}

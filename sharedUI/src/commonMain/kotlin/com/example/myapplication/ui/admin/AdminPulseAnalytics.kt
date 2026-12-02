package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminChartPoint
import com.example.myapplication.portal.AdminEnrollmentFunnel
import com.example.myapplication.portal.AdminFinanceSummary
import com.example.myapplication.portal.AdminPaymentHealth
import com.example.myapplication.portal.AdminPaymentMethodSlice
import com.example.myapplication.portal.AdminProgramSlice
import com.example.myapplication.portal.AdminPulseAnalytics
import com.example.myapplication.portal.AdminRevenuePoint
import com.example.myapplication.portal.AdminRoomUtilization
import com.example.myapplication.portal.AdminScheduleDayLoad
import com.example.myapplication.portal.AdminYearLevelSlice
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.pressScale
import kotlin.math.roundToInt

private enum class PulseAnalyticsTab(val label: String) {
    Finance("Finance"),
    Academics("Programs"),
    Campus("Campus"),
    Traffic("Traffic"),
}

/**
 * Cardless, Editorial Material 3 Expressive Campus Analytics Chapter for the Admin Pulse screen:
 * Renders directly on `colors.surface` with crisp hairline rules, tabular display figures, and
 * 4 high-signal interactive views switched via [KoSegmentedTrack]:
 * - **Finance**: 7-day capsule bar chart + settlement breakdown + payment channels mix
 * - **Programs**: Segmented program donut ring + hairline-ruled year-level population ledger
 * - **Campus**: Weekly class schedule load (Mon–Sat) + room & class capacity wavy gauge
 * - **Traffic**: Hairline-ruled operational readiness ledger + interactive 7-day traffic sparkline
 */
@Composable
internal fun AdminPulseAnalyticsDeck(
    analytics: AdminPulseAnalytics,
    finance: AdminFinanceSummary,
    activitySeries: List<AdminChartPoint>,
    activeStudents: Int,
    onOpenFinance: () -> Unit,
    onOpenServerDetails: () -> Unit,
    onOpenRecordCategory: (AdminRecordCategory) -> Unit,
    onOpenScheduleDay: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var activeTab by remember { mutableStateOf(PulseAnalyticsTab.Finance) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Editorial section header with hairline rule (echoing Login / AlternativeSignIn grammar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "CAMPUS ANALYTICS",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.onSurfaceVariant,
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = colors.outlineVariant.copy(alpha = 0.55f),
            )
            Text(
                text = when (activeTab) {
                    PulseAnalyticsTab.Finance -> "Tap bars"
                    PulseAnalyticsTab.Academics -> "Tap program"
                    PulseAnalyticsTab.Campus -> "Tap day"
                    PulseAnalyticsTab.Traffic -> "Tap metric"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
            )
        }

        KoSegmentedTrack(
            items = PulseAnalyticsTab.entries,
            selected = activeTab,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                activeTab = it
            },
            label = { it.label },
        )

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)) { it / 16 }) togetherWith
                    fadeOut(tween(120))
            },
            label = "pulseAnalyticsDeck",
        ) { tab ->
            when (tab) {
                PulseAnalyticsTab.Finance -> EditorialCollectionsSection(
                    revenueSeries = analytics.revenueSeries,
                    collectedToday = analytics.collectedToday,
                    finance = finance,
                    paymentHealth = analytics.paymentHealth,
                    paymentMethods = analytics.paymentMethods,
                    onOpenFinance = onOpenFinance,
                )

                PulseAnalyticsTab.Academics -> EditorialProgramDistributionSection(
                    slices = analytics.programDistribution,
                    yearLevels = analytics.yearLevels,
                    totalStudents = activeStudents,
                    onOpenCourses = { onOpenRecordCategory(AdminRecordCategory.Courses) },
                )

                PulseAnalyticsTab.Campus -> EditorialCampusScheduleSection(
                    scheduleLoad = analytics.scheduleLoad,
                    roomUtilization = analytics.roomUtilization,
                    onOpenScheduleDay = onOpenScheduleDay,
                    onOpenClasses = { onOpenRecordCategory(AdminRecordCategory.Classes) },
                    onOpenRooms = { onOpenRecordCategory(AdminRecordCategory.Rooms) },
                )

                PulseAnalyticsTab.Traffic -> EditorialReadinessTrafficSection(
                    funnel = analytics.enrollmentFunnel,
                    activitySeries = activitySeries,
                    onOpenServerDetails = onOpenServerDetails,
                    onOpenCategory = onOpenRecordCategory,
                )
            }
        }
    }
}

@Composable
private fun EditorialCollectionsSection(
    revenueSeries: List<AdminRevenuePoint>,
    collectedToday: Double,
    finance: AdminFinanceSummary,
    paymentHealth: AdminPaymentHealth,
    paymentMethods: List<AdminPaymentMethodSlice>,
    onOpenFinance: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val safeSeries = remember(revenueSeries) {
        if (revenueSeries.isNotEmpty()) revenueSeries else listOf(
            AdminRevenuePoint("Mon", 0.0),
            AdminRevenuePoint("Tue", 0.0),
            AdminRevenuePoint("Wed", 0.0),
            AdminRevenuePoint("Thu", 0.0),
            AdminRevenuePoint("Fri", 0.0),
            AdminRevenuePoint("Sat", 0.0),
            AdminRevenuePoint("Sun", 0.0),
        )
    }
    var selectedIdx by remember(safeSeries) { mutableIntStateOf(safeSeries.lastIndex.coerceAtLeast(0)) }
    val selectedPoint = safeSeries.getOrNull(selectedIdx) ?: safeSeries.last()
    val weekTotal = remember(safeSeries) { safeSeries.sumOf { it.amount } }
    val maxAmt = remember(safeSeries) { (safeSeries.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0) }

    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(safeSeries) { animateIn = true }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (selectedIdx == safeSeries.lastIndex) "TODAY'S COLLECTIONS" else "${selectedPoint.label.uppercase()} COLLECTIONS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = formatTuitionAmount(
                        if (selectedIdx == safeSeries.lastIndex && collectedToday > 0.0) collectedToday else selectedPoint.amount,
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                Text(
                    text = "7-day total ${formatCompactCurrency(weekTotal)} · ${finance.collectionRatePercent}% term collected",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            EditorialActionPill(label = "Ledger →", onClick = onOpenFinance)
        }

        // Open-Canvas Sculpted 7-Day Capsule Bar Chart with Crisp Baseline Rule
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                safeSeries.forEachIndexed { idx, point ->
                    val isSelected = idx == selectedIdx
                    val targetFraction = if (animateIn) {
                        (point.amount / maxAmt).toFloat().coerceIn(0.10f, 1f)
                    } else {
                        0.08f
                    }
                    val barFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 280f),
                        label = "revBar_$idx",
                    )
                    val barColor by animateColorAsState(
                        targetValue = if (isSelected) colors.primary else colors.primary.copy(alpha = 0.22f),
                        animationSpec = KoMotion.color,
                        label = "revColor_$idx",
                    )
                    val barRadius by animateDpAsState(
                        targetValue = if (isSelected) 11.dp else 18.dp,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
                        label = "revRadius_$idx",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = idx
                            },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .fillMaxHeight(barFraction)
                                .clip(RoundedCornerShape(topStart = barRadius, topEnd = barRadius, bottomStart = 6.dp, bottomEnd = 6.dp))
                                .background(barColor),
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.48f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                safeSeries.forEachIndexed { idx, point ->
                    val isSelected = idx == selectedIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = idx
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Tuition Settlement Health Stacked Proportional Bar
        val totalAccounts = paymentHealth.total.toFloat()
        val paidPct = ((paymentHealth.fullyPaid / totalAccounts) * 100f).roundToInt()
        val partialPct = ((paymentHealth.partial / totalAccounts) * 100f).roundToInt()
        val unpaidPct = (100 - paidPct - partialPct).coerceAtLeast(0)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "TUITION SETTLEMENT",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (paymentHealth.fullyPaid > 0) {
                    Box(
                        modifier = Modifier
                            .weight(paymentHealth.fullyPaid.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                }
                if (paymentHealth.partial > 0) {
                    Box(
                        modifier = Modifier
                            .weight(paymentHealth.partial.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.tertiary),
                    )
                }
                if (paymentHealth.unpaid > 0) {
                    Box(
                        modifier = Modifier
                            .weight(paymentHealth.unpaid.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.error.copy(alpha = 0.76f)),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LegendDotStat("Paid", "${paymentHealth.fullyPaid} ($paidPct%)", colors.primary)
                LegendDotStat("Partial", "${paymentHealth.partial} ($partialPct%)", colors.tertiary)
                LegendDotStat("Unpaid", "${paymentHealth.unpaid} ($unpaidPct%)", colors.error.copy(alpha = 0.82f))
            }
        }

        // Payment Channels Mix (open hairline section)
        if (paymentMethods.isNotEmpty()) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.42f))
            val channelColors = listOf(colors.primary, colors.tertiary, colors.secondary, colors.primary.copy(alpha = 0.55f))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PAYMENT CHANNELS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "${paymentMethods.sumOf { it.count }} txns",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }
                paymentMethods.take(4).forEachIndexed { idx, ch ->
                    val barFill by animateFloatAsState(
                        targetValue = if (animateIn) (ch.percent / 100f).coerceIn(0.06f, 1f) else 0.04f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                        label = "chBar_$idx",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = ch.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "${formatCompactCurrency(ch.amount)} · ${ch.percent}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceContainerHighest),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFill)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(channelColors[idx % channelColors.size]),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialProgramDistributionSection(
    slices: List<AdminProgramSlice>,
    yearLevels: List<AdminYearLevelSlice>,
    totalStudents: Int,
    onOpenCourses: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val palette = listOf(
        colors.primary,
        colors.tertiary,
        colors.secondary,
        colors.primary.copy(alpha = 0.55f),
        colors.tertiary.copy(alpha = 0.55f),
    )
    var selectedIdx by remember(slices) { mutableIntStateOf(0) }
    val selectedSlice = slices.getOrNull(selectedIdx)
    val sumCounts = remember(slices) { slices.sumOf { it.count }.coerceAtLeast(1) }

    var animateRing by remember { mutableStateOf(false) }
    LaunchedEffect(slices) { animateRing = true }
    val sweepScale by animateFloatAsState(
        targetValue = if (animateRing) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 220f),
        label = "donutSweep",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "ENROLLMENT BY PROGRAM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = selectedSlice?.let { "${it.code} · ${it.count} students (${it.percent}%)" }
                        ?: "$totalStudents active students",
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            EditorialActionPill(label = "Courses →", onClick = onOpenCourses)
        }

        if (slices.isEmpty()) {
            Text(
                text = "No program enrollment breakdown available yet.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(118.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(118.dp)) {
                        val strokeW = 14.dp.toPx()
                        val inset = strokeW / 2f + 2.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        var startAngle = -90f
                        slices.forEachIndexed { idx, slice ->
                            val rawSweep = (slice.count.toFloat() / sumCounts.toFloat()) * 360f * sweepScale
                            val gap = if (slices.size > 1) 4f else 0f
                            val drawSweep = (rawSweep - gap).coerceAtLeast(2f)
                            val isSel = idx == selectedIdx
                            drawArc(
                                color = palette[idx % palette.size].copy(alpha = if (isSel) 1f else 0.7f),
                                startAngle = startAngle,
                                sweepAngle = drawSweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = if (isSel) strokeW + 3.dp.toPx() else strokeW, cap = StrokeCap.Round),
                            )
                            startAngle += rawSweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedSlice?.let { "${it.percent}%" } ?: "$totalStudents",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurface,
                        )
                        Text(
                            text = selectedSlice?.code ?: "Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    slices.take(5).forEachIndexed { idx, slice ->
                        val isSel = idx == selectedIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) colors.surfaceContainerLow else Color.Transparent)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIdx = idx
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palette[idx % palette.size]),
                            )
                            Text(
                                text = slice.code,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            Text(
                                text = "${slice.count} · ${slice.percent}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = if (isSel) colors.primary else colors.onSurfaceVariant,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }

        // Open Hairline-Ruled Year-Level Ledger (zero nested boxes)
        if (yearLevels.isNotEmpty()) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.42f))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "STUDENTS BY YEAR LEVEL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val maxYr = (yearLevels.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                    val shownLevels = yearLevels.take(4)
                    shownLevels.forEachIndexed { idx, yr ->
                        val fill by animateFloatAsState(
                            targetValue = if (animateRing) (yr.count.toFloat() / maxYr).coerceIn(0.20f, 1f) else 0.1f,
                            animationSpec = spring(dampingRatio = 0.76f, stiffness = 260f),
                            label = "yrTile_$idx",
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(
                                    start = if (idx == 0) 0.dp else 10.dp,
                                    end = if (idx == shownLevels.lastIndex) 0.dp else 10.dp,
                                ),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = yr.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Text(
                                text = "${yr.count}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerHighest),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fill)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(palette[idx % palette.size]),
                                )
                            }
                            Text(
                                text = "${yr.percent}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (idx < shownLevels.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight(0.75f)
                                    .background(colors.outlineVariant.copy(alpha = 0.4f)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialCampusScheduleSection(
    scheduleLoad: List<AdminScheduleDayLoad>,
    roomUtilization: AdminRoomUtilization,
    onOpenScheduleDay: (String) -> Unit,
    onOpenClasses: () -> Unit,
    onOpenRooms: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val safeLoad = remember(scheduleLoad) {
        if (scheduleLoad.isNotEmpty()) scheduleLoad else listOf(
            AdminScheduleDayLoad("Mon", 0, 0),
            AdminScheduleDayLoad("Tue", 0, 0),
            AdminScheduleDayLoad("Wed", 0, 0),
            AdminScheduleDayLoad("Thu", 0, 0),
            AdminScheduleDayLoad("Fri", 0, 0),
            AdminScheduleDayLoad("Sat", 0, 0),
        )
    }
    val peakIdx = remember(safeLoad) { safeLoad.indices.maxByOrNull { safeLoad[it].classesCount } ?: 0 }
    var selectedIdx by remember(safeLoad) { mutableIntStateOf(peakIdx) }
    val selectedDay = safeLoad.getOrNull(selectedIdx) ?: safeLoad.first()
    val maxClasses = remember(safeLoad) { (safeLoad.maxOfOrNull { it.classesCount } ?: 1).coerceAtLeast(1) }

    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(safeLoad) { animateIn = true }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "WEEKLY SCHEDULE DENSITY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "${selectedDay.day} · ${selectedDay.classesCount} classes",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                Text(
                    text = "${selectedDay.roomsUsed} rooms scheduled · tap pill to view timetable",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            EditorialActionPill(label = "${selectedDay.day} list →", onClick = { onOpenScheduleDay(selectedDay.day) })
        }

        // Open-Canvas Mon–Sat Capsule Bar Chart with Baseline Hairline
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                safeLoad.forEachIndexed { idx, slot ->
                    val isSel = idx == selectedIdx
                    val targetFraction = if (animateIn) {
                        (slot.classesCount.toFloat() / maxClasses).coerceIn(0.12f, 1f)
                    } else {
                        0.08f
                    }
                    val barFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 280f),
                        label = "schedBar_$idx",
                    )
                    val barColor by animateColorAsState(
                        targetValue = if (isSel) colors.tertiary else colors.tertiary.copy(alpha = 0.25f),
                        animationSpec = KoMotion.color,
                        label = "schedColor_$idx",
                    )
                    val barRadius by animateDpAsState(
                        targetValue = if (isSel) 11.dp else 16.dp,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
                        label = "schedRadius_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = idx
                            },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.74f)
                                .fillMaxHeight(barFraction)
                                .clip(RoundedCornerShape(topStart = barRadius, topEnd = barRadius, bottomStart = 6.dp, bottomEnd = 6.dp))
                                .background(barColor),
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.48f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                safeLoad.forEachIndexed { idx, slot ->
                    val isSel = idx == selectedIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = idx
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = slot.day,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) colors.tertiary else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Room & Class Capacity Wavy Gauge + Hairline-Ruled 2-Column Ledger
        val fillAnim by animateFloatAsState(
            targetValue = if (animateIn) (roomUtilization.avgFillPercent / 100f).coerceIn(0f, 1f) else 0f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
            label = "classFillAnim",
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AVERAGE CLASS SEAT FILL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = "${roomUtilization.avgFillPercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.primary,
                )
            }
            LinearWavyProgressIndicator(
                progress = { fillAnim },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.surfaceContainerHighest,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.42f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialMetricLedgerCell(
                    value = "${roomUtilization.activeRooms}/${roomUtilization.totalRooms}",
                    label = "ACTIVE ROOMS",
                    dotColor = colors.secondary,
                    onClick = onOpenRooms,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(colors.outlineVariant.copy(alpha = 0.45f)),
                )
                EditorialMetricLedgerCell(
                    value = "${roomUtilization.fullClassesCount}",
                    label = "NEAR-FULL ≥90%",
                    dotColor = if (roomUtilization.fullClassesCount > 0) colors.error else colors.outline,
                    onClick = onOpenClasses,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun EditorialReadinessTrafficSection(
    funnel: AdminEnrollmentFunnel,
    activitySeries: List<AdminChartPoint>,
    onOpenServerDetails: () -> Unit,
    onOpenCategory: (AdminRecordCategory) -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "OPERATIONAL READINESS",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.primary,
        )

        // Hairline-Ruled 3-Column Readiness Ledger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EditorialMetricLedgerCell(
                value = "${funnel.enrolled}",
                label = "ENROLLED",
                dotColor = colors.primary,
                onClick = { onOpenCategory(AdminRecordCategory.Enrollments) },
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(colors.outlineVariant.copy(alpha = 0.45f)),
            )
            EditorialMetricLedgerCell(
                value = "${funnel.pendingDocuments}",
                label = "DOCS QUEUE",
                dotColor = colors.secondary,
                onClick = { onOpenCategory(AdminRecordCategory.Documents) },
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(colors.outlineVariant.copy(alpha = 0.45f)),
            )
            EditorialMetricLedgerCell(
                value = "${funnel.activeHolds}",
                label = "ACTIVE HOLDS",
                dotColor = colors.error,
                onClick = { onOpenCategory(AdminRecordCategory.Holds) },
                modifier = Modifier.weight(1f),
            )
        }

        if (activitySeries.size >= 2) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.42f))
            val peakIdx = activitySeries.indices.maxByOrNull { activitySeries[it].value } ?: 0
            val peak = activitySeries[peakIdx]
            val maxVal = (activitySeries.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenServerDetails)
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "7-DAY CAMPUS TRAFFIC",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = "${peak.value} peak (${peak.label})",
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                    }
                    EditorialActionPill(label = "Server →", onClick = onOpenServerDetails)
                }
                val lineColor = colors.primary
                val fillTop = colors.primary.copy(alpha = 0.18f)
                val fillBottom = colors.primary.copy(alpha = 0.0f)
                val surfaceBg = colors.surface
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                ) {
                    val stepX = size.width / (activitySeries.size - 1)
                    val linePath = Path()
                    val fillPath = Path()
                    var peakOffset = Offset.Zero
                    activitySeries.forEachIndexed { idx, p ->
                        val x = idx * stepX
                        val y = size.height - (p.value.toFloat() / maxVal.toFloat()).coerceIn(0.10f, 1f) * (size.height - 12.dp.toPx()) - 6.dp.toPx()
                        if (idx == peakIdx) peakOffset = Offset(x, y)
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, size.height)
                            fillPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        if (idx == activitySeries.lastIndex) {
                            fillPath.lineTo(x, size.height)
                            fillPath.close()
                        }
                    }
                    drawPath(fillPath, Brush.verticalGradient(listOf(fillTop, fillBottom)))
                    drawPath(linePath, color = lineColor, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(color = surfaceBg, radius = 5.5.dp.toPx(), center = peakOffset)
                    drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = peakOffset)
                }
            }
        }
    }
}

@Composable
private fun EditorialActionPill(
    label: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.94f)

    Surface(
        shape = CircleShape,
        color = colors.surfaceContainerHigh,
        contentColor = colors.primary,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EditorialMetricLedgerCell(
    value: String,
    label: String,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.96f)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.onSurface,
                maxLines = 1,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.7.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

@Composable
private fun LegendDotStat(label: String, value: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

internal fun formatCompactCurrency(amount: Double, currency: String = "₱"): String = when {
    amount >= 1_000_000.0 -> {
        val m = (amount / 100_000.0).roundToInt() / 10.0
        "$currency${m}M"
    }
    amount >= 1_000.0 -> {
        val k = (amount / 100.0).roundToInt() / 10.0
        "$currency${k}K"
    }
    else -> formatTuitionAmount(amount, currency)
}

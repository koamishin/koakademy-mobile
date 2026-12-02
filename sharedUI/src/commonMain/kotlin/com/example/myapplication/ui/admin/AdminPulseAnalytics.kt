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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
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
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlin.math.roundToInt

private enum class PulseAnalyticsTab(val label: String) {
    Finance("Finance"),
    Academics("Programs"),
    Campus("Campus"),
    Traffic("Traffic"),
}

/**
 * Material 3 Expressive Interactive Analytics Hub for the Admin Pulse screen:
 * 4 high-signal visual perspectives connected via [KoSegmentedTrack] (M3 Expressive connected button group):
 * - **Finance**: 7-day collections capsule bar chart + settlement breakdown + payment channels mix
 * - **Academics**: Segmented program donut ring + student population by year level
 * - **Campus**: Weekly class schedule load (Mon–Sat) + room & class capacity wavy gauge
 * - **Traffic**: Operational readiness funnel tiles + interactive 7-day campus traffic sparkline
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CAMPUS ANALYTICS",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                color = colors.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = when (activeTab) {
                    PulseAnalyticsTab.Finance -> "Tap bars to inspect"
                    PulseAnalyticsTab.Academics -> "Tap program to inspect"
                    PulseAnalyticsTab.Campus -> "Tap day for timetable"
                    PulseAnalyticsTab.Traffic -> "Tap tile to open"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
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
                PulseAnalyticsTab.Finance -> CollectionsAnalyticsCard(
                    revenueSeries = analytics.revenueSeries,
                    collectedToday = analytics.collectedToday,
                    finance = finance,
                    paymentHealth = analytics.paymentHealth,
                    paymentMethods = analytics.paymentMethods,
                    onOpenFinance = onOpenFinance,
                )

                PulseAnalyticsTab.Academics -> ProgramDistributionCard(
                    slices = analytics.programDistribution,
                    yearLevels = analytics.yearLevels,
                    totalStudents = activeStudents,
                    onOpenCourses = { onOpenRecordCategory(AdminRecordCategory.Courses) },
                )

                PulseAnalyticsTab.Campus -> CampusScheduleAndRoomsCard(
                    scheduleLoad = analytics.scheduleLoad,
                    roomUtilization = analytics.roomUtilization,
                    onOpenScheduleDay = onOpenScheduleDay,
                    onOpenClasses = { onOpenRecordCategory(AdminRecordCategory.Classes) },
                    onOpenRooms = { onOpenRecordCategory(AdminRecordCategory.Rooms) },
                )

                PulseAnalyticsTab.Traffic -> ReadinessFunnelCard(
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
private fun CollectionsAnalyticsCard(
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (selectedIdx == safeSeries.lastIndex) "TODAY'S COLLECTIONS" else "${selectedPoint.label.uppercase()} COLLECTIONS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = formatTuitionAmount(
                            if (selectedIdx == safeSeries.lastIndex && collectedToday > 0.0) collectedToday else selectedPoint.amount,
                        ),
                        style = MaterialTheme.typography.headlineSmall.copy(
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
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenFinance),
                ) {
                    Text(
                        text = "Ledger →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }

            // Sculpted M3 Expressive 7-Day Capsule Bar Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp),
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
                        targetValue = if (isSelected) colors.primary else colors.primary.copy(alpha = 0.24f),
                        animationSpec = KoMotion.color,
                        label = "revColor_$idx",
                    )
                    val barRadius by animateDpAsState(
                        targetValue = if (isSelected) 12.dp else 18.dp,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
                        label = "revRadius_$idx",
                    )

                    Column(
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .fillMaxHeight(barFraction)
                                    .clip(RoundedCornerShape(topStart = barRadius, topEnd = barRadius, bottomStart = 8.dp, bottomEnd = 8.dp))
                                    .background(barColor),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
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

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

            // Tuition Settlement Health Stacked Proportional Bar
            val totalAccounts = paymentHealth.total.toFloat()
            val paidPct = ((paymentHealth.fullyPaid / totalAccounts) * 100f).roundToInt()
            val partialPct = ((paymentHealth.partial / totalAccounts) * 100f).roundToInt()
            val unpaidPct = (100 - paidPct - partialPct).coerceAtLeast(0)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tuition settlement breakdown",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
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
                                .background(colors.error.copy(alpha = 0.72f)),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LegendDotStat("Paid", "${paymentHealth.fullyPaid} ($paidPct%)", colors.primary)
                    LegendDotStat("Partial", "${paymentHealth.partial} ($partialPct%)", colors.tertiary)
                    LegendDotStat("Unpaid", "${paymentHealth.unpaid} ($unpaidPct%)", colors.error.copy(alpha = 0.78f))
                }
            }

            // Payment Channels Mix
            if (paymentMethods.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                val channelColors = listOf(colors.primary, colors.tertiary, colors.secondary, colors.primary.copy(alpha = 0.55f))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Payment channels", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Text("${paymentMethods.sumOf { it.count }} txns", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
                    }
                    paymentMethods.take(4).forEachIndexed { idx, ch ->
                        val barFill by animateFloatAsState(
                            targetValue = if (animateIn) (ch.percent / 100f).coerceIn(0.06f, 1f) else 0.04f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                            label = "chBar_$idx",
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(ch.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                                Text(
                                    text = "${formatCompactCurrency(ch.amount)} · ${ch.percent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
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
}

@Composable
private fun ProgramDistributionCard(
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ENROLLMENT BY PROGRAM",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = selectedSlice?.let { "${it.code} · ${it.count} students (${it.percent}%)" }
                            ?: "$totalStudents active students",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenCourses),
                ) {
                    Text(
                        text = "Courses →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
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
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(116.dp)) {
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
                                    color = palette[idx % palette.size].copy(alpha = if (isSel) 1f else 0.72f),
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
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        slices.take(5).forEachIndexed { idx, slice ->
                            val isSel = idx == selectedIdx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) colors.surfaceContainerHigh else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedIdx = idx
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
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
            }

            // Student Population by Year Level
            if (yearLevels.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Students by year level",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val maxYr = (yearLevels.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                        yearLevels.take(4).forEachIndexed { idx, yr ->
                            val fill by animateFloatAsState(
                                targetValue = if (animateRing) (yr.count.toFloat() / maxYr).coerceIn(0.20f, 1f) else 0.1f,
                                animationSpec = spring(dampingRatio = 0.76f, stiffness = 260f),
                                label = "yrTile_$idx",
                            )
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = SquircleShape,
                                color = colors.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = yr.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "${yr.count}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.onSurface,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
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
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CampusScheduleAndRoomsCard(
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WEEKLY SCHEDULE DENSITY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${selectedDay.day} · ${selectedDay.classesCount} classes",
                        style = MaterialTheme.typography.titleLarge.copy(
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
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onOpenScheduleDay(selectedDay.day) },
                ) {
                    Text(
                        text = "${selectedDay.day} list →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }

            // Interactive Mon–Sat Capsule Bar Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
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
                        targetValue = if (isSel) colors.tertiary else colors.tertiary.copy(alpha = 0.28f),
                        animationSpec = KoMotion.color,
                        label = "schedColor_$idx",
                    )
                    Column(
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.74f)
                                    .fillMaxHeight(barFraction)
                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                                    .background(barColor),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = slot.day,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) colors.tertiary else colors.onSurfaceVariant,
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

            // Room & Class Capacity M3 Expressive Wavy Gauge
            val fillAnim by animateFloatAsState(
                targetValue = if (animateIn) (roomUtilization.avgFillPercent / 100f).coerceIn(0f, 1f) else 0f,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
                label = "classFillAnim",
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Average class seat fill",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FunnelMiniTile(
                        value = "${roomUtilization.activeRooms}/${roomUtilization.totalRooms}",
                        label = "Active Rooms",
                        containerColor = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                        onClick = onOpenRooms,
                        modifier = Modifier.weight(1f),
                    )
                    FunnelMiniTile(
                        value = "${roomUtilization.fullClassesCount}",
                        label = "Near-Full ≥90%",
                        containerColor = if (roomUtilization.fullClassesCount > 0) colors.errorContainer else colors.surfaceContainerHigh,
                        contentColor = if (roomUtilization.fullClassesCount > 0) colors.onErrorContainer else colors.onSurface,
                        onClick = onOpenClasses,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadinessFunnelCard(
    funnel: AdminEnrollmentFunnel,
    activitySeries: List<AdminChartPoint>,
    onOpenServerDetails: () -> Unit,
    onOpenCategory: (AdminRecordCategory) -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "OPERATIONAL READINESS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = colors.primary,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FunnelMiniTile(
                    value = "${funnel.enrolled}",
                    label = "Enrolled",
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    onClick = { onOpenCategory(AdminRecordCategory.Enrollments) },
                    modifier = Modifier.weight(1f),
                )
                FunnelMiniTile(
                    value = "${funnel.pendingDocuments}",
                    label = "Docs Queue",
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    onClick = { onOpenCategory(AdminRecordCategory.Documents) },
                    modifier = Modifier.weight(1f),
                )
                FunnelMiniTile(
                    value = "${funnel.activeHolds}",
                    label = "Active Holds",
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    onClick = { onOpenCategory(AdminRecordCategory.Holds) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (activitySeries.size >= 2) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                val peak = activitySeries.maxByOrNull { it.value } ?: activitySeries.first()
                val maxVal = (activitySeries.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenServerDetails)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "7-day campus traffic · ${peak.value} peak (${peak.label})",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Server →",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    val lineColor = colors.primary
                    val fillTop = colors.primary.copy(alpha = 0.22f)
                    val fillBottom = colors.primary.copy(alpha = 0.0f)
                    Canvas(modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        val stepX = size.width / (activitySeries.size - 1)
                        val linePath = Path()
                        val fillPath = Path()
                        activitySeries.forEachIndexed { idx, p ->
                            val x = idx * stepX
                            val y = size.height - (p.value.toFloat() / maxVal.toFloat()).coerceIn(0.10f, 1f) * (size.height - 8.dp.toPx()) - 4.dp.toPx()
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
                        drawPath(linePath, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}

@Composable
private fun FunnelMiniTile(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(SquircleShape)
            .clickable(onClick = onClick),
        shape = SquircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LegendDotStat(label: String, value: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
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

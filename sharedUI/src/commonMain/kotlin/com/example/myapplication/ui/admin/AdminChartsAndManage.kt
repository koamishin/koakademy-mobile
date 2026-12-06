package com.example.myapplication.ui.admin

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoDestructiveConfirmDialog
import com.example.myapplication.ui.components.KoEmptyStateCard
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminAuditLogItem
import com.example.myapplication.portal.AdminChartPoint
import com.example.myapplication.portal.AdminFeatureToggle
import com.example.myapplication.portal.AdminHelpTicket
import com.example.myapplication.portal.AdminManagedUser
import com.example.myapplication.portal.AdminPageMeta
import com.example.myapplication.portal.AdminRosterLookup
import com.example.myapplication.portal.AdminServerMetrics
import com.example.myapplication.portal.AdminTicketPriority
import com.example.myapplication.portal.AdminTicketReply
import com.example.myapplication.portal.AdminTicketStatus
import com.example.myapplication.portal.AdminUserDetail
import com.example.myapplication.portal.AdminUserManagementOptions
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.greetingName
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.archiveAdminUser
import com.example.myapplication.ui.buildDemoUserDetail
import com.example.myapplication.ui.buildDemoUserOptions
import com.example.myapplication.ui.createAdminUser
import com.example.myapplication.ui.fetchAdminUserDetail
import com.example.myapplication.ui.fetchAdminUserOptions
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.replyAdminTicket
import com.example.myapplication.ui.resetAdminUserTwoFactor
import com.example.myapplication.ui.restoreAdminUser
import com.example.myapplication.ui.revokeAdminUserSessions
import com.example.myapplication.ui.searchAdminUsers
import com.example.myapplication.ui.searchAdminUsersPaged
import com.example.myapplication.ui.sendAdminUserPasswordReset
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TimelineCardShape
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.toggleAdminUserSuspension
import com.example.myapplication.ui.updateAdminFeatureToggle
import com.example.myapplication.ui.updateAdminTicketStatus
import com.example.myapplication.ui.updateAdminUser
import com.example.myapplication.ui.verifyAdminUserEmail
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Hero Moment for Admin Overview:
 * Saturated `heroGradient` + `HeroOrbits`, editorial `displayMedium` Online Now count,
 * live emerald beacon, and proportional role breakdown ribbon.
 */
@Composable
fun AdminCampusPulseHero(
    account: PortalAccount,
    office: String,
    term: String,
    serverHealthLabel: String,
    metrics: AdminServerMetrics,
    totalUsers: Int,
) {
    val colors = MaterialTheme.colorScheme
    val fg = colors.onHero()
    val emeraldBeacon = Color(0xFF4ADE80)
    val sumOnline = (metrics.onlineStudents + metrics.onlineFaculty + metrics.onlineAdmins).coerceAtLeast(1)
    val studentFrac = metrics.onlineStudents.toFloat() / sumOnline
    val facultyFrac = metrics.onlineFaculty.toFloat() / sumOnline

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(36.dp),
        color = Color.Transparent,
        border = colors.heroBorder(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.heroGradient()),
        ) {
            HeroOrbits(
                modifier = Modifier.matchParentSize(),
                color = fg,
            )
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CAMPUS PULSE · ${account.greetingName()?.uppercase() ?: "ADMIN"}",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                        color = fg.copy(alpha = 0.88f),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = fg.copy(alpha = 0.16f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (metrics.failedJobs > 0) Color(0xFFFBBF24) else emeraldBeacon),
                            )
                            Text(
                                text = metrics.environment.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // Editorial Big-Number Moment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${metrics.onlineTotal}",
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                            color = fg,
                        )
                        Text(
                            text = "online now · $totalUsers accounts",
                            style = MaterialTheme.typography.bodySmall,
                            color = fg.copy(alpha = 0.86f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = fg.copy(alpha = 0.14f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(
                                text = if (metrics.failedJobs > 0) "${metrics.failedJobs} failed" else "Healthy",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                            Text(
                                text = "PHP ${metrics.phpVersion}",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.82f),
                            )
                        }
                    }
                }

                // Role breakdown stacked bar directly in hero
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                ) {
                    drawRect(color = fg.copy(alpha = 0.18f), size = size)
                    val sW = size.width * studentFrac
                    val fW = size.width * facultyFrac
                    if (sW > 0f) {
                        drawRect(color = emeraldBeacon, topLeft = Offset.Zero, size = Size(sW, size.height))
                    }
                    if (fW > 0f) {
                        drawRect(color = fg.copy(alpha = 0.85f), topLeft = Offset(sW, 0f), size = Size(fW, size.height))
                    }
                    val aW = (size.width - sW - fW).coerceAtLeast(0f)
                    if (aW > 0f) {
                        drawRect(color = Color(0xFFFDE68A), topLeft = Offset(sW + fW, 0f), size = Size(aW, size.height))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HeroRoleStat("Students", metrics.onlineStudents, emeraldBeacon, fg)
                    HeroRoleStat("Faculty", metrics.onlineFaculty, fg.copy(alpha = 0.85f), fg)
                    HeroRoleStat("Admins", metrics.onlineAdmins, Color(0xFFFDE68A), fg)
                }

                Text(
                    text = office,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.74f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HeroRoleStat(label: String, count: Int, dotColor: Color, textColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = textColor.copy(alpha = 0.92f),
        )
    }
}

/** Animated circular progress ring used for Tuition Collection % and Server Disk %. */
@Composable
fun AdminRadialGauge(
    percent: Int,
    size: Dp = 64.dp,
    strokeWidth: Dp = 7.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = KoMotion.gentle,
        label = "radialGauge",
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = labelColor,
        )
    }
}

/**
 * Interactive Material 3 Expressive 7-Day Activity Bar Chart:
 * Tap any day column to inspect exact active count and delta vs. weekly average.
 */
@Composable
fun AdminActivityBarChartCard(
    series: List<AdminChartPoint>,
    title: String = "7-Day Active Campus Users",
) {
    if (series.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val maxVal = (series.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
    val avgVal = (series.sumOf { it.value } / series.size).coerceAtLeast(1)
    val defaultPeak = series.indices.maxByOrNull { series[it].value } ?: 0
    var selectedIdx by remember(series) { mutableIntStateOf(defaultPeak) }
    val selected = series[selectedIdx.coerceIn(0, series.lastIndex)]
    val deltaPct = (((selected.value - avgVal) * 100) / avgVal)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${selected.value}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "on ${selected.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (deltaPct >= 0) colors.primaryContainer else colors.surfaceContainerHigh,
                ) {
                    Text(
                        text = "${if (deltaPct >= 0) "+" else ""}$deltaPct% vs avg",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (deltaPct >= 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // Interactive bar columns with dashed average line
            val avgFraction = (avgVal.toFloat() / maxVal.toFloat()).coerceIn(0.1f, 0.95f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp),
            ) {
                val avgLineColor = colors.outlineVariant
                Canvas(modifier = Modifier.matchParentSize()) {
                    val yAvg = size.height * (1f - avgFraction * 0.82f) - 22.dp.toPx()
                    if (yAvg > 4f && yAvg < size.height - 24.dp.toPx()) {
                        drawLine(
                            color = avgLineColor.copy(alpha = 0.65f),
                            start = Offset(0f, yAvg),
                            end = Offset(size.width, yAvg),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                        )
                    }
                }
                Row(
                    modifier = Modifier.matchParentSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    series.forEachIndexed { idx, point ->
                        val isSelected = idx == selectedIdx
                        val frac = (point.value.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                        val animatedHeight by animateFloatAsState(
                            targetValue = frac,
                            animationSpec = KoMotion.spatial,
                            label = "barHeight$idx",
                        )
                        val barColor by animateColorAsState(
                            targetValue = if (isSelected) colors.primary else colors.primary.copy(alpha = 0.24f),
                            animationSpec = KoMotion.color,
                            label = "barColor$idx",
                        )
                        val interaction = remember { MutableInteractionSource() }
                        val scale = pressScale(interaction, 0.94f)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(interactionSource = interaction, indication = null) {
                                    selectedIdx = idx
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(114.dp),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (isSelected) 0.82f else 0.68f)
                                        .height((108f * animatedHeight).dp)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                                        .background(barColor),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = point.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            Text(
                text = "Tap any day bar to inspect · Dashed line marks 7-day average ($avgVal)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** Compact Server Infrastructure & Queue Telemetry Card (`28.dp` expressive surface). */
@Composable
fun AdminServerTelemetryCard(
    metrics: AdminServerMetrics,
    suspendedUsers: Int,
    onRetryFailedJobs: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = SquircleShape,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Dns, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column {
                        Text(
                            text = "SERVER TELEMETRY",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                            color = colors.primary,
                        )
                        Text(
                            text = "PHP ${metrics.phpVersion} · Laravel ${metrics.laravelVersion}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (suspendedUsers > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.errorContainer,
                    ) {
                        Text(
                            text = "$suspendedUsers suspended",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryPill(
                    label = "Queue",
                    value = "${metrics.pendingJobs} queued · ${metrics.failedJobs} failed",
                    alert = metrics.failedJobs > 0,
                    modifier = Modifier.weight(1f),
                )
                TelemetryPill(
                    label = "Drivers",
                    value = "${metrics.dbDriver} · ${metrics.cacheDriver}",
                    modifier = Modifier.weight(1f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Storage & Memory",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "Disk ${metrics.diskUsedPercent}% · ${metrics.memoryMb} MB RAM",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                KoProgressTrack(
                    progress = (metrics.diskUsedPercent / 100f).coerceIn(0f, 1f),
                    height = 7.dp,
                    color = if (metrics.diskUsedPercent >= 85) colors.error else colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }

            if (metrics.failedJobs > 0 && onRetryFailedJobs != null) {
                FilledTonalButton(
                    onClick = onRetryFailedJobs,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry ${metrics.failedJobs} Failed Queue Job${if (metrics.failedJobs == 1) "" else "s"}")
                }
            }
        }
    }
}

/** Recent campus & administrative audit activity feed. */
@Composable
fun AdminAuditLogCard(logs: List<AdminAuditLogItem>) {
    if (logs.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = SquircleShape,
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.History, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    }
                }
                Column {
                    Text(
                        text = "RECENT AUDIT LOG",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                    )
                    Text(
                        text = "Latest administrative & system actions",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            logs.take(10).forEachIndexed { idx, entry ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = entry.actor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = entry.createdAt,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = entry.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${entry.subject} · ${entry.event}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (idx < logs.take(10).lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    alert: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (alert) colors.errorContainer.copy(alpha = 0.7f) else colors.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (alert) colors.onErrorContainer else colors.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = if (alert) colors.onErrorContainer else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Material 3 Expressive segmented capsule with animated selection pill. */
@Composable
fun AdminSegmentedCapsule(
    options: List<Pair<String, Int>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(999.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (key, badgeCount) ->
                val isSelected = key == selectedKey
                val bg by animateColorAsState(
                    targetValue = if (isSelected) colors.primary else Color.Transparent,
                    animationSpec = KoMotion.color,
                    label = "segBg$key",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                    animationSpec = KoMotion.color,
                    label = "segFg$key",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .clickable { onSelect(key) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (badgeCount > 0) "$key · $badgeCount" else key,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Full-featured User Management: search, create, view details, edit role/profile/password, suspend, reset 2FA, archive & restore. */
@Composable
fun AdminUsersSection(
    users: List<AdminManagedUser>,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    offlineRoster: List<AdminRosterLookup> = emptyList(),
    initialQuery: String = "",
    onOpenStudentRecord: ((studentDbId: String, fullName: String, studentId: String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var filterMode by remember { mutableStateOf("All") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var serverResults by remember { mutableStateOf<List<AdminManagedUser>?>(null) }
    var usersPageMeta by remember { mutableStateOf(AdminPageMeta()) }
    var searchingServer by remember { mutableStateOf(false) }
    var loadingMoreUsers by remember { mutableStateOf(false) }
    var suspendConfirmUser by remember { mutableStateOf<AdminManagedUser?>(null) }
    var suspendConfirmBio by remember { mutableStateOf(true) }
    var locallyVerifiedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var localOverrides by remember { mutableStateOf<Map<String, AdminManagedUser>>(emptyMap()) }
    var localCreated by remember { mutableStateOf<List<AdminManagedUser>>(emptyList()) }
    var localArchivedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Full user detail & create/edit modal state
    var managementOptions by remember { mutableStateOf(buildDemoUserOptions()) }
    var activeUserDetail by remember { mutableStateOf<AdminUserDetail?>(null) }
    var loadingUserDetail by remember { mutableStateOf(false) }
    var userDetailBusy by remember { mutableStateOf(false) }
    var userDetailMessage by remember { mutableStateOf<String?>(null) }
    var showCreateUserSheet by remember { mutableStateOf(false) }
    var editingUserDetail by remember { mutableStateOf<AdminUserDetail?>(null) }
    var savingUserForm by remember { mutableStateOf(false) }
    var userFormError by remember { mutableStateOf<String?>(null) }

    val baseUsers = remember(serverResults, users, localCreated, localOverrides, localArchivedIds, filterMode) {
        val seed = serverResults ?: (localCreated + users)
        val merged = seed.map { u -> localOverrides[u.id] ?: u }
        val extraCreated = if (serverResults != null) {
            localCreated.filter { c -> merged.none { it.id == c.id } }
        } else {
            emptyList()
        }
        (extraCreated + merged).map { u ->
            if (localArchivedIds.contains(u.id)) u.copy(isDeleted = true) else u
        }
    }
    val effectiveUsers = portalState.applyAdminUserOverrides(baseUsers)
    val filters = listOf("All", "Online", "Students", "Faculty", "Admin", "Suspended", "Archived")

    val filtered = effectiveUsers.filter { u ->
        val matchesQuery = serverResults != null || searchQuery.isBlank() ||
            u.name.contains(searchQuery, ignoreCase = true) ||
            u.email.contains(searchQuery, ignoreCase = true) ||
            u.roleLabel.contains(searchQuery, ignoreCase = true) ||
            u.department.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (filterMode) {
            "Archived" -> u.isDeleted
            "Online" -> !u.isDeleted && u.isOnline
            "Suspended" -> !u.isDeleted && u.isSuspended
            "Students" -> !u.isDeleted && u.role.contains("student", ignoreCase = true)
            "Faculty" -> !u.isDeleted && (u.role.contains("prof", true) || u.role.contains("instructor", true) || u.role.contains("faculty", true))
            "Admin" -> !u.isDeleted && (u.role.contains("admin", true) || u.role.contains("registrar", true) || u.role.contains("it_", true) || u.role.contains("dean", true) || u.role.contains("cashier", true) || u.role.contains("bursar", true) || u.role.contains("developer", true))
            else -> !u.isDeleted
        }
        matchesQuery && matchesFilter
    }

    fun runServerUserSearch(
        query: String,
        mode: String = filterMode,
        prefixMessage: String? = null,
        page: Int = 1,
        append: Boolean = false,
    ) {
        if (!isLive) {
            if (!prefixMessage.isNullOrBlank()) feedback = prefixMessage
            return
        }
        if (append) loadingMoreUsers = true else searchingServer = true
        scope.launch {
            searchAdminUsersPaged(institution.serverUrl, authToken.orEmpty(), query, mode, page = page, perPage = 40)
                .onSuccess { res ->
                    usersPageMeta = res.meta
                    serverResults = if (append) {
                        val existing = serverResults.orEmpty()
                        (existing + res.items).distinctBy { it.id }
                    } else {
                        res.items
                    }
                    if (prefixMessage != null) {
                        feedback = "$prefixMessage · Found ${res.meta.total} account(s)."
                    }
                }
                .onFailure { err ->
                    feedback = "Server search failed: ${err.message}"
                }
            searchingServer = false
            loadingMoreUsers = false
        }
    }

    fun openUserDetail(user: AdminManagedUser) {
        userDetailMessage = null
        activeUserDetail = buildDemoUserDetail(user)
        if (isLive) {
            loadingUserDetail = true
            scope.launch {
                fetchAdminUserDetail(institution.serverUrl, authToken.orEmpty(), user.id)
                    .onSuccess { fetched ->
                        activeUserDetail = fetched
                        localOverrides = localOverrides + (fetched.id to fetched.toManagedUser())
                    }
                    .onFailure { err -> userDetailMessage = err.message }
                loadingUserDetail = false
            }
        }
    }

    LaunchedEffect(isLive) {
        if (isLive) {
            fetchAdminUserOptions(institution.serverUrl, authToken.orEmpty())
                .onSuccess { managementOptions = it }
        }
    }

    // Debounced server-side search + filter pagination
    LaunchedEffect(isLive, searchQuery, filterMode) {
        if (!isLive) return@LaunchedEffect
        if (searchQuery.isNotBlank()) delay(300L)
        runServerUserSearch(searchQuery, mode = filterMode, page = 1, append = false)
    }

    // Header Row: Search + Scanner + New User CTA
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            KoTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    if (it.isBlank() && filterMode == "All") serverResults = null
                },
                leadingIcon = Icons.Outlined.Search,
                placeholder = "Search name, email, role…",
                singleLine = true,
                cornerRadius = 999.dp,
            )
        }
        AdminScanIconButton(
            contentDescription = "Scan student QR or barcode to find user account",
            onClick = {
                platformActions.scanStudentCode(
                    title = "Scan Student Account",
                    subtitle = "Scan student QR or barcode to manage sessions, password & access",
                    onScanned = { result ->
                        scope.launch {
                            val resolved = resolveScannedStudent(
                                rawValue = result.rawValue,
                                formatLabel = result.formatLabel,
                                offlineRoster = offlineRoster,
                                institution = institution,
                                authToken = authToken,
                            )
                            val q = resolved?.userSearchQuery ?: result.rawValue.trim()
                            filterMode = "All"
                            searchQuery = q
                            serverResults = null
                            platformActions.performHapticFeedback(HapticPattern.Success)
                            val note = resolved?.let { "Scanned ${it.badgeTitle} (${result.formatLabel})" }
                                ?: "Scanned $q (${result.formatLabel})"
                            runServerUserSearch(q, mode = "All", prefixMessage = note)
                        }
                    },
                    onInfo = { feedback = it },
                )
            },
        )
        if (isLive) {
            FilledTonalButton(
                onClick = { runServerUserSearch(searchQuery, filterMode) },
                enabled = !searchingServer,
            ) {
                Text(if (searchingServer) "…" else "Go")
            }
        }
    }

    // Filter Strip + Create New User Action
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(filters) { mode ->
                KoMorphChip(
                    label = mode,
                    selected = filterMode == mode,
                    onClick = {
                        filterMode = mode
                        if (isLive) {
                            runServerUserSearch(searchQuery, mode)
                        }
                    },
                )
            }
        }
        if (managementOptions.canCreate) {
            Surface(
                shape = CircleShape,
                color = colors.primary,
                contentColor = colors.onPrimary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        userFormError = null
                        showCreateUserSheet = true
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = "Create user", modifier = Modifier.size(16.dp))
                    Text("New User", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    feedback?.let { msg ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.primaryContainer,
        ) {
            Text(
                text = msg,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }

    if (searchingServer && filtered.isEmpty()) {
        KoRecordSkeletonList(count = 4)
    } else if (filtered.isEmpty()) {
        KoEmptyStateCard(
            icon = Icons.Outlined.Search,
            title = "No matching accounts in \"$filterMode\"",
            subtitle = if (filterMode == "Archived") {
                "Archived (soft-deleted) user accounts will appear here so you can restore them."
            } else {
                "Try another search or tap + New User to add an account."
            },
            actionLabel = if (isLive) "Retry" else null,
            onAction = if (isLive) {
                { runServerUserSearch(searchQuery, filterMode, page = 1, append = false) }
            } else {
                null
            },
        )
    } else {
        filtered.forEach { user ->
            val initials = user.name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "U" }
            val isEmailVerified = user.emailVerified || locallyVerifiedIds.contains(user.id)
            val platformVersionLabel = remember(user.lastPlatform, user.lastAppVersion) {
                val p = user.lastPlatform.lowercase()
                val ver = user.lastAppVersion.trim().trimStart('v', 'V')
                when {
                    p.contains("ios") -> if (ver.isNotEmpty()) "iOS v$ver" else "iOS"
                    p.contains("android") || p.contains("mobile") -> if (ver.isNotEmpty()) "Android v$ver" else "Mobile"
                    p == "web" -> "Web"
                    ver.isNotEmpty() -> "v$ver"
                    else -> ""
                }
            }
            val metaLine = buildList {
                add(if (user.isDeleted) "Archived" else if (user.isOnline) "Online now" else "Active ${user.lastActiveAt}")
                if (platformVersionLabel.isNotBlank()) add(platformVersionLabel)
                if (user.department.isNotBlank()) add(user.department)
                else if (user.position.isNotBlank()) add(user.position)
                add("${user.activeTokens} token${if (user.activeTokens == 1) "" else "s"}")
            }.joinToString(" · ")

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { openUserDetail(user) },
                shape = RoundedCornerShape(26.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Squircle avatar with live emerald online ring
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .then(
                                        if (user.isOnline && !user.isDeleted) {
                                            Modifier.border(2.dp, Color(0xFF1B8A5A), SquircleShape)
                                        } else {
                                            Modifier
                                        },
                                    ),
                                shape = SquircleShape,
                                color = if (user.isSuspended || user.isDeleted) colors.errorContainer else colors.primaryContainer,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (user.isSuspended || user.isDeleted) colors.onErrorContainer else colors.onPrimaryContainer,
                                    )
                                }
                            }
                            if (user.isOnline || user.isSuspended || user.isDeleted) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerLow)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(if (user.isSuspended || user.isDeleted) colors.error else Color(0xFF1B8A5A)),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (user.isOnline && !user.isDeleted) Color(0xFF1B8A5A) else colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (user.isSuspended || user.isDeleted) colors.errorContainer else colors.surfaceContainerHigh,
                        ) {
                            Text(
                                text = when {
                                    user.isDeleted -> "Archived"
                                    user.isSuspended -> "Suspended"
                                    else -> user.roleLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (user.isSuspended || user.isDeleted) colors.onErrorContainer else colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    // Compact quick actions row + Manage/Edit trigger
                    if (user.isDeleted) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    platformActions.performHapticFeedback(HapticPattern.Success)
                                    if (isLive) {
                                        scope.launch {
                                            restoreAdminUser(institution.serverUrl, authToken.orEmpty(), user.id)
                                                .onSuccess { restored ->
                                                    localArchivedIds = localArchivedIds - user.id
                                                    localOverrides = localOverrides + (restored.id to restored.toManagedUser())
                                                    serverResults = serverResults?.filterNot { it.id == user.id }
                                                    feedback = "Restored ${restored.name}'s account."
                                                }
                                                .onFailure { err -> feedback = "Restore failed: ${err.message}" }
                                        }
                                    } else {
                                        localArchivedIds = localArchivedIds - user.id
                                        localOverrides = localOverrides + (user.id to user.copy(isDeleted = false))
                                        feedback = "Restored ${user.name}'s account."
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore Account")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledTonalButton(
                                onClick = { openUserDetail(user) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Manage & Edit")
                            }
                            OutlinedButton(
                                onClick = {
                                    suspendConfirmBio = true
                                    suspendConfirmUser = user
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (user.isSuspended) colors.primary else colors.error,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (user.isSuspended) Icons.Outlined.CheckCircle else Icons.Outlined.Block,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (user.isSuspended) "Reactivate" else "Suspend")
                            }
                            if (!isEmailVerified) {
                                Surface(
                                    shape = SquircleShape,
                                    color = colors.tertiaryContainer,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    IconButton(
                                        onClick = {
                                            locallyVerifiedIds = locallyVerifiedIds + user.id
                                            platformActions.performHapticFeedback(HapticPattern.Success)
                                            if (isLive) {
                                                scope.launch {
                                                    verifyAdminUserEmail(institution.serverUrl, authToken.orEmpty(), user.id)
                                                        .onSuccess { feedback = "Verified ${user.email}." }
                                                        .onFailure { err -> feedback = "Verify failed: ${err.message}" }
                                                }
                                            } else {
                                                feedback = "Marked ${user.email} as verified."
                                            }
                                        },
                                    ) {
                                        Icon(Icons.Outlined.MarkEmailRead, contentDescription = "Verify email", tint = colors.onTertiaryContainer, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else if (user.email.isNotBlank()) {
                                Surface(
                                    shape = SquircleShape,
                                    color = colors.surfaceContainerHigh,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    IconButton(onClick = { platformActions.openEmail(user.email, subject = "[${institution.shortCode} Admin] Account Notice") }) {
                                        Icon(Icons.Outlined.Email, contentDescription = "Email ${user.name}", tint = colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLive && usersPageMeta.hasMore) {
            KoButton(
                text = if (loadingMoreUsers) "Loading more…" else "Load more (${serverResults?.size ?: filtered.size} of ${usersPageMeta.total})",
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Medium,
                loading = loadingMoreUsers,
                onClick = {
                    runServerUserSearch(
                        query = searchQuery,
                        mode = filterMode,
                        page = usersPageMeta.currentPage + 1,
                        append = true,
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }

    // Destructive confirmation dialog for suspending/reactivating a user from the card list
    suspendConfirmUser?.let { targetUser ->
        val willSuspend = !targetUser.isSuspended
        KoDestructiveConfirmDialog(
            eyebrow = if (willSuspend) "Suspend Account" else "Reactivate Account",
            title = if (willSuspend) "Suspend ${targetUser.name}?" else "Reactivate ${targetUser.name}?",
            body = if (willSuspend) {
                "Suspending immediately revokes all active mobile/web sessions and blocks ${targetUser.email} from signing in until reactivated."
            } else {
                "This restores portal sign-in access for ${targetUser.email}."
            },
            confirmText = if (willSuspend) "Suspend User" else "Reactivate",
            requireBiometricOption = true,
            biometricEnabled = suspendConfirmBio,
            onBiometricEnabledChange = { suspendConfirmBio = it },
            onDismiss = { suspendConfirmUser = null },
            onConfirm = {
                val applyToggle: () -> Unit = {
                    suspendConfirmUser = null
                    val nextSuspended = !targetUser.isSuspended
                    portalState.setUserSuspended(targetUser.id, nextSuspended)
                    localOverrides = localOverrides + (targetUser.id to targetUser.copy(isSuspended = nextSuspended))
                    platformActions.performHapticFeedback(HapticPattern.Warning)
                    if (isLive) {
                        scope.launch {
                            toggleAdminUserSuspension(institution.serverUrl, authToken.orEmpty(), targetUser.id)
                                .onSuccess {
                                    feedback = if (it) "${targetUser.name} suspended." else "${targetUser.name} reactivated."
                                    silentPortalRefresh()
                                }
                                .onFailure { feedback = "Updated locally (server: ${it.message})" }
                        }
                    } else {
                        feedback = if (nextSuspended) "${targetUser.name} suspended." else "${targetUser.name} reactivated."
                    }
                }
                if (suspendConfirmBio) {
                    platformActions.authenticateWithPasskeyOrDeviceLock(
                        title = if (willSuspend) "Suspend ${targetUser.name}" else "Reactivate ${targetUser.name}",
                        subtitle = "Confirm admin security action with biometrics",
                        onSuccess = applyToggle,
                        onError = { err ->
                            suspendConfirmUser = null
                            feedback = err
                        },
                    )
                } else {
                    applyToggle()
                }
            },
        )
    }

    // Full User Detail & Management Modal Sheet
    activeUserDetail?.let { detail ->
        AdminUserDetailSheet(
            detail = detail,
            loading = loadingUserDetail,
            actionBusy = userDetailBusy,
            statusMessage = userDetailMessage,
            onDismiss = {
                activeUserDetail = null
                userDetailMessage = null
            },
            onEdit = {
                userFormError = null
                editingUserDetail = detail
            },
            onToggleSuspend = {
                val actionTitle = if (detail.isSuspended) "Reactivate ${detail.name}" else "Suspend ${detail.name}"
                platformActions.authenticateWithPasskeyOrDeviceLock(
                    title = actionTitle,
                    subtitle = "Confirm admin security action with biometrics",
                    onSuccess = {
                        val nextSuspended = !detail.isSuspended
                        portalState.setUserSuspended(detail.id, nextSuspended)
                        activeUserDetail = detail.copy(isSuspended = nextSuspended, activeTokens = if (nextSuspended) 0 else detail.activeTokens)
                        localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(isSuspended = nextSuspended))
                        platformActions.performHapticFeedback(HapticPattern.Warning)
                        if (isLive) {
                            userDetailBusy = true
                            scope.launch {
                                toggleAdminUserSuspension(institution.serverUrl, authToken.orEmpty(), detail.id)
                                    .onSuccess { suspended ->
                                        val msg = if (suspended) "${detail.name} suspended and tokens revoked." else "${detail.name} reactivated."
                                        userDetailMessage = msg
                                        feedback = msg
                                        silentPortalRefresh()
                                    }
                                    .onFailure { err -> userDetailMessage = err.message }
                                userDetailBusy = false
                            }
                        } else {
                            userDetailMessage = if (nextSuspended) "${detail.name} suspended." else "${detail.name} reactivated."
                        }
                    },
                    onError = { err -> userDetailMessage = err },
                )
            },
            onRevokeSessions = {
                portalState.markUserTokensRevoked(detail.id)
                activeUserDetail = detail.copy(activeTokens = 0, tokens = emptyList())
                localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(activeTokens = 0))
                platformActions.performHapticFeedback(HapticPattern.Tick)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        revokeAdminUserSessions(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess { msg ->
                                userDetailMessage = msg
                                feedback = msg
                            }
                            .onFailure { err -> userDetailMessage = "Revoke failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    userDetailMessage = "Signed out ${detail.name}'s active sessions."
                }
            },
            onSendPasswordReset = {
                platformActions.performHapticFeedback(HapticPattern.Tick)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        sendAdminUserPasswordReset(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess { msg ->
                                userDetailMessage = msg
                                feedback = msg
                            }
                            .onFailure { err -> userDetailMessage = "Reset failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    userDetailMessage = "Password reset link queued for ${detail.email}."
                }
            },
            onVerifyEmail = {
                locallyVerifiedIds = locallyVerifiedIds + detail.id
                activeUserDetail = detail.copy(emailVerified = true)
                localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(emailVerified = true))
                platformActions.performHapticFeedback(HapticPattern.Success)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        verifyAdminUserEmail(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess {
                                userDetailMessage = "Marked ${detail.email} as verified."
                                feedback = "Verified ${detail.email}."
                            }
                            .onFailure { err -> userDetailMessage = "Verify failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    userDetailMessage = "Marked ${detail.email} as verified."
                }
            },
            onResetTwoFactor = {
                platformActions.performHapticFeedback(HapticPattern.Warning)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        resetAdminUserTwoFactor(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess { msg ->
                                activeUserDetail = detail.copy(twoFactorEnabled = false, mfaConfigured = false)
                                localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(twoFactorEnabled = false))
                                userDetailMessage = msg
                                feedback = msg
                            }
                            .onFailure { err -> userDetailMessage = "Reset 2FA failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    activeUserDetail = detail.copy(twoFactorEnabled = false, mfaConfigured = false)
                    localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(twoFactorEnabled = false))
                    userDetailMessage = "Reset two-factor authentication for ${detail.name}."
                }
            },
            onArchive = {
                platformActions.performHapticFeedback(HapticPattern.Warning)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        archiveAdminUser(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess { msg ->
                                localArchivedIds = localArchivedIds + detail.id
                                localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(isDeleted = true))
                                activeUserDetail = null
                                feedback = msg
                                silentPortalRefresh()
                            }
                            .onFailure { err -> userDetailMessage = "Archive failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    localArchivedIds = localArchivedIds + detail.id
                    localOverrides = localOverrides + (detail.id to detail.toManagedUser().copy(isDeleted = true))
                    activeUserDetail = null
                    feedback = "Archived ${detail.name}'s account."
                }
            },
            onRestore = {
                platformActions.performHapticFeedback(HapticPattern.Success)
                if (isLive) {
                    userDetailBusy = true
                    scope.launch {
                        restoreAdminUser(institution.serverUrl, authToken.orEmpty(), detail.id)
                            .onSuccess { restored ->
                                localArchivedIds = localArchivedIds - detail.id
                                localOverrides = localOverrides + (restored.id to restored.toManagedUser())
                                activeUserDetail = restored
                                userDetailMessage = "Restored ${restored.name}'s account."
                                feedback = "Restored ${restored.name}'s account."
                                silentPortalRefresh()
                            }
                            .onFailure { err -> userDetailMessage = "Restore failed: ${err.message}" }
                        userDetailBusy = false
                    }
                } else {
                    localArchivedIds = localArchivedIds - detail.id
                    val restored = detail.copy(isDeleted = false)
                    localOverrides = localOverrides + (restored.id to restored.toManagedUser())
                    activeUserDetail = restored
                    userDetailMessage = "Restored ${restored.name}'s account."
                }
            },
            onOpenLinkedStudent = onOpenStudentRecord?.let { opener ->
                { studentDbId, fullName, studentId ->
                    activeUserDetail = null
                    opener(studentDbId, fullName, studentId)
                }
            },
        )
    }

    // Create New User Modal Sheet
    if (showCreateUserSheet) {
        AdminUserFormSheet(
            existing = null,
            options = managementOptions,
            saving = savingUserForm,
            error = userFormError,
            onDismiss = {
                showCreateUserSheet = false
                userFormError = null
            },
            onSubmit = { payload ->
                userFormError = null
                if (isLive) {
                    savingUserForm = true
                    scope.launch {
                        createAdminUser(institution.serverUrl, authToken.orEmpty(), payload)
                            .onSuccess { created ->
                                localCreated = listOf(created.toManagedUser()) + localCreated
                                platformActions.performHapticFeedback(HapticPattern.Success)
                                feedback = "Created user account for ${created.name}."
                                showCreateUserSheet = false
                                activeUserDetail = created
                                silentPortalRefresh()
                            }
                            .onFailure { err -> userFormError = err.message ?: "Failed to create user." }
                        savingUserForm = false
                    }
                } else {
                    val roleLabel = managementOptions.roles.firstOrNull { it.value == payload.role }?.label ?: payload.role
                    val created = AdminUserDetail(
                        id = "u-new-${localCreated.size + 100}",
                        name = payload.name,
                        email = payload.email,
                        role = payload.role,
                        roleLabel = roleLabel,
                        phone = payload.phone.orEmpty(),
                        departmentId = payload.departmentId.orEmpty(),
                        department = payload.department.orEmpty(),
                        position = payload.position.orEmpty(),
                        address = payload.address.orEmpty(),
                        bio = payload.bio.orEmpty(),
                        emailVerified = payload.emailVerified,
                        createdAt = "Today",
                        lastActiveAt = "Just now",
                    )
                    localCreated = listOf(created.toManagedUser()) + localCreated
                    platformActions.performHapticFeedback(HapticPattern.Success)
                    feedback = "Created user account for ${created.name}."
                    showCreateUserSheet = false
                    activeUserDetail = created
                }
            },
        )
    }

    // Edit Existing User Modal Sheet
    editingUserDetail?.let { target ->
        AdminUserFormSheet(
            existing = target,
            options = managementOptions,
            saving = savingUserForm,
            error = userFormError,
            onDismiss = {
                editingUserDetail = null
                userFormError = null
            },
            onSubmit = { payload ->
                userFormError = null
                if (isLive) {
                    savingUserForm = true
                    scope.launch {
                        updateAdminUser(institution.serverUrl, authToken.orEmpty(), target.id, payload)
                            .onSuccess { updated ->
                                activeUserDetail = updated
                                localOverrides = localOverrides + (updated.id to updated.toManagedUser())
                                platformActions.performHapticFeedback(HapticPattern.Success)
                                userDetailMessage = "Updated ${updated.name}'s account."
                                feedback = "Updated ${updated.name}'s account."
                                editingUserDetail = null
                                silentPortalRefresh()
                            }
                            .onFailure { err -> userFormError = err.message ?: "Failed to update user." }
                        savingUserForm = false
                    }
                } else {
                    val roleLabel = managementOptions.roles.firstOrNull { it.value == payload.role }?.label ?: target.roleLabel
                    val updated = target.copy(
                        name = payload.name,
                        email = payload.email,
                        role = payload.role,
                        roleLabel = roleLabel,
                        phone = payload.phone.orEmpty(),
                        departmentId = payload.departmentId.orEmpty(),
                        department = payload.department.orEmpty(),
                        position = payload.position.orEmpty(),
                        address = payload.address.orEmpty(),
                        bio = payload.bio.orEmpty(),
                        emailVerified = payload.emailVerified,
                        twoFactorEnabled = payload.twoFactorEnabled ?: target.twoFactorEnabled,
                    )
                    activeUserDetail = updated
                    localOverrides = localOverrides + (updated.id to updated.toManagedUser())
                    platformActions.performHapticFeedback(HapticPattern.Success)
                    userDetailMessage = "Updated ${updated.name}'s account."
                    feedback = "Updated ${updated.name}'s account."
                    editingUserDetail = null
                }
            },
        )
    }
}

/** Help Desk Ticket Triage with Camera ID Scan Filter + Bottom Sheet Conversation Thread. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTicketsSection(
    account: PortalAccount,
    tickets: List<AdminHelpTicket>,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    offlineRoster: List<AdminRosterLookup> = emptyList(),
    initialQuery: String = "",
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var filterStatus by remember { mutableStateOf("Open") }
    var activeSheetTicketId by remember { mutableStateOf<String?>(null) }
    var replyDraft by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    val effectiveTickets = portalState.applyAdminTicketOverrides(tickets)
    val filters = listOf("Open", "Urgent", "Resolved", "All")
    val filtered = effectiveTickets.filter { t ->
        val matchesStatus = when (filterStatus) {
            "Open" -> t.status == AdminTicketStatus.Open || t.status == AdminTicketStatus.InProgress
            "Urgent" -> (t.priority == AdminTicketPriority.Urgent || t.priority == AdminTicketPriority.High) &&
                t.status != AdminTicketStatus.Resolved && t.status != AdminTicketStatus.Closed
            "Resolved" -> t.status == AdminTicketStatus.Resolved || t.status == AdminTicketStatus.Closed
            else -> true
        }
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            t.subject.contains(q, ignoreCase = true) ||
            t.message.contains(q, ignoreCase = true) ||
            t.reporterName.contains(q, ignoreCase = true) ||
            t.reporterEmail.contains(q, ignoreCase = true) ||
            t.id.contains(q, ignoreCase = true)
        matchesStatus && matchesQuery
    }

    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            KoTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = Icons.Outlined.Search,
                placeholder = "Search or scan student ID…",
                singleLine = true,
                cornerRadius = 999.dp,
            )
        }
        AdminScanIconButton(
            contentDescription = "Scan student QR or barcode to filter support tickets",
            onClick = {
                platformActions.scanStudentCode(
                    title = "Scan Student Tickets",
                    subtitle = "Scan student QR or barcode to find their help desk tickets",
                    onScanned = { result ->
                        scope.launch {
                            val resolved = resolveScannedStudent(
                                rawValue = result.rawValue,
                                formatLabel = result.formatLabel,
                                offlineRoster = offlineRoster,
                                institution = institution,
                                authToken = authToken,
                            )
                            val q = resolved?.userSearchQuery ?: result.rawValue.trim()
                            filterStatus = "All"
                            searchQuery = q
                            platformActions.performHapticFeedback(HapticPattern.Success)
                            feedback = resolved?.let { "Filtered tickets for ${it.badgeTitle} (${result.formatLabel})." }
                                ?: "Filtered tickets for $q (${result.formatLabel})."
                        }
                    },
                    onInfo = { feedback = it },
                )
            },
        )
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters) { mode ->
            KoMorphChip(
                label = mode,
                selected = filterStatus == mode,
                onClick = { filterStatus = mode },
            )
        }
    }

    feedback?.let { msg ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.primaryContainer,
        ) {
            Text(
                text = msg,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }

    if (filtered.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceContainerLow,
        ) {
            Text(
                text = "All clear — no tickets in \"$filterStatus\".",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(18.dp),
            )
        }
        return
    }

    filtered.forEach { ticket ->
        val isUrgent = ticket.priority == AdminTicketPriority.Urgent || ticket.priority == AdminTicketPriority.High
        val isResolved = ticket.status == AdminTicketStatus.Resolved || ticket.status == AdminTicketStatus.Closed

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = TimelineCardShape,
            color = colors.surfaceContainerLow,
            border = if (isUrgent && !isResolved) BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)) else null,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isUrgent) colors.errorContainer else colors.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = if (isUrgent) colors.onErrorContainer else colors.primary,
                            )
                            Text(
                                text = "#${ticket.id} · ${ticket.priority.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isUrgent) colors.onErrorContainer else colors.onSurface,
                            )
                        }
                    }
                    Text(
                        text = "${ticket.status.label} · ${ticket.createdAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                Text(
                    text = ticket.subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${ticket.reporterName} · ${ticket.reporterEmail}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = ticket.message,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            activeSheetTicketId = ticket.id
                            replyDraft = ""
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Thread (${ticket.replies.size})")
                    }
                    OutlinedButton(
                        onClick = {
                            val nextStatus = if (isResolved) AdminTicketStatus.Open else AdminTicketStatus.Resolved
                            portalState.setAdminTicketStatus(ticket.id, nextStatus)
                            platformActions.performHapticFeedback(HapticPattern.Success)
                            if (isLive) {
                                scope.launch {
                                    updateAdminTicketStatus(institution.serverUrl, authToken.orEmpty(), ticket.id, nextStatus.apiValue)
                                        .onSuccess { feedback = "Ticket #${ticket.id} marked ${nextStatus.label}." }
                                        .onFailure { err -> feedback = "Updated locally (server: ${err.message})" }
                                }
                            } else {
                                feedback = "Ticket #${ticket.id} marked ${nextStatus.label}."
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isResolved) "Reopen" else "Resolve")
                    }
                }
            }
        }
    }

    val sheetTicket = activeSheetTicketId?.let { id -> effectiveTickets.firstOrNull { it.id == id } }
    if (sheetTicket != null) {
        KoBottomSheet(
            onDismissRequest = { activeSheetTicketId = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "TICKET #${sheetTicket.id} · ${sheetTicket.priority.label.uppercase()}",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                )
                Text(
                    text = sheetTicket.subject,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${sheetTicket.reporterName}: ${sheetTicket.message}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                if (sheetTicket.replies.isNotEmpty()) {
                    HorizontalDivider()
                    sheetTicket.replies.forEach { reply ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerHigh,
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "${reply.author} · ${reply.createdAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                )
                                Text(text = reply.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        label = "Reply or tap Mic to dictate",
                        placeholder = "Write a response…",
                        singleLine = false,
                        maxLines = 4,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = SquircleShape,
                        color = colors.primaryContainer,
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = {
                                platformActions.captureVoiceInput(
                                    prompt = "Dictate reply for ticket #${sheetTicket.id}",
                                    onResult = { spoken -> replyDraft = if (replyDraft.isBlank()) spoken else "$replyDraft $spoken" },
                                    onError = { err -> feedback = err },
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Dictate reply", tint = colors.onPrimaryContainer)
                        }
                    }
                }
                Button(
                    onClick = {
                        val clean = replyDraft.trim()
                        if (clean.isEmpty()) return@Button
                        portalState.addAdminTicketReply(
                            ticketId = sheetTicket.id,
                            reply = AdminTicketReply(
                                id = "R-${sheetTicket.replies.size + 10}",
                                author = account.name ?: "Admin",
                                message = clean,
                                createdAt = "Just now",
                            ),
                        )
                        if (sheetTicket.status == AdminTicketStatus.Open) {
                            portalState.setAdminTicketStatus(sheetTicket.id, AdminTicketStatus.InProgress)
                        }
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        replyDraft = ""
                        if (isLive) {
                            scope.launch {
                                replyAdminTicket(institution.serverUrl, authToken.orEmpty(), sheetTicket.id, clean)
                                    .onSuccess { feedback = "Reply posted to ticket #${sheetTicket.id}." }
                                    .onFailure { err -> feedback = "Saved locally (server: ${err.message})" }
                            }
                        } else {
                            feedback = "Reply posted to ticket #${sheetTicket.id}."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Reply")
                }
            }
        }
    }
}

/** Grouped 36dp Expressive Settings Surface for Biometric-Guarded Campus Feature Toggles. */
@Composable
fun AdminFeatureTogglesCard(
    toggles: List<AdminFeatureToggle>,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
) {
    if (toggles.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    var statusNote by remember { mutableStateOf<String?>(null) }
    val effectiveToggles = portalState.applyFeatureToggleOverrides(toggles)
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(36.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = SquircleShape,
                        color = colors.primaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.ToggleOn, contentDescription = null, tint = colors.onPrimaryContainer)
                        }
                    }
                    Column {
                        Text(
                            text = "Campus Feature Toggles",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Biometric-guarded module kill-switches",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            }

            effectiveToggles.forEachIndexed { idx, toggle ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = toggle.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = toggle.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    KoSwitch(
                        checked = toggle.enabled,
                        contentDescription = toggle.label,
                        onCheckedChange = { next ->
                            platformActions.authenticateWithPasskeyOrDeviceLock(
                                title = "${if (next) "Enable" else "Disable"} ${toggle.label}",
                                subtitle = "Confirm live campus module change",
                                onSuccess = {
                                    portalState.setFeatureToggle(toggle.key, next)
                                    platformActions.performHapticFeedback(HapticPattern.Success)
                                    if (isLive) {
                                        scope.launch {
                                            updateAdminFeatureToggle(institution.serverUrl, authToken.orEmpty(), toggle.key, next)
                                                .onSuccess {
                                                    statusNote = "${toggle.label} ${if (next) "enabled" else "disabled"} on server."
                                                    silentPortalRefresh()
                                                }
                                                .onFailure { err -> statusNote = "Updated locally (server: ${err.message})" }
                                        }
                                    } else {
                                        statusNote = "${toggle.label} ${if (next) "enabled" else "disabled"}."
                                    }
                                },
                                onError = { err -> statusNote = err },
                            )
                        },
                    )
                }
                if (idx < effectiveToggles.lastIndex) {
                    HorizontalDivider()
                }
            }

            statusNote?.let { msg ->
                Text(text = msg, style = MaterialTheme.typography.labelMedium, color = colors.primary)
            }
        }
    }
}

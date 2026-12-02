package com.example.myapplication.ui.admin

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminPlatformTrendPoint
import com.example.myapplication.portal.AdminPlatformUsage
import com.example.myapplication.portal.AdminServerMetrics
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

/**
 * Material 3 Expressive Live Presence & Platform Popularity (Mobile App vs. Web Portal) card
 * for the Admin Portal Dashboard.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPlatformAdoptionCard(
    metrics: AdminServerMetrics,
    usage7d: AdminPlatformUsage,
    usage30d: AdminPlatformUsage,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var use30Days by remember { mutableStateOf(false) }
    val activeUsage = if (use30Days) usage30d else usage7d

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header + 7D / 30D morphing pill toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = SoftStarburstShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLATFORM ADOPTION",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = colors.primary,
                    )
                    Text(
                        text = "Mobile vs. Web",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PeriodPill(label = "7D", selected = !use30Days) { use30Days = false }
                    PeriodPill(label = "30D", selected = use30Days) { use30Days = true }
                }
            }

            // Live Online Now split banner (NotchShape)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.2f)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "ONLINE RIGHT NOW",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                            Text(
                                text = "${metrics.onlineTotal} active",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onPrimaryContainer,
                            )
                        }
                        val winnerText = when (activeUsage.popularPlatform) {
                            "mobile" -> "Mobile leads · ${activeUsage.mobileSharePercent}%"
                            "web" -> "Web leads · ${activeUsage.webSharePercent}%"
                            else -> if (activeUsage.totalActiveUsers > 0) "Even 50/50 split" else "Tracking live"
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Text(
                                text = winnerText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LivePlatformPill(
                            label = "Mobile",
                            count = metrics.onlineMobile,
                            icon = Icons.Outlined.PhoneAndroid,
                            modifier = Modifier.weight(1f),
                        )
                        LivePlatformPill(
                            label = "Web",
                            count = metrics.onlineWeb,
                            icon = Icons.Outlined.Language,
                            modifier = Modifier.weight(1f),
                        )
                        LivePlatformPill(
                            label = "Both",
                            count = metrics.onlineBoth,
                            icon = Icons.Outlined.Devices,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Share bar (Mobile vs. Web over active period)
            val mobileFrac by animateFloatAsState(
                targetValue = if (activeUsage.mobileSharePercent + activeUsage.webSharePercent > 0) {
                    (activeUsage.mobileSharePercent / 100f).coerceIn(0.06f, 0.94f)
                } else {
                    0.5f
                },
                animationSpec = KoMotion.gentle,
                label = "platformShare",
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Mobile App · ${activeUsage.mobileUsers} (${activeUsage.mobileSharePercent}%)",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = colors.primary,
                    )
                    Text(
                        text = "Web · ${activeUsage.webUsers} (${activeUsage.webSharePercent}%)",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = colors.tertiary,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape),
                ) {
                    val gap = 4.dp.toPx()
                    val mobileWidth = (size.width - gap) * mobileFrac
                    drawRoundRect(
                        color = colors.primary,
                        topLeft = Offset.Zero,
                        size = Size(mobileWidth.coerceAtLeast(0f), size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                    drawRoundRect(
                        color = colors.tertiary,
                        topLeft = Offset(mobileWidth + gap, 0f),
                        size = Size((size.width - mobileWidth - gap).coerceAtLeast(0f), size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }

            // Dual-series daily trend bars (last 7 points for clean mobile readability)
            val visibleTrend = activeUsage.dailyTrend.takeLast(7)
            if (visibleTrend.isNotEmpty()) {
                PlatformDualBarChart(
                    points = visibleTrend,
                    mobileColor = colors.primary,
                    webColor = colors.tertiary,
                )
            }

            // Top mobile app versions (if any recorded)
            if (activeUsage.appVersions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ACTIVE MOBILE VERSIONS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                        color = colors.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        activeUsage.appVersions.take(4).forEach { ver ->
                            Surface(
                                shape = CircleShape,
                                color = colors.surfaceContainerHigh,
                                contentColor = colors.onSurface,
                            ) {
                                Text(
                                    text = "v${ver.version} · ${ver.users}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
private fun PeriodPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(
        targetValue = if (selected) 20.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "periodCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surfaceContainerHigh,
        animationSpec = KoMotion.color,
        label = "periodBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "periodFg",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun LivePlatformPill(
    label: String,
    count: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colors.surface.copy(alpha = 0.72f),
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(26.dp),
                shape = SquircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PlatformDualBarChart(
    points: List<AdminPlatformTrendPoint>,
    mobileColor: Color,
    webColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    val maxVal = points.maxOfOrNull { maxOf(it.mobile, it.web) }?.coerceAtLeast(1) ?: 1

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                val count = points.size.coerceAtLeast(1)
                val slotW = size.width / count
                val barW = (slotW * 0.28f).coerceIn(6.dp.toPx(), 16.dp.toPx())
                val gap = 3.dp.toPx()
                val radius = CornerRadius(barW / 2f, barW / 2f)

                points.forEachIndexed { idx, pt ->
                    val centerX = slotW * idx + slotW / 2f
                    val mobileH = ((pt.mobile.toFloat() / maxVal) * (size.height - 6.dp.toPx())).coerceAtLeast(4.dp.toPx())
                    val webH = ((pt.web.toFloat() / maxVal) * (size.height - 6.dp.toPx())).coerceAtLeast(4.dp.toPx())

                    drawRoundRect(
                        color = mobileColor,
                        topLeft = Offset(centerX - barW - gap / 2f, size.height - mobileH),
                        size = Size(barW, mobileH),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = webColor,
                        topLeft = Offset(centerX + gap / 2f, size.height - webH),
                        size = Size(barW, webH),
                        cornerRadius = radius,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { pt ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = pt.label.substringAfter(' ').ifBlank { pt.label.take(3) },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

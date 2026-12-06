package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminAppVersionStat
import com.example.myapplication.portal.AdminLivePresence
import com.example.myapplication.portal.AdminOnlineUserItem
import com.example.myapplication.portal.AdminPlatformTrendPoint
import com.example.myapplication.portal.AdminPlatformUsage
import com.example.myapplication.portal.AdminServerMetrics
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.pressScale
import kotlin.math.roundToInt

private enum class PresenceAnalyticsTab(val label: String) {
    LiveVersions("Live Versions"),
    WeekTrend("7D"),
    MonthTrend("30D"),
}

private enum class OnlinePlatformFilter(val label: String) {
    All("All"),
    Mobile("Mobile"),
    Web("Web"),
    Both("Both"),
    Outdated("Outdated"),
}

internal data class PresenceLinePoint(
    val shortLabel: String,
    val detailLabel: String,
    val mobile: Int,
    val web: Int,
)

private val LiveEmeraldLight = Color(0xFF15803D)
private val LiveEmeraldDark = Color(0xFF4ADE80)
private val OutdatedAmberLight = Color(0xFFB45309)
private val OutdatedAmberDark = Color(0xFFFBBF24)

@Composable
private fun liveEmeraldColor(): Color =
    if (MaterialTheme.colorScheme.isDarkSurface()) LiveEmeraldDark else LiveEmeraldLight

@Composable
private fun outdatedAmberColor(): Color =
    if (MaterialTheme.colorScheme.isDarkSurface()) OutdatedAmberDark else OutdatedAmberLight

/**
 * Minimalist, Cardless Material 3 Expressive **Active Users · Mobile & Web** analytics section
 * for the Admin Pulse dashboard.
 *
 * Design principles:
 * - Zero heavy nested cards or visual chrome — open canvas directly on `colors.surface`
 * - Strong typographic hierarchy with tabular numbers and ultra-fine hairline dividers
 * - Clean animated underline tab switcher (`Live Versions` · `7D` · `30D`)
 * - Smooth dual-series interactive **line chart** (tap or scrub across every day of 7D or 30D)
 * - Real-time online Mobile & Web active versions (never stale historical versions) plus a
 *   minimalist progressive-disclosure **Online Right Now** inspector sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPlatformAdoptionCard(
    metrics: AdminServerMetrics,
    livePresence: AdminLivePresence = AdminLivePresence(),
    usage7d: AdminPlatformUsage,
    usage30d: AdminPlatformUsage,
    isRefreshing: Boolean = false,
    freshnessLabel: String = "Live",
    onRefreshPresence: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val liveGreen = liveEmeraldColor()
    val dividerAlpha = if (colors.isDarkSurface()) 0.55f else 0.38f

    val effectiveLive = remember(metrics, livePresence) {
        val hasSnapshot = livePresence.onlineTotal > 0 ||
            livePresence.onlineMobile > 0 ||
            livePresence.onlineWeb > 0 ||
            livePresence.onlineUsers.isNotEmpty() ||
            livePresence.onlineAppVersions.isNotEmpty() ||
            livePresence.onlineWebVersions.isNotEmpty() ||
            livePresence.webCurrentVersion.isNotEmpty()
        if (hasSnapshot) {
            livePresence
        } else {
            AdminLivePresence(
                onlineTotal = metrics.onlineTotal,
                onlineWeb = metrics.onlineWeb,
                onlineMobile = metrics.onlineMobile,
                onlineWebOnly = (metrics.onlineWeb - metrics.onlineBoth).coerceAtLeast(0),
                onlineMobileOnly = (metrics.onlineMobile - metrics.onlineBoth).coerceAtLeast(0),
                onlineBoth = metrics.onlineBoth,
                onlineStudents = metrics.onlineStudents,
                onlineFaculty = metrics.onlineFaculty,
                onlineAdmins = metrics.onlineAdmins,
            )
        }
    }

    var activeTab by remember { mutableStateOf(PresenceAnalyticsTab.LiveVersions) }
    var showOnlineSheet by remember { mutableStateOf(false) }
    var sheetFilter by remember { mutableStateOf(OnlinePlatformFilter.All) }
    var sheetVersionFilter by remember { mutableStateOf<String?>(null) }
    var sheetVersionIsWeb by remember { mutableStateOf(false) }

    fun openOnlineInspector(
        filter: OnlinePlatformFilter = OnlinePlatformFilter.All,
        version: String? = null,
        isWebVersion: Boolean = false,
    ) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        sheetFilter = filter
        sheetVersionFilter = version
        sheetVersionIsWeb = isWebVersion
        showOnlineSheet = true
    }

    val spinTransition = rememberInfiniteTransition(label = "presenceRefreshSpin")
    val refreshRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "refreshDeg",
    )

    val topMobileVersion = effectiveLive.onlineAppVersions.firstOrNull()?.version
        ?: effectiveLive.latestMobileVersion.takeIf { it.isNotBlank() }
    val topWebVersion = effectiveLive.onlineWebVersions.firstOrNull()?.version
        ?: effectiveLive.webCurrentVersion.takeIf { it.isNotBlank() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Minimalist Editorial Header: live dot · eyebrow · hairline · subtle refresh action
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (effectiveLive.onlineTotal > 0) liveGreen else colors.outlineVariant),
            )
            Text(
                text = "ACTIVE USERS",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.onSurfaceVariant,
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = colors.outlineVariant.copy(alpha = dividerAlpha),
            )
            if (onRefreshPresence != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !isRefreshing) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRefreshPresence()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh live presence and active versions",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                rotationZ = if (isRefreshing) refreshRotation else 0f
                            },
                    )
                    Text(
                        text = if (isRefreshing) "Syncing" else "Refresh",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // 2. Cardless Live Presence Readout + Clean 3-Column Platform Split
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = formatPresenceCount(effectiveLive.onlineTotal),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurface,
                        )
                        Text(
                            text = "online",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp),
                        )
                    }
                    Text(
                        text = "${effectiveLive.windowMinutes}m window · $freshnessLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.78f),
                    )
                }

                // Quiet editorial link button — zero heavy box
                val inspectInteraction = remember { MutableInteractionSource() }
                val inspectScale = pressScale(inspectInteraction, 0.95f)
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = inspectScale
                            scaleY = inspectScale
                        }
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = inspectInteraction,
                            indication = null,
                        ) { openOnlineInspector(OnlinePlatformFilter.All) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Inspect",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Inspect online users and active versions",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Minimalist 3-column metric strip (no icon blobs, crisp color dots & hairlines)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MinimalPlatformMetric(
                    label = "Mobile",
                    count = effectiveLive.onlineMobile,
                    versionHint = topMobileVersion?.let(::formatVersionDisplay) ?: "App",
                    dotColor = colors.primary,
                    onClick = { openOnlineInspector(OnlinePlatformFilter.Mobile) },
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(colors.outlineVariant.copy(alpha = dividerAlpha)),
                )
                MinimalPlatformMetric(
                    label = "Web",
                    count = effectiveLive.onlineWeb,
                    versionHint = topWebVersion?.let(::formatVersionDisplay) ?: "Browser",
                    dotColor = colors.tertiary,
                    onClick = { openOnlineInspector(OnlinePlatformFilter.Web) },
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(colors.outlineVariant.copy(alpha = dividerAlpha)),
                )
                MinimalPlatformMetric(
                    label = "Both",
                    count = effectiveLive.onlineBoth,
                    versionHint = "Cross-device",
                    dotColor = colors.secondary,
                    onClick = { openOnlineInspector(OnlinePlatformFilter.Both) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Whisper-thin 4.dp proportional split bar
            val liveDenom = effectiveLive.onlineMobile + effectiveLive.onlineWeb
            val liveMobilePct = if (liveDenom > 0) ((effectiveLive.onlineMobile * 100f) / liveDenom).roundToInt() else 0
            val liveWebPct = if (liveDenom > 0) (100 - liveMobilePct) else 0
            MinimalSplitLine(
                mobileCount = effectiveLive.onlineMobile,
                webCount = effectiveLive.onlineWeb,
                mobilePercent = liveMobilePct,
                webPercent = liveWebPct,
                emptyHint = "No active mobile or web sessions in the last ${effectiveLive.windowMinutes}m",
            )
        }

        // 3. Minimalist Underline Tab Switcher: Live Versions · 7D · 30D
        MinimalUnderlineTabs(
            selected = activeTab,
            onSelect = { tab ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                activeTab = tab
            },
        )

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(110))
            },
            label = "minimalPresenceMode",
        ) { mode ->
            when (mode) {
                PresenceAnalyticsTab.LiveVersions -> {
                    MinimalLiveVersionsPanel(
                        live = effectiveLive,
                        onOpenVersionFilter = { version, isWeb ->
                            openOnlineInspector(
                                filter = if (isWeb) OnlinePlatformFilter.Web else OnlinePlatformFilter.Mobile,
                                version = version,
                                isWebVersion = isWeb,
                            )
                        },
                        onInspectAllOnline = { openOnlineInspector(OnlinePlatformFilter.All) },
                    )
                }

                PresenceAnalyticsTab.WeekTrend -> {
                    MinimalTrendLinePanel(
                        usage = usage7d,
                        periodLabel = "Last 7 days",
                    )
                }

                PresenceAnalyticsTab.MonthTrend -> {
                    MinimalTrendLinePanel(
                        usage = usage30d,
                        periodLabel = "Last 30 days",
                    )
                }
            }
        }
    }

    if (showOnlineSheet) {
        OnlineUsersPresenceSheet(
            live = effectiveLive,
            initialFilter = sheetFilter,
            initialVersionFilter = sheetVersionFilter,
            initialVersionIsWeb = sheetVersionIsWeb,
            isRefreshing = isRefreshing,
            freshnessLabel = freshnessLabel,
            onRefresh = onRefreshPresence,
            onDismiss = { showOnlineSheet = false },
        )
    }
}

@Composable
private fun MinimalPlatformMetric(
    label: String,
    count: Int,
    versionHint: String,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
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
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = formatPresenceCount(count),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.onSurface,
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = versionHint,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontFeatureSettings = "tnum",
            ),
            color = colors.onSurfaceVariant.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MinimalSplitLine(
    mobileCount: Int,
    webCount: Int,
    mobilePercent: Int,
    webPercent: Int,
    emptyHint: String,
) {
    val colors = MaterialTheme.colorScheme
    val hasAny = mobileCount > 0 || webCount > 0
    val targetMobileFrac = when {
        !hasAny -> 0f
        webCount <= 0 -> 1f
        mobileCount <= 0 -> 0f
        else -> (mobilePercent / 100f).coerceIn(0.06f, 0.94f)
    }
    val animatedMobileFrac by animateFloatAsState(
        targetValue = targetMobileFrac,
        animationSpec = KoMotion.gentle,
        label = "minimalSplitFrac",
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (hasAny) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Mobile $mobilePercent%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Web $webPercent%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.tertiary,
                )
            }
        } else {
            Text(
                text = emptyHint,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.75f),
            )
        }

        val trackColor = colors.outlineVariant.copy(alpha = 0.3f)
        val mobileColor = colors.primary
        val webColor = colors.tertiary
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
        ) {
            val r = CornerRadius(size.height / 2f, size.height / 2f)
            if (!hasAny) {
                drawRoundRect(color = trackColor, size = size, cornerRadius = r)
                return@Canvas
            }
            if (mobileCount > 0 && webCount <= 0) {
                drawRoundRect(color = mobileColor, size = size, cornerRadius = r)
                return@Canvas
            }
            if (webCount > 0 && mobileCount <= 0) {
                drawRoundRect(color = webColor, size = size, cornerRadius = r)
                return@Canvas
            }
            val gap = 3.dp.toPx()
            val mobileW = ((size.width - gap) * animatedMobileFrac).coerceAtLeast(0f)
            val webW = (size.width - mobileW - gap).coerceAtLeast(0f)
            drawRoundRect(
                color = mobileColor,
                topLeft = Offset.Zero,
                size = Size(mobileW, size.height),
                cornerRadius = r,
            )
            drawRoundRect(
                color = webColor,
                topLeft = Offset(mobileW + gap, 0f),
                size = Size(webW, size.height),
                cornerRadius = r,
            )
        }
    }
}

@Composable
private fun MinimalUnderlineTabs(
    selected: PresenceAnalyticsTab,
    onSelect: (PresenceAnalyticsTab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tabs = PresenceAnalyticsTab.entries
    val selectedIndex = tabs.indexOf(selected).coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "minimalTabIndicator",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEach { tab ->
                val isSelected = tab == selected
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
                    animationSpec = KoMotion.color,
                    label = "tabColor_${tab.name}",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .clickable { onSelect(tab) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
        val trackColor = colors.outlineVariant.copy(alpha = 0.38f)
        val indicatorColor = colors.primary
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
        ) {
            drawRect(
                color = trackColor,
                topLeft = Offset(0f, size.height - 1.dp.toPx()),
                size = Size(size.width, 1.dp.toPx()),
            )
            val segW = size.width / tabs.size
            val inset = segW * 0.14f
            val indW = (segW - inset * 2f).coerceAtLeast(12.dp.toPx())
            val startX = animatedIndex * segW + inset
            drawRoundRect(
                color = indicatorColor,
                topLeft = Offset(startX, 0f),
                size = Size(indW, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
            )
        }
    }
}

@Composable
private fun MinimalLiveVersionsPanel(
    live: AdminLivePresence,
    onOpenVersionFilter: (version: String, isWeb: Boolean) -> Unit,
    onInspectAllOnline: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hairline = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.45f else 0.32f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Mobile Online Active Versions
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MinimalSubHeader(
                title = "MOBILE VERSIONS",
                trailing = "${live.onlineMobile} online",
            )
            if (live.onlineAppVersions.isEmpty()) {
                Text(
                    text = if (live.onlineMobile > 0) {
                        "Online mobile sessions haven't reported a version header yet."
                    } else {
                        "No mobile users online in the last ${live.windowMinutes}m."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                val maxUsers = live.onlineAppVersions.maxOf { it.users }.coerceAtLeast(1)
                Column {
                    live.onlineAppVersions.forEachIndexed { idx, stat ->
                        MinimalVersionRow(
                            stat = stat,
                            maxUsers = maxUsers,
                            isWeb = false,
                            primaryAccent = colors.primary,
                            onClick = { onOpenVersionFilter(stat.version, false) },
                        )
                        if (idx < live.onlineAppVersions.lastIndex) {
                            HorizontalDivider(color = hairline)
                        }
                    }
                }
            }
        }

        // Web Online Active Version
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MinimalSubHeader(
                title = "WEB VERSION",
                trailing = "${live.onlineWeb} online",
            )
            if (live.onlineWebVersions.isEmpty()) {
                Text(
                    text = buildString {
                        append("No web users online in the last ${live.windowMinutes}m.")
                        if (live.webCurrentVersion.isNotBlank()) {
                            append(" Server: ${formatVersionDisplay(live.webCurrentVersion)}.")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                val maxUsers = live.onlineWebVersions.maxOf { it.users }.coerceAtLeast(1)
                Column {
                    live.onlineWebVersions.forEachIndexed { idx, stat ->
                        MinimalVersionRow(
                            stat = stat,
                            maxUsers = maxUsers,
                            isWeb = true,
                            primaryAccent = colors.tertiary,
                            onClick = { onOpenVersionFilter(stat.version, true) },
                        )
                        if (idx < live.onlineWebVersions.lastIndex) {
                            HorizontalDivider(color = hairline)
                        }
                    }
                }
            }
        }

        // Clean inline preview of currently online users
        if (live.onlineUsers.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ONLINE NOW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onInspectAllOnline)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (live.onlineTotal > 3) "All ${live.onlineTotal}" else "View all",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "See all online users",
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Column {
                    val previewUsers = live.onlineUsers.take(3)
                    previewUsers.forEachIndexed { idx, user ->
                        MinimalOnlineUserRow(
                            user = user,
                            latestMobileVersion = live.latestMobileVersion,
                            webCurrentVersion = live.webCurrentVersion,
                            avatarRingColor = colors.surface,
                            onClick = onInspectAllOnline,
                        )
                        if (idx < previewUsers.lastIndex) {
                            HorizontalDivider(color = hairline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalSubHeader(
    title: String,
    trailing: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.onSurfaceVariant,
        )
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = colors.onSurfaceVariant.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun MinimalVersionRow(
    stat: AdminAppVersionStat,
    maxUsers: Int,
    isWeb: Boolean,
    primaryAccent: Color,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val outdatedAmber = outdatedAmberColor()
    val fraction by animateFloatAsState(
        targetValue = (stat.users.toFloat() / maxUsers.coerceAtLeast(1)).coerceIn(0.03f, 1f),
        animationSpec = KoMotion.gentle,
        label = "minimalVerBar",
    )
    val barColor = if (stat.isLatest) primaryAccent else outdatedAmber
    val statusText = when {
        stat.isLatest && isWeb -> "Current"
        stat.isLatest -> "Latest"
        isWeb -> "Reload pending"
        else -> "Older"
    }

    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 2.dp)
    }

    Column(
        modifier = rowModifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = formatVersionDisplay(stat.version),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (stat.isLatest) primaryAccent else outdatedAmber,
                    maxLines = 1,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = formatPresenceCount(stat.users),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                if (stat.sharePercent > 0) {
                    Text(
                        text = "${stat.sharePercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant.copy(alpha = 0.48f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        val trackColor = colors.outlineVariant.copy(alpha = 0.28f)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
        ) {
            val r = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(color = trackColor, size = size, cornerRadius = r)
            drawRoundRect(
                color = barColor,
                size = Size(size.width * fraction, size.height),
                cornerRadius = r,
            )
        }
    }
}

@Composable
private fun MinimalOnlineUserRow(
    user: AdminOnlineUserItem,
    latestMobileVersion: String = "",
    webCurrentVersion: String = "",
    avatarRingColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val liveGreen = liveEmeraldColor()
    val outdatedAmber = outdatedAmberColor()
    val initials = remember(user.name) {
        user.name
            .split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "U" }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(avatarRingColor)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(liveGreen),
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${user.roleLabel} · ${user.lastSeenLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (user.onMobile) {
                val platformName = if (user.mobilePlatform == "ios") "iOS" else "Android"
                val verText = user.activeMobileVersion.takeIf { it.isNotBlank() }?.let(::formatVersionDisplay)
                val isOutdated = isUserMobileOutdated(user, latestMobileVersion)
                MinimalVersionTag(
                    text = if (verText != null) "$platformName $verText" else platformName,
                    dotColor = if (isOutdated) outdatedAmber else colors.primary,
                    textColor = if (isOutdated) outdatedAmber else colors.onSurface,
                )
            }
            if (user.onWeb) {
                val isStaleWeb = isUserWebOutdated(user, webCurrentVersion)
                val verText = user.activeWebVersion.takeIf { it.isNotBlank() }?.let(::formatVersionDisplay)
                MinimalVersionTag(
                    text = if (verText != null) "Web $verText" else "Web",
                    dotColor = if (isStaleWeb) outdatedAmber else colors.tertiary,
                    textColor = if (isStaleWeb) outdatedAmber else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MinimalVersionTag(
    text: String,
    dotColor: Color,
    textColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun MinimalTrendLinePanel(
    usage: AdminPlatformUsage,
    periodLabel: String,
) {
    val colors = MaterialTheme.colorScheme
    val hairline = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.45f else 0.32f)
    val points = remember(usage.dailyTrend) { buildPresenceLinePoints(usage.dailyTrend) }

    val leaderSummary = when (usage.popularPlatform) {
        "mobile" -> "Mobile ${usage.mobileSharePercent}%"
        "web" -> "Web ${usage.webSharePercent}%"
        else -> if (usage.totalActiveUsers > 0) "50 / 50 split" else "No activity"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Minimalist period headline
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${formatPresenceCount(usage.totalActiveUsers)} active",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                Text(
                    text = "$periodLabel · ${formatPresenceCount(usage.bothUsers)} on both",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                text = leaderSummary,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = when (usage.popularPlatform) {
                    "mobile" -> colors.primary
                    "web" -> colors.tertiary
                    else -> colors.onSurfaceVariant
                },
            )
        }

        // Cardless Interactive Smooth Dual-Series Line Chart
        if (points.isNotEmpty()) {
            MinimalistPlatformLineChart(
                points = points,
                mobileColor = colors.primary,
                webColor = colors.tertiary,
            )
        }

        // Deduplicated active versions for this period
        if (usage.appVersions.isNotEmpty() || usage.webVersions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (usage.appVersions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MinimalSubHeader(
                            title = "MOBILE · ACTIVE VERSION (${usage.periodDays}D)",
                            trailing = "${formatPresenceCount(usage.mobileUsers)} users",
                        )
                        val totalMobile = usage.mobileUsers.coerceAtLeast(usage.appVersions.sumOf { it.users }).coerceAtLeast(1)
                        val maxMobile = usage.appVersions.maxOf { it.users }.coerceAtLeast(1)
                        val latestMobile = usage.appVersions.maxWithOrNull(compareBy { versionSortKey(it.version) })?.version
                        val shown = usage.appVersions.take(4)
                        Column {
                            shown.forEachIndexed { idx, raw ->
                                val enriched = raw.copy(
                                    sharePercent = if (raw.sharePercent > 0) raw.sharePercent else ((raw.users * 100f) / totalMobile).roundToInt(),
                                    isLatest = raw.isLatest || (latestMobile != null && raw.version == latestMobile),
                                )
                                MinimalVersionRow(
                                    stat = enriched,
                                    maxUsers = maxMobile,
                                    isWeb = false,
                                    primaryAccent = colors.primary,
                                )
                                if (idx < shown.lastIndex) {
                                    HorizontalDivider(color = hairline)
                                }
                            }
                        }
                    }
                }
                if (usage.webVersions.isNotEmpty()) {
                    val outdatedAmber = outdatedAmberColor()
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MinimalSubHeader(
                            title = "WEB · ACTIVE VERSION (${usage.periodDays}D)",
                            trailing = "${formatPresenceCount(usage.webUsers)} users",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            usage.webVersions.forEach { webVer ->
                                val isStale = webVer.version.equals("Previous build", ignoreCase = true)
                                MinimalVersionTag(
                                    text = "${formatVersionDisplay(webVer.version)} · ${formatPresenceCount(webVer.users)}",
                                    dotColor = if (isStale) outdatedAmber else colors.tertiary,
                                    textColor = if (isStale) outdatedAmber else colors.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cardless, minimalist dual-series smooth cubic Bezier line chart with whisper-soft area fill,
 * interactive tap + horizontal drag scrubbing, hairline cursor, and crisp focus rings.
 */
@Composable
private fun MinimalistPlatformLineChart(
    points: List<PresenceLinePoint>,
    mobileColor: Color,
    webColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val defaultIdx = remember(points) { points.lastIndex.coerceAtLeast(0) }
    var selectedIdx by remember(points) { mutableIntStateOf(defaultIdx) }
    val safeIdx = selectedIdx.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val selected = points.getOrNull(safeIdx)
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.mobile, it.web) }?.coerceAtLeast(1) ?: 1
    }

    // Evenly-spaced axis tick indices (all points when <= 7, or 5 clean ticks across 30 days)
    val tickIndices = remember(points) {
        when {
            points.isEmpty() -> emptyList()
            points.size <= 7 -> points.indices.toList()
            else -> {
                val last = points.lastIndex
                listOf(0, last / 4, last / 2, (last * 3) / 4, last).distinct()
            }
        }
    }

    fun selectFromX(x: Float, width: Float) {
        if (points.size <= 1 || width <= 0f) return
        val frac = (x / width).coerceIn(0f, 1f)
        val idx = (frac * points.lastIndex).roundToInt().coerceIn(0, points.lastIndex)
        if (idx != selectedIdx) {
            selectedIdx = idx
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Minimalist live readout above the curve
        if (selected != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selected.detailLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MinimalLegendValue(
                        color = mobileColor,
                        label = "Mobile",
                        value = formatPresenceCount(selected.mobile),
                    )
                    MinimalLegendValue(
                        color = webColor,
                        label = "Web",
                        value = formatPresenceCount(selected.web),
                    )
                }
            }
        }

        val surfaceBg = colors.surface
        val guideColor = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.36f else 0.28f)
        val cursorColor = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.72f else 0.58f)
        val isDark = colors.isDarkSurface()

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        selectFromX(offset.x, size.width.toFloat())
                    }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        selectFromX(change.position.x, size.width.toFloat())
                    }
                },
        ) {
            if (points.isEmpty()) return@Canvas
            val padX = 6.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 8.dp.toPx()
            val chartW = (size.width - padX * 2f).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val baseY = topPad + chartH

            // Whisper-quiet horizontal baseline + midpoint dashed guide
            drawLine(
                color = guideColor,
                start = Offset(padX, baseY),
                end = Offset(size.width - padX, baseY),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = guideColor.copy(alpha = guideColor.alpha * 0.75f),
                start = Offset(padX, topPad + chartH * 0.5f),
                end = Offset(size.width - padX, topPad + chartH * 0.5f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 7f)),
            )

            fun xFor(idx: Int): Float = if (points.size == 1) {
                padX + chartW / 2f
            } else {
                padX + (idx.toFloat() / points.lastIndex) * chartW
            }

            fun yFor(value: Int): Float {
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                return baseY - ratio * chartH
            }

            val mobilePts = points.indices.map { i -> Offset(xFor(i), yFor(points[i].mobile)) }
            val webPts = points.indices.map { i -> Offset(xFor(i), yFor(points[i].web)) }

            if (points.size >= 2) {
                val mobileLine = buildSmoothCurvePath(mobilePts)
                val mobileFill = Path().apply {
                    addPath(mobileLine)
                    lineTo(mobilePts.last().x, baseY)
                    lineTo(mobilePts.first().x, baseY)
                    close()
                }
                val webLine = buildSmoothCurvePath(webPts)
                val webFill = Path().apply {
                    addPath(webLine)
                    lineTo(webPts.last().x, baseY)
                    lineTo(webPts.first().x, baseY)
                    close()
                }

                // Soft vertical fills beneath curves
                drawPath(
                    path = webFill,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            webColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                            webColor.copy(alpha = 0f),
                        ),
                        startY = topPad,
                        endY = baseY,
                    ),
                )
                drawPath(
                    path = mobileFill,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            mobileColor.copy(alpha = if (isDark) 0.20f else 0.13f),
                            mobileColor.copy(alpha = 0f),
                        ),
                        startY = topPad,
                        endY = baseY,
                    ),
                )

                // Crisp strokes
                drawPath(
                    path = webLine,
                    color = webColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
                drawPath(
                    path = mobileLine,
                    color = mobileColor,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            // Hairline vertical cursor at selected point + focused nodes
            val selX = xFor(safeIdx)
            drawLine(
                color = cursorColor,
                start = Offset(selX, topPad * 0.5f),
                end = Offset(selX, baseY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
            )

            val selWeb = webPts[safeIdx]
            drawCircle(color = surfaceBg, radius = 5.dp.toPx(), center = selWeb)
            drawCircle(color = webColor, radius = 3.5.dp.toPx(), center = selWeb)

            val selMobile = mobilePts[safeIdx]
            drawCircle(color = surfaceBg, radius = 5.5.dp.toPx(), center = selMobile)
            drawCircle(color = mobileColor, radius = 3.8.dp.toPx(), center = selMobile)
        }

        // Minimal X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            tickIndices.forEach { idx ->
                val pt = points[idx]
                val isSel = idx == safeIdx
                Text(
                    text = pt.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isSel) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.72f),
                    maxLines = 1,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            selectedIdx = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/**
 * Monotone-clamped cubic Bezier interpolation through [points] so smooth trend curves never
 * overshoot below the zero baseline or create artificial loops between sharp drops.
 */
private fun buildSmoothCurvePath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    if (points.size == 1) return path
    if (points.size == 2) {
        path.lineTo(points[1].x, points[1].y)
        return path
    }

    val n = points.size
    val tangents = FloatArray(n)
    val slopes = FloatArray(n - 1)
    for (i in 0 until n - 1) {
        val dx = (points[i + 1].x - points[i].x).coerceAtLeast(1e-4f)
        slopes[i] = (points[i + 1].y - points[i].y) / dx
    }
    tangents[0] = slopes[0]
    tangents[n - 1] = slopes[n - 2]
    for (i in 1 until n - 1) {
        tangents[i] = if (slopes[i - 1] * slopes[i] <= 0f) {
            0f
        } else {
            (slopes[i - 1] + slopes[i]) * 0.5f
        }
    }

    for (i in 0 until n - 1) {
        val p0 = points[i]
        val p1 = points[i + 1]
        val dx = (p1.x - p0.x) / 3f
        val minY = minOf(p0.y, p1.y)
        val maxY = maxOf(p0.y, p1.y)
        val c1y = (p0.y + tangents[i] * dx).coerceIn(minY, maxY)
        val c2y = (p1.y - tangents[i + 1] * dx).coerceIn(minY, maxY)
        path.cubicTo(
            p0.x + dx,
            c1y,
            p1.x - dx,
            c2y,
            p1.x,
            p1.y,
        )
    }
    return path
}

@Composable
private fun MinimalLegendValue(
    color: Color,
    label: String,
    value: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = colors.onSurface,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnlineUsersPresenceSheet(
    live: AdminLivePresence,
    initialFilter: OnlinePlatformFilter,
    initialVersionFilter: String?,
    initialVersionIsWeb: Boolean,
    isRefreshing: Boolean,
    freshnessLabel: String,
    onRefresh: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val liveGreen = liveEmeraldColor()
    val hairline = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.45f else 0.32f)
    var filter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var versionFilter by remember(initialVersionFilter) { mutableStateOf(initialVersionFilter) }
    var versionIsWeb by remember(initialVersionIsWeb) { mutableStateOf(initialVersionIsWeb) }
    var searchQuery by remember { mutableStateOf("") }

    val outdatedCount = remember(live.onlineUsers, live.latestMobileVersion, live.webCurrentVersion) {
        live.onlineUsers.count {
            isUserMobileOutdated(it, live.latestMobileVersion) || isUserWebOutdated(it, live.webCurrentVersion)
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "sheetRefreshSpin")
    val sheetSpinDeg by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheetSpinDeg",
    )

    val filteredUsers = remember(live.onlineUsers, filter, versionFilter, versionIsWeb, searchQuery, live.latestMobileVersion, live.webCurrentVersion) {
        val q = searchQuery.trim().lowercase()
        live.onlineUsers.filter { u ->
            val matchesPlatform = when (filter) {
                OnlinePlatformFilter.All -> true
                OnlinePlatformFilter.Mobile -> u.onMobile
                OnlinePlatformFilter.Web -> u.onWeb
                OnlinePlatformFilter.Both -> u.onMobile && u.onWeb
                OnlinePlatformFilter.Outdated ->
                    isUserMobileOutdated(u, live.latestMobileVersion) || isUserWebOutdated(u, live.webCurrentVersion)
            }
            val matchesVersion = if (versionFilter.isNullOrBlank()) {
                true
            } else if (versionIsWeb) {
                u.onWeb && u.activeWebVersion.equals(versionFilter, ignoreCase = true)
            } else {
                u.onMobile && u.activeMobileVersion.equals(versionFilter, ignoreCase = true)
            }
            val matchesQuery = q.isEmpty() ||
                u.name.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.roleLabel.lowercase().contains(q) ||
                u.activeMobileVersion.lowercase().contains(q) ||
                u.activeWebVersion.lowercase().contains(q)
            matchesPlatform && matchesVersion && matchesQuery
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Minimalist Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (live.onlineTotal > 0) liveGreen else colors.outlineVariant),
                        )
                        Text(
                            text = "Online Right Now",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "${live.onlineTotal} active · ${live.windowMinutes}m window · $freshnessLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (onRefresh != null) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh online users",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    rotationZ = if (isRefreshing) sheetSpinDeg else 0f
                                },
                        )
                    }
                }
            }

            // Minimalist outlined filter strip (full-bleed horizontal scroll)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MinimalFilterPill(
                    label = "All",
                    count = live.onlineTotal,
                    selected = filter == OnlinePlatformFilter.All,
                    onClick = { filter = OnlinePlatformFilter.All },
                )
                MinimalFilterPill(
                    label = "Mobile",
                    count = live.onlineMobile,
                    selected = filter == OnlinePlatformFilter.Mobile,
                    onClick = { filter = OnlinePlatformFilter.Mobile },
                )
                MinimalFilterPill(
                    label = "Web",
                    count = live.onlineWeb,
                    selected = filter == OnlinePlatformFilter.Web,
                    onClick = { filter = OnlinePlatformFilter.Web },
                )
                MinimalFilterPill(
                    label = "Both",
                    count = live.onlineBoth,
                    selected = filter == OnlinePlatformFilter.Both,
                    onClick = { filter = OnlinePlatformFilter.Both },
                )
                if (outdatedCount > 0) {
                    MinimalFilterPill(
                        label = "Outdated",
                        count = outdatedCount,
                        selected = filter == OnlinePlatformFilter.Outdated,
                        onClick = { filter = OnlinePlatformFilter.Outdated },
                    )
                }
            }

            // Active version drill-down notice
            versionFilter?.takeIf { it.isNotBlank() }?.let { activeVer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${if (versionIsWeb) "Web" else "Mobile"} ${formatVersionDisplay(activeVer)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { versionFilter = null }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Clear version filter",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            // Search input
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                KoTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = Icons.Outlined.Search,
                    placeholder = "Search name, role, or version…",
                    singleLine = true,
                    cornerRadius = 999.dp,
                )
            }

            // Filtered online users list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                if (filteredUsers.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (live.onlineUsers.isEmpty()) "No online user details yet" else "No matching online users",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = if (live.onlineUsers.isEmpty()) {
                                "Tap refresh after users sign in on Mobile or Web to see their active versions."
                            } else {
                                "Try clearing your platform, version, or search filter."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                } else {
                    filteredUsers.forEachIndexed { idx, user ->
                        MinimalOnlineUserRow(
                            user = user,
                            latestMobileVersion = live.latestMobileVersion,
                            webCurrentVersion = live.webCurrentVersion,
                            avatarRingColor = colors.surfaceContainerLow,
                        )
                        if (idx < filteredUsers.lastIndex) {
                            HorizontalDivider(color = hairline)
                        }
                    }
                    if (live.onlineUsers.size < live.onlineTotal && filter == OnlinePlatformFilter.All && versionFilter.isNullOrBlank() && searchQuery.isBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Showing ${live.onlineUsers.size} most recently active of ${live.onlineTotal} online users",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant.copy(alpha = 0.78f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalFilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) colors.onSurface else Color.Transparent,
        animationSpec = KoMotion.color,
        label = "minFilterBg_$label",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.surface else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "minFilterFg_$label",
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
            Text(
                text = formatPresenceCount(count),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = fg.copy(alpha = if (selected) 0.8f else 0.75f),
            )
        }
    }
}

internal fun buildPresenceLinePoints(
    points: List<AdminPlatformTrendPoint>,
): List<PresenceLinePoint> {
    if (points.isEmpty()) return emptyList()
    val useCompactDayOnly = points.size <= 7
    return points.map { pt ->
        val raw = pt.label.trim()
        val short = if (useCompactDayOnly) {
            raw.substringAfter(' ').ifBlank { raw.take(3) }
        } else {
            raw.ifBlank { "—" }
        }
        PresenceLinePoint(
            shortLabel = short,
            detailLabel = raw.ifBlank { short },
            mobile = pt.mobile,
            web = pt.web,
        )
    }
}

internal fun isUserMobileOutdated(user: AdminOnlineUserItem, latestMobileVersion: String): Boolean {
    if (!user.onMobile) return false
    val latest = latestMobileVersion.trim().trimStart('v', 'V')
    val active = user.activeMobileVersion.trim().trimStart('v', 'V')
    if (latest.isEmpty() || active.isEmpty()) return false
    return !active.equals(latest, ignoreCase = true)
}

internal fun isUserWebOutdated(user: AdminOnlineUserItem, webCurrentVersion: String): Boolean {
    if (!user.onWeb) return false
    val active = user.activeWebVersion.trim().trimStart('v', 'V')
    if (active.isEmpty()) return false
    if (active.equals("Previous build", ignoreCase = true)) return true
    val current = webCurrentVersion.trim().trimStart('v', 'V')
    return current.isNotEmpty() && !active.equals(current, ignoreCase = true)
}

internal fun formatVersionDisplay(raw: String): String {
    val clean = raw.trim()
    if (clean.isEmpty()) return "Unknown"
    return if (clean.first().isDigit()) "v$clean" else clean
}

private fun formatPresenceCount(count: Int): String = when {
    count >= 10_000 -> "${(count / 100.0).roundToInt() / 10.0}K"
    count >= 1_000 -> {
        val thousands = count / 1000
        val rem = (count % 1000).toString().padStart(3, '0')
        "$thousands,$rem"
    }
    else -> count.toString()
}

private fun versionSortKey(raw: String): Long {
    val parts = raw.trim().trimStart('v', 'V').split('.').mapNotNull { it.takeWhile(Char::isDigit).toLongOrNull() }
    val major = parts.getOrElse(0) { 0L }
    val minor = parts.getOrElse(1) { 0L }
    val patch = parts.getOrElse(2) { 0L }
    return major * 1_000_000L + minor * 1_000L + patch
}

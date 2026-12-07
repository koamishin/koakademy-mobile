package com.example.myapplication.ui.portal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.myapplication.ui.components.KoOrbitRefreshIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication.portal.ClassDay
import com.example.myapplication.ui.theme.AuroraMeshBackdrop
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.TimelineCardShape
import com.example.myapplication.ui.theme.glassBorder
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Bottom-navigation destinations. Both roles share the shell, not the sections. */
enum class PortalTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    StudentHome("Home", Icons.Outlined.Home, Icons.Filled.Home),
    StudentSchedule("Schedule", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    StudentGrades("Grades", Icons.Outlined.BarChart, Icons.Filled.BarChart),
    StudentRecords("Records", Icons.Outlined.School, Icons.Filled.School),
    StudentServices("Services", Icons.Outlined.CardMembership, Icons.Filled.CardMembership),
    StudentFinance("Finance", Icons.Outlined.AccountBalanceWallet, Icons.Filled.AccountBalanceWallet),
    FacultyHome("Home", Icons.Outlined.Home, Icons.Filled.Home),
    FacultyClasses("Classes", Icons.Outlined.Groups, Icons.Filled.Groups),
    FacultyGrading("Grading", Icons.Outlined.AssignmentTurnedIn, Icons.Filled.AssignmentTurnedIn),
    FacultyInbox("Inbox", Icons.Outlined.MailOutline, Icons.Filled.MailOutline),
    AdminOverview("Pulse", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
    AdminScanner("Scan ID", Icons.Outlined.QrCodeScanner, Icons.Filled.QrCodeScanner),
    AdminApprovals("Inbox", Icons.Outlined.FactCheck, Icons.Filled.FactCheck),
    AdminSchedules("Timetable", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    AdminRecords("Records", Icons.Outlined.Folder, Icons.Filled.Folder),
    AdminOps("Tools", Icons.Outlined.Build, Icons.Filled.Build),
}

/** Composition locals connecting every [PortalPage] pull-to-refresh directly to real server sync. */
val LocalPortalRefreshHandler = compositionLocalOf<(() -> Unit)?> { null }
val LocalPortalSyncing = compositionLocalOf { false }
val LocalPortalSyncFailed = compositionLocalOf { false }

/**
 * Every portal section scrolls over the same colour wash with pull-to-refresh wired directly to
 * live campus sync (`onRetrySync`) and rendered with [KoOrbitRefreshIndicator].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalPage(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null,
    horizontalPadding: Dp = 20.dp,
    topPadding: Dp = 8.dp,
    verticalSpacing: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val hostRefresh = LocalPortalRefreshHandler.current
    val hostSyncing = LocalPortalSyncing.current
    val hostSyncFailed = LocalPortalSyncFailed.current
    val effectiveRefresh = onRefresh ?: hostRefresh
    val refreshState = rememberPullToRefreshState()
    var localRefreshing by remember { mutableStateOf(false) }
    var syncedNonce by remember { mutableIntStateOf(0) }
    var showSyncedBanner by remember { mutableStateOf(false) }
    var sawHostSync by remember { mutableStateOf(false) }

    LaunchedEffect(hostSyncing, hostSyncFailed) {
        if (hostSyncing) {
            sawHostSync = true
        } else if (sawHostSync) {
            sawHostSync = false
            localRefreshing = false
            if (!hostSyncFailed) {
                syncedNonce++
            }
        }
    }

    LaunchedEffect(syncedNonce) {
        if (syncedNonce > 0) {
            showSyncedBanner = true
            delay(2_200)
            showSyncedBanner = false
        }
    }

    val isRefreshing = hostSyncing || localRefreshing

    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            state = refreshState,
            indicator = {
                KoOrbitRefreshIndicator(
                    state = refreshState,
                    isRefreshing = isRefreshing,
                )
            },
            onRefresh = {
                if (!isRefreshing) {
                    if (effectiveRefresh != null) {
                        localRefreshing = true
                        effectiveRefresh()
                        scope.launch {
                            // Ensure demo mode or instant 304 responses still settle cleanly
                            delay(650)
                            if (!hostSyncing) {
                                localRefreshing = false
                                if (!hostSyncFailed) {
                                    syncedNonce++
                                }
                            }
                        }
                    } else {
                        syncedNonce++
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding)
                    .padding(top = topPadding, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            ) {
                AnimatedVisibility(visible = showSyncedBanner) {
                    Surface(
                        modifier = if (horizontalPadding == 0.dp) {
                            Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                        } else {
                            Modifier
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Text(
                            text = "Portal synced just now",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
                content()
            }
        }
    }
}

/** Screen title block: a small eyebrow, an editorial headline and a calm supporting line. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (eyebrow != null) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Clean section heading with an optional trailing action. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            action()
        }
    }
}

/** Pure Material 3 Expressive tonal grouped card. */
@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

enum class HeroTone { Primary, Secondary, Tertiary }

/**
 * The app's hero moment: an adaptive Material 3 container with subtle orbit decoration,
 * optionally clickable as a single effortless shortcut.
 */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    tone: HeroTone = HeroTone.Primary,
    shape: Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val background = when (tone) {
        HeroTone.Primary -> colors.heroGradient()
        HeroTone.Secondary -> SolidColor(colors.secondaryContainer)
        HeroTone.Tertiary -> SolidColor(colors.tertiaryContainer)
    }
    val contentColor = when (tone) {
        HeroTone.Primary -> colors.onHero()
        HeroTone.Secondary -> colors.onSecondaryContainer
        HeroTone.Tertiary -> colors.onTertiaryContainer
    }
    val border = if (tone == HeroTone.Primary) colors.heroBorder() else null
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (onClick != null) pressScale(interactionSource) else 1f
    val cardModifier = modifier
        .fillMaxWidth()
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    val body: @Composable () -> Unit = {
        Box(modifier = Modifier.background(background, shape)) {
            HeroOrbits(
                modifier = Modifier.matchParentSize(),
                color = contentColor,
            )
            Column(
                modifier = Modifier.padding(20.dp),
                content = content,
            )
        }
    }

    if (onClick != null) {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            border = border,
            onClick = onClick,
            interactionSource = interactionSource,
            content = body,
        )
    } else {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            border = border,
            content = body,
        )
    }
}

/** Compact key figure. When [onClick] is set, acts as a one-tap shortcut to its full section. */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    valueStyle: TextStyle = MaterialTheme.typography.headlineLarge,
    onClick: (() -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (onClick != null) pressScale(interactionSource) else 1f
    val tileModifier = modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
    val trailingIcon = icon ?: if (onClick != null) Icons.Outlined.ChevronRight else null
    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.72f),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = contentColor.copy(alpha = 0.55f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = valueStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (caption != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.66f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            modifier = tileModifier,
            shape = RoundedCornerShape(24.dp),
            color = containerColor,
            contentColor = contentColor,
            onClick = onClick,
            interactionSource = interactionSource,
            content = body,
        )
    } else {
        Surface(
            modifier = tileModifier,
            shape = RoundedCornerShape(24.dp),
            color = containerColor,
            contentColor = contentColor,
            content = body,
        )
    }
}

@Composable
fun AppAvatar(
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Surface(
        modifier = modifier.size(size),
        shape = SquircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = if (size >= 56.dp) {
                    MaterialTheme.typography.headlineMedium
                } else {
                    MaterialTheme.typography.titleMedium
                },
            )
        }
    }
}

/** Continuous-corner icon holder used by rows and cards. */
@Composable
fun IconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 44.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = SquircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(size / 2.2f),
            )
        }
    }
}

enum class StatusTone { Neutral, Primary, Success, Warning, Error, OnHero }

/** Compact status chip on Material container roles. */
@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Neutral,
    icon: ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    val localContent = LocalContentColor.current
    val (background, content) = when (tone) {
        StatusTone.Neutral -> colors.surfaceContainerHighest to colors.onSurfaceVariant
        StatusTone.Primary -> colors.primaryContainer to colors.onPrimaryContainer
        StatusTone.Success -> colors.tertiaryContainer to colors.onTertiaryContainer
        StatusTone.Warning -> colors.secondaryContainer to colors.onSecondaryContainer
        StatusTone.Error -> colors.errorContainer to colors.onErrorContainer
        StatusTone.OnHero -> localContent.copy(alpha = 0.16f) to localContent
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = background,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

/** Label/value row shared by summary, assessment and settings cards. */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false,
    valueColor: Color = Color.Unspecified,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 84.dp, max = 148.dp),
        )
        Text(
            text = value,
            textAlign = TextAlign.End,
            style = if (emphasize) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                )
            },
            color = if (valueColor == Color.Unspecified) {
                MaterialTheme.colorScheme.onSurface
            } else {
                valueColor
            },
            modifier = Modifier.weight(1f),
        )
    }
}

/** Quiet way to mark sample data and other non-actionable notes. */
@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** Time chip at the start of a class row. */
@Composable
fun TimeBadge(start: String, end: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = start, style = MaterialTheme.typography.titleSmall)
            Text(
                text = end,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Sleek unified day selector pill shared by schedule views. */
@Composable
fun DaySelector(
    selected: ClassDay,
    onSelect: (ClassDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ClassDay.entries.forEach { day ->
                val isSelected = day == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(day) },
                        ),
                    shape = CircleShape,
                    color = if (isSelected) colors.primary else Color.Transparent,
                    contentColor = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = day.short,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Rounded linear meter; thinner and softer than the stock indicator. */
@Composable
fun BarMeter(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    accessibilityLabel: String? = null,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = KoMotion.gentle,
        label = "barMeter",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .then(
                if (accessibilityLabel != null) {
                    Modifier.semantics { contentDescription = accessibilityLabel }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(CircleShape)
                .background(color),
        )
    }
}

/** Circular figure used for balances, attendance and grading progress. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    diameter: Dp = 96.dp,
    strokeWidth: Dp = 10.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    accessibilityLabel: String? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = KoMotion.gentle,
        label = "progressRing",
    )
    Box(
        modifier = modifier
            .size(diameter)
            .then(
                if (accessibilityLabel != null) {
                    Modifier.semantics { contentDescription = accessibilityLabel }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        content()
    }
}

/** Tappable row: squircle icon well, two lines of text and an optional trailing slot. */
@Composable
fun ListRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    iconContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    iconColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(
                icon = icon,
                containerColor = iconContainer,
                contentColor = iconColor,
                size = 42.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (supporting != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

/**
 * Bespoke perforated academic pass hero built on Material [Surface] with [TicketCutoutShape]
 * and a live-aligned dashed tear line between [topContent] and [bottomContent].
 */
@Composable
fun TicketHeroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    topContent: @Composable BoxScope.() -> Unit,
    bottomContent: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val border = colors.heroBorder()
    var topHeightPx by remember { mutableIntStateOf(0) }
    var totalHeightPx by remember { mutableIntStateOf(0) }
    val cutoutFraction = if (totalHeightPx > 0 && topHeightPx > 0) {
        (topHeightPx.toFloat() / totalHeightPx).coerceIn(0.45f, 0.85f)
    } else {
        0.67f
    }
    val shape = TicketCutoutShape(cutoutFraction = cutoutFraction)
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (onClick != null) pressScale(interactionSource) else 1f
    val cardModifier = modifier
        .fillMaxWidth()
        .onSizeChanged { totalHeightPx = it.height }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }

    val body: @Composable () -> Unit = {
        Box(modifier = Modifier.background(colors.heroGradient(), shape)) {
            HeroOrbits(
                modifier = Modifier.matchParentSize(),
                color = onHero,
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { topHeightPx = it.height }
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    content = topContent,
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(1.dp),
                ) {
                    drawLine(
                        color = onHero.copy(alpha = 0.28f),
                        start = Offset.Zero,
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    content = bottomContent,
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = onHero,
            border = border,
            onClick = onClick,
            interactionSource = interactionSource,
            content = body,
        )
    } else {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = onHero,
            border = border,
            content = body,
        )
    }
}

/** Custom 18-tick Canvas semester horizon ruler with glowing current-week marker. */
@Composable
fun TermPulseBar(
    currentWeek: Int,
    totalWeeks: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val safeTotal = totalWeeks.coerceAtLeast(1)
    val safeWeek = currentWeek.coerceIn(1, safeTotal)
    val remaining = (safeTotal - safeWeek).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Week $safeWeek of $safeTotal, $remaining weeks to finals"
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
        ) {
            val count = safeTotal
            val step = if (count > 1) (size.width - 12.dp.toPx()) / (count - 1) else 0f
            val startX = 6.dp.toPx()
            val centerY = size.height / 2f

            for (i in 1..count) {
                val x = startX + (i - 1) * step
                if (i == safeWeek) {
                    drawCircle(
                        color = colors.primary.copy(alpha = 0.22f),
                        radius = 7.dp.toPx(),
                        center = Offset(x, centerY),
                    )
                    drawCircle(
                        color = colors.primary,
                        radius = 3.8.dp.toPx(),
                        center = Offset(x, centerY),
                    )
                } else {
                    val tickHeight = if (i % 6 == 0 || i == 1 || i == count) 9.dp.toPx() else 5.dp.toPx()
                    val tickWidth = 2.dp.toPx()
                    val color = if (i < safeWeek) {
                        colors.primary.copy(alpha = 0.65f)
                    } else {
                        colors.outlineVariant
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x - tickWidth / 2f, centerY - tickHeight / 2f),
                        size = Size(tickWidth, tickHeight),
                        cornerRadius = CornerRadius(tickWidth / 2f, tickWidth / 2f),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Week $safeWeek of $safeTotal",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (remaining == 0) "Finals week" else "$remaining wks to finals",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
        }
    }
}

/** 210° open arch gauge for key ratings inside sculpted cards. */
@Composable
fun SemiCircleGauge(
    progress: Float,
    valueText: String,
    caption: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = KoMotion.gentle,
        label = "semiGauge",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .semantics { contentDescription = "$valueText, $caption" },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(modifier = Modifier.size(width = 128.dp, height = 84.dp)) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcDiameter = size.width - stroke
            val arcSize = Size(arcDiameter, arcDiameter)
            drawArc(
                color = trackColor,
                startAngle = 165f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = 165f,
                sweepAngle = 210f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 4.dp),
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineLarge,
                color = color,
                maxLines = 1,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Overlapping squircle mini-avatars showing unread senders or collaborators at a glance. */
@Composable
fun AvatarStack(
    labels: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    ringColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-8).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.take(3).forEachIndexed { index, label ->
            Surface(
                modifier = Modifier
                    .zIndex((3 - index).toFloat())
                    .size(size)
                    .border(2.dp, ringColor, SquircleShape),
                shape = SquircleShape,
                color = containerColor,
                contentColor = contentColor,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

/** Connected timeline session item with automatic break/open-slot indicator below. */
@Composable
fun TimelineSessionItem(
    startTime: String,
    endTime: String,
    code: String,
    title: String,
    subtitle: String,
    isNext: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    badgeText: String? = null,
    breakLabel: String? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val nodeY = 26.dp.toPx()
                    val lineWidth = 2.dp.toPx()
                    if (!isFirst) {
                        drawLine(
                            color = colors.outlineVariant,
                            start = Offset(cx, 0f),
                            end = Offset(cx, nodeY - 7.dp.toPx()),
                            strokeWidth = lineWidth,
                        )
                    }
                    if (!isLast || breakLabel != null) {
                        drawLine(
                            color = colors.outlineVariant,
                            start = Offset(cx, nodeY + 7.dp.toPx()),
                            end = Offset(cx, size.height),
                            strokeWidth = lineWidth,
                        )
                    }
                    if (isNext) {
                        drawCircle(
                            color = colors.primary.copy(alpha = 0.22f),
                            radius = 8.dp.toPx(),
                            center = Offset(cx, nodeY),
                        )
                        drawCircle(
                            color = colors.primary,
                            radius = 4.2.dp.toPx(),
                            center = Offset(cx, nodeY),
                        )
                    } else {
                        drawCircle(
                            color = colors.surface,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, nodeY),
                        )
                        drawCircle(
                            color = colors.outline,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, nodeY),
                            style = Stroke(width = 1.8.dp.toPx()),
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = if (breakLabel != null || !isLast) 10.dp else 0.dp),
                shape = TimelineCardShape,
                color = if (isNext) colors.primaryContainer.copy(alpha = 0.45f) else colors.surfaceContainerLow,
                onClick = onClick,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TimeBadge(start = startTime, end = endTime)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                            Spacer(Modifier.weight(1f))
                            if (badgeText != null) {
                                StatusPill(text = badgeText, tone = StatusTone.Primary)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (breakLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight(),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        drawLine(
                            color = colors.outlineVariant,
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier.padding(bottom = 10.dp),
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                ) {
                    Text(
                        text = breakLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

/** Formats minutes between two consecutive sessions into a concise break label. */
fun formatGapLabel(minutes: Int, suffix: String): String {
    val h = minutes / 60
    val m = minutes % 60
    val span = when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
    return "$span $suffix"
}

/**
 * Floating navigation dock with Material 3 Expressive morphing pills: the selected tab expands
 * horizontally to reveal Icon + Label, while unselected tabs stay clean icon-only targets.
 */
@Composable
fun FloatingDock(
    tabs: List<PortalTab>,
    selected: PortalTab,
    onSelect: (PortalTab) -> Unit,
    modifier: Modifier = Modifier,
    badges: Map<PortalTab, Int> = emptyMap(),
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selected
                val badgeCount = badges[tab] ?: 0
                val weight by animateFloatAsState(
                    targetValue = if (isSelected) 1.75f else 0.85f,
                    animationSpec = KoMotion.spatial,
                    label = "dockWeight",
                )
                val background by animateColorAsState(
                    targetValue = if (isSelected) colors.primary else Color.Transparent,
                    animationSpec = KoMotion.color,
                    label = "dockColor",
                )
                val contentColor = if (isSelected) colors.onPrimary else colors.onSurfaceVariant
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.05f else 1f,
                    animationSpec = KoMotion.spatial,
                    label = "dockIcon",
                )

                Box(
                    modifier = Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(background)
                        .semantics { contentDescription = tab.label }
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(tab) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 5.dp, y = (-3).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) colors.onPrimary else colors.primary),
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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

/**
 * Adaptive Material 3 [NavigationRail] shown instead of [FloatingDock] on tablets, foldables,
 * and landscape screens (`>= 700.dp`) so registrar/cashier/gate desks get thumb-free rail navigation.
 */
@Composable
fun PortalNavigationRail(
    tabs: List<PortalTab>,
    selected: PortalTab,
    onSelect: (PortalTab) -> Unit,
    modifier: Modifier = Modifier,
    badges: Map<PortalTab, Int> = emptyMap(),
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = colors.surfaceContainerLow,
            contentColor = colors.onSurfaceVariant,
        ) {
            Spacer(Modifier.height(10.dp))
            tabs.forEach { tab ->
                val isSelected = tab == selected
                val badgeCount = badges[tab] ?: 0
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelect(tab) },
                    icon = {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                                contentDescription = if (badgeCount > 0) "${tab.label} ($badgeCount pending)" else tab.label,
                                modifier = Modifier.size(22.dp),
                            )
                            if (badgeCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.error,
                                    contentColor = colors.onError,
                                    modifier = Modifier.offset(x = 8.dp, y = (-5).dp),
                                ) {
                                    Text(
                                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.onPrimaryContainer,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
        VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
    }
}

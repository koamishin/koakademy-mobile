package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminCampusRoom
import com.example.myapplication.portal.AdminDeskSummary
import com.example.myapplication.portal.AdminFinanceSummary
import com.example.myapplication.portal.AdminTermContext
import com.example.myapplication.portal.AdminUpcomingEvent
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.CalendarBadgeShape
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TimelineCardShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.toggleAdminRoomActive
import com.example.myapplication.ui.updateAdminAcademicTerm
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

/**
 * Pure Material 3 Expressive Role-Scoped Desk Card:
 * Built with [NotchShape], a [CloverShape] role emblem with spring press feedback,
 * tappable [SoftStarburstShape] / pill term switcher chip, and [animateContentSize] spring highlights.
 */
@Composable
fun AdminRoleDeskCard(
    desk: AdminDeskSummary,
    termContext: AdminTermContext,
    onSwitchTerm: () -> Unit,
    onOpenFinance: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val cardScale = pressScale(interaction, 0.985f)
    val termInteraction = remember { MutableInteractionSource() }
    val termScale = pressScale(termInteraction, 0.94f)

    val deskIcon = when (desk.key) {
        "accounting" -> Icons.Outlined.Payments
        "academic" -> Icons.Outlined.School
        "it_admin" -> Icons.Outlined.Tune
        "registrar" -> Icons.Outlined.WorkspacePremium
        else -> Icons.Outlined.AccountBalance
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .animateContentSize(animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f))
            .clip(NotchShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onOpenFinance),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CloverShape(depthFraction = 0.14f),
                        color = colors.primaryContainer,
                        modifier = Modifier.size(46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = deskIcon,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = desk.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = desk.subtitle.ifBlank { "Role-scoped command view" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Tappable M3 Expressive Term Switcher pill
                Surface(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = termScale
                            scaleY = termScale
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(interactionSource = termInteraction, indication = null, onClick = onSwitchTerm),
                    shape = RoundedCornerShape(999.dp),
                    color = colors.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Switch academic term",
                            tint = colors.onSecondaryContainer,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = termContext.semesterLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSecondaryContainer,
                        )
                    }
                }
            }

            if (desk.highlights.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    desk.highlights.take(3).forEach { item ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = SquircleShape,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.value,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.primary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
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

/**
 * Pure Material 3 Expressive Finance Pulse Sheet Content:
 * Combines [AdminRadialGauge] spring arc, [AdminSegmentedCapsule], and [AnimatedContent]
 * transitions between Collection Breakdown and Tuition Requests & Holds.
 */
@Composable
fun AdminFinanceExpressiveSection(
    finance: AdminFinanceSummary,
    pendingTuitionRequests: List<AdminApprovalItem> = emptyList(),
    onReviewTuitionRequest: ((AdminApprovalItem) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    var mode by remember { mutableStateOf("Collection") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AdminSegmentedCapsule(
            options = listOf(
                "Collection" to 0,
                "Queue" to (finance.openTuitionRequests + finance.activeHolds),
            ),
            selectedKey = mode,
            onSelect = { mode = it },
        )

        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                (fadeIn(spring(stiffness = 420f)) + slideInVertically(spring(dampingRatio = 0.8f, stiffness = 360f)) { it / 12 }) togetherWith
                    (fadeOut(spring(stiffness = 500f)) + slideOutVertically(spring(stiffness = 460f)) { -it / 12 })
            },
            label = "financeMode",
        ) { activeTab ->
            if (activeTab == "Collection") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotchShape,
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "TUITION COLLECTION",
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = formatPesoCompact(finance.totalCollected),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "collected of ${formatPesoCompact(finance.totalAssessed)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            AdminRadialGauge(
                                percent = finance.collectionRatePercent,
                                size = 76.dp,
                                strokeWidth = 8.dp,
                                accentColor = colors.primary,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FinanceMetricTile(
                                label = "Collected",
                                value = formatPesoCompact(finance.totalCollected),
                                containerColor = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            FinanceMetricTile(
                                label = "Outstanding",
                                value = formatPesoCompact(finance.totalOutstanding),
                                containerColor = colors.tertiaryContainer,
                                contentColor = colors.onTertiaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotchShape,
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "FINANCE ACTION QUEUE",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FinanceMetricTile(
                                label = "Tuition Requests",
                                value = "${finance.openTuitionRequests}",
                                containerColor = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            FinanceMetricTile(
                                label = "Active Holds",
                                value = "${finance.activeHolds}",
                                containerColor = colors.errorContainer,
                                contentColor = colors.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pendingTuitionRequests.isNotEmpty() && onReviewTuitionRequest != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                pendingTuitionRequests.forEach { req ->
                                    val meta = req.tuitionRequest
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { onReviewTuitionRequest(req) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = colors.surfaceContainerHigh,
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "${req.studentName} · ${req.id}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = meta?.receiptNumber?.let { "Receipt #$it · Tap to verify & deduct" }
                                                        ?: req.title.removePrefix("Tuition Request · "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                meta?.amount?.let { amt ->
                                                    Text(
                                                        text = "−${formatTuitionAmount(amt)}",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontFeatureSettings = "tnum",
                                                        ),
                                                        color = colors.primary,
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Outlined.ChevronRight,
                                                    contentDescription = "Review request",
                                                    tint = colors.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Open Tuition Requests and Active Holds appear directly inside your Inbox tab for one-tap biometric resolution.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceMetricTile(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = SquircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.8f))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Pure Material 3 Expressive Academic Term Switcher:
 * Morphing corner radii (`animateDpAsState` with `KoMotion.spatial`) + [SoftStarburstShape]
 * active seal with spring scale pop!
 */
@Composable
fun AdminTermSwitcherSection(
    currentTerm: AdminTermContext,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onTermSwitched: (Int, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var selectedSemester by remember(currentTerm.semester) { mutableStateOf(currentTerm.semester) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val options = listOf(
        Triple(1, "1st Semester", "Primary fall / opening academic term"),
        Triple(2, "2nd Semester", "Mid-year continuation & graduation term"),
        Triple(3, "Summer Term", "Intensive short term & bridging classes"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Academic Year ${currentTerm.schoolYear}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )

        AnimatedVisibility(
            visible = feedback != null,
            enter = fadeIn() + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
            exit = fadeOut() + shrinkVertically(),
        ) {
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
        }

        options.forEach { (sem, label, subtitle) ->
            val isSelected = selectedSemester == sem
            val corner by animateDpAsState(
                targetValue = if (isSelected) 30.dp else 18.dp,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                label = "termCorner$sem",
            )
            val bg by animateColorAsState(
                targetValue = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow,
                animationSpec = KoMotion.color,
                label = "termBg$sem",
            )
            val sealScale by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.72f,
                animationSpec = KoMotion.spatial,
                label = "termSeal$sem",
            )
            val interaction = remember { MutableInteractionSource() }
            val press = pressScale(interaction, 0.97f)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = press
                        scaleY = press
                    }
                    .clip(RoundedCornerShape(corner))
                    .clickable(interactionSource = interaction, indication = null) {
                        selectedSemester = sem
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        if (isLive) {
                            scope.launch {
                                updateAdminAcademicTerm(institution.serverUrl, authToken.orEmpty(), sem)
                                    .onSuccess { msg ->
                                        feedback = msg
                                        onTermSwitched(sem, label)
                                    }
                                    .onFailure { err ->
                                        feedback = "Updated locally (server: ${err.message})"
                                        onTermSwitched(sem, label)
                                    }
                            }
                        } else {
                            feedback = "Switched active term to $label."
                            onTermSwitched(sem, label)
                        }
                    },
                shape = RoundedCornerShape(corner),
                color = bg,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = sealScale
                                scaleY = sealScale
                            },
                        shape = if (isSelected) SoftStarburstShape(10) else SquircleShape,
                        color = if (isSelected) colors.primary else colors.surfaceContainerHigh,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSelected) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    text = "$sem",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pure Material 3 Expressive Campus Rooms & Upcoming Events Sheet:
 * Uses [AdminSegmentedCapsule] + [AnimatedContent], [ScheduleBlockShape] room cards with
 * animated color spine and live availability [Switch], and [CalendarBadgeShape] + [TimelineCardShape]
 * event cards with animated RSVP fill progress.
 */
@Composable
fun AdminRoomsAndEventsSection(
    rooms: List<AdminCampusRoom>,
    events: List<AdminUpcomingEvent>,
    institution: InstitutionBrandConfig,
    authToken: String?,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var activeTab by remember { mutableStateOf("Rooms") }
    var roomOverrides by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSegmentedCapsule(
            options = listOf(
                "Rooms" to rooms.size,
                "Events" to events.size,
            ),
            selectedKey = activeTab,
            onSelect = { activeTab = it },
        )

        AnimatedVisibility(
            visible = feedback != null,
            enter = fadeIn() + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
            exit = fadeOut() + shrinkVertically(),
        ) {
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
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(spring(stiffness = 420f)) + slideInVertically(spring(dampingRatio = 0.8f, stiffness = 360f)) { it / 10 }) togetherWith
                    (fadeOut(spring(stiffness = 500f)) + slideOutVertically(spring(stiffness = 460f)) { -it / 10 })
            },
            label = "campusOpsTab",
        ) { tab ->
            if (tab == "Rooms") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (rooms.isEmpty()) {
                        EmptyExpressiveNotice("No campus rooms synced yet.")
                    } else {
                        rooms.forEach { room ->
                            val isActive = roomOverrides[room.id] ?: room.isActive
                            val spineColor by animateColorAsState(
                                targetValue = if (isActive) Color(0xFF1B8A5A) else colors.error,
                                animationSpec = KoMotion.color,
                                label = "roomSpine${room.id}",
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth().animateContentSize(),
                                shape = ScheduleBlockShape,
                                color = colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(spineColor),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = room.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "${room.building} · ${room.type}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Cap ${room.capacity} · ${room.classesCount} classes · ${if (isActive) "Available" else "Unavailable"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = spineColor,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Switch(
                                        checked = isActive,
                                        onCheckedChange = { next ->
                                            roomOverrides = roomOverrides + (room.id to next)
                                            platformActions.performHapticFeedback(HapticPattern.Tick)
                                            if (isLive) {
                                                scope.launch {
                                                    toggleAdminRoomActive(institution.serverUrl, authToken.orEmpty(), room.id)
                                                        .onSuccess { active ->
                                                            roomOverrides = roomOverrides + (room.id to active)
                                                            feedback = if (active) "${room.name} marked available." else "${room.name} marked unavailable."
                                                        }
                                                        .onFailure { err ->
                                                            feedback = "Updated locally (server: ${err.message})"
                                                        }
                                                }
                                            } else {
                                                feedback = if (next) "${room.name} marked available." else "${room.name} marked unavailable."
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (events.isEmpty()) {
                        EmptyExpressiveNotice("No upcoming campus events scheduled.")
                    } else {
                        events.forEach { ev ->
                            val fillFrac = if (ev.maxAttendees > 0) {
                                (ev.rsvpCount.toFloat() / ev.maxAttendees.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            val animatedFill by animateFloatAsState(
                                targetValue = fillFrac,
                                animationSpec = KoMotion.gentle,
                                label = "rsvpFill${ev.id}",
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = TimelineCardShape,
                                color = colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CalendarBadgeShape,
                                        color = colors.primaryContainer,
                                        modifier = Modifier.width(54.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = ev.monthBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                                            )
                                            Text(
                                                text = ev.dayBadge,
                                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.onPrimaryContainer,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.primary)
                                            Text(
                                                text = "${ev.location} · ${ev.startsAt}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (ev.maxAttendees > 0) {
                                            LinearProgressIndicator(
                                                progress = { animatedFill },
                                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                                trackColor = colors.surfaceContainerHighest,
                                            )
                                            Text(
                                                text = "${ev.rsvpCount} / ${ev.maxAttendees} RSVPs · ${ev.category}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                color = colors.primary,
                                            )
                                        } else {
                                            Text(
                                                text = "${ev.rsvpCount} RSVPs · ${ev.category}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primary,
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
    }
}

@Composable
private fun EmptyExpressiveNotice(text: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
        )
    }
}

private fun formatPesoCompact(amount: Double): String {
    if (amount <= 0.0) return "₱0"
    return when {
        amount >= 1_000_000.0 -> {
            val m = (amount / 100_000.0).roundToLong() / 10.0
            "₱${m}M"
        }
        amount >= 1_000.0 -> {
            val k = (amount / 100.0).roundToLong() / 10.0
            "₱${k}K"
        }
        else -> "₱${amount.roundToLong()}"
    }
}

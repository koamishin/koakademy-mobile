package com.example.myapplication.ui.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoNotificationAction
import com.example.myapplication.ui.KoNotificationItem
import com.example.myapplication.ui.PusherConnectionState
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.formatNotificationTimestamp
import com.example.myapplication.ui.resolveNotificationActionUrl
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.delay

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun NotificationCenterSheet(
    items: List<KoNotificationItem>,
    unreadCount: Int,
    totalCount: Int,
    selectedFilter: NotificationFilter,
    hasMore: Boolean,
    loading: Boolean,
    loadingMore: Boolean,
    bulkActionInProgress: Boolean,
    busyItemIds: Set<String>,
    errorMessage: String?,
    errorApiDetail: KoApiError?,
    statusMessage: String?,
    isLiveSession: Boolean,
    isOfflineMode: Boolean,
    pusherState: PusherConnectionState,
    serverUrl: String,
    onSelectFilter: (NotificationFilter) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onMarkRead: (KoNotificationItem) -> Unit,
    onMarkUnread: (KoNotificationItem) -> Unit,
    onMarkAllRead: () -> Unit,
    onDelete: (KoNotificationItem) -> Unit,
    onClear: (NotificationClearScope) -> Unit,
    onOpenAction: (KoNotificationItem, String) -> Unit,
    onInspectError: (KoApiError) -> Unit,
    onDismissError: () -> Unit,
    onDismissStatus: () -> Unit,
    onSignInAgain: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingClearScope by remember { mutableStateOf<NotificationClearScope?>(null) }
    var expandedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val readCount = (totalCount - unreadCount).coerceAtLeast(0)
    val canMutate = !isOfflineMode && !bulkActionInProgress
    val showClearRead = readCount > 0 || items.any { !it.isUnread }
    val showClearAll = totalCount > 0 || items.isNotEmpty()

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(3_500L)
            onDismissStatus()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = colors.surfaceContainerLow,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = SoftStarburstShape(),
                    color = colors.primaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (unreadCount > 0) {
                                Icons.Outlined.NotificationsActive
                            } else {
                                Icons.Outlined.Notifications
                            },
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        RealtimeStatusPill(
                            isLiveSession = isLiveSession,
                            isOfflineMode = isOfflineMode,
                            state = pusherState,
                        )
                    }
                    Text(
                        text = when {
                            unreadCount > 0 && totalCount > unreadCount ->
                                "$unreadCount unread · $totalCount total"
                            unreadCount > 0 ->
                                "$unreadCount unread ${if (unreadCount == 1) "alert" else "alerts"}"
                            totalCount > 0 ->
                                "All caught up · $totalCount total"
                            else -> "All caught up"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (isLiveSession) {
                    FilledTonalIconButton(
                        onClick = onRefresh,
                        enabled = !loading && !bulkActionInProgress && !isOfflineMode,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.surfaceContainerHigh,
                            contentColor = colors.onSurfaceVariant,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh notifications",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = onDismiss,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if ((loading && items.isNotEmpty()) || bulkActionInProgress) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape),
                )
            }

            // Row 1: Filter pills (All / Unread / Read)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NotificationFilter.entries.forEach { entry ->
                    val count = when (entry) {
                        NotificationFilter.All -> totalCount
                        NotificationFilter.Unread -> unreadCount
                        NotificationFilter.Read -> readCount
                    }
                    val selected = selectedFilter == entry
                    val bg by animateColorAsState(
                        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        label = "notif_filter_bg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        label = "notif_filter_fg",
                    )
                    Surface(
                        shape = CircleShape,
                        color = bg,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !bulkActionInProgress) { onSelectFilter(entry) },
                    ) {
                        Text(
                            text = "${entry.label} ($count)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Row 2: Bulk management actions (Mark all read, Clear read, Clear all)
            if (unreadCount > 0 || showClearRead || showClearAll) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (unreadCount > 0) {
                        FilledTonalButton(
                            onClick = onMarkAllRead,
                            enabled = canMutate,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Mark all read",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }

                    if (showClearRead) {
                        FilledTonalButton(
                            onClick = { pendingClearScope = NotificationClearScope.Read },
                            enabled = canMutate,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.surfaceContainerHigh,
                                contentColor = colors.onSurfaceVariant,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Clear read",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }

                    if (showClearAll) {
                        FilledTonalButton(
                            onClick = { pendingClearScope = NotificationClearScope.All },
                            enabled = canMutate,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.errorContainer.copy(alpha = 0.7f),
                                contentColor = colors.onErrorContainer,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Clear all",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (isOfflineMode) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Offline mode · Showing saved notifications. Go online to mark read or clear.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (errorMessage != null) {
                KoErrorBanner(
                    message = errorMessage,
                    apiError = errorApiDetail,
                    onInspectDetails = errorApiDetail?.let { err -> { onInspectError(err) } },
                    onRetry = if (isLiveSession && !isOfflineMode) onRefresh else null,
                    onSignInAgain = onSignInAgain,
                    onDismiss = onDismissError,
                )
            } else if (statusMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismissStatus,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss status",
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            when {
                loading && items.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ContainedLoadingIndicator()
                            Text(
                                text = "Syncing notifications...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                items.isEmpty() -> {
                    Surface(
                        shape = SquircleShape,
                        color = colors.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = SoftStarburstShape(),
                                color = colors.secondaryContainer,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsNone,
                                        contentDescription = null,
                                        tint = colors.onSecondaryContainer,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                            Text(
                                text = when (selectedFilter) {
                                    NotificationFilter.Unread -> "No unread notifications"
                                    NotificationFilter.Read -> "No read notifications"
                                    NotificationFilter.All -> "Your inbox is empty"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = when (selectedFilter) {
                                    NotificationFilter.Unread ->
                                        "You've reviewed every unread alert. Switch to All to browse earlier notices."
                                    NotificationFilter.Read ->
                                        "Notifications you mark as read will appear here until you clear them."
                                    NotificationFilter.All ->
                                        "Grade postings, tuition approvals, enrollment updates, and security alerts will appear here in real time."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items, key = { it.id }) { item ->
                            val isBusy = bulkActionInProgress || item.id in busyItemIds
                            val isExpanded = item.id in expandedIds
                            NotificationInboxCard(
                                item = item,
                                serverUrl = serverUrl,
                                expanded = isExpanded,
                                isBusy = isBusy,
                                actionsEnabled = !isOfflineMode && !isBusy,
                                onToggleExpand = {
                                    expandedIds = if (isExpanded) {
                                        expandedIds - item.id
                                    } else {
                                        expandedIds + item.id
                                    }
                                    if (item.isUnread && !isOfflineMode && !isBusy) {
                                        onMarkRead(item)
                                    }
                                },
                                onMarkRead = { onMarkRead(item) },
                                onMarkUnread = { onMarkUnread(item) },
                                onDelete = { onDelete(item) },
                                onOpenAction = { url -> onOpenAction(item, url) },
                            )
                        }

                        if (hasMore) {
                            item(key = "__load_more__") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    FilledTonalButton(
                                        onClick = onLoadMore,
                                        enabled = !loadingMore && !loading && !bulkActionInProgress,
                                        shape = CircleShape,
                                    ) {
                                        if (loadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Loading more…")
                                        } else {
                                            Text("Load more notifications")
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

    pendingClearScope?.let { scope ->
        val isAll = scope == NotificationClearScope.All
        AlertDialog(
            onDismissRequest = { pendingClearScope = null },
            title = {
                Text(
                    text = if (isAll) "Clear all notifications?" else "Clear read notifications?",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = if (isAll) {
                        "This permanently removes all notifications from your inbox, including unread alerts. This action cannot be undone."
                    } else {
                        "This permanently removes all read notifications from your inbox. Unread notifications will remain."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingClearScope = null
                        onClear(scope)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isAll) colors.error else colors.primary,
                    ),
                ) {
                    Text(
                        text = if (isAll) "Clear all" else "Clear read",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingClearScope = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun RealtimeStatusPill(
    isLiveSession: Boolean,
    isOfflineMode: Boolean,
    state: PusherConnectionState,
) {
    val colors = MaterialTheme.colorScheme
    val (label, container, content, dotColor) = when {
        !isLiveSession -> Quad("Preview", colors.surfaceContainerHigh, colors.onSurfaceVariant, colors.outline)
        isOfflineMode -> Quad("Offline", colors.tertiaryContainer, colors.onTertiaryContainer, colors.tertiary)
        state == PusherConnectionState.Connected -> Quad(
            "Live",
            colors.primaryContainer,
            colors.onPrimaryContainer,
            colors.primary,
        )

        state == PusherConnectionState.Connecting || state == PusherConnectionState.Reconnecting -> Quad(
            "Connecting",
            colors.tertiaryContainer,
            colors.onTertiaryContainer,
            colors.tertiary,
        )

        else -> Quad("Synced", colors.surfaceContainerHigh, colors.onSurfaceVariant, colors.outline)
    }

    Surface(
        shape = CircleShape,
        color = container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = content,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationInboxCard(
    item: KoNotificationItem,
    serverUrl: String,
    expanded: Boolean,
    isBusy: Boolean,
    actionsEnabled: Boolean,
    onToggleExpand: () -> Unit,
    onMarkRead: () -> Unit,
    onMarkUnread: () -> Unit,
    onDelete: () -> Unit,
    onOpenAction: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (icon, iconBg, iconFg) = notificationVisuals(item)
    val timestampLabel = remember(item.createdAt) { formatNotificationTimestamp(item.createdAt) }

    val navigableActions = remember(item.actions, item.actionUrl, serverUrl) {
        val explicit = item.actions.filter { !it.url.isNullOrBlank() && resolveNotificationActionUrl(serverUrl, it.url) != null }
        if (explicit.isNotEmpty()) {
            explicit
        } else {
            val fallbackUrl = item.actionUrl?.takeIf { resolveNotificationActionUrl(serverUrl, it) != null }
            if (fallbackUrl != null) {
                listOf(KoNotificationAction(name = "open", label = "Open", url = fallbackUrl))
            } else {
                emptyList()
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (item.isUnread) {
            colors.primaryContainer.copy(alpha = 0.24f)
        } else {
            colors.surfaceContainerLowest
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isUnread) {
                colors.primary.copy(alpha = 0.35f)
            } else {
                colors.outlineVariant.copy(alpha = 0.45f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tappable body region: expands/collapses long messages and marks unread items read
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconBg,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconFg,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (item.isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary),
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (item.isUnread) FontWeight.Bold else FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (item.message.length > 90 || item.title.length > 50) {
                            Icon(
                                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (item.message.isNotBlank()) {
                        Text(
                            text = item.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = if (expanded) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = timestampLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant.copy(alpha = 0.55f),
                        )
                        Text(
                            text = if (item.isUnread) "Unread" else "Read",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (item.isUnread) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (item.isUnread) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.75f),
                        )
                    }
                }
            }

            // Optional server action links
            AnimatedVisibility(visible = navigableActions.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 66.dp, end = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    navigableActions.take(3).forEach { action ->
                        val url = action.url ?: return@forEach
                        FilledTonalButton(
                            onClick = { onOpenAction(url) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp),
                        ) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = colors.outlineVariant.copy(alpha = 0.35f),
                modifier = Modifier.padding(horizontal = 14.dp),
            )

            // Dedicated management action row (separate from card tap — comfortable touch targets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    onClick = if (item.isUnread) onMarkRead else onMarkUnread,
                    enabled = actionsEnabled,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = if (item.isUnread) {
                                Icons.Outlined.MarkEmailRead
                            } else {
                                Icons.Outlined.MarkEmailUnread
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (item.isUnread) "Mark read" else "Mark unread",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }

                TextButton(
                    onClick = onDelete,
                    enabled = actionsEnabled,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colors.error,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private data class TripleVisual(
    val icon: ImageVector,
    val container: Color,
    val content: Color,
)

private data class Quad(
    val label: String,
    val container: Color,
    val content: Color,
    val dot: Color,
)

@Composable
private fun notificationVisuals(item: KoNotificationItem): TripleVisual {
    val colors = MaterialTheme.colorScheme
    val combined = "${item.type} ${item.title} ${item.icon}".lowercase()
    return when {
        "grade" in combined || "academic" in combined -> TripleVisual(
            Icons.Outlined.School,
            colors.primaryContainer,
            colors.onPrimaryContainer,
        )

        "tuition" in combined || "payment" in combined || "banknote" in combined || "finance" in combined -> TripleVisual(
            Icons.Outlined.AccountBalanceWallet,
            colors.secondaryContainer,
            colors.onSecondaryContainer,
        )

        "security" in combined || "shield" in combined || "warning" in item.notificationType || "danger" in item.notificationType || "error" in item.notificationType -> TripleVisual(
            Icons.Outlined.Shield,
            colors.errorContainer,
            colors.onErrorContainer,
        )

        "enroll" in combined || "clearance" in combined || "verified" in combined || "success" in item.notificationType -> TripleVisual(
            Icons.Outlined.Verified,
            colors.tertiaryContainer,
            colors.onTertiaryContainer,
        )

        "announce" in combined || "broadcast" in combined -> TripleVisual(
            Icons.Outlined.Campaign,
            colors.secondaryContainer,
            colors.onSecondaryContainer,
        )

        else -> TripleVisual(
            Icons.Outlined.Notifications,
            colors.surfaceContainerHigh,
            colors.onSurfaceVariant,
        )
    }
}

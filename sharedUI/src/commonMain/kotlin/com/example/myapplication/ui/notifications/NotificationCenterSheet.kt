package com.example.myapplication.ui.notifications

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.myapplication.ui.KoNotificationItem
import com.example.myapplication.ui.PusherConnectionState
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

private enum class NotificationFilter(val label: String) {
    All("All"),
    Unread("Unread"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotificationCenterSheet(
    items: List<KoNotificationItem>,
    unreadCount: Int,
    loading: Boolean,
    errorMessage: String?,
    isLive: Boolean,
    pusherState: PusherConnectionState,
    onRefresh: () -> Unit,
    onMarkRead: (KoNotificationItem) -> Unit,
    onMarkAllRead: () -> Unit,
    onDelete: (KoNotificationItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filter by remember { mutableStateOf(NotificationFilter.All) }

    val visibleItems = remember(items, filter) {
        when (filter) {
            NotificationFilter.All -> items
            NotificationFilter.Unread -> items.filter { it.isUnread }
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        RealtimeStatusPill(isLive = isLive, state = pusherState)
                    }
                    Text(
                        text = when {
                            unreadCount > 0 -> "$unreadCount unread ${if (unreadCount == 1) "alert" else "alerts"}"
                            else -> "All caught up"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (isLive) {
                    FilledTonalIconButton(
                        onClick = onRefresh,
                        enabled = !loading,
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

            // Filter pills + Mark all read
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NotificationFilter.entries.forEach { entry ->
                    val count = when (entry) {
                        NotificationFilter.All -> items.size
                        NotificationFilter.Unread -> unreadCount
                    }
                    val selected = filter == entry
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
                            .clickable { filter = entry },
                    ) {
                        Text(
                            text = "${entry.label} ($count)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                if (unreadCount > 0) {
                    FilledTonalButton(
                        onClick = onMarkAllRead,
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
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onRefresh) {
                            Text("Retry", color = colors.onErrorContainer, fontWeight = FontWeight.SemiBold)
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

                visibleItems.isEmpty() -> {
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
                                text = if (filter == NotificationFilter.Unread) {
                                    "No unread notifications"
                                } else {
                                    "Your inbox is empty"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "Grade postings, tuition approvals, enrollment updates, and security alerts will appear here in real time.",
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
                        items(visibleItems, key = { it.id }) { item ->
                            NotificationInboxCard(
                                item = item,
                                onClick = {
                                    if (item.isUnread) onMarkRead(item)
                                },
                                onDelete = { onDelete(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RealtimeStatusPill(
    isLive: Boolean,
    state: PusherConnectionState,
) {
    val colors = MaterialTheme.colorScheme
    val (label, container, content, dotColor) = when {
        !isLive -> Quad("Preview", colors.surfaceContainerHigh, colors.onSurfaceVariant, colors.outline)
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

@Composable
private fun NotificationInboxCard(
    item: KoNotificationItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (icon, iconBg, iconFg) = notificationVisuals(item)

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
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (item.message.isNotBlank()) {
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = if (item.isUnread) "${item.createdAt} · Tap to mark read" else item.createdAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete notification",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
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

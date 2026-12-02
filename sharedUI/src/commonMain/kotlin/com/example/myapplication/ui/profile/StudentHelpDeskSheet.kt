package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.StudentHelpReply
import com.example.myapplication.ui.StudentHelpTicket
import com.example.myapplication.ui.createStudentHelpTicket
import com.example.myapplication.ui.fetchStudentHelpTicketDetail
import com.example.myapplication.ui.fetchStudentHelpTickets
import com.example.myapplication.ui.replyToStudentHelpTicket
import com.example.myapplication.ui.sampleStudentHelpTickets
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.launch

private sealed interface HelpDeskStep {
    data object List : HelpDeskStep
    data object Create : HelpDeskStep
    data class Thread(val ticketId: String) : HelpDeskStep
}

private enum class TicketStatusFilter(val label: String) {
    All("All"),
    Open("Open"),
    Resolved("Resolved"),
}

private val OFFICE_SHORTCUTS = listOf("Registrar", "Finance", "IT Support", "Academic")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudentHelpDeskSheet(
    serverUrl: String,
    bearerToken: String?,
    institutionName: String,
    supportEmail: String?,
    onEmailSupport: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val isLive = !bearerToken.isNullOrBlank() && serverUrl.isNotBlank()

    var step by remember { mutableStateOf<HelpDeskStep>(HelpDeskStep.List) }
    var tickets by remember {
        mutableStateOf(if (isLive) emptyList() else sampleStudentHelpTickets())
    }
    var loading by remember { mutableStateOf(isLive) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(TicketStatusFilter.All) }

    LaunchedEffect(isLive, refreshNonce) {
        if (!isLive || bearerToken == null) return@LaunchedEffect
        loading = true
        errorMessage = null
        when (val res = fetchStudentHelpTickets(serverUrl, bearerToken)) {
            is KoApiResult.Success -> {
                tickets = res.value
            }

            is KoApiResult.Failure -> {
                errorMessage = res.message
            }
        }
        loading = false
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
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "help_desk_step",
            ) { currentStep ->
                when (currentStep) {
                    HelpDeskStep.List -> HelpDeskListContent(
                        tickets = tickets,
                        loading = loading,
                        errorMessage = errorMessage,
                        isLive = isLive,
                        institutionName = institutionName,
                        supportEmail = supportEmail,
                        selectedFilter = selectedFilter,
                        onSelectFilter = { selectedFilter = it },
                        onRefresh = { refreshNonce++ },
                        onNewTicket = { step = HelpDeskStep.Create },
                        onOpenTicket = { ticket -> step = HelpDeskStep.Thread(ticket.id) },
                        onEmailSupport = onEmailSupport,
                        onDismiss = onDismiss,
                    )

                    HelpDeskStep.Create -> HelpDeskCreateContent(
                        isLive = isLive,
                        serverUrl = serverUrl,
                        bearerToken = bearerToken,
                        onBack = { step = HelpDeskStep.List },
                        onCreated = { created ->
                            tickets = listOf(created) + tickets.filterNot { it.id == created.id }
                            step = HelpDeskStep.Thread(created.id)
                        },
                    )

                    is HelpDeskStep.Thread -> {
                        val ticket = tickets.firstOrNull { it.id == currentStep.ticketId }
                        HelpDeskThreadContent(
                            initialTicket = ticket,
                            ticketId = currentStep.ticketId,
                            isLive = isLive,
                            serverUrl = serverUrl,
                            bearerToken = bearerToken,
                            onBack = { step = HelpDeskStep.List },
                            onTicketUpdated = { updated ->
                                tickets = tickets.map { if (it.id == updated.id) updated else it }
                                    .let { list -> if (list.any { it.id == updated.id }) list else listOf(updated) + list }
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HelpDeskListContent(
    tickets: List<StudentHelpTicket>,
    loading: Boolean,
    errorMessage: String?,
    isLive: Boolean,
    institutionName: String,
    supportEmail: String?,
    selectedFilter: TicketStatusFilter,
    onSelectFilter: (TicketStatusFilter) -> Unit,
    onRefresh: () -> Unit,
    onNewTicket: () -> Unit,
    onOpenTicket: (StudentHelpTicket) -> Unit,
    onEmailSupport: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val openCount = remember(tickets) {
        tickets.count { it.status == "open" || it.status == "in_progress" }
    }
    val resolvedCount = remember(tickets) {
        tickets.count { it.status == "resolved" || it.status == "closed" }
    }
    val filteredTickets = remember(tickets, selectedFilter) {
        when (selectedFilter) {
            TicketStatusFilter.All -> tickets
            TicketStatusFilter.Open -> tickets.filter { it.status == "open" || it.status == "in_progress" }
            TicketStatusFilter.Resolved -> tickets.filter { it.status == "resolved" || it.status == "closed" }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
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
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Help Desk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    text = if (isLive) "$institutionName support tickets" else "Preview mode · Sample support tickets",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                        contentDescription = "Refresh tickets",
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

        // Primary action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onNewTicket,
                shape = CircleShape,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("New ticket", fontWeight = FontWeight.SemiBold)
            }
            if (!supportEmail.isNullOrBlank() && onEmailSupport != null) {
                FilledTonalButton(
                    onClick = onEmailSupport,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MailOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Email IT")
                }
            }
        }

        // Morphing status filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TicketStatusFilter.entries.forEach { filter ->
                val count = when (filter) {
                    TicketStatusFilter.All -> tickets.size
                    TicketStatusFilter.Open -> openCount
                    TicketStatusFilter.Resolved -> resolvedCount
                }
                val selected = filter == selectedFilter
                val bg by animateColorAsState(
                    targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "filter_bg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "filter_fg",
                )
                Surface(
                    shape = CircleShape,
                    color = bg,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectFilter(filter) },
                ) {
                    Text(
                        text = "${filter.label} ($count)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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
            loading && tickets.isEmpty() -> {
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
                            text = "Loading your support tickets...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            filteredTickets.isEmpty() -> {
                Surface(
                    shape = SquircleShape,
                    color = colors.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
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
                                    imageVector = Icons.Outlined.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = colors.onSecondaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Text(
                            text = if (selectedFilter == TicketStatusFilter.All) {
                                "No support tickets yet"
                            } else {
                                "No ${selectedFilter.label.lowercase()} tickets"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = "Need help from Registrar, Finance, IT, or Academic staff? Submit a ticket and track replies right here.",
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
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        HelpTicketRowCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpTicketRowCard(
    ticket: StudentHelpTicket,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "#${ticket.id}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                )
                TicketBadgePill(
                    text = ticketTypeLabel(ticket.type),
                    container = colors.surfaceContainerHigh,
                    content = colors.onSurfaceVariant,
                )
                TicketBadgePill(
                    text = ticketStatusLabel(ticket.status),
                    container = ticketStatusContainer(ticket.status),
                    content = ticketStatusContent(ticket.status),
                )
                Spacer(Modifier.weight(1f))
                TicketBadgePill(
                    text = ticketPriorityLabel(ticket.priority),
                    container = ticketPriorityContainer(ticket.priority),
                    content = ticketPriorityContent(ticket.priority),
                )
            }

            Text(
                text = ticket.subject,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (ticket.message.isNotBlank()) {
                Text(
                    text = ticket.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Chat,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = when (ticket.replies.size) {
                            0 -> "No replies yet"
                            1 -> "1 reply"
                            else -> "${ticket.replies.size} replies"
                        } + " · ${ticket.updatedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "Open conversation",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun HelpDeskCreateContent(
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onBack: () -> Unit,
    onCreated: (StudentHelpTicket) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var type by remember { mutableStateOf("support") }
    var priority by remember { mutableStateOf("medium") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalIconButton(
                onClick = onBack,
                enabled = !submitting,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "New support ticket",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    text = "Routed directly to campus support staff",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // Category / Type
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "support" to "Support",
                    "issue" to "Report Issue",
                    "recommendation" to "Suggestion",
                ).forEach { (value, label) ->
                    val selected = type == value
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable(enabled = !submitting) { type = value },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Office shortcut chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Quick office tag (optional)",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OFFICE_SHORTCUTS.forEach { office ->
                    val prefix = "$office: "
                    val active = subject.startsWith(prefix, ignoreCase = true)
                    Surface(
                        shape = CircleShape,
                        color = if (active) colors.secondaryContainer else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !submitting) {
                                val stripped = OFFICE_SHORTCUTS.fold(subject) { acc, o ->
                                    if (acc.startsWith("$o: ", ignoreCase = true)) {
                                        acc.substring("$o: ".length)
                                    } else {
                                        acc
                                    }
                                }
                                subject = if (active) stripped else "$prefix$stripped"
                            },
                    ) {
                        Text(
                            text = office,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) colors.onSecondaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        // Priority
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Priority",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("low" to "Low", "medium" to "Medium", "high" to "High").forEach { (value, label) ->
                    val selected = priority == value
                    Surface(
                        shape = CircleShape,
                        color = if (selected) ticketPriorityContainer(value) else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable(enabled = !submitting) { priority = value },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) ticketPriorityContent(value) else colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = subject,
            onValueChange = {
                subject = it.take(255)
                errorMessage = null
            },
            label = { Text("Subject") },
            placeholder = { Text("e.g., Registrar: Missing midterm grade in IT-201") },
            singleLine = true,
            enabled = !submitting,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = message,
            onValueChange = {
                message = it.take(5000)
                errorMessage = null
            },
            label = { Text("Details") },
            placeholder = { Text("Describe your question or issue clearly so our team can help quickly...") },
            minLines = 4,
            maxLines = 7,
            enabled = !submitting,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        )

        if (errorMessage != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        Button(
            onClick = {
                val trimmedSubject = subject.trim()
                val trimmedMessage = message.trim()
                if (trimmedSubject.isEmpty()) {
                    errorMessage = "Please enter a subject for your ticket."
                    return@Button
                }
                if (trimmedMessage.isEmpty()) {
                    errorMessage = "Please describe your request or issue."
                    return@Button
                }

                if (!isLive || bearerToken == null) {
                    val localTicket = StudentHelpTicket(
                        id = (1050..9999).random().toString(),
                        type = type,
                        subject = trimmedSubject,
                        message = trimmedMessage,
                        status = "open",
                        priority = priority,
                        createdAt = "Just now",
                        updatedAt = "Just now",
                        replies = emptyList(),
                    )
                    onCreated(localTicket)
                    return@Button
                }

                scope.launch {
                    submitting = true
                    errorMessage = null
                    when (
                        val res = createStudentHelpTicket(
                            serverUrl = serverUrl,
                            bearerToken = bearerToken,
                            type = type,
                            priority = priority,
                            subject = trimmedSubject,
                            message = trimmedMessage,
                        )
                    ) {
                        is KoApiResult.Success -> onCreated(res.value)
                        is KoApiResult.Failure -> errorMessage = res.message
                    }
                    submitting = false
                }
            },
            enabled = !submitting,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 14.dp),
        ) {
            if (submitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.onPrimary,
                )
                Spacer(Modifier.width(10.dp))
                Text("Submitting ticket...", fontWeight = FontWeight.SemiBold)
            } else {
                Text("Submit ticket", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HelpDeskThreadContent(
    initialTicket: StudentHelpTicket?,
    ticketId: String,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onBack: () -> Unit,
    onTicketUpdated: (StudentHelpTicket) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var ticket by remember(ticketId, initialTicket) { mutableStateOf(initialTicket) }
    var loading by remember { mutableStateOf(initialTicket == null && isLive) }
    var replyText by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun refreshDetail() {
        if (!isLive || bearerToken == null) return
        scope.launch {
            loading = true
            errorMessage = null
            when (val res = fetchStudentHelpTicketDetail(serverUrl, bearerToken, ticketId)) {
                is KoApiResult.Success -> {
                    ticket = res.value
                    onTicketUpdated(res.value)
                }

                is KoApiResult.Failure -> {
                    errorMessage = res.message
                }
            }
            loading = false
        }
    }

    LaunchedEffect(ticketId, isLive) {
        if (isLive && bearerToken != null) {
            refreshDetail()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalIconButton(
                onClick = onBack,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to tickets",
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Ticket #$ticketId",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                    )
                    ticket?.let { t ->
                        TicketBadgePill(
                            text = ticketStatusLabel(t.status),
                            container = ticketStatusContainer(t.status),
                            content = ticketStatusContent(t.status),
                        )
                    }
                }
                Text(
                    text = ticket?.subject ?: "Loading ticket...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isLive) {
                FilledTonalIconButton(
                    onClick = { refreshDetail() },
                    enabled = !loading,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh thread",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        if (errorMessage != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        val activeTicket = ticket
        if (activeTicket == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center,
            ) {
                ContainedLoadingIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Original ticket message card
                item(key = "origin_${activeTicket.id}") {
                    Surface(
                        shape = NotchShape,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TicketBadgePill(
                                    text = ticketTypeLabel(activeTicket.type),
                                    container = colors.surfaceContainerLowest,
                                    content = colors.onSurfaceVariant,
                                )
                                TicketBadgePill(
                                    text = ticketPriorityLabel(activeTicket.priority),
                                    container = ticketPriorityContainer(activeTicket.priority),
                                    content = ticketPriorityContent(activeTicket.priority),
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = activeTicket.createdAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = activeTicket.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                            )
                        }
                    }
                }

                if (activeTicket.replies.isEmpty()) {
                    item(key = "no_replies") {
                        Text(
                            text = "No replies yet. A campus support officer will respond here, or you can add more details below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }
                } else {
                    items(activeTicket.replies, key = { it.id }) { reply ->
                        HelpReplyBubble(reply = reply)
                    }
                }
            }

            if (activeTicket.status == "resolved" || activeTicket.status == "closed") {
                Surface(
                    shape = CircleShape,
                    color = colors.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "This ticket is ${activeTicket.status}. Sending a reply will automatically reopen it.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            // Reply composer bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = {
                        replyText = it.take(5000)
                        errorMessage = null
                    },
                    placeholder = { Text("Write a reply...") },
                    maxLines = 4,
                    enabled = !sending,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f),
                )
                FilledIconButton(
                    onClick = {
                        val trimmed = replyText.trim()
                        if (trimmed.isEmpty()) return@FilledIconButton

                        if (!isLive || bearerToken == null) {
                            val newReply = StudentHelpReply(
                                id = (900..9999).random().toString(),
                                author = "You",
                                isStaff = false,
                                isMine = true,
                                message = trimmed,
                                createdAt = "Just now",
                            )
                            val updated = activeTicket.copy(
                                status = if (activeTicket.status == "resolved" || activeTicket.status == "closed") "open" else activeTicket.status,
                                updatedAt = "Just now",
                                replies = activeTicket.replies + newReply,
                            )
                            ticket = updated
                            onTicketUpdated(updated)
                            replyText = ""
                            return@FilledIconButton
                        }

                        scope.launch {
                            sending = true
                            errorMessage = null
                            when (
                                val res = replyToStudentHelpTicket(
                                    serverUrl = serverUrl,
                                    bearerToken = bearerToken,
                                    ticketId = activeTicket.id,
                                    message = trimmed,
                                )
                            ) {
                                is KoApiResult.Success -> {
                                    ticket = res.value
                                    onTicketUpdated(res.value)
                                    replyText = ""
                                }

                                is KoApiResult.Failure -> {
                                    errorMessage = res.message
                                }
                            }
                            sending = false
                        }
                    },
                    enabled = !sending && replyText.isNotBlank(),
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp),
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "Send reply",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpReplyBubble(reply: StudentHelpReply) {
    val colors = MaterialTheme.colorScheme
    val alignEnd = reply.isMine && !reply.isStaff
    val container = when {
        reply.isStaff -> colors.surfaceContainerLowest
        alignEnd -> colors.primaryContainer
        else -> colors.secondaryContainer
    }
    val content = when {
        reply.isStaff -> colors.onSurface
        alignEnd -> colors.onPrimaryContainer
        else -> colors.onSecondaryContainer
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (alignEnd) 20.dp else 6.dp,
                bottomEnd = if (alignEnd) 6.dp else 20.dp,
            ),
            color = container,
            border = if (reply.isStaff) BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)) else null,
            modifier = Modifier.fillMaxWidth(0.88f),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (alignEnd) "You" else reply.author,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (reply.isStaff) colors.primary else content,
                    )
                    if (reply.isStaff) {
                        TicketBadgePill(
                            text = "Staff",
                            container = colors.primaryContainer,
                            content = colors.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = reply.createdAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.72f),
                    )
                }
                Text(
                    text = reply.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                )
            }
        }
    }
}

@Composable
private fun TicketBadgePill(
    text: String,
    container: Color,
    content: Color,
) {
    Surface(
        shape = CircleShape,
        color = container,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

private fun ticketTypeLabel(type: String): String = when (type.lowercase()) {
    "issue" -> "Issue"
    "recommendation" -> "Suggestion"
    else -> "Support"
}

private fun ticketStatusLabel(status: String): String = when (status.lowercase()) {
    "in_progress" -> "In progress"
    "resolved" -> "Resolved"
    "closed" -> "Closed"
    else -> "Open"
}

@Composable
private fun ticketStatusContainer(status: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (status.lowercase()) {
        "resolved", "closed" -> colors.secondaryContainer
        "in_progress" -> colors.tertiaryContainer
        else -> colors.primaryContainer
    }
}

@Composable
private fun ticketStatusContent(status: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (status.lowercase()) {
        "resolved", "closed" -> colors.onSecondaryContainer
        "in_progress" -> colors.onTertiaryContainer
        else -> colors.onPrimaryContainer
    }
}

private fun ticketPriorityLabel(priority: String): String = when (priority.lowercase()) {
    "high" -> "High"
    "medium" -> "Medium"
    else -> "Low"
}

@Composable
private fun ticketPriorityContainer(priority: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (priority.lowercase()) {
        "high" -> colors.errorContainer
        "medium" -> colors.tertiaryContainer
        else -> colors.surfaceContainerHigh
    }
}

@Composable
private fun ticketPriorityContent(priority: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (priority.lowercase()) {
        "high" -> colors.onErrorContainer
        "medium" -> colors.onTertiaryContainer
        else -> colors.onSurfaceVariant
    }
}

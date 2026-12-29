package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Publish
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.AdminDeskHighlight
import com.example.myapplication.portal.AdminGradeReleaseItem
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.KoAiAgentOption
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.AdminCampusOrganization
import com.example.myapplication.ui.AdminCredentialRequestItem
import com.example.myapplication.ui.GlobalSearchHit
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.askAdminAssistant
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoEmptyStateCard
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.fetchAdminCredentialRequests
import com.example.myapplication.ui.fetchAdminGradeReleasesPage
import com.example.myapplication.ui.fetchAdminOrganizations
import com.example.myapplication.ui.fetchAiCopilotAgents
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.publishAdminClassGrades
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.searchAdminGlobal
import com.example.myapplication.ui.searchLocalAdminDelta
import com.example.myapplication.ui.sendAiCopilotMessage
import com.example.myapplication.ui.switchAdminOrganizationContext
import com.example.myapplication.ui.updateAdminCredentialRequestStatus
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TimelineCardShape
import kotlinx.coroutines.launch

/**
 * Role-gated Mobile AI Copilot powered by KoAkademy's `/api/v1/ai` agents & tools,
 * with multi-turn memory, tool call transparency, and interactive approval cards for write actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAiAssistantSection(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    initialPrompt: String = "",
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var prompt by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    var thinking by remember { mutableStateOf(false) }
    var agents by remember(isLive) { mutableStateOf<List<KoAiAgentOption>>(emptyList()) }
    var selectedAgentKey by remember { mutableStateOf<String?>(null) }
    var conversationId by remember { mutableStateOf<String?>(null) }
    var latestReply by remember {
        mutableStateOf(
            AdminAiReply(
                answer = "Ask me anything about today's campus pulse — tuition collection, pending enrollments, holds, rooms, or server health.",
                metrics = listOf(
                    AdminDeskHighlight("Students", "${data.activeStudents}"),
                    AdminDeskHighlight("Tuition", "${data.collectionRatePercent}%"),
                    AdminDeskHighlight("Online", "${data.serverMetrics.onlineTotal}"),
                ),
                suggestions = listOf(
                    "Tuition & collection status",
                    "Pending enrollments & holds",
                    "Server health & open tickets",
                ),
            ),
        )
    }

    LaunchedEffect(isLive, institution.serverUrl, authToken) {
        if (!isLive || authToken.isNullOrBlank()) return@LaunchedEffect
        fetchAiCopilotAgents(institution.serverUrl, authToken)
            .onSuccess { list ->
                if (list.isNotEmpty()) {
                    agents = list
                    if (selectedAgentKey == null) selectedAgentKey = list.first().key
                }
            }
    }

    fun submitPrompt(
        text: String,
        decisions: Map<String, String> = emptyMap(),
    ) {
        val clean = text.trim()
        if (clean.isEmpty() && decisions.isEmpty()) return
        if (thinking) return
        if (decisions.isEmpty()) prompt = ""
        thinking = true
        platformActions.performHapticFeedback(HapticPattern.Tick)
        if (isLive) {
            scope.launch {
                val copilotRes = sendAiCopilotMessage(
                    serverUrl = institution.serverUrl,
                    token = authToken.orEmpty(),
                    agentKey = selectedAgentKey,
                    message = clean.ifEmpty { "Apply pending approval decision" },
                    conversationId = conversationId,
                    decisions = decisions.takeIf { it.isNotEmpty() },
                )
                copilotRes
                    .onSuccess { reply ->
                        latestReply = reply
                        if (!reply.conversationId.isNullOrBlank()) conversationId = reply.conversationId
                        if (decisions.isNotEmpty()) silentPortalRefresh()
                        platformActions.performHapticFeedback(HapticPattern.Success)
                    }
                    .onFailure {
                        if (decisions.isEmpty()) {
                            askAdminAssistant(institution.serverUrl, authToken.orEmpty(), clean)
                                .onSuccess { fallback ->
                                    latestReply = fallback
                                    platformActions.performHapticFeedback(HapticPattern.Success)
                                }
                                .onFailure { err ->
                                    latestReply = latestReply.copy(answer = "Could not reach campus AI: ${err.message}")
                                }
                        } else {
                            latestReply = latestReply.copy(answer = "Could not submit AI approval decision. Try again.")
                        }
                    }
                thinking = false
            }
        } else {
            val lower = clean.lowercase()
            val demoAnswer = when {
                lower.contains("tuition") || lower.contains("collect") ->
                    "Tuition collection is at ${data.collectionRatePercent}% with ${data.financeSummary.openTuitionRequests} open tuition request(s) and ${data.financeSummary.activeHolds} active hold(s)."
                lower.contains("enroll") || lower.contains("hold") ->
                    "You have ${data.pendingApprovalsCount} pending approval(s) in Inbox and ${data.financeSummary.activeHolds} active student hold(s)."
                lower.contains("server") || lower.contains("ticket") ->
                    "Server status: ${data.serverHealthLabel}. ${data.serverMetrics.onlineTotal} users online now and ${data.openTicketsCount} open help ticket(s)."
                else ->
                    "Campus Briefing: ${data.activeStudents} students · ${data.collectionRatePercent}% tuition collected · ${data.pendingApprovalsCount} pending approvals · ${data.openTicketsCount} open tickets."
            }
            latestReply = latestReply.copy(answer = demoAnswer)
            thinking = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (agents.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(agents) { ag ->
                    KoMorphChip(
                        label = ag.label,
                        selected = selectedAgentKey == ag.key,
                        enabled = !thinking,
                        onClick = {
                            if (selectedAgentKey != ag.key) {
                                selectedAgentKey = ag.key
                                conversationId = null
                            }
                        },
                    )
                }
            }
        }

        // Expressive AI Response Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
            shape = TimelineCardShape,
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = SoftStarburstShape(10),
                        color = colors.primary,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val activeAgentLabel = agents.firstOrNull { it.key == (latestReply.agentKey ?: selectedAgentKey) }?.label
                        Text(
                            text = if (thinking) "Thinking with campus tools…" else (activeAgentLabel ?: "KoAkademy AI Copilot"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isLive) {
                                if (
                                    latestReply.mode.equals("agent", ignoreCase = true) ||
                                    latestReply.mode.equals("llm", ignoreCase = true) ||
                                    latestReply.mode.equals("copilot", ignoreCase = true)
                                ) {
                                    "Role-gated LLM agent"
                                } else {
                                    "Live institution telemetry"
                                }
                            } else {
                                "Demo campus snapshot"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        )
                    }
                    if (conversationId != null) {
                        TextButton(onClick = { conversationId = null }) {
                            Text("New chat")
                        }
                    }
                }

                Text(
                    text = latestReply.answer,
                    style = MaterialTheme.typography.bodyMedium,
                )

                if (latestReply.toolCalls.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        latestReply.toolCalls.take(5).forEach { call ->
                            StatusPill(
                                text = call.name.replace('_', ' '),
                                tone = StatusTone.Primary,
                            )
                        }
                    }
                }

                if (latestReply.pendingApprovals.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        latestReply.pendingApprovals.forEach { approval ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface,
                                contentColor = colors.onSurface,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Action requires approval · ${approval.tool}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = buildString {
                                            append(approval.reason)
                                            if (approval.argumentsSummary.isNotBlank()) {
                                                append(" — ")
                                                append(approval.argumentsSummary)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                submitPrompt(
                                                    text = "Approve ${approval.tool}",
                                                    decisions = mapOf(approval.approvalId to "approve"),
                                                )
                                            },
                                            enabled = !thinking,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Approve")
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                submitPrompt(
                                                    text = "Reject ${approval.tool}",
                                                    decisions = mapOf(approval.approvalId to "reject"),
                                                )
                                            },
                                            enabled = !thinking,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Reject")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (latestReply.metrics.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        latestReply.metrics.take(3).forEach { m ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = SquircleShape,
                                color = colors.surface.copy(alpha = 0.65f),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(m.value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = colors.primary)
                                    Text(m.label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick-Prompt Morph Chips
        if (latestReply.suggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(latestReply.suggestions) { suggestion ->
                    KoMorphChip(
                        label = suggestion,
                        selected = false,
                        onClick = { submitPrompt(suggestion) },
                    )
                }
            }
        }

        // Camera Scan + Voice + Text Prompt Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                KoTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = "Ask about campus or scan ID…",
                    singleLine = true,
                    cornerRadius = 999.dp,
                )
            }
            AdminScanIconButton(
                contentDescription = "Scan student QR or barcode to ask Campus AI",
                onClick = {
                    platformActions.scanStudentCode(
                        title = "Scan Student for AI",
                        subtitle = "Scan student QR or barcode to check their status & holds",
                        onScanned = { result ->
                            scope.launch {
                                val resolved = resolveScannedStudent(
                                    rawValue = result.rawValue,
                                    formatLabel = result.formatLabel,
                                    data = data,
                                    institution = institution,
                                    authToken = authToken,
                                )
                                val label = resolved?.badgeTitle ?: result.rawValue.trim()
                                submitPrompt("Check tuition, clearance, and holds for $label")
                            }
                        },
                        onInfo = { },
                    )
                },
            )
            Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.size(46.dp)) {
                IconButton(
                    onClick = {
                        platformActions.captureVoiceInput(
                            prompt = "Ask KoAkademy AI",
                            onResult = { spoken -> submitPrompt(spoken) },
                            onError = { },
                        )
                    },
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Voice ask", tint = colors.onSecondaryContainer)
                }
            }
            Surface(shape = SquircleShape, color = colors.primary, modifier = Modifier.size(46.dp)) {
                IconButton(onClick = { submitPrompt(prompt) }, enabled = !thinking && prompt.isNotBlank()) {
                    Icon(Icons.Outlined.Send, contentDescription = "Send", tint = colors.onPrimary)
                }
            }
        }
    }
}

/**
 * Pure Material 3 Expressive Grade Release Publishing Sheet:
 * - [NotchShape] class readiness cards with animated [LinearProgressIndicator]
 * - [CloverShape] / [SoftStarburstShape] status seal
 * - Biometric-guarded one-tap "Publish Grades" action
 */
@Composable
fun AdminGradeReleasesSection(
    institution: InstitutionBrandConfig,
    authToken: String?,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val demoItems = remember {
        listOf(
            AdminGradeReleaseItem("1", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", 36, 36, 0, false),
            AdminGradeReleaseItem("2", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", 42, 40, 0, false),
            AdminGradeReleaseItem("3", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", 28, 28, 28, true),
        )
    }

    var items by remember(isLive) { mutableStateOf(if (isLive) emptyList() else demoItems) }
    var searchQuery by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(1) }
    var hasMore by remember { mutableStateOf(false) }
    var totalCount by remember { mutableIntStateOf(if (isLive) 0 else demoItems.size) }
    var loading by remember(isLive) { mutableStateOf(isLive) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLive, reloadNonce, searchQuery) {
        if (isLive) {
            loading = true
            loadError = null
            page = 1
            fetchAdminGradeReleasesPage(institution.serverUrl, authToken.orEmpty(), query = searchQuery.trim(), page = 1, perPage = 25)
                .onSuccess { paged ->
                    items = paged.items
                    hasMore = paged.meta.hasMore
                    totalCount = paged.meta.total
                }
                .onFailure { err -> loadError = err.message ?: "Could not load grade release classes." }
            loading = false
        } else {
            val q = searchQuery.trim().lowercase()
            items = if (q.isEmpty()) demoItems else demoItems.filter {
                it.subjectCode.lowercase().contains(q) ||
                    it.subjectTitle.lowercase().contains(q) ||
                    it.section.lowercase().contains(q) ||
                    it.facultyName.lowercase().contains(q)
            }
            totalCount = items.size
            hasMore = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        KoTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search subject, section, or instructor…",
            leadingIcon = Icons.Outlined.Search,
            singleLine = true,
            cornerRadius = 16.dp,
        )
        if (totalCount > 0) {
            Text(
                text = "Showing ${items.size} of $totalCount classes",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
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

        if (loading && items.isEmpty()) {
            KoRecordSkeletonList(count = 3)
            return@Column
        }

        if (!loading && items.isEmpty()) {
            KoEmptyStateCard(
                title = if (loadError != null) "Unable to load grade releases" else "No classes awaiting release",
                subtitle = loadError ?: "All active classes for this term are already published or have no pending grade sheets.",
                icon = Icons.Outlined.Grading,
                actionLabel = if (isLive) "Retry" else null,
                onAction = if (isLive) ({ reloadNonce++ }) else null,
            )
            return@Column
        }

        items.forEach { item ->
            val readiness = if (item.enrolledCount > 0) {
                (item.gradedCount.toFloat() / item.enrolledCount.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val animatedReadiness by animateFloatAsState(targetValue = readiness, animationSpec = KoMotion.gentle, label = "gr${item.id}")
            val accent by animateColorAsState(
                targetValue = if (item.isPublished) Color(0xFF1B8A5A) else colors.primary,
                animationSpec = KoMotion.color,
                label = "grCol${item.id}",
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
                shape = NotchShape,
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = if (item.isPublished) SoftStarburstShape(10) else CloverShape(0.14f),
                            color = if (item.isPublished) colors.primaryContainer else colors.surfaceContainerHigh,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (item.isPublished) Icons.Outlined.CheckCircle else Icons.Outlined.Grading,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.subjectCode} · ${item.section}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${item.subjectTitle} · ${item.facultyName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedReadiness },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = colors.surfaceContainerHighest,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (item.isPublished) {
                                "Published (${item.enrolledCount} students)"
                            } else {
                                "${item.gradedCount}/${item.enrolledCount} graded"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                        )

                        if (!item.isPublished) {
                            FilledTonalButton(
                                onClick = {
                                    platformActions.authenticateWithPasskeyOrDeviceLock(
                                        title = "Publish ${item.subjectCode} grades",
                                        subtitle = "Release grades for ${item.section} (${item.enrolledCount} students)",
                                        onSuccess = {
                                            platformActions.performHapticFeedback(HapticPattern.Success)
                                            if (isLive) {
                                                scope.launch {
                                                    publishAdminClassGrades(institution.serverUrl, authToken.orEmpty(), item.id)
                                                        .onSuccess { msg ->
                                                            items = items.map { if (it.id == item.id) it.copy(isPublished = true) else it }
                                                            feedback = msg
                                                            silentPortalRefresh()
                                                        }
                                                        .onFailure { err -> feedback = "Publish failed: ${err.message}" }
                                                }
                                            } else {
                                                items = items.map { if (it.id == item.id) it.copy(isPublished = true) else it }
                                                feedback = "Published grades for ${item.subjectCode} · ${item.section}."
                                            }
                                        },
                                        onError = { err -> feedback = err },
                                    )
                                },
                            ) {
                                Icon(Icons.Outlined.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Publish")
                            }
                        }
                    }
                }
            }
        }

        if (isLive && hasMore) {
            FilledTonalButton(
                onClick = {
                    if (loadingMore) return@FilledTonalButton
                    scope.launch {
                        loadingMore = true
                        val nextPage = page + 1
                        fetchAdminGradeReleasesPage(institution.serverUrl, authToken.orEmpty(), query = searchQuery.trim(), page = nextPage, perPage = 25)
                            .onSuccess { paged ->
                                items = (items + paged.items).distinctBy { it.id }
                                page = nextPage
                                hasMore = paged.meta.hasMore
                                totalCount = paged.meta.total
                            }
                            .onFailure { err -> feedback = err.message }
                        loadingMore = false
                    }
                },
                enabled = !loadingMore,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (loadingMore) "Loading more classes…" else "Load more (${totalCount - items.size} remaining)")
            }
        }
    }
}

/**
 * Admin Global Search Sheet backed by `GET /api/v1/admin/search` with instant local fallback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminGlobalSearchSheet(
    data: AdminPortalData,
    serverUrl: String,
    authToken: String?,
    isLive: Boolean,
    cachedDeltaJson: String? = null,
    onOpenRecords: (AdminRecordCategory, String) -> Unit,
    onOpenTab: (PortalTab) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var serverHits by remember { mutableStateOf<List<GlobalSearchHit>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    val localHits = remember(query, data, cachedDeltaJson) {
        val q = query.trim().lowercase()
        if (q.length < 2) return@remember emptyList()
        buildList {
            data.offlineRoster.forEach { st ->
                if (st.fullName.lowercase().contains(q) || st.studentId.lowercase().contains(q) || st.email.lowercase().contains(q)) {
                    add(GlobalSearchHit(st.studentId, st.fullName, "${st.studentId} · ${st.program}", "Student"))
                }
            }
            data.managedUsers.forEach { u ->
                if (u.name.lowercase().contains(q) || u.email.lowercase().contains(q)) {
                    add(GlobalSearchHit(u.id, u.name, "${u.email} · ${u.role}", "User"))
                }
            }
            data.approvals.forEach { ap ->
                if (ap.title.lowercase().contains(q) || ap.studentName.lowercase().contains(q)) {
                    add(GlobalSearchHit(ap.id, ap.title, "${ap.studentName} · ${ap.status.label}", "Approval"))
                }
            }
            data.tickets.forEach { tk ->
                if (tk.subject.lowercase().contains(q) || tk.reporterName.lowercase().contains(q)) {
                    add(GlobalSearchHit(tk.id, tk.subject, "${tk.reporterName} · ${tk.status.label}", "Ticket"))
                }
            }
            data.rooms.forEach { rm ->
                if (rm.name.lowercase().contains(q) || rm.building.lowercase().contains(q)) {
                    add(GlobalSearchHit(rm.id, rm.name, "${rm.building} · cap ${rm.capacity}", "Room"))
                }
            }
            val existingKeys = map { "${it.category}:${it.id}" }.toSet()
            searchLocalAdminDelta(cachedDeltaJson, q).forEach { hit ->
                if ("${hit.category}:${hit.id}" !in existingKeys) add(hit)
            }
        }.take(30)
    }

    LaunchedEffect(query, isLive, serverUrl, authToken) {
        val clean = query.trim()
        if (!isLive || authToken.isNullOrBlank() || clean.length < 2) {
            serverHits = emptyList()
            searching = false
            return@LaunchedEffect
        }
        searching = true
        searchAdminGlobal(serverUrl, authToken, clean)
            .onSuccess { serverHits = it }
            .onFailure { serverHits = emptyList() }
        searching = false
    }

    val hits = if (serverHits.isNotEmpty()) serverHits else localHits

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Search campus records", style = MaterialTheme.typography.headlineSmall)
            KoTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Students, classes, faculty, users, tickets…",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
            )
            if (searching) {
                Text("Searching server…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (query.trim().length < 2) {
                    Text(
                        text = "Type at least 2 characters to search students, classes, faculty, and accounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                } else if (hits.isEmpty() && !searching) {
                    Text("No matching campus records found.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    hits.forEach { hit ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainer,
                            onClick = {
                                val catLower = hit.category.lowercase()
                                when {
                                    "approval" in catLower || "ticket" in catLower -> onOpenTab(PortalTab.AdminApprovals)
                                    "class" in catLower || "section" in catLower -> onOpenRecords(AdminRecordCategory.Classes, query.trim())
                                    "user" in catLower -> onOpenRecords(AdminRecordCategory.Users, query.trim())
                                    "faculty" in catLower -> onOpenRecords(AdminRecordCategory.Faculty, query.trim())
                                    else -> onOpenRecords(AdminRecordCategory.Students, query.trim())
                                }
                                onDismiss()
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(hit.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(8.dp))
                                StatusPill(text = hit.category, tone = StatusTone.Primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Multi-Campus Organization Switcher card (`GET /api/v1/admin/organizations` + `PUT /api/v1/admin/context`).
 */
@Composable
fun AdminOrganizationSwitcherCard(
    institution: InstitutionBrandConfig,
    authToken: String?,
) {
    val colors = MaterialTheme.colorScheme
    val silentRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    if (!isLive) return

    var orgs by remember { mutableStateOf<List<AdminCampusOrganization>>(emptyList()) }
    var switching by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(institution.serverUrl, authToken) {
        fetchAdminOrganizations(institution.serverUrl, authToken.orEmpty())
            .onSuccess { orgs = it }
    }

    if (orgs.size <= 1) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Apartment, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text("Campus Context", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(orgs) { org ->
                    KoMorphChip(
                        label = org.name,
                        selected = org.isCurrent,
                        enabled = !switching,
                        onClick = {
                            if (org.isCurrent) return@KoMorphChip
                            scope.launch {
                                switching = true
                                statusMsg = null
                                switchAdminOrganizationContext(institution.serverUrl, authToken.orEmpty(), org.id)
                                    .onSuccess { msg ->
                                        orgs = orgs.map { it.copy(isCurrent = it.id == org.id) }
                                        statusMsg = msg
                                        silentRefresh()
                                    }
                                    .onFailure { err -> statusMsg = err.message }
                                switching = false
                            }
                        },
                    )
                }
            }
            statusMsg?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = colors.primary) }
        }
    }
}

/**
 * Registrar Credential Requests Queue (`GET/PATCH /api/v1/admin/credential-requests`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCredentialRequestsSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    var filter by remember { mutableStateOf("all") }
    var items by remember { mutableStateOf<List<AdminCredentialRequestItem>>(emptyList()) }
    var loading by remember { mutableStateOf(isLive) }
    var busyId by remember { mutableStateOf<Long?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLive, filter) {
        if (!isLive || authToken.isNullOrBlank()) return@LaunchedEffect
        loading = true
        fetchAdminCredentialRequests(institution.serverUrl, authToken, status = filter)
            .onSuccess { items = it }
            .onFailure { err -> feedback = err.message }
        loading = false
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Badge, contentDescription = null, tint = colors.primary)
                Text("Credential Requests", style = MaterialTheme.typography.headlineSmall)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("all" to "All", "pending" to "Pending", "processing" to "Processing", "ready_for_pickup" to "Ready")) { (key, label) ->
                    KoMorphChip(label = label, selected = filter == key, onClick = { filter = key })
                }
            }
            feedback?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = colors.primary)
            }
            if (loading) {
                KoRecordSkeletonList(count = 3)
            } else if (items.isEmpty()) {
                KoEmptyStateCard(
                    title = "No credential requests",
                    subtitle = "TOR, Diploma, and Good Moral requests will appear here.",
                    icon = Icons.Outlined.Badge,
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items.forEach { req ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.credentialLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                        Text("${req.studentName} (${req.studentId}) · ${req.referenceNumber}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    }
                                    StatusPill(text = req.status.replace('_', ' '), tone = StatusTone.Primary)
                                }
                                if (isLive && !authToken.isNullOrBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("processing" to "Process", "ready_for_pickup" to "Mark Ready", "released" to "Release").forEach { (nextStatus, btnLabel) ->
                                            if (!req.status.equals(nextStatus, ignoreCase = true)) {
                                                FilledTonalButton(
                                                    onClick = {
                                                        scope.launch {
                                                            busyId = req.id
                                                            updateAdminCredentialRequestStatus(institution.serverUrl, authToken, req.id, nextStatus)
                                                                .onSuccess { msg ->
                                                                    feedback = msg
                                                                    items = items.map { if (it.id == req.id) it.copy(status = nextStatus) else it }
                                                                }
                                                                .onFailure { err -> feedback = err.message }
                                                            busyId = null
                                                        }
                                                    },
                                                    enabled = busyId != req.id,
                                                ) {
                                                    Text(btnLabel)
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
    }
}

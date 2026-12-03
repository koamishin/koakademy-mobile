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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Publish
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.AdminDeskHighlight
import com.example.myapplication.portal.AdminGradeReleaseItem
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.askAdminAssistant
import com.example.myapplication.ui.components.KoEmptyStateCard
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.fetchAdminGradeReleases
import com.example.myapplication.ui.publishAdminClassGrades
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TimelineCardShape
import kotlinx.coroutines.launch

/**
 * Pure Material 3 Expressive Mobile Admin AI Assistant:
 * - [SoftStarburstShape] AI spark header
 * - [KoMorphChip] quick-prompt pills
 * - Voice dictation + live campus query
 * - Spring-animated [TimelineCardShape] response card with [SquircleShape] metric chips
 */
@Composable
fun AdminAiAssistantSection(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    initialPrompt: String = "",
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var prompt by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    var thinking by remember { mutableStateOf(false) }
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

    fun submitPrompt(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || thinking) return
        prompt = ""
        thinking = true
        platformActions.performHapticFeedback(HapticPattern.Tick)
        if (isLive) {
            scope.launch {
                askAdminAssistant(institution.serverUrl, authToken.orEmpty(), clean)
                    .onSuccess { reply ->
                        latestReply = reply
                        platformActions.performHapticFeedback(HapticPattern.Success)
                    }
                    .onFailure { err ->
                        latestReply = latestReply.copy(answer = "Could not reach campus AI: ${err.message}")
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
                    Column {
                        Text(
                            text = if (thinking) "Analyzing campus data…" else "KoAkademy Campus AI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isLive) "Live institution telemetry" else "Demo campus snapshot",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        )
                    }
                }

                Text(
                    text = latestReply.answer,
                    style = MaterialTheme.typography.bodyMedium,
                )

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
    var loading by remember(isLive) { mutableStateOf(isLive) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLive, reloadNonce) {
        if (isLive) {
            loading = true
            loadError = null
            fetchAdminGradeReleases(institution.serverUrl, authToken.orEmpty())
                .onSuccess { items = it }
                .onFailure { err -> loadError = err.message ?: "Could not load grade release classes." }
            loading = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
    }
}

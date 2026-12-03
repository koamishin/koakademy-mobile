package com.example.myapplication.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.AdminPushCampaign
import com.example.myapplication.ui.AdminPushOverview
import com.example.myapplication.ui.AdminPushSendPayload
import com.example.myapplication.ui.AdminPushTemplate
import com.example.myapplication.ui.AdminPushTemplateSavePayload
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.createAdminPushTemplate
import com.example.myapplication.ui.deleteAdminPushTemplate
import com.example.myapplication.ui.demoAdminPushOverview
import com.example.myapplication.ui.fetchAdminPushOverview
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sendAdminPushNotification
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.updateAdminPushTemplate
import kotlinx.coroutines.launch

private enum class PushStudioTab(val label: String) {
    Compose("Compose"),
    Templates("Templates"),
    History("History"),
}

private data class PushCategoryOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val defaultUrgent: Boolean,
    val defaultChannel: String,
)

private val PUSH_CATEGORIES = listOf(
    PushCategoryOption("suspension", "Suspension", Icons.Outlined.Thunderstorm, true, "ko_announcements"),
    PushCategoryOption("announcement", "Announcement", Icons.Outlined.Campaign, false, "ko_announcements"),
    PushCategoryOption("event", "Event", Icons.Outlined.Event, false, "ko_announcements"),
    PushCategoryOption("reminder", "Reminder", Icons.Outlined.Schedule, false, "ko_classes"),
    PushCategoryOption("emergency", "Emergency", Icons.Outlined.Shield, true, "ko_announcements"),
    PushCategoryOption("custom", "Custom", Icons.Outlined.AutoAwesome, false, "ko_announcements"),
)

private val PUSH_AUDIENCES = listOf(
    "all" to "All Campus",
    "students" to "Students",
    "faculty" to "Faculty",
    "admins" to "Admins",
)

private fun categoryIconFor(category: String): ImageVector =
    PUSH_CATEGORIES.firstOrNull { it.key == category }?.icon ?: Icons.Outlined.Campaign

private fun categoryLabelFor(category: String): String =
    PUSH_CATEGORIES.firstOrNull { it.key == category }?.label ?: "Announcement"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdminPushStudioSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
    onBroadcastDispatched: (AdminBroadcastItem, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(PushStudioTab.Compose) }
    var overview by remember { mutableStateOf(if (isLive) AdminPushOverview() else demoAdminPushOverview()) }
    var loading by remember { mutableStateOf(isLive) }
    var busy by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    // Composer state
    var category by remember { mutableStateOf("announcement") }
    var audience by remember { mutableStateOf("all") }
    var channel by remember { mutableStateOf("ko_announcements") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var urgent by remember { mutableStateOf(false) }
    var publishAnnouncement by remember { mutableStateOf(true) }
    var selectedTemplateId by remember { mutableStateOf<Long?>(null) }

    // Template editor state (inline within Templates tab)
    var showTemplateEditor by remember { mutableStateOf(false) }
    var editingTemplateId by remember { mutableStateOf<Long?>(null) }
    var tplName by remember { mutableStateOf("") }
    var tplCategory by remember { mutableStateOf("announcement") }
    var tplAudience by remember { mutableStateOf("all") }
    var tplTitle by remember { mutableStateOf("") }
    var tplBody by remember { mutableStateOf("") }
    var tplUrgent by remember { mutableStateOf(false) }

    fun refreshOverview() {
        if (!isLive || authToken.isNullOrBlank()) return
        loading = true
        scope.launch {
            fetchAdminPushOverview(institution.serverUrl, authToken)
                .onSuccess { fetched ->
                    overview = fetched
                    loading = false
                }
                .onFailure { err ->
                    loading = false
                    feedbackBanner = err.message ?: "Could not load push studio data"
                }
        }
    }

    LaunchedEffect(isLive, authToken) {
        if (isLive && !authToken.isNullOrBlank()) {
            refreshOverview()
        }
    }

    fun applyTemplate(tpl: AdminPushTemplate) {
        title = tpl.title
        body = tpl.body
        category = tpl.category
        audience = tpl.defaultAudience
        channel = tpl.channel
        urgent = tpl.isUrgent
        selectedTemplateId = tpl.id
        activeTab = PushStudioTab.Compose
        feedbackBanner = "Loaded template \"${tpl.name}\""
        platformActions.performHapticFeedback(HapticPattern.Tick)
    }

    fun openTemplateEditor(existing: AdminPushTemplate? = null, fromComposer: Boolean = false) {
        if (existing != null) {
            editingTemplateId = existing.id
            tplName = existing.name
            tplCategory = existing.category
            tplAudience = existing.defaultAudience
            tplTitle = existing.title
            tplBody = existing.body
            tplUrgent = existing.isUrgent
        } else if (fromComposer) {
            editingTemplateId = null
            tplName = title.trim().ifBlank { "Custom Push Template" }
            tplCategory = category
            tplAudience = audience
            tplTitle = title.trim()
            tplBody = body.trim()
            tplUrgent = urgent
        } else {
            editingTemplateId = null
            tplName = ""
            tplCategory = "announcement"
            tplAudience = "all"
            tplTitle = ""
            tplBody = ""
            tplUrgent = false
        }
        activeTab = PushStudioTab.Templates
        showTemplateEditor = true
    }

    val selectedStat = overview.audienceStats[audience]
    val totalDevices = overview.audienceStats["all"]?.devices ?: 0

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Push Notification Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (overview.fcmConfigured) colors.primaryContainer else colors.surfaceVariant,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = if (overview.fcmConfigured) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                )
                                Text(
                                    text = if (overview.fcmConfigured) {
                                        "FCM Ready · $totalDevices device${if (totalDevices == 1) "" else "s"}"
                                    } else {
                                        "In-App & Pusher Mode"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (overview.fcmConfigured) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isLive) {
                        IconButton(onClick = { refreshOverview() }, enabled = !loading) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh push studio")
                        }
                    }
                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(42.dp)) {
                        IconButton(
                            onClick = {
                                platformActions.captureVoiceInput(
                                    prompt = "Speak your push notification",
                                    onResult = { spoken ->
                                        body = if (body.isBlank()) spoken else "$body $spoken"
                                        if (title.isBlank()) title = spoken.split(' ').take(5).joinToString(" ")
                                        activeTab = PushStudioTab.Compose
                                        platformActions.performHapticFeedback(HapticPattern.Tick)
                                    },
                                    onError = { msg -> feedbackBanner = msg },
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Dictate alert", tint = colors.onPrimaryContainer)
                        }
                    }
                }
            }

            if (loading || busy) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            feedbackBanner?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            // Segmented Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PushStudioTab.entries.forEach { tab ->
                    val badgeCount = when (tab) {
                        PushStudioTab.Templates -> overview.templates.size
                        PushStudioTab.History -> overview.recentCampaigns.size
                        PushStudioTab.Compose -> null
                    }
                    val label = if (badgeCount != null && badgeCount > 0) "${tab.label} ($badgeCount)" else tab.label
                    KoMorphChip(
                        label = label,
                        selected = activeTab == tab,
                        onClick = {
                            activeTab = tab
                            if (tab != PushStudioTab.Templates) showTemplateEditor = false
                        },
                    )
                }
            }

            when (activeTab) {
                PushStudioTab.Compose -> {
                    // Quick Template Strip
                    if (overview.templates.isNotEmpty()) {
                        Text(
                            text = "Quick Templates",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(overview.templates, key = { it.id }) { tpl ->
                                Surface(
                                    onClick = { applyTemplate(tpl) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selectedTemplateId == tpl.id) colors.primaryContainer else colors.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selectedTemplateId == tpl.id) colors.primary else colors.outlineVariant,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = categoryIconFor(tpl.category),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (tpl.isUrgent) colors.error else colors.primary,
                                        )
                                        Text(
                                            text = tpl.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category chips
                    Text(
                        text = "Alert Type",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PUSH_CATEGORIES, key = { it.key }) { cat ->
                            KoMorphChip(
                                label = cat.label,
                                selected = category == cat.key,
                                onClick = {
                                    category = cat.key
                                    urgent = cat.defaultUrgent
                                    channel = cat.defaultChannel
                                },
                            )
                        }
                    }

                    // Audience chips
                    Text(
                        text = "Audience",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PUSH_AUDIENCES, key = { it.first }) { (key, label) ->
                            val stat = overview.audienceStats[key]
                            val chipLabel = if (stat != null) "$label (${stat.devices})" else label
                            KoMorphChip(
                                label = chipLabel,
                                selected = audience == key,
                                onClick = { audience = key },
                            )
                        }
                    }

                    if (selectedStat != null) {
                        Text(
                            text = "Estimated reach: ${selectedStat.users} users · ${selectedStat.devices} active mobile device${if (selectedStat.devices == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    KoTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Headline",
                        placeholder = "e.g. Class Suspension Advisory",
                        singleLine = true,
                    )

                    KoTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = "Message (or tap Mic to dictate)",
                        placeholder = "Write the full suspension, announcement, event, or reminder details…",
                        singleLine = false,
                        minLines = 3,
                    )

                    // Switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Urgent / High Priority", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Heads-up lock-screen alert styling", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        KoSwitch(checked = urgent, onCheckedChange = { urgent = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Also post to Campus Announcements", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Displays in student & faculty web/mobile feeds", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        KoSwitch(checked = publishAnnouncement, onCheckedChange = { publishAnnouncement = it })
                    }

                    // Live Lock-Screen Preview
                    if (title.isNotBlank() || body.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (urgent) colors.error.copy(alpha = 0.45f) else colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = categoryIconFor(category),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (urgent) colors.error else colors.primary,
                                    )
                                    Text(
                                        text = "${institution.name} · ${categoryLabelFor(category)} · now",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = title.trim().ifBlank { "Notification headline" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = body.trim().ifBlank { "Message preview…" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KoButton(
                            text = "Save Template",
                            onClick = { openTemplateEditor(fromComposer = true) },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Save,
                            enabled = !busy && (title.isNotBlank() || body.isNotBlank()),
                            modifier = Modifier.weight(1f),
                        )
                        KoButton(
                            text = if (busy) "Sending…" else "Send Push",
                            onClick = {
                                val cleanTitle = title.trim()
                                val cleanBody = body.trim()
                                if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
                                    feedbackBanner = "Enter both a headline and message."
                                    return@KoButton
                                }
                                busy = true
                                val payload = AdminPushSendPayload(
                                    title = cleanTitle,
                                    body = cleanBody,
                                    category = category,
                                    audience = audience,
                                    channel = channel,
                                    isUrgent = urgent,
                                    publishAnnouncement = publishAnnouncement,
                                    templateId = selectedTemplateId,
                                )
                                if (isLive && !authToken.isNullOrBlank()) {
                                    scope.launch {
                                        sendAdminPushNotification(institution.serverUrl, authToken, payload)
                                            .onSuccess { res ->
                                                busy = false
                                                platformActions.performHapticFeedback(HapticPattern.Success)
                                                overview = overview.copy(
                                                    recentCampaigns = listOf(res.campaign) + overview.recentCampaigns,
                                                )
                                                onBroadcastDispatched(
                                                    AdminBroadcastItem(
                                                        id = "PUSH-${res.campaign.id}",
                                                        title = res.campaign.title,
                                                        message = res.campaign.body,
                                                        audience = res.campaign.audienceLabel,
                                                        urgent = res.campaign.isUrgent,
                                                        sentAt = "Just now",
                                                    ),
                                                    res.message,
                                                )
                                                title = ""
                                                body = ""
                                                selectedTemplateId = null
                                                onDismiss()
                                            }
                                            .onFailure { err ->
                                                busy = false
                                                feedbackBanner = err.message ?: "Failed to execute push notification"
                                            }
                                    }
                                } else {
                                    busy = false
                                    val audLabel = PUSH_AUDIENCES.firstOrNull { it.first == audience }?.second ?: "All Campus"
                                    val simCampaign = AdminPushCampaign(
                                        id = 200L + overview.recentCampaigns.size,
                                        templateId = selectedTemplateId,
                                        category = category,
                                        title = cleanTitle,
                                        body = cleanBody,
                                        audience = audience,
                                        audienceLabel = audLabel,
                                        isUrgent = urgent,
                                        publishAnnouncement = publishAnnouncement,
                                        targetUsersCount = selectedStat?.users ?: 100,
                                        inAppSentCount = selectedStat?.users ?: 100,
                                        pushDevicesTargeted = selectedStat?.devices ?: 50,
                                        pushSentCount = selectedStat?.devices ?: 50,
                                        status = "sent",
                                        sentAtHuman = "Just now",
                                    )
                                    overview = overview.copy(recentCampaigns = listOf(simCampaign) + overview.recentCampaigns)
                                    platformActions.performHapticFeedback(HapticPattern.Success)
                                    platformActions.sendSampleReminder(
                                        title = "${if (urgent) "[URGENT] " else ""}$cleanTitle",
                                        body = "$audLabel: $cleanBody",
                                        channelId = channel,
                                        onStatus = {},
                                    )
                                    onBroadcastDispatched(
                                        AdminBroadcastItem(
                                            id = "PUSH-${simCampaign.id}",
                                            title = cleanTitle,
                                            message = cleanBody,
                                            audience = audLabel,
                                            urgent = urgent,
                                            sentAt = "Just now",
                                        ),
                                        "Demo push sent to ${simCampaign.inAppSentCount} users (${simCampaign.pushSentCount} devices).",
                                    )
                                    onDismiss()
                                }
                            },
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Send,
                            enabled = !busy && title.isNotBlank() && body.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                PushStudioTab.Templates -> {
                    if (showTemplateEditor) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surfaceContainerHigh,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = if (editingTemplateId != null) "Edit Template" else "New Push Template",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                KoTextField(
                                    value = tplName,
                                    onValueChange = { tplName = it },
                                    label = "Template Name",
                                    placeholder = "e.g. Typhoon Class Suspension",
                                    singleLine = true,
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(PUSH_CATEGORIES, key = { it.key }) { cat ->
                                        KoMorphChip(
                                            label = cat.label,
                                            selected = tplCategory == cat.key,
                                            onClick = { tplCategory = cat.key },
                                        )
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(PUSH_AUDIENCES, key = { it.first }) { (key, label) ->
                                        KoMorphChip(
                                            label = label,
                                            selected = tplAudience == key,
                                            onClick = { tplAudience = key },
                                        )
                                    }
                                }
                                KoTextField(
                                    value = tplTitle,
                                    onValueChange = { tplTitle = it },
                                    label = "Headline",
                                    placeholder = "Notification headline",
                                    singleLine = true,
                                )
                                KoTextField(
                                    value = tplBody,
                                    onValueChange = { tplBody = it },
                                    label = "Message Body",
                                    placeholder = "Reusable message body…",
                                    singleLine = false,
                                    minLines = 3,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Mark urgent by default", style = MaterialTheme.typography.bodyMedium)
                                    KoSwitch(checked = tplUrgent, onCheckedChange = { tplUrgent = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    KoButton(
                                        text = "Cancel",
                                        onClick = { showTemplateEditor = false },
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                        modifier = Modifier.weight(1f),
                                    )
                                    KoButton(
                                        text = if (editingTemplateId != null) "Save" else "Create",
                                        onClick = {
                                            if (tplName.isBlank() || tplTitle.isBlank() || tplBody.isBlank()) {
                                                feedbackBanner = "Fill in template name, headline, and message."
                                                return@KoButton
                                            }
                                            val savePayload = AdminPushTemplateSavePayload(
                                                name = tplName.trim(),
                                                category = tplCategory,
                                                title = tplTitle.trim(),
                                                body = tplBody.trim(),
                                                defaultAudience = tplAudience,
                                                channel = if (tplCategory == "reminder") "ko_classes" else "ko_announcements",
                                                isUrgent = tplUrgent,
                                            )
                                            if (isLive && !authToken.isNullOrBlank()) {
                                                busy = true
                                                scope.launch {
                                                    val targetId = editingTemplateId
                                                    val result = if (targetId != null) {
                                                        updateAdminPushTemplate(institution.serverUrl, authToken, targetId, savePayload)
                                                    } else {
                                                        createAdminPushTemplate(institution.serverUrl, authToken, savePayload)
                                                    }
                                                    result
                                                        .onSuccess { saved ->
                                                            busy = false
                                                            showTemplateEditor = false
                                                            val updatedList = if (targetId != null) {
                                                                overview.templates.map { if (it.id == saved.id) saved else it }
                                                            } else {
                                                                listOf(saved) + overview.templates
                                                            }
                                                            overview = overview.copy(templates = updatedList)
                                                            feedbackBanner = "Saved template \"${saved.name}\"."
                                                        }
                                                        .onFailure { err ->
                                                            busy = false
                                                            feedbackBanner = err.message ?: "Failed to save template"
                                                        }
                                                }
                                            } else {
                                                val targetId = editingTemplateId
                                                val saved = AdminPushTemplate(
                                                    id = targetId ?: ((overview.templates.maxOfOrNull { it.id } ?: 10L) + 1L),
                                                    name = savePayload.name,
                                                    category = savePayload.category,
                                                    title = savePayload.title,
                                                    body = savePayload.body,
                                                    defaultAudience = savePayload.defaultAudience,
                                                    channel = savePayload.channel,
                                                    isUrgent = savePayload.isUrgent,
                                                )
                                                val updatedList = if (targetId != null) {
                                                    overview.templates.map { if (it.id == saved.id) saved else it }
                                                } else {
                                                    listOf(saved) + overview.templates
                                                }
                                                overview = overview.copy(templates = updatedList)
                                                showTemplateEditor = false
                                                feedbackBanner = "Saved template \"${saved.name}\" (demo)."
                                            }
                                        },
                                        variant = KoButtonVariant.Primary,
                                        size = KoButtonSize.Small,
                                        enabled = !busy,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    } else {
                        KoButton(
                            text = "New Push Template",
                            onClick = { openTemplateEditor() },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            leadingIcon = Icons.Outlined.Add,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (overview.templates.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, tint = colors.onSurfaceVariant)
                                Text("No templates yet", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    } else {
                        overview.templates.forEach { tpl ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                            Icon(
                                                imageVector = categoryIconFor(tpl.category),
                                                contentDescription = null,
                                                tint = if (tpl.isUrgent) colors.error else colors.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Column {
                                                Text(tpl.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${categoryLabelFor(tpl.category)} · ${tpl.defaultAudience.replaceFirstChar { it.uppercase() }}${if (tpl.isUrgent) " · Urgent" else ""}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Row {
                                            IconButton(onClick = { openTemplateEditor(existing = tpl) }) {
                                                Icon(Icons.Outlined.Edit, contentDescription = "Edit template", modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (isLive && !authToken.isNullOrBlank()) {
                                                        busy = true
                                                        scope.launch {
                                                            deleteAdminPushTemplate(institution.serverUrl, authToken, tpl.id)
                                                                .onSuccess {
                                                                    busy = false
                                                                    overview = overview.copy(
                                                                        templates = overview.templates.filterNot { it.id == tpl.id },
                                                                    )
                                                                    feedbackBanner = "Deleted \"${tpl.name}\"."
                                                                }
                                                                .onFailure { err ->
                                                                    busy = false
                                                                    feedbackBanner = err.message ?: "Delete failed"
                                                                }
                                                        }
                                                    } else {
                                                        overview = overview.copy(
                                                            templates = overview.templates.filterNot { it.id == tpl.id },
                                                        )
                                                        feedbackBanner = "Deleted \"${tpl.name}\"."
                                                    }
                                                },
                                                enabled = !busy,
                                            ) {
                                                Icon(
                                                    Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Delete template",
                                                    tint = colors.error,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(tpl.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        tpl.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    KoButton(
                                        text = "Use in Composer",
                                        onClick = { applyTemplate(tpl) },
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                        leadingIcon = Icons.Outlined.Send,
                                    )
                                }
                            }
                        }
                    }
                }

                PushStudioTab.History -> {
                    if (overview.recentCampaigns.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, tint = colors.onSurfaceVariant)
                                Text("No push broadcasts executed yet", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    } else {
                        overview.recentCampaigns.forEach { campaign ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(campaign.category),
                                                contentDescription = null,
                                                tint = if (campaign.isUrgent) colors.error else colors.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                campaign.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            campaign.sentAtHuman,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        campaign.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.primary)
                                                Text("${campaign.inAppSentCount} users", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Outlined.Smartphone, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                                                Text("${campaign.pushSentCount}/${campaign.pushDevicesTargeted} FCM", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        KoButton(
                                            text = "Reuse",
                                            onClick = {
                                                title = campaign.title
                                                body = campaign.body
                                                category = campaign.category
                                                audience = campaign.audience
                                                urgent = campaign.isUrgent
                                                publishAnnouncement = campaign.publishAnnouncement
                                                activeTab = PushStudioTab.Compose
                                                feedbackBanner = "Loaded past broadcast into composer."
                                            },
                                            variant = KoButtonVariant.Tonal,
                                            size = KoButtonSize.Small,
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

package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminBroadcastItem
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.AdminPushCampaign
import com.example.myapplication.ui.AdminPushOverview
import com.example.myapplication.ui.AdminPushSendPayload
import com.example.myapplication.ui.AdminPushTemplate
import com.example.myapplication.ui.AdminPushTemplateSavePayload
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoShimmerBox
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.createAdminPushTemplate
import com.example.myapplication.ui.deleteAdminPushTemplate
import com.example.myapplication.ui.demoAdminPushOverview
import com.example.myapplication.ui.fetchAdminPushOverview
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sendAdminPushNotification
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.updateAdminPushTemplate
import kotlinx.coroutines.launch

private enum class PushPageSection(val label: String, val icon: ImageVector) {
    Broadcast("Broadcast", Icons.Outlined.Campaign),
    Templates("Templates", Icons.Outlined.Description),
    History("History", Icons.Outlined.History),
}

internal data class AdminPushCategorySpec(
    val key: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector,
    val defaultUrgent: Boolean,
    val defaultChannel: String,
)

internal val ADMIN_PUSH_CATEGORIES = listOf(
    AdminPushCategorySpec("suspension", "Class Suspension", "Suspension", Icons.Outlined.Thunderstorm, true, "ko_announcements"),
    AdminPushCategorySpec("announcement", "School-Wide Announcement", "Announcement", Icons.Outlined.Campaign, false, "ko_announcements"),
    AdminPushCategorySpec("event", "Campus Event", "Event", Icons.Outlined.Event, false, "ko_announcements"),
    AdminPushCategorySpec("reminder", "Academic Reminder", "Reminder", Icons.Outlined.Schedule, false, "ko_classes"),
    AdminPushCategorySpec("emergency", "Emergency Advisory", "Emergency", Icons.Outlined.Shield, true, "ko_announcements"),
    AdminPushCategorySpec("custom", "Custom Alert", "Custom", Icons.Outlined.AutoAwesome, false, "ko_announcements"),
)

private val ADMIN_PUSH_AUDIENCES = listOf(
    "all" to "All Campus",
    "students" to "Students",
    "faculty" to "Faculty",
    "admins" to "Admins",
)

private fun pushCategorySpec(key: String): AdminPushCategorySpec =
    ADMIN_PUSH_CATEGORIES.firstOrNull { it.key == key } ?: ADMIN_PUSH_CATEGORIES[1]

/**
 * Dedicated full-screen Material 3 Expressive Admin Push Notifications Studio opened from
 * **Admin → Tools → Push Notifications & Broadcasts** (and Pulse quick actions).
 *
 * Allows administrators to:
 * - Execute real-time FCM + In-App + Pusher + Announcement push broadcasts (Suspensions,
 *   School-Wide Announcements, Campus Events, Reminders, Emergency Advisories, Custom).
 * - Pick 1-tap starter or custom templates, or create/edit/delete templates synced with
 *   the KoAkademy Web Admin Panel.
 * - Inspect real delivery history (users reached + FCM mobile device delivery stats) and
 *   reuse any past campaign in one tap.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdminPushNotificationsScreen(
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    initialCategory: String? = null,
    onBack: () -> Unit,
    onBroadcastDispatched: (AdminBroadcastItem, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val heroFg = colors.onHero()
    val platformActions = rememberPlatformActions()
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()

    val initialCatSpec = initialCategory?.let(::pushCategorySpec)
    var activeSection by remember { mutableStateOf(PushPageSection.Broadcast) }
    var overview by remember { mutableStateOf(if (isLive) AdminPushOverview() else demoAdminPushOverview()) }
    var loading by remember { mutableStateOf(isLive) }
    var busy by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    // Broadcast composer state
    var category by remember(initialCategory) { mutableStateOf(initialCatSpec?.key ?: "announcement") }
    var audience by remember { mutableStateOf("all") }
    var channel by remember(initialCategory) { mutableStateOf(initialCatSpec?.defaultChannel ?: "ko_announcements") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var urgent by remember(initialCategory) { mutableStateOf(initialCatSpec?.defaultUrgent ?: false) }
    var publishAnnouncement by remember { mutableStateOf(true) }
    var selectedTemplateId by remember { mutableStateOf<Long?>(null) }

    // Templates search/filter + modal editor
    var templateSearch by remember { mutableStateOf("") }
    var templateCategoryFilter by remember { mutableStateOf("all") }
    var showTemplateSheet by remember { mutableStateOf(false) }
    var editingTemplateId by remember { mutableStateOf<Long?>(null) }
    var tplName by remember { mutableStateOf("") }
    var tplCategory by remember { mutableStateOf("announcement") }
    var tplAudience by remember { mutableStateOf("all") }
    var tplTitle by remember { mutableStateOf("") }
    var tplBody by remember { mutableStateOf("") }
    var tplUrgent by remember { mutableStateOf(false) }

    PlatformBackHandler(enabled = true) {
        if (showTemplateSheet) {
            showTemplateSheet = false
        } else {
            onBack()
        }
    }

    fun showFeedback(message: String, isError: Boolean = false) {
        feedbackBanner = message
        feedbackIsError = isError
    }

    fun refreshOverview() {
        if (!isLive || authToken.isNullOrBlank()) return
        loading = true
        scope.launch {
            fetchAdminPushOverview(institution.serverUrl, authToken)
                .onSuccess { fetched ->
                    overview = fetched
                    loading = false
                    // If user launched directly with a category pill (e.g. Suspension) and hasn't typed yet,
                    // auto-select the matching starter template for instant 1-tap readiness.
                    if (initialCategory != null && title.isBlank() && body.isBlank()) {
                        fetched.templates.firstOrNull { it.category == initialCategory }?.let { tpl ->
                            title = tpl.title
                            body = tpl.body
                            audience = tpl.defaultAudience
                            channel = tpl.channel
                            urgent = tpl.isUrgent
                            selectedTemplateId = tpl.id
                        }
                    }
                }
                .onFailure { err ->
                    loading = false
                    showFeedback(err.message ?: "Could not load Push Studio from server.", isError = true)
                }
        }
    }

    LaunchedEffect(isLive, authToken, initialCategory) {
        if (isLive && !authToken.isNullOrBlank()) {
            refreshOverview()
        } else if (initialCategory != null && title.isBlank() && body.isBlank()) {
            overview.templates.firstOrNull { it.category == initialCategory }?.let { tpl ->
                title = tpl.title
                body = tpl.body
                audience = tpl.defaultAudience
                channel = tpl.channel
                urgent = tpl.isUrgent
                selectedTemplateId = tpl.id
            }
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
        activeSection = PushPageSection.Broadcast
        showFeedback("Loaded template \"${tpl.name}\" into composer.")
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
        showTemplateSheet = true
    }

    fun executeBroadcast() {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            showFeedback("Enter both a notification headline and message body.", isError = true)
            return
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
                        showFeedback(res.message, isError = false)
                        activeSection = PushPageSection.History
                        silentPortalRefresh()
                    }
                    .onFailure { err ->
                        busy = false
                        platformActions.performHapticFeedback(HapticPattern.Error)
                        showFeedback(err.message ?: "Failed to execute push notification.", isError = true)
                    }
            }
        } else {
            busy = false
            val selectedStat = overview.audienceStats[audience]
            val audLabel = ADMIN_PUSH_AUDIENCES.firstOrNull { it.first == audience }?.second ?: "All Campus"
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
            val msg = "Sent to ${simCampaign.inAppSentCount} users (${simCampaign.pushSentCount} mobile devices · preview)."
            onBroadcastDispatched(
                AdminBroadcastItem(
                    id = "PUSH-${simCampaign.id}",
                    title = cleanTitle,
                    message = cleanBody,
                    audience = audLabel,
                    urgent = urgent,
                    sentAt = "Just now",
                ),
                msg,
            )
            title = ""
            body = ""
            selectedTemplateId = null
            showFeedback(msg, isError = false)
            activeSection = PushPageSection.History
        }
    }

    val totalDevices = overview.audienceStats["all"]?.devices ?: 0
    val totalUsers = overview.audienceStats["all"]?.users ?: 0
    val selectedStat = overview.audienceStats[audience]
    val activeCatSpec = pushCategorySpec(category)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Tools")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Push Notification Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (overview.fcmConfigured) {
                                "FCM Live · $totalDevices device${if (totalDevices == 1) "" else "s"} ready"
                            } else {
                                "In-App & Announcements · ${institution.name}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (isLive) {
                        IconButton(onClick = ::refreshOverview, enabled = !loading && !busy) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh push studio")
                        }
                    }
                    IconButton(
                        onClick = {
                            platformActions.captureVoiceInput(
                                prompt = "Speak your push notification",
                                onResult = { spoken ->
                                    body = if (body.isBlank()) spoken else "$body $spoken"
                                    if (title.isBlank()) title = spoken.split(' ').take(5).joinToString(" ")
                                    activeSection = PushPageSection.Broadcast
                                    platformActions.performHapticFeedback(HapticPattern.Tick)
                                },
                                onError = { msg -> showFeedback(msg, isError = true) },
                            )
                        },
                    ) {
                        Icon(Icons.Outlined.Mic, contentDescription = "Dictate notification")
                    }
                },
            )
        },
        bottomBar = {
            if (activeSection == PushPageSection.Broadcast) {
                Surface(
                    color = colors.surfaceContainerLow,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KoButton(
                            text = "Save Template",
                            onClick = { openTemplateEditor(fromComposer = true) },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Save,
                            enabled = !busy && (title.isNotBlank() || body.isNotBlank()),
                            modifier = Modifier.weight(0.9f),
                        )
                        KoButton(
                            text = if (busy) "Sending…" else "Execute Push",
                            onClick = ::executeBroadcast,
                            variant = if (urgent) KoButtonVariant.Danger else KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.AutoMirrored.Outlined.Send,
                            enabled = !busy && title.isNotBlank() && body.isNotBlank(),
                            modifier = Modifier.weight(1.1f),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (loading && overview.templates.isEmpty() && overview.recentCampaigns.isEmpty()) {
                KoShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    shape = RoundedCornerShape(30.dp),
                )
                KoRecordSkeletonList(count = 3)
            } else {
            if (loading || busy) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Expressive Reach Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = Color.Transparent,
                border = colors.heroBorder(),
            ) {
                Box(modifier = Modifier.fillMaxWidth().background(colors.heroGradient())) {
                    HeroOrbits(modifier = Modifier.matchParentSize(), color = heroFg)
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "REALTIME BROADCAST CENTER",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = heroFg.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = if (overview.fcmConfigured) "Firebase Push Active" else "In-App Broadcast Ready",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = heroFg,
                                )
                            }
                            Surface(
                                shape = SquircleShape,
                                color = heroFg.copy(alpha = 0.18f),
                                modifier = Modifier.size(46.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsActive,
                                        contentDescription = null,
                                        tint = heroFg,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PushHeroMetricPill(
                                label = "Mobile FCM",
                                value = "$totalDevices",
                                fg = heroFg,
                                modifier = Modifier.weight(1f),
                            )
                            PushHeroMetricPill(
                                label = "Users",
                                value = "$totalUsers",
                                fg = heroFg,
                                modifier = Modifier.weight(1f),
                            )
                            PushHeroMetricPill(
                                label = "Templates",
                                value = "${overview.templates.size}",
                                fg = heroFg,
                                modifier = Modifier.weight(1f),
                            )
                            PushHeroMetricPill(
                                label = "Sent",
                                value = "${overview.recentCampaigns.size}",
                                fg = heroFg,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Feedback Banner
            AnimatedVisibility(visible = feedbackBanner != null) {
                feedbackBanner?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (feedbackIsError) colors.errorContainer else colors.primaryContainer,
                        contentColor = if (feedbackIsError) colors.onErrorContainer else colors.onPrimaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (feedbackIsError) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(msg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            }
                            IconButton(
                                onClick = { feedbackBanner = null },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Section Switcher (Broadcast / Templates / History)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PushPageSection.entries.forEach { section ->
                    val count = when (section) {
                        PushPageSection.Templates -> overview.templates.size.takeIf { it > 0 }
                        PushPageSection.History -> overview.recentCampaigns.size.takeIf { it > 0 }
                        PushPageSection.Broadcast -> null
                    }
                    KoMorphChip(
                        label = section.label,
                        icon = section.icon,
                        count = count,
                        selected = activeSection == section,
                        onClick = {
                            activeSection = section
                            platformActions.performHapticFeedback(HapticPattern.Tick)
                        },
                    )
                }
            }

            AnimatedContent(
                targetState = activeSection,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "push-studio-section",
            ) { section ->
                when (section) {
                    PushPageSection.Broadcast -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Quick Templates Strip
                        if (overview.templates.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "1-Tap Quick Templates",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Manage all →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { activeSection = PushPageSection.Templates },
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(overview.templates, key = { it.id }) { tpl ->
                                    val spec = pushCategorySpec(tpl.category)
                                    val selected = selectedTemplateId == tpl.id
                                    Surface(
                                        onClick = { applyTemplate(tpl) },
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.7f),
                                        ),
                                        modifier = Modifier.width(210.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = spec.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (tpl.isUrgent) colors.error else colors.primary,
                                                )
                                                Text(
                                                    text = tpl.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Text(
                                                text = tpl.body,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Alert Category
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Alert Category",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ADMIN_PUSH_CATEGORIES, key = { it.key }) { cat ->
                                    KoMorphChip(
                                        label = cat.shortLabel,
                                        icon = cat.icon,
                                        selected = category == cat.key,
                                        onClick = {
                                            category = cat.key
                                            urgent = cat.defaultUrgent
                                            channel = cat.defaultChannel
                                            platformActions.performHapticFeedback(HapticPattern.Tick)
                                        },
                                    )
                                }
                            }
                        }

                        // Target Audience
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Target Audience",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ADMIN_PUSH_AUDIENCES, key = { it.first }) { (key, label) ->
                                    val stat = overview.audienceStats[key]
                                    KoMorphChip(
                                        label = label,
                                        count = stat?.devices,
                                        selected = audience == key,
                                        onClick = {
                                            audience = key
                                            platformActions.performHapticFeedback(HapticPattern.Tick)
                                        },
                                    )
                                }
                            }
                            if (selectedStat != null) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.People,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = colors.primary,
                                        )
                                        Text(
                                            text = "Reaches ${selectedStat.users} ${selectedStat.label.lowercase()} · ${selectedStat.devices} active mobile device${if (selectedStat.devices == 1) "" else "s"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        // Composer Form Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                KoTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = "Notification Headline",
                                    placeholder = "e.g. Class Suspension Advisory",
                                    singleLine = true,
                                )
                                KoTextField(
                                    value = body,
                                    onValueChange = { body = it },
                                    label = "Message Body",
                                    placeholder = "Write full advisory, instructions, venue, or schedule details…",
                                    singleLine = false,
                                    minLines = 4,
                                )
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Urgent / High Priority", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("Heads-up alert styling for suspensions & emergencies", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    }
                                    KoSwitch(checked = urgent, onCheckedChange = { urgent = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Post to School Announcements", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("Also publishes to campus feed & web portal banners", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    }
                                    KoSwitch(checked = publishAnnouncement, onCheckedChange = { publishAnnouncement = it })
                                }
                            }
                        }

                        // Live Lock-Screen Preview
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = colors.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (urgent) colors.error.copy(alpha = 0.45f) else colors.outlineVariant,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = activeCatSpec.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (urgent) colors.error else colors.primary,
                                        )
                                        Text(
                                            text = "${institution.name} · ${activeCatSpec.shortLabel} · now",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    if (urgent) {
                                        Surface(shape = CircleShape, color = colors.error) {
                                            Text(
                                                text = "URGENT",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.onError,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = title.trim().ifBlank { "Notification headline preview" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = body.trim().ifBlank { "Pick a quick template above or type your announcement to preview how students and faculty will see it." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }

                    PushPageSection.Templates -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        KoButton(
                            text = "Create New Template",
                            onClick = { openTemplateEditor() },
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Add,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        KoTextField(
                            value = templateSearch,
                            onValueChange = { templateSearch = it },
                            label = "Search templates",
                            placeholder = "Suspension, event, exam reminder…",
                            singleLine = true,
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                KoMorphChip(
                                    label = "All",
                                    selected = templateCategoryFilter == "all",
                                    onClick = { templateCategoryFilter = "all" },
                                )
                            }
                            items(ADMIN_PUSH_CATEGORIES, key = { it.key }) { cat ->
                                KoMorphChip(
                                    label = cat.shortLabel,
                                    selected = templateCategoryFilter == cat.key,
                                    onClick = { templateCategoryFilter = cat.key },
                                )
                            }
                        }

                        val q = templateSearch.trim().lowercase()
                        val filtered = overview.templates.filter { tpl ->
                            (templateCategoryFilter == "all" || tpl.category == templateCategoryFilter) &&
                                (q.isEmpty() || tpl.name.lowercase().contains(q) || tpl.title.lowercase().contains(q) || tpl.body.lowercase().contains(q))
                        }

                        if (filtered.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.onSurfaceVariant)
                                    Text("No matching templates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Tap Create New Template to add a reusable push preset.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                            }
                        } else {
                            filtered.forEach { tpl ->
                                val spec = pushCategorySpec(tpl.category)
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = colors.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Surface(
                                                    shape = SquircleShape,
                                                    color = if (tpl.isUrgent) colors.errorContainer else colors.primaryContainer,
                                                    modifier = Modifier.size(40.dp),
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = spec.icon,
                                                            contentDescription = null,
                                                            tint = if (tpl.isUrgent) colors.onErrorContainer else colors.onPrimaryContainer,
                                                            modifier = Modifier.size(20.dp),
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Text(tpl.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = "${spec.shortLabel} · ${tpl.defaultAudience.replaceFirstChar { it.uppercase() }}${if (tpl.isUrgent) " · Urgent" else ""}",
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
                                                                        showFeedback("Deleted template \"${tpl.name}\".")
                                                                    }
                                                                    .onFailure { err ->
                                                                        busy = false
                                                                        showFeedback(err.message ?: "Delete failed.", isError = true)
                                                                    }
                                                            }
                                                        } else {
                                                            overview = overview.copy(
                                                                templates = overview.templates.filterNot { it.id == tpl.id },
                                                            )
                                                            showFeedback("Deleted template \"${tpl.name}\".")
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

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = colors.surfaceContainerHigh,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(tpl.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    tpl.body,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }

                                        KoButton(
                                            text = "Use in Broadcast",
                                            onClick = { applyTemplate(tpl) },
                                            variant = KoButtonVariant.Tonal,
                                            size = KoButtonSize.Small,
                                            leadingIcon = Icons.AutoMirrored.Outlined.Send,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }

                    PushPageSection.History -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (overview.recentCampaigns.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = colors.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.History, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(32.dp))
                                    Text("No push broadcasts executed yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Broadcasts you send from Mobile or the Web Admin Panel appear here with live reach stats.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                            }
                        } else {
                            overview.recentCampaigns.forEach { campaign ->
                                val spec = pushCategorySpec(campaign.category)
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = colors.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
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
                                                Icon(
                                                    imageVector = spec.icon,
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
                                        )
                                        Text(
                                            text = "${campaign.audienceLabel} · By ${campaign.sentByName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp), tint = colors.primary)
                                                    Text("${campaign.inAppSentCount} users", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Outlined.Smartphone, contentDescription = null, modifier = Modifier.size(15.dp), tint = colors.onSurfaceVariant)
                                                    Text("${campaign.pushSentCount}/${campaign.pushDevicesTargeted} FCM", style = MaterialTheme.typography.labelMedium)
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
                                                    activeSection = PushPageSection.Broadcast
                                                    showFeedback("Loaded past campaign into Broadcast composer.")
                                                },
                                                variant = KoButtonVariant.Tonal,
                                                size = KoButtonSize.Small,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
            }
        }
    }

    // Create / Edit Template Bottom Sheet
    if (showTemplateSheet) {
        KoBottomSheet(onDismissRequest = { showTemplateSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (editingTemplateId != null) "Edit Push Template" else "New Push Template",
                    style = MaterialTheme.typography.titleLarge,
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
                    items(ADMIN_PUSH_CATEGORIES, key = { it.key }) { cat ->
                        KoMorphChip(
                            label = cat.shortLabel,
                            icon = cat.icon,
                            selected = tplCategory == cat.key,
                            onClick = { tplCategory = cat.key },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ADMIN_PUSH_AUDIENCES, key = { it.first }) { (key, label) ->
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
                    placeholder = "Reusable message copy…",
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KoButton(
                        text = "Cancel",
                        onClick = { showTemplateSheet = false },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = if (editingTemplateId != null) "Save Changes" else "Create Template",
                        onClick = {
                            if (tplName.isBlank() || tplTitle.isBlank() || tplBody.isBlank()) {
                                showFeedback("Fill in template name, headline, and message.", isError = true)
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
                                            showTemplateSheet = false
                                            val updatedList = if (targetId != null) {
                                                overview.templates.map { if (it.id == saved.id) saved else it }
                                            } else {
                                                listOf(saved) + overview.templates
                                            }
                                            overview = overview.copy(templates = updatedList)
                                            showFeedback("Saved template \"${saved.name}\".")
                                        }
                                        .onFailure { err ->
                                            busy = false
                                            showFeedback(err.message ?: "Failed to save template.", isError = true)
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
                                showTemplateSheet = false
                                showFeedback("Saved template \"${saved.name}\" (preview).")
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PushHeroMetricPill(
    label: String,
    value: String,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = fg.copy(alpha = 0.14f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = fg,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

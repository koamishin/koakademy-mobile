package com.example.myapplication.ui.portal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MergeType
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.portal.AdminAiReply
import com.example.myapplication.portal.KoAiAgentOption
import com.example.myapplication.portal.ParsedReceiptMetadata
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.ReceiptMetadataParser
import com.example.myapplication.portal.StudentClassPost
import com.example.myapplication.portal.StudentClassSummary
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.AdminDeskDetailSnapshot
import com.example.myapplication.ui.AdminDeskKpiItem
import com.example.myapplication.ui.AdminDeskOptionItem
import com.example.myapplication.ui.AdminDeskQueueItem
import com.example.myapplication.ui.AdminDuplicateCluster
import com.example.myapplication.ui.AdminDuplicateStudentRecord
import com.example.myapplication.ui.AdminEnrollmentPipelineItem
import com.example.myapplication.ui.AdminExportJobItem
import com.example.myapplication.ui.AdminLoadChangeItem
import com.example.myapplication.ui.AdminWaitlistEntryItem
import com.example.myapplication.ui.AdminWaitlistSnapshot
import com.example.myapplication.ui.CreatedGuardianLink
import com.example.myapplication.ui.GuardianLinkSummary
import com.example.myapplication.ui.GuardianReadOnlySnapshot
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoJson
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.StudentLoadChangePreview
import com.example.myapplication.ui.StudentLoadChangeWorkspace
import com.example.myapplication.ui.autoAssignAdminWaitlists
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.createStudentGuardianLink
import com.example.myapplication.ui.decideAdminLoadChange
import com.example.myapplication.ui.fetchAdminDeskDetail
import com.example.myapplication.ui.fetchAdminDesks
import com.example.myapplication.ui.fetchAdminDuplicateStudents
import com.example.myapplication.ui.fetchAdminEnrollments
import com.example.myapplication.ui.fetchAdminExportJobs
import com.example.myapplication.ui.fetchAdminLoadChanges
import com.example.myapplication.ui.fetchAdminWaitlists
import com.example.myapplication.ui.fetchAiCopilotAgents
import com.example.myapplication.ui.fetchGuardianReadOnlySummary
import com.example.myapplication.ui.fetchStudentClassWorkspace
import com.example.myapplication.ui.fetchStudentClassesOverview
import com.example.myapplication.ui.fetchStudentGuardianLinks
import com.example.myapplication.ui.fetchStudentLoadChangesAndWaitlists
import com.example.myapplication.ui.mergeAdminDuplicateStudents
import com.example.myapplication.ui.mutateAdminExportJob
import com.example.myapplication.ui.parseKoJson
import com.example.myapplication.ui.previewStudentLoadChange
import com.example.myapplication.ui.promoteAdminWaitlist
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.revokeStudentGuardianLink
import com.example.myapplication.ui.sendAiCopilotMessage
import com.example.myapplication.ui.submitStudentAssignment
import com.example.myapplication.ui.submitStudentLoadChange
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.toJsonText
import com.example.myapplication.ui.transitionAdminEnrollment
import kotlinx.coroutines.launch

// ── Adaptive Tablet Two-Pane Helper ──────────────────────────────────────────

/**
 * Renders [master] and [detail] side-by-side on tablet/desktop viewports (`maxWidth >= breakpoint`),
 * while preserving the single-pane mobile flow on phones.
 */
@Composable
fun KoAdaptiveTwoPane(
    modifier: Modifier = Modifier,
    breakpoint: Dp = 840.dp,
    masterWeight: Float = 0.44f,
    master: @Composable () -> Unit,
    detail: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= breakpoint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.weight(masterWeight)) { master() }
                Box(modifier = Modifier.weight(1f - masterWeight)) { detail() }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                master()
                detail()
            }
        }
    }
}

// ── Material 3 Expressive Sheet Building Blocks ──────────────────────────────

@Composable
private fun ExpressiveSheetHeroBanner(
    eyebrow: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconShape: Shape,
    tone: BentoTone = BentoTone.Cobalt,
    badgeText: String? = null,
    badgeTone: StatusTone = StatusTone.Primary,
) {
    val colors = MaterialTheme.colorScheme
    val (medallionBg, medallionFg) = when (tone) {
        BentoTone.Mint -> colors.tertiary to colors.onTertiary
        BentoTone.Lavender, BentoTone.Coral -> colors.secondary to colors.onSecondary
        BentoTone.Hero -> colors.onPrimary.copy(alpha = 0.16f) to colors.onPrimary
        else -> colors.primary to colors.onPrimary
    }
    val subColor = when (tone) {
        BentoTone.Hero -> colors.onPrimary.copy(alpha = 0.85f)
        BentoTone.Mint -> colors.onTertiaryContainer.copy(alpha = 0.82f)
        BentoTone.Lavender, BentoTone.Coral -> colors.onSecondaryContainer.copy(alpha = 0.82f)
        BentoTone.Cobalt -> colors.onPrimaryContainer.copy(alpha = 0.82f)
        else -> colors.onSurfaceVariant
    }

    KoBentoTile(
        tone = tone,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(iconShape)
                        .background(medallionBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = medallionFg,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subColor,
            )
            if (!badgeText.isNullOrBlank()) {
                val badgeTextColor = when (badgeTone) {
                    StatusTone.Success -> colors.tertiary
                    StatusTone.Warning -> colors.secondary
                    StatusTone.Error -> colors.error
                    else -> colors.primary
                }
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerLowest,
                    contentColor = badgeTextColor,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSectionEyebrow(
    text: String,
    trailing: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
        )
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExpressiveInfoBanner(
    text: String,
    isError: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isError) colors.errorContainer else colors.secondaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = if (isError) colors.onErrorContainer else colors.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun ExpressivePreviewStrip(message: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatusPill(text = "Preview", tone = StatusTone.Primary)
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExpressiveElevatedCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape: Shape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth(),
            content = content,
        )
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth(),
            content = content,
        )
    }
}

// ── Android Share-Target Payload & Submission Sheet ──────────────────────────

data class IncomingSharePayload(
    val sharedText: String = "",
    val files: List<PickedMediaFile> = emptyList(),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun IncomingShareSubmissionSheet(
    payload: IncomingSharePayload,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var classes by remember { mutableStateOf<List<StudentClassSummary>>(emptyList()) }
    var selectedClass by remember { mutableStateOf<StudentClassSummary?>(null) }
    var openPosts by remember { mutableStateOf<List<StudentClassPost>>(emptyList()) }
    var selectedPost by remember { mutableStateOf<StudentClassPost?>(null) }
    var note by remember(payload.sharedText) { mutableStateOf(payload.sharedText) }
    var loading by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLive) {
        if (!isLive) return@LaunchedEffect
        loading = true
        when (val res = fetchStudentClassesOverview(institution.serverUrl, authToken)) {
            is KoApiResult.Success -> {
                classes = res.value.classes
                selectedClass = classes.firstOrNull()
            }
            is KoApiResult.Failure -> feedback = res.message
        }
        loading = false
    }

    LaunchedEffect(selectedClass?.id, isLive) {
        val cls = selectedClass ?: return@LaunchedEffect
        if (!isLive) return@LaunchedEffect
        loading = true
        openPosts = emptyList()
        selectedPost = null
        when (val res = fetchStudentClassWorkspace(institution.serverUrl, authToken, cls.id)) {
            is KoApiResult.Success -> {
                openPosts = res.value.posts.filter { it.type.isSubmittable && !it.isSubmissionBlockedByDeadline }
                selectedPost = openPosts.firstOrNull()
            }
            is KoApiResult.Failure -> feedback = res.message
        }
        loading = false
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Android Share Target",
                title = "Turn In Shared Work",
                subtitle = "Attach files shared from Drive, Docs, or Gallery straight to an open class assignment.",
                icon = Icons.Outlined.Share,
                iconShape = MaterialShapes.Cookie7Sided.toShape(),
                tone = BentoTone.Cobalt,
                badgeText = if (payload.files.isNotEmpty()) "${payload.files.size} file${if (payload.files.size == 1) "" else "s"}" else "Link / Note",
            )

            if (payload.files.isNotEmpty()) {
                KoBentoTile(tone = BentoTone.Mint, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${payload.files.size} file${if (payload.files.size == 1) "" else "s"} staged for upload",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        payload.files.forEach { file ->
                            Text(
                                "• ${file.fileName} (${file.mimeType})",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (!isLive) {
                ExpressivePreviewStrip("Sign in to a live student account to turn in shared files directly to a class assignment.")
            } else {
                if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                if (classes.isNotEmpty()) {
                    ExpressiveSectionEyebrow("1. Choose Class")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        classes.forEach { cls ->
                            KoMorphChip(
                                label = cls.subjectCode,
                                icon = Icons.Outlined.School,
                                selected = selectedClass?.id == cls.id,
                                onClick = { selectedClass = cls },
                            )
                        }
                    }
                }
                if (openPosts.isNotEmpty()) {
                    ExpressiveSectionEyebrow("2. Choose Open Assignment")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        openPosts.take(8).forEach { post ->
                            val picked = selectedPost?.id == post.id
                            ExpressiveElevatedCard(
                                onClick = { selectedPost = post },
                                containerColor = if (picked) colors.primaryContainer else colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            post.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (picked) colors.onPrimaryContainer else colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        post.dueDate?.let {
                                            Text(
                                                "Due $it",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (picked) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(
                                        text = if (picked) "Selected" else post.plainStatusLabel,
                                        tone = if (picked) StatusTone.Primary else StatusTone.Neutral,
                                    )
                                }
                            }
                        }
                    }
                } else if (!loading && selectedClass != null) {
                    ExpressiveInfoBanner("No open assignments found in ${selectedClass?.subjectCode}.")
                }

                KoTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Submission note (optional)",
                    placeholder = "Add a note or pasted link…",
                    minLines = 2,
                    maxLines = 4,
                )

                feedback?.let { ExpressiveInfoBanner(it) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KoButton(
                        text = "Close",
                        onClick = onDismiss,
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Turn In Now",
                        loadingText = "Submitting…",
                        loading = submitting,
                        enabled = !submitting && selectedClass != null && selectedPost != null && (payload.files.isNotEmpty() || note.isNotBlank()),
                        leadingIcon = Icons.Outlined.CheckCircle,
                        onClick = {
                            val cls = selectedClass ?: return@KoButton
                            val post = selectedPost ?: return@KoButton
                            submitting = true
                            scope.launch {
                                when (val res = submitStudentAssignment(institution.serverUrl, authToken, cls.id, post.id, note.ifBlank { null }, payload.files)) {
                                    is KoApiResult.Success -> {
                                        feedback = "Turned in to ${cls.subjectCode} · ${post.title}."
                                        submitting = false
                                    }
                                    is KoApiResult.Failure -> {
                                        feedback = res.message
                                        submitting = false
                                    }
                                }
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        modifier = Modifier.weight(1.4f),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Offline Submission Drafts & Pinned Attachments Store ─────────────────────

object SubmissionDraftStore {
    private fun readMap(raw: String?): MutableMap<String, String> {
        val obj = raw?.takeIf { it.isNotBlank() }?.let { parseKoJson(it) as? KoJson.Obj } ?: return linkedMapOf()
        return linkedMapOf<String, String>().apply {
            obj.fields.forEach { (k, v) ->
                (v as? KoJson.Str)?.value?.let { put(k, it) }
            }
        }
    }

    private fun writeMap(map: Map<String, String>): String =
        KoJson.Obj(map.entries.associate { it.key to KoJson.Str(it.value) }).toJsonText()

    fun getDraft(preferences: AppPreferences?, classId: Long, postId: Long): String {
        if (preferences == null) return ""
        return readMap(preferences.submissionDraftsJson)["$classId:$postId"].orEmpty()
    }

    fun saveDraft(preferences: AppPreferences?, classId: Long, postId: Long, text: String) {
        if (preferences == null) return
        val map = readMap(preferences.submissionDraftsJson)
        val key = "$classId:$postId"
        if (text.isBlank()) map.remove(key) else map[key] = text
        preferences.submissionDraftsJson = if (map.isEmpty()) null else writeMap(map)
    }

    fun clearDraft(preferences: AppPreferences?, classId: Long, postId: Long) {
        saveDraft(preferences, classId, postId, "")
    }

    fun getPinnedUrls(preferences: AppPreferences?): Set<String> {
        if (preferences == null) return emptySet()
        val arr = preferences.pinnedAttachmentsJson?.takeIf { it.isNotBlank() }?.let { parseKoJson(it) as? KoJson.Arr }
            ?: return emptySet()
        return arr.items.mapNotNull { (it as? KoJson.Str)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }.toSet()
    }

    fun togglePinned(preferences: AppPreferences?, url: String): Boolean {
        if (preferences == null || url.isBlank()) return false
        val current = getPinnedUrls(preferences).toMutableSet()
        val nowPinned = if (url in current) {
            current.remove(url)
            false
        } else {
            current.add(url)
            true
        }
        preferences.pinnedAttachmentsJson = if (current.isEmpty()) {
            null
        } else {
            KoJson.Arr(current.take(50).map { KoJson.Str(it) }).toJsonText()
        }
        return nowPinned
    }
}

// ── Payment Receipt OCR / Text Auto-Fill Bar ─────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReceiptQuickPrefillBar(
    onApply: (ParsedReceiptMetadata) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    var rawText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    KoBentoTile(
        modifier = modifier.fillMaxWidth(),
        tone = BentoTone.Mint,
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MaterialShapes.Cookie7Sided.toShape())
                        .background(colors.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.DocumentScanner,
                        contentDescription = null,
                        tint = colors.onTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Receipt Smart Auto-Fill",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "GCash · Maya · InstaPay · Bank SMS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                    )
                }
                KoButton(
                    text = if (expanded) "Hide" else "Paste",
                    onClick = { expanded = !expanded },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                )
            }
            if (expanded) {
                KoTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = "Paste SMS/email receipt e.g. GCash Ref No. 9012 456 789012 PHP 5,250.00 on 2026-12-10",
                    minLines = 2,
                    maxLines = 4,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    status?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = colors.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    } ?: Spacer(Modifier.weight(1f))
                    KoButton(
                        text = "Extract & Fill",
                        enabled = rawText.isNotBlank(),
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Small,
                        onClick = {
                            val parsed = ReceiptMetadataParser.parse(rawText)
                            if (parsed.hasAnyField) {
                                onApply(parsed)
                                status = buildString {
                                    append("Extracted:")
                                    parsed.referenceNumber?.let { append(" Ref $it") }
                                    parsed.amount?.let { append(" · ₱$it") }
                                    parsed.channel?.let { append(" · $it") }
                                    parsed.paymentDate?.let { append(" · $it") }
                                }
                            } else {
                                status = "No reference number or peso amount found in pasted text."
                            }
                        },
                    )
                }
            }
        }
    }
}

// ── Reusable Role-Gated AI Copilot Sheet (Faculty + Student + Admin) ─────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun RoleAiCopilotSheet(
    role: PortalRole,
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var agents by remember(isLive) { mutableStateOf<List<KoAiAgentOption>>(emptyList()) }
    var selectedAgentKey by remember {
        mutableStateOf(
            when (role) {
                PortalRole.Faculty -> "faculty_copilot"
                PortalRole.Student -> "student_advisor"
                PortalRole.Admin -> "admin_executive"
            },
        )
    }
    var conversationId by remember { mutableStateOf<String?>(null) }
    var prompt by remember { mutableStateOf("") }
    var thinking by remember { mutableStateOf(false) }
    var reply by remember {
        mutableStateOf(
            AdminAiReply(
                answer = when (role) {
                    PortalRole.Faculty -> "Ask your Teaching Copilot about at-risk students, attendance trends, ungraded submissions, or rubric ideas."
                    PortalRole.Student -> "Ask your Academic Advisor about upcoming deadlines, GWA standing, schedule, or your Statement of Account."
                    PortalRole.Admin -> "Ask the Executive Copilot about campus KPIs, pending holds, or enrollment health."
                },
                suggestions = when (role) {
                    PortalRole.Faculty -> listOf("Who is at risk across my classes?", "Summarize attendance for my sections", "Draft an assignment rubric")
                    PortalRole.Student -> listOf("What assignments are due soon?", "Explain my Statement of Account", "Review my academic progress")
                    PortalRole.Admin -> listOf("Summarize today's campus pulse", "Check pending enrollments & holds")
                },
            ),
        )
    }

    LaunchedEffect(isLive) {
        if (!isLive) return@LaunchedEffect
        fetchAiCopilotAgents(institution.serverUrl, authToken).onSuccess { list ->
            if (list.isNotEmpty()) {
                agents = list
                if (list.none { it.key == selectedAgentKey }) {
                    selectedAgentKey = list.first().key
                }
            }
        }
    }

    fun submit(messageText: String? = null, decisions: Map<String, String> = emptyMap()) {
        if (thinking) return
        val q = (messageText ?: prompt).trim()
        if (q.isEmpty() && decisions.isEmpty()) return
        if (!isLive) {
            reply = AdminAiReply(
                answer = "Connect to a live KoAkademy server to run role-gated AI Copilot agents and live database tools.",
                suggestions = reply.suggestions,
            )
            return
        }
        thinking = true
        scope.launch {
            val res = sendAiCopilotMessage(
                serverUrl = institution.serverUrl,
                token = authToken,
                agentKey = selectedAgentKey,
                message = q.takeIf { it.isNotEmpty() },
                conversationId = conversationId,
                decisions = decisions,
            )
            res.onSuccess { r ->
                reply = r
                if (!r.conversationId.isNullOrBlank()) conversationId = r.conversationId
                if (decisions.isEmpty()) prompt = ""
            }.onFailure { err ->
                reply = reply.copy(answer = err.message ?: "AI Copilot is currently unavailable.")
            }
            thinking = false
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = when (role) {
                    PortalRole.Faculty -> "Faculty AI Workspace"
                    PortalRole.Student -> "Personal Academic AI"
                    PortalRole.Admin -> "Campus Operations AI"
                },
                title = when (role) {
                    PortalRole.Faculty -> "Teaching Copilot"
                    PortalRole.Student -> "Academic Advisor"
                    PortalRole.Admin -> "Executive Copilot"
                },
                subtitle = "Role-gated campus intelligence with live tools and explicit approval cards before any write action.",
                icon = Icons.Outlined.AutoAwesome,
                iconShape = MaterialShapes.Cookie7Sided.toShape(),
                tone = BentoTone.Cobalt,
                badgeText = if (isLive) "Live AI" else "Preview",
                badgeTone = if (isLive) StatusTone.Success else StatusTone.Primary,
            )

            if (agents.size > 1) {
                ExpressiveSectionEyebrow("Active Agent")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    agents.forEach { agent ->
                        KoMorphChip(
                            label = agent.label,
                            icon = Icons.Outlined.AutoAwesome,
                            selected = selectedAgentKey == agent.key,
                            onClick = {
                                selectedAgentKey = agent.key
                                conversationId = null
                            },
                        )
                    }
                }
            }

            ExpressiveElevatedCard(
                containerColor = colors.surfaceContainerLowest,
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = if (thinking) "Thinking…" else "Copilot Response",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                            )
                        }
                        if (conversationId != null) {
                            StatusPill(text = "Thread active", tone = StatusTone.Success)
                        }
                    }

                    if (thinking) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())

                    Text(
                        reply.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )

                    if (reply.toolCalls.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            reply.toolCalls.forEach { tc ->
                                StatusPill(
                                    text = tc.name.replace('_', ' '),
                                    tone = if (tc.successful) StatusTone.Primary else StatusTone.Warning,
                                )
                            }
                        }
                    }

                    reply.pendingApprovals.forEach { appr ->
                        KoBentoTile(
                            tone = BentoTone.Mint,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "Approval Required",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    StatusPill(text = appr.tool.replace('_', ' '), tone = StatusTone.Warning)
                                }
                                Text(appr.reason, style = MaterialTheme.typography.bodySmall)
                                if (appr.argumentsSummary.isNotBlank()) {
                                    Text(
                                        appr.argumentsSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    KoButton(
                                        text = "Approve",
                                        enabled = !thinking,
                                        variant = KoButtonVariant.Primary,
                                        size = KoButtonSize.Small,
                                        onClick = { submit(decisions = mapOf(appr.approvalId to "approve")) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    KoButton(
                                        text = "Reject",
                                        enabled = !thinking,
                                        variant = KoButtonVariant.Subtle,
                                        size = KoButtonSize.Small,
                                        onClick = { submit(decisions = mapOf(appr.approvalId to "reject")) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val suggestions = agents.firstOrNull { it.key == selectedAgentKey }?.suggestions?.ifEmpty { reply.suggestions } ?: reply.suggestions
            if (suggestions.isNotEmpty()) {
                ExpressiveSectionEyebrow("Quick Prompts")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.take(4).forEach { s ->
                        KoMorphChip(
                            label = s,
                            icon = Icons.Outlined.AutoAwesome,
                            selected = false,
                            onClick = { submit(messageText = s) },
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = "Ask your AI Copilot…",
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        onClick = { submit() },
                        enabled = !thinking && prompt.isNotBlank(),
                        shape = CircleShape,
                        color = if (!thinking && prompt.isNotBlank()) colors.primary else colors.surfaceContainerHighest,
                        contentColor = if (!thinking && prompt.isNotBlank()) colors.onPrimary else colors.onSurfaceVariant,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Outlined.Send,
                                contentDescription = "Send prompt",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Admin Role-Specific Desks Sheet ──────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun AdminRoleDesksSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val previewDesks = remember {
        listOf(
            AdminDeskOptionItem(id = "executive", title = "Executive", description = "Campus-wide enrollment, tuition collection & risk pulse"),
            AdminDeskOptionItem(id = "registrar", title = "Registrar", description = "Enrollment clearances, credential requests & section seats"),
            AdminDeskOptionItem(id = "finance", title = "Finance", description = "Tuition ledger, installment health & payment verification"),
        )
    }
    val previewDetails = remember {
        mapOf(
            "executive" to AdminDeskDetailSnapshot(
                id = "executive",
                title = "Executive Desk",
                description = "Live institutional pulse across enrollment, tuition collection, and daily operations.",
                periodLabel = "1st Semester · A.Y. 2026–2027",
                kpis = listOf(
                    AdminDeskKpiItem("Enrolled", "2,480", "+6.4% vs last term"),
                    AdminDeskKpiItem("Collected", "87%", "₱41.98M posted"),
                    AdminDeskKpiItem("Pending Holds", "14", "Down 3 today"),
                    AdminDeskKpiItem("Active Sections", "118", "96% staffed"),
                ),
                queues = listOf(
                    AdminDeskQueueItem("Pending Enrollments", 12, "Ready for registrar verification"),
                    AdminDeskQueueItem("Tuition Update Requests", 6, "Receipts waiting for bursar match"),
                    AdminDeskQueueItem("Credential Requests", 9, "TOR & Good Moral certifications"),
                ),
            ),
            "registrar" to AdminDeskDetailSnapshot(
                id = "registrar",
                title = "Registrar Desk",
                description = "Enrollment pipeline, waitlist seat promotions, and student credential fulfillment.",
                periodLabel = "1st Semester · A.Y. 2026–2027",
                kpis = listOf(
                    AdminDeskKpiItem("Applicants", "68", "18 verified today"),
                    AdminDeskKpiItem("Waitlisted", "24", "7 seats open"),
                    AdminDeskKpiItem("Load Changes", "11", "4 swaps pending"),
                    AdminDeskKpiItem("TOR / Certs", "9", "Avg 1.4d turnaround"),
                ),
                queues = listOf(
                    AdminDeskQueueItem("Waitlist Promotions", 7, "Open seats ready for auto-assign"),
                    AdminDeskQueueItem("Add / Drop / Swap", 11, "Pending adviser & registrar sign-off"),
                ),
            ),
            "finance" to AdminDeskDetailSnapshot(
                id = "finance",
                title = "Finance & Bursar Desk",
                description = "Semester tuition receivables, installment milestones, and receipt verification.",
                periodLabel = "1st Semester · A.Y. 2026–2027",
                kpis = listOf(
                    AdminDeskKpiItem("Assessed", "₱48.25M", "2,480 accounts"),
                    AdminDeskKpiItem("Collected", "₱41.98M", "87% collection rate"),
                    AdminDeskKpiItem("Outstanding", "₱6.27M", "248 due soon"),
                    AdminDeskKpiItem("Open Requests", "6", "GCash / bank slips"),
                ),
                queues = listOf(
                    AdminDeskQueueItem("Payment Receipt Checks", 6, "Smart-parsed references waiting review"),
                    AdminDeskQueueItem("Finance Holds", 9, "Eligible for clearance after posting"),
                ),
            ),
        )
    }

    var desks by remember(isLive) { mutableStateOf(if (isLive) emptyList() else previewDesks) }
    var selectedDeskId by remember(isLive) { mutableStateOf<String?>(if (isLive) null else "executive") }
    var detail by remember(isLive) { mutableStateOf<AdminDeskDetailSnapshot?>(if (isLive) null else previewDetails["executive"]) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLive) {
        if (!isLive) return@LaunchedEffect
        loading = true
        fetchAdminDesks(institution.serverUrl, authToken).onSuccess { (defId, list) ->
            desks = list
            selectedDeskId = defId ?: list.firstOrNull()?.id
        }.onFailure { error = it.message }
        loading = false
    }

    LaunchedEffect(selectedDeskId, isLive) {
        val id = selectedDeskId ?: return@LaunchedEffect
        if (!isLive) {
            detail = previewDetails[id] ?: previewDetails["executive"]
            return@LaunchedEffect
        }
        loading = true
        error = null
        fetchAdminDeskDetail(institution.serverUrl, authToken, id)
            .onSuccess { detail = it }
            .onFailure { error = it.message }
        loading = false
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Role-Scoped Operations",
                title = detail?.title?.ifBlank { "Operations Desks" } ?: "Operations Desks",
                subtitle = detail?.description?.ifBlank { null }
                    ?: "Switch between Executive, Registrar, Finance, Academic, and IT desks tailored to your permissions.",
                icon = Icons.Outlined.DashboardCustomize,
                iconShape = MaterialShapes.Cookie7Sided.toShape(),
                tone = BentoTone.Cobalt,
                badgeText = detail?.periodLabel?.takeIf { it.isNotBlank() } ?: if (isLive) "Live" else "Preview",
            )

            if (!isLive) {
                ExpressivePreviewStrip("Previewing sample role desks. Connect a live campus server for real-time KPIs.")
            }

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())

            if (desks.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    desks.forEach { d ->
                        KoMorphChip(
                            label = d.title,
                            selected = selectedDeskId == d.id,
                            onClick = { selectedDeskId = d.id },
                        )
                    }
                }
            }

            error?.let { ExpressiveInfoBanner(it, isError = true) }

            detail?.let { snap ->
                if (snap.kpis.isNotEmpty()) {
                    ExpressiveSectionEyebrow("Key Metrics", trailing = "${snap.kpis.size} tracked")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        snap.kpis.take(8).chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEachIndexed { colIdx, kpi ->
                                    val tone = when ((rowIdx * 2 + colIdx) % 4) {
                                        0 -> BentoTone.Cobalt
                                        1 -> BentoTone.Mint
                                        2 -> BentoTone.Lavender
                                        else -> BentoTone.Canvas
                                    }
                                    KoBentoTile(
                                        tone = tone,
                                        shape = RoundedCornerShape(22.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                kpi.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                kpi.value,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (kpi.trend.isNotBlank()) {
                                                Text(
                                                    kpi.trend,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (snap.queues.isNotEmpty()) {
                    ExpressiveSectionEyebrow("Action Queues")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        snap.queues.take(10).forEach { q ->
                            ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(q.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        if (q.description.isNotBlank()) {
                                            Text(q.description, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                        }
                                    }
                                    StatusPill(
                                        text = q.count.toString(),
                                        tone = if (q.count > 0) StatusTone.Warning else StatusTone.Success,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Admin Enrollment Pipeline, Waitlists & Load Changes Sheet ────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun AdminEnrollmentPipelineSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val previewEnrollments = remember {
        listOf(
            AdminEnrollmentPipelineItem(
                id = 101L,
                studentName = "Andrea Santos",
                studentNumber = "2024-00123",
                program = "BSCS · 2nd Year",
                status = "Payment Verification",
                schoolYear = "2026-2027",
                semester = 1,
                balanceLabel = "₱12,450 due",
                nextTransitionKey = "verify_payment",
                nextStageLabel = "Verify Payment",
                isCompleted = false,
                isCancelled = false,
            ),
            AdminEnrollmentPipelineItem(
                id = 102L,
                studentName = "Marco Villanueva",
                studentNumber = "2025-00488",
                program = "BSIT · 1st Year",
                status = "Subject Advising",
                schoolYear = "2026-2027",
                semester = 1,
                balanceLabel = "Assessed",
                nextTransitionKey = "advance",
                nextStageLabel = "Advance to Cashier",
                isCompleted = false,
                isCancelled = false,
            ),
        )
    }
    val previewWaitlists = remember {
        AdminWaitlistSnapshot(
            schoolYear = "2026-2027",
            semester = 1,
            entries = listOf(
                AdminWaitlistEntryItem(id = 1L, studentName = "Clarisse Mendoza", subjectCode = "CS 302", section = "CS-3A", position = 1, status = "waiting"),
                AdminWaitlistEntryItem(id = 2L, studentName = "Rafael Lim", subjectCode = "MATH 204", section = "CS-2B", position = 2, status = "waiting"),
            ),
        )
    }
    val previewLoadChanges = remember {
        listOf(
            AdminLoadChangeItem(
                id = 1L,
                enrollmentId = 101L,
                changeType = "Swap",
                summary = "Drop GE 105 → Add CS 214",
                status = "pending",
                reason = "Schedule conflict with Data Structures lab",
                tuitionDeltaLabel = "+₱1,850.00",
            ),
        )
    }

    var tab by remember { mutableStateOf("enrollments") } // enrollments | waitlists | load_changes
    var enrollments by remember(isLive) { mutableStateOf(if (isLive) emptyList() else previewEnrollments) }
    var waitlistSnapshot by remember(isLive) { mutableStateOf(if (isLive) AdminWaitlistSnapshot() else previewWaitlists) }
    var selectedEnrollmentForLoad by remember(isLive) { mutableStateOf<AdminEnrollmentPipelineItem?>(if (isLive) null else previewEnrollments.first()) }
    var loadChanges by remember(isLive) { mutableStateOf(if (isLive) emptyList() else previewLoadChanges) }
    var rejectNote by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    fun reload() {
        if (!isLive) return
        val tok = authToken
        loading = true
        scope.launch {
            if (tab == "enrollments") {
                fetchAdminEnrollments(institution.serverUrl, tok).onSuccess { enrollments = it }.onFailure { banner = it.message }
            } else if (tab == "waitlists") {
                fetchAdminWaitlists(institution.serverUrl, tok).onSuccess { waitlistSnapshot = it }.onFailure { banner = it.message }
            } else {
                val target = selectedEnrollmentForLoad ?: enrollments.firstOrNull()
                selectedEnrollmentForLoad = target
                if (target != null) {
                    fetchAdminLoadChanges(institution.serverUrl, tok, target.id)
                        .onSuccess { loadChanges = it }
                        .onFailure { banner = it.message }
                }
            }
            loading = false
        }
    }

    LaunchedEffect(tab, isLive) { reload() }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Registrar Workflow",
                title = "Enrollment Pipeline",
                subtitle = "Advance student enrollments, promote waitlisted seats, and approve Change-of-Load requests.",
                icon = Icons.Outlined.Groups,
                iconShape = MaterialShapes.Clover4Leaf.toShape(),
                tone = BentoTone.Lavender,
                badgeText = if (isLive) "Live Queue" else "Preview",
            )

            if (!isLive) {
                ExpressivePreviewStrip("Preview mode — connect a live campus server to commit enrollment & waitlist actions.")
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KoMorphChip("Enrollments", icon = Icons.Outlined.School, count = enrollments.size, selected = tab == "enrollments", onClick = { tab = "enrollments" })
                KoMorphChip("Waitlists", icon = Icons.Outlined.HourglassTop, count = waitlistSnapshot.entries.size, selected = tab == "waitlists", onClick = { tab = "waitlists" })
                KoMorphChip("Load Changes", icon = Icons.Outlined.SwapHoriz, count = loadChanges.size, selected = tab == "load_changes", onClick = { tab = "load_changes" })
            }

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            banner?.let { ExpressiveInfoBanner(it) }

            val tok = authToken
            when (tab) {
                "enrollments" -> {
                    if (enrollments.isEmpty() && !loading) {
                        ExpressiveInfoBanner("No enrollments returned for this term.")
                    }
                    enrollments.take(20).forEach { enr ->
                        ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(enr.studentName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            listOf(enr.studentNumber, enr.program, enr.balanceLabel).filter { it.isNotBlank() }.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(text = enr.status, tone = StatusTone.Primary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!enr.isCompleted && !enr.isCancelled) {
                                        KoButton(
                                            text = enr.nextStageLabel.ifBlank { "Advance Step" },
                                            variant = KoButtonVariant.Tonal,
                                            size = KoButtonSize.Small,
                                            enabled = isLive,
                                            onClick = {
                                                if (!isLive) return@KoButton
                                                scope.launch {
                                                    transitionAdminEnrollment(
                                                        serverUrl = institution.serverUrl,
                                                        token = tok,
                                                        enrollmentId = enr.id,
                                                        transitionKey = enr.nextTransitionKey,
                                                    ).onSuccess { banner = it; reload() }
                                                        .onFailure { banner = it.message }
                                                }
                                            },
                                        )
                                    }
                                    KoButton(
                                        text = "Load Changes",
                                        variant = KoButtonVariant.Subtle,
                                        size = KoButtonSize.Small,
                                        onClick = {
                                            selectedEnrollmentForLoad = enr
                                            tab = "load_changes"
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                "waitlists" -> {
                    val waitlists = waitlistSnapshot.entries
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        KoButton(
                            text = "Auto-Assign Open Seats",
                            leadingIcon = Icons.Outlined.AutoAwesome,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Small,
                            enabled = isLive && waitlistSnapshot.schoolYear.isNotBlank(),
                            onClick = {
                                if (!isLive) return@KoButton
                                scope.launch {
                                    autoAssignAdminWaitlists(
                                        serverUrl = institution.serverUrl,
                                        token = tok,
                                        schoolYear = waitlistSnapshot.schoolYear,
                                        semester = waitlistSnapshot.semester,
                                        confirmEntireTerm = true,
                                    ).onSuccess { banner = it; reload() }
                                        .onFailure { banner = it.message }
                                }
                            },
                        )
                    }
                    if (waitlists.isEmpty() && !loading) {
                        ExpressiveInfoBanner("No active waitlist entries.")
                    }
                    waitlists.take(20).forEach { wl ->
                        ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "#${wl.position}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.onPrimaryContainer,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(wl.studentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${wl.subjectCode} ${wl.section} · ${wl.status}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                if (wl.status.equals("waiting", ignoreCase = true)) {
                                    KoButton(
                                        text = "Promote",
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                        enabled = isLive,
                                        onClick = {
                                            if (!isLive) return@KoButton
                                            scope.launch {
                                                promoteAdminWaitlist(institution.serverUrl, tok, wl.id)
                                                    .onSuccess { banner = it; reload() }
                                                    .onFailure { banner = it.message }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (selectedEnrollmentForLoad == null) {
                        ExpressiveInfoBanner("Pick an enrollment from the Enrollments tab to review its Add/Drop/Swap requests.")
                    } else {
                        ExpressiveSectionEyebrow("Requests · ${selectedEnrollmentForLoad?.studentName}")
                        KoTextField(
                            value = rejectNote,
                            onValueChange = { rejectNote = it },
                            label = "Rejection reason (optional, used on Reject)",
                            placeholder = "e.g., Schedule conflict or unit overload",
                            singleLine = true,
                        )
                        if (loadChanges.isEmpty() && !loading) {
                            ExpressiveInfoBanner("No change-of-load requests for this enrollment.")
                        }
                        loadChanges.forEach { lc ->
                            ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            "${lc.changeType} · ${lc.summary}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(
                                            text = lc.status,
                                            tone = if (lc.status == "pending") StatusTone.Warning else StatusTone.Success,
                                        )
                                    }
                                    if (lc.reason.isNotBlank()) {
                                        Text(lc.reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    }
                                    if (lc.tuitionDeltaLabel.isNotBlank()) {
                                        StatusPill(text = "Fee delta ${lc.tuitionDeltaLabel}", tone = StatusTone.Primary)
                                    }
                                    if (lc.status.equals("pending", ignoreCase = true)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            KoButton(
                                                text = "Approve",
                                                variant = KoButtonVariant.Primary,
                                                size = KoButtonSize.Small,
                                                enabled = isLive,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (!isLive) return@KoButton
                                                    scope.launch {
                                                        decideAdminLoadChange(institution.serverUrl, tok, lc.enrollmentId, lc.id, approve = true)
                                                            .onSuccess { banner = it; reload() }
                                                            .onFailure { banner = it.message }
                                                    }
                                                },
                                            )
                                            KoButton(
                                                text = "Reject",
                                                variant = KoButtonVariant.Subtle,
                                                size = KoButtonSize.Small,
                                                enabled = isLive,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (!isLive) return@KoButton
                                                    scope.launch {
                                                        decideAdminLoadChange(
                                                            serverUrl = institution.serverUrl,
                                                            token = tok,
                                                            enrollmentId = lc.enrollmentId,
                                                            loadChangeId = lc.id,
                                                            approve = false,
                                                            note = rejectNote.trim().ifEmpty { "Declined via mobile admin console" },
                                                        ).onSuccess { banner = it; rejectNote = ""; reload() }
                                                            .onFailure { banner = it.message }
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Admin Export Jobs & Duplicate Student Merge Sheet ────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun AdminExportJobsAndDuplicatesSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val previewJobs = remember {
        listOf(
            AdminExportJobItem(
                id = "preview-job-1",
                label = "Term Assessment Ledger (1st Sem 2026–2027)",
                status = "processing",
                progressPercent = 74,
                errorMessage = null,
                canRetry = false,
                canCancel = true,
                canDismiss = false,
            ),
            AdminExportJobItem(
                id = "preview-job-2",
                label = "CHED Enrollment Roster CSV",
                status = "completed",
                progressPercent = 100,
                errorMessage = null,
                canRetry = false,
                canCancel = false,
                canDismiss = true,
            ),
        )
    }
    val previewClusters = remember {
        listOf(
            AdminDuplicateCluster(
                key = "preview-cluster-1",
                reason = "Matching email & birthdate",
                students = listOf(
                    AdminDuplicateStudentRecord(id = 1L, studentNumber = "2024-00123", fullName = "Andrea Santos", email = "andrea.santos@school.edu", program = "BSCS"),
                    AdminDuplicateStudentRecord(id = 2L, studentNumber = "2024-00981", fullName = "Andrea M. Santos", email = "andrea.santos@school.edu", program = "BSCS"),
                ),
            ),
        )
    }

    var tab by remember { mutableStateOf("jobs") } // jobs | duplicates
    var jobs by remember(isLive) { mutableStateOf(if (isLive) emptyList() else previewJobs) }
    var clusters by remember(isLive) { mutableStateOf(if (isLive) emptyList() else previewClusters) }
    var confirmingMergeKey by remember { mutableStateOf<String?>(null) }
    var mergingKey by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    fun reload() {
        if (!isLive) return
        val tok = authToken
        loading = true
        scope.launch {
            if (tab == "jobs") {
                fetchAdminExportJobs(institution.serverUrl, tok).onSuccess { jobs = it }.onFailure { banner = it.message }
            } else {
                fetchAdminDuplicateStudents(institution.serverUrl, tok).onSuccess { clusters = it }.onFailure { banner = it.message }
            }
            loading = false
        }
    }

    LaunchedEffect(tab, isLive) { reload() }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Campus Data Hygiene",
                title = "Exports & Duplicates",
                subtitle = "Track background export progress, retry failed jobs, and safely merge duplicate student profiles.",
                icon = Icons.Outlined.Layers,
                iconShape = MaterialShapes.Arch.toShape(),
                tone = BentoTone.Cobalt,
                badgeText = if (isLive) "Live Ops" else "Preview",
            )

            if (!isLive) {
                ExpressivePreviewStrip("Previewing sample jobs & duplicate clusters. Connect a live server to execute actions.")
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KoMorphChip("Export Jobs", icon = Icons.Outlined.CloudDownload, count = jobs.size, selected = tab == "jobs", onClick = { tab = "jobs" })
                KoMorphChip("Duplicate Students", icon = Icons.AutoMirrored.Outlined.MergeType, count = clusters.size, selected = tab == "duplicates", onClick = { tab = "duplicates" })
            }

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            banner?.let { ExpressiveInfoBanner(it) }

            val tok = authToken
            if (tab == "jobs") {
                if (jobs.isEmpty() && !loading) {
                    ExpressiveInfoBanner("No active or recent export jobs.")
                }
                jobs.forEach { job ->
                    ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    job.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusPill(
                                    text = "${job.status} · ${job.progressPercent}%",
                                    tone = when {
                                        job.status.equals("failed", ignoreCase = true) -> StatusTone.Error
                                        job.progressPercent >= 100 -> StatusTone.Success
                                        else -> StatusTone.Primary
                                    },
                                )
                            }
                            LinearWavyProgressIndicator(
                                progress = { (job.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            job.errorMessage?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = colors.error)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (job.canRetry) {
                                    KoButton(
                                        text = "Retry",
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                        enabled = isLive,
                                        onClick = {
                                            if (!isLive) return@KoButton
                                            scope.launch {
                                                mutateAdminExportJob(institution.serverUrl, tok, job.id, "retry")
                                                    .onSuccess { banner = it; reload() }
                                                    .onFailure { banner = it.message }
                                            }
                                        },
                                    )
                                }
                                if (job.canCancel) {
                                    KoButton(
                                        text = "Cancel",
                                        variant = KoButtonVariant.Subtle,
                                        size = KoButtonSize.Small,
                                        enabled = isLive,
                                        onClick = {
                                            if (!isLive) return@KoButton
                                            scope.launch {
                                                mutateAdminExportJob(institution.serverUrl, tok, job.id, "cancel")
                                                    .onSuccess { banner = it; reload() }
                                                    .onFailure { banner = it.message }
                                            }
                                        },
                                    )
                                }
                                if (job.canDismiss) {
                                    TextButton(
                                        enabled = isLive,
                                        onClick = {
                                            if (!isLive) return@TextButton
                                            scope.launch {
                                                mutateAdminExportJob(institution.serverUrl, tok, job.id, "dismiss")
                                                    .onSuccess { banner = it; reload() }
                                                    .onFailure { banner = it.message }
                                            }
                                        },
                                    ) { Text("Dismiss") }
                                }
                            }
                        }
                    }
                }
            } else {
                if (clusters.isEmpty() && !loading) {
                    ExpressiveInfoBanner("No duplicate student clusters detected.")
                }
                clusters.forEach { cluster ->
                    if (cluster.students.size < 2) return@forEach
                    val primary = cluster.students.first()
                    val duplicate = cluster.students[1]
                    val isConfirming = confirmingMergeKey == cluster.key
                    val isMerging = mergingKey == cluster.key
                    ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    cluster.reason,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                )
                                StatusPill(text = "${cluster.students.size} profiles", tone = StatusTone.Warning)
                            }
                            cluster.students.forEachIndexed { idx, s ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatusPill(
                                        text = if (idx == 0) "Keep" else "Merge",
                                        tone = if (idx == 0) StatusTone.Success else StatusTone.Warning,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${s.fullName} · ${s.studentNumber}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        if (s.email.isNotBlank()) {
                                            Text(s.email, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                KoButton(
                                    text = when {
                                        isMerging -> "Merging…"
                                        isConfirming -> "Confirm Merge → ${primary.studentNumber}"
                                        else -> "Merge ${duplicate.studentNumber} → ${primary.studentNumber}"
                                    },
                                    variant = if (isConfirming) KoButtonVariant.Primary else KoButtonVariant.Tonal,
                                    size = KoButtonSize.Small,
                                    enabled = isLive && mergingKey == null,
                                    leadingIcon = Icons.AutoMirrored.Outlined.MergeType,
                                    onClick = {
                                        if (!isLive) return@KoButton
                                        if (!isConfirming) {
                                            confirmingMergeKey = cluster.key
                                            return@KoButton
                                        }
                                        mergingKey = cluster.key
                                        confirmingMergeKey = null
                                        scope.launch {
                                            mergeAdminDuplicateStudents(institution.serverUrl, tok, primary.id, duplicate.id)
                                                .onSuccess { banner = it; reload() }
                                                .onFailure { banner = it.message }
                                            mergingKey = null
                                        }
                                    },
                                )
                                if (isConfirming) {
                                    TextButton(onClick = { confirmingMergeKey = null }) { Text("Cancel") }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Student Self-Service Add/Drop/Swap & Waitlist Tracker Sheet ──────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun StudentLoadChangeAndWaitlistSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var workspace by remember { mutableStateOf<StudentLoadChangeWorkspace?>(null) }
    var changeType by remember { mutableStateOf("add") } // add | drop | swap
    var selectedAddId by remember { mutableStateOf<Long?>(null) }
    var selectedDropId by remember { mutableStateOf<Long?>(null) }
    var reason by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<StudentLoadChangePreview?>(null) }
    var loading by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    fun reload() {
        if (!isLive) return
        loading = true
        scope.launch {
            when (val res = fetchStudentLoadChangesAndWaitlists(institution.serverUrl, authToken)) {
                is KoApiResult.Success -> workspace = res.value
                is KoApiResult.Failure -> banner = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(isLive) { reload() }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Self-Service Enrollment",
                title = "Add / Drop & Waitlists",
                subtitle = "Preview unit & tuition deltas before submitting subject changes, and track live waitlist seat queues.",
                icon = Icons.Outlined.SwapHoriz,
                iconShape = MaterialShapes.Clover4Leaf.toShape(),
                tone = BentoTone.Cobalt,
                badgeText = when {
                    !isLive -> "Preview"
                    workspace?.addDropOpen == true -> "Window Open"
                    else -> "Window Closed"
                },
                badgeTone = if (!isLive || workspace?.addDropOpen == true) StatusTone.Success else StatusTone.Warning,
            )

            if (!isLive) {
                ExpressivePreviewStrip("Previewing sample waitlist queue & tuition delta estimator. Sign in to a live campus account to submit.")

                ExpressiveSectionEyebrow("Active Waitlist Queue", trailing = "1 waiting")
                KoBentoTile(tone = BentoTone.Lavender, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.secondary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("#2", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = colors.onSecondary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CS 302 · CS-3A", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Operating Systems · Auto-notifies on seat release", style = MaterialTheme.typography.labelSmall, color = colors.onSecondaryContainer.copy(alpha = 0.8f))
                        }
                        StatusPill(text = "Waiting", tone = StatusTone.Primary)
                    }
                }

                ExpressiveSectionEyebrow("Request Mode")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoMorphChip("Add Subject", icon = Icons.Outlined.AddCircleOutline, selected = changeType == "add", onClick = { changeType = "add" })
                    KoMorphChip("Drop Subject", icon = Icons.Outlined.RemoveCircleOutline, selected = changeType == "drop", onClick = { changeType = "drop" })
                    KoMorphChip("Swap", icon = Icons.Outlined.SwapHoriz, selected = changeType == "swap", onClick = { changeType = "swap" })
                }

                KoBentoTile(tone = BentoTone.Mint, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("SAMPLE IMPACT PREVIEW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(
                            when (changeType) {
                                "drop" -> "−3 units · Tuition delta −₱5,400.00"
                                "swap" -> "0 units delta · Lab fee +₱800.00"
                                else -> "+3 units · Tuition delta +₱5,400.00"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text("Connect to a live campus server to submit real Add/Drop/Swap requests.", style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                banner?.let { ExpressiveInfoBanner(it) }

                workspace?.let { ws ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = if (ws.addDropOpen) "Add/Drop Open" else "Add/Drop Closed",
                            tone = if (ws.addDropOpen) StatusTone.Success else StatusTone.Warning,
                        )
                        if (ws.blockingHoldsCount > 0) {
                            StatusPill(text = "${ws.blockingHoldsCount} blocking hold(s)", tone = StatusTone.Error)
                        }
                    }

                    if (ws.waitlists.isNotEmpty()) {
                        ExpressiveSectionEyebrow("Active Waitlist Queue", trailing = "${ws.waitlists.size} entries")
                        ws.waitlists.forEach { wl ->
                            KoBentoTile(tone = BentoTone.Lavender, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.secondary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("#${wl.position}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = colors.onSecondary)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${wl.subjectCode} ${wl.section}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(wl.subjectTitle, style = MaterialTheme.typography.labelSmall, color = colors.onSecondaryContainer.copy(alpha = 0.8f))
                                    }
                                    StatusPill(text = wl.status, tone = StatusTone.Primary)
                                }
                            }
                        }
                    }

                    if (ws.enrollmentId != null) {
                        ExpressiveSectionEyebrow("New Change-of-Load Request")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KoMorphChip("Add Subject", icon = Icons.Outlined.AddCircleOutline, selected = changeType == "add", onClick = { changeType = "add"; preview = null })
                            KoMorphChip("Drop Subject", icon = Icons.Outlined.RemoveCircleOutline, selected = changeType == "drop", onClick = { changeType = "drop"; preview = null })
                            KoMorphChip("Swap", icon = Icons.Outlined.SwapHoriz, selected = changeType == "swap", onClick = { changeType = "swap"; preview = null })
                        }

                        if (changeType == "add" || changeType == "swap") {
                            Text("Subject to Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ws.availableSubjects.take(12).forEach { s ->
                                    KoMorphChip("${s.code} (${s.units.toInt()}u)", selected = selectedAddId == s.id, onClick = { selectedAddId = s.id; preview = null })
                                }
                            }
                        }

                        if (changeType == "drop" || changeType == "swap") {
                            Text("Enrolled Subject to Drop", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ws.enrolledSubjects.forEach { s ->
                                    KoMorphChip("${s.code} ${s.section}", selected = selectedDropId == s.id, onClick = { selectedDropId = s.id; preview = null })
                                }
                            }
                        }

                        KoTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            label = "Reason for request",
                            placeholder = "e.g., Schedule conflict with laboratory section",
                            minLines = 2,
                        )

                        preview?.let { p ->
                            KoBentoTile(tone = BentoTone.Mint, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("FEE & UNIT IMPACT PREVIEW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Units delta: ${if (p.unitsDelta >= 0) "+" else ""}${p.unitsDelta} · Tuition delta: ${if (p.tuitionDelta >= 0) "+" else ""}₱${p.tuitionDelta}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text("Estimated new total: ₱${p.newTuitionTotal}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        val effectiveAddId = if (changeType == "add" || changeType == "swap") selectedAddId else null
                        val effectiveDropId = if (changeType == "drop" || changeType == "swap") selectedDropId else null
                        val hasValidSelection = when (changeType) {
                            "add" -> effectiveAddId != null
                            "drop" -> effectiveDropId != null
                            else -> effectiveAddId != null && effectiveDropId != null
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KoButton(
                                text = "Preview Fees",
                                variant = KoButtonVariant.Subtle,
                                size = KoButtonSize.Medium,
                                enabled = hasValidSelection,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    scope.launch {
                                        when (val res = previewStudentLoadChange(institution.serverUrl, authToken, changeType, effectiveAddId, effectiveDropId)) {
                                            is KoApiResult.Success -> preview = res.value
                                            is KoApiResult.Failure -> banner = res.message
                                        }
                                    }
                                },
                            )
                            KoButton(
                                text = "Submit Request",
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                enabled = hasValidSelection && reason.trim().length >= 5 && ws.addDropOpen && ws.blockingHoldsCount == 0,
                                modifier = Modifier.weight(1.2f),
                                onClick = {
                                    scope.launch {
                                        when (val res = submitStudentLoadChange(institution.serverUrl, authToken, changeType, reason, effectiveAddId, effectiveDropId)) {
                                            is KoApiResult.Success -> {
                                                banner = res.value
                                                reason = ""
                                                preview = null
                                                reload()
                                            }
                                            is KoApiResult.Failure -> banner = res.message
                                        }
                                    }
                                },
                            )
                        }
                    }

                    if (ws.loadChanges.isNotEmpty()) {
                        ExpressiveSectionEyebrow("Recent Requests")
                        ws.loadChanges.take(8).forEach { lc ->
                            ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${lc.changeType} · ${lc.summary}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        if (lc.reason.isNotBlank()) {
                                            Text(lc.reason, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(
                                        text = lc.status,
                                        tone = if (lc.status == "approved") StatusTone.Success else StatusTone.Warning,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Parent / Guardian Read-Only Companion Mode Sheet ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StudentGuardianCompanionSheet(
    institution: InstitutionBrandConfig,
    authToken: String?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var links by remember { mutableStateOf<List<GuardianLinkSummary>>(emptyList()) }
    var guardianName by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("Parent") }
    var created by remember { mutableStateOf<CreatedGuardianLink?>(null) }
    var previewSnap by remember { mutableStateOf<GuardianReadOnlySnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    fun reload() {
        if (!isLive) return
        loading = true
        scope.launch {
            when (val res = fetchStudentGuardianLinks(institution.serverUrl, authToken)) {
                is KoApiResult.Success -> links = res.value
                is KoApiResult.Failure -> banner = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(isLive) { reload() }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeroBanner(
                eyebrow = "Family Read-Only Access",
                title = "Guardian Companion",
                subtitle = "Issue revocable tokens so a parent or sponsor can monitor attendance, deadlines, and tuition safely with zero write access.",
                icon = Icons.Outlined.Shield,
                iconShape = MaterialShapes.Arch.toShape(),
                tone = BentoTone.Mint,
                badgeText = if (isLive) "Read-Only" else "Preview",
                badgeTone = StatusTone.Success,
            )

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            banner?.let { ExpressiveInfoBanner(it) }

            if (!isLive) {
                ExpressivePreviewStrip("Previewing what a parent or guardian sees using a read-only companion token.")

                KoBentoTile(tone = BentoTone.Cobalt, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("GUARDIAN VIEW PREVIEW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            StatusPill(text = "Active Token", tone = StatusTone.Success)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLowest,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("ATTENDANCE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    Text("96%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = colors.primary)
                                    Text("24P · 1L · 0A", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLowest,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("TUITION DUE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    Text("₱12,450", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = colors.onSurface)
                                    Text("71% paid", style = MaterialTheme.typography.labelSmall, color = colors.tertiary)
                                }
                            }
                        }
                        Text(
                            "Next deadline: Tree Traversal Lab · Due Dec 30",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Maria Santos (Mother)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Read-only · Revocable anytime", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        }
                        StatusPill(text = "Sample", tone = StatusTone.Primary)
                    }
                }
            } else {
                ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest, shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExpressiveSectionEyebrow("Issue New Token")
                        KoTextField(value = guardianName, onValueChange = { guardianName = it }, label = "Guardian Name", placeholder = "e.g., Maria Santos")
                        KoTextField(value = relationship, onValueChange = { relationship = it }, label = "Relationship", placeholder = "Mother / Father / Sponsor")
                        KoButton(
                            text = "Create Read-Only Token",
                            leadingIcon = Icons.Outlined.Shield,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            enabled = guardianName.trim().length >= 2,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                scope.launch {
                                    when (val res = createStudentGuardianLink(institution.serverUrl, authToken, guardianName, relationship)) {
                                        is KoApiResult.Success -> {
                                            created = res.value
                                            guardianName = ""
                                            reload()
                                        }
                                        is KoApiResult.Failure -> banner = res.message
                                    }
                                }
                            },
                        )
                    }
                }

                created?.let { link ->
                    KoBentoTile(tone = BentoTone.Cobalt, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Token for ${link.guardianName} (shown once)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(14.dp), color = colors.surfaceContainerLowest) {
                                Text(
                                    link.token,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                KoButton(
                                    text = "Copy Token",
                                    leadingIcon = Icons.Outlined.ContentCopy,
                                    variant = KoButtonVariant.Primary,
                                    size = KoButtonSize.Small,
                                    modifier = Modifier.weight(1f),
                                    onClick = { platformActions.copyToClipboard("Guardian Token", link.token) },
                                )
                                KoButton(
                                    text = "Preview View",
                                    leadingIcon = Icons.Outlined.Visibility,
                                    variant = KoButtonVariant.Subtle,
                                    size = KoButtonSize.Small,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        scope.launch {
                                            when (val res = fetchGuardianReadOnlySummary(institution.serverUrl, link.token)) {
                                                is KoApiResult.Success -> previewSnap = res.value
                                                is KoApiResult.Failure -> banner = res.message
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                previewSnap?.let { snap ->
                    KoBentoTile(tone = BentoTone.Mint, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Read-Only Guardian Preview · ${snap.studentName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                            Text("Attendance: ${snap.attendancePercent?.let { "$it%" } ?: "N/A"} (${snap.present}P · ${snap.late}L · ${snap.absent}A · ${snap.excused}E)", style = MaterialTheme.typography.bodySmall)
                            snap.balanceLabel?.let { Text("Tuition Balance: $it", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold) }
                            if (snap.upcomingDeadlines.isNotEmpty()) {
                                Text("Next deadline: ${snap.upcomingDeadlines.first().first}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                if (links.isNotEmpty()) {
                    ExpressiveSectionEyebrow("Issued Companion Links", trailing = "${links.size} total")
                    links.forEach { link ->
                        ExpressiveElevatedCard(containerColor = colors.surfaceContainerLowest) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${link.guardianName} (${link.relationship})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(if (link.active) "Active · Read-only" else "Revoked / Expired", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                                if (link.active) {
                                    IconButton(onClick = {
                                        scope.launch {
                                            when (val res = revokeStudentGuardianLink(institution.serverUrl, authToken, link.id)) {
                                                is KoApiResult.Success -> { banner = res.value; reload() }
                                                is KoApiResult.Failure -> banner = res.message
                                            }
                                        }
                                    }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Revoke link", tint = colors.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

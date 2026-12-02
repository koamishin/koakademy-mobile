package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.StudentDocumentSlot
import com.example.myapplication.ui.StudentDocumentStatus
import com.example.myapplication.ui.StudentDocumentSummary
import com.example.myapplication.ui.StudentDocumentVault
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.deleteStudentDocument
import com.example.myapplication.ui.downloadStudentDocumentFile
import com.example.myapplication.ui.formatFileSizeLabel
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.uploadStudentDocument
import kotlinx.coroutines.launch

private enum class DocumentVaultFilter(val label: String) {
    All("All"),
    Action("Action"),
    Review("Review"),
    Verified("Cleared"),
}

/**
 * Material 3 Expressive Student Record Documents Vault:
 * - Sculpted compliance hero card with polar `SoftStarburstShape` seal & `LinearWavyProgressIndicator`
 * - Connected `TonalToggleButton` filter bar (`All`, `Action`, `Review`, `Cleared`)
 * - Tactile document slot cards with live authenticated image thumbnails, PDF badges,
 *   registrar rejection callouts, and spring press-scale feedback
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudentDocumentsTabContent(
    vault: StudentDocumentVault?,
    loading: Boolean,
    errorMessage: String?,
    apiError: KoApiError?,
    liveToken: String?,
    onRetry: () -> Unit,
    onInspectError: (KoApiError) -> Unit,
    onSelectSlot: (StudentDocumentSlot) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var selectedFilter by rememberSaveable { mutableStateOf(DocumentVaultFilter.All) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (loading && vault == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Loading student records…",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Syncing your registrar document checklist and verification status.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
            }
            return
        }

        if (!errorMessage.isNullOrBlank()) {
            KoErrorBanner(
                message = errorMessage,
                apiError = apiError,
                onInspectDetails = apiError?.let { err -> { onInspectError(err) } },
                onRetry = onRetry,
            )
        }

        val activeVault = vault ?: return

        // Expressive Compliance Hero Card
        DocumentComplianceHeroCard(
            summary = activeVault.summary,
            courseLabel = activeVault.courseLabel,
            studentId = activeVault.studentId,
            loading = loading,
        )

        // Connected M3 Expressive Filter Bar
        DocumentVaultFilterBar(
            selected = selectedFilter,
            summary = activeVault.summary,
            totalCount = activeVault.documents.size,
            onSelect = { selectedFilter = it },
        )

        val filteredSlots = remember(activeVault.documents, selectedFilter) {
            when (selectedFilter) {
                DocumentVaultFilter.All -> activeVault.documents
                DocumentVaultFilter.Action -> activeVault.documents.filter { it.status.needsAction }
                DocumentVaultFilter.Review -> activeVault.documents.filter { it.status == StudentDocumentStatus.PendingReview }
                DocumentVaultFilter.Verified -> activeVault.documents.filter { it.isCompliant }
            }
        }

        AnimatedContent(
            targetState = selectedFilter to filteredSlots,
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 16 }) togetherWith fadeOut()
            },
            label = "studentDocumentsFilteredList",
        ) { (filter, slots) ->
            if (slots.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconBadge(
                            icon = if (filter == DocumentVaultFilter.Action) Icons.Outlined.Verified else Icons.Outlined.FolderOpen,
                            size = 44.dp,
                            containerColor = colors.tertiaryContainer,
                            contentColor = colors.onTertiaryContainer,
                        )
                        Text(
                            text = when (filter) {
                                DocumentVaultFilter.Action -> "No documents need action"
                                DocumentVaultFilter.Review -> "No documents pending review"
                                DocumentVaultFilter.Verified -> "No cleared documents yet"
                                DocumentVaultFilter.All -> "No document checklist items"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = when (filter) {
                                DocumentVaultFilter.Action -> "Everything required has been uploaded or cleared."
                                DocumentVaultFilter.Review -> "New uploads appear here while the registrar reviews them."
                                DocumentVaultFilter.Verified -> "Approved and physical-on-file records appear here."
                                DocumentVaultFilter.All -> "Your registrar hasn't configured required document slots yet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    slots.forEach { slot ->
                        StudentDocumentSlotCard(
                            slot = slot,
                            liveToken = liveToken,
                            onClick = { onSelectSlot(slot) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DocumentComplianceHeroCard(
    summary: StudentDocumentSummary,
    courseLabel: String?,
    studentId: String,
    loading: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = (summary.compliancePercent / 100f).coerceIn(0f, 1f),
        animationSpec = KoMotion.gentle,
        label = "docComplianceProgress",
    )

    val headline = when {
        summary.isComplete -> "All required records cleared"
        summary.rejectedCount > 0 -> "${summary.rejectedCount} document${if (summary.rejectedCount == 1) "" else "s"} need re-upload"
        summary.missingCount > 0 -> "${summary.missingCount} required item${if (summary.missingCount == 1) "" else "s"} remaining"
        summary.pendingReviewCount > 0 -> "${summary.pendingReviewCount} item${if (summary.pendingReviewCount == 1) "" else "s"} under registrar review"
        else -> "Student record checklist"
    }

    val subtitle = buildString {
        append("${summary.compliantCount} of ${summary.totalRequired} required cleared")
        if (summary.uploadedCount > 0) append(" · ${summary.uploadedCount} uploaded")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HeroOrbits(
                modifier = Modifier.matchParentSize(),
                color = if (summary.isComplete) colors.tertiary else colors.primary,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Polar SoftStarburst Compliance Seal
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = SoftStarburstShape(lobes = 10, depthFraction = 0.09f),
                        color = if (summary.isComplete) colors.tertiaryContainer else colors.primaryContainer,
                        contentColor = if (summary.isComplete) colors.onTertiaryContainer else colors.onPrimaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (summary.isComplete) {
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = "All required records cleared",
                                    modifier = Modifier.size(30.dp),
                                )
                            } else {
                                Text(
                                    text = "${summary.compliancePercent}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "REGISTRAR RECORD VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                        if (!courseLabel.isNullOrBlank() || studentId.isNotBlank()) {
                            Text(
                                text = listOfNotNull(
                                    studentId.takeIf { it.isNotBlank() },
                                    courseLabel?.takeIf { it.isNotBlank() },
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (loading) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                } else {
                    LinearWavyProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (summary.isComplete) colors.tertiary else colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }

                // Compact Status Counters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VaultMetricChip(
                        label = "Cleared",
                        count = summary.verifiedCount + summary.physicalCount + summary.waivedCount,
                        containerColor = colors.tertiaryContainer.copy(alpha = 0.72f),
                        contentColor = colors.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    VaultMetricChip(
                        label = "In review",
                        count = summary.pendingReviewCount,
                        containerColor = colors.primaryContainer.copy(alpha = 0.72f),
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    VaultMetricChip(
                        label = "Action",
                        count = summary.actionNeededCount,
                        containerColor = if (summary.rejectedCount > 0) {
                            colors.errorContainer.copy(alpha = 0.78f)
                        } else {
                            colors.secondaryContainer.copy(alpha = 0.72f)
                        },
                        contentColor = if (summary.rejectedCount > 0) {
                            colors.onErrorContainer
                        } else {
                            colors.onSecondaryContainer
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultMetricChip(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DocumentVaultFilterBar(
    selected: DocumentVaultFilter,
    summary: StudentDocumentSummary,
    totalCount: Int,
    onSelect: (DocumentVaultFilter) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val filters = DocumentVaultFilter.entries
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        filters.forEachIndexed { idx, filter ->
            val checked = filter == selected
            val shapes = when (idx) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                filters.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            val count = when (filter) {
                DocumentVaultFilter.All -> totalCount
                DocumentVaultFilter.Action -> summary.actionNeededCount
                DocumentVaultFilter.Review -> summary.pendingReviewCount
                DocumentVaultFilter.Verified -> summary.verifiedCount + summary.physicalCount + summary.waivedCount
            }
            val labelText = if (filter == DocumentVaultFilter.All || count == 0) {
                filter.label
            } else {
                "${filter.label} ($count)"
            }
            TonalToggleButton(
                checked = checked,
                onCheckedChange = { if (it) onSelect(filter) },
                shapes = shapes,
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StudentDocumentSlotCard(
    slot: StudentDocumentSlot,
    liveToken: String?,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, pressedScale = 0.985f)

    val (tone, badgeBg, badgeFg, badgeIcon) = statusVisuals(slot.status)
    val cardColor = when (slot.status) {
        StudentDocumentStatus.Rejected -> colors.errorContainer.copy(alpha = 0.24f)
        else -> colors.surfaceContainerLow
    }
    val cardBorder = when (slot.status) {
        StudentDocumentStatus.Rejected -> BorderStroke(1.dp, colors.error.copy(alpha = 0.35f))
        StudentDocumentStatus.Verified -> BorderStroke(1.dp, colors.tertiary.copy(alpha = 0.22f))
        else -> null
    }

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Sculpted Thumbnail or Status Icon Tile
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = SquircleShape,
                    color = badgeBg,
                    contentColor = badgeFg,
                ) {
                    when {
                        slot.hasFile && slot.isImageFile && slot.localPreviewBytes != null -> {
                            KoPickedImagePreview(
                                bytes = slot.localPreviewBytes,
                                contentDescription = slot.label,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        slot.hasFile && slot.isImageFile && !slot.previewUrl.isNullOrBlank() -> {
                            KoRemotePhoto(
                                url = slot.previewUrl,
                                contentDescription = slot.label,
                                bearerToken = liveToken,
                                cacheKey = slot.fileRevision,
                                modifier = Modifier.fillMaxSize(),
                                fallback = {
                                    Icon(
                                        imageVector = badgeIcon,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                            )
                        }

                        slot.hasFile && slot.isPdfFile -> {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.PictureAsPdf,
                                    contentDescription = "PDF document",
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }

                        else -> {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = badgeIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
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
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (slot.required) {
                            Surface(
                                shape = CircleShape,
                                color = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                            ) {
                                Text(
                                    text = "Required",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusPill(text = slot.status.displayLabel, tone = tone)
                        val metaLine = when {
                            slot.hasFile -> listOfNotNull(
                                slot.fileName?.takeIf { it.isNotBlank() },
                                formatFileSizeLabel(slot.fileSize).takeIf { it.isNotBlank() },
                            ).joinToString(" · ")

                            slot.status == StudentDocumentStatus.PhysicalOnFile ->
                                slot.notes ?: "Physical copy on file"

                            slot.status == StudentDocumentStatus.Waived ->
                                slot.waiverReason ?: "Waived by registrar"

                            else -> slot.accepted
                        }
                        if (metaLine.isNotBlank()) {
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (slot.status.needsAction) colors.primaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (slot.status.needsAction) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (slot.status.needsAction) Icons.Outlined.UploadFile else Icons.Outlined.ChevronRight,
                            contentDescription = if (slot.status.needsAction) "Upload" else "Open",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Registrar Rejection Callout
            if (slot.status == StudentDocumentStatus.Rejected && !slot.rejectionReason.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer.copy(alpha = 0.72f),
                    contentColor = colors.onErrorContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Registrar note: ${slot.rejectionReason}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Material 3 Expressive Document Detail & Upload Studio bottom sheet:
 * - Shows full live preview (Bearer-authenticated image or external PDF opener)
 * - Dual Camera Scan & File Picker capture deck respecting `imageOnly` rules
 * - Staged upload preview, wavy progress bar, morphing Submit CTA
 * - Guarded removal (locked when verified/waived/physical-on-file)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudentDocumentDetailSheet(
    slot: StudentDocumentSlot,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onVaultUpdated: (updatedVault: StudentDocumentVault?, localUpload: PickedMediaFile?, localRemoved: Boolean, message: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val mediaPicker = rememberMediaPicker()
    val openDocument = rememberDocumentOpener()

    var stagedFile by remember(slot.key) { mutableStateOf<PickedMediaFile?>(null) }
    var uploading by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var openingFile by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorDetails by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedError by remember { mutableStateOf<KoApiError?>(null) }

    val isBusy = uploading || deleting || openingFile
    val (tone, _, _, _) = statusVisuals(slot.status)

    fun triggerOpenCurrentFile() {
        val localBytes = slot.localPreviewBytes
        if (localBytes != null) {
            openDocument(
                slot.fileName ?: "${slot.key}.pdf",
                slot.mimeType ?: if (slot.isPdfFile) "application/pdf" else "image/jpeg",
                localBytes,
            ) { msg -> errorMessage = msg }
            return
        }
        if (!isLive || bearerToken.isNullOrBlank()) {
            errorMessage = "Preview Mode sample files can be replaced with your own local file to inspect."
            return
        }
        openingFile = true
        errorMessage = null
        errorDetails = null
        scope.launch {
            when (
                val res = downloadStudentDocumentFile(
                    serverUrl = serverUrl,
                    bearerToken = bearerToken,
                    documentType = slot.key,
                    fallbackFileName = slot.fileName,
                    fallbackMimeType = slot.mimeType,
                )
            ) {
                is KoApiResult.Success -> {
                    openingFile = false
                    openDocument(res.value.fileName, res.value.mimeType, res.value.bytes) { msg ->
                        errorMessage = msg
                    }
                }

                is KoApiResult.Failure -> {
                    openingFile = false
                    errorMessage = res.message
                    errorDetails = res.error
                }
            }
        }
    }

    KoBottomSheet(
        onDismissRequest = { if (!isBusy) onDismiss() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = slot.label,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(text = slot.status.displayLabel, tone = tone)
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.onSurfaceVariant,
                        ) {
                            Text(
                                text = if (slot.required) "Required" else "Optional",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        if (slot.imageOnly) {
                            Surface(
                                shape = CircleShape,
                                color = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                            ) {
                                Text(
                                    text = "Image only",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = { if (!isBusy) onDismiss() },
                    enabled = !isBusy,
                ) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = "Close")
                }
            }

            if (slot.description.isNotBlank()) {
                Text(
                    text = slot.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            // Contextual Status Callout
            when (slot.status) {
                StudentDocumentStatus.Rejected -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReportProblem,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Registrar requested a new copy",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = slot.rejectionReason
                                        ?: "Please upload a clearer or complete copy of this document.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                StudentDocumentStatus.Verified,
                StudentDocumentStatus.PhysicalOnFile,
                StudentDocumentStatus.Waived,
                -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.tertiaryContainer.copy(alpha = 0.72f),
                        contentColor = colors.onTertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = when (slot.status) {
                                        StudentDocumentStatus.Verified -> "Verified by Registrar"
                                        StudentDocumentStatus.PhysicalOnFile -> "Physical Copy On File"
                                        else -> "Requirement Waived"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val detail = listOfNotNull(
                                    slot.verifierName?.let { "Cleared by $it" },
                                    slot.verifiedAtLabel,
                                    slot.waiverReason,
                                    slot.notes,
                                ).joinToString(" · ")
                                if (detail.isNotBlank()) {
                                    Text(text = detail, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = "Approved records cannot be deleted. Uploading a new copy will resubmit it for review.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }

                StudentDocumentStatus.PendingReview -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.primaryContainer.copy(alpha = 0.65f),
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HourglassTop,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "Submitted for registrar review",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = slot.uploadedAtLabel?.let { "Uploaded $it · You can replace or remove it until verified." }
                                        ?: "You can replace or remove this file until the registrar verifies it.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                StudentDocumentStatus.Missing -> Unit
            }

            // Live Preview Stage (Staged file takes priority over existing uploaded file)
            if (stagedFile != null || slot.hasFile) {
                val activeStaged = stagedFile
                val previewIsImage = activeStaged?.isImage ?: slot.isImageFile
                val previewFileName = activeStaged?.fileName ?: slot.fileName ?: slot.label
                val previewSize = activeStaged?.formattedSize ?: formatFileSizeLabel(slot.fileSize)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (previewIsImage && (activeStaged != null || slot.localPreviewBytes != null || !slot.previewUrl.isNullOrBlank())) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                            ) {
                                when {
                                    activeStaged != null -> KoPickedImagePreview(
                                        bytes = activeStaged.bytes,
                                        contentDescription = previewFileName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )

                                    slot.localPreviewBytes != null -> KoPickedImagePreview(
                                        bytes = slot.localPreviewBytes,
                                        contentDescription = previewFileName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )

                                    else -> KoRemotePhoto(
                                        url = slot.previewUrl,
                                        contentDescription = previewFileName,
                                        bearerToken = bearerToken,
                                        cacheKey = slot.fileRevision,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        fallback = {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = colors.onSurfaceVariant,
                                                modifier = Modifier.size(40.dp),
                                            )
                                        },
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    shape = CircleShape,
                                    color = if (activeStaged != null) colors.tertiary else colors.surface.copy(alpha = 0.88f),
                                    contentColor = if (activeStaged != null) colors.onTertiary else colors.onSurface,
                                ) {
                                    Text(
                                        text = if (activeStaged != null) "Ready to submit" else "Current upload",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    end = 12.dp,
                                    top = if (previewIsImage && (activeStaged != null || slot.localPreviewBytes != null || !slot.previewUrl.isNullOrBlank())) 2.dp else 14.dp,
                                    bottom = 14.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (!previewIsImage || (activeStaged == null && slot.localPreviewBytes == null && slot.previewUrl.isNullOrBlank())) {
                                IconBadge(
                                    icon = if (activeStaged?.isPdf == true || slot.isPdfFile) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description,
                                    size = 44.dp,
                                    containerColor = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = previewFileName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val meta = listOfNotNull(
                                    previewSize.takeIf { it.isNotBlank() },
                                    if (activeStaged != null) "Staged locally" else slot.uploadedAtLabel,
                                ).joinToString(" · ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            if (activeStaged != null) {
                                IconButton(
                                    onClick = { if (!isBusy) stagedFile = null },
                                    enabled = !isBusy,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear staged file",
                                    )
                                }
                            } else if (slot.hasFile) {
                                KoButton(
                                    text = "Open",
                                    onClick = ::triggerOpenCurrentFile,
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Small,
                                    leadingIcon = Icons.Outlined.OpenInNew,
                                    loading = openingFile,
                                    loadingText = "Opening…",
                                    enabled = !isBusy,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = uploading || deleting || openingFile,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                KoErrorBanner(
                    message = errorMessage!!,
                    apiError = errorDetails,
                    onInspectDetails = errorDetails?.let { err -> { inspectedError = err } },
                )
            }

            // Capture / Pick Studio
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (slot.hasFile) "Upload a replacement" else "Add your document",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Text(
                    text = slot.accepted,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KoBentoTile(
                        tone = BentoTone.Mint,
                        shape = RoundedCornerShape(22.dp),
                        onClick = if (isBusy) null else {
                            {
                                errorMessage = null
                                errorDetails = null
                                confirmDelete = false
                                mediaPicker.capturePhotoWithCamera(
                                    onResult = { picked -> if (picked != null) stagedFile = picked },
                                    onError = { msg -> errorMessage = msg },
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconBadge(
                                icon = if (slot.imageOnly) Icons.Outlined.PhotoCamera else Icons.Outlined.DocumentScanner,
                                size = 38.dp,
                                containerColor = colors.tertiary.copy(alpha = 0.14f),
                                contentColor = colors.tertiary,
                            )
                            Column {
                                Text(
                                    text = if (slot.imageOnly) "Take ID photo" else "Scan with camera",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onTertiaryContainer,
                                )
                                Text(
                                    text = "Auto-optimized JPEG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                                )
                            }
                        }
                    }

                    KoBentoTile(
                        tone = BentoTone.Cobalt,
                        shape = RoundedCornerShape(22.dp),
                        onClick = if (isBusy) null else {
                            {
                                errorMessage = null
                                errorDetails = null
                                confirmDelete = false
                                mediaPicker.pickDocument(
                                    imageOnly = slot.imageOnly,
                                    onResult = { picked -> if (picked != null) stagedFile = picked },
                                    onError = { msg -> errorMessage = msg },
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.UploadFile,
                                size = 38.dp,
                                containerColor = colors.primary.copy(alpha = 0.14f),
                                contentColor = colors.primary,
                            )
                            Column {
                                Text(
                                    text = "Choose file",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onPrimaryContainer,
                                )
                                Text(
                                    text = if (slot.imageOnly) "JPG, PNG, WebP" else "PDF or image",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                                )
                            }
                        }
                    }
                }
            }

            // Primary Submit CTA
            AnimatedVisibility(
                visible = stagedFile != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                KoButton(
                    text = if (slot.hasFile) "Replace & submit for review" else "Submit to Registrar",
                    onClick = {
                        val file = stagedFile ?: return@KoButton
                        errorMessage = null
                        errorDetails = null
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onVaultUpdated(
                                null,
                                file,
                                false,
                                "${slot.label} submitted for review (Preview Mode).",
                            )
                            onDismiss()
                            return@KoButton
                        }
                        uploading = true
                        scope.launch {
                            when (
                                val res = uploadStudentDocument(
                                    serverUrl = serverUrl,
                                    bearerToken = bearerToken,
                                    documentType = slot.key,
                                    file = file,
                                )
                            ) {
                                is KoApiResult.Success -> {
                                    uploading = false
                                    onVaultUpdated(res.value.vault, null, false, res.value.message)
                                    onDismiss()
                                }

                                is KoApiResult.Failure -> {
                                    uploading = false
                                    errorMessage = res.message
                                    errorDetails = res.error
                                }
                            }
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    leadingIcon = Icons.Outlined.CheckCircle,
                    loading = uploading,
                    loadingText = "Uploading document…",
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Delete Control (Guarded & Registrar-Protected)
            if (slot.canDelete) {
                if (!confirmDelete) {
                    KoButton(
                        text = "Remove uploaded file",
                        onClick = { confirmDelete = true },
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.errorContainer.copy(alpha = 0.65f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Remove ${slot.fileName ?: "this uploaded file"} from ${slot.label}? You can upload a new copy anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onErrorContainer,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoButton(
                                    text = "Cancel",
                                    onClick = { confirmDelete = false },
                                    variant = KoButtonVariant.Subtle,
                                    size = KoButtonSize.Small,
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f),
                                )
                                KoButton(
                                    text = "Remove",
                                    onClick = {
                                        errorMessage = null
                                        errorDetails = null
                                        if (!isLive || bearerToken.isNullOrBlank()) {
                                            onVaultUpdated(
                                                null,
                                                null,
                                                true,
                                                "${slot.label} removed (Preview Mode).",
                                            )
                                            onDismiss()
                                            return@KoButton
                                        }
                                        deleting = true
                                        scope.launch {
                                            when (
                                                val res = deleteStudentDocument(
                                                    serverUrl = serverUrl,
                                                    bearerToken = bearerToken,
                                                    documentType = slot.key,
                                                )
                                            ) {
                                                is KoApiResult.Success -> {
                                                    deleting = false
                                                    onVaultUpdated(res.value.vault, null, false, res.value.message)
                                                    onDismiss()
                                                }

                                                is KoApiResult.Failure -> {
                                                    deleting = false
                                                    confirmDelete = false
                                                    errorMessage = res.message
                                                    errorDetails = res.error
                                                }
                                            }
                                        }
                                    },
                                    variant = KoButtonVariant.Danger,
                                    size = KoButtonSize.Small,
                                    loading = deleting,
                                    loadingText = "Removing…",
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            } else if (slot.hasFile && slot.isCompliant) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Protected by Registrar verification",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    inspectedError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedError = null },
        )
    }
}

private data class DocumentStatusVisuals(
    val tone: StatusTone,
    val badgeBg: Color,
    val badgeFg: Color,
    val icon: ImageVector,
)

@Composable
private fun statusVisuals(status: StudentDocumentStatus): DocumentStatusVisuals {
    val colors = MaterialTheme.colorScheme
    return when (status) {
        StudentDocumentStatus.Verified -> DocumentStatusVisuals(
            tone = StatusTone.Success,
            badgeBg = colors.tertiaryContainer,
            badgeFg = colors.onTertiaryContainer,
            icon = Icons.Outlined.Verified,
        )

        StudentDocumentStatus.PhysicalOnFile -> DocumentStatusVisuals(
            tone = StatusTone.Success,
            badgeBg = colors.tertiaryContainer,
            badgeFg = colors.onTertiaryContainer,
            icon = Icons.Outlined.Inventory2,
        )

        StudentDocumentStatus.Waived -> DocumentStatusVisuals(
            tone = StatusTone.Success,
            badgeBg = colors.tertiaryContainer,
            badgeFg = colors.onTertiaryContainer,
            icon = Icons.Outlined.CheckCircle,
        )

        StudentDocumentStatus.PendingReview -> DocumentStatusVisuals(
            tone = StatusTone.Primary,
            badgeBg = colors.primaryContainer,
            badgeFg = colors.onPrimaryContainer,
            icon = Icons.Outlined.HourglassTop,
        )

        StudentDocumentStatus.Rejected -> DocumentStatusVisuals(
            tone = StatusTone.Error,
            badgeBg = colors.errorContainer,
            badgeFg = colors.onErrorContainer,
            icon = Icons.Outlined.ReportProblem,
        )

        StudentDocumentStatus.Missing -> DocumentStatusVisuals(
            tone = StatusTone.Neutral,
            badgeBg = colors.surfaceContainerHigh,
            badgeFg = colors.onSurfaceVariant,
            icon = Icons.Outlined.UploadFile,
        )
    }
}

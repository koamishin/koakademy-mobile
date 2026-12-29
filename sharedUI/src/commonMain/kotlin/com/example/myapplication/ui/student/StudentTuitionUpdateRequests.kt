package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.ReceiptDraftInput
import com.example.myapplication.ui.StudentTuitionUpdateRequestItem
import com.example.myapplication.ui.StudentTuitionUpdateRequestsBoard
import com.example.myapplication.ui.TuitionUpdateConcernType
import com.example.myapplication.ui.TuitionUpdatePeriodOption
import com.example.myapplication.ui.TuitionUpdateReceiptRecord
import com.example.myapplication.ui.TuitionUpdateRequestStatus
import com.example.myapplication.ui.TuitionUpdateSubmissionPayload
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.downloadTuitionRequestReceiptFile
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.portal.ReceiptQuickPrefillBar
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.launch

/** Pre-fill draft passed when opening the composer directly or revising a rejected request. */
data class TuitionUpdateComposerPrefill(
    val schoolYear: String? = null,
    val semester: Int? = null,
    val concernType: TuitionUpdateConcernType = TuitionUpdateConcernType.MissingPayment,
    val amountText: String = "",
    val details: String = "",
)

private enum class RequestListFilter(val label: String) {
    All("All"),
    Open("Open"),
    Resolved("Closed"),
}

private fun TuitionUpdateConcernType.icon(): ImageVector = when (this) {
    TuitionUpdateConcernType.MissingPayment -> Icons.Outlined.CreditCard
    TuitionUpdateConcernType.Discount -> Icons.Outlined.AutoAwesome
    TuitionUpdateConcernType.SubjectChange -> Icons.AutoMirrored.Outlined.ReceiptLong
    TuitionUpdateConcernType.Other -> Icons.AutoMirrored.Outlined.HelpOutline
}

private fun TuitionUpdateRequestStatus.tone(): StatusTone = when (this) {
    TuitionUpdateRequestStatus.Pending -> StatusTone.Warning
    TuitionUpdateRequestStatus.InReview -> StatusTone.Primary
    TuitionUpdateRequestStatus.Resolved -> StatusTone.Success
    TuitionUpdateRequestStatus.Rejected -> StatusTone.Error
}

/**
 * Minimalist Material 3 Expressive Requests Tracker tab inside Student Finance:
 * calm tonal KPI strip, shape-morphing filter chips, breathable status cards, and one-tap composer CTA.
 */
@Composable
internal fun TuitionUpdateRequestsSection(
    board: StudentTuitionUpdateRequestsBoard,
    loading: Boolean,
    bannerMessage: String?,
    onDismissBanner: () -> Unit,
    onNewRequest: () -> Unit,
    onSelectRequest: (StudentTuitionUpdateRequestItem) -> Unit,
    onRefresh: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var filter by remember { mutableStateOf(RequestListFilter.All) }

    val visibleRequests = remember(board.requests, filter) {
        when (filter) {
            RequestListFilter.All -> board.requests
            RequestListFilter.Open -> board.requests.filter { it.status.isOpen }
            RequestListFilter.Resolved -> board.requests.filterNot { it.status.isOpen }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Minimalist Header Row (counts + sleek + New pill)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (board.summary.open > 0) {
                        "${board.summary.open} active · ${board.summary.resolved} resolved"
                    } else if (board.summary.total > 0) {
                        "${board.summary.total} submitted · All settled"
                    } else {
                        "Report missing payments or fee issues"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (onRefresh != null) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !loading,
                        modifier = Modifier.size(34.dp),
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh requests",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNewRequest()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = "New",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Animated Confirmation / Feedback Banner
        AnimatedVisibility(
            visible = !bannerMessage.isNullOrBlank(),
            enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
            exit = fadeOut(tween(140)) + shrinkVertically(),
        ) {
            bannerMessage?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismissBanner,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Morphing Filter Pills (only when requests exist)
        if (board.requests.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RequestListFilter.entries.forEach { mode ->
                    val count = when (mode) {
                        RequestListFilter.All -> board.requests.size
                        RequestListFilter.Open -> board.summary.open
                        RequestListFilter.Resolved -> board.summary.resolved + board.summary.rejected
                    }
                    KoMorphChip(
                        label = if (count > 0) "${mode.label} · $count" else mode.label,
                        selected = filter == mode,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            filter = mode
                        },
                    )
                }
            }
        }

        // Animated Requests List or Minimal Empty State
        AnimatedContent(
            targetState = visibleRequests to filter,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)) { it / 16 }) togetherWith
                    fadeOut(tween(120))
            },
            label = "tuitionRequestsList",
        ) { (items, activeFilter) ->
            if (items.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = SoftStarburstShape(10),
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                        Text(
                            text = if (activeFilter == RequestListFilter.All) {
                                "No tuition requests yet"
                            } else {
                                "No ${activeFilter.label.lowercase()} requests"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Track missing payments, scholarship adjustments, or subject load changes with real-time Finance updates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEach { item ->
                        TuitionRequestCard(
                            item = item,
                            currency = board.currency,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectRequest(item)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestMetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = if (accent) colors.primary else colors.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun TuitionRequestCard(
    item: StudentTuitionUpdateRequestItem,
    currency: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.985f)
    val cardShape = if (item.status.isOpen) NotchShape else RoundedCornerShape(24.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = cardShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#${item.id} · ${item.periodLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.4.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(text = item.status.label, tone = item.status.tone())
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = if (item.status.isOpen) SoftStarburstShape(10) else SquircleShape,
                    color = when (item.status) {
                        TuitionUpdateRequestStatus.Resolved -> colors.tertiaryContainer
                        TuitionUpdateRequestStatus.Rejected -> colors.errorContainer
                        else -> colors.primaryContainer
                    },
                    contentColor = when (item.status) {
                        TuitionUpdateRequestStatus.Resolved -> colors.onTertiaryContainer
                        TuitionUpdateRequestStatus.Rejected -> colors.onErrorContainer
                        else -> colors.onPrimaryContainer
                    },
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.concernType.icon(),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.concernType.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                item.amount?.let { amt ->
                    Text(
                        text = formatTuitionAmount(amt, currency),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onSurface,
                    )
                }
            }

            // Minimal footer metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val metaParts = buildList {
                    if (item.receipts.isNotEmpty()) {
                        add("${item.receipts.size} receipt${if (item.receipts.size == 1) "" else "s"}")
                    } else if (!item.receiptNumber.isNullOrBlank()) {
                        add(item.receiptNumber)
                    }
                    if (!item.reviewerName.isNullOrBlank()) {
                        add(item.reviewerName)
                    }
                    add(item.submittedAtLabel)
                }
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Inspect request",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (!item.resolutionNote.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Text(
                        text = item.resolutionNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

/**
 * Material 3 Expressive Composer Bottom Sheet for submitting a Tuition Update Request:
 * morphing concern tiles, dynamic term ledger snapshot, multi-receipt Camera/Gallery/PDF proof stack,
 * live duplicate-request guard, and automatic receipt amount summing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TuitionUpdateComposerSheet(
    board: StudentTuitionUpdateRequestsBoard,
    prefill: TuitionUpdateComposerPrefill,
    submitting: Boolean,
    serverError: String?,
    onInspectExisting: (StudentTuitionUpdateRequestItem) -> Unit,
    onSubmit: (TuitionUpdateSubmissionPayload) -> Unit,
    onDismiss: () -> Unit,
    suggestedAmounts: List<Pair<String, Double>> = emptyList(),
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val mediaPicker = rememberMediaPicker()

    val periods = board.periods
    val initialPeriod = periods.firstOrNull {
        it.schoolYear == prefill.schoolYear && it.semester == prefill.semester
    } ?: periods.firstOrNull()

    var selectedPeriodKey by remember(prefill, periods) { mutableStateOf(initialPeriod?.key.orEmpty()) }
    var selectedConcern by remember(prefill) { mutableStateOf(prefill.concernType) }
    var amountText by remember(prefill) { mutableStateOf(prefill.amountText) }
    var details by remember(prefill) { mutableStateOf(prefill.details) }
    var receipts by remember(prefill) {
        mutableStateOf(
            listOf(
                ReceiptDraftInput(
                    amountText = if (prefill.concernType.requiresReceipts) prefill.amountText else "",
                ),
            ),
        )
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val activePeriod = periods.firstOrNull { it.key == selectedPeriodKey } ?: initialPeriod
    val existingOpen = activePeriod?.let {
        board.findActiveDuplicate(it.schoolYear, it.semester, selectedConcern)
    }

    val receiptAutoSum = remember(receipts) {
        receipts.mapNotNull { it.amountText.trim().toDoubleOrNull()?.takeIf { v -> v > 0.0 } }.sum()
    }
    val effectiveDeductionAmount = remember(selectedConcern, receiptAutoSum, amountText) {
        if (selectedConcern.requiresReceipts) {
            receiptAutoSum.takeIf { it > 0.0 }
        } else {
            amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
        }
    }
    val remainingBalance = activePeriod?.balance ?: 0.0
    val exceedsBalance = selectedConcern.requiresReceipts &&
        activePeriod?.balance != null &&
        effectiveDeductionAmount != null &&
        effectiveDeductionAmount > remainingBalance + 0.001
    val detailsTrimmed = details.trim()
    val hasValidReceiptProof = !selectedConcern.requiresReceipts || receipts.any {
        it.receiptNumber.isNotBlank() || it.attachment != null
    }
    val hasValidReceiptAmount = !selectedConcern.requiresReceipts || (
        effectiveDeductionAmount != null &&
            effectiveDeductionAmount > 0.0 &&
            receipts.filter { it.receiptNumber.isNotBlank() || it.attachment != null || it.amountText.isNotBlank() }
                .all { (it.amountText.trim().toDoubleOrNull() ?: 0.0) > 0.0 }
        )
    val canSubmit = !submitting &&
        activePeriod != null &&
        existingOpen == null &&
        detailsTrimmed.length >= 10 &&
        hasValidReceiptProof &&
        hasValidReceiptAmount &&
        !exceedsBalance

    KoBottomSheet(onDismissRequest = { if (!submitting) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Minimal Editorial Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "FINANCE SUPPORT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Request a tuition update",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Finance checks cashier records and updates your statement after verification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // 1. Academic Period Morph Chips + Animated Ledger Context
            if (periods.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Academic period",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        periods.forEach { period ->
                            KoMorphChip(
                                label = period.label,
                                selected = period.key == activePeriod?.key,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedPeriodKey = period.key
                                    localError = null
                                },
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = activePeriod,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "periodSummaryLedger",
                    ) { period ->
                        if (period?.overallTuition != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LedgerSnapColumn(
                                        label = "Assessed",
                                        value = formatTuitionAmount(period.overallTuition, board.currency),
                                        modifier = Modifier.weight(1f),
                                    )
                                    VerticalDivider(
                                        color = colors.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                    LedgerSnapColumn(
                                        label = "Paid",
                                        value = formatTuitionAmount(period.paid ?: 0.0, board.currency),
                                        modifier = Modifier.weight(1f),
                                    )
                                    VerticalDivider(
                                        color = colors.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                    LedgerSnapColumn(
                                        label = "Balance",
                                        value = formatTuitionAmount(period.balance ?: 0.0, board.currency),
                                        accent = (period.balance ?: 0.0) > 0.0,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Concern Morph Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "What needs updating?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                val rows = TuitionUpdateConcernType.entries.chunked(2)
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { concern ->
                            ConcernMorphTile(
                                concern = concern,
                                selected = selectedConcern == concern,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedConcern = concern
                                    localError = null
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Duplicate Open-Request Guard
            ReceiptQuickPrefillBar(
                onApply = { parsed ->
                    val amtStr = parsed.amount?.let { com.example.myapplication.portal.formatDecimalPlaces(it, 2) }
                    if (!amtStr.isNullOrBlank()) {
                        amountText = amtStr
                    }
                    if (receipts.isNotEmpty()) {
                        val first = receipts.first()
                        receipts = listOf(
                            first.copy(
                                receiptNumber = parsed.referenceNumber ?: first.receiptNumber,
                                amountText = amtStr ?: first.amountText,
                            ),
                        ) + receipts.drop(1)
                    }
                    val noteParts = listOfNotNull(
                        parsed.channel?.let { "Channel: $it" },
                        parsed.paymentDate?.let { "Date: $it" },
                        parsed.referenceNumber?.let { "Ref: $it" },
                    )
                    if (noteParts.isNotEmpty() && details.isBlank()) {
                        details = noteParts.joinToString(" · ")
                    }
                    localError = null
                },
            )

            AnimatedVisibility(
                visible = existingOpen != null,
                enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                existingOpen?.let { dup ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Request #${dup.id} is already open",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Finance is handling this category for ${dup.periodLabel}.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.onSecondaryContainer.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onDismiss()
                                        onInspectExisting(dup)
                                    },
                            ) {
                                Text(
                                    text = "View",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Receipt Value / Deduction Amount + Conditional Multi-Receipt Proof Stack
            AnimatedVisibility(
                visible = existingOpen == null,
                enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Non-payment concerns: single optional requested deduction amount field
                    AnimatedVisibility(
                        visible = !selectedConcern.requiresReceipts,
                        enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
                        exit = fadeOut(tween(120)) + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Requested deduction (${board.currency})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            KoTextField(
                                value = amountText,
                                onValueChange = { raw ->
                                    if (raw.all { it.isDigit() || it == '.' }) {
                                        amountText = raw
                                        localError = null
                                    }
                                },
                                placeholder = "e.g. 2500.00 (optional)",
                                singleLine = true,
                                tabularFigures = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            )
                        }
                    }

                    // Multi-Receipt Proof Stack (required amount paid for MissingPayment)
                    AnimatedVisibility(
                        visible = selectedConcern.requiresReceipts,
                        enter = fadeIn(tween(200)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
                        exit = fadeOut(tween(120)) + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Receipt amount paid & proof",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Enter how much you paid on each receipt — this deducts from your tuition once verified.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                if (receipts.size < 10) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.primaryContainer,
                                        contentColor = colors.onPrimaryContainer,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                receipts = receipts + ReceiptDraftInput()
                                            },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Text("Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            if (suggestedAmounts.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Quick-fill amount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        suggestedAmounts.forEach { (chipLabel, chipAmount) ->
                                            val formattedInput = if (chipAmount % 1.0 == 0.0) {
                                                chipAmount.toLong().toString()
                                            } else {
                                                val cents = kotlin.math.round(chipAmount * 100.0).toLong()
                                                "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
                                            }
                                            val isSelected = receipts.firstOrNull()?.amountText?.trim()?.toDoubleOrNull()?.let {
                                                kotlin.math.abs(it - chipAmount) < 0.01
                                            } == true
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
                                                contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        if (receipts.isNotEmpty()) {
                                                            receipts = receipts.toMutableList().also {
                                                                it[0] = it[0].copy(amountText = formattedInput)
                                                            }
                                                            localError = null
                                                        }
                                                    },
                                            ) {
                                                Text(
                                                    text = "$chipLabel · ${formatTuitionAmount(chipAmount, board.currency)}",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontFeatureSettings = "tnum",
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            receipts.forEachIndexed { index, slot ->
                                ReceiptDraftCard(
                                    index = index,
                                    slot = slot,
                                    currency = board.currency,
                                    canRemove = receipts.size > 1,
                                    onUpdate = { updated ->
                                        receipts = receipts.toMutableList().also { it[index] = updated }
                                        localError = null
                                    },
                                    onRemove = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        receipts = receipts.toMutableList().also { it.removeAt(index) }
                                    },
                                    onCamera = {
                                        mediaPicker.capturePhotoWithCamera(
                                            onResult = { file ->
                                                if (file != null) {
                                                    receipts = receipts.toMutableList().also {
                                                        it[index] = it[index].copy(attachment = file)
                                                    }
                                                }
                                            },
                                            onError = { err -> localError = err },
                                        )
                                    },
                                    onGallery = {
                                        mediaPicker.pickPhotoFromGallery(
                                            onResult = { file ->
                                                if (file != null) {
                                                    receipts = receipts.toMutableList().also {
                                                        it[index] = it[index].copy(attachment = file)
                                                    }
                                                }
                                            },
                                            onError = { err -> localError = err },
                                        )
                                    },
                                    onDocument = {
                                        mediaPicker.pickDocument(
                                            imageOnly = false,
                                            onResult = { file ->
                                                if (file != null) {
                                                    receipts = receipts.toMutableList().also {
                                                        it[index] = it[index].copy(attachment = file)
                                                    }
                                                }
                                            },
                                            onError = { err -> localError = err },
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Live Tuition Deduction Preview Card (animated when student enters receipt/deduction value)
                    AnimatedVisibility(
                        visible = effectiveDeductionAmount != null && activePeriod?.overallTuition != null,
                        enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)),
                        exit = fadeOut(tween(120)) + shrinkVertically(),
                    ) {
                        val deduct = effectiveDeductionAmount ?: 0.0
                        val currentBal = activePeriod?.balance ?: 0.0
                        val projectedBal = (currentBal - deduct).coerceAtLeast(0.0)
                        val willSettle = !exceedsBalance && projectedBal <= 0.005
                        val cardBg by animateColorAsState(
                            targetValue = when {
                                exceedsBalance -> colors.errorContainer
                                willSettle -> colors.tertiaryContainer
                                else -> colors.primaryContainer
                            },
                            animationSpec = KoMotion.color,
                            label = "deductionPreviewBg",
                        )
                        val cardFg by animateColorAsState(
                            targetValue = when {
                                exceedsBalance -> colors.onErrorContainer
                                willSettle -> colors.onTertiaryContainer
                                else -> colors.onPrimaryContainer
                            },
                            animationSpec = KoMotion.color,
                            label = "deductionPreviewFg",
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = NotchShape,
                            color = cardBg,
                            contentColor = cardFg,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (exceedsBalance) "AMOUNT EXCEEDS BALANCE" else "ESTIMATED TUITION DEDUCTION",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = cardFg.copy(alpha = 0.82f),
                                    )
                                    Text(
                                        text = "−${formatTuitionAmount(deduct, board.currency)}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                                HorizontalDivider(color = cardFg.copy(alpha = 0.14f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "After Finance approval",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cardFg.copy(alpha = 0.78f),
                                        )
                                        Text(
                                            text = if (exceedsBalance) {
                                                "Max deductible: ${formatTuitionAmount(currentBal, board.currency)}"
                                            } else if (willSettle) {
                                                "Overall tuition balance settled"
                                            } else {
                                                "Deducted from ${formatTuitionAmount(activePeriod?.overallTuition ?: 0.0, board.currency)} overall fee"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardFg.copy(alpha = 0.85f),
                                        )
                                    }
                                    Text(
                                        text = if (exceedsBalance) {
                                            "Check value"
                                        } else if (willSettle) {
                                            "₱0.00"
                                        } else {
                                            formatTuitionAmount(projectedBal, board.currency)
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // 4. Explanation Field with Contextual Hint + Min-Length Indicator
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Details",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            val ready = detailsTrimmed.length >= 10
                            val countColor by animateColorAsState(
                                targetValue = if (ready) colors.primary else colors.onSurfaceVariant,
                                animationSpec = KoMotion.color,
                                label = "detailsCountColor",
                            )
                            Text(
                                text = if (ready) "${detailsTrimmed.length} / 2000" else "Min 10 chars (${detailsTrimmed.length}/10)",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = countColor,
                                fontWeight = if (ready) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                        Text(
                            text = selectedConcern.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                        KoTextField(
                            value = details,
                            onValueChange = { next ->
                                if (next.length <= 2000) {
                                    details = next
                                    localError = null
                                }
                            },
                            placeholder = "Explain what needs updating on your tuition record…",
                            singleLine = false,
                            minLines = 3,
                            maxLines = 6,
                        )
                    }

                    val activeError = localError ?: serverError
                    AnimatedVisibility(
                        visible = !activeError.isNullOrBlank(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        activeError?.let { err ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.errorContainer,
                                contentColor = colors.onErrorContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(text = err, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    KoButton(
                        text = when {
                            submitting -> "Sending to Finance…"
                            effectiveDeductionAmount != null && selectedConcern.requiresReceipts ->
                                "Submit ${formatTuitionAmount(effectiveDeductionAmount, board.currency)} for review"
                            else -> "Send request to Finance"
                        },
                        onClick = {
                            val period = activePeriod ?: return@KoButton
                            if (detailsTrimmed.length < 10) {
                                localError = "Please enter at least 10 characters explaining the discrepancy."
                                return@KoButton
                            }
                            if (selectedConcern.requiresReceipts && !hasValidReceiptProof) {
                                localError = "Please provide an official receipt number or attach a receipt photo/PDF."
                                return@KoButton
                            }
                            if (selectedConcern.requiresReceipts && !hasValidReceiptAmount) {
                                localError = "Please enter the exact amount paid shown on your receipt so Finance can deduct it from your tuition."
                                return@KoButton
                            }
                            if (exceedsBalance) {
                                localError = "Receipt amount exceeds your remaining balance (${formatTuitionAmount(remainingBalance, board.currency)})."
                                return@KoButton
                            }
                            val resolvedAmount = effectiveDeductionAmount
                            val primaryOr = if (selectedConcern.requiresReceipts) {
                                receipts.map { it.receiptNumber.trim() }.filter { it.isNotEmpty() }.joinToString(", ").ifBlank { null }
                            } else {
                                null
                            }
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSubmit(
                                TuitionUpdateSubmissionPayload(
                                    schoolYear = period.schoolYear,
                                    semester = period.semester,
                                    concernType = selectedConcern,
                                    amount = resolvedAmount,
                                    receiptNumber = primaryOr,
                                    details = detailsTrimmed,
                                    receipts = if (selectedConcern.requiresReceipts) receipts else emptyList(),
                                ),
                            )
                        },
                        enabled = canSubmit,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Large,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerSnapColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = if (accent) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ConcernMorphTile(
    concern: TuitionUpdateConcernType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val press = pressScale(interaction, 0.96f)
    val corner by animateDpAsState(
        targetValue = if (selected) 16.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "concernCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        animationSpec = KoMotion.color,
        label = "concernBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurface,
        animationSpec = KoMotion.color,
        label = "concernFg",
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.9f,
        animationSpec = KoMotion.spatial,
        label = "concernBadgeScale",
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = press
                scaleY = press
            }
            .clip(RoundedCornerShape(corner))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        border = if (selected) BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.45f)) else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer {
                            scaleX = badgeScale
                            scaleY = badgeScale
                        },
                    shape = if (selected) SoftStarburstShape(10) else SquircleShape,
                    color = if (selected) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (selected) colors.onPrimary else colors.primary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = concern.icon(),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = concern.shortLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = concern.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReceiptDraftCard(
    index: Int,
    slot: ReceiptDraftInput,
    currency: String,
    canRemove: Boolean,
    onUpdate: (ReceiptDraftInput) -> Unit,
    onRemove: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onDocument: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Receipt #${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                )
                if (canRemove) {
                    Surface(
                        shape = CircleShape,
                        color = colors.errorContainer.copy(alpha = 0.7f),
                        contentColor = colors.onErrorContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onRemove),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(13.dp))
                            Text("Remove", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoTextField(
                    value = slot.receiptNumber,
                    onValueChange = { onUpdate(slot.copy(receiptNumber = it)) },
                    label = "OR / Ref #",
                    placeholder = "OR-226432",
                    singleLine = true,
                    modifier = Modifier.weight(1.25f),
                )
                KoTextField(
                    value = slot.amountText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' }) {
                            onUpdate(slot.copy(amountText = raw))
                        }
                    },
                    label = "Amount paid ($currency) *",
                    placeholder = "4500.00",
                    singleLine = true,
                    tabularFigures = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.05f),
                )
            }

            // Proof attachment preview or compact Camera / Gallery / PDF pill bar
            val attached = slot.attachment
            if (attached != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (attached.isImage) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(48.dp),
                            ) {
                                KoPickedImagePreview(
                                    bytes = attached.bytes,
                                    contentDescription = "Receipt photo preview",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        } else {
                            Surface(
                                shape = SquircleShape,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = attached.fileName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = attached.formattedSize,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onUpdate(slot.copy(attachment = null)) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove attachment", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProofActionPill(
                        label = "Camera",
                        icon = Icons.Outlined.PhotoCamera,
                        onClick = onCamera,
                        modifier = Modifier.weight(1f),
                    )
                    ProofActionPill(
                        label = "Gallery",
                        icon = Icons.Outlined.PhotoLibrary,
                        onClick = onGallery,
                        modifier = Modifier.weight(1f),
                    )
                    ProofActionPill(
                        label = "PDF",
                        icon = Icons.Outlined.AttachFile,
                        onClick = onDocument,
                        modifier = Modifier.weight(0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProofActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

/**
 * Minimalist Request Detail Bottom Sheet:
 * animated 3-stage status progress stepper, Finance official response card,
 * tappable receipt proof gallery + lightbox, chronological event timeline,
 * and Withdraw (for pending) or Revise & Resubmit (for rejected) actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TuitionRequestDetailSheet(
    item: StudentTuitionUpdateRequestItem,
    currency: String,
    serverUrl: String,
    authToken: String?,
    withdrawing: Boolean,
    onWithdraw: () -> Unit,
    onReviseAndResubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val openDocument = rememberDocumentOpener()

    var confirmWithdraw by remember(item.id) { mutableStateOf(false) }
    var previewReceipt by remember { mutableStateOf<TuitionUpdateReceiptRecord?>(null) }
    var receiptStatusError by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "REQUEST #${item.id} · ${item.periodLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = item.concernType.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(10.dp))
                StatusPill(text = item.status.label, tone = item.status.tone())
            }

            // Expressive 3-Stage Status Stepper
            RequestProgressStepper(status = item.status)

            // Key Figures Strip
            if (item.amount != null || !item.receiptNumber.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (item.amount != null) {
                            LedgerSnapColumn(
                                label = if (item.status == TuitionUpdateRequestStatus.Resolved) {
                                    "Deducted from tuition"
                                } else {
                                    "Amount paid (to deduct)"
                                },
                                value = formatTuitionAmount(item.amount, currency),
                                accent = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (item.amount != null && !item.receiptNumber.isNullOrBlank()) {
                            VerticalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
                        if (!item.receiptNumber.isNullOrBlank()) {
                            LedgerSnapColumn(
                                label = "Receipt / Ref",
                                value = item.receiptNumber,
                                modifier = Modifier.weight(1.2f),
                            )
                        }
                    }
                }
            }

            // Student's Explanation
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Your submission",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = item.details,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Submitted ${item.submittedAtLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // Finance Official Response Card
            if (!item.resolutionNote.isNullOrBlank()) {
                val (respBg, respFg) = when (item.status) {
                    TuitionUpdateRequestStatus.Resolved -> colors.tertiaryContainer to colors.onTertiaryContainer
                    TuitionUpdateRequestStatus.Rejected -> colors.errorContainer to colors.onErrorContainer
                    else -> colors.secondaryContainer to colors.onSecondaryContainer
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = NotchShape,
                    color = respBg,
                    contentColor = respFg,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = item.reviewerName?.let { "Finance · $it" } ?: "Finance Response",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            item.resolvedAtLabel?.let { ts ->
                                Text(
                                    text = ts,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = respFg.copy(alpha = 0.78f),
                                )
                            }
                        }
                        Text(
                            text = item.resolutionNote,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            // Attached Receipts Gallery
            if (item.receipts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Attached receipts (${item.receipts.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item.receipts.forEach { receipt ->
                            val clickable = receipt.localPreviewBytes != null || !receipt.imageUrl.isNullOrBlank()
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .then(
                                        if (clickable) {
                                            Modifier.clickable {
                                                receiptStatusError = null
                                                if (receipt.isPdf) {
                                                    if (receipt.localPreviewBytes != null) {
                                                        openDocument(
                                                            receipt.fileName ?: "receipt.pdf",
                                                            receipt.mimeType ?: "application/pdf",
                                                            receipt.localPreviewBytes,
                                                        ) { receiptStatusError = it }
                                                    } else if (!authToken.isNullOrBlank() && serverUrl.isNotBlank()) {
                                                        scope.launch {
                                                            when (
                                                                val res = downloadTuitionRequestReceiptFile(
                                                                    serverUrl = serverUrl,
                                                                    bearerToken = authToken,
                                                                    receiptId = receipt.id,
                                                                    fallbackFileName = receipt.fileName,
                                                                    fallbackMimeType = receipt.mimeType,
                                                                )
                                                            ) {
                                                                is KoApiResult.Success -> openDocument(
                                                                    res.value.fileName,
                                                                    res.value.mimeType,
                                                                    res.value.bytes,
                                                                ) { receiptStatusError = it }
                                                                is KoApiResult.Failure -> receiptStatusError = res.message
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    previewReceipt = receipt
                                                }
                                            }
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    when {
                                        receipt.localPreviewBytes != null && receipt.isImage -> {
                                            Surface(shape = RoundedCornerShape(10.dp), modifier = Modifier.size(42.dp)) {
                                                KoPickedImagePreview(
                                                    bytes = receipt.localPreviewBytes,
                                                    contentDescription = receipt.receiptNumber,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                        }
                                        !receipt.imageUrl.isNullOrBlank() && receipt.isImage -> {
                                            Surface(shape = RoundedCornerShape(10.dp), modifier = Modifier.size(42.dp)) {
                                                KoRemotePhoto(
                                                    url = receipt.imageUrl,
                                                    contentDescription = receipt.receiptNumber,
                                                    bearerToken = authToken,
                                                    modifier = Modifier.fillMaxSize(),
                                                    fallback = {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize().background(colors.primaryContainer),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                        else -> {
                                            Surface(
                                                shape = SquircleShape,
                                                color = colors.primaryContainer,
                                                contentColor = colors.onPrimaryContainer,
                                                modifier = Modifier.size(38.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (receipt.isPdf) Icons.Outlined.Description else Icons.AutoMirrored.Outlined.ReceiptLong,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = receipt.receiptNumber,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        receipt.amount?.let { amt ->
                                            Text(
                                                text = formatTuitionAmount(amt, currency),
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                color = colors.primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    receiptStatusError?.let { err ->
                        Text(text = err, style = MaterialTheme.typography.labelSmall, color = colors.error)
                    }
                }
            }

            // Chronological Audit Timeline
            if (item.events.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Activity timeline",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            item.events.forEachIndexed { idx, ev ->
                                val isLast = idx == item.events.lastIndex
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(16.dp)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.TopCenter,
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val cx = size.width / 2f
                                            val dotY = 7.dp.toPx()
                                            if (!isLast) {
                                                drawLine(
                                                    color = colors.outlineVariant,
                                                    start = Offset(cx, dotY + 4.dp.toPx()),
                                                    end = Offset(cx, size.height),
                                                    strokeWidth = 1.5.dp.toPx(),
                                                )
                                            }
                                            drawCircle(
                                                color = if (isLast) colors.primary else colors.outline,
                                                radius = if (isLast) 4.5.dp.toPx() else 3.2.dp.toPx(),
                                                center = Offset(cx, dotY),
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = if (isLast) 0.dp else 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = ev.displayTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                                        )
                                        val sub = listOfNotNull(
                                            ev.actorName,
                                            ev.createdAtLabel.takeIf { it.isNotBlank() },
                                        ).joinToString(" · ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant,
                                            )
                                        }
                                        if (!ev.note.isNullOrBlank()) {
                                            Text(
                                                text = ev.note,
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
            }

            // Action Footer: Withdraw (pending) or Revise & Resubmit (rejected)
            if (item.canWithdraw) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                KoButton(
                    text = when {
                        withdrawing -> "Withdrawing…"
                        confirmWithdraw -> "Tap again to confirm withdrawal"
                        else -> "Withdraw pending request"
                    },
                    onClick = {
                        if (!confirmWithdraw) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            confirmWithdraw = true
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onWithdraw()
                        }
                    },
                    enabled = !withdrawing,
                    variant = if (confirmWithdraw) KoButtonVariant.Danger else KoButtonVariant.Subtle,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.DeleteOutline,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (item.status == TuitionUpdateRequestStatus.Rejected) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                KoButton(
                    text = "Revise & resubmit request",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReviseAndResubmit()
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.EditNote,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Native Receipt Image Lightbox Sheet
    previewReceipt?.let { rec ->
        KoBottomSheet(onDismissRequest = { previewReceipt = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Receipt ${rec.receiptNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.78f),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    when {
                        rec.localPreviewBytes != null -> {
                            KoPickedImagePreview(
                                bytes = rec.localPreviewBytes,
                                contentDescription = "Receipt ${rec.receiptNumber}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                            )
                        }
                        !rec.imageUrl.isNullOrBlank() -> {
                            KoRemotePhoto(
                                url = rec.imageUrl,
                                contentDescription = "Receipt ${rec.receiptNumber}",
                                bearerToken = authToken,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                fallback = {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Unable to load receipt preview",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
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

@Composable
private fun RequestProgressStepper(status: TuitionUpdateRequestStatus) {
    val colors = MaterialTheme.colorScheme
    val finalLabel = if (status == TuitionUpdateRequestStatus.Rejected) "Not approved" else "Resolved"
    val steps = listOf("Submitted", "In review", finalLabel)
    val activeStep = status.stepIndex
    val activeColor = when (status) {
        TuitionUpdateRequestStatus.Resolved -> colors.tertiary
        TuitionUpdateRequestStatus.Rejected -> colors.error
        else -> colors.primary
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.forEachIndexed { idx, label ->
                val reached = idx <= activeStep
                val isCurrent = idx == activeStep
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(if (isCurrent) 28.dp else 22.dp),
                        shape = if (isCurrent) SoftStarburstShape(10) else CircleShape,
                        color = if (reached) activeColor else colors.surfaceContainerHighest,
                        contentColor = if (reached) colors.onPrimary else colors.onSurfaceVariant,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (reached) {
                                Icon(
                                    imageVector = if (idx == 2 && status == TuitionUpdateRequestStatus.Rejected) {
                                        Icons.Outlined.Close
                                    } else {
                                        Icons.Outlined.Check
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                )
                            } else {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (reached) colors.onSurface else colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                if (idx < steps.lastIndex) {
                    val connectorReached = idx < activeStep
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                            .padding(bottom = 18.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(if (connectorReached) activeColor else colors.outlineVariant.copy(alpha = 0.5f)),
                    )
                }
            }
        }
    }
}

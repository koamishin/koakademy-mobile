package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminTuitionRequestMeta
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

private val AdminPaymentMethods = listOf(
    "GCash",
    "Cash",
    "Bank Transfer",
    "Maya",
    "Online Payment",
)

/**
 * Compact inline deduction summary strip embedded inside Admin Inbox Focus Cards
 * for Student Tuition Update Requests (`TUR-*`).
 */
@Composable
internal fun AdminTuitionDeductionPreviewStrip(
    meta: AdminTuitionRequestMeta,
    currency: String = "₱",
) {
    val colors = MaterialTheme.colorScheme
    val deduct = meta.amount
    val balanceBefore = meta.balanceBefore
    val projectedAfter = if (deduct != null && balanceBefore != null) {
        (balanceBefore - deduct).coerceAtLeast(0.0)
    } else {
        null
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.primaryContainer.copy(alpha = 0.65f),
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (meta.isMissingPayment) "RECEIPT AMOUNT PAID" else "REQUESTED DEDUCTION",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (deduct != null) {
                    Text(
                        text = "−${formatTuitionAmount(deduct, currency)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }

            val overall = meta.overallTuition
            if (overall != null && balanceBefore != null && projectedAfter != null) {
                HorizontalDivider(color = colors.onPrimaryContainer.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Overall ${formatTuitionAmount(overall, currency)} · Bal ${formatTuitionAmount(balanceBefore, currency)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "→ ${formatTuitionAmount(projectedAfter, currency)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Minimalist Material 3 Expressive Admin Tuition Verification & Deduction Sheet:
 * - Shows student's current Overall Tuition, Paid, and Remaining Balance
 * - Displays submitted receipts and student-entered receipt value
 * - Allows Finance/Admin to verify or adjust the deducted amount and pick payment method
 * - Live animated `NotchShape` deduction calculator showing exact projected remaining balance
 * - One-tap Biometric Approve & Deduct or Return action
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminTuitionDeductionSheet(
    item: AdminApprovalItem,
    meta: AdminTuitionRequestMeta,
    requireBiometric: Boolean,
    currency: String = "₱",
    serverUrl: String = "",
    authToken: String? = null,
    onApproveAndDeduct: (approvedAmount: Double, paymentMethod: String, referenceNumber: String?, note: String?) -> Unit,
    onReturn: (note: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var viewingReceiptIdx by remember(item.id) { mutableStateOf<Int?>(null) }

    var amountText by remember(item.id) {
        mutableStateOf(
            meta.amount?.let { amt ->
                if (amt == amt.toLong().toDouble()) amt.toLong().toString() else amt.toString()
            }.orEmpty(),
        )
    }
    var selectedMethod by remember(item.id) {
        mutableStateOf(
            when {
                meta.receiptNumber?.contains("GCASH", ignoreCase = true) == true -> "GCash"
                meta.receiptNumber?.contains("MAYA", ignoreCase = true) == true -> "Maya"
                meta.receiptNumber?.contains("OR", ignoreCase = true) == true -> "Cash"
                else -> "GCash"
            },
        )
    }
    var refText by remember(item.id) { mutableStateOf(meta.receiptNumber.orEmpty()) }
    var noteText by remember(item.id) { mutableStateOf("") }
    var showReturnBox by remember(item.id) { mutableStateOf(false) }
    var validationError by remember(item.id) { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
    val overallTuition = meta.overallTuition ?: 0.0
    val paidBefore = meta.paidBefore ?: 0.0
    val balanceBefore = meta.balanceBefore ?: (overallTuition - paidBefore).coerceAtLeast(0.0)
    val maxAllowed = if (meta.isMissingPayment) balanceBefore else overallTuition
    val exceedsLimit = parsedAmount != null && maxAllowed > 0.0 && parsedAmount > maxAllowed + 0.001
    val projectedBalance = if (parsedAmount != null) {
        (balanceBefore - parsedAmount).coerceAtLeast(0.0)
    } else {
        balanceBefore
    }
    val willSettle = parsedAmount != null && !exceedsLimit && projectedBalance <= 0.005

    val previewBg by animateColorAsState(
        targetValue = when {
            exceedsLimit -> colors.errorContainer
            willSettle -> colors.tertiaryContainer
            else -> colors.primaryContainer
        },
        animationSpec = KoMotion.color,
        label = "adminDeductBg",
    )
    val previewFg by animateColorAsState(
        targetValue = when {
            exceedsLimit -> colors.onErrorContainer
            willSettle -> colors.onTertiaryContainer
            else -> colors.onPrimaryContainer
        },
        animationSpec = KoMotion.color,
        label = "adminDeductFg",
    )

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Minimalist Editorial Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${item.id} · ${item.program.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.studentName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${item.studentId} · ${item.title.removePrefix("Tuition Request · ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = SoftStarburstShape(10),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // 2. Student's Current Tuition Ledger Strip
            if (meta.overallTuition != null) {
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
                        AdminLedgerMetric(
                            label = "Overall fee",
                            value = formatTuitionAmount(overallTuition, currency),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            color = colors.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                        AdminLedgerMetric(
                            label = "Paid",
                            value = formatTuitionAmount(paidBefore, currency),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            color = colors.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                        AdminLedgerMetric(
                            label = "Balance",
                            value = formatTuitionAmount(balanceBefore, currency),
                            accent = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 3. Student's Submitted Receipts & Statement
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Student submission",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                    )
                    if (meta.receipts.isNotEmpty()) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                        meta.receipts.forEachIndexed { idx, receipt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewingReceiptIdx = idx }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(
                                        shape = SquircleShape,
                                        color = colors.primaryContainer,
                                        contentColor = colors.onPrimaryContainer,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.ReceiptLong,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = receipt.receiptNumber.ifBlank { "Receipt #${receipt.id}" },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = receipt.fileName ?: "Tap to inspect & zoom",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    receipt.amount?.let { rAmt ->
                                        Text(
                                            text = formatTuitionAmount(rAmt, currency),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = colors.primary,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.ZoomIn,
                                        contentDescription = "Zoom receipt",
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Verified Deduction Amount + Payment Method Morph Chips
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (meta.isMissingPayment) "Verified receipt amount to deduct ($currency)" else "Verified tuition deduction ($currency)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            if (raw.all { it.isDigit() || it == '.' }) {
                                amountText = raw
                                validationError = null
                            }
                        },
                        label = "Deduct ($currency)",
                        placeholder = "4500.00",
                        singleLine = true,
                        tabularFigures = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    if (meta.isMissingPayment) {
                        KoTextField(
                            value = refText,
                            onValueChange = { refText = it },
                            label = "OR / Ref #",
                            placeholder = "GCASH-88341",
                            singleLine = true,
                            modifier = Modifier.weight(1.1f),
                        )
                    }
                }

                if (meta.isMissingPayment) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AdminPaymentMethods.forEach { method ->
                            KoMorphChip(
                                label = method,
                                selected = selectedMethod == method,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedMethod = method
                                },
                            )
                        }
                    }
                }
            }

            // 5. Live M3 Expressive Balance Deduction Impact Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = previewBg,
                contentColor = previewFg,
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
                            text = if (exceedsLimit) "EXCEEDS REMAINING BALANCE" else "TUITION LEDGER UPDATE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            fontWeight = FontWeight.Bold,
                            color = previewFg.copy(alpha = 0.82f),
                        )
                        Text(
                            text = if (parsedAmount != null) "−${formatTuitionAmount(parsedAmount, currency)}" else "—",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                    HorizontalDivider(color = previewFg.copy(alpha = 0.14f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = if (meta.isMissingPayment) "New balance after payment" else "New balance after deduction",
                                style = MaterialTheme.typography.labelSmall,
                                color = previewFg.copy(alpha = 0.78f),
                            )
                            Text(
                                text = if (exceedsLimit) {
                                    "Maximum deductible: ${formatTuitionAmount(maxAllowed, currency)}"
                                } else if (willSettle) {
                                    "Account will be marked Fully Paid"
                                } else {
                                    "Was ${formatTuitionAmount(balanceBefore, currency)} of ${formatTuitionAmount(overallTuition, currency)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = previewFg.copy(alpha = 0.86f),
                            )
                        }
                        Text(
                            text = if (exceedsLimit) "Invalid" else formatTuitionAmount(projectedBalance, currency),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                }
            }

            // Optional Finance note (or Return reason when toggled)
            KoTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    validationError = null
                },
                label = if (showReturnBox) "Reason for returning *" else "Finance note (optional)",
                placeholder = if (showReturnBox) {
                    "e.g. Receipt photo is blurry or OR number not found in cashier logs"
                } else {
                    "Verified receipt and deducted from student tuition balance"
                },
                singleLine = false,
                minLines = 2,
                maxLines = 4,
            )

            AnimatedVisibility(
                visible = !validationError.isNullOrBlank(),
                enter = fadeIn(tween(150)) + expandVertically(),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                validationError?.let { err ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(text = err, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // 6. Primary Approve & Deduct + Secondary Return Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = if (parsedAmount != null) {
                        "Approve −${formatTuitionAmount(parsedAmount, currency)}"
                    } else {
                        "Approve & Deduct"
                    },
                    onClick = {
                        val amt = parsedAmount
                        if (amt == null || amt <= 0.0) {
                            validationError = "Enter a valid deduction amount greater than zero."
                            return@KoButton
                        }
                        if (exceedsLimit) {
                            validationError = "Amount exceeds the student's remaining balance (${formatTuitionAmount(maxAllowed, currency)})."
                            return@KoButton
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onApproveAndDeduct(
                            amt,
                            selectedMethod,
                            refText.trim().ifBlank { null },
                            noteText.trim().ifBlank { null },
                        )
                    },
                    enabled = parsedAmount != null && !exceedsLimit,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    leadingIcon = if (requireBiometric) Icons.Outlined.Fingerprint else Icons.Outlined.CheckCircle,
                    modifier = Modifier.weight(1.45f),
                )
                Surface(
                    shape = CircleShape,
                    color = colors.errorContainer.copy(alpha = 0.72f),
                    contentColor = colors.onErrorContainer,
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(0.75f)
                        .height(52.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (!showReturnBox) {
                                showReturnBox = true
                                validationError = null
                            } else if (noteText.trim().length < 3) {
                                validationError = "Add a short reason before returning this request."
                            } else {
                                onReturn(noteText.trim())
                            }
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (showReturnBox) "Confirm" else "Return",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    viewingReceiptIdx?.let { idx ->
        AdminReceiptZoomViewerDialog(
            receipts = meta.receipts,
            initialIndex = idx,
            serverUrl = serverUrl,
            authToken = authToken,
            currency = currency,
            onDismiss = { viewingReceiptIdx = null },
        )
    }
}

@Composable
private fun AdminLedgerMetric(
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
